import test from "node:test";
import assert from "node:assert/strict";
import { createHash } from "node:crypto";
import { fixture } from "./fixture.ts";

const terms = { termsVersion: 1 };
async function setup(t: test.TestContext) {
  t.mock.method(Date, "now", () => 1800000000000);
  const f = await fixture(t);
  async function device() {
    const { token } = (await (await f.register()).json()) as { token: string };
    return "Bearer " + token;
  }
  const call = (auth: string, path = "", data?: unknown, method = "POST") =>
    f.send(method, JSON.stringify(data), auth, undefined, "/v2/" + path);
  const create = (auth: string) => call(auth, "board", terms);
  const invite = async (auth: string) => {
    const response = await call(auth, "board/invite");
    assert.equal(response.status, 200);
    return (await response.json()) as { code: string; expires: number };
  };
  const join = (auth: string, code: string) =>
    call(auth, "board/join", { code, ...terms });
  const state = async (auth: string) =>
    (await call(auth, "board", undefined, "GET")).json();
  const leave = (auth: string) => call(auth, "board", undefined, "DELETE");
  return { ...f, device, create, invite, join, state, call, leave };
}

test("creation is opt-in, atomic and recoverable, with explicit terms", async (t) => {
  const { device, create, env, state, sql, call, leave } = await setup(t);
  const host = await device();
  assert.equal(env.BOARD_SHARING, undefined);
  assert.deepEqual(await state(host), {
    board: null,
    termsVersion: 0,
    requiredTermsVersion: 1,
    sharingEnabled: false,
    createEnabled: false,
  });
  assert.equal((await create(host)).status, 403);
  env.BOARD_SHARING = "on";
  assert.equal((await call(host, "board", { termsVersion: 0 })).status, 400);
  assert.deepEqual(
    (await Promise.all([create(host), create(host)]))
      .map((r) => r.status)
      .sort(),
    [200, 409],
  );
  assert.equal(sql.prepare("SELECT count(*) n FROM boards").get()?.n, 2);
  assert.deepEqual(await state(host), {
    board: 1,
    termsVersion: 1,
    requiredTermsVersion: 1,
    sharingEnabled: true,
    createEnabled: true,
  });
  t.mock.method(Date, "now", () => 1800003600000);
  for (let i = 0; i < 4; i++) {
    assert.equal((await leave(host)).status, 200);
    assert.equal((await create(host)).status, i === 3 ? 429 : 200);
  }
});

test("family invites require terms acceptance, rotate, expire, and admit just one device", async (t) => {
  const { env, device, token, call, invite, join, sql, state, leave } =
    await setup(t);
  env.BOARD_SHARING = "on";
  const host = "Bearer " + token,
    a = await device(),
    b = await device();
  assert.equal((await call(host, "board/invite")).status, 403);
  assert.equal((await call(host, "terms", terms)).status, 200);
  const first = await invite(host);
  const { code, expires } = await invite(host);
  assert.match(code, /^[A-HJ-NP-Z2-9]{8}$/);
  assert.equal(expires, 1800000900);
  assert.equal(
    sql.prepare("SELECT invite_digest FROM boards").get()?.invite_digest,
    createHash("sha256").update(code).digest("hex"),
  );
  for (const attempt of [
    join(a, first.code),
    join(b, "bad"),
    join(host, code),
    call(a, "board/join", { code }),
  ]) {
    const response = await attempt;
    assert.equal(response.status, 400);
    assert.deepEqual(await response.json(), { error: 400 });
  }
  const grouped = code.slice(0, 4) + "-" + code.slice(4).toLowerCase();
  const results = await Promise.all([join(a, grouped), join(b, grouped)]);
  assert.deepEqual(results.map((r) => r.status).sort(), [200, 400]);
  const [member, other] = results[0].ok ? [a, b] : [b, a];
  assert.deepEqual(await state(member), {
    board: 0,
    termsVersion: 1,
    requiredTermsVersion: 1,
    sharingEnabled: true,
    createEnabled: true,
  });
  assert.equal((await join(other, code)).status, 400);
  const last = await invite(member);
  assert.equal((await call(host, "board/invite")).status, 429);
  t.mock.method(Date, "now", () => last.expires * 1000);
  assert.equal((await join(other, last.code)).status, 400);
  await leave(host);
  await invite(member);
  assert.equal((await call(member, "scores", undefined, "GET")).status, 200);
});

