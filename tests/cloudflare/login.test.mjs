import test from "node:test";
import assert from "node:assert/strict";
import { login, signIn, vaultStore } from "../../scripts/cloudflare/login.mjs";
import { live, staging, account } from "../../scripts/cloudflare/targets.mjs";

test("preview and malformed enrollment never initialize transports", async () => {
  for (const args of [[], ["--open"], ["--live", "--live"]]) {
    const output = [];
    let opened = false;
    const status = await login(
      args,
      (line) => output.push(line),
      () => {
        opened = true;
      },
    );
    assert.equal(opened, false);
    assert.equal(status, args.length ? 1 : 0);
    assert.equal(output.at(-1), args.length ? "FAILED" : "OK");
  }
});
test("only Cloudflare sign-in URL and device code escape the CLI", () => {
  const url = "https://dash.cloudflare.com/oauth2/device";
  // cf 1.0.0 device-flow message. The server chooses the code format.
  for (const code of ["ABCD-EFGH", "WDJBMJHT", "123-456-789"])
    assert.deepEqual(
      signIn(
        "private secret\nTo authorize cf, please visit:\n\n  " +
          url +
          "\n\nand enter the code:\n\n  " +
          code +
          "\n\nYou have 5 minutes.",
      ),
      { url, code },
    );
  assert.equal(signIn("and enter the code:\n\n  ABC").code, undefined);
  assert.equal(
    signIn("https://dash.cloudflare.com.example.test/").url,
    undefined,
  );
});
test("vault item uses the SDK's API credential category", async () => {
  let params;
  const sdk = {
    DesktopAuth: class {},
    ItemCategory: { ApiCredentials: "ApiCredentials" },
    ItemFieldType: { Concealed: "Concealed" },
    createClient: async () => ({
      vaults: { list: async () => [{ id: "v", title: "Agents" }] },
      items: { create: async (value) => (params = value) },
    }),
  };
  await (await vaultStore(sdk)).create("value");
  assert.equal(params.category, "ApiCredentials");
});
async function scenario(failure) {
  const output = [],
    calls = [];
  const id = "a".repeat(32);
  const groups = ["D1 Write", "Individual Workers Editor"].map((name, i) => ({
    id: String(i).repeat(32),
    name,
    is_selectable: failure !== "unavailable",
  }));
  const workers = [live, staging].map((t, i) => ({
    name: t.name,
    id: String(i + 2).repeat(32),
  }));
  let policies;
  const fail = () => {
    throw new Error("private token https://signed");
  };
  const argv = [];
  const cf = async (...args) => {
    argv.push(args.join(" "));
    calls.push(args.slice(0, 3).join(" "));
    if (args[1] === "login") return;
    if (args[1] === "whoami")
      return {
        scopes: failure === "scope" ? [] : ["account_api_tokens:create"],
      };
    if (args[1] === "get")
      return { id: failure === "account" ? "other" : account };
    if (args[2] === "permission-groups") return groups;
    if (args[0] === "workers")
      return failure === "missing" ? workers.slice(0, 1) : workers;
    if (args[0] === "d1")
      return failure === "database" ? [live] : [live, staging];
    if (args[2] === "create") {
      policies = JSON.parse(args.at(-1));
      if (failure === "mint") fail();
      return { id, value: "private token" };
    }
    if (args[2] === "get") {
      const actual = structuredClone(policies);
      if (failure === "broader")
        actual[1].resources = {
          ["com.cloudflare.api.account." + account]: "*",
        };
      if (failure === "wrong id") actual[0].permission_groups[0].id = id;
      return { id, status: "active", policies: actual };
    }
    if (args[2] === "delete" && args[3] === id) {
      if (failure === "cleanup") fail();
      return { id };
    }
    fail();
  };
  const vault = async () => ({
    absent() {
      if (failure === "duplicate") fail();
    },
    create(value) {
      calls.push("write");
      if (failure === "write" || value !== "private token") fail();
      return { id: "new", fields: [{ id: "credential", value }] };
    },
    unique: () => !["cleanup", "readback"].includes(failure),
    remove: (item) => calls.push("remove " + item),
  });
  const status = await login(
    ["--live"],
    (line) => output.push(line),
    () => ({ cf, vault, close: () => calls.push("closed") }),
  );
  assert.equal(calls.at(-1), "closed");
  assert.doesNotMatch(output.join(" "), /private token|signed/);
  assert.equal(status, failure ? 1 : 0, failure);
  assert.equal(output.at(-1), failure ? "FAILED" : "OK");
  return { argv, calls, policies, output };
}
test("exact nested script tags, account D1 and no browser", async () => {
  const { argv, calls, policies } = await scenario();
  assert.match(argv[0], / --no-use-keyring /);
  for (const list of ["workers list", "d1 list"])
    assert.ok(argv.includes(list + " --per-page 100"), list);
  assert.equal(calls[0], "auth login --no-browser");
  const key = "com.cloudflare.api.account." + account;
  assert.deepEqual(
    policies.map((p) => p.resources),
    [
      { [key]: "*" },
      {
        [key]: {
          ["com.cloudflare.edge.worker.script." + "2".repeat(32)]: "*",
          ["com.cloudflare.edge.worker.script." + "3".repeat(32)]: "*",
        },
      },
    ],
  );
  assert.ok(
    calls.includes("write") && !calls.includes("accounts tokens delete"),
  );
});
test("missing capabilities, targets or duplicate item prevent minting", async () => {
  for (const failure of [
    "account",
    "scope",
    "unavailable",
    "missing",
    "database",
    "duplicate",
  ]) {
    const { calls } = await scenario(failure);
    assert.ok(!calls.includes("accounts tokens create"));
  }
});
test("roll back only newly created state, even after revocation failure", async () => {
  for (const failure of [
    "mint",
    "broader",
    "wrong id",
    "write",
    "readback",
    "cleanup",
  ]) {
    const { calls, output } = await scenario(failure);
    assert.equal(calls.includes("accounts tokens delete"), failure !== "mint");
    assert.equal(
      calls.includes("remove new"),
      ["readback", "cleanup"].includes(failure),
    );
    if (failure === "cleanup")
      assert.match(output.join(" "), /Revocation unconfirmed/);
  }
});
