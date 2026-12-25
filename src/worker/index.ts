import { access, expire } from "./access.ts";
import { putPicture } from "./pictures.ts";
import { shots, submission, submit, standings } from "./scores.ts";

type Env = { DB: D1Database };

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
      const url = new URL(request.url);
      const path = url.pathname;
      const totals = url.searchParams.get("totals") === "1";
      const register = path === "/v1/devices";
      const picture = path === "/v2/picture";
      if (!register && !picture && path !== shots.path) return reply(404);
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
      const result = await access(env.DB, request, register);
      if (typeof result !== "number") return reply(201, result);
      if (result !== 200) return reply(result);
      if (picture) {
        if (request.method !== "PUT") return reply(405);
        const saved = await putPicture(env.DB, request);
        return typeof saved === "number" ? reply(saved) : reply(200, saved);
      }
      if (request.method === "GET")
        return reply(200, { scores: await standings(env.DB, totals) });
      if (request.method !== "POST") return reply(405);
      const input = await submission(request);
      if (typeof input === "number") return reply(input);
      return reply(200, await submit(env.DB, input, totals));
    } catch {
      return reply(503);
    }
  },
};
