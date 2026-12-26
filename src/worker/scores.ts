const limit = 1024;

// v0.1.1 posts unversioned scores after a full flight.
function minimumMsV011(score: number) {
  if (!score) return 3600;
  const i = score - 1;
  const half =
    (Math.asin((50 - (20 * i) / 29) / (320 + 112 * i)) * 180) / Math.PI;
  return Math.floor(3600 + (32 - half) * 25);
}

// Bound swing and flight independently: earliest tangent and nearest edge.
// Timing 3 is v0.1.2 (70 degrees per second); timing 4 is v0.1.3 (80).
// Only v0.1.2 held a miss for 250 ms; v0.1.3 ends when the arrow leaves.
function minimumMsTimed(score: number, version: 3 | 4) {
  if (!score) return version === 3 ? 250 : 0;
  const i = score - 1;
  const distance = 320 + 106 * i - (10 * i * i) / 29;
  const radius = 50 - (20 * i) / 29;
  const half = (Math.asin(radius / distance) * 180) / Math.PI;
  const swing = ((32 - half) * 1000) / (version === 3 ? 70 : 80);
  return Math.floor(swing + ((distance - radius - 145) * 3600) / 4200);
}

// Timings 5 and 6: the shared ceiling, and 2500 ms per stack actually played.
function validTotal(score: number, duration: number, carried = 0) {
  return score <= 9999 && duration >= Math.floor((score - carried) / 30) * 2500;
}

// Timing 6 (v0.1.5) may start above level 1; only levels played take time.
function validCarried(score: number, duration: number, startLevel: unknown) {
  if (typeof startLevel !== "number" || !Number.isInteger(startLevel))
    return false;
  const carried = 30 * (startLevel - 1);
  return (
    startLevel >= 1 &&
    startLevel <= 334 &&
    score >= carried &&
    validTotal(score, duration, carried)
  );
}

export const shots = {
  path: "/v2/scores",
  valid(
    score: number,
    duration: unknown,
    fields: number,
    version: unknown,
    startLevel: unknown,
  ) {
    if (typeof duration !== "number" || !Number.isSafeInteger(duration))
      return false;
    if (version === 6)
      return fields === 5 && validCarried(score, duration, startLevel);
    if (version === 5) return fields === 4 && validTotal(score, duration);
    const timed = version === 3 || version === 4;
    return (
      (timed ? fields === 4 : version === undefined && fields === 3) &&
      score <= 30 &&
      duration >=
        (timed ? minimumMsTimed(score, version) : minimumMsV011(score))
    );
  },
};

export async function namedBody(request: Request) {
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
    if (typeof data?.name !== "string") return 400;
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
    return { name, key: name.toLowerCase(), data };
  } catch {
    return 400;
  }
}

export async function submission(request: Request) {
  const input = await namedBody(request);
  if (typeof input === "number") return input;
  const { name, key, data } = input;
  if (
    !Number.isInteger(data.score) ||
    data.score < 0 ||
    !shots.valid(
      data.score,
      data.durationMs,
      Object.keys(data).length,
      data.timingVersion,
      data.startLevel,
    )
  )
    return 400;
  return { name, key, score: data.score as number };
}

type Score = { name: string; score: number };

function legacy(row: Score) {
  return { name: row.name, score: Math.min(row.score, 30) };
}

export async function submit(
  db: D1Database,
  { name, key, score }: Score & { key: string },
  totals: boolean,
) {
  const row = await db
    .prepare(
      `
    INSERT INTO shot_scores (canonical, name, score) VALUES (?, ?, ?)
    ON CONFLICT(canonical) DO UPDATE SET
      name = CASE WHEN excluded.score > score THEN excluded.name ELSE name END,
      score = max(score, excluded.score)
    RETURNING name, score
  `,
    )
    .bind(key, name, score)
    .first<Score>();
  if (!row) throw new Error("Missing score");
  return totals ? row : legacy(row);
}

export async function standings(db: D1Database, totals: boolean) {
  const { results } = await db
    .prepare(
      `
    SELECT s.name, s.score, COALESCE(p.extra_id, p.picture_id) AS pictureId
    FROM shot_scores s LEFT JOIN player_pictures p
      ON p.board = 0 AND p.canonical = s.canonical
    ORDER BY s.score DESC, s.canonical ASC
  `,
    )
    .all<Score & { pictureId: number | null }>();
  return results.map(({ name, score, pictureId }) => {
    const row = totals ? { name, score } : legacy({ name, score });
    return pictureId === null ? row : { ...row, pictureId };
  });
}
