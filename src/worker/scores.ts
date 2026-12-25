const limit = 1024;

// RunEngine flies for 3600 ms. The earliest scoring launch is tangent
// to the highest circle reached on the first sweep.
function minimumMs(score: number) {
  if (!score) return 3600;
  const i = score - 1;
  const half =
    (Math.asin((50 - (20 * i) / 29) / (320 + 112 * i)) * 180) / Math.PI;
  return Math.floor(3600 + (32 - half) * 25);
}

export const shots = {
  path: "/v2/scores",
  table: "shot_scores",
  filterNames: true,
  valid(score: number, duration: unknown, fields: number) {
    return (
      fields === 3 &&
      score <= 30 &&
      typeof duration === "number" &&
      Number.isSafeInteger(duration) &&
      duration >= minimumMs(score)
    );
  },
};

export async function submission(request: Request, board: typeof shots) {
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
      !Number.isInteger(data.score) ||
      data.score < 0 ||
      !board.valid(data.score, data.durationMs, Object.keys(data).length)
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
    if (
      board.filterNames &&
      ["fuck", "shit", "bitch", "cunt", "asshole"].includes(letters)
    )
      return 400;
    return { name, score: data.score as number };
  } catch {
    return 400;
  }
}

type Score = { name: string; score: number };

export async function submit(
  db: D1Database,
  table: string,
  { name, score }: Score,
) {
  const row = await db
    .prepare(
      `
    INSERT INTO ${table} (canonical, name, score) VALUES (?, ?, ?)
    ON CONFLICT(canonical) DO UPDATE SET
      name = CASE WHEN excluded.score > score THEN excluded.name ELSE name END,
      score = max(score, excluded.score)
    RETURNING name, score
  `,
    )
    .bind(name.toLowerCase(), name, score)
    .first<Score>();
  if (!row) throw new Error("Missing score");
  return row;
}

export async function standings(db: D1Database, table: string) {
  const { results } = await db
    .prepare(
      `
    SELECT name, score
    FROM ${table} ORDER BY score DESC, canonical ASC
  `,
    )
    .all<Score>();
  return results;
}
