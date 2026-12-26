import { namedBody, publish, type Member } from "./names.ts";

export async function putPicture(
  db: D1Database,
  member: Member,
  request: Request,
) {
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

  const saved = await publish<{ pictureId: number }>(
    db,
    member,
    name,
    key,
    "INSERT INTO player_pictures(board,canonical,picture_id,extra_id) SELECT ?,?,?,?",
    [
      member.board,
      key,
      pictureId < 12 ? pictureId : 0,
      pictureId >= 12 ? pictureId : null,
    ],
    "ON CONFLICT(board,canonical) DO UPDATE SET picture_id=CASE WHEN excluded.extra_id IS NULL THEN excluded.picture_id ELSE player_pictures.picture_id END, extra_id=excluded.extra_id RETURNING picture_id AS pictureId",
  );
  return typeof saved === "number" ? saved : { name, pictureId };
}
