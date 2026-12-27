import { createRequire } from "node:module";
import { join } from "node:path";
import { createInterface } from "node:readline";
import { Writable } from "node:stream";
import { pathToFileURL } from "node:url";
import { requireSafe, Refusal } from "./targets.mjs";
import { probe, templateUrl } from "./token.mjs";
import { ensureDependencies } from "./dependencies.mjs";
import { refuseWrite } from "./freeze.mjs";

const title = "Star Sling Cloudflare";
const dependencies = join(import.meta.dirname, "enrollment");

export async function readHidden(
  input = process.stdin,
  output = process.stdout,
) {
  requireSafe(
    input.isTTY,
    "Run in an interactive terminal so the token stays hidden",
  );
  output.write("Paste the token (it stays hidden), then press Enter: ");
  const reader = createInterface({
    input,
    output: new Writable({ write: (chunk, encoding, done) => done() }),
    terminal: true,
    historySize: 0,
  });
  try {
    const value = await new Promise((resolve, reject) => {
      reader.once("close", () => reject(new Refusal("No token entered")));
      reader.question("", resolve);
    });
    return value.trim();
  } finally {
    reader.close();
    output.write("\n");
  }
}

export async function vaultStore(sdk) {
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
  const unique = async (id) => {
    const all = await items();
    return all.length === 1 && all[0].id === id;
  };
  return {
    async absent() {
      requireSafe(
        !(await items()).length,
        "Existing Agents item. Never overwrite.",
      );
    },
    // Returns the new item's id and a check that the vault holds it, once.
    async create(value) {
      const item = await client.items.create({
        vaultId,
        title,
        category: sdk.ItemCategory.ApiCredentials,
        fields: [
          {
            id: "credential",
            title: "credential",
            fieldType: sdk.ItemFieldType.Concealed,
            value,
          },
        ],
      });
      const confirm = async () =>
        !!item.fields?.some(
          (field) => field.id === "credential" && field.value === value,
        ) && (await unique(item.id));
      return { id: item?.id, confirm };
    },
    remove: (id) => client.items.delete(vaultId, id),
  };
}

async function openVault(log) {
  ensureDependencies(dependencies, log);
  const sdkModule = await import(
    pathToFileURL(
      createRequire(join(dependencies, "package.json")).resolve(
        "@1password/sdk",
      ),
    ).href
  );
  return vaultStore(sdkModule.default ?? sdkModule);
}

async function enroll({ vault, read, request }, log) {
  log("Check Agents for an existing item");
  const store = await vault(log);
  await store.absent();
  const token = await read();
  requireSafe(
    /^[\w-]{20,200}$/.test(token),
    "That does not look like a token. Paste only the token value.",
  );
  await probe(token, log, request);
  log("Create concealed Agents credential");
  await store.absent();
  const { id, confirm } = await store.create(token);
  try {
    requireSafe(id && (await confirm()), "Could not confirm unique vault item");
  } catch (error) {
    if (id) {
      try {
        await store.remove(id);
        log("Removed new vault item");
      } catch {
        log("Vault cleanup unconfirmed. Inspect Agents.");
      }
    }
    throw error;
  }
}

export async function login(
  args,
  log = console.log,
  { vault = openVault, read = readHidden, request = fetch } = {},
) {
  try {
    requireSafe(
      !args.length || (args.length === 1 && args[0] === "--live"),
      "Expected login.mjs [--live]",
    );
    if (!args.length) {
      log(
        "Preview only. With --live: check Agents has no item, read the pasted token hidden, check it, create the Agents credential.",
      );
      log("Create the token first (steps in README.md): " + templateUrl);
    } else await enroll({ vault, read, request }, log);
    log("OK");
    return 0;
  } catch (e) {
    log(
      e instanceof Refusal
        ? e.message
        : "Enrollment incomplete. Check the last step and inspect Agents before retrying.",
    );
    log("FAILED");
    return 1;
  }
}
if (import.meta.main) {
  const args = process.argv.slice(2);
  try {
    refuseWrite(args.includes("--live"));
    process.exitCode = await login(args);
  } catch (e) {
    console.log(e.message);
    console.log("FAILED");
    process.exitCode = 1;
  }
}
