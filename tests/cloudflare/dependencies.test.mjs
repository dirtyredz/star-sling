import test from "node:test";
import assert from "node:assert/strict";
import { mkdirSync, mkdtempSync, rmSync, writeFileSync } from "node:fs";
import { tmpdir } from "node:os";
import { join } from "node:path";
import { ensureDependencies } from "../../scripts/cloudflare/dependencies.mjs";

function fixture(t) {
  const dir = mkdtempSync(join(tmpdir(), "enrollment-"));
  t.after(() => rmSync(dir, { recursive: true, force: true }));
  writeFileSync(
    join(dir, "package.json"),
    JSON.stringify({ dependencies: { "@1password/sdk": "1.0.0" } }),
  );
  const install = (version) => {
    mkdirSync(join(dir, "node_modules/@1password/sdk"), { recursive: true });
    writeFileSync(
      join(dir, "node_modules/@1password/sdk/package.json"),
      JSON.stringify({ name: "@1password/sdk", version }),
    );
  };
  return { dir, install };
}
test("missing or stale enrollment dependencies are installed once", (t) => {
  const { dir, install } = fixture(t);
  let runs = 0;
  const run = () => (runs++, install("1.0.0"), true);
  ensureDependencies(dir, () => {}, run);
  ensureDependencies(dir, () => {}, run);
  assert.equal(runs, 1);
  install("0.9.0");
  ensureDependencies(dir, () => {}, run);
  assert.equal(runs, 2);
});
test("a failed or wrong install is refused", (t) => {
  const { dir, install } = fixture(t);
  for (const run of [() => false, () => (install("9.9.9"), true)])
    assert.throws(
      () => ensureDependencies(dir, () => {}, run),
      /enrollment dependencies/i,
    );
});
