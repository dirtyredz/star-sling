# Star Sling lead handoff (after the v0.1.11 release, written 2026-12-25 about 7:55 PM CT)

`W` = `C:\Users\dirty\projects\.worktrees\star-sling`. Report to Skippy only. Never run Gradle or an emulator on Valhalla. Replaces `star-sling-handoff-lead-v011.md`.

## Released

v0.1.11 (`c0c052f`, tag pushed, run 51875735772) is signed and published. The wall board installed it through Family HQ at 7:40 PM CT. The owner installed it on the phone and reported that scores look right.

- Live D1: only `0005_widen_player_pictures.sql` applied; score and picture inventory hashes were identical before and after (scores 1, shot_scores 8, player_pictures 5). Worker version `178f9a04-ac97-4089-b574-84ab1e07a9b7`; live smoke read 8 scores, 5 with pictures.
- Restore point: bookmark `0000011a-00000000-0000514d-1a098a8399a3beffd75e9c563752d7ce`. Private export `C:\Users\dirty\star-sling-backups\pre-0005-20261225-1911.sql` (family data; never commit).
- `0006_private_boards.sql` stays held. On rebase the held Worker code must carry `extra_id` (see GOTCHAS).
- Cloudflare commands run from `C:\Users\dirty\projects\family-command-center`: `npm run secrets -- cloudflare-run -- star-sling <bookmark|inventory|export|migrate|deploy|moderate>`. Never use FCC's token directly.

## Next work (owner feedback on the installed v0.1.11; not started)

Owner phone install confirmed, scores look right (inbox `star-sling-install-0-1-11`). The six release items are closed; the board score check still runs at 10:05 PM.

| Item | Owner ask |
|---|---|
| `dk-e291afa5` (P1) | background scrolls up as the arrow flies, all levels |
| `dk-df3b3882` (P2) | level 6 moon too close to the city |
| `dk-f8ab900f` (P1) | stop repeating backgrounds; setting to choose one; first stays default; others reserved as purchasables |

Each item holds the verbatim ask table. Visual items go to Astra, with mockups if the look is unclear. Confirm whether per-level changing stops before building dk-f8ab900f.

## Perfect-shot tests (stopped; fresh lead decides)

`a0a396b` is in local `main`, not pushed (test-only). Sign-off 1 FAILED. The approved three-run validator ended INCONCLUSIVE at 9:40 PM CT: run 1 passed 3/3 with no skips (`perfect-55a89fc992f24c299026f4353f68dc7b`); runs 2 and 3 never ran because ANU was busy. Verdict: `W\validate-perfect\.tmp\verdict.md`. No second sign-off was run and nothing was pushed; ask Skippy before another round. It also noted that no test asserts best score 61 AFTER relaunch (PerfectRunTest checks it before closing). The `dk-663e13a6` closure entry is still to write.

Because those commits sit in `main`, the docs commits after them (this handoff, the closed items, the new feedback items) are unpushed too.

## 10:05 PM board check (schedule `star-sling-board-check-1225`, Skippy forwards it)

1. Read-only: Family HQ in front, no game, nobody using it (`C:\Users\dirty\AppData\Local\Android\Sdk\platform-tools\adb.exe -s 192.168.1.41:42177`; two screencaps a minute apart).
2. Ask Skippy for "ready" before any input.
3. Family scores must still show (before-screens in `.tmp/board-v0110/`): Lorelei 244, Graeme 190, David 167, Ry 103, Cay 67, Theo 67, Finn 42, Winnie 39, with pictures. Also Settings, How to play, Back to Family HQ, idle exit.
4. The release items are already closed; if scores are missing, stop and report to Skippy (restore point above).

Never touch the phone (.83).

## After release

- New picture picked on one install shows on the other (both installs are done once the board check passes).
- One passive `adb logcat -d -s SlingTiming:I` read after a real game (none since install); compare with the 75 ms median on dk-0ffd8daa.
- `dk-da56e5fe`: Star Sling's own Cloudflare login and script.
- `dk-4e34780e`: ignored `commit()` failure (deferred).
- Cosmetic: on the board a background star sits between the words of the Family scores title.
- Family boards F2 (`docs/plans/star-sling-family-boards.md`): resume-level is merged, so it is unblocked; build on schema 7.

## Branches and worktrees

| Worktree: branch | State |
|---|---|
| `perfect-tests`: `work/dk-663e13a6/s1` | landed in local main, not pushed |
| `integrate-v0111`, `headers-build`, `pictures-v011`, `skies-build`, `resume-level` | landed (v0.1.11); leftover `.tmp` blocks auto-prune |
| `headers-v011`, `visual-v011`, `settings-v0110`, `audio-v0110`, `settings-mockups`, `accounts-mockups`, `sound-v019`, `sound` | landed earlier |
| `boards-f1` (41315cb) | filed under dk-7fed9e04: built, awaiting F2 and review |
| `boards-s2a`, `boards-s2b`, `boards-s2c`, `boards-s2d`, `boards-staging`, `boards-mockups` | filed under dk-14706238, not merged |
| `validate-perfect` (detached) | filed under dk-663e13a6: verdict evidence; delete after |
| `validate-s2` (detached) | filed under dk-963d16f1; delete when F2 is validated |
| `avatar-mockups`, `dk-0b2c6c6e`, `pictures-s1`, `visual-SFxTZTruriXQ4WgZ`, `hud-v017` | merged; daily sweep (`hud-v017` has an inflight marker) |

Staging Worker is still up (synthetic data); tear down after family-boards device validation. Validation evidence: `W\validation-058585a`, `W\validation-2284012c-connected`.
