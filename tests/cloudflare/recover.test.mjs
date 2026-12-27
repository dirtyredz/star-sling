import { test } from "node:test";
import assert from "node:assert/strict";
import {
  mkdirSync,
  mkdtempSync,
  readdirSync,
  readFileSync,
  rmSync,
  writeFileSync,
} from "node:fs";
import { tmpdir } from "node:os";
import { join } from "node:path";
import { DatabaseSync } from "node:sqlite";
import { run } from "../../scripts/cloudflare/run.mjs";
import { tableNames } from "../../scripts/cloudflare/data.mjs";
import { rollback } from "../../scripts/cloudflare/deploy.mjs";
import { live, root, staging } from "../../scripts/cloudflare/targets.mjs";

const dir = join(root, "db/migrations");
const migrations = (...prefixes) =>
  readdirSync(dir)
    .sort()
    .filter((name) => prefixes.some((prefix) => name.startsWith(prefix)))
    .map((name) => readFileSync(join(dir, name), "utf8"))
    .join("\n");

function baseline() {
  const db = new DatabaseSync(":memory:");
  db.exec(migrations("0001", "0002", "0003", "0004", "0005"));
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

const migrated = () => {
  const db = baseline();
  db.exec(migrations("0006"));
  return db;
};
const withNames = () => {
  const db = migrated();
  db.exec(migrations("0007"));
  return db;
};
const addName = (db, key, name) =>
  db.exec(`INSERT INTO family_names VALUES(0,'${key}','${name}')`);
const names = (db) =>
  db
    .prepare("SELECT name FROM family_names ORDER BY canonical")
    .all()
    .map((r) => r.name);

// The maintenance Worker refuses everything. The old one writes to any schema.
function familyEdit(d1) {
  if (d1.worker === "maintenance") return false;
  d1.db.exec(
    "UPDATE player_pictures SET extra_id=16 WHERE board=0 AND canonical='ava'",
  );
  return true;
}
const pictureOf = (d1, key) => new Map(board(d1.db).pictures).get(key);

// The Cloudflare API. An upload serves at once unless activation is delayed.
const api = (d1) => {
  const uploads = new Map();
  let serving = "v1";
  return async (url, options) => {
    const path = String(url);
    let result = {};
    // The deploy check's unauthenticated request.
    if (path.endsWith("/v2/scores")) return { status: 401 };
    if (path.endsWith("/settings"))
      result = {
        bindings: [
          { type: "d1", name: "DB", id: staging.uuid },
          { type: "plain_text", name: "BOARD_SHARING", text: "family" },
        ],
      };
    else if (path.endsWith("/subdomain")) result = { enabled: true };
    else if (path.endsWith("/schedules"))
      result = { schedules: [{ cron: "*/5 * * * *" }] };
    else if (options.method === "PUT") {
      serving = "deployed";
      d1.worker = "family";
    } else if (path.endsWith("/versions")) {
      result = { id: "v" + (uploads.size + 2) };
      uploads.set(result.id, await options.body.get("index.js").text());
    } else if (options.method === "POST") {
      if (!d1.delayed) {
        serving = JSON.parse(options.body).versions[0].version_id;
        d1.worker = uploads.get(serving)?.includes("503")
          ? "maintenance"
          : "old";
      }
    } else {
      const versions = [{ version_id: serving, percentage: 100 }];
      result = { deployments: [{ versions }] };
    }
    return { ok: true, json: async () => ({ success: true, result }) };
  };
};

// D1 stand-in: executes the runner's SQL and restores to the baseline.
function remote() {
  const d1 = {
    db: migrated(),
    restored: baseline,
    onRead: () => {},
    worker: "old",
  };
  d1.db.exec(migrations("0007"));
  d1.request = api(d1);
  d1.launch = (work, args) => {
    if (args[0] === "deploy") {
      const out = args.find((a) => a.startsWith("--outdir=")).slice(9);
      mkdirSync(out, { recursive: true });
      writeFileSync(join(out, "index.js"), "export default {}");
      return "";
    }
    if (args[1] === "migrations") return apply(d1.db, work.dir);
    if (args[1] === "list") return JSON.stringify([staging]);
    if (args[1] === "time-travel") {
      assert.deepEqual(args.slice(2), [
        "restore",
        staging.name,
        "--bookmark=0123-abcdef",
        "--json",
      ]);
      d1.db = d1.restored();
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
// Wrangler's migration history, for the runbook's `migrate` steps.
function withHistory(db, below = "9") {
  db.exec("CREATE TABLE d1_migrations(id INTEGER PRIMARY KEY, name TEXT)");
  const insert = db.prepare("INSERT INTO d1_migrations(name) VALUES(?)");
  for (const name of readdirSync(dir).sort())
    if (name < below) insert.run(name);
  return db;
}
function apply(db, source) {
  const applied = db
    .prepare("SELECT name FROM d1_migrations")
    .all()
    .map((r) => r.name);
  const from = join(source, "db/migrations");
  for (const name of readdirSync(from).sort()) {
    if (applied.includes(name)) continue;
    db.exec(readFileSync(join(from, name), "utf8"));
    db.prepare("INSERT INTO d1_migrations(name) VALUES(?)").run(name);
  }
  return "";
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
    request: d1.request,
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

// Edits the picture just before each replay reaches D1.
function editDuringReplay(d1, lose = 0) {
  const launch = d1.launch;
  let restored = false;
  const accepted = [];
  d1.launch = (work, args) => {
    if (args[1] === "time-travel") restored = true;
    else if (restored && args[1] === "execute") {
      accepted.push(familyEdit(d1));
      if (lose-- > 0) throw Error("offline");
    }
    return launch(work, args);
  };
  return accepted;
}
// Each edit was refused (the app keeps it queued) or it survived.
const kept = (d1, accepted) => {
  if (accepted.includes(true)) assert.equal(pictureOf(d1, "ava"), 16);
};

for (const [mark, restored] of [
  ["before 0006", baseline],
  ["after 0006", migrated],
])
  test("an edit during replay is not overwritten, bookmark " + mark, () =>
    scratch(async (file) => {
      const d1 = remote();
      d1.restored = restored;
      play(d1.db);
      // The first replay is lost, so it has to be retried with --reapply.
      const accepted = editDuringReplay(d1, 1);
      await assert.rejects(
        recover(d1, "--bookmark", "0123-abcdef", "--capture", file),
        /offline/,
      );
      await recover(d1, "--reapply", file);
      assert.equal(accepted.length, 2);
      kept(d1, accepted);
    }),
  );

test("nothing is restored while the old Worker may still be serving", () =>
  scratch(async (file) => {
    const d1 = remote();
    d1.delayed = true;
    play(d1.db);
    const accepted = editDuringReplay(d1);
    await recover(d1, "--bookmark", "0123-abcdef", "--capture", file).catch(
      (e) => assert.match(e.message, /not confirmed/),
    );
    kept(d1, accepted);
    // Nothing was restored, and uploads are open again.
    upload(d1.db, "bo", "Bo", 99);
    assert.deepEqual(board(d1.db).scores[1], ["Bo", 99]);
  }));

test("nothing is restored when another deploy replaced the maintenance Worker", () =>
  scratch(async (file) => {
    const d1 = remote();
    const { request, launch } = d1;
    let uploaded = false;
    let restores = 0;
    d1.request = async (url, options) => {
      uploaded ||= options.body instanceof FormData;
      const response = await request(url, options);
      if (!uploaded || options.method || !String(url).endsWith("/deployments"))
        return response;
      const json = await response.json();
      json.result.deployments[0].versions[0].version_id = "third";
      return { ok: true, json: async () => json };
    };
    d1.launch = (work, args) => {
      if (args[1] === "time-travel") restores++;
      return launch(work, args);
    };
    await recover(d1, "--bookmark", "0123-abcdef", "--capture", file).catch(
      (e) => assert.match(e.message, /not confirmed/),
    );
    assert.equal(restores, 0);
  }));

const restoreArgs = (file) => ["--bookmark", "0123-abcdef", "--capture", file];

test("family names added after the bookmark survive recover and reapply", () =>
  scratch(async (file) => {
    const d1 = remote();
    d1.restored = () => {
      const db = withNames();
      // Spelled differently at the bookmark, and left as it is.
      addName(db, "pip", "PIP");
      return db;
    };
    addName(d1.db, "pip", "Pip");
    addName(d1.db, "nia", "Nia");
    let refused = 0;
    d1.onRead = (sql) => {
      if (!sql.includes("FROM family_names")) return;
      assert.throws(() => addName(d1.db, "late", "Late"), /recovery/);
      refused++;
    };
    const result = await recover(d1, ...restoreArgs(file));
    assert.match(result, /2 family names. Undo bookmark/);
    assert.equal(refused, 1);
    d1.onRead = () => {};
    assert.deepEqual(names(d1.db), ["Nia", "PIP"]);
    await recover(d1, "--reapply", file);
    assert.deepEqual(names(d1.db), ["Nia", "PIP"]);
    // A removal made after the capture holds.
    d1.db.exec(
      "DELETE FROM family_names WHERE canonical='nia';" +
        "INSERT INTO removed_names VALUES(0,'nia')",
    );
    await recover(d1, "--reapply", file);
    assert.deepEqual(names(d1.db), ["PIP"]);
  }));

for (const [mark, restored] of [
  ["0006", baseline],
  ["0007", migrated],
])
  test("a restore to before " + mark + " keeps names until migrated", () =>
    scratch(async (file) => {
      const d1 = remote();
      d1.restored = restored;
      play(d1.db);
      addName(d1.db, "nia", "Nia");
      await assert.rejects(
        recover(d1, ...restoreArgs(file)),
        /NOT 1 family names.*recover --reapply.*Undo bookmark: 4567-abcdef/,
      );
      // Scores and pictures are back regardless.
      assert.deepEqual(board(d1.db), expected);
      if (mark === "0006") d1.db.exec(migrations("0006"));
      d1.db.exec(migrations("0007"));
      await recover(d1, "--reapply", file);
      assert.deepEqual(names(d1.db), ["Nia"]);
    }),
  );

test("a database without 0007 and a capture without names still recover", () =>
  scratch(async (file) => {
    const d1 = remote();
    d1.db = migrated();
    d1.restored = migrated;
    assert.match(await recover(d1, ...restoreArgs(file)), /Undo bookmark/);
    const old = JSON.parse(readFileSync(file, "utf8"));
    delete old.names;
    writeFileSync(file, JSON.stringify(old));
    d1.db = withNames();
    assert.match(await recover(d1, "--reapply", file), /Reapplied 2 names/);
  }));

// The F3 runbook's section D, run on staging. The live rollback guard is
// checked against the same database.
const operate = (d1, command) =>
  run(["staging", ...command.split(" "), "--live"], {
    token: "fake",
    launch: d1.launch,
    request: d1.request,
  });
const liveRollback = (d1) =>
  rollback(
    live,
    release1,
    tableNames((sql) => d1.db.prepare(sql).all()),
    async () => {},
  );
const release1 = "cde1be8d-341b-405f-aa45-a74fa8525af8";

// A 0007 database restored to `mark`, with play and a family name since.
async function restoreTo(mark, file) {
  const d1 = remote();
  d1.db = withHistory(withNames());
  d1.restored = mark;
  play(d1.db);
  addName(d1.db, "nia", "Nia");
  const result = await recover(d1, ...restoreArgs(file)).catch(
    (e) => e.message,
  );
  assert.equal(d1.worker, "maintenance");
  return { d1, result };
}
async function forward(d1, file) {
  await operate(d1, "migrate");
  await recover(d1, "--reapply", file);
  await operate(d1, "deploy --sharing family");
  assert.equal(d1.worker, "family");
  assert.deepEqual(names(d1.db), ["Nia"]);
  assert.deepEqual(board(d1.db), expected);
}

test("runbook D2: before 0006 the old Worker serves, names replay later", () =>
  scratch(async (file) => {
    const mark = () => withHistory(baseline(), "0006_");
    const { d1, result } = await restoreTo(mark, file);
    assert.match(result, /NOT 1 family names/);
    await liveRollback(d1);
    await operate(d1, "rollback " + release1);
    assert.equal(d1.worker, "old");
    assert.deepEqual(board(d1.db), expected);
    await forward(d1, file);
  }));

for (const [schema, mark] of [
  ["0006", () => withHistory(migrated(), "0007_")],
  ["0007", () => withHistory(withNames())],
])
  test("runbook D3: a " + schema + " restore ends on a deployed Worker", () =>
    scratch(async (file) => {
      const { d1, result } = await restoreTo(mark, file);
      assert.match(result, schema === "0006" ? /NOT 1 family/ : /1 family/);
      await assert.rejects(liveRollback(d1), /Restore D1/);
      await forward(d1, file);
    }),
  );
