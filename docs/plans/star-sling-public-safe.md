# Public-safe leaderboard (v0.1.1) — dk-cdc82efc

## Owner asks (verbatim)

| # | Owner's words | Real-data acceptance check | Status |
|---|---|---|---|
| 0 (top) | "Ok failed to get across how the game is suppose to play. You launch and the arrow and it keeps flying popping every balloon it hits and your score is the number of ballons you hit" (owner, 12-24, relayed by Skippy) | On a real device one launch flies on through the stack, pops every balloon in its path, and the score equals the number popped. | kept |
| 0b | "Single" (owner, 12-24, answering one shot or several per game) | One launch is the whole game; its pop count is what lands on the leaderboard. | kept |
| 5 | "It should be a steady swing, poddible levels make the swing faster" (owner, 12-24) | Levels part: none. The steady swing stays. | levels dropped with owner OK (12-24, choice card); steady swing kept |
| 1 | "I dont want to hassle with one time setups, but want to assume this could be public" (owner, 12-24, relayed by Skippy) | Install the public release on a phone and the board with no setup step; scores sync both ways; no shared secret exists in the APK, repo or releases. | kept |
| 2 | "Leader board needs to exist outsife the app so i can see kids score on my phone and vise versa" (owner, 12-24) | A board score shows on the phone and the reverse. | kept |

## Plan

Goal: the app and repo can be public with no shared secret and no per-device setup.

- Device identity: the app registers on first use with `POST /v1/devices` and stores its own token (app-private storage, backup stays off). The Worker stores only a hash. A revoked or unknown token (401) is re-registered once; a revoked device (403) is not.
- Reads and writes need a device token. Reads return first names and scores only.
- Defenses in the Worker: accept 0..30 on /v2/scores and check active time against the swing and flight, rate limits per device and per IP (including registration), name length cap (existing 1-24), a small bad-word filter, request size cap. Stored IPs are hashed and expire. Device rows are bounded.
- Owner tools (scripts, no UI), dry-run by default, through `wrangler d1 execute`: list and delete junk names; list and revoke a device.
- Migration 0002 adds defenses. Migration 0003 starts shot_scores empty and preserves scores for v0.1.0.
- Before the public flip, remove STAR_SLING_KEY everywhere including the Worker secret, Gradle injection, workflow, deploy script, docs, provision.ps1. Only the API base URL (not secret) is built in.
- Release: version 0.1.1 (code 2). android-release.yml and publish.mjs must work on a public repo: drop the private-repo gate, keep tag-only trigger on the self-hosted runner, and check nothing assumes privacy.

Out of scope: per-device setup, admin HTTP endpoints, accounts, UI for moderation, sounds, difficulty tuning.

Acceptance: headless tests for registration, revocation, impossible score, rate limits, bad name, name/score-only reads, and the app's register-then-sync path with fakes. Never call the live server from tests.

Fast gate: the commands in CLAUDE.md (dry runs only) and ANU fastCheck.

Validation: after deploy and release, on the real phone and board: install with no setup, earn a score on each, read it on the other.

## Before flipping the repo to public (lead, in order)

1. With Skippy approval (dk-fa15e1bf), deploy the transition Worker. Upgrade both devices and verify sharing. Then remove src/worker/legacy.ts, its dispatch in index.ts and its transition test. Redeploy with approval, delete the Worker and GitHub STAR_SLING_KEY secrets and verify /v1/scores is gone. Keep the old table until the owner approves deletion.
2. Delete the v0.1.0 release and every Actions artifact and workflow run log that contains the old build.
3. Scan git history again.
4. Flip, then set fork-PR approval to all_external_contributors and read it back. Never approve fork runs.

Step 1 device check, amended (Skippy, 12-24, dk-5f166a41): the owner's phone is on v0.1.2 or later (they confirmed the v0.1.2 checks at 8:40 PM CT) and the board has never had Star Sling; its first install will be v0.1.3 or later. No installed client uses /v1 or the shared key, so the two-device sharing check is not a precondition for removing them. It stays open as a post-board-install check. Skippy approved the removal on this basis. After deploy the lead verifies that GET and POST /v1/scores return 404.

## Amendment (relayed by Skippy, 12-24)

| # | Owner's words / ruling | Real-data acceptance check | Status |
|---|---|---|---|
| 3 | Owner asked whether the board still allows multiple players (relayed by Skippy) | A device token identifies the device only. Several players on one device each keep their own name and best ("Who's playing" and "Switch player"), shared across phone and board. | kept |

- The owner accepts that first names and scores are readable.
- Transition: while the repo is private, the new Worker also accepts v0.1.0's shared key (existing `STAR_SLING_KEY` secret) until the phone and board are on v0.1.1. No new build carries the key. Remove the secret and this path before any flip.
- Do not deploy until Skippy sends the approved cloudflare-run command.

## Release runner on a public repo (decided 12-24)

Keep releases on the self-hosted ANU runner (`ss-ci`). The alternative, building outside Actions with `anu_run`, would break the signing broker, which requires a successful CI run id.

- The only workflow stays triggered by `v*` tags; no `pull_request` or `pull_request_target` workflow is added.
- Immediately after the flip: set fork-PR approval to `all_external_contributors` and read it back. Never approve a fork run.
- Remaining risk: a fork PR can add a workflow that targets the runner; the approval setting is the only guard. `ss-ci` is a standard account limited to its own folders.

## Piercing shot (owner correction; replaces the one-balloon hit rule in star-sling-android.md)

- The arrow does not stop. It flies straight along the aim at launch and pops every balloon whose hit circle it crosses. Score for a shot = balloons popped.
- Balloons still shrink with height; the swing is steady.
- A game is ONE shot (owner: "Single"). Score = balloons that arrow pops, 0..30; that goes on the leaderboard. No multi-shot, level-sum or level-advance code. One steady swing speed (the current level-1 speed) until the owner says otherwise.
- Server limit follows: 0 <= score <= 30.
- Old totals mean something else: v0.1.1 starts a fresh leaderboard, and scores from v0.1.0 are not mixed into it (approved, Skippy 12-24). Use a new table; keep the old one until the owner confirms deletion.
- Built as a second slice after the auth/defense build lands.
- Speed: one steady swing speed for everyone, held in a single constant (owner chose this, 12-24, choice card).

## Validation

- **Baseline (before leg), `738bb16` / v0.1.0, established from source; not measured on a device (v0.1.0 has not been run on one):** a launch can pop at most one balloon and stops; the score is a run total over many launches; every install carries one shared leaderboard key compiled into the APK; standings are read and written on `/v1/scores` with that key.
- **After leg, v0.1.1 on the real phone and board:**
  1. Install with no setup step on both.
  2. Row 0 / 0b: one launch flies on through the stack; count the popped balloons; the score equals that count and the game ends.
  3. Row 2: each device's score appears on the other after a refresh.
  4. Row 3: two names on one device keep separate bests, using Switch player.
  5. Row 5: watch at least three full sweeps before firing, and again on a later game; the swing keeps the same speed throughout. Record the result under row 5.
