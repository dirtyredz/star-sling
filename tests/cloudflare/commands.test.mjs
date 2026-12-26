import { test } from "node:test";
import assert from "node:assert/strict";
import { join } from "node:path";
import {
  existsSync,
  readFileSync,
  readdirSync,
  mkdirSync,
  writeFileSync,
} from "node:fs";
import { devNull } from "node:os";
import { parse, run } from "../../scripts/cloudflare/run.mjs";
import { wrangler } from "../../scripts/cloudflare/deploy.mjs";
import {
  commit,
  account,
  live,
  staging,
  root,
  checkTree,
  checkConfig,
  config,
  database,
  workspace,
} from "../../scripts/cloudflare/targets.mjs";

let ref;
try {
  ref = commit("7702f68").slice(0, 7);
} catch {
  ref = commit().slice(0, 7);
}
test("closed grammar and offline previews", async () => {
  for (const input of [
    "inventory",
    "bookmark",
    "moderate names",
    "moderate members",
    "moderate devices",
    "moderate delete AB",
    "moderate revoke 3",
    "staging moderate remove 0 AB",
    "staging create",
    "migrate",
    "staging migrate",
    `staging deploy --ref ${ref} --sharing family`,
    "deploy --sharing off",
  ]) {
    assert.match(await run(input.split(" ")), /^Dry run:/);
  }
  for (const bad of [
    "create",
    "deploy",
    "deploy --sharing true",
    "deploy --sharing on --sharing off",
    "deploy --sharing off --ref 7702f68",
    "staging migrate --ref HEAD",
    "staging migrate --ref 1234",
    "staging migrate --ref 1234567 --ref 1234567",
    "inventory --live --live",
    "moderate revoke 0",
    "moderate delete abc",
    "moderate delete A",
    "moderate names --live x",
    "staging sql DROP",
    "staging teardown",
    "bookmark --config x",
    "staging create --name other",
    "inventory --database-id x",
    "export --output relative",
  ])
    assert.throws(() => parse(bad.split(" ")), bad);
  await assert.rejects(run(["staging", "inventory", "--live"]), /Missing STAR/);
});
test("only two script/database pairs, exact tracked config and clean main", () => {
  checkConfig();
  for (const target of [live, staging]) {
    database(target, [live, staging]);
    for (const uuid of [
      "",
      "bad",
      "01234567-1234-1234-1234-123456789abc",
      target === live ? staging.uuid : live.uuid,
    ]) {
      assert.throws(() => database(target, [{ ...target, uuid }]));
      assert.throws(() => config({ ...target, uuid }));
    }
    assert.throws(() => database(target, [target, target]));
    assert.throws(() => config({ ...target, name: "family-hq" }));
    for (const mode of ["off", "on", "family"]) {
      const text = config(target, mode);
      assert.ok(
        text.includes(target.uuid) &&
          text.includes('BOARD_SHARING = "' + mode + '"'),
      );
      assert.equal(text.includes("custom_domain"), target === live);
    }
  }
  for (const text of [
    config(live, "off").replace("star-sling", "family-hq"),
    config(live, "off").replace(live.uuid, staging.uuid),
    config(live, "off") + "[build]",
  ])
    assert.throws(() => checkConfig(text));
  assert.throws(() => checkTree(() => "dirty"));
  assert.throws(() => checkTree((cmd, ref) => ref ?? ""));
  checkTree((cmd) => (cmd === "status" ? "" : "same"));
});
test("Wrangler receives only pinned credentials and fixed config, never echoes streams", (t) => {
  for (const key of [
    "CLOUDFLARE_API_BASE_URL",
    "WRANGLER_LOG_PATH",
    "OP_SERVICE_ACCOUNT_TOKEN",
    "NODE_OPTIONS",
    "CF_API_KEY",
  ]) {
    const old = process.env[key];
    process.env[key] = "poison";
    t.after(() => {
      if (old === undefined) delete process.env[key];
      else process.env[key] = old;
    });
  }
  const work = { file: "config", dir: root };
  const spawn = (exe, args, { env, stdio }) => {
    assert.equal(exe, process.execPath);
    assert.deepEqual(args, [
      join(root, "node_modules/wrangler/bin/wrangler.js"),
      "d1",
      "list",
      "--config=config",
      "--env-file=" + devNull,
    ]);
    assert.equal(env.CLOUDFLARE_API_TOKEN, "test-only");
    assert.equal(env.CLOUDFLARE_ACCOUNT_ID, account);
    assert.equal(env.WRANGLER_WRITE_LOGS, "false");
    assert.equal(env.WRANGLER_SEND_METRICS, "false");
    assert.equal(env.CI, "true");
    assert.ok(!Object.values(env).includes("poison"));
    assert.deepEqual(stdio, ["ignore", "pipe", "pipe"]);
    return { status: 1, stdout: "private", stderr: "signed URL" };
  };
  assert.throws(
    () => wrangler(work, ["d1", "list"], "test-only", spawn),
    /^Error: Wrangler failed$/,
  );
});
test("F2 snapshot is isolated, concurrent and disposable", async () => {
  const plan = parse(`staging migrate --ref ${ref}`.split(" "));
  let dir;
  await workspace(plan, async (work) => {
    dir = work.dir;
    assert.deepEqual(readdirSync(dir).sort(), ["db", "src", "wrangler.toml"]);
    assert.match(
      readFileSync(join(dir, "src/worker/index.ts"), "utf8"),
      /scores/i,
    );
    await workspace(plan, (other) => assert.notEqual(dir, other.dir));
  });
  assert.ok(!existsSync(dir));
});
test("staging deploy verifies bindings, sharing, schedule and 401 without migrations", async () => {
  const calls = [];
  const request = async (url, options) => {
    calls.push(url);
    if (url.startsWith("https://" + staging.host + "/")) return { status: 401 };
    assert.ok(
      url.startsWith(
        "https://api.cloudflare.com/client/v4/accounts/" +
          account +
          "/workers/scripts/" +
          staging.name,
      ),
    );
    if (options.method === "PUT")
      assert.equal(
        JSON.parse(options.body.get("metadata")).bindings[0].id,
        staging.uuid,
      );
    return Response.json({
      success: true,
      result: {
        bindings: [
          { type: "d1", name: "DB", id: staging.uuid },
          { type: "plain_text", name: "BOARD_SHARING", text: "family" },
        ],
        enabled: true,
        schedules: [{ cron: "*/5 * * * *" }],
      },
    });
  };
  const launch = ({ dir }, args, token) => {
    if (args[0] === "d1") {
      assert.deepEqual(args, ["d1", "list", "--json"]);
      return JSON.stringify([staging]);
    }
    assert.equal(token, undefined);
    assert.deepEqual(args.slice(0, 2), ["deploy", "--dry-run"]);
    mkdirSync(join(dir, "bundle"));
    writeFileSync(join(dir, "bundle/index.js"), "fake");
  };
  await run(`staging deploy --ref ${ref} --sharing family --live`.split(" "), {
    request,
    launch,
    token: "fake",
  });
  assert.equal(calls.length, 6);
});

