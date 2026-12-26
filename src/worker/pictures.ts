import { namedBody } from "./scores.ts";

export async function putPicture(db: D1Database, request: Request) {
  const input = await namedBody(request);
  if (typeof input === "number") return input;
  const { name, key, data } = input;
  const pictureId: unknown = data.pictureId;
  if (
    Object.keys(data).length !== 2 ||
    typeof pictureId !== "number" ||
    !Number.isInteger(pictureId) ||
    pictureId < 0 ||
    pictureId > 17
  )
    return 400;
  const extended = pictureId >= 12;
  await db
    .prepare(
      `INSERT INTO player_pictures (canonical, picture_id, extra_id) VALUES (?, ?, ?)
       ON CONFLICT(board, canonical) DO UPDATE SET
         picture_id = CASE WHEN excluded.extra_id IS NULL THEN excluded.picture_id
                           ELSE player_pictures.picture_id END,
         extra_id = excluded.extra_id`,
    )
    .bind(key, extended ? 0 : pictureId, extended ? pictureId : null)
    .run();
  return { name, pictureId };
}
