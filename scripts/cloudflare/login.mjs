import { spawn } from "node:child_process";
import { readFileSync, rmSync, mkdtempSync, mkdirSync } from "node:fs";
import { join } from "node:path";
import { createRequire } from "node:module";
import { pathToFileURL } from "node:url";
import { isDeepStrictEqual, stripVTControlCharacters } from "node:util";
import {
  account,
  root,
  live,
  staging,
  requireSafe,
  database,
  Refusal,
} from "./targets.mjs";
import { childEnv } from "./deploy.mjs";

const title = "Star Sling Cloudflare";
const idPattern = /^[0-9a-f]{32}$/;
const dependencies = join(import.meta.dirname, "enrollment");
const manifest = (file) => JSON.parse(readFileSync(file, "utf8"));
function installed(name) {
  const dir = join(dependencies, "node_modules", name);
  let pkg;
  try {
    pkg = manifest(join(dir, "package.json"));
  } catch {
    throw new Refusal(
      "Missing pinned " + name + " under scripts/cloudflare/enrollment",
    );
  }
  requireSafe(
    pkg.name === name &&
      pkg.version ===
        manifest(join(dependencies, "package.json")).dependencies[name],
    "Unexpected enrollment dependency version",
  );
  return { dir, pkg };
}

function policies(groups, workers) {
  const key = "com.cloudflare.api.account." + account;
  const policy = (name, resource) => {
    const found = groups.filter((g) => g.name === name);
    requireSafe(
      found.length === 1 &&
        idPattern.test(found[0].id) &&
        found[0].is_selectable === true,
      "Missing selectable " + name,
    );
    return {
      effect: "allow",
      permission_groups: [{ id: found[0].id }],
      resources: { [key]: resource },
    };
  };
  const scripts = {};
  for (const target of [live, staging]) {
    const matches = workers.filter((w) => (w.name ?? w.id) === target.name);
    requireSafe(
      matches.length === 1,
      "Missing or ambiguous " +
        target.name +
        " Worker. Creation requires prohibited product Admin.",
    );
    const tag = matches[0].tag ?? matches[0].id;
    requireSafe(
      typeof tag === "string" && idPattern.test(tag),
      "Invalid Worker tag",
    );
    scripts["com.cloudflare.edge.worker.script." + tag] = "*";
  }
  requireSafe(Object.keys(scripts).length === 2, "Duplicate Worker tag");
  return [
    policy("D1 Write", "*"),
    policy("Individual Workers Editor", scripts),
  ];
}

function verify(token, expected, id) {
  requireSafe(
    token.id === id &&
      token.status === "active" &&
      !token.expires_on &&
      !token.not_before &&
      token.policies.length === expected.length &&
      expected.every((p) =>
        token.policies.some(
          (actual) =>
            actual.effect === p.effect &&
            isDeepStrictEqual(actual.resources, p.resources) &&
            actual.permission_groups.length === 1 &&
            actual.permission_groups[0].id === p.permission_groups[0].id,
        ),
      ),
    "Unexpected token policy",
  );
}

async function enroll({ cf, vault }, log) {
  log("Sign in to Cloudflare");
  await cf(
    "auth",
    "login",
    "--no-browser",
    "--scopes",
    "account:read",
    "account_api_tokens:create",
    "workers_scripts:write",
    "d1:write",
  );
  log("Check token provisioning scope");
  const identity = await cf("auth", "whoami", "--json");
  requireSafe(
    Array.isArray(identity.scopes) &&
      identity.scopes.includes("account_api_tokens:create"),
    "CLI OAuth did not grant account_api_tokens:create",
  );
  log("Check account, permission groups and both targets");
  requireSafe(
    (await cf("accounts", "get")).id === account,
    "Unexpected Cloudflare account",
  );
  const groups = await cf("accounts", "tokens", "permission-groups", "list");
  const expected = policies(groups, await cf("workers", "list"));
  const databases = await cf("d1", "list");
  for (const target of [live, staging]) database(target, databases);
  log("Check Agents for an existing item");
  const store = await vault();
  await store.absent();
  let item, id;
  try {
    log("Create non-expiring account token");
    const created = await cf(
      "accounts",
      "tokens",
      "create",
      "--name",
      title,
      "--policies",
      JSON.stringify(expected),
    );
    requireSafe(
      idPattern.test(created.id),
      "Unknown creation result. Inspect account tokens before retrying.",
    );
    id = created.id;
    log("Verify issued policy");
    verify(await cf("accounts", "tokens", "get", id), expected, id);
    requireSafe(
      typeof created.value === "string" && created.value.length > 0,
      "Token value missing",
    );
    log("Create concealed Agents credential");
    await store.absent();
    item = await store.create(created.value);
    requireSafe(
      item?.id &&
        item.fields?.some(
          (field) => field.id === "credential" && field.value === created.value,
        ) &&
        (await store.unique(item.id)),
      "Could not confirm unique vault item",
    );
  } catch (error) {
    if (id) {
      log("Revoke new token");
      try {
        const deleted = await cf("accounts", "tokens", "delete", id, "--force");
        requireSafe(deleted.id === id, "Deletion unconfirmed");
      } catch {
        log("Revocation unconfirmed. Inspect token " + id);
      }
    }
    if (item?.id) {
      try {
        await store.remove(item.id);
        log("Removed new vault item");
      } catch {
        log("Vault cleanup unconfirmed. Inspect Agents.");
      }
    }
    throw error;
  }
}

