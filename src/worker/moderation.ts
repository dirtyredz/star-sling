import { allowed } from "./access.ts";
import { memberSql, termsVersion } from "./boards.ts";
import { namedBody, activeNames, type Member } from "./names.ts";

const reasons = ["rude_name", "personal_info", "bullying", "impersonation"];

export async function moderate(
  db: D1Database,
  { id, board }: Member,
  request: Request,
  path: string,
  minute: number,
) {
  if (request.method !== "POST") return 405;
  const input = await namedBody(request);
  if (typeof input === "number") return input;
  const { key, data } = input;
  const active = `EXISTS (SELECT 1 FROM (${activeNames(board)}) WHERE canonical=?)`;
  if (path === "/v2/board/report") {
    if (
      Object.keys(data).length !== 2 ||
      typeof data.reason !== "string" ||
      !reasons.includes(data.reason)
    )
      return 400;
    if (!(await allowed(db, "report:" + id, minute, 5))) return 429;
    const row = await db
      .prepare(
        `INSERT INTO name_reports(board,canonical,device_id,reason)
 SELECT ?,?,?,? WHERE EXISTS (${memberSql}) AND ${active}
 ON CONFLICT(board,canonical,device_id) DO UPDATE SET reason=excluded.reason RETURNING reason`,
      )
      .bind(board, key, id, data.reason, id, board, key)
      .first();
    return row ? { reported: true } : 404;
  }
  if (Object.keys(data).length !== 1) return 400;
  const removed =
    "EXISTS (SELECT 1 FROM removed_names WHERE board=? AND canonical=?)";
  const [marked] = await db.batch([
    db
      .prepare(
        `INSERT INTO removed_names(board,canonical) SELECT ?,?
 WHERE EXISTS (${memberSql} AND m.terms_version=?)
 AND ${active} RETURNING board`,
      )
      .bind(board, key, id, board, termsVersion, key),
    db
      .prepare(
        `DELETE FROM player_pictures WHERE board=? AND canonical=? AND ${removed}`,
      )
      .bind(board, key, board, key),
    db
      .prepare(
        `DELETE FROM family_names WHERE board=? AND canonical=? AND ${removed}`,
      )
      .bind(board, key, board, key),
    board === 0
      ? db
          .prepare(`DELETE FROM shot_scores WHERE canonical=? AND ${removed}`)
          .bind(key, board, key)
      : db
          .prepare(
            `DELETE FROM board_scores WHERE board=? AND canonical=? AND ${removed}`,
          )
          .bind(board, key, board, key),
  ]);
  return marked.results.length ? { removed: true } : 403;
}
