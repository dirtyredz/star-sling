# Star Sling lead handoff (after v0.1.7, 2026-12-25 about 11:10 AM CT)

The lead reports to Skippy only. Never run Gradle on Valhalla (ANU only). Code changes go through developer subagents.

## Released
- v0.1.7 (4a04d7b, release run 51816056560) is signed and published; releases/latest verified with `star-sling.apk` and `SHA256SUMS`. Worker unchanged.
- **Owner check open (Skippy raises it):** on phone and family board at Level 1 the balloon reaches the top, level is at the side, no grip stub, a tap on a balloon beside "Family HQ" launches. The board is updated by hand. `dk-c514daf0` stays open until then. Plan: `star-sling-v017.md`.
- `dk-98c37afe` closed: shipped in v0.1.6, owner check dropped (Skippy).

## v0.1.8 sound (`dk-3afeab5c`)
- Branch `work/dk-3afeab5c/sound` at **8d6ee19** (worktree `sound`), includes main 4a04d7b, version 0.1.8 (code 9). ANU `fastCheck` and `androidDebug` pass.
- Four review lenses ran on 25dde2a; fixes are in 8d6ee19 (board Back, one pop per balloon, stream cleanup, save-failure stop).
- **Left:** `gate-cli.js retake` the worktree; sign-off (Skippy approved) launched with `cli.js review-launch codex-review` (a direct dispatch does not record the verdict); clear; merge; push; tag v0.1.8; Skippy signs.
- Post-apply owner check: listen on phone and board, Sound toggle, and Back from Settings on the board exits to Family HQ. Nothing has been heard yet. The family board gains a small Settings button. Plan: `star-sling-v018.md` (on the branch).

## Slice 2 private boards (`dk-14706238`, open)
| Branch (worktree) | SHA | State |
|---|---|---|
| `work/dk-14706238/s2b` (`boards-s2b`) | 4cd20c6 | Worker S2a+S2b, includes mockups and s2a. Sign-off round 1 FAILed: missing validation, and live invite/join (fixed). **Round 2 not run.** |
| `work/dk-14706238/s2c` (`boards-s2c`) | e8dc164 | Android app, includes s2b. Lenses done, fixes in, ANU green. **Sign-off not run.** Does not contain v0.1.7 or sound: merge main first (expect conflicts in `StarSlingApp.kt`, `PlayScreen.kt`), take the next version number, rerun ANU. |
| `work/dk-14706238/sstaging` (`boards-staging`) | 01d367f | `scripts/cloudflare/staging.mjs` and the synthetic-data Validation amendment. Not reviewed or merged. |
| `smockups`, `s2a` | 7590c7c, 964c801 | Contained in s2b. |

Gate claims are still in flight on `boards-s2b` and `boards-s2c`; use `retake`. The third sign-off round on the same change is ESCALATE TO SKIPPY.

Owner rulings: mockups approved; the owner's phone owns the family board; keep the grown-up check and sharing switch; family devices are admitted with `moderate admit` until S3 (`BOARD_SHARING` off). The S2c APK waits for the live Worker cutover.

### Validation: INCONCLUSIVE, not a PASS
Full verdict: `star-sling-s2-staging-compare.md` (beside this file). a4c7ba1 against 4cd20c6 over HTTP met its targets: unrelated rows 4 to 0, unrelated writes 2/2 to 0/2, used code refused, family data identical, legacy shapes 12/12. **Not measured:** rendered join time, real runs on published clients, traffic with sharing off, Play updater (moved to S3), report/hide/remove, stale uploads after removal, code expiry. The device measures need app builds pointed at staging; none exist. Sign-off needs a validator PASS, so the next lead must either get those builds measured or ask Skippy to rule on scope.

## Staging
Up and running the candidate 4cd20c6: `https://star-sling-staging.dirtyredz60.workers.dev`, D1 `star-sling-staging` (5d659e2e-718d-4c25-85e0-139f8e42f0dd), synthetic data only, sharing on. Device tokens: `family-command-center/.tmp/star-sling-staging/devices.json`. Probe scripts: `star-sling/.tmp/staging-probe.mjs`, `staging-access.mjs`.
**Recommendation: keep** until the device validation is done, then `star-sling staging teardown`. Superseded 2026-12-26: never tear staging down, `scripts/cloudflare/run.mjs` pins its D1 ID.
Each `cloudflare-run` call is an owner-approval prompt. Run them from the lead's root session in the foreground, plain `npm --prefix C:/Users/dirty/projects/family-command-center run secrets -- cloudflare-run -- star-sling staging <step>`; from a subagent they are deferred at once. Never retry a held or denied one.
Not done: the dk-c7e91bba post-apply check (family-command-center). The live before-reading was skipped on Skippy's decision; confirm from `cloudflare-run`'s log that only staging commands ran.

## Live cutover (needs validation PASS, sign-off, and Skippy's go)
family-command-center has pinned 0006 (sha256 `4509ec693fd89f4d3dfac7c71745e35f8f293f4163b7cb2a610227bb1708ff9f`) and added `star-sling moderate members` (FCC main 5dde7def). The s2b README and GOTCHAS still say both are missing: correct them before merge. If 0006 changes, the pin must change.
1. `moderate devices`; revoke every unrecognised installation (before the migration).
2. Export or time-travel bookmark.
3. `star-sling migrate` (0006).
4. `star-sling moderate members` against the reviewed list; revoke extras; set the owner to the owner's phone (match by count and last-seen).
5. `star-sling deploy`.
6. Compare scores and pictures. Then release the app.

`npm run deploy -- --live` must not be used: it migrates and deploys in one step.

## Other open items and branches
- Filed follow-ups: `dk-ccdcfd57`, `dk-3c696bf9`, `dk-ee45c819`, `dk-670a5bf9` (on the slice 2 branches), `dk-673750e1` (main).
- Worktree `hud-v017` (`work/v017`): merged and tagged; only an inflight gate marker keeps the sweep from removing it. Remove by hand.
- Merged or empty, left for the daily sweep: `avatar-mockups`, `dk-0b2c6c6e`, `pictures-s1`, `visual-SFxTZTruriXQ4WgZ`.
- This handoff commit on main is local, not pushed.
