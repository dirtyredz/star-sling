import { namedBody } from "./scores.ts";

export async function putPicture(db: D1Database, request: Request) {
  const input = await namedBody(request);
  if (typeof input === "number") return input;
  const { name, data } = input;
  const pictureId: unknown = data.pictureId;
  if (
    Object.keys(data).length !== 2 ||
    typeof pictureId !== "number" ||
    !Number.isInteger(pictureId) ||
    pictureId < 0 ||
    pictureId > 11
  )
    return 400;
  await db
    .prepare(
      `INSERT INTO player_pictures (canonical, picture_id) VALUES (?, ?)
       ON CONFLICT(board, canonical) DO UPDATE SET picture_id = excluded.picture_id`,
    )
    .bind(name.toLowerCase(), pictureId)
    .run();
  return { name, pictureId };
}
