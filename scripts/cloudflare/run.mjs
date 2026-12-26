import { readFileSync, readdirSync } from "node:fs";
import { join } from "node:path";
import {
  account,
  live,
  staging,
  config,
  workspace,
  database,
  requireSafe,
  Refusal,
} from "./targets.mjs";
import { moderate } from "./moderate.mjs";
import { backup, bookmark, exportPath, inventory, pending } from "./data.mjs";
import { deploy, wrangler } from "./deploy.mjs";

export function parse(argv) {
  const args = [...argv];
  const execute = args.at(-1) === "--live";
  if (execute) args.pop();
  const target = args[0] === "staging" ? (args.shift(), staging) : live;
  const verb = args.shift();
  const plan = { target, execute, verb };
  if (verb === "moderate") {
    moderate(args, "preview");
    plan.args = args;
    return plan;
  }
  if (verb === "export" && args.length === 2 && args[0] === "--output") {
    plan.output = exportPath(args[1]);
    return plan;
  }
  if (verb === "deploy" || verb === "migrate") {
    while (args.length >= 2) {
      const [key, value] = args.splice(0, 2);
      if (
        key === "--ref" &&
        target === staging &&
        !plan.ref &&
        /^[a-f\d]{7,40}$/i.test(value)
      )
        plan.ref = value;
      else if (
        key === "--sharing" &&
        verb === "deploy" &&
        !plan.sharing &&
        value
      ) {
        config(target, value);
        plan.sharing = value;
      } else throw new Refusal("Invalid or duplicate option");
    }
    requireSafe(
      verb !== "deploy" || plan.sharing,
      "Deploy requires --sharing off|family|on",
    );
  } else
    requireSafe(
      ["inventory", "bookmark"].includes(verb) ||
        (verb === "create" && target === staging),
      "Unknown operation",
    );
  requireSafe(!args.length, "Unexpected arguments");
  return plan;
}

export async function run(
  argv,
  { token, request = fetch, launch = wrangler } = {},
) {
  const plan = parse(argv);
  const { target, verb, sharing, execute } = plan;
  return workspace(plan, async (work) => {
    const label = [target.name, verb, plan.args?.[0], sharing, work.sha]
      .filter(Boolean)
      .join(" ");
    if (!execute) return "Dry run: " + label;
    requireSafe(
      typeof token === "string" && !!token.trim(),
      "Missing STAR_SLING_CF_TOKEN",
    );
    const api = async (path, options) => {
      const res = await request(
        "https://api.cloudflare.com/client/v4/accounts/" + account + path,
        {
          ...options,
          redirect: "error",
          headers: { Authorization: "Bearer " + token },
        },
      );
      requireSafe(res.ok, "Cloudflare request failed");
      const json = await res.json();
      requireSafe(json.success === true, "Cloudflare operation failed");
      return json.result;
    };
    const remote = (args) => launch(work, args, token);
    const json = (args) => JSON.parse(remote(["d1", ...args, "--json"]));
    const rows = (sql) => {
      const results = json([
        "execute",
        target.name,
        "--remote",
        "--command",
        sql,
      ]);
      requireSafe(
        Array.isArray(results) &&
          results.length &&
          results.every((r) => r.success === true && Array.isArray(r.results)),
        "Invalid D1 response",
      );
      return results.at(-1).results;
    };
    database(target, json(["list"]));
    if (verb === "create")
      return "Verified existing " + target.name + " " + target.uuid;
    if (verb === "bookmark")
      return bookmark(json(["time-travel", "info", target.name]));
    if (verb === "export")
      backup(plan.output, (file) =>
        remote(["d1", "export", target.name, "--remote", "--output=" + file]),
      );
    if (verb === "deploy")
      await deploy(plan, work, (args) => launch(work, args), api, request);
    if (["moderate", "migrate", "inventory"].includes(verb)) {
      const tables = rows(
        "SELECT name FROM sqlite_master WHERE type='table'",
      ).map((r) => r.name);
      if (verb === "inventory") return inventory(tables, rows);
      if (verb === "moderate") {
        const boards = tables.includes("board_members");
        requireSafe(
          boards === tables.includes("removed_names") &&
            boards === tables.includes("board_scores"),
          "Incomplete board schema",
        );
        const result = rows(moderate(plan.args, boards));
        const fields = [
          "id",
          "name",
          "score",
          "picture_id",
          "board",
          "canonical",
          "device_id",
          "reason",
          "last_seen",
          "revoked",
        ];
        return JSON.stringify(result, fields);
      }
      const dir = join(work.dir, "db/migrations");
      const files = Object.fromEntries(
        readdirSync(dir).map((name) => [name, readFileSync(join(dir, name))]),
      );
      requireSafe(
        tables.includes("d1_migrations") ||
          (target === staging && tables.every((t) => t.startsWith("_"))),
        "Missing migration history",
      );
      const history = tables.includes("d1_migrations")
        ? rows("SELECT name FROM d1_migrations ORDER BY id")
        : [];
      if (pending(files, history, target === staging).length)
        remote(["d1", "migrations", "apply", target.name, "--remote"]);
    }
    return label + " OK";
  });
}
if (import.meta.main) {
  try {
    console.log(
      await run(process.argv.slice(2), {
        token: process.env.STAR_SLING_CF_TOKEN,
      }),
    );
  } catch (e) {
    console.error(
      e instanceof Refusal
        ? e.message
        : "Operation failed. Check remote state before retrying.",
    );
    process.exitCode = 1;
  }
}
