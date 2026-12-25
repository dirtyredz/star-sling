import { spawnSync } from "node:child_process";

const args = process.argv.slice(2);
const live = args.at(-1) === "--live";
if (live) args.pop();

const [action, ...params] = args;
const number = (value) =>
  /^(0|[1-9][0-9]*)$/.test(value) && Number.isSafeInteger(Number(value));
const boardArg =
  action === "remove" ||
  (["names", "members", "reports", "owner"].includes(action) &&
    params.length > (action === "owner" ? 1 : 0));
const board = boardArg ? params.shift() : "0";
if (!number(board)) throw new Error("Invalid board");
const [id] = params;
const scores = board === "0" ? "shot_scores" : "board_scores";
const scope = board === "0" ? "1" : "board=" + board;
const names = `SELECT canonical FROM ${scores} WHERE ${scope}
 UNION SELECT canonical FROM player_pictures WHERE board=${board}`;
const list = {
  names: `SELECT hex(n.canonical) AS id,coalesce(s.name,n.canonical) AS name,s.score,p.picture_id
 FROM (${names}) n LEFT JOIN ${scores} s ON n.canonical=s.canonical AND ${board === "0" ? "1" : "s.board=" + board}
 LEFT JOIN player_pictures p ON p.canonical=n.canonical AND p.board=${board} ORDER BY name`,
  reports: `SELECT board,hex(canonical) AS id,canonical,device_id,reason FROM name_reports
 ${boardArg ? "WHERE board=" + board : ""} ORDER BY board,canonical`,
  devices:
    "SELECT id,datetime(last_seen,'unixepoch') AS last_seen,revoked FROM devices ORDER BY id",
  members: `SELECT d.id, datetime(d.last_seen,'unixepoch') AS last_seen, d.revoked,
    b.owner_device IS d.id AS is_owner
    FROM board_members m JOIN devices d ON d.id=m.device_id
    JOIN boards b ON b.id=m.board WHERE m.board=${board} ORDER BY d.id`,
};
let command;

if (params.length === 0 && Object.hasOwn(list, action)) command = list[action];
if (params.length === 1) {
  if (action === "remove" && /^(?:[A-F0-9]{2}){1,128}$/.test(id)) {
    const match = "hex(canonical)='" + id + "'";
    command = `INSERT INTO removed_names(board,canonical) SELECT ${board}, canonical FROM (${names})
 WHERE ${match} ON CONFLICT DO NOTHING;
 DELETE FROM player_pictures WHERE board=${board} AND ${match};
 DELETE FROM ${scores} WHERE ${scope} AND ${match} RETURNING name`;
  }
  if (number(id) && id !== "0") {
    if (action === "revoke")
      command = "UPDATE devices SET revoked=1 WHERE id=" + id + " RETURNING id";
    if (action === "admit")
      command = `INSERT INTO board_members(device_id, board)
        SELECT id, 0 FROM devices WHERE id=${id} AND revoked=0
        ON CONFLICT(device_id) DO NOTHING RETURNING device_id`;
    if (action === "owner")
      command = `UPDATE boards SET owner_device=${id},invite_digest=NULL,invite_expires=NULL WHERE id=${board} AND EXISTS (
        SELECT 1 FROM board_members m JOIN devices d ON d.id=m.device_id
        WHERE m.board=${board} AND d.id=${id} AND d.revoked=0
      ) RETURNING owner_device`;
  }
}
if (!command)
  throw new Error(
    "Expected names [board] | reports [board] | devices | members [board] | remove <board> <hex> | revoke <id> | admit <id> | owner [board] <id> [--live]",
  );
if (!live) console.log("Dry run:", command);
else {
  const result = spawnSync(
    process.execPath,
    [
      "node_modules/wrangler/bin/wrangler.js",
      "d1",
      "execute",
      "star-sling",
      "--remote",
      "--command",
      command,
    ],
    { stdio: "inherit" },
  );
  process.exitCode = result.status ?? 1;
}
