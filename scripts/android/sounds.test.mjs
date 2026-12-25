import assert from "node:assert/strict";
import { readFileSync } from "node:fs";
import test from "node:test";

const effects = ["launch", "pop", "miss", "level_clear", "new_best"];
function asset(name) {
  return readFileSync(new URL(`../../src/android/app/src/main/res/raw/${name}.wav`, import.meta.url));
}

function checkPcm(file, rate) {
  assert.equal(file.toString("ascii", 0, 4), "RIFF");
  assert.equal(file.readUInt32LE(4), file.length - 8);
  assert.equal(file.toString("ascii", 8, 16), "WAVEfmt ");
  assert.equal(file.readUInt16LE(20), 1);
  assert.equal(file.readUInt16LE(22), 1);
  assert.equal(file.readUInt32LE(24), rate);
  assert.equal(file.readUInt32LE(28), rate * 2);
  assert.equal(file.readUInt16LE(34), 16);
  assert.equal(file.toString("ascii", 36, 40), "data");
  assert.equal(file.readUInt32LE(40), file.length - 44);
}

test("all five effects use 48 kHz mono PCM", () => {
  for (const name of effects) checkPcm(asset(name), 48000);
});

test("music fits one SoundPool sample and leaves room for effects", () => {
  const file = asset("music");
  checkPcm(file, 16000);
  assert.equal(file.length, 44 + 256000 * 2);
  let peak = 0;
  let power = 0;
  for (let i = 44; i < file.length; i += 2) {
    const sample = file.readInt16LE(i) / 32768;
    peak = Math.max(peak, Math.abs(sample));
    power += sample ** 2;
  }
  const rmsDb = 10 * Math.log10(power / 256000);
  assert.ok(Math.abs(rmsDb + 31) <= 2, `RMS ${rmsDb} dBFS`);
  assert.ok(20 * Math.log10(peak) <= -18, `peak ${peak}`);
});

test("regeneration matches all checked-in samples byte for byte", async () => {
  const { renderSounds } = await import("./generate-sounds.mjs");
  const files = renderSounds();
  for (const name of [...effects, "music"]) {
    assert.ok(asset(name).equals(files.get(name)), name);
  }
});
