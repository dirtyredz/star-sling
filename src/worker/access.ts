export async function hash(value: string) {
  const bytes = await crypto.subtle.digest(
    "SHA-256",
    new TextEncoder().encode(value),
  );
  return Array.from(new Uint8Array(bytes), (b) =>
    b.toString(16).padStart(2, "0"),
  ).join("");
}

export async function allowed(
  db: D1Database,
  bucket: string,
  minute: number,
  limit: number,
  window = 1,
) {
  return !!(await db
    .prepare(
      `
    INSERT INTO limits_by_window VALUES (?, ?, 1)
    ON CONFLICT(bucket) DO UPDATE SET hits = hits + 1
    WHERE hits < ? RETURNING hits
  `,
    )
    .bind(minute + ":" + bucket, minute + window, limit)
    .first());
}

export async function access(
  db: D1Database,
  request: Request,
  register: boolean,
) {
  const now = Math.floor(Date.now() / 1000);
  const minute = Math.floor(now / 60);
  const ip = await hash(
    minute + ":" + (request.headers.get("CF-Connecting-IP") ?? "local"),
  );
  if (!(await allowed(db, "ip:" + ip, minute, 120))) return 429;
  if (register) {
    if (!(await allowed(db, "register:" + ip, minute, 5))) return 429;
    const token = crypto.randomUUID() + crypto.randomUUID();
    const row = await db
      .prepare(
        `
      INSERT INTO devices(token_hash,last_seen)
      SELECT ?, ? WHERE (SELECT count(*) FROM devices) < 10000 RETURNING id
    `,
      )
      .bind(await hash(token), now)
      .first();
    return row ? { token } : 503;
  }

  const auth = request.headers.get("Authorization");
  if (!auth?.startsWith("Bearer ") || auth.length !== 79) return 401;
  const device = await db
    .prepare(
      `UPDATE devices SET last_seen=? WHERE token_hash=?
       RETURNING id, revoked,
         (SELECT board FROM board_members WHERE device_id=devices.id) AS board, (SELECT terms_version FROM board_members WHERE device_id=devices.id) AS terms`,
    )
    .bind(now, await hash(auth.slice(7)))
    .first<{
      id: number;
      revoked: number;
      terms: number | null;
      board: number | null;
    }>();
  if (!device) return 401;
  if (device.revoked) return 403;
  return (await allowed(db, "device:" + device.id, minute, 40))
    ? { ...device, minute, ip }
    : 429;
}

export type Device = {
  id: number;
  board: number | null;
  terms: number | null;
  minute: number;
  ip: string;
};
export async function expire(db: D1Database) {
  const now = Math.floor(Date.now() / 1000);
  await db
    .prepare("DELETE FROM limits_by_window WHERE expires <= ?")
    .bind(Math.floor(now / 60))
    .run();
  await db
    .prepare(
      `DELETE FROM devices WHERE revoked=0 AND last_seen < ?
       AND NOT EXISTS (SELECT 1 FROM board_members WHERE device_id=devices.id)`,
    )
    .bind(now - 90 * 86400)
    .run();
}
