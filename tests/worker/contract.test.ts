import { spawnSync } from "node:child_process";
import test from "node:test";
import assert from "node:assert/strict";
import { boards, fixture } from "./fixture.ts";
import worker from "../../src/worker/index.ts";
// @ts-expect-error untyped owner script
import { moderate } from "../../scripts/cloudflare/moderate.mjs";

test("both methods fail closed, including unavailable bindings", async (t) => {
  const { env, send } = await fixture(t);
  for (const method of ["GET", "POST"]) {
    for (const key of ["", "Bearer other", "local-test"])
      assert.equal((await send(method, undefined, key)).status, 401);
  }
  assert.equal((await send("DELETE")).status, 405);
  assert.equal(
    (await send("GET", undefined, undefined, undefined, "/")).status,
    404,
  );
  Reflect.deleteProperty(env, "DB");
  assert.equal((await send()).status, 503);
});

test("bounded JSON and first names", async (t) => {
  const { post, send } = await fixture(t);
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
    assert.equal(
      (await post(name, 1)).status,
      typeof name === "string" ? 422 : 400,
    );
  for (const score of [null, "1", true, -1, 31, 0.3])
    assert.equal((await post("A", score)).status, 400);
  for (const body of ["{", "null", '{"name":"A","score":1,"id":3}'])
    assert.equal((await send("POST", body)).status, 400);
  assert.equal((await send("POST", " ".repeat(1025))).status, 413);
  assert.equal((await send("POST", "{}", undefined, "text/plain")).status, 415);
  assert.deepEqual(await (await send()).json(), { scores: [] });
  for (const name of ["a".repeat(24), "李", "O'Neil", "D’Arcy"])
    assert.equal((await post(name, 30)).status, 200);
});

test("atomic maxima, NFC, ties, zero and ordered reads", async (t) => {
  const { post, send, sql } = await fixture(t);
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
      { name: "Milo", score: 30 },
      { name: "Ava", score: 15 },
      { name: "Éva-Rose", score: 15 },
      { name: "Pip", score: 0 },
    ],
  });
  for (const score of [-1, 10000, 1.5])
    assert.throws(() =>
      sql.prepare("INSERT INTO shot_scores VALUES('x','X',?)").run(score),
    );
  sql.exec("DROP TABLE shot_scores");
  assert.equal((await send()).status, 503);
});

test("hashed registration, revocation, expiry and capacity", async (t) => {
  const { sql, send, register, token, env } = await fixture(t);
  const device = sql.prepare("SELECT * FROM devices").get()!;
  assert.match(String(device.token_hash), /^[a-f0-9]{64}$/);
  assert.ok(!JSON.stringify(device).includes(token));
  assert.ok(
    !JSON.stringify(
      sql.prepare("SELECT * FROM limits_by_window").all(),
    ).includes("192.0.2.1"),
  );
  sql.exec("UPDATE devices SET revoked=1,last_seen=0");
  for (const method of ["GET", "POST"])
    assert.equal((await send(method)).status, 403);
  await register();
  sql.exec(
    "UPDATE devices SET last_seen=0; UPDATE limits_by_window SET expires=0",
  );
  await worker.scheduled({} as ScheduledController, env);
  assert.equal(
    sql.prepare("SELECT count(*) n FROM limits_by_window").get()?.n,
    0,
  );
  assert.equal((await send()).status, 403);
  sql.exec("DELETE FROM devices");
  assert.equal((await send()).status, 401);
  sql.exec(
    "WITH RECURSIVE seq(n) AS (VALUES(1) UNION ALL SELECT n+1 FROM seq WHERE n<10000) INSERT INTO devices(token_hash,last_seen) SELECT n,0 FROM seq",
  );
  assert.equal((await register()).status, 503);
});

test("registration, device and IP windows", async (t) => {
  t.mock.method(Date, "now", () => 1800000000000);
  const { register, send } = await fixture(t);
  for (let i = 1; i < 5; i++) assert.equal((await register()).status, 201);
  assert.equal((await register()).status, 429);
  assert.equal((await register("192.0.2.2")).status, 201);
  for (let i = 0; i < 40; i++) assert.equal((await send()).status, 200);
  assert.equal(
    (await send("GET", undefined, undefined, undefined, undefined, "192.0.2.2"))
      .status,
    429,
  );
  for (let i = 46; i < 120; i++)
    assert.equal((await send("GET", undefined, "")).status, 401);
  assert.equal((await send("GET", undefined, "")).status, 429);
  t.mock.restoreAll();
  assert.equal((await send()).status, 200);
});

