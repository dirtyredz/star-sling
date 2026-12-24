import { authorized } from "./access.ts";
import { submission, submit, standings } from "./scores.ts";

type Env = { DB: D1Database; STAR_SLING_KEY?: string };

function reply(status: number, data: unknown = { error: status }) {
  return Response.json(data, {
    status,
    headers: { "Cache-Control": "no-store" },
  });
}

export default {
  async fetch(request: Request, env: Env): Promise<Response> {
    try {
      if (new URL(request.url).pathname !== "/v1/scores") return reply(404);
      if (!env.STAR_SLING_KEY?.trim() || !env.DB) return reply(503);
      if (!(await authorized(request, env.STAR_SLING_KEY))) return reply(401);
      if (request.method === "GET")
        return reply(200, { scores: await standings(env.DB) });
      if (request.method !== "POST") return reply(405);
      const input = await submission(request);
      if (typeof input === "number") return reply(input);
      return reply(200, await submit(env.DB, input));
    } catch {
      return reply(503);
    }
  },
};
