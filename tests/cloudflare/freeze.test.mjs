import { test } from "node:test";
import assert from "node:assert/strict";
import { spawnSync } from "node:child_process";
import { randomUUID } from "node:crypto";
import { tmpdir } from "node:os";
import { join } from "node:path";
import { root } from "../../scripts/cloudflare/targets.mjs";

const cli = (script, command) => {
  const env = { ...process.env };
  delete env.STAR_SLING_CF_TOKEN;
  const { status, stdout, stderr } = spawnSync(
    process.execPath,
    [join(root, "scripts", script), ...command.split(" ")],
    { cwd: root, env, encoding: "utf8" },
  );
  return { status, output: stdout + stderr };
};
const file = join(tmpdir(), randomUUID() + ".json");
const version = "5843e909-8443-4137-9477-d5e281025870";

test("every write command is refused", () => {
  const writes = [
    "migrate",
    "deploy --sharing off",
    "rollback " + version,
    "recover --bookmark 0123-abcdef --capture " + file,
    "recover --reapply " + file,
    "moderate remove 0 AB",
    "moderate delete AB",
    "moderate revoke 3",
    "moderate admit 1",
    "moderate unadmit 1",
  ];
  for (const [script, command] of [
    ...[
      ...writes,
      ...writes.map((c) => "staging " + c),
      "migrate --release-0006",
    ].map((c) => ["cloudflare/run.mjs", c + " --live"]),
    ["cloudflare/login.mjs", "--live"],
    ["android/measurement.mjs", "seed emulator-5554 debug x phone"],
    ["android/measurement.mjs", "phone emulator-5554 staging"],
    ["android/measurement.mjs", "wall emulator-5554 staging"],
  ]) {
    const { status, output } = cli(script, command);
    assert.notEqual(status, 0, command);
    assert.match(output, /writes are disabled.*dk-43ef71a7/, command);
  }
});

test("reads pass the freeze", () => {
  for (const command of [
    "inventory",
    "bookmark",
    "versions",
    "create",
    "moderate names",
    "moderate members",
    "moderate reports",
    "moderate devices",
    "export --output " + file,
  ])
    // Staging, so the next stop is the missing token rather than the git check.
    assert.match(
      cli("cloudflare/run.mjs", "staging " + command + " --live").output,
      /Missing STAR_SLING_CF_TOKEN/,
      command,
    );
});
