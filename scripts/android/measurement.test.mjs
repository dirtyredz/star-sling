import assert from "node:assert/strict";
import { test } from "node:test";
import {
  mkdtempSync,
  writeFileSync,
  unlinkSync,
  rmdirSync,
  mkdirSync,
  readdirSync,
  readFileSync,
  rmSync,
  utimesSync,
} from "node:fs";
import { basename, join } from "node:path";
import { randomUUID } from "node:crypto";
import {
  clientRevision,
  device,
  verify,
  prepare,
  retain,
} from "./measurement.mjs";

const id = "com.dirtyredz.starsling.staging";
const origin = "https://game-services-staging.dirtyredz60.workers.dev";
const serial = "emulator-5554";

test("reject fixture, production and mixed APKs", () => {
  verify(Buffer.from(origin + id), id);
  for (const dex of [
    id,
    origin,
    origin + id + "https://starsling.dirtyredz.com",
  ])
    assert.throws(() => verify(Buffer.from(dex), id));
  assert.throws(() => prepare("main", "."), /Unexpected client/);
});

test("launch only inspected measurement clients with explicit board mode", () => {
  const commands = [];
  const run = (...args) => commands.push(args);
  for (const [target, variant] of [
    ["phone", "staging"],
    [serial, "release"],
  ])
    assert.throws(
      () => device(run, assert.fail, target, variant, "phone"),
      /emulator/,
    );
  assert.throws(
    () =>
      device(
        run,
        () => {
          throw Error("unsafe");
        },
        serial,
        "debug",
        "wall",
      ),
    /unsafe/,
  );
  assert.deepEqual(commands, []);
  for (const mode of ["phone", "wall"]) {
    device(run, run, serial, "staging", mode);
    assert.deepEqual(commands.shift(), [serial, id]);
    const [args] = commands.shift();
    assert.deepEqual(args.slice(-4), [
      id + "/com.dirtyredz.starsling.MainActivity",
      "--ez",
      "com.dirtyredz.starsling.extra.BOARD_MODE",
      String(mode === "wall"),
    ]);
  }
  device(run, assert.fail, serial, "staging", "trace");
  assert.equal(commands[0][0].at(-1), "SlingScores:I");
});

test("provision synthetic legacy preferences via stdin only", (t) => {
  mkdirSync(".tmp", { recursive: true });
  const dir = mkdtempSync(".tmp/seed-");
  const file = join(dir, "devices.json");
  const token = randomUUID() + randomUUID();
  writeFileSync(file, JSON.stringify([{ label: "phone", token }]));
  t.after(() => {
    unlinkSync(file);
    rmdirSync(dir);
  });
  const calls = [];
  const seed = (role) =>
    device(
      (...args) => calls.push(args),
      () => {},
      serial,
      "debug",
      "seed",
      file,
      role,
    );
  assert.throws(() => seed("missing"), /synthetic/);
  seed("phone");
  assert.equal(calls.length, 3);
  for (const [args] of calls) assert.ok(!args.join(" ").includes(token));
  assert.match(calls[2][0].at(-1), /shared_prefs\/device.xml/);
  assert.ok(calls[2][1].includes(token));
});

test("keep only the built APK and remove the build tree on failure", (t) => {
  mkdirSync(".tmp", { recursive: true });
  const dir = mkdtempSync(".tmp/build-");
  t.after(() => rmSync(dir, { recursive: true, force: true }));
  const kept = retain("HEAD", dir, ({ cwd }) => {
    const apk = join(cwd, "app.apk");
    writeFileSync(apk, "apk");
    return apk;
  });
  assert.equal(readFileSync(kept, "utf8"), "apk");
  assert.throws(
    () =>
      retain("HEAD", dir, () => {
        throw Error("build failed");
      }),
    /build failed/,
  );
  assert.deepEqual(readdirSync(dir), [basename(kept)]);
});

test("a successful build prunes only its own APKs older than seven days", (t) => {
  mkdirSync(".tmp", { recursive: true });
  const dir = mkdtempSync(".tmp/prune-");
  t.after(() => rmSync(dir, { recursive: true, force: true }));
  const eightDaysAgo = new Date(Date.now() - 8 * 24 * 60 * 60 * 1000);
  const file = (name, age) => {
    writeFileSync(join(dir, name), name);
    if (age) utimesSync(join(dir, name), age, age);
  };
  file("HEAD-old123.apk", eightDaysAgo);
  file("v0.1.12-old123.apk", eightDaysAgo);
  file("HEAD-new123.apk");
  file("emulator-5554.apk", eightDaysAgo);
  const others = ["HEAD-new123.apk", "emulator-5554.apk"];
  assert.throws(
    () =>
      retain("HEAD", dir, () => {
        throw Error("build failed");
      }),
    /build failed/,
  );
  assert.equal(readdirSync(dir).length, 4);
  const kept = retain("HEAD", dir, ({ cwd }) => {
    const apk = join(cwd, "app.apk");
    writeFileSync(apk, "apk");
    utimesSync(apk, eightDaysAgo, eightDaysAgo);
    return apk;
  });
  assert.deepEqual(readdirSync(dir).sort(), [...others, basename(kept)].sort());
});

test("same-package upgrade candidates use only local approved refs", () => {
  for (const ref of ["HEAD", "cb821ba", "a4c7ba1"])
    assert.equal(clientRevision(ref), ref);
  for (const tag of ["v0.1.1", "v0.1.10", "v0.1.12"])
    assert.equal(clientRevision(tag), "refs/tags/" + tag);
  for (const ref of ["HEAD~1", "v0.1.13", "v0.1.0", "--help"])
    assert.throws(() => clientRevision(ref), /Unexpected client/);
});
