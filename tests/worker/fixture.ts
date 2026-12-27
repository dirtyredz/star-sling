import test from "node:test";
import assert from "node:assert/strict";
import { readFileSync } from "node:fs";
import { DatabaseSync } from "node:sqlite";
import worker from "../../src/worker/index.ts";

export const boards = readFileSync(
  "db/migrations/0006_private_boards.sql",
  "utf8",
);

export async function fixture(
  t: test.TestContext,
  seed = "",
  beforeBoards = "",
  beforeExtension = "",
) {
  const sql = new DatabaseSync(":memory:");
  t.after(() => sql.close());
  sql.exec(readFileSync("db/migrations/0001_scores.sql", "utf8"));
  sql.exec("INSERT INTO scores VALUES ('old','Old',17)");
  sql.exec(readFileSync("db/migrations/0002_devices.sql", "utf8"));
  sql.exec(readFileSync("db/migrations/0003_shots.sql", "utf8"));
  sql.exec(seed);
  sql.exec(readFileSync("db/migrations/0004_level_scores.sql", "utf8"));
  sql.exec(readFileSync("db/migrations/0005_player_pictures.sql", "utf8"));
  sql.exec(beforeExtension);
  sql.exec(
    readFileSync("db/migrations/0005_widen_player_pictures.sql", "utf8"),
  );
  assert.equal(sql.prepare("SELECT score FROM scores").get()?.score, 17);
  type Statement = { all(): { results: unknown[] } };
  const DB = {
    batch(statements: Statement[]) {
      sql.exec("BEGIN");
      try {
        const results = statements.map((statement) => statement.all());
        sql.exec("COMMIT");
        return results;
      } catch (error) {
        sql.exec("ROLLBACK");
        throw error;
      }
    },
    prepare(query: string) {
      const statement = sql.prepare(query);
      return {
        bind(...args: (string | number | null)[]) {
          return {
            all: () => ({ results: statement.all(...args) }),
            first: () => statement.get(...args),
            run: () => statement.run(...args),
          };
        },
        all: () => ({ results: statement.all() }),
      };
    },
  } as unknown as D1Database;
  const env: { DB: D1Database; BOARD_SHARING?: string } = { DB };
  let bearer = "";
  async function send(
    method = "GET",
    body?: string,
    auth = bearer,
    type = "application/json",
    path = "/v2/scores",
    ip = "192.0.2.1",
  ) {
    const request = new Request("https://example.invalid" + path, {
      method,
      ...(method !== "GET" ? { body } : {}),
      headers: {
        "CF-Connecting-IP": ip,
        Authorization: auth,
        "Content-Type": type,
      },
    });
    const res = await worker.fetch(request, env);
    assert.equal(res.headers.get("Cache-Control"), "no-store");
    return res;
  }
  const register = (ip?: string) =>
    send("POST", undefined, "", undefined, "/v1/devices", ip);
  const response = await register();
  assert.equal(response.status, 201);
  const { token } = (await response.json()) as { token: string };
  bearer = "Bearer " + token;
  sql.exec(beforeBoards);
  sql.exec(boards);
  sql.exec(readFileSync("db/migrations/0007_family_names.sql", "utf8"));
  const post = (name: unknown, score: unknown, durationMs: unknown = 2000000) =>
    send("POST", JSON.stringify({ name, score, durationMs }));
  return { sql, env, send, post, register, token };
}
