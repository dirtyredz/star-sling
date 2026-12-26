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
import { moderate, runModeration } from "./moderate.mjs";
import {
  backup,
  bookmark,
  exportPath,
  inventory,
  migrate,
  tableNames,
} from "./data.mjs";
import { deploy, rollback, versions, wrangler } from "./deploy.mjs";
import { recover } from "./recover.mjs";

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
  if (verb === "restore" && args.length === 2 && args[0] === "--bookmark") {
    plan.bookmark = bookmark({ bookmark: args[1] });
    return plan;
  }
  if (verb === "recover") {
    const [key, value] = args;
    if (key === "--reapply" && args.length === 2) {
      plan.recovery = { from: value };
      return plan;
    }
    if (key === "--bookmark" && args.length === 4 && args[2] === "--capture") {
      const to = bookmark({ bookmark: value });
      plan.recovery = { to, capture: exportPath(args[3]) };
      return plan;
    }
  }
  if (verb === "rollback" && args.length === 1) {
    requireSafe(
      /^[a-f\d]{8}(-[a-f\d]{4}){3}-[a-f\d]{12}$/.test(args[0]),
      "Invalid version",
    );
    plan.version = args[0];
    return plan;
  }
  // The one deliberate lift of the live 0006 hold, for the family cutover.
  if (verb === "migrate" && target === live && args[0] === "--release-0006") {
    plan.release0006 = !!args.shift();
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
      ["inventory", "bookmark", "versions"].includes(verb) ||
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
    const label = [
      target.name,
      verb,
      plan.args?.[0],
      plan.bookmark ?? plan.version ?? plan.recovery?.to,
      plan.release0006 && "release-0006",
      sharing,
      work.sha,
    ]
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
          headers: { ...options?.headers, Authorization: "Bearer " + token },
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
    if (verb === "moderate") return runModeration(plan.args, rows);
    if (verb === "inventory") return inventory(tableNames(rows), rows);
    // Overwrites the whole database. Returns the bookmark that undoes it.
    const restore = (to) =>
      bookmark({
        bookmark: json([
          "time-travel",
          "restore",
          target.name,
          "--bookmark=" + to,
        ]).previous_bookmark,
      });
    if (verb === "restore")
      return label + " OK. Undo bookmark: " + restore(plan.bookmark);
    if (verb === "recover")
      return label + " OK. " + recover(plan.recovery, rows, restore);
    if (verb === "versions") return versions(target, api);
    if (verb === "rollback")
      await rollback(
        target,
        plan.version,
        target === live ? tableNames(rows) : [],
        api,
      );
    if (verb === "migrate")
      migrate(
        work.dir,
        target === staging,
        rows,
        () => remote(["d1", "migrations", "apply", target.name, "--remote"]),
        plan.release0006,
      );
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
