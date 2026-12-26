// Rolls D1 back to a bookmark without losing what was played after it.
import { mkdirSync, readFileSync, writeFileSync } from "node:fs";
import { dirname } from "node:path";
import { exportPath } from "./data.mjs";
import { requireSafe } from "./targets.mjs";

// Uploads fail while these exist, and the apps keep a failed upload queued.
// Restoring rewinds them too, so `hold` must block the time after it.
const blocks = ["shot_scores", "player_pictures"].flatMap((table) =>
  ["INSERT", "UPDATE"].map((verb) => ({
    name: "recover_" + table + "_" + verb.toLowerCase(),
    on: "BEFORE " + verb + " ON " + table,
  })),
);
const close = blocks
  .map(
    ({ name, on }) =>
      `CREATE TRIGGER IF NOT EXISTS ${name} ${on} BEGIN SELECT RAISE(ABORT,'recovery'); END;`,
  )
  .join("\n");
const reopen = blocks
  .map(({ name }) => `DROP TRIGGER IF EXISTS ${name};`)
  .join("\n");

const text = (value) => {
  requireSafe(typeof value === "string" && !!value, "Invalid capture");
  return "CAST(X'" + Buffer.from(value).toString("hex") + "' AS TEXT)";
};
const integer = (value, min, max) => {
  requireSafe(
    Number.isInteger(value) && value >= min && value <= max,
    "Invalid capture",
  );
  return value;
};

// Board 0 by canonical name: adds missing names, only ever raises a best, and
// puts the captured picture back.
function reconcile({ scores, pictures }) {
  requireSafe(
    Array.isArray(scores) && Array.isArray(pictures),
    "Invalid capture",
  );
  return [
    ...scores.map(
      (r) =>
        `INSERT INTO shot_scores(canonical,name,score) VALUES(${text(r.canonical)},${text(r.name)},${integer(r.score, 0, 9999)})
 ON CONFLICT(canonical) DO UPDATE SET name=excluded.name,score=excluded.score WHERE excluded.score>score;`,
    ),
    ...pictures.map((r) => {
      const extra = r.extra_id === null ? "NULL" : integer(r.extra_id, 12, 17);
      return `INSERT INTO player_pictures(board,canonical,picture_id,extra_id) VALUES(0,${text(r.canonical)},${integer(r.picture_id, 0, 11)},${extra})
 ON CONFLICT(board,canonical) DO UPDATE SET picture_id=excluded.picture_id,extra_id=excluded.extra_id;`;
    }),
  ].join("\n");
}

const read = (query) => ({
  scores: query("SELECT canonical,name,score FROM shot_scores"),
  pictures: query(
    "SELECT canonical,picture_id,extra_id FROM player_pictures WHERE board=0",
  ),
});

function reapply(capture, query) {
  const sql = reconcile(capture);
  if (sql) query(sql);
  return (
    "Reapplied " +
    capture.scores.length +
    " names and " +
    capture.pictures.length +
    " pictures"
  );
}

// `hold` puts up the current Worker, which refuses members of a database that
// predates 0006. Nothing can then write between the restore and the reapply,
// however often that is retried, until the old Worker is put back.
export async function recover({ to, capture, from }, query, restore, hold) {
  if (from) return reapply(JSON.parse(readFileSync(from, "utf8")), query);
  const file = exportPath(capture);
  let saved, undo;
  try {
    query(close);
    saved = read(query);
    reconcile(saved);
    mkdirSync(dirname(file), { recursive: true, mode: 0o700 });
    writeFileSync(file, JSON.stringify(saved), { flag: "wx", mode: 0o600 });
    await hold();
    undo = restore(to);
  } catch (error) {
    query(reopen);
    throw error;
  }
  return reapply(saved, query) + ". Undo bookmark: " + undo;
}
