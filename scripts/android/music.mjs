// Eight bars at 120 bpm. Each row gives the bass root and plucks by eighth note.
export const musicRate = 16000;
const bars = [
  [48, 76, null, 79, 81, null, 79, 74, null],
  [45, null, 72, 76, null, 79, null, 76, 72],
  [41, 69, null, 72, 76, null, 74, null, 72],
  [43, 71, 74, null, 79, null, null, 74, null],
  [48, 76, null, 79, 81, null, 84, 83, null],
  [45, 81, null, null, 76, 79, null, 72, 76],
  [41, 77, null, 76, 72, null, 69, 72, null],
  [43, 74, 71, null, 67, null, 71, null, 74],
];

export function music() {
  const eighth = musicRate / 4;
  const loop = new Float64Array(bars.length * 8 * eighth);

  function pluck(step, pitch, duration, gain, brightness) {
    const omega = (2 * Math.PI * 440 * 2 ** ((pitch - 69) / 12)) / musicRate;
    const frames = duration * eighth;
    for (let i = 0; i < frames; i++) {
      const phase = i * omega;
      const envelope = Math.min(1, i / 160) * (1 - i / frames) ** 2;
      const tone = Math.sin(phase) + brightness * Math.sin(2 * phase);
      // Carry the pickup's decay across the join.
      loop[(step * eighth + i) % loop.length] += gain * envelope * tone;
    }
  }

  bars.forEach(([root, ...melody], bar) => {
    const start = bar * 8;
    pluck(start, root, 4, 0.055, 0.14);
    pluck(start + 4, root + 7, 4, 0.045, 0.14);
    for (const step of [1, 3, 5, 7]) {
      pluck(start + step, root + 19, 0.8, 0.021, 0.28);
    }
    melody.forEach((pitch, step) => {
      if (pitch !== null) pluck(start + step, pitch, 2.5, 0.046, 0.22);
    });
  });
  return loop;
}
