import { createHash } from "node:crypto";
import { readFileSync } from "node:fs";

export const repo = "dirtyredz/star-sling";
export const unsigned = "star-sling-unsigned.apk";
export const signed = "star-sling.apk";
export const sha256 = file => createHash("sha256").update(readFileSync(file)).digest("hex");

export function provenance(file, tag, commit, runId, attempt) {
  const properties = readFileSync("src/android/app/version.properties", "utf8");
  const versionCode = Number(/^versionCode=(\d+)$/m.exec(properties)?.[1]);
  const versionName = /^versionName=([\d.]+)$/m.exec(properties)?.[1];
  if (!Number.isSafeInteger(versionCode) || versionCode < 1 || tag !== "v" + versionName ||
      !/^v\d+\.\d+\.\d+$/.test(tag) || !/^[a-f0-9]{40}$/.test(commit) ||
      !/^\d+$/.test(runId) || !/^\d+$/.test(attempt)) throw new Error("Invalid release metadata");
  return { repo, tag, commit, runId, attempt, versionCode, versionName, sha256: sha256(file) };
}
