import { memberSql, termsVersion } from "./boards.ts";
import { jsonBody } from "./requestBody.ts";

export type Member = { id: number; board: number };

export async function namedBody(request: Request) {
  const data = await jsonBody(request);
  if (typeof data === "number") return data;
  if (typeof data.name !== "string") return 400;
  const name = data.name
    .replace(/^\p{White_Space}+|\p{White_Space}+$/gu, "")
    .normalize("NFC");
  if ([...name].length > 24 || !/^\p{L}+(?:['’-]\p{L}+)*$/u.test(name))
    return 422;
  return { name, key: name.toLowerCase(), data };
}

function acceptable(name: string, family: boolean) {
  if (
    !family &&
    (!/^\p{Script=Latin}{2,12}$/u.test(name) ||
      /\p{Default_Ignorable_Code_Point}/u.test(name))
  )
    return false;
  const letters = name
    .normalize("NFKD")
    .toLowerCase()
    .replace(/ł/g, "l")
    .replace(/ø/g, "o")
    .replace(/ı/g, "i")
    .replace(/ß/g, "ss")
    .replace(/[^a-z]/g, "");
  const folded = letters.replace(/(.)\1+/g, "$1");
  if (
    /fuck|shit|bitch|cunt|ashole|dick|pusy|niger|niga|fagot|slut|whore|porn|sex|rape|kil(yourself|urself)|^kys$/.test(
      folded,
    )
  )
    return false;
  if (family) return true;
  if (letters.startsWith("www")) return false;
  return !/admin|moderator|oficial|suport|starsling|developer|gmail|email|comcast|hotmail|yaho|dotcom|http|snapchat|tiktok|instagram|discord|whatsap|phone|calme|textme|^dme|^adme|^(john|jane)(doe|smith)$|^mynameis/.test(
    folded,
  );
}

export function scoreSource(board: number) {
  return board === 0
    ? "shot_scores"
    : "(SELECT * FROM board_scores WHERE board=" + board + ")";
}

export function activeNames(board: number) {
  return (
    "SELECT canonical FROM " +
    scoreSource(board) +
    " UNION SELECT canonical FROM player_pictures WHERE board=" +
    board +
    " UNION SELECT canonical FROM family_names WHERE board=" +
    board
  );
}

export async function publish<T>(
  db: D1Database,
  { id, board }: Member,
  name: string,
  key: string,
  insert: string,
  values: (string | number | null)[],
  upsert: string,
  setup = false,
): Promise<T | number> {
  if (setup && !acceptable(name, false)) return 422;
  const membership = setup
    ? memberSql + " AND m.terms_version=" + termsVersion
    : memberSql;
  const policy = `WITH active AS (${activeNames(board)}), decision AS (
   SELECT CASE
     WHEN NOT EXISTS (${membership}) THEN 403
     WHEN EXISTS (SELECT 1 FROM removed_names WHERE board=? AND canonical=?) THEN 410
     WHEN EXISTS (SELECT 1 FROM active WHERE canonical=?) THEN 200
     WHEN ?=0 THEN 422
     WHEN (SELECT count(*) FROM active)>=32 THEN 409
     ELSE 200 END AS status
 ) `;
  const args = [
    id,
    board,
    board,
    key,
    key,
    Number(acceptable(name, board === 0)),
  ];
  const [saved, decision] = await db.batch<T & { status: number }>([
    db
      .prepare(policy + insert + " FROM decision WHERE status=200 " + upsert)
      .bind(...args, ...values),
    db.prepare(policy + "SELECT status FROM decision").bind(...args),
  ]);
  return saved.results[0] ?? decision.results[0].status;
}
