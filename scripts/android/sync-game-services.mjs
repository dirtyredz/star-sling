import { execFileSync } from "node:child_process";
import { createHash } from "node:crypto";
import {
  mkdirSync,
  readdirSync,
  readFileSync,
  rmSync,
  writeFileSync,
} from "node:fs";
import { homedir } from "node:os";
import { dirname, join, relative, resolve } from "node:path";
import { fileURLToPath, pathToFileURL } from "node:url";
import { isDeepStrictEqual, parseArgs } from "node:util";

const module = "src/android/game-services";
const imported = ["build.gradle.kts", "src/main"];
const record = "snapshot.json";
export const vendored = fileURLToPath(
  new URL("../../src/android/vendor/game-services", import.meta.url),
);

function git(source, ...args) {
  return execFileSync("git", ["-C", source, ...args], {
    maxBuffer: 64 << 20,
  });
}

/** The commit's importable files as { path: git blob ID }. */
function listSource(source, sha) {
  if (!/^[0-9a-f]{40}$/.test(sha)) throw Error("Expected a full commit SHA");
  const paths = imported.map((path) => `${module}/${path}`);
  const listing = git(source, "ls-tree", "-r", "-z", sha, "--", ...paths);
  const files = {};
  for (const entry of listing.toString().split("\0").filter(Boolean)) {
    const [meta, path] = entry.split("\t");
    files[path.slice(module.length + 1)] = meta.split(" ")[2];
  }
  if (!files["build.gradle.kts"]) throw Error("No Android module at " + sha);
  return files;
}

function listSnapshot(target) {
  const files = {};
  for (const entry of readdirSync(target, {
    recursive: true,
    withFileTypes: true,
  })) {
    if (!entry.isFile()) continue;
    const file = join(entry.parentPath, entry.name);
    const path = relative(target, file).replaceAll("\\", "/");
    if (path === record || path.startsWith("build/")) continue;
    const bytes = readFileSync(file);
    files[path] = createHash("sha1")
      .update(`blob ${bytes.length}\0`)
      .update(bytes)
      .digest("hex");
  }
  return files;
}

export function readRecord(target) {
  return JSON.parse(readFileSync(join(target, record), "utf8"));
}

/** Fails if the snapshot differs from its record, or the record from the source commit. */
export function verifySnapshot(target, source) {
  const { sha, files } = readRecord(target);
  if (!isDeepStrictEqual(listSnapshot(target), files))
    throw Error("Vendored game-services was edited. Sync it from " + sha);
  if (source && !isDeepStrictEqual(listSource(source, sha), files))
    throw Error("Vendored game-services does not match " + sha);
}

export function sync(source, sha, target) {
  const files = listSource(source, sha);
  rmSync(target, { recursive: true, force: true });
  for (const [path, blob] of Object.entries(files)) {
    const file = join(target, path);
    mkdirSync(dirname(file), { recursive: true });
    writeFileSync(file, git(source, "cat-file", "blob", blob));
  }
  writeFileSync(
    join(target, record),
    JSON.stringify({ sha, files }, null, 2) + "\n",
  );
}

if (
  process.argv[1] &&
  import.meta.url === pathToFileURL(process.argv[1]).href
) {
  // The SHA defaults to the recorded one, which reproduces the snapshot.
  const { values, positionals } = parseArgs({
    allowPositionals: true,
    options: {
      check: { type: "boolean", default: false },
      source: {
        type: "string",
        default: join(homedir(), "projects/game-services"),
      },
    },
  });
  const source = resolve(values.source);
  if (!values.check)
    sync(source, positionals[0] ?? readRecord(vendored).sha, vendored);
  verifySnapshot(vendored, source);
  console.log("OK game-services", readRecord(vendored).sha);
}