test("one flight plus earliest launch for each hit window", async (t) => {
  const { post } = await fixture(t);
  for (const duration of [null, "4200", 4200.5])
    assert.equal((await post("Ella", 1, duration)).status, 400);
  for (const [score, min] of [
    [0, 3600],
    [1, 4175],
    [10, 4352],
    [20, 4378],
    [30, 4387],
  ] as const) {
    assert.equal((await post("Ella", score, min - 1)).status, 400);
    assert.equal((await post("Ella", score, min)).status, 200);
  }
  assert.equal((await post("Sh-?t", 0, 5000)).status, 422);
});

test("v0.1.2 requires swing and travel to the last hit", async (t) => {
  const { send } = await fixture(t);
  const shot = (score: number, durationMs: number, timingVersion = 3) =>
    send(
      "POST",
      JSON.stringify({ name: "Ava", score, durationMs, timingVersion }),
    );
  for (const [score, min] of [
    [0, 250],
    [1, 435],
    [10, 1334],
    [20, 2181],
    [30, 2959],
  ] as const) {
    assert.equal((await shot(score, min - 1)).status, 400);
    assert.equal((await shot(score, min)).status, 200);
  }
  assert.equal((await shot(30, 5000, 6)).status, 400);
  assert.equal((await shot(30, 5000)).status, 200);
});

test("v0.1.3 uses the faster swing and no miss delay", async (t) => {
  const { send } = await fixture(t);
  const shot = (score: number, durationMs: number) =>
    send(
      "POST",
      JSON.stringify({ name: "Ava", score, durationMs, timingVersion: 4 }),
    );
  assert.equal((await shot(0, -1)).status, 400);
  assert.equal((await shot(0, 0)).status, 200);
  for (const [score, min] of [
    [1, 394],
    [10, 1281],
    [20, 2126],
    [30, 2903],
  ] as const) {
    assert.equal((await shot(score, min - 1)).status, 400);
    assert.equal((await shot(score, min)).status, 200);
  }
});

test("migration preserves shot bests and old clients see capped maxima", async (t) => {
  const { send, post, sql } = await fixture(
    t,
    "INSERT INTO shot_scores VALUES ('ava','Ava',0),('pip','Pip',30)",
  );
  assert.deepEqual(
    sql
      .prepare("SELECT * FROM shot_scores ORDER BY canonical")
      .all()
      .map((row) => ({ ...row })),
    [
      { canonical: "ava", name: "Ava", score: 0 },
      { canonical: "pip", name: "Pip", score: 30 },
    ],
  );
  const path = "/v2/scores?totals=1";
  const body = JSON.stringify({
    name: "Pip",
    score: 40,
    durationMs: 5000,
    timingVersion: 5,
  });
  const ack = await send("POST", body, undefined, undefined, path);
  assert.deepEqual(await ack.json(), { name: "Pip", score: 40 });
  assert.deepEqual(await (await post("PIP", 20)).json(), {
    name: "Pip",
    score: 30,
  });
  for (const [route, score] of [
    [undefined, 30],
    [path, 40],
  ] as const) {
    const res = await send("GET", undefined, undefined, undefined, route);
    assert.deepEqual(await res.json(), {
      scores: [
        { name: "Pip", score },
        { name: "Ava", score: 0 },
      ],
    });
  }
});

test("timing 5 requires 2500 ms per clear and limits totals to 9999", async (t) => {
  const { send } = await fixture(t);
  const shot = (score: number, durationMs: unknown, timingVersion = 5) =>
    send(
      "POST",
      JSON.stringify({ name: "Ava", score, durationMs, timingVersion }),
    );
  for (const [score, min] of [
    [0, 0],
    [29, 0],
    [30, 2500],
    [40, 2500],
    [60, 5000],
    [9999, 832500],
  ] as const) {
    assert.equal((await shot(score, min - 1)).status, 400);
    assert.equal((await shot(score, min)).status, 200);
  }
  for (const version of [3, 4])
    assert.equal((await shot(31, 5000, version)).status, 400);
  for (const duration of [null, "2500", 2500.5, 2 ** 53])
    assert.equal((await shot(30, duration)).status, 400);
  assert.equal((await shot(10000, 1000000)).status, 400);
});

