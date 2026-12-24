import { join } from "node:path";
import { sha256, unsigned, signed } from "./contract.mjs";

export const inputs = [unsigned, "unsigned.json"];
export const outputs = [signed, "SHA256SUMS"];

function requireAsset(valid, message) {
  if (!valid) throw new Error(message);
}
const matches = (name, a, b) => sha256(join(a, name)) === sha256(join(b, name));

// Unsigned inputs are deleted only after both signed assets are uploaded and verified,
// so a draft missing an input must already hold both outputs.
export function checkDraftAssets(names, staged, ci) {
  requireAsset(new Set(names).size === names.length &&
    names.every(name => inputs.includes(name) || outputs.includes(name)) &&
    (inputs.every(name => names.includes(name)) || outputs.every(name => names.includes(name))),
  "Unexpected draft or assets");
  requireAsset(inputs.every(name => !names.includes(name) || matches(name, ci, staged)),
    "Draft or CI provenance mismatch");
}

export function replaceAssets({ tag, names, work, staged, checked, release }) {
  if (inputs.every(name => names.includes(name))) {
    release("upload", tag, ...outputs.map(name => join(work, name)), "--clobber");
  } else {
    requireAsset(outputs.every(name => matches(name, work, staged)), "Draft signed asset mismatch");
  }
  release("download", tag, "-D", checked);
  requireAsset(outputs.every(name => matches(name, work, checked)), "Download mismatch");
  for (const name of inputs.filter(name => names.includes(name))) release("delete-asset", tag, name, "--yes");
}
