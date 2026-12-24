import test from "node:test";
import assert from "node:assert/strict";
import { readFileSync } from "node:fs";
import { DatabaseSync } from "node:sqlite";
import worker from "../../src/worker/index.ts";

function fixture(t: test.TestContext) {
  const sql = new DatabaseSync(":memory:");
  t.after(() => sql.close());
  sql.exec(readFileSync("db/migrations/0001_scores.sql", "utf8"));
  const DB = {
    prepare(query: string) {
      const statement = sql.prepare(query);
      return {
        bind(...args: (string | number)[]) {
          return { first: () => statement.get(...args) };
        },
        all: () => ({ results: statement.all() }),
      };
    },
  } as unknown as D1Database;
  const env = { DB, STAR_SLING_KEY: "local-test" };
  async function send(
    method = "GET",
    body?: string,
    auth = "Bearer local-test",
    type = "application/json",
    path = "/v1/scores",
  ) {
    const request = new Request("https://example.invalid" + path, {
      method,
      ...(method === "POST" ? { body } : {}),
      headers: { Authorization: auth, "Content-Type": type },
    });
    const res = await worker.fetch(request, env);
    assert.equal(res.headers.get("Cache-Control"), "no-store");
    return res;
  }
  const post = (name: unknown, score: unknown) =>
    send("POST", JSON.stringify({ name, score }));
  return { sql, env, send, post };
}

test("both methods fail closed, including unavailable bindings", async (t) => {
  const { env, send } = fixture(t);
  for (const method of ["GET", "POST"]) {
    for (const key of ["", "Bearer other", "local-test"])
      assert.equal((await send(method, undefined, key)).status, 401);
  }
  assert.equal((await send("DELETE")).status, 405);
  assert.equal(
    (await send("GET", undefined, undefined, undefined, "/")).status,
    404,
  );
  env.STAR_SLING_KEY = "";
  assert.equal((await send()).status, 503);
});

test("bounded JSON and first names", async (t) => {
  const { post, send } = fixture(t);
  for (const name of [
    null,
    4,
    "",
    "A B",
    "a--b",
    "-x",
    "x’",
    "x9",
    "a".repeat(25),
  ])
    assert.equal((await post(name, 1)).status, 400);
  for (const score of [null, "1", true, -1, 1000, 0.3])
    assert.equal((await post("A", score)).status, 400);
  for (const body of ["{", "null", '{"name":"A","score":1,"id":3}'])
    assert.equal((await send("POST", body)).status, 400);
  assert.equal((await send("POST", " ".repeat(1025))).status, 413);
  assert.equal((await send("POST", "{}", undefined, "text/plain")).status, 415);
  assert.deepEqual(await (await send()).json(), { scores: [] });
  for (const name of ["a".repeat(24), "李", "O'Neil", "D’Arcy"])
    assert.equal((await post(name, 999)).status, 200);
});

test("atomic maxima, NFC, ties, zero and ordered reads", async (t) => {
  const { post, send, sql } = fixture(t);
  await post("Pip", 0);
  await post(" E\u0301va-Rose ", 15);
  await Promise.all([8, 30, 30, 17].map((score) => post("Milo", score)));
  await post("Ava", 15);
  assert.deepEqual(await (await post("éVA-rose", 3)).json(), {
    name: "Éva-Rose",
    score: 15,
  });
  assert.deepEqual(await (await send()).json(), {
    scores: [
      { name: "Milo", score: 30, rank: 1 },
      { name: "Ava", score: 15, rank: 2 },
      { name: "Éva-Rose", score: 15, rank: 2 },
      { name: "Pip", score: 0, rank: 4 },
    ],
  });
  for (const score of [-1, 1000, 1.5])
    assert.throws(() =>
      sql.prepare("INSERT INTO scores VALUES('x','X',?)").run(score),
    );
  sql.exec("DROP TABLE scores");
  assert.equal((await send()).status, 503);
});