test("timing 6 times only the levels played from the start level", async (t) => {
  const { send } = await fixture(t);
  const shot = (score: number, durationMs: number, startLevel?: unknown) =>
    send(
      "POST",
      JSON.stringify({
        name: "Ava",
        score,
        durationMs,
        timingVersion: 6,
        startLevel,
      }),
    );
  for (const [score, startLevel, min] of [
    [0, 1, 0],
    [30, 1, 2500],
    [30, 2, 0],
    [40, 2, 0],
    [60, 2, 2500],
    [9990, 334, 0],
    [9999, 334, 0],
  ] as const) {
    assert.equal((await shot(score, min - 1, startLevel)).status, 400);
    assert.equal((await shot(score, min, startLevel)).status, 200);
  }
  for (const start of [undefined, null, "2", 0, 1.5, 335])
    assert.equal((await shot(9999, 2000000, start)).status, 400);
  assert.equal((await shot(29, 2000000, 2)).status, 400);
  assert.equal((await shot(10000, 2000000, 334)).status, 400);
});

test("the retired v0.1.0 route is gone", async (t) => {
  const { send } = await fixture(t);
  for (const method of ["GET", "POST"])
    assert.equal(
      (await send(method, "{}", undefined, undefined, "/v1/scores")).status,
      404,
    );
});

const preview = (...args: string[]) =>
  spawnSync(
    process.execPath,
    ["scripts/cloudflare/run.mjs", "moderate", ...args],
    { encoding: "utf8" },
  );

test("moderation previews target one stable key and reject SQL input", () => {
  for (const args of [
    ["devices"],
    ["names"],
    ["remove", "0", "617661"],
    ["revoke", "1"],
  ]) {
    const result = preview(...args);
    assert.equal(result.status, 0);
    assert.match(result.stdout, /^Dry run:/);
  }
  assert.notEqual(preview("remove", "0", "1 OR 1").status, 0);
  assert.notEqual(preview("revoke", "0;DELETE").status, 0);
  for (const action of ["admit", "unadmit"])
    for (const id of ["0", "9007199254740992", "1 OR 1"])
      assert.notEqual(preview(action, id).status, 0);
});

function moderation(...args: string[]): string {
  return moderate(args, true, true);
}

test("0006 preserves family data and admits legacy devices only once", async (t) => {
  const { sql, send, register, env } = await fixture(
    t,
    "",
    `
    INSERT INTO devices(token_hash,last_seen,revoked) VALUES ('second',0,0),('blocked',0,1);
    INSERT INTO shot_scores VALUES ('ava','Ava',9999);
    INSERT INTO player_pictures(board,canonical,picture_id) VALUES (0,'ava',11),(0,'kim',0);
  `,
  );
  await register();
  sql.exec(boards);
  const members = () =>
    sql
      .prepare("SELECT device_id FROM board_members ORDER BY device_id")
      .all()
      .map((row) => row.device_id);
  assert.deepEqual(members(), [1, 2]);
  sql.exec(moderation("unadmit", "2"));
  sql.exec(boards);
  assert.deepEqual(members(), [1]);
  sql.exec(moderation("admit", "2"));
  assert.deepEqual(
    await (
      await send("GET", undefined, undefined, undefined, "/v2/scores?totals=1")
    ).json(),
    {
      scores: [{ name: "Ava", score: 9999, pictureId: 11 }],
    },
  );
  assert.equal(
    sql
      .prepare("SELECT picture_id FROM player_pictures WHERE canonical='kim'")
      .get()?.picture_id,
    0,
  );
  sql.exec("UPDATE devices SET last_seen=0");
  await worker.scheduled({} as ScheduledController, env);
  assert.deepEqual(members(), [1, 2]);
  assert.deepEqual(
    sql
      .prepare("SELECT id FROM devices ORDER BY id")
      .all()
      .map((row) => row.id),
    [1, 2, 3],
  );
});