test("unexpected D1 prevents any follow-up operation", async () => {
  for (const uuid of [live.uuid, "11111111-2222-3333-4444-555555555555"]) {
    const calls = [];
    await assert.rejects(
      run(["staging", "moderate", "revoke", "1", "--live"], {
        token: "test-only",
        launch: (_, args) => {
          calls.push(args);
          return JSON.stringify([{ name: staging.name, uuid }]);
        },
      }),
      /mismatched/,
    );
    assert.deepEqual(calls, [["d1", "list", "--json"]]);
  }
});
test("staging create verifies only, and moderation filters unexpected fields", async () => {
  const launch = (_, args) =>
    args[1] === "list"
      ? JSON.stringify([staging])
      : JSON.stringify([
          {
            success: true,
            results: [{ name: "devices", id: 1, token_hash: "hidden" }],
          },
        ]);
  const opts = { launch, token: "test-only" };
  assert.match(
    await run(["staging", "create", "--live"], opts),
    /Verified existing/,
  );
  assert.doesNotMatch(
    await run(["staging", "moderate", "devices", "--live"], opts),
    /hidden|token_hash/,
  );
});

test("no shipped staging entry point creates or deletes resources", async () => {
  const dir = join(root, "scripts/cloudflare");
  for (const name of readdirSync(dir).filter((n) => n.endsWith(".mjs")))
    assert.doesNotMatch(
      readFileSync(join(dir, name), "utf8"),
      /"d1",\s*"(create|delete)"|\[\s*"delete",/,
      name,
    );
  assert.ok(!existsSync(join(dir, "staging.mjs")));
  for (const verb of ["teardown", "delete", "sql", "seed"])
    assert.throws(() => parse(["staging", verb]), /Unknown operation/);
  const calls = [];
  await run(["staging", "create", "--live"], {
    token: "test-only",
    launch: (_, args) => {
      calls.push(args);
      return JSON.stringify([staging]);
    },
  });
  assert.deepEqual(calls, [["d1", "list", "--json"]]);
});

test("a mismatched D1 UUID is refused before any mutation", async () => {
  const uuid = "11111111-2222-3333-4444-555555555555";
  for (const operation of [
    "create",
    "migrate",
    "deploy --sharing off",
    "moderate delete AB",
    "moderate admit 1",
  ]) {
    const calls = [];
    await assert.rejects(
      run(["staging", ...operation.split(" "), "--live"], {
        token: "test-only",
        request: () => assert.fail("request"),
        launch: (_, args) => {
          calls.push(args);
          return JSON.stringify([{ name: staging.name, uuid }]);
        },
      }),
      /mismatched/,
    );
    assert.deepEqual(calls, [["d1", "list", "--json"]], operation);
  }
});
