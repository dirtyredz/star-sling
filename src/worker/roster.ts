import { namedBody, publish, scoreSource, type Member } from "./names.ts";

export async function addName(
  db: D1Database,
  member: Member,
  request: Request,
) {
  if (request.method !== "POST") return 405;
  const input = await namedBody(request);
  if (typeof input === "number") return input;
  const { name, key, data } = input;
  if (Object.keys(data).length !== 1) return 400;
  const status = await publish<never>(
    db,
    member,
    name,
    key,
    "INSERT INTO family_names(board,canonical,name) SELECT ?,?,?",
    [member.board, key, name, key],
    `AND NOT EXISTS (SELECT 1 FROM ${scoreSource(member.board)} WHERE canonical=?) ON CONFLICT DO NOTHING`,
    true,
  );
  return status === 200 ? { added: true } : status;
}