test("only active family members can read or change family data", async (t) => {
  const { sql, send, register } = await fixture(t);
  const { token } = (await (await register()).json()) as { token: string };
  const auth = "Bearer " + token;
  async function denied(key: string, status: number) {
    for (const [method, path, data] of [
      ["GET", "/v2/scores", undefined],
      ["GET", "/v2/scores?board=0", undefined],
      ["POST", "/v2/scores", { name: "Ava", score: 17, durationMs: 5000 }],
      ["PUT", "/v2/picture", { name: "Ava", pictureId: 1 }],
    ] as const) {
      const response = await send(
        method,
        JSON.stringify(data),
        key,
        undefined,
        path,
      );
      assert.equal(response.status, status);
      assert.deepEqual(await response.json(), { error: status });
    }
  }
  await denied("Bearer " + "x".repeat(72), 401);
  await denied(auth, 403);
  const unadmit = moderation("unadmit", "2");
  const admit = moderation("admit", "2");
  const members = moderation("members");
  sql.exec(
    "INSERT INTO boards(id) VALUES (1); INSERT INTO board_members VALUES (2,1,3)",
  );
  sql.exec(admit);
  await denied(auth, 403);
  sql.exec(unadmit);
  assert.equal(
    sql.prepare("SELECT board FROM board_members WHERE device_id=2").get()
      ?.board,
    1,
  );
  sql.exec("DELETE FROM board_members WHERE device_id=2");
  sql.exec(admit);
  sql.exec(boards);
  sql.exec(admit);
  assert.deepEqual(
    sql
      .prepare(members)
      .all()
      .map((row) => row.id),
    [1, 2],
  );
  assert.equal((await send("GET", undefined, auth)).status, 200);
  sql.exec(unadmit);
  sql.exec(boards);
  await denied(auth, 403);
  sql.exec(admit);
  assert.equal((await send("GET", undefined, auth)).status, 200);
  sql.exec(moderation("revoke", "2"));
  await denied(auth, 403);
  sql.exec("DELETE FROM board_members WHERE device_id=2");
  sql.exec(admit);
  assert.equal(sql.prepare(members).all().length, 1);
  for (const table of ["shot_scores", "player_pictures"])
    assert.equal(sql.prepare("SELECT * FROM " + table).get(), undefined);
});

test("moderation remove deletes only that name's score and picture", async (t) => {
  const { sql } = await fixture(t);
  sql.exec("INSERT INTO shot_scores VALUES ('ava','Ava',1),('kim','Kim',2)");
  sql.exec(
    "INSERT INTO player_pictures(board,canonical,picture_id) VALUES (0,'ava',1),(0,'kim',2)",
  );
  sql.exec(moderation("remove", "0", "617661"));
  for (const table of ["shot_scores", "player_pictures"])
    assert.deepEqual(
      sql
        .prepare("SELECT canonical FROM " + table)
        .all()
        .map((row) => row.canonical),
      ["kim"],
    );
});

test("moderation delete removes only that name's score and picture", async (t) => {
  const { sql } = await fixture(t);
  sql.exec("INSERT INTO shot_scores VALUES ('ava','Ava',1),('kim','Kim',2)");
  sql.exec(
    "INSERT INTO player_pictures(board,canonical,picture_id) VALUES (0,'ava',1),(0,'kim',2)",
  );
  sql.exec(moderate(["delete", "617661"]));
  for (const table of ["shot_scores", "player_pictures"])
    assert.deepEqual(
      sql
        .prepare("SELECT canonical FROM " + table)
        .all()
        .map((row) => row.canonical),
      ["kim"],
    );
});

test("registration accepts an empty POST stream and rejects payloads", async (t) => {
  const { send } = await fixture(t);
  const post = (body: string) =>
    send("POST", body, "", undefined, "/v1/devices");
  assert.equal((await post("")).status, 201);
  assert.equal((await post("junk")).status, 400);
});

test("authenticated picture edits validate names, bounds and exact fields", async (t) => {
  const { send } = await fixture(t);
  const path = "/v2/picture";
  const put = (data: unknown, auth?: string) =>
    send("PUT", JSON.stringify(data), auth, undefined, path);
  assert.equal((await put({}, "")).status, 401);
  assert.equal(
    (await send("GET", undefined, undefined, undefined, path)).status,
    405,
  );
  for (const pictureId of [null, false, "1", -1, 18, 1.2, undefined])
    assert.equal((await put({ name: "Ava", pictureId })).status, 400);
  assert.equal((await put({ name: "A B", pictureId: 1 })).status, 422);
  assert.equal(
    (await put({ name: "Ava", pictureId: 1, score: 1 })).status,
    400,
  );
  assert.equal((await put(" ".repeat(1025))).status, 413);
});

