const limit = 1024;

// Unroll the triangular sweep into degrees travelled. Hit windows are
// centred at 32 + 64k. Early balloons can share a pass, while later
// levels can skip whole windows during flight and advance.
function minimumMs(score: number) {
  const speed = (i: number) => 40 + 12 * Math.floor(i / 30);
  let phase = 0;
  let ms = 0;
  for (let i = 0; i < score; i++) {
    const half = 9 - (4 * (i % 30)) / 29;
    const pass = Math.ceil((phase - 32 - half - 1e-8) / 64);
    const waitDegrees = Math.max(0, 32 + 64 * pass - half - phase);
    ms += (waitDegrees * 1000) / speed(i) + 340;
    // RunEngine increments score between flight and advance.
    phase += waitDegrees + 0.18 * speed(i) + 0.16 * speed(i + 1);
  }
  return Math.floor(ms + 180 + 1e-8);
}

export async function submission(request: Request) {
  if (
    request.headers.get("Content-Type")?.split(";")[0].trim().toLowerCase() !==
    "application/json"
  )
    return 415;
  const reader = request.body?.getReader();
  if (!reader) return 400;
  const bytes = new Uint8Array(limit);
  let used = 0;
  try {
    while (true) {
      const { done, value } = await reader.read();
      if (done) break;
      if (used + value.length > limit) {
        await reader.cancel();
        return 413;
      }
      bytes.set(value, used);
      used += value.length;
    }
    const data = JSON.parse(
      new TextDecoder("utf-8", { fatal: true, ignoreBOM: false }).decode(
        bytes.subarray(0, used),
      ),
    );
    if (
      typeof data?.name !== "string" ||
      Object.keys(data).length !== 3 ||
      !Number.isInteger(data.score) ||
      data.score < 0 ||
      data.score > 999 ||
      !Number.isSafeInteger(data.durationMs) ||
      data.durationMs < minimumMs(data.score)
    )
      return 400;
    const name = data.name
      .replace(/^\p{White_Space}+|\p{White_Space}+$/gu, "")
      .normalize("NFC");
    if ([...name].length > 24 || !/^\p{L}+(?:['’-]\p{L}+)*$/u.test(name))
      return 400;
    const letters = name
      .normalize("NFKD")
      .toLowerCase()
      .replace(/[^a-z]/g, "");
    if (["fuck", "shit", "bitch", "cunt", "asshole"].includes(letters))
      return 400;
    return { name, score: data.score as number };
  } catch {
    return 400;
  }
}

type Score = { name: string; score: number };

export async function submit(db: D1Database, { name, score }: Score) {
  const row = await db
    .prepare(
      `
    INSERT INTO scores (canonical, name, score) VALUES (?, ?, ?)
    ON CONFLICT(canonical) DO UPDATE SET
      name = CASE WHEN excluded.score > scores.score THEN excluded.name ELSE scores.name END,
      score = max(scores.score, excluded.score)
    RETURNING name, score
  `,
    )
    .bind(name.toLowerCase(), name, score)
    .first<Score>();
  if (!row) throw new Error("Missing score");
  return row;
}

export async function standings(db: D1Database) {
  const { results } = await db
    .prepare(
      `
    SELECT name, score
    FROM scores ORDER BY score DESC, canonical ASC
  `,
    )
    .all<Score>();
  return results;
}
