const limit = 1024;

export async function submission(request: Request) {
  if (Number(request.headers.get("Content-Length")) > limit) return 413;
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
      Object.keys(data).length !== 2 ||
      !Number.isInteger(data.score) ||
      data.score < 0 ||
      data.score > 999
    )
      return 400;
    const name = data.name
      .replace(/^\p{White_Space}+|\p{White_Space}+$/gu, "")
      .normalize("NFC");
    if ([...name].length > 24 || !/^\p{L}+(?:['’-]\p{L}+)*$/u.test(name))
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
    SELECT name, score, rank() OVER (ORDER BY score DESC) AS rank
    FROM scores ORDER BY score DESC, canonical ASC
  `,
    )
    .all<Score & { rank: number }>();
  return results;
}
