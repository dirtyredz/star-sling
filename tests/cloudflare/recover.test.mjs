import { test } from "node:test";
import assert from "node:assert/strict";
import { mkdtempSync, readdirSync, readFileSync, rmSync } from "node:fs";
import { tmpdir } from "node:os";
import { join } from "node:path";
import { DatabaseSync } from "node:sqlite";
import { run } from "../../scripts/cloudflare/run.mjs";
import { root, staging } from "../../scripts/cloudflare/targets.mjs";

const dir = join(root, "db/migrations");
const migrations = (held) =>
  readdirSync(dir)
    .sort()
    .filter((name) => name.startsWith("0006_") === held)
    .map((name) => readFileSync(join(dir, name), "utf8"))
    .join("\n");

function baseline() {
  const db = new DatabaseSync(":memory:");
  db.exec(migrations(false));
  db.exec(
    "INSERT INTO shot_scores VALUES('ava','Ava',9),('bo','Bo',20);" +
      "INSERT INTO player_pictures VALUES(0,'ava',1,NULL)",
  );
  return db;
}
// A family upload as the Worker writes it: insert, else keep the maximum.
const upload = (db, key, name, score) =>
  db.exec(
    `INSERT INTO shot_scores VALUES('${key}','${name}',${score})
     ON CONFLICT DO UPDATE SET score = max(score,excluded.score)`,
  );
const board = (db) => ({
  scores: db
    .prepare("SELECT name,score FROM shot_scores ORDER BY canonical")
    .all()
    .map((r) => [r.name, r.score]),
  pictures: db
    .prepare(
      "SELECT canonical,coalesce(extra_id,picture_id) AS id FROM player_pictures ORDER BY canonical",
    )
    .all()
    .map((r) => [r.canonical, r.id]),
});

// D1 stand-in: executes the runner's SQL and restores to the baseline.
function remote() {
  const d1 = { db: baseline(), onRead: () => {} };
  d1.db.exec(migrations(true));
  d1.launch = (_, args) => {
    if (args[1] === "list") return JSON.stringify([staging]);
    if (args[1] === "time-travel") {
      assert.deepEqual(args.slice(2), [
        "restore",
        staging.name,
        "--bookmark=0123-abcdef",
        "--json",
      ]);
      d1.db = baseline();
      return JSON.stringify({ previous_bookmark: "4567-abcdef" });
    }
    const sql = args[args.indexOf("--command") + 1];
    let results = [];
    if (sql.startsWith("SELECT")) {
      d1.onRead(sql);
      results = d1.db.prepare(sql).all();
    } else d1.db.exec(sql);
    return JSON.stringify([{ success: true, results }]);
  };
  return d1;
}
const expected = {
  scores: [
    ["Ava", 15],
    ["Bo", 25],
    ["Cy", 7],
  ],
  pictures: [
    ["ava", 14],
    ["cy", 3],
    ["dee", 5],
  ],
};
// Writes made after the bookmark: new name, improved bests, pictures.
function play(db) {
  upload(db, "ava", "Ava", 15);
  upload(db, "bo", "Bo", 25);
  upload(db, "cy", "Cy", 7);
  db.exec(
    "UPDATE player_pictures SET extra_id=14 WHERE canonical='ava';" +
      "INSERT INTO player_pictures VALUES(0,'cy',3,NULL),(0,'dee',5,NULL)",
  );
}
async function scratch(fn) {
  const temp = mkdtempSync(join(tmpdir(), "star-sling-"));
  try {
    await fn(join(temp, "capture.json"));
  } finally {
    rmSync(temp, { recursive: true, force: true });
  }
}
const recover = (d1, ...options) =>
  run(["staging", "recover", ...options, "--live"], {
    token: "fake",
    launch: d1.launch,
  });

test("recovery keeps new names, improved bests and pictures, closed to uploads", () =>
  scratch(async (file) => {
    const d1 = remote();
    play(d1.db);
    let refused = 0;
    d1.onRead = () => {
      // An upload arriving during the capture fails, so the app keeps it queued.
      assert.throws(() => upload(d1.db, "bo", "Bo", 99), /recovery/);
      refused++;
    };
    const result = await recover(
      d1,
      "--bookmark",
      "0123-abcdef",
      "--capture",
      file,
    );
    assert.match(result, /Undo bookmark: 4567-abcdef/);
    assert.ok(refused);
    d1.onRead = () => {};
    assert.deepEqual(board(d1.db), expected);
    // Restoring also lifted the block, and a queued upload now lands.
    upload(d1.db, "bo", "Bo", 99);
    // Re-applying the capture never lowers a best.
    await recover(d1, "--reapply", file);
    assert.equal(board(d1.db).scores[1][1], 99);
  }));

test("a failed capture or restore reopens uploads", () =>
  scratch(async (file) => {
    const d1 = remote();
    const launch = d1.launch;
    d1.launch = (work, args) => {
      if (args[1] === "time-travel") throw Error("offline");
      return launch(work, args);
    };
    await assert.rejects(
      recover(d1, "--bookmark", "0123-abcdef", "--capture", file),
      /offline/,
    );
    upload(d1.db, "bo", "Bo", 99);
    assert.equal(board(d1.db).scores[1][1], 99);
  }));
