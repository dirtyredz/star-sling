import { spawnSync } from "node:child_process";
import { readFileSync } from "node:fs";
import { join } from "node:path";
import { devNull } from "node:os";
import {
  root,
  account,
  live,
  settings,
  requireSafe,
  checkConfig,
} from "./targets.mjs";

export function childEnv(token) {
  const env = {
    CI: "true",
    WRANGLER_SEND_METRICS: "false",
    WRANGLER_WRITE_LOGS: "false",
    CLOUDFLARE_LOAD_DEV_VARS_FROM_DOT_ENV: "false",
  };
  for (const key of [
    "SystemRoot",
    "TEMP",
    "TMP",
    "LOCALAPPDATA",
    "USERPROFILE",
    "HOME",
    "PATH",
  ])
    if (process.env[key]) env[key] = process.env[key];
  if (token)
    Object.assign(env, {
      CLOUDFLARE_ACCOUNT_ID: account,
      CLOUDFLARE_API_TOKEN: token,
    });
  return env;
}
export function wrangler({ dir, file }, args, token, spawn = spawnSync) {
  const result = spawn(
    process.execPath,
    [
      join(root, "node_modules/wrangler/bin/wrangler.js"),
      ...args,
      "--config=" + file,
      "--env-file=" + devNull,
    ],
    {
      cwd: dir,
      env: childEnv(token),
      stdio: ["ignore", "pipe", "pipe"],
      windowsHide: true,
      encoding: "utf8",
      maxBuffer: 64 * 1024 * 1024,
    },
  );
  requireSafe(result.status === 0, "Wrangler failed");
  return result.stdout;
}

export async function versions(target, api) {
  const { deployments } = await api(
    "/workers/scripts/" + target.name + "/deployments",
  );
  return deployments
    .map((d) => {
      const ids = d.versions.map(
        (v) => v.version_id + " " + v.percentage + "%",
      );
      return [d.created_on, ...ids].join(" ");
    })
    .join("\n");
}
// Puts an earlier uploaded version back. The pre-cutover Worker admits every
// installation, so it may serve live only after D1 is back before 0006.
export async function rollback(target, version, tables, api) {
  requireSafe(
    target !== live || !tables.includes("board_members"),
    "Restore D1 before rolling back the live Worker",
  );
  await api("/workers/scripts/" + target.name + "/deployments", {
    method: "POST",
    headers: { "Content-Type": "application/json" },
    body: JSON.stringify({
      strategy: "percentage",
      versions: [{ version_id: version, percentage: 100 }],
    }),
  });
}

// Upload the bundle directly so deployment never reconciles domains or routes.
export async function deploy({ target, sharing }, work, bundle, api, request) {
  const path = "/workers/scripts/" + target.name;
  const check = async (after) => {
    const { bindings } = await api(path + "/settings");
    const databases = bindings.filter((b) => b.type === "d1");
    requireSafe(
      databases.length === 1 &&
        databases[0].name === settings.binding &&
        databases[0].id === target.uuid,
      "Unexpected Worker database",
    );
    if (after)
      requireSafe(
        bindings.some(
          (b) =>
            b.type === "plain_text" &&
            b.name === "BOARD_SHARING" &&
            b.text === sharing,
        ),
        "Sharing verification failed",
      );
  };
  await check(false);
  const out = join(work.dir, "bundle");
  bundle(["deploy", "--dry-run", "--outdir=" + out]);
  const body = new FormData();
  body.set(
    "metadata",
    JSON.stringify({
      main_module: "index.js",
      compatibility_date: settings.compatibilityDate,
      keep_bindings: ["secret_text", "secret_key"],
      bindings: [
        { name: settings.binding, type: "d1", id: target.uuid },
        { name: "BOARD_SHARING", type: "plain_text", text: sharing },
      ],
    }),
  );
  body.set(
    "index.js",
    new Blob([readFileSync(join(out, "index.js"))], {
      type: "application/javascript+module",
    }),
    "index.js",
  );
  await api(path, { method: "PUT", body });
  await check(true);
  const subdomain = await api(path + "/subdomain");
  requireSafe(
    subdomain.enabled === settings.workersDev(target),
    "Unexpected workers.dev setting",
  );
  const { schedules } = await api(path + "/schedules");
  requireSafe(
    schedules.length === 1 && schedules[0].cron === settings.cron,
    "Unexpected cron",
  );
  const denied = await request("https://" + target.host + "/v2/scores", {
    redirect: "error",
  });
  requireSafe(denied.status === 401, "Score endpoint verification failed");
}

if (import.meta.main) {
  if (process.argv.length !== 2) {
    console.error(
      "Offline only. Use run.mjs migrate and run.mjs deploy --sharing off|family|on separately via run_with_secrets.",
    );
    process.exitCode = 1;
  } else {
    checkConfig();
    wrangler({ dir: root, file: join(root, "wrangler.toml") }, [
      "deploy",
      "--dry-run",
    ]);
    console.log("Dry run only. Worker bundle OK.");
  }
}
