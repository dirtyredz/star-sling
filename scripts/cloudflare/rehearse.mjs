// Offline: applies 0006 to an in-memory copy of a private export. Nothing remote.
import { readFileSync } from "node:fs";
import { join } from "node:path";
import { DatabaseSync } from "node:sqlite";
import { inventory, pinned, tableNames } from "./data.mjs";
import { moderate } from "./moderate.mjs";
import { requireSafe, root } from "./targets.mjs";

export function rehearse(exported) {
  const db = new DatabaseSync(":memory:");
  try {
    db.exec(exported);
    const query = (sql) => db.prepare(sql).all();
    const read = () => inventory(tableNames(query), query);
    const before = read();
    const name = "0006_private_boards.sql";
    const migration = readFileSync(join(root, "db/migrations", name));
    requireSafe(pinned(name, migration), "Unpinned migration");
    db.exec(migration.toString("utf8"));
    return [
      "Before 0006",
      before,
      "After 0006",
      read(),
      "Seeded members " + query(moderate(["members"], true)).length,
    ].join("\n");
  } finally {
    db.close();
  }
}

if (import.meta.main)
  console.log(rehearse(readFileSync(process.argv[2], "utf8")));