test("when sharing is off, no invitation is issued or redeemed", async (t) => {
  const { env, device, token, call, invite, join } = await setup(t);
  const host = "Bearer " + token,
    guest = await device();
  assert.equal((await call(host, "terms", terms)).status, 200);
  env.BOARD_SHARING = "on";
  const { code } = await invite(host);
  env.BOARD_SHARING = "off";
  for (const response of [
    await call(host, "board/invite"),
    await join(guest, code),
    await call(guest, "board/check", { code }),
  ]) {
    assert.equal(response.status, 403);
    assert.deepEqual(await response.json(), { error: 403 });
  }
  env.BOARD_SHARING = "on";
  assert.equal((await join(guest, code)).status, 200);
  assert.equal((await join(await device(), code)).status, 400);
});

test("malformed attempts use both device and IP limits", async (t) => {
  const { env, device, join, call } = await setup(t);
  env.BOARD_SHARING = "on";
  for (let n = 0; n < 2; n++) {
    const key = await device();
    assert.equal((await call(key, "board/check", { code: "?" })).status, 400);
    for (let i = 0; i < 4; i++)
      assert.equal((await join(key, "?")).status, 400);
    assert.equal((await join(key, "?")).status, 429);
  }
  assert.equal((await join(await device(), "ABCDEFGH")).status, 429);
});
test("members share only their board's scores and pictures, reports and removal", async (t) => {
  const { env, device, create, invite, join, call, leave, sql, token } =
    await setup(t);
  env.BOARD_SHARING = "on";
  const a = await device(),
    b = await device(),
    other = await device(),
    family = "Bearer " + token;
  await create(a);
  await create(other);
  assert.equal((await join(b, (await invite(a)).code)).status, 200);
  const score = (key: string, score: number, name = "Ava") =>
    call(key, "scores?totals=1", {
      name,
      score,
      durationMs: 5000,
      timingVersion: 5,
    });
  const picture = (key: string, pictureId: number) =>
    call(key, "picture", { name: "ava", pictureId }, "PUT");
  const read = async (key: string) =>
    (await call(key, "scores?totals=1", undefined, "GET")).json();
  for (const [key, n] of [
    [family, 1],
    [other, 2],
    [a, 3],
  ] as const) {
    await score(key, n);
    await picture(key, n);
  }
  await score(b, 50);
  await score(a, 30);
  assert.deepEqual(await read(a), {
    scores: [{ name: "Ava", score: 50, pictureId: 3 }],
  });
  const report = (reason: string, name = "Ava") =>
    call(b, "board/report", { name, reason });
  assert.equal((await report("free text")).status, 400);
  assert.equal((await report("personal_info", "Missing")).status, 404);
  for (const reason of [
    "personal_info",
    "bullying",
    "rude_name",
    "impersonation",
  ])
    assert.equal((await report(reason)).status, 200);
  assert.equal((await report("bullying")).status, 429);
  assert.equal(sql.prepare("SELECT count(*) n FROM name_reports").get()?.n, 1);
  assert.equal(
    (await call(a, "board/remove", { name: "Unknown" })).status,
    403,
  );
  assert.equal((await call(b, "board/remove", { name: "AVA" })).status, 200);
  for (const stale of [await score(b, 51, "aVa"), await picture(b, 4)]) {
    assert.equal(stale.status, 410);
    assert.deepEqual(await stale.json(), { error: 410 });
  }
  assert.deepEqual(await read(b), { scores: [] });
  assert.equal(
    sql.prepare("SELECT * FROM player_pictures WHERE board=1").get(),
    undefined,
  );
  for (const [key, n] of [
    [family, 1],
    [other, 2],
  ] as const)
    assert.deepEqual(await read(key), {
      scores: [{ name: "Ava", score: n, pictureId: n }],
    });
  await leave(b);
  assert.equal((await score(b, 12)).status, 403);
  assert.equal((await picture(b, 1)).status, 403);
});

