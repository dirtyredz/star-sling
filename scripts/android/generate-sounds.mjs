// Synthesizes the game's original effects and music into res/raw. No third-party audio.
// Usage: node scripts/android/generate-sounds.mjs (from anywhere)
import { mkdirSync, writeFileSync } from "node:fs";
import { fileURLToPath } from "node:url";

import { music, musicRate } from "./music.mjs";

const rate = 48000;
const out = fileURLToPath(new URL("../../src/android/app/src/main/res/raw/", import.meta.url));

// A sine tone gliding from one pitch to another, with a soft attack and a fade to silence.
function tone({ from, to = from, at = 0, length, volume = 0.5, overtone = 0.2 }) {
  const samples = new Float64Array(Math.round((at + length) * rate));
  const start = Math.round(at * rate);
  let phase = 0;
  for (let i = start; i < samples.length; i++) {
    const t = (i - start) / (samples.length - start);
    phase += (2 * Math.PI * from * (to / from) ** t) / rate;
    const attack = Math.min(1, (i - start) / (0.005 * rate));
    samples[i] =
      volume * attack * (1 - t) ** 2 * (Math.sin(phase) + overtone * Math.sin(2 * phase));
  }
  return samples;
}

function mix(...parts) {
  const samples = new Float64Array(Math.max(...parts.map((part) => part.length)));
  for (const part of parts) part.forEach((value, i) => (samples[i] += value));
  return samples;
}

function wav(samples, sampleRate) {
  const file = Buffer.alloc(44 + samples.length * 2);
  file.write("RIFF", 0);
  file.writeUInt32LE(36 + samples.length * 2, 4);
  file.write("WAVEfmt ", 8);
  file.writeUInt32LE(16, 16);
  file.writeUInt16LE(1, 20); // PCM
  file.writeUInt16LE(1, 22); // mono
  file.writeUInt32LE(sampleRate, 24);
  file.writeUInt32LE(sampleRate * 2, 28);
  file.writeUInt16LE(2, 32);
  file.writeUInt16LE(16, 34);
  file.write("data", 36);
  file.writeUInt32LE(samples.length * 2, 40);
  samples.forEach((value, i) =>
    file.writeInt16LE(Math.round(Math.max(-1, Math.min(1, value)) * 32767), 44 + i * 2),
  );
  return file;
}

const notes = (pitches, step, last) =>
  mix(
    ...pitches.map((pitch, i) =>
      tone({ from: pitch, at: i * step, length: i === pitches.length - 1 ? last : step * 2 }),
    ),
  );

const sounds = {
  // Springy twang.
  launch: mix(
    tone({ from: 180, to: 520, length: 0.22, overtone: 0.5 }),
    tone({ from: 362, to: 1046, length: 0.14, volume: 0.15 }),
  ),
  // Short bubbly blip; the app raises its pitch along a streak.
  pop: tone({ from: 420, to: 880, length: 0.09, volume: 0.6, overtone: 0.1 }),
  // Gentle falling slide whistle.
  miss: tone({ from: 660, to: 220, length: 0.45, volume: 0.35, overtone: 0.05 }),
  // Rising C major arpeggio.
  level_clear: notes([523.25, 659.25, 783.99, 1046.5], 0.1, 0.35),
  // Longer two-step fanfare.
  new_best: notes([783.99, 783.99, 783.99, 1046.5, 880, 1318.51], 0.11, 0.5),
};

export function renderSounds() {
  const files = new Map();
  for (const [name, samples] of Object.entries(sounds)) {
    files.set(name, wav(samples, rate));
  }
  files.set("music", wav(music(), musicRate));
  return files;
}

if (import.meta.main) {
  mkdirSync(out, { recursive: true });
  for (const [name, file] of renderSounds()) {
    writeFileSync(`${out}${name}.wav`, file);
    console.log(`${name}.wav ${file.length} bytes`);
  }
}
