import { copyFileSync, mkdirSync, writeFileSync } from "node:fs";
import { provenance, unsigned } from "./contract.mjs";

const { GITHUB_REF_NAME: tag, GITHUB_SHA: commit, GITHUB_RUN_ID: runId, GITHUB_RUN_ATTEMPT: attempt } = process.env;
const source = "src/android/app/build/outputs/apk/release/app-release-unsigned.apk";
const value = provenance(source, tag, commit, runId, attempt);
const dir = `.tmp/stage-${runId}-${attempt}`;
mkdirSync(dir, { recursive: true });
copyFileSync(source, dir + "/" + unsigned);
writeFileSync(dir + "/unsigned.json", JSON.stringify(value, null, 2) + "\n");
