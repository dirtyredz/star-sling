import { spawnSync } from "node:child_process";

const args = process.argv.slice(2);
const live = args.at(-1) === "--live";
if (live) args.pop();
const [action, id] = args;
const list = {
  names:
    "SELECT hex(canonical) AS id,name,score FROM shot_scores ORDER BY name",
  devices:
    "SELECT id,datetime(last_seen,'unixepoch') AS last_seen,revoked FROM devices ORDER BY id",
};
let command;
if (args.length === 1 && Object.hasOwn(list, action)) command = list[action];
if (args.length === 2) {
  if (action === "delete" && /^(?:[A-F0-9]{2}){1,128}$/.test(id))
    command =
      "DELETE FROM player_pictures WHERE board=0 AND hex(canonical)='" +
      id +
      "'; DELETE FROM shot_scores WHERE hex(canonical)='" +
      id +
      "' RETURNING name";
  if (
    action === "revoke" &&
    /^[1-9][0-9]*$/.test(id) &&
    Number.isSafeInteger(Number(id))
  )
    command = "UPDATE devices SET revoked=1 WHERE id=" + id + " RETURNING id";
}
if (!command)
  throw new Error(
    "Expected names | devices | delete <id> | revoke <id> [--live]",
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
