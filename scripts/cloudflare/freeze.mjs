// Game-services took over the backend and alone deploys and writes (dk-43ef71a7).
// Each script's command line passes through here. Nothing overrides it.
import { moderate } from "./moderate.mjs";
import { Refusal } from "./targets.mjs";

// Anything not listed here counts as a write.
const reads = ["inventory", "bookmark", "versions", "export", "create"];

export const writes = ({ execute, verb, args }) =>
  execute &&
  !reads.includes(verb) &&
  !(verb === "moderate" && moderate(args, true).startsWith("SELECT"));

export function refuseWrite(write) {
  if (write)
    throw new Refusal(
      "Refused: Star Sling writes are disabled since the game-services takeover (dk-43ef71a7).",
    );
}