test("pictures survive every score protocol and never create a score", async (t) => {
  const { send, sql } = await fixture(t);
  const choose = (pictureId: number) =>
    send(
      "PUT",
      JSON.stringify({ name: " E\u0301VA ", pictureId }),
      undefined,
      undefined,
      "/v2/picture",
    );
  assert.deepEqual(await (await choose(0)).json(), {
    name: "ÉVA",
    pictureId: 0,
  });
  assert.deepEqual(await (await send()).json(), { scores: [] });
  const name = "éva";
  for (const timingVersion of [undefined, 3, 4, 5, 6]) {
    const score = timingVersion && timingVersion >= 5 ? 60 : 30;
    const body = JSON.stringify({
      name,
      score,
      durationMs: 20000,
      timingVersion,
      startLevel: timingVersion === 6 ? 1 : undefined,
    });
    assert.deepEqual(await (await send("POST", body)).json(), {
      name,
      score: 30,
    });
    assert.deepEqual(await (await send()).json(), {
      scores: [{ name, score: 30, pictureId: 0 }],
    });
  }
  assert.equal((await choose(11)).status, 200);
  const totals = await send(
    "GET",
    undefined,
    undefined,
    undefined,
    "/v2/scores?totals=1",
  );
  assert.deepEqual(await totals.json(), {
    scores: [{ name, score: 60, pictureId: 11 }],
  });
  assert.equal(
    sql.prepare("SELECT count(*) AS n FROM player_pictures").get()?.n,
    1,
  );
  assert.throws(() => sql.exec("UPDATE player_pictures SET extra_id = 18"));
});

test("picture extension preserves boards, unscored choices and maxima", async (t) => {
  const { sql, send } = await fixture(
    t,
    "",
    "",
    `INSERT INTO shot_scores VALUES ('ava','Ava',72);
     INSERT INTO player_pictures(board,canonical,picture_id) VALUES (0,'ava',11),(0,'pip',0),(2,'ava',6)`,
  );
  const inventory = () =>
    sql
      .prepare("SELECT * FROM player_pictures ORDER BY board, canonical")
      .all()
      .map((row) => Object.values(row));
  const original = [
    [0, "ava", 11, null],
    [0, "pip", 0, null],
    [2, "ava", 6, null],
  ];
  assert.deepEqual(inventory(), original);
  const choose = async (name: string, pictureId: number) => {
    const body = { name, pictureId };
    const reply = await send(
      "PUT",
      JSON.stringify(body),
      undefined,
      undefined,
      "/v2/picture",
    );
    assert.equal(reply.status, 200);
    assert.deepEqual(await reply.json(), body);
  };
  await choose("Kim", 12);
  for (const pictureId of [12, 17, 11]) {
    await choose("Ava", pictureId);
    assert.deepEqual(await (await send()).json(), {
      scores: [{ name: "Ava", score: 30, pictureId }],
    });
    const totals = await send(
      "GET",
      undefined,
      undefined,
      undefined,
      "/v2/scores?totals=1",
    );
    assert.deepEqual(await totals.json(), {
      scores: [{ name: "Ava", score: 72, pictureId }],
    });
  }
  assert.deepEqual(inventory(), [
    original[0],
    [0, "kim", 0, 12],
    ...original.slice(1),
  ]);
});

test("operators preview board-scoped names, reports and durable removals", async (t) => {
  const { sql } = await fixture(t);
  sql.exec(
    "INSERT INTO boards(id) VALUES(1); INSERT INTO board_scores VALUES(1,'ava','Ava',9); INSERT INTO player_pictures(board,canonical,picture_id) VALUES(0,'ava',2),(1,'ava',3),(1,'pip',4); INSERT INTO name_reports VALUES(1,'ava',1,'bullying')",
  );
  assert.equal(sql.prepare(moderation("reports")).get()?.board, 1);
  assert.equal(sql.prepare(moderation("reports", "0")).get(), undefined);
  assert.equal(sql.prepare(moderation("names", "1")).all().length, 2);
  sql.exec(moderation("remove", "1", "617661"));
  assert.equal(sql.prepare("SELECT board FROM removed_names").get()?.board, 1);
  assert.equal(sql.prepare("SELECT * FROM board_scores").get(), undefined);
  assert.equal(sql.prepare(moderation("names")).get()?.picture_id, 2);
  sql.exec("UPDATE player_pictures SET extra_id=17 WHERE board=0");
  assert.equal(sql.prepare(moderation("names")).get()?.picture_id, 17);
  assert.notEqual(preview("remove", "1 OR 1", "617661").status, 0);
});

test("operator inventory and durable removal include unplayed names", async (t) => {
  const { sql, post } = await fixture(t);
  sql.exec("INSERT INTO family_names VALUES(0,'ava','Ava'),(0,'pip','Pip')");
  assert.deepEqual(
    sql
      .prepare(moderation("names"))
      .all()
      .map((r) => r.name),
    ["Ava", "Pip"],
  );
  sql.exec(moderation("remove", "0", "617661"));
  assert.equal(sql.prepare(moderation("names")).get()?.name, "Pip");
  assert.equal((await post("Ava", 1)).status, 410);
});