test("private names reject contact, mixed scripts and abuse without storing or echoing input", async (t) => {
  const { env, device, create, call, sql, post } = await setup(t);
  env.BOARD_SHARING = "on";
  const host = await device();
  await create(host);
  for (const name of [
    "A",
    "Pip-Pop",
    "Jane Doe",
    "JaneDoe",
    "a@b.co",
    "123",
    "a\u200bb",
    "Aвa",
    "@ava",
    "wwwtest",
    "Ádmin",
    "Shíiit",
    "Fuuck",
    "Bîtch",
    "NinjaDiscord",
    "abcdefghijklmn",
  ]) {
    for (const response of [
      await call(host, "scores", { name, score: 1, durationMs: 5000 }),
      await call(host, "picture", { name, pictureId: 1 }, "PUT"),
    ]) {
      assert.equal(response.status, 422, name);
      assert.deepEqual(await response.json(), { error: 422 });
    }
  }
  for (const table of [
    "board_scores",
    "player_pictures",
    "removed_names",
    "name_reports",
  ])
    assert.equal(sql.prepare("SELECT * FROM " + table).get(), undefined);
  assert.equal(
    (await call(host, "picture", { name: "Éva", pictureId: 1 }, "PUT")).status,
    200,
  );
  assert.equal((await post("Sh-ííít", 1)).status, 422);
  sql.exec("INSERT INTO shot_scores VALUES('shííít','Shííít',2)");
  assert.equal((await post("Shííít", 3)).status, 200);
});

test("score and picture race for the last slot, existing names remain editable", async (t) => {
  const { post, sql, call, token } = await setup(t);
  sql.exec(
    "WITH RECURSIVE seq(n) AS (VALUES(1) UNION ALL SELECT n+1 FROM seq WHERE n<31) INSERT INTO player_pictures(board,canonical,picture_id) SELECT 0,'player'||n,1 FROM seq",
  );
  const picture = (name: string) =>
    call("Bearer " + token, "picture", { name, pictureId: 1 }, "PUT");
  const results = await Promise.all([post("Milo", 1), picture("Pip")]);
  assert.deepEqual(results.map((r) => r.status).sort(), [200, 409]);
  assert.deepEqual(await results.find((r) => !r.ok)!.json(), { error: 409 });
  const existing = results[0].ok ? "Milo" : "Pip";
  assert.equal((await post(existing, 5)).status, 200);
  assert.equal((await picture(existing)).status, 200);
  assert.equal((await post("Zoe", 1)).status, 409);
  assert.equal(
    sql.prepare("SELECT count(*) n FROM player_pictures").get()?.n,
    32,
  );
});

test("a failed invitation update rolls back membership and leaves the code usable", async (t) => {
  const { env, device, create, join, invite, state, sql } = await setup(t);
  env.BOARD_SHARING = "on";
  const host = await device(),
    guest = await device();
  await create(host);
  const { code } = await invite(host);
  sql.exec(
    "CREATE TRIGGER stop_claim BEFORE UPDATE OF invite_digest ON boards BEGIN SELECT RAISE(ABORT,'failed claim'); END",
  );
  assert.equal((await join(guest, code)).status, 503);
  assert.equal(((await state(guest)) as { board: number | null }).board, null);
  sql.exec("DROP TRIGGER stop_claim");
  assert.deepEqual(await (await join(guest, code)).json(), {
    board: 1,
    termsVersion: 1,
  });
});

