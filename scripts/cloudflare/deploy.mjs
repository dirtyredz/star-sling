import { spawnSync } from "node:child_process";
import { readFileSync, writeFileSync } from "node:fs";

const flags = process.argv.slice(2);
if (flags.some((flag) => !["--live", "--create"].includes(flag)))
  throw new Error("Expected --live and optionally --create");
const live = flags.includes("--live");
const {
  STAR_SLING_KEY: key,
  CLOUDFLARE_ACCOUNT_ID: account,
  CLOUDFLARE_API_TOKEN: token,
  ...rest
} = process.env;
function wrangler(args, input) {
  const child = spawnSync(
    process.execPath,
    ["node_modules/wrangler/bin/wrangler.js", ...args],
    {
      env: {
        ...rest,
        CI: "true",
        WRANGLER_SEND_METRICS: "false",
        ...(live
          ? { CLOUDFLARE_ACCOUNT_ID: account, CLOUDFLARE_API_TOKEN: token }
          : {}),
      },
      input,
      stdio: ["pipe", "inherit", "inherit"],
    },
  );
  if (child.status !== 0) throw new Error("Wrangler failed");
}

if (!live) {
  console.log("Dry run only. No database, secret or route changes.");
  wrangler(["deploy", "--dry-run"]);
} else {
  if (!account || !token || !key || !/^[!-~]{1,500}$/.test(key))
    throw new Error("Vault credentials missing or invalid");
  const config = readFileSync("wrangler.toml", "utf8");
  const empty = "00000000-0000-0000-0000-000000000000";
  if (config.includes(empty)) {
    if (!flags.includes("--create"))
      throw new Error(
        "Supply a D1 ID or explicitly use --live --create for first deployment",
      );
    const response = await fetch(
      "https://api.cloudflare.com/client/v4/accounts/" +
        encodeURIComponent(account) +
        "/d1/database",
      {
        method: "POST",
        headers: {
          Authorization: "Bearer " + token,
          "Content-Type": "application/json",
        },
        body: JSON.stringify({ name: "star-sling" }),
      },
    );
    const id = (await response.json()).result?.uuid;
    if (!response.ok || !/^[0-9a-f-]{36}$/i.test(id))
      throw new Error("D1 creation failed");
    writeFileSync("wrangler.toml", config.replace(empty, id));
  }
  wrangler(["d1", "migrations", "apply", "star-sling", "--remote"]);
  wrangler(["deploy"]);
  wrangler(["secret", "bulk"], JSON.stringify({ STAR_SLING_KEY: key }));
  const url = "https://starsling.dirtyredz.com/v1/scores";
  const denied = await fetch(url, { redirect: "error" });
  const allowed = await fetch(url, {
    headers: { Authorization: "Bearer " + key },
    redirect: "error",
  });
  if (
    denied.status !== 401 ||
    allowed.status !== 200 ||
    !Array.isArray((await allowed.json()).scores)
  )
    throw new Error("Score endpoint verification failed");
}
