import { execFileSync } from "node:child_process";
import {
  mkdirSync,
  mkdtempSync,
  readFileSync,
  writeFileSync,
  rmSync,
} from "node:fs";
import { dirname, join, resolve } from "node:path";

export const root = resolve(import.meta.dirname, "../..");
export const account = "56ef4f4b38de350ea7be124222d200cc";
export const live = Object.freeze({
  name: "star-sling",
  uuid: "042df20f-2b0c-4933-87b4-bfa70fa54495",
  host: "starsling.dirtyredz.com",
});
export const staging = Object.freeze({
  name: "star-sling-staging",
  uuid: "5d659e2e-718d-4c25-85e0-139f8e42f0dd",
  host: "star-sling-staging.dirtyredz60.workers.dev",
});
// Worker settings shared by the generated config, the upload and its checks.
export const settings = Object.freeze({
  compatibilityDate: "2026-06-01",
  binding: "DB",
  cron: "*/5 * * * *",
  workersDev: (target) => target === staging,
});
export class Refusal extends Error {}
export function requireSafe(ok, message) {
  if (!ok) throw new Refusal(message);
}

export function database(target, rows) {
  const matches = rows.filter(
    (r) => r.name === target.name || r.uuid === target.uuid,
  );
  requireSafe(
    [live, staging].includes(target) &&
      matches.length === 1 &&
      matches[0].name === target.name &&
      matches[0].uuid === target.uuid,
    "Missing, duplicate or mismatched D1. Cannot recreate a pinned UUID.",
  );
}

export function config(target, sharing) {
  requireSafe([live, staging].includes(target), "Unknown Worker or D1");
  if (sharing !== undefined)
    requireSafe(
      ["off", "family", "on"].includes(sharing),
      "Expected --sharing off|family|on",
    );
  return `name = "${target.name}"
main = "src/worker/index.ts"
compatibility_date = "${settings.compatibilityDate}"
workers_dev = ${settings.workersDev(target)}
preview_urls = false
${target === live ? 'routes = [{ pattern = "starsling.dirtyredz.com", custom_domain = true }]\n' : ""}
[[d1_databases]]
binding = "${settings.binding}"
database_name = "${target.name}"
database_id = "${target.uuid}"
migrations_dir = "db/migrations"

[triggers]
crons = ["${settings.cron}"]
${sharing ? '\n[vars]\nBOARD_SHARING = "' + sharing + '"\n' : ""}`;
}
export function checkConfig(
  value = readFileSync(join(root, "wrangler.toml"), "utf8"),
) {
  requireSafe(
    value.replaceAll("\r\n", "\n") === config(live, "off"),
    "Unexpected wrangler.toml",
  );
}
function git(...args) {
  return gitOutput(args).toString("utf8");
}
function gitOutput(args, input) {
  return execFileSync("git", args, {
    cwd: root,
    input,
    stdio: ["pipe", "pipe", "pipe"],
    env: {
      SystemRoot: process.env.SystemRoot,
      PATH: process.env.PATH,
      GIT_NO_REPLACE_OBJECTS: "1",
    },
  });
}
export function checkTree(read = git) {
  requireSafe(
    !read("status", "--porcelain", "--untracked-files=all") &&
      read("rev-parse", "HEAD") ===
        read("rev-parse", "refs/remotes/origin/main"),
    "Live operations require clean HEAD at origin/main",
  );
}
export function commit(ref) {
  if (ref !== undefined)
    requireSafe(/^[a-f0-9]{7,40}$/i.test(ref), "Invalid commit");
  const sha = git(
    "rev-parse",
    "--verify",
    (ref ?? "HEAD") + "^{commit}",
  ).trim();
  requireSafe(
    /^[a-f0-9]{40}$/.test(sha) && sha.startsWith(ref?.toLowerCase() ?? ""),
    "Invalid commit",
  );
  return sha;
}

export async function workspace(plan, fn) {
  checkConfig();
  if (plan.execute && plan.target === live) checkTree();
  const sha = commit(plan.ref);
  const parent = join(root, ".tmp");
  mkdirSync(parent, { recursive: true });
  const dir = mkdtempSync(join(parent, "cloudflare-"));
  try {
    const file = join(dir, "wrangler.toml");
    writeFileSync(file, config(plan.target, plan.sharing));
    if (["deploy", "migrate"].includes(plan.verb) || plan.recovery?.to) {
      const entries = git(
        "ls-tree",
        "-r",
        "-z",
        sha,
        "--",
        "src/worker",
        "db/migrations",
      );
      const sources = entries
        .split("\0")
        .filter(Boolean)
        .map((entry) => {
          const match =
            /^100644 blob ([a-f0-9]{40})\t(src\/worker\/(?:[\w-]+\/)*[\w-]+\.ts|db\/migrations\/\d{4}_[\w-]+\.sql)$/.exec(
              entry,
            );
          requireSafe(match, "Unexpected source file");
          return { id: match[1], name: match[2] };
        });
      let batch = gitOutput(
        ["cat-file", "--batch"],
        sources.map((s) => s.id + "\n").join(""),
      );
      for (const { name, id } of sources) {
        const end = batch.indexOf(10);
        const [hash, type, size] = batch.subarray(0, end).toString().split(" ");
        requireSafe(
          hash === id && type === "blob" && end >= 0,
          "Missing git blob",
        );
        const path = join(dir, name);
        mkdirSync(dirname(path), { recursive: true });
        writeFileSync(path, batch.subarray(end + 1, end + 1 + Number(size)), {
          flag: "wx",
        });
        batch = batch.subarray(end + 2 + Number(size));
      }
    }
    return await fn({ dir, file, sha });
  } finally {
    rmSync(dir, { recursive: true, force: true });
  }
}
