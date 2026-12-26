import { spawnSync } from "node:child_process";
import { readFileSync } from "node:fs";
import { join } from "node:path";
import { Refusal, requireSafe } from "./targets.mjs";

const manifest = (file) => JSON.parse(readFileSync(file, "utf8"));

function installed(dir, name, version) {
  const path = join(dir, "node_modules", name);
  try {
    const pkg = manifest(join(path, "package.json"));
    if (pkg.name === name && pkg.version === version) return { dir: path, pkg };
  } catch {
    // Not installed yet.
  }
}

function npmCi(cwd) {
  const command = "npm ci --ignore-scripts --no-audit --no-fund";
  return (
    spawnSync(command, { cwd, shell: true, stdio: "inherit" }).status === 0
  );
}

// Returns each pinned package, installing from the lockfile when any is absent.
export function ensureDependencies(dir, log, run = npmCi) {
  const pinned = Object.entries(
    manifest(join(dir, "package.json")).dependencies,
  );
  const find = () =>
    pinned.map(([name, version]) => [name, installed(dir, name, version)]);
  let found = find();
  if (found.some(([, pkg]) => !pkg)) {
    log("Install pinned enrollment dependencies");
    if (!run(dir))
      throw new Refusal("Could not install enrollment dependencies");
    found = find();
    requireSafe(
      found.every(([, pkg]) => pkg),
      "Unexpected enrollment dependencies after install",
    );
  }
  return Object.fromEntries(found);
}
