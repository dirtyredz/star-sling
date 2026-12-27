// Rolls D1 back to a bookmark without losing what was played after it.
import { mkdirSync, readFileSync, writeFileSync } from "node:fs";
import { dirname } from "node:path";
import { exportPath, tableNames } from "./data.mjs";
import { Refusal, requireSafe } from "./targets.mjs";

// Uploads fail while these exist, and the apps keep a failed upload queued.
// Restoring rewinds them too, so `hold` must block the time after it.
// Nothing updates family names, so only their inserts need blocking.
const blocks = (...tables) =>
  tables.flatMap((table) =>
    (table === "family_names" ? ["INSERT"] : ["INSERT", "UPDATE"]).map(
      (verb) => ({
        name: "recover_" + table + "_" + verb.toLowerCase(),
        on: "BEFORE " + verb + " ON " + table,
      }),
    ),
  );
const close = (...tables) =>
  blocks(...tables)
    .map(
      ({ name, on }) =>
        `CREATE TRIGGER IF NOT EXISTS ${name} ${on} BEGIN SELECT RAISE(ABORT,'recovery'); END;`,
    )
    .join("\n");
const reopen = blocks("shot_scores", "player_pictures", "family_names")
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

// Adds missing family names on every board. Never respells a name or brings
// back one removed since the capture.
function nameSql(names) {
  requireSafe(Array.isArray(names), "Invalid capture");
  return names
    .map((r) => {
      const board = integer(r.board, 0, Number.MAX_SAFE_INTEGER);
      const key = text(r.canonical);
      return `INSERT INTO family_names(board,canonical,name) SELECT ${board},${key},${text(r.name)}
 WHERE EXISTS (SELECT 1 FROM boards WHERE id=${board})
 AND NOT EXISTS (SELECT 1 FROM removed_names WHERE board=${board} AND canonical=${key})
 ON CONFLICT DO NOTHING;`;
    })
    .join("\n");
}

// Migration 0007 adds the table, so an older database has no names.
const hasNames = (query) => tableNames(query).includes("family_names");

const read = (query, named) => ({
  scores: query("SELECT canonical,name,score FROM shot_scores"),
  pictures: query(
    "SELECT canonical,picture_id,extra_id FROM player_pictures WHERE board=0",
  ),
  names: named ? query("SELECT board,canonical,name FROM family_names") : [],
});

// Captures made before names were recorded have none.
function reapply(capture, query, file, note = "") {
  const sql = reconcile(capture);
  const { names = [] } = capture;
  const added = nameSql(names);
  if (sql) query(sql);
  const done =
    "Reapplied " +
    capture.scores.length +
    " names and " +
    capture.pictures.length +
    " pictures";
  if (!names.length) return done + note;
  // Creating the table here would break the later migration, so stop loudly.
  if (!hasNames(query))
    throw new Refusal(
      `${done}, but NOT ${names.length} family names: this database predates migration 0007. Run migrate, then recover --reapply ${file}${note}`,
    );
  query(added);
  const boards = new Set(query("SELECT id FROM boards").map((r) => r.id));
  const orphans = names.filter((r) => !boards.has(r.board)).length;
  return (
    done +
    ", " +
    (names.length - orphans) +
    " family names" +
    (orphans ? ` (${orphans} on missing boards stay in ${file})` : "") +
    note
  );
}

// `hold` puts up a Worker that refuses every request, so nothing writes between
// the restore and the reapply, however often that is retried. The operator puts
// the real Worker back afterwards.
export async function recover({ to, capture, from }, query, restore, hold) {
  if (from) return reapply(JSON.parse(readFileSync(from, "utf8")), query, from);
  const file = exportPath(capture);
  let saved, undo;
  try {
    query(close("shot_scores", "player_pictures"));
    const named = hasNames(query);
    if (named) query(close("family_names"));
    saved = read(query, named);
    reconcile(saved);
    nameSql(saved.names);
    mkdirSync(dirname(file), { recursive: true, mode: 0o700 });
    writeFileSync(file, JSON.stringify(saved), { flag: "wx", mode: 0o600 });
    await hold();
    undo = restore(to);
  } catch (error) {
    query(reopen);
    throw error;
  }
  return reapply(saved, query, file, ". Undo bookmark: " + undo);
}
