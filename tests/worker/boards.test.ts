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
  const owner = await device();
  assert.equal(env.BOARD_SHARING, undefined);
  assert.deepEqual(await state(owner), {
    board: null,
    owner: false,
    termsVersion: 0,
    requiredTermsVersion: 1,
    sharingEnabled: false,
  });
  assert.equal((await create(owner)).status, 403);
  env.BOARD_SHARING = "on";
  assert.equal((await call(owner, "board", { termsVersion: 0 })).status, 400);
  assert.deepEqual(
    (await Promise.all([create(owner), create(owner)]))
      .map((r) => r.status)
      .sort(),
    [200, 409],
  );
  assert.equal(sql.prepare("SELECT count(*) n FROM boards").get()?.n, 2);
  assert.deepEqual(await state(owner), {
    board: 1,
    owner: true,
    termsVersion: 1,
    requiredTermsVersion: 1,
    sharingEnabled: true,
  });
  t.mock.method(Date, "now", () => 1800003600000);
  for (let i = 0; i < 4; i++) {
    assert.equal((await leave(owner)).status, 200);
    assert.equal((await create(owner)).status, i === 3 ? 429 : 200);
  }
});

test("family invites require owner acceptance, rotate, expire, and admit just one device", async (t) => {
  const { env, device, token, call, invite, join, sql, state, leave } =
    await setup(t);
  env.BOARD_SHARING = "on";
  const owner = "Bearer " + token,
    a = await device(),
    b = await device();
  sql.exec("UPDATE boards SET owner_device=1");
  assert.equal((await call(owner, "board/invite")).status, 403);
  assert.equal((await call(owner, "terms", terms)).status, 200);
  const first = await invite(owner);
  const { code, expires } = await invite(owner);
  assert.match(code, /^[A-HJ-NP-Z2-9]{8}$/);
  assert.equal(expires, 1800000900);
  assert.equal(
    sql.prepare("SELECT invite_digest FROM boards").get()?.invite_digest,
    createHash("sha256").update(code).digest("hex"),
  );
  for (const attempt of [
    join(a, first.code),
    join(b, "bad"),
    join(owner, code),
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
    owner: false,
    termsVersion: 1,
    requiredTermsVersion: 1,
    sharingEnabled: true,
  });
  assert.equal((await join(other, code)).status, 400);
  assert.equal((await call(member, "board/invite")).status, 403);
  const last = await invite(owner);
  assert.equal((await call(owner, "board/invite")).status, 429);
  t.mock.method(Date, "now", () => last.expires * 1000);
  assert.equal((await join(other, last.code)).status, 400);
  await invite(owner);
  await leave(owner);
  assert.equal(
    sql.prepare("SELECT invite_digest FROM boards").get()?.invite_digest,
    null,
  );
  assert.equal(
    sql.prepare("SELECT owner_device FROM boards").get()?.owner_device,
    null,
  );
  assert.equal((await call(member, "scores", undefined, "GET")).status, 200);
});

test("unless sharing is on, no invitation is issued or redeemed", async (t) => {
  const { env, device, token, call, invite, join, sql } = await setup(t);
  const owner = "Bearer " + token,
    guest = await device();
  sql.exec("UPDATE boards SET owner_device=1");
  assert.equal((await call(owner, "terms", terms)).status, 200);
  env.BOARD_SHARING = "on";
  const { code } = await invite(owner);
  delete env.BOARD_SHARING;
  for (const response of [
    await call(owner, "board/invite"),
    await join(guest, code),
  ]) {
    assert.equal(response.status, 403);
    assert.deepEqual(await response.json(), { error: 403 });
  }
  env.BOARD_SHARING = "on";
  assert.equal((await join(guest, code)).status, 200);
  assert.equal((await join(await device(), code)).status, 400);
});

test("malformed attempts use both device and IP limits", async (t) => {
  const { env, device, join } = await setup(t);
  env.BOARD_SHARING = "on";
  for (let n = 0; n < 2; n++) {
    const key = await device();
    for (let i = 0; i < 5; i++)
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
  assert.equal((await call(b, "board/remove", { name: "Ava" })).status, 403);
  assert.equal(
    (await call(a, "board/remove", { name: "Unknown" })).status,
    403,
  );
  assert.equal((await call(a, "board/remove", { name: "AVA" })).status, 200);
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
  const owner = await device();
  await create(owner);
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
      await call(owner, "scores", { name, score: 1, durationMs: 5000 }),
      await call(owner, "picture", { name, pictureId: 1 }, "PUT"),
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
    (await call(owner, "picture", { name: "Éva", pictureId: 1 }, "PUT")).status,
    200,
  );
  assert.equal((await post("Sh-ííít", 1)).status, 422);
  sql.exec("INSERT INTO shot_scores VALUES('shííít','Shííít',2)");
  assert.equal((await post("Shííít", 3)).status, 200);
});

test("score and picture race for the last slot, existing names remain editable", async (t) => {
  const { post, sql, call, token } = await setup(t);
  sql.exec(
    "WITH RECURSIVE seq(n) AS (VALUES(1) UNION ALL SELECT n+1 FROM seq WHERE n<31) INSERT INTO player_pictures SELECT 0,'player'||n,1 FROM seq",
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
  const owner = await device(),
    guest = await device();
  await create(owner);
  const { code } = await invite(owner);
  sql.exec(
    "CREATE TRIGGER stop_claim BEFORE UPDATE OF invite_digest ON boards BEGIN SELECT RAISE(ABORT,'failed claim'); END",
  );
  assert.equal((await join(guest, code)).status, 503);
  assert.equal(((await state(guest)) as { board: number | null }).board, null);
  sql.exec("DROP TRIGGER stop_claim");
  assert.deepEqual(await (await join(guest, code)).json(), {
    board: 1,
    owner: false,
    termsVersion: 1,
  });
});

test("family owner removal blocks stale published clients without changing another score", async (t) => {
  const { sql, post, token, call } = await setup(t);
  const owner = "Bearer " + token;
  sql.exec("UPDATE boards SET owner_device=1");
  await post("O'Neil", 10);
  await post("Kim", 5);
  const name = "O'Neil";
  const picture = () => call(owner, "picture", { name, pictureId: 1 }, "PUT");
  await picture();
  const remove = () => call(owner, "board/remove", { name });
  assert.equal((await remove()).status, 403);
  await call(owner, "terms", terms);
  assert.equal((await remove()).status, 200);
  assert.equal((await picture()).status, 410);
  assert.equal((await post("O'NEIL", 11)).status, 410);
  assert.deepEqual(
    await (await call(owner, "scores", undefined, "GET")).json(),
    { scores: [{ name: "Kim", score: 5 }] },
  );
});
