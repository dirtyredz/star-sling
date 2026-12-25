import { allowed, hash, type Device } from "./access.ts";
import { jsonBody } from "./requestBody.ts";

export const termsVersion = 1;

export const memberSql = `SELECT 1 FROM board_members m JOIN devices d ON d.id=m.device_id
 WHERE m.device_id=? AND m.board=? AND d.revoked=0`;
const available = `EXISTS (SELECT 1 FROM devices d WHERE id=? AND revoked=0
 AND NOT EXISTS (SELECT 1 FROM board_members WHERE device_id=d.id))`;

async function create(db: D1Database, { id, minute }: Device) {
  if (!(await allowed(db, "create:" + id, minute - (minute % 60), 3, 60)))
    return 429;
  const [, membership] = await db.batch<{ board: number }>([
    db
      .prepare(`INSERT INTO boards(id) SELECT NULL WHERE ${available}`)
      .bind(id),
    db
      .prepare(
        `INSERT INTO board_members(device_id,board,terms_version)
 SELECT ?,last_insert_rowid(),? WHERE changes()=1 RETURNING board`,
      )
      .bind(id, termsVersion),
  ]);
  const row = membership.results[0];
  return row ? { board: row.board, termsVersion } : 409;
}

const alphabet = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789";
async function invite(db: D1Database, { id, board, minute, terms }: Device) {
  if (board === null) return 403;
  if (terms !== termsVersion) return 403;
  if (!(await allowed(db, "invite:" + board, minute, 3))) return 429;
  const code = Array.from(
    crypto.getRandomValues(new Uint8Array(8)),
    (byte) => alphabet[byte & 31],
  ).join("");
  const expires = Math.floor(Date.now() / 1000) + 900;
  const updated = await db
    .prepare(
      `UPDATE boards SET invite_digest=?, invite_expires=?
 WHERE id=? AND EXISTS (${memberSql} AND m.terms_version=?) RETURNING id`,
    )
    .bind(await hash(code), expires, board, id, board, termsVersion)
    .first();
  return updated ? { code, expires } : 403;
}

export async function expireInvitations(db: D1Database) {
  await db
    .prepare(
      "UPDATE boards SET invite_digest=NULL,invite_expires=NULL WHERE invite_expires<=?",
    )
    .bind(Math.floor(Date.now() / 1000))
    .run();
}

async function join(
  db: D1Database,
  { id, minute, ip }: Device,
  request: Request,
  check: boolean,
) {
  if (
    !(await allowed(db, "join:" + id, minute, 5)) ||
    !(await allowed(db, "join-ip:" + ip, minute, 10))
  )
    return 429;
  const data = await jsonBody(request);
  if (
    typeof data === "number" ||
    Object.keys(data).length !== (check ? 1 : 2) ||
    (!check && data.termsVersion !== termsVersion) ||
    typeof data.code !== "string" ||
    !/^[a-hj-np-z2-9]{4}[- ]?[a-hj-np-z2-9]{4}$/i.test(data.code)
  )
    return 400;
  const digest = await hash(data.code.toUpperCase().replace(/[- ]/, ""));
  const valid = `b.invite_digest=? AND b.invite_expires>? AND ${available}`;
  const now = Math.floor(Date.now() / 1000);
  if (check) {
    const match = await db
      .prepare(`SELECT 1 FROM boards b WHERE ${valid}`)
      .bind(digest, now, id)
      .first();
    return match ? { requiredTermsVersion: termsVersion } : 400;
  }
  const [membership] = await db.batch<{ board: number }>([
    db
      .prepare(
        `INSERT INTO board_members(device_id,board,terms_version)
 SELECT ?,b.id,? FROM boards b WHERE ${valid}
 RETURNING board`,
      )
      .bind(id, termsVersion, digest, now, id),
    db
      .prepare(
        "UPDATE boards SET invite_digest=NULL,invite_expires=NULL WHERE invite_digest=? AND changes()=1",
      )
      .bind(digest),
  ]);
  const row = membership.results[0];
  return row ? { board: row.board, termsVersion } : 400;
}

async function leave(db: D1Database, { id, board }: Device) {
  if (board === null) return 403;
  const [deleted] = await db.batch([
    db
      .prepare(
        "DELETE FROM board_members WHERE device_id=? AND board=? RETURNING board",
      )
      .bind(id, board),
    db
      .prepare(
        `UPDATE boards SET invite_digest=NULL,invite_expires=NULL
 WHERE id=? AND changes()=1 AND NOT EXISTS (SELECT 1 FROM board_members WHERE board=?)`,
      )
      .bind(board, board),
  ]);
  return deleted.results.length ? { board: null } : 403;
}

export async function boardRequest(
  db: D1Database,
  device: Device,
  request: Request,
  path: string,
  mode: string | undefined,
) {
  const { id, board } = device;
  const createEnabled = mode === "on";
  const sharingEnabled = createEnabled || mode === "family";
  if (path === "/v2/board" && request.method === "GET") {
    const row = await db
      .prepare(
        `SELECT board,terms_version AS termsVersion
 FROM board_members WHERE device_id=?`,
      )
      .bind(id)
      .first<{ board: number; termsVersion: number }>();
    return {
      board: row?.board ?? null,
      termsVersion: row?.termsVersion ?? 0,
      requiredTermsVersion: termsVersion,
      sharingEnabled,
      createEnabled,
    };
  }
  if (path === "/v2/board" && request.method === "DELETE")
    return leave(db, device);
  if (request.method !== "POST") return 405;
  if (path !== "/v2/terms" && !sharingEnabled) return 403;
  if (path === "/v2/board" && !createEnabled) return 403;
  if (path === "/v2/board/join" || path === "/v2/board/check")
    return join(db, device, request, path === "/v2/board/check");
  if (path === "/v2/board/invite") return invite(db, device);
  const data = await jsonBody(request);
  if (typeof data === "number") return data;
  if (Object.keys(data).length !== 1 || data.termsVersion !== termsVersion)
    return 400;
  if (path === "/v2/board") return board === null ? create(db, device) : 409;
  if (board === null) return 403;
  const updated = await db
    .prepare(
      "UPDATE board_members SET terms_version=? WHERE device_id=? AND board=? RETURNING terms_version AS termsVersion",
    )
    .bind(termsVersion, id, board)
    .first();
  return updated ?? 403;
}
