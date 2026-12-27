import { createHash } from "node:crypto";

import {
  chmodSync,
  linkSync,
  existsSync,
  lstatSync,
  mkdirSync,
  mkdtempSync,
  readdirSync,
  readFileSync,
  realpathSync,
  rmSync,
  statSync,
} from "node:fs";
import { resolve, dirname, join, sep, isAbsolute } from "node:path";
import { requireSafe } from "./targets.mjs";

export function exportPath(value) {
  const safe = (ok) =>
    requireSafe(ok, "Use a new absolute private export file outside Git");
  safe(
    typeof value === "string" &&
      isAbsolute(value) &&
      !value.replace(/^[a-z]:[\\/]/i, "").includes(":"),
  );
  if (process.platform === "win32")
    safe(
      /^[a-z]:[\\/]/i.test(value) &&
        !value
          .split(/[\\/]/)
          .some((p) => /[. ]$|^(con|prn|aux|nul|com\d|lpt\d)(\.|$)/i.test(p)),
    );
  const out = resolve(value);
  safe(!lstatSync(out, { throwIfNoEntry: false }));
  for (let dir = dirname(out); ; dir = dirname(dir)) {
    safe(!lstatSync(dir, { throwIfNoEntry: false })?.isSymbolicLink());
    if (existsSync(dir)) {
      const actual = realpathSync.native(dir);
      safe(
        !actual.split(sep).some((p) => p.toLowerCase() === ".git") &&
          !existsSync(join(actual, ".git")) &&
          !(
            existsSync(join(actual, "HEAD")) &&
            existsSync(join(actual, "objects"))
          ),
      );
    }
    if (dir === dirname(dir)) return out;
  }
}

export function backup(output, download) {
  const parent = dirname(exportPath(output));
  mkdirSync(parent, { recursive: true, mode: 0o700 });
  exportPath(output);
  const dir = mkdtempSync(join(parent, ".star-sling-"));
  try {
    const file = join(dir, "backup.sql");
    download(file);
    requireSafe(statSync(file).size > 0, "Empty export");
    chmodSync(file, 0o600);
    linkSync(file, exportPath(output));
  } finally {
    rmSync(dir, { recursive: true, force: true });
  }
}

export function bookmark(result) {
  requireSafe(
    typeof result.bookmark === "string" &&
      /^[a-f0-9]+(?:-[a-f0-9]+)*$/.test(result.bookmark),
    "Invalid bookmark",
  );
  return result.bookmark;
}
const score = (r) => [r.canonical, r.name, r.score];
const tables = {
  scores: score,
  shot_scores: score,
  family_names: (r) => [r.board, r.canonical, r.name],
  board_scores: (r) => [r.board, ...score(r)],
  player_pictures: (r) => [
    r.board ?? 0,
    r.canonical,
    r.extra_id ?? r.picture_id,
  ],
};
export function inventory(present, query) {
  return Object.entries(tables)
    .map(([table, fields]) => {
      if (!present.includes(table)) return table + ": absent";
      const lines = query("SELECT * FROM " + table)
        .map((r) => JSON.stringify(fields(r)))
        .sort();
      return (
        table +
        ": " +
        lines.length +
        " rows, sha256 " +
        createHash("sha256").update(lines.join("\n")).digest("hex")
      );
    })
    .join("\n");
}

const pins = {
  "0004_level_scores.sql":
    "f3bc9c03d116ef171aaa157f7addc7def58825e0e3273d39bb973c5ad480075f",
  "0006_private_boards.sql":
    "4509ec693fd89f4d3dfac7c71745e35f8f293f4163b7cb2a610227bb1708ff9f",
};
// Refuses a pinned migration whose bytes changed. False for unpinned ones.
export function pinned(name, content) {
  if (!Object.hasOwn(pins, name)) return false;
  requireSafe(
    createHash("sha256").update(content).digest("hex") === pins[name],
    "Edited migration pin",
  );
  return true;
}
// Staging recorded these two in the reverse of file order. Live did not.
const swapped = ["0006_private_boards.sql", "0005_widen_player_pictures.sql"];
function fileOrder(history) {
  const at = history.findIndex((row) => row?.name === swapped[0]);
  return at >= 0 && history[at + 1]?.name === swapped[1]
    ? history.toSpliced(at, 2, history[at + 1], history[at])
    : history;
}
export function pending(files, history, allow0006, isStaging) {
  const names = Object.keys(files).sort();
  requireSafe(
    Array.isArray(history) &&
      (isStaging ? fileOrder(history) : history).every(
        (row, i) => typeof row?.name === "string" && row.name === names[i],
      ),
    "Unexpected migration history",
  );
  const todo = names.slice(history.length);
  for (const name of todo) {
    requireSafe(allow0006 || !name.startsWith("0006_"), "0006 held on live");
    if (pinned(name, files[name])) continue;
    const sql = String(files[name]).replace(
      /'(?:[^']|'')*'|--[^\n]*|\/\*[\s\S]*?\*\//g,
      " ",
    );
    requireSafe(
      !/\b(DROP|RENAME|DELETE|REPLACE|TRIGGER)\b|\bCREATE\s+TABLE\s+(IF\s+NOT\s+EXISTS\s+)?\S*_new\b/i.test(
        sql,
      ) &&
        sql
          .split(";")
          .every(
            (s) =>
              !s.trim() ||
              /^(CREATE\s+TABLE|CREATE\s+(UNIQUE\s+)?INDEX|ALTER\s+TABLE\s+\S+\s+ADD\s+COLUMN|INSERT|UPDATE)\b/i.test(
                s.trim(),
              ),
          ),
      "Non-additive pending migration",
    );
  }
  return todo;
}

export const tableNames = (query) =>
  query("SELECT name FROM sqlite_master WHERE type='table'").map((r) => r.name);

export function migrate(source, isStaging, query, apply, release0006) {
  const tables = tableNames(query);
  const dir = join(source, "db/migrations");
  const files = Object.fromEntries(
    readdirSync(dir).map((name) => [name, readFileSync(join(dir, name))]),
  );
  requireSafe(
    tables.includes("d1_migrations") ||
      (isStaging && tables.every((t) => t.startsWith("_"))),
    "Missing migration history",
  );
  const history = tables.includes("d1_migrations")
    ? query("SELECT name FROM d1_migrations ORDER BY id")
    : [];
  if (pending(files, history, isStaging || release0006, isStaging).length)
    apply();
}
