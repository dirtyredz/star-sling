import assert from "node:assert/strict";
import { spawnSync } from "node:child_process";
import { test } from "node:test";

const staging = (...args) =>
  spawnSync(process.execPath, ["scripts/cloudflare/staging.mjs", ...args], {
    encoding: "utf8",
  });

test("dry runs name only staging resources", () => {
  for (const args of [
    ["create"],
    ["migrate"],
    ["seed"],
    ["sql", "SELECT 1"],
    ["teardown"],
  ]) {
    const { status, stdout, stderr } = staging(...args);
    assert.equal(status, 0, stderr);
    assert.match(stdout, /Dry run only/);
    assert.match(stdout, /star-sling-staging/);
    assert.doesNotMatch(stdout, /star-sling(?!-staging)[ "']|042df20f/);
  }
});

test("no argument can name another target", () => {
  for (const args of [
    ["create", "star-sling"],
    ["migrate", "--config=wrangler.toml"],
    ["deploy", "--ref", "--config=x"],
  ])
    assert.notEqual(staging(...args).status, 0);
});