test("family member removal blocks stale published clients without changing another score", async (t) => {
  const { post, token, call } = await setup(t);
  const host = "Bearer " + token;
  await post("O'Neil", 10);
  await post("Kim", 5);
  const name = "O'Neil";
  const picture = () => call(host, "picture", { name, pictureId: 1 }, "PUT");
  await picture();
  const remove = () => call(host, "board/remove", { name });
  assert.equal((await remove()).status, 403);
  await call(host, "terms", terms);
  assert.equal((await remove()).status, 200);
  assert.equal((await picture()).status, 410);
  assert.equal((await post("O'NEIL", 11)).status, 410);
  assert.deepEqual(
    await (await call(host, "scores", undefined, "GET")).json(),
    { scores: [{ name: "Kim", score: 5 }] },
  );
});

test("family mode checks a code privately and only a join consumes it", async (t) => {
  const { env, token, device, call, create, invite, join, state, post } =
    await setup(t);
  env.BOARD_SHARING = "family";
  const family = "Bearer " + token;
  const guest = await device(),
    other = await device();
  await post("Ava", 9);
  assert.equal((await create(guest)).status, 403);
  await call(family, "terms", terms);
  const { code } = await invite(family);
  const check = (key: string) => call(key, "board/check", { code });
  assert.deepEqual(await (await check(guest)).json(), {
    requiredTermsVersion: 1,
  });
  assert.deepEqual(await state(guest), {
    board: null,
    termsVersion: 0,
    requiredTermsVersion: 1,
    sharingEnabled: true,
    createEnabled: false,
  });
  assert.equal((await call(guest, "scores", undefined, "GET")).status, 403);
  assert.equal((await check(other)).status, 200);
  assert.deepEqual(await (await join(guest, code)).json(), {
    board: 0,
    ...terms,
  });
  assert.equal((await check(other)).status, 400);
  assert.equal((await join(other, code)).status, 400);
  await invite(guest);
});

test("after the creator leaves a member can restore the played board on a new device", async (t) => {
  const { env, device, create, invite, join, leave, call } = await setup(t);
  env.BOARD_SHARING = "on";
  const creator = await device(),
    member = await device(),
    replacement = await device();
  assert.deepEqual(await (await create(creator)).json(), {
    board: 1,
    ...terms,
  });
  await call(creator, "scores", { name: "Ava", score: 8, durationMs: 5000 });
  await call(creator, "picture", { name: "Ava", pictureId: 3 }, "PUT");
  await join(member, (await invite(creator)).code);
  assert.equal((await leave(creator)).status, 200);
  assert.equal((await call(creator, "board/invite")).status, 403);
  assert.equal(
    (await join(replacement, (await invite(member)).code)).status,
    200,
  );
  assert.deepEqual(
    await (await call(replacement, "scores", undefined, "GET")).json(),
    { scores: [{ name: "Ava", score: 8, pictureId: 3 }] },
  );
});

test("a seeded family member syncs before accepting terms but reports only after", async (t) => {
  const { post, token, call, sql } = await setup(t);
  const host = "Bearer " + token;
  assert.equal((await post("Kim", 5)).status, 200);
  const picture = { name: "Kim", pictureId: 1 };
  assert.equal((await call(host, "picture", picture, "PUT")).status, 200);
  assert.equal((await call(host, "scores", undefined, "GET")).status, 200);
  const report = () =>
    call(host, "board/report", { name: "Kim", reason: "bullying" });
  assert.equal((await report()).status, 403);
  assert.equal(sql.prepare("SELECT count(*) n FROM name_reports").get()?.n, 0);
  assert.equal((await call(host, "terms", terms)).status, 200);
  assert.equal((await report()).status, 200);
  assert.equal(sql.prepare("SELECT count(*) n FROM name_reports").get()?.n, 1);
});

