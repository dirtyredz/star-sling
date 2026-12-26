import { account, live, staging, database, requireSafe } from "./targets.mjs";

// A deployed Worker outside Star Sling that the token must not reach.
export const outsider = "family-hq";

const permissions = [{ key: "d1", type: "edit" }];
// Cloudflare's template link fills in the name and D1 only. Workers are picked by hand.
export const templateUrl =
  "https://dash.cloudflare.com/?to=/:account/api-tokens&permissionGroupKeys=" +
  encodeURIComponent(JSON.stringify(permissions)) +
  "&name=Star%20Sling";

// Read-only checks made with the pasted token itself.
export async function probe(token, log, request = fetch) {
  const get = (path) =>
    request("https://api.cloudflare.com/client/v4/accounts/" + account + path, {
      redirect: "error",
      headers: { Authorization: "Bearer " + token },
    });
  const read = async (path, message) => {
    const response = await get(path);
    const body = response.ok ? await response.json() : undefined;
    requireSafe(body?.success === true, message);
    return body.result;
  };
  log("Check the token and account");
  const verified = await read(
    "/tokens/verify",
    "Cloudflare did not accept this as an account API token of the Star Sling account",
  );
  requireSafe(verified.status === "active", "Token is not active");
  requireSafe(
    !verified.expires_on,
    "Token expires. Create one with No expiration.",
  );
  for (const target of [live, staging]) {
    log("Check D1 " + target.name);
    const found = await read(
      "/d1/database/" + target.uuid,
      "Cannot read the D1 database " + target.name + ". Check D1 Edit.",
    );
    database(target, [found]);
    log("Check Worker " + target.name);
    await read(
      "/workers/scripts/" + target.name + "/settings",
      "Cannot reach the Worker " + target.name + ". Check Specified Workers.",
    );
  }
  log("Check that the Worker " + outsider + " is refused");
  const { status } = await get("/workers/scripts/" + outsider + "/settings");
  requireSafe(
    status !== 200,
    "Token reaches the Worker " +
      outsider +
      ". Its Workers access is broader than allowed. Delete it and create it again.",
  );
  requireSafe(
    status === 401 || status === 403,
    "Could not check that " + outsider + " is refused (HTTP " + status + ")",
  );
  log(
    "Not checked: that D1 and Worker access can write, that no other permissions were added, and Workers other than " +
      outsider +
      ". Confirm these on the dashboard's token summary.",
  );
}