async function vault() {
  const sdkModule = await import(
    pathToFileURL(
      createRequire(join(dependencies, "package.json")).resolve(
        "@1password/sdk",
      ),
    ).href
  );
  const sdk = sdkModule.default ?? sdkModule;
  const client = await sdk.createClient({
    auth: new sdk.DesktopAuth("ETCB7LGCDNEP7PUD3FDNS5JXBU"),
    integrationName: "Star Sling enrollment",
    integrationVersion: "1.0.0",
  });
  const matches = (await client.vaults.list()).filter(
    (v) => v.title === "Agents",
  );
  requireSafe(matches.length === 1, "Missing or ambiguous Agents vault");
  const vaultId = matches[0].id;
  const items = async () =>
    (
      await client.items.list(vaultId, {
        type: "ByState",
        content: { active: true, archived: true },
      })
    ).filter((i) => i.title === title);
  return {
    async absent() {
      requireSafe(
        !(await items()).length,
        "Existing Agents item. Never overwrite.",
      );
    },
    async unique(id) {
      const all = await items();
      return all.length === 1 && all[0].id === id;
    },
    create: (value) =>
      client.items.create({
        vaultId,
        title,
        category: sdk.ItemCategory.ApiCredential,
        fields: [
          {
            id: "credential",
            title: "credential",
            fieldType: sdk.ItemFieldType.Concealed,
            value,
          },
        ],
      }),
    remove: (id) => client.items.delete(vaultId, id),
  };
}

export function signIn(output) {
  const clean = stripVTControlCharacters(output);
  const url = clean.match(/https:\/\/dash\.cloudflare\.com\/[\w/?=&.%-]+/)?.[0];
  const code = clean.match(/\b[A-Z0-9]{4}-[A-Z0-9]{4}\b/)?.[0];
  return { url, code };
}

function transport(log) {
  const { dir, pkg } = installed("cf");
  installed("@1password/sdk");
  const cli = join(dir, typeof pkg.bin === "string" ? pkg.bin : pkg.bin.cf);
  const temp = join(root, ".tmp");
  mkdirSync(temp, { recursive: true });
  const profile = mkdtempSync(join(temp, "enroll-"));
  const env = { ...childEnv(), CLOUDFLARE_ACCOUNT_ID: account };
  for (const key of [
    "HOME",
    "USERPROFILE",
    "APPDATA",
    "LOCALAPPDATA",
    "XDG_CONFIG_HOME",
    "XDG_CACHE_HOME",
    "XDG_STATE_HOME",
    "TEMP",
    "TMP",
  ])
    env[key] = profile;
  const cf = (...args) =>
    new Promise((resolve, reject) => {
      const child = spawn(process.execPath, [cli, ...args], {
        env,
        cwd: profile,
        stdio: ["ignore", "pipe", "pipe"],
        windowsHide: true,
        timeout: 300000,
      });
      let stdout = "",
        stderr = "",
        shown = "",
        printed = "";
      const login = args[0] === "auth" && args[1] === "login";
      function show() {
        if (!login) return;
        const { url, code } = signIn(stdout + "\n" + stderr);
        if (url && url !== shown) {
          shown = url;
          log(url);
        }
        if (code && !printed) {
          printed = code;
          log(code);
        }
      }
      child.stdout.on("data", (chunk) => {
        stdout += chunk;
        show();
      });
      child.stderr.on("data", (chunk) => {
        stderr += chunk;
        show();
      });
      child.on("error", reject);
      child.on("close", (status) => {
        if (status !== 0) return reject(new Error("CLI failed"));
        if (args[0] === "auth" && args[1] !== "whoami") return resolve();
        try {
          resolve(JSON.parse(stdout));
        } catch (e) {
          reject(e);
        }
      });
    });
  return {
    cf,
    vault,
    async close() {
      try {
        await cf("auth", "logout");
      } catch {
        throw new Refusal(
          "OAuth logout unconfirmed. Inspect the attended session and existing enrollment before retrying.",
        );
      } finally {
        rmSync(profile, { recursive: true, force: true, maxRetries: 3 });
      }
    },
  };
}

export async function login(args, log = console.log, open = transport) {
  try {
    requireSafe(
      !args.length || (args.length === 1 && args[0] === "--live"),
      "Expected login.mjs [--live]",
    );
    if (!args.length)
      log(
        "Preview only. Print sign-in URL, check both Workers and D1 IDs, mint and verify token, create Agents credential, discard profile.",
      );
    else {
      log("Check pinned enrollment dependencies and isolate OAuth");
      const session = open(log);
      try {
        await enroll(session, log);
      } finally {
        await session.close();
      }
    }
    log("OK");
    return 0;
  } catch (e) {
    log(
      e instanceof Refusal
        ? e.message
        : "Enrollment incomplete. Check the last step and reconcile token and vault state before retrying.",
    );
    log("FAILED");
    return 1;
  }
}
if (import.meta.main) process.exitCode = await login(process.argv.slice(2));
