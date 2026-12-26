import { boardRequest, expireInvitations, termsVersion } from "./boards.ts";
import { addName } from "./roster.ts";
import { moderate } from "./moderation.ts";
import { access, expire } from "./access.ts";
import { putPicture } from "./pictures.ts";
import { shots, submission, submit, standings } from "./scores.ts";

type Env = { DB: D1Database; BOARD_SHARING?: string };
const boardPaths = [
  "/v2/board",
  "/v2/board/join",
  "/v2/board/check",
  "/v2/board/invite",
  "/v2/terms",
];
function respond(value: unknown) {
  return typeof value === "number" ? reply(value) : reply(200, value);
}

function reply(status: number, data: unknown = { error: status }) {
  return Response.json(data, {
    status,
    headers: { "Cache-Control": "no-store" },
  });
}

export default {
  async scheduled(_event: ScheduledController, env: Env) {
    await expireInvitations(env.DB);
    await expire(env.DB);
  },
  async fetch(request: Request, env: Env): Promise<Response> {
    try {
      const url = new URL(request.url);
      const path = url.pathname;
      const totals = url.searchParams.get("totals") === "1";
      const register = path === "/v1/devices";
      const setup = path === "/v2/board/name";
      const moderation =
        path === "/v2/board/report" || path === "/v2/board/remove";
      const picture = path === "/v2/picture";
      if (
        !boardPaths.includes(path) &&
        !moderation &&
        !setup &&
        !register &&
        !picture &&
        path !== shots.path
      )
        return reply(404);
      if (!env.DB) return reply(503);
      if (register && request.method !== "POST") return reply(405);
      if (
        path !== "/v2/board/join" &&
        path !== "/v2/board/check" &&
        Number(request.headers.get("Content-Length")) > 1024
      )
        return reply(413);
      if (register && request.body) {
        const reader = request.body.getReader();
        while (true) {
          const { done, value } = await reader.read();
          if (done) break;
          if (value.length) {
            await reader.cancel();
            return reply(400);
          }
        }
      }
      const result = await access(env.DB, request, register);
      if (typeof result === "number") return reply(result);
      if ("token" in result) return reply(201, result);
      if (url.searchParams.has("board")) return reply(403);
      if (boardPaths.includes(path))
        return respond(
          await boardRequest(env.DB, result, request, path, env.BOARD_SHARING),
        );
      if (
        result.board === null ||
        ((result.board !== 0 || moderation || setup) &&
          result.terms !== termsVersion)
      )
        return reply(403);
      const member = { id: result.id, board: result.board };
      if (setup) return respond(await addName(env.DB, member, request));
      if (moderation)
        return respond(
          await moderate(env.DB, member, request, path, result.minute),
        );
      if (picture) {
        if (request.method !== "PUT") return reply(405);
        const saved = await putPicture(env.DB, member, request);
        return respond(saved);
      }
      if (request.method === "GET")
        return reply(
          200,
          await standings(
            env.DB,
            member,
            totals,
            totals && url.searchParams.get("roster") === "1",
          ),
        );
      if (request.method !== "POST") return reply(405);
      const input = await submission(request);
      if (typeof input === "number") return reply(input);
      return respond(await submit(env.DB, member, input, totals));
    } catch {
      return reply(503);
    }
  },
};
