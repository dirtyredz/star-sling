import assert from "node:assert/strict";
import { copyFileSync, mkdirSync, mkdtempSync, readdirSync, rmSync, writeFileSync } from "node:fs";
import { tmpdir } from "node:os";
import { basename, join } from "node:path";
import { test } from "node:test";
import { checkDraftAssets, inputs, outputs, replaceAssets } from "../../src/android/releases/draft-assets.mjs";

function setup(t) {
  const root = mkdtempSync(join(tmpdir(), "draft-assets-"));
  t.after(() => rmSync(root, { recursive: true, force: true }));
  const directory = name => {
    const path = join(root, name);
    mkdirSync(path);
    return path;
  };
  const ci = directory("ci");
  const draft = directory("draft");
  const work = directory("work");
  for (const name of inputs) {
    writeFileSync(join(ci, name), name);
    writeFileSync(join(draft, name), name);
  }
  for (const name of outputs) writeFileSync(join(work, name), name);
  let attempts = 0;
  // Publishes against a fake draft directory; the Nth upload or delete call fails.
  const publish = failAt => {
    let mutations = 0;
    const staged = directory("staged" + ++attempts);
    const checked = directory("checked" + attempts);
    const release = (command, tag, ...args) => {
      if (command === "download") {
        for (const name of readdirSync(draft)) copyFileSync(join(draft, name), join(args[1], name));
        return;
      }
      const failing = ++mutations === failAt;
      if (command === "delete-asset") {
        if (failing) throw new Error("offline");
        rmSync(join(draft, args[0]));
        return;
      }
      const files = args.filter(arg => arg !== "--clobber");
      // A failed upload leaves only the first file behind.
      for (const file of files.slice(0, failing ? 1 : files.length)) copyFileSync(file, join(draft, basename(file)));
      if (failing) throw new Error("offline");
    };
    release("download", "v1.0.0", "-D", staged);
    const names = readdirSync(draft);
    checkDraftAssets(names, staged, ci);
    replaceAssets({ tag: "v1.0.0", names, work, staged, checked, release });
  };
  return { draft, work, publish };
}

// Mutations in order: upload, delete first input, delete second input.
for (const failAt of [1, 2, 3]) {
  test(`retry succeeds after mutation ${failAt} fails`, t => {
    const { draft, publish } = setup(t);
    assert.throws(() => publish(failAt), /offline/);
    publish();
    assert.deepEqual(readdirSync(draft).sort(), [...outputs].sort());
  });
}

test("rejects a changed input, an unknown asset and lost inputs", t => {
  const { draft, publish } = setup(t);
  writeFileSync(join(draft, inputs[0]), "changed");
  assert.throws(() => publish(), /provenance mismatch/);
  writeFileSync(join(draft, inputs[0]), inputs[0]);
  writeFileSync(join(draft, "extra"), "");
  assert.throws(() => publish(), /Unexpected draft/);
  rmSync(join(draft, "extra"));
  rmSync(join(draft, inputs[0]));
  assert.throws(() => publish(), /Unexpected draft/);
});

test("rejects a resumed draft whose signed asset differs", t => {
  const { draft, work, publish } = setup(t);
  assert.throws(() => publish(3), /offline/);
  writeFileSync(join(work, outputs[0]), "other");
  assert.throws(() => publish(), /signed asset mismatch/);
  assert.ok(readdirSync(draft).includes(inputs[1]));
});
