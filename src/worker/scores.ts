const limit = 1024;

// RunEngine starts at -32 degrees. After each hit the sweep must leave
// the window, turn around, and re-enter it, even across a level change.
function minimumMs(score: number) {
  if (!score) return 180;
  const window = (i: number) => 9 - (4 * (i % 30)) / 29;
  let ms = ((32 - window(0)) * 1000) / 40;
  for (let i = 1; i < score; i++) {
    const speed = 40 + 12 * Math.floor(i / 30);
    ms += Math.max(340, ((64 - window(i - 1) - window(i)) * 1000) / speed);
  }
  // Last hit's flight and advance, then the miss's flight.
  return Math.floor(ms + 340 + 180);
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
