import { test } from "node:test";
import assert from "node:assert/strict";
import { parse, run } from "../../scripts/cloudflare/run.mjs";
import { migrate } from "../../scripts/cloudflare/data.mjs";
import { rollback } from "../../scripts/cloudflare/deploy.mjs";
import { live, staging, root } from "../../scripts/cloudflare/targets.mjs";
import { readdirSync, readFileSync } from "node:fs";
import { DatabaseSync } from "node:sqlite";
import { rehearse } from "../../scripts/cloudflare/rehearse.mjs";
import { moderate } from "../../scripts/cloudflare/moderate.mjs";
import { join } from "node:path";

const version = "5843e909-8443-4137-9477-d5e281025870";

test("live 0006 needs the explicit release option", () => {
  const applied = readdirSync(join(root, "db/migrations"))
    .sort()
    .filter((name) => !name.startsWith("0006_"))
    .map((name) => ({ name }));
  const query = (sql) =>
    sql.includes("sqlite_master") ? [{ name: "d1_migrations" }] : applied;
  let runs = 0;
  const apply = () => runs++;
  assert.throws(() => migrate(root, false, query, apply), /0006 held/);
  assert.equal(runs, 0);
  migrate(
    root,
    false,
    query,
    apply,
    parse(["migrate", "--release-0006"]).release0006,
  );
  assert.equal(runs, 1);
  assert.ok(!parse(["migrate"]).release0006);
  for (const bad of [
    "staging migrate --release-0006",
    "deploy --release-0006",
    "deploy --sharing off --release-0006",
    "migrate --release-0006 x",
    "migrate --release-0006 --release-0006",
    "restore",
    "restore --bookmark ---",
    "rollback",
    "rollback latest",
    "versions x",
  ])
    assert.throws(() => parse(bad.split(" ")), bad);
});

test("restore and rollback preview offline and run against the pinned target", async () => {
  for (const input of [
    "migrate --release-0006",
    "restore --bookmark 0123-abcdef",
    "rollback " + version,
    "versions",
  ])
    assert.match(await run(input.split(" ")), /^Dry run:/);
  const calls = [];
  const launch = (_, args) => {
    calls.push(args);
    if (args[1] === "list") return JSON.stringify([staging]);
    return JSON.stringify({ previous_bookmark: "4567-abcdef" });
  };
  assert.match(
    await run("staging restore --bookmark 0123-abcdef --live".split(" "), {
      token: "fake",
      launch,
    }),
    /Undo bookmark: 4567-abcdef$/,
  );
  assert.deepEqual(calls.at(-1), [
    "d1",
    "time-travel",
    "restore",
    staging.name,
    "--bookmark=0123-abcdef",
    "--json",
  ]);
});

test("live Worker rollback is refused over migrated data", async () => {
  const sent = [];
  const api = async (path, options) => sent.push([path, options.body]);
  await assert.rejects(
    rollback(live, version, ["board_members"], api),
    /Restore D1/,
  );
  assert.equal(sent.length, 0);
  await rollback(live, version, ["shot_scores"], api);
  assert.equal(sent[0][0], "/workers/scripts/star-sling/deployments");
  assert.deepEqual(JSON.parse(sent[0][1]).versions, [
    { version_id: version, percentage: 100 },
  ]);
});

test("offline rehearsal keeps the inventory and seeds unrevoked devices", () => {
  const dir = join(root, "db/migrations");
  const exported =
    readdirSync(dir)
      .sort()
      .filter((name) => !name.startsWith("0006_"))
      .map((name) => readFileSync(join(dir, name), "utf8"))
      .join("\n") +
    "INSERT INTO shot_scores VALUES('ava','Ava',9);" +
    "INSERT INTO devices(token_hash,last_seen,revoked) VALUES('a',1,0),('b',1,1);";
  const [before, after] = rehearse(exported).split("After 0006");
  assert.match(before, /shot_scores: 1 rows/);
  assert.equal(
    before.match(/shot_scores:.*/)[0],
    after.match(/shot_scores:.*/)[0],
  );
  assert.match(after, /Seeded members 1/);
});

test("raise restores a higher best and never lowers one", () => {
  const db = new DatabaseSync(":memory:");
  try {
    db.exec(
      "CREATE TABLE shot_scores(canonical,name,score); INSERT INTO shot_scores VALUES('ava','Ava',9)",
    );
    for (const [best, expected] of [
      [12, 12],
      [3, 12],
    ]) {
      db.prepare(moderate(["raise", "617661", String(best)])).all();
      assert.equal(
        db.prepare("SELECT score FROM shot_scores").get().score,
        expected,
      );
    }
    for (const bad of ["raise 617661", "raise 617661 10000", "raise ava 3"])
      assert.throws(() => moderate(bad.split(" ")), bad);
  } finally {
    db.close();
  }
});
