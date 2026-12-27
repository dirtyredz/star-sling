import assert from "node:assert/strict";
import { execFileSync } from "node:child_process";
import {
  mkdirSync,
  mkdtempSync,
  readFileSync,
  rmSync,
  writeFileSync,
} from "node:fs";
import { dirname, join } from "node:path";
import { test } from "node:test";
import {
  readRecord,
  sync,
  vendored,
  verifySnapshot,
} from "./sync-game-services.mjs";

test("the vendored library matches its recorded commit", () => {
  assert.match(readRecord(vendored).sha, /^[0-9a-f]{40}$/);
  verifySnapshot(vendored);
});

test("import reproduces the production module and detects drift", (t) => {
  mkdirSync(".tmp", { recursive: true });
  const dir = mkdtempSync(".tmp/sync-");
  t.after(() => rmSync(dir, { recursive: true, force: true }));
  const source = join(dir, "source");
  const target = join(dir, "target");
  const git = (...args) =>
    execFileSync("git", ["-C", source, ...args], { encoding: "utf8" }).trim();
  const write = (path, text) => {
    const file = join(source, "src/android/game-services", path);
    mkdirSync(dirname(file), { recursive: true });
    writeFileSync(file, text);
  };
  const commit = () => {
    git("add", ".");
    git("commit", "-qm", "test");
    return git("rev-parse", "HEAD");
  };
  mkdirSync(source);
  git("init", "-q");
  git("config", "user.name", "test");
  git("config", "user.email", "test@example.invalid");
  write("build.gradle.kts", "plugins {}\n");
  write("src/main/kotlin/A.kt", "class A\n");
  write("src/test/kotlin/ATest.kt", "class ATest\n");
  const first = commit();
  write("src/main/kotlin/A.kt", "class Later\n");
  const second = commit();

  sync(source, first, target);
  const file = join(target, "src/main/kotlin/A.kt");
  assert.equal(readFileSync(file, "utf8"), "class A\n");
  assert.deepEqual(Object.keys(readRecord(target).files), [
    "build.gradle.kts",
    "src/main/kotlin/A.kt",
  ]);
  verifySnapshot(target, source);

  writeFileSync(file, "class Edited\n");
  assert.throws(() => verifySnapshot(target), /was edited/);
  sync(source, first, target);
  writeFileSync(join(target, "src/main/kotlin/B.kt"), "class B\n");
  assert.throws(() => verifySnapshot(target), /was edited/);

  sync(source, first, target);
  const record = join(target, "snapshot.json");
  writeFileSync(record, readFileSync(record, "utf8").replace(first, second));
  assert.throws(() => verifySnapshot(target, source), /does not match/);
});
