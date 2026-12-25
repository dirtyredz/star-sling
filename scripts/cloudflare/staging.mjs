// Staging Worker and D1 for before/after validation. Synthetic data only: nothing here reads the
// live database. Names are constants and no argument can change them.
import { spawnSync } from "node:child_process";
import { createHash, randomUUID } from "node:crypto";
import { mkdirSync, rmSync, writeFileSync } from "node:fs";
import { devNull } from "node:os";
import { dirname, join, resolve } from "node:path";
import { fileURLToPath } from "node:url";

const NAME = "star-sling-staging";
const LIVE_D1_ID = "042df20f-2b0c-4933-87b4-bfa70fa54495";
const PLACEHOLDER_ID = "00000000-0000-0000-0000-000000000000";
const USAGE =
  "staging.mjs create | migrate | deploy | seed | sql <statement> | teardown [--ref <commit>] [--live]";
const root = resolve(dirname(fileURLToPath(import.meta.url)), "../..");

const args = process.argv.slice(2);
const live = args.at(-1) === "--live";
if (live) args.pop();
let ref;
if (args.at(-2) === "--ref") ref = args.splice(-2)[1];
const [action, statement] = args;
const actions = ["create", "migrate", "deploy", "seed", "sql", "teardown"];
if (
  !actions.includes(action) ||
  args.length !== (action === "sql" ? 2 : 1) ||
  (ref !== undefined && !/^[0-9a-f]{7,40}$/.test(ref))
)
  throw new Error("Usage: " + USAGE);

const {
  CLOUDFLARE_ACCOUNT_ID: account,
  CLOUDFLARE_API_TOKEN: token,
  ...rest
} = process.env;
if (live && (!account || !token))
  throw new Error("Vault credentials missing or invalid");
const work = join(root, ".tmp", "staging");
const source = ref ? join(work, ref) : root;

function run(command, commandArgs, options) {
  const child = spawnSync(command, commandArgs, { cwd: root, ...options });
  if (child.status !== 0) throw new Error("Failed: " + commandArgs.join(" "));
  return child.stdout;
}

function wrangler(commandArgs, { offline = false, capture = false } = {}) {
  const full = [...commandArgs, "--env-file=" + devNull];
  if (!live && !offline) return console.log("Dry run: wrangler", ...full);
  return run(
    process.execPath,
    [join(root, "node_modules/wrangler/bin/wrangler.js"), ...full],
    {
      env: {
        ...rest,
        CI: "true",
        WRANGLER_SEND_METRICS: "false",
        ...(offline
          ? {}
          : { CLOUDFLARE_ACCOUNT_ID: account, CLOUDFLARE_API_TOKEN: token }),
      },
      stdio: ["ignore", capture ? "pipe" : "inherit", "inherit"],
    },
  );
}

// The baseline deploys that commit's Worker and migrations, not the working tree's.
function checkout() {
  rmSync(source, { recursive: true, force: true });
  const paths = String(
    run("git", ["ls-tree", "-r", "--name-only", ref, "--", "src/worker", "db"]),
  );
  for (const path of paths.split("\n").filter(Boolean)) {
    mkdirSync(dirname(join(source, path)), { recursive: true });
    writeFileSync(join(source, path), run("git", ["show", ref + ":" + path]));
  }
}

function databaseId() {
  if (!live) return PLACEHOLDER_ID;
  const list = String(wrangler(["d1", "list", "--json"], { capture: true }));
  const id = JSON.parse(list.slice(list.indexOf("["))).find(
    (database) => database.name === NAME,
  )?.uuid;
  if (!id || id === LIVE_D1_ID)
    throw new Error("Staging database not found; run create first");
  return id;
}

function config() {
  if (ref) checkout();
  const path = (part) => JSON.stringify(join(source, part));
  const file = join(work, "wrangler.toml");
  mkdirSync(work, { recursive: true });
  writeFileSync(
    file,
    `name = "${NAME}"
main = ${path("src/worker/index.ts")}
compatibility_date = "2026-06-01"
workers_dev = true
preview_urls = false

[vars]
BOARD_SHARING = "on"

[[d1_databases]]
binding = "DB"
database_name = "${NAME}"
database_id = "${databaseId()}"
migrations_dir = ${path("db/migrations")}

[triggers]
crons = ["*/5 * * * *"]
`,
  );
  return "--config=" + file;
}

const execute = (sql) =>
  wrangler(["d1", "execute", NAME, "--remote", "--command", sql, config()]);

// Made-up families. Runs on the baseline schema so that 0006 has something to preserve.
function seed() {
  const scores = { Zibby: 41, Quorra: 120, Pimlo: 9, Tavi: 999 };
  const pictures = { Zibby: 0, Quorra: 5, Tavi: 11, Nolo: 7 };
  const devices = ["phone", "wallboard", "stranger"].map((label) => ({
    label,
    token: randomUUID() + randomUUID(),
    revoked: Number(label === "stranger"),
  }));
  const now = Math.floor(Date.now() / 1000);
  const sql = [
    ...devices.map(
      (d) =>
        `INSERT INTO devices(token_hash,last_seen,revoked) VALUES ('${createHash("sha256").update(d.token).digest("hex")}',${now},${d.revoked})`,
    ),
    ...Object.entries(scores).map(
      ([name, score]) =>
        `INSERT INTO shot_scores(canonical,name,score) VALUES ('${name.toLowerCase()}','${name}',${score})`,
    ),
    ...Object.entries(pictures).map(
      ([name, id]) =>
        `INSERT INTO player_pictures(board,canonical,picture_id) VALUES (0,'${name.toLowerCase()}',${id})`,
    ),
  ].join(";\n");
  if (live)
    writeFileSync(
      join(work, "devices.json"),
      JSON.stringify(devices, null, 2),
      { flush: true },
    );
  execute(sql);
}

if (!live) console.log("Dry run only. Nothing remote changes.");
if (action === "create") wrangler(["d1", "create", NAME]);
if (action === "migrate")
  wrangler(["d1", "migrations", "apply", NAME, "--remote", config()]);
if (action === "deploy") {
  const flag = config();
  // Offline bundle check in the dry run; the live deploy prints the workers.dev URL.
  wrangler(["deploy", flag, ...(live ? [] : ["--dry-run"])], {
    offline: !live,
  });
}
if (action === "seed") {
  mkdirSync(work, { recursive: true });
  seed();
}
if (action === "sql") execute(statement);
if (action === "teardown") {
  wrangler(["delete", "--force", config()]);
  wrangler(["d1", "delete", NAME, "--skip-confirmation"]);
  if (live) rmSync(work, { recursive: true, force: true });
}
