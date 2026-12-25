import { access, expire } from "./access.ts";
import { legacy, type LegacyEnv } from "./legacy.ts";
import { shots, submission, submit, standings } from "./scores.ts";

type Env = LegacyEnv & { DB: D1Database };

function reply(status: number, data: unknown = { error: status }) {
  return Response.json(data, {
    status,
    headers: { "Cache-Control": "no-store" },
  });
}

export default {
  async scheduled(_event: ScheduledController, env: Env) {
    await expire(env.DB);
  },
  async fetch(request: Request, env: Env): Promise<Response> {
    try {
      const path = new URL(request.url).pathname;
      const register = path === "/v1/devices";
      const board = path === legacy.path ? legacy : shots;
      if (!register && path !== board.path) return reply(404);
      if (!env.DB) return reply(503);
      if (register && request.method !== "POST") return reply(405);
      if (Number(request.headers.get("Content-Length")) > 1024)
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
      const result =
        board === legacy
          ? await legacy.access(request, env)
          : await access(env.DB, request, register);
      if (typeof result !== "number") return reply(201, result);
      if (result !== 200) return reply(result);
      if (request.method === "GET")
        return reply(200, { scores: await standings(env.DB, board.table) });
      if (request.method !== "POST") return reply(405);
      const input = await submission(request, board);
      if (typeof input === "number") return reply(input);
      return reply(200, await submit(env.DB, board.table, input));
    } catch {
      return reply(503);
    }
  },
};