test("setup requires membership, terms and strict names even on board zero", async (t) => {
  const { token, device, call, post, sql } = await setup(t);
  const host = "Bearer " + token;
  const save = (auth: string, name: string) =>
    call(auth, "board/name", { name });
  assert.equal((await save(await device(), "Pip")).status, 403);
  assert.equal((await save(host, "Pip")).status, 403);
  await call(host, "terms", terms);
  assert.equal(
    (await call(host, "board/name", { name: "Pip", score: 0 })).status,
    400,
  );
  await post("A", 4);
  for (const name of [
    "A",
    "Ava Lee",
    "abcdefghijklM",
    "Admin",
    "Pip-Pop",
    "JaneDoe",
    "Aвa",
  ])
    assert.equal((await save(host, name)).status, 422);
  const add = (name: string) => save(host, name);
  const race = await Promise.all([add(" E\u0301va "), add("Éva")]);
  assert.deepEqual(
    race.map((r) => r.status),
    [200, 200],
  );
  assert.equal((await add("ÉVA")).status, 200);
  const read = async () =>
    (await call(host, "scores?totals=1&roster=1", undefined, "GET")).json();
  assert.deepEqual(await read(), {
    scores: [{ name: "A", score: 4 }],
    roster: [{ name: "Éva" }],
  });
  assert.equal(
    (await call(host, "board/report", { name: "Éva", reason: "personal_info" }))
      .status,
    200,
  );
  assert.equal((await call(host, "board/remove", { name: "Éva" })).status, 200);
  assert.equal((await add("Éva")).status, 410);
  assert.equal((await post("Éva", 2)).status, 410);
  assert.equal(sql.prepare("SELECT * FROM family_names").get(), undefined);
});

test("joined players see unscored names and existing pictures until a genuine zero", async (t) => {
  const { env, token, call, create, join, invite, device } = await setup(t);
  env.BOARD_SHARING = "on";
  const host = await device(),
    guest = await device();
  await create(host);
  await join(guest, (await invite(host)).code);
  const read = async (auth = guest, path = "scores?totals=1&roster=1") =>
    (await call(auth, path, undefined, "GET")).json();
  const add = (name: string) => call(host, "board/name", { name });
  assert.equal((await add("Jane Doe")).status, 422);
  for (const name of ["Kit", "Pip"])
    await call(host, "picture", { name, pictureId: 17 }, "PUT");
  for (const name of ["Pip", "Mia"])
    assert.equal((await add(name)).status, 200);
  assert.deepEqual(await read(), {
    scores: [],
    roster: [{ name: "Mia" }, { name: "Pip", pictureId: 17 }],
  });
  assert.deepEqual(await read("Bearer " + token), { scores: [], roster: [] });
  for (const path of ["scores", "scores?totals=1", "scores?roster=1"])
    assert.deepEqual(await read(guest, path), { scores: [] });
  await call(guest, "scores", { name: "Pip", score: 0, durationMs: 5000 });
  assert.equal((await add("PIP")).status, 200);
  assert.deepEqual(await read(), {
    scores: [{ name: "Pip", score: 0, pictureId: 17 }],
    roster: [{ name: "Mia" }],
  });
  assert.equal(
    await (await call(guest, "scores", undefined, "GET")).text(),
    '{"scores":[{"name":"Pip","score":0,"pictureId":17}]}',
  );
  assert.equal(
    (await call(guest, "board/remove", { name: "Pip" })).status,
    200,
  );
  assert.equal((await add("Pip")).status, 410);
  assert.deepEqual(await read(), { scores: [], roster: [{ name: "Mia" }] });
});

test("setup shares the last slot with scores and pictures", async (t) => {
  const { sql, call, token, post } = await setup(t);
  const host = "Bearer " + token;
  await call(host, "terms", terms);
  sql.exec(
    "WITH RECURSIVE seq(n) AS (VALUES(1) UNION ALL SELECT n+1 FROM seq WHERE n<30) INSERT INTO player_pictures(board,canonical,picture_id) SELECT 0,'player'||n,1 FROM seq",
  );
  const add = (name: string) => call(host, "board/name", { name });
  await add("Kim");
  const race = await Promise.all([add("Pip"), post("Zoe", 1)]);
  assert.deepEqual(race.map((r) => r.status).sort(), [200, 409]);
  assert.equal((await add("KIM")).status, 200);
  assert.equal((await post("Kim", 9)).status, 200);
  assert.equal((await add("Milo")).status, 409);
});
