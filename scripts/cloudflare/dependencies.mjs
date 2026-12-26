import { spawnSync } from "node:child_process";
import { readFileSync } from "node:fs";
import { join } from "node:path";
import { Refusal, requireSafe } from "./targets.mjs";

const manifest = (file) => JSON.parse(readFileSync(file, "utf8"));
const sdk = "@1password/sdk";

function npmCi(cwd) {
  const command = "npm ci --ignore-scripts --no-audit --no-fund";
  return (
    spawnSync(command, { cwd, shell: true, stdio: "inherit" }).status === 0
  );
}

// Installs from the lockfile when the pinned vault SDK is absent or stale.
export function ensureDependencies(dir, log, run = npmCi) {
  const pinned = manifest(join(dir, "package.json")).dependencies[sdk];
  const installed = () => {
    try {
      const file = join(dir, "node_modules", sdk, "package.json");
      return manifest(file).version === pinned;
    } catch {
      return false;
    }
  };
  if (installed()) return;
  log("Install pinned enrollment dependencies");
  if (!run(dir)) throw new Refusal("Could not install enrollment dependencies");
  requireSafe(installed(), "Unexpected enrollment dependencies after install");
}
