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
    if (path.endsWith("/versions")) {
      result = { id: "v" + (uploads.size + 2) };
      uploads.set(result.id, await options.body.get("index.js").text());
    } else if (options.method === "POST") {
      if (!d1.delayed) {
        serving = JSON.parse(options.body).versions[0].version_id;
        d1.worker = uploads.get(serving).includes("503")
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
    db: baseline(),
    restored: baseline,
    onRead: () => {},
    worker: "old",
  };
  d1.db.exec(migrations(true));
  d1.request = api(d1);
  d1.launch = (_, args) => {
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
const migrated = () => {
  const db = baseline();
  db.exec(migrations(true));
  return db;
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
