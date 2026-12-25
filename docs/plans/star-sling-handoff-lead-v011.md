# Star Sling lead handoff (v0.1.11, written 2026-12-25 about 2:50 PM CT)

`W` = `C:\Users\dirty\projects\.worktrees\star-sling`. Report to Skippy only. Code goes through developer subagents or the routed Codex launcher. Never run Gradle or an emulator on Valhalla.

## Shipped

v0.1.10: tag pushed, release run 51843120966, signed and published. Owner installed on the phone (scores intact, pop "Feels instant"). Wall board auto-updated through Family HQ at 2:38 PM CT, kiosk locked. Board pop timing from a real game: 18 pops, median 75 ms tap-to-audio-output estimate (`dk-0ffd8daa` note). No adb install is ever needed for the board: Family HQ installs new releases itself when no game is open.

## Hard gates

- **Family scores must not be lost** (owner: "Its imperative that through these updates my family not lose its scores"). No uninstall or clear-data. The gate is written into both plans.
- **Wall board: no input at all for the rest of 2026-12-25.** Read-only adb (`logcat`, `dumpsys`, `screencap`) is fine. Board is `adb -s 192.168.1.41:42177` (port may change). Never touch the phone at .83. No Family HQ or allowlist changes.
- **Ask Skippy "ready" before the live 0006 migration** (family-device confirmation is the owner's step).

## Tonight, after 10 PM CT (not scheduled; the lead must do it)

Only after two screencaps a minute apart show the idle clock screen with no touch events between:
- Family scores on the board still show: Lorelei 244, Graeme 190, David 167, Ry 103, Cay 67, Theo 67, Finn 42, Winnie 39, with pictures (before-screens in `.tmp/board-v0110/`). `run-as` is refused (not debuggable), so this is a screen read.
- Settings and How to play, Back to Family HQ, 180 s idle exit.
- Re-check the screen before every input.
- Noted: a lead tap on "Family scores" may have picked level 3 on a family member's picker at about 2:41 PM; no shot was fired by the lead.

## Waiting on the owner

Mockup card, Needs You key `star-sling-v0111-mockups`: headers and visual items.
- http://192.168.1.33:8790/headers-overview.png and http://192.168.1.33:8790/visual-overview.png
- Served by a hidden node process (PID 29164, `.tmp/lan-mockups/serve.cjs`, PNG copies in `site/`), stops itself after 48 hours.
- Stars: the owner WANTS big stars mostly at the top and none at the bottom (that is the mockup shown).
- The approved account mockups drew the wall board landscape; it is portrait 1080x1920. Redo those four wall screens before building (`dk-7fed9e04` note).

## v0.1.11 queue

1. `dk-f98e32c0` headers (first). Cause: `MenuPage` centers the menu under a separate Back row. Check larger font scale: the owner's phone showed the Settings pill overlapping the title, which the mockup reconstruction did not reproduce.
2. `dk-65d7626c` resume at the level reached (built, see below).
3. `dk-d8996140` stars, `dk-b1803cba` new background each level, `dk-eb0adb32` image-only picture icons plus hearts etc., `dk-af495c90` curved animated bow string.

Visual build waits for the owner's mockup answer. Also open: `dk-a8d2cf77` (v0.1.10 review notes), `dk-963d16f1` (hidden name; goes in the family-boards Android slice).

## Perfect-shot tests (`dk-663e13a6`)

Plan `docs/plans/star-sling-perfect-shot-tests.md`. Do before family-boards device checks. Validators use these tests instead of playing by hand.

## Family boards (release after v0.1.11 work starts)

Plan `docs/plans/star-sling-family-boards.md` (Chosen scope). Worker slice F1 is done on `work/dk-7fed9e04/sf1` (38 tests pass, sharing off, nothing deployed, not merged or reviewed). Android slice F2 is not started; hold it until the resume-level change merges. Deferred: `dk-959b1a21`, `dk-b8e9c590`, `dk-f3b66488`, `dk-5ab3702a`. Open: COPPA consent for under-13 typed names before any public release. Live 0006 and the S2c APK stay held.

## Running now

| Work | Where | State and ETA |
|---|---|---|
| Perfect-shot tests, Astra build (large-coding) | `W\perfect-tests`, `work/dk-663e13a6/s1` at aa68a13, one uncommitted change in `scripts/android/perfect-tests.ps1` | running; waiting for ANU, which other projects were using. Guess 30-60 min. Report: `.tmp\report.md`. If it dies: `node ~/.claude/hooks/usage/accounts/dispatch.js --resume <report.md>.job.json --prompt-file <next.md>` |
| Resume-level, Sonnet developer-light subagent | `W\resume-level`, `work/dk-65d7626c/s1` at 9655133 | committed; no final report yet (likely waiting on ANU). It dies with the old lead session: check ANU `fastCheck`/`androidDebug` results for that SHA, or re-dispatch verification. Guess 15 min |

## Branches and worktrees

Main is 98ef179 plus this handoff, ahead of `origin/main` by docs and Docket commits, not pushed.

| Worktree: branch | SHA | State |
|---|---|---|
| `settings-v0110`: `work/dk-e0deeb76/s1` | 2df0ac0 | landed in main (v0.1.10) |
| `audio-v0110`: `work/dk-0ffd8daa/s2` | 877429b | landed (v0.1.10) |
| `settings-mockups`: `work/dk-e0deeb76/smockups` | b3b6669 | landed |
| `accounts-mockups`: `work/dk-7fed9e04/smockups` | 07b6de9 | landed (80a45a2) |
| `headers-v011`: `work/dk-f98e32c0/smockups` | 6b991fa | in flight: lead, waiting on the owner card (`dk-f98e32c0`) |
| `visual-v011`: `work/dk-eb0adb32/smockups` | ad1db88 | in flight: lead, waiting on the owner card (`dk-eb0adb32`) |
| `perfect-tests`: `work/dk-663e13a6/s1` | aa68a13 | in flight: Astra job |
| `resume-level`: `work/dk-65d7626c/s1` | 9655133 | in flight: developer-light, see above |
| `boards-f1`: `work/dk-7fed9e04/sf1` | 41315cb | filed under `dk-7fed9e04`: built, awaiting F2 and review |
| `boards-s2d`: `work/dk-14706238/s2d` | cb821ba | filed under `dk-14706238`: source for F1/F2, not merged |
| `boards-s2a`, `boards-s2b`, `boards-s2c`, `boards-staging`, `boards-mockups` | 964c801, 4cd20c6, e8dc164, 01d367f, 7590c7c | filed under `dk-14706238`: contained in s2d |
| `validate-s2` (detached cb821ba), folder `s2-evidence-1225` | | filed under `dk-963d16f1`: slice 2 verdict and evidence; delete when F2 is validated |
| `sound-v019`, `sound` | 68f7262, 4306e3e | landed (v0.1.9, v0.1.8) |
| `avatar-mockups` (one untracked or modified file), `dk-0b2c6c6e`, `pictures-s1`, `visual-SFxTZTruriXQ4WgZ`, `hud-v017` | | merged; left for the daily sweep (`hud-v017` has an inflight marker, remove by hand) |
| `diag-pop`, `diag-sound` | | deleted |

Staging Worker stays up (synthetic data); tear down after device validation.

## Update: owner approved the v0.1.11 mockups (Mailbox, 2026-12-25; overrides "Waiting on the owner")

- Headers (Settings and Family scores): **Approve**. Pictures, level skies, bow string: **Approve**. Visual builds are unblocked; the new lead builds v0.1.11.
- Stars: the card said the star panel was being redrawn. That card text was stale. Build the owner's words ("a majority at the top and non at the bottom"), which `visual-stars.png` on the branch (ad1db88) shows.
- Merge the mockup branches `headers-v011` (6b991fa) and `visual-v011` (ad1db88) before building from them.

## Update: resume-level finished; Astra job stays running (overrides "Running now")

- **Resume-level (`dk-65d7626c`): built**, `work/dk-65d7626c/s1` at 96551331a8a7d18ab11d31cc8e5aa20028e40c50. ANU `fastCheck` (`j-my3g98m14b13ffd1`) and `androidDebug` (`j-my3g99j70d1b7c42`) passed. Not merged, reviewed or device-checked. No Worker change or deploy. Picker is now `1..floor(best/30)+1` (best 30-59 offers 1-2); the perfect-shot tests' picker assertion must match. Open: a player who quits or is killed mid-run does not get that level remembered (saved only when a run ends); decide whether "where you left off" needs that.
- **Perfect-shot tests (`dk-663e13a6`): the new lead picks this up.** Astra job in `W\perfect-tests`, resumable from `.tmp\report.md.job.json`; check `.tmp\report.md` first.
- No subagents remain running.

## Update: perfect-shot job stopped (2026-12-25 2:55 PM CT; overrides "stays running")

- Stopped with TaskStop so the old lead could close. `W\perfect-tests` is at aa68a13 with one uncommitted change in `scripts/android/perfect-tests.ps1` (keep it). No report yet; the three-run acceptance is not shown.
- Resume, from any directory, with a short follow-up prompt file: `node ~/.claude/hooks/usage/accounts/dispatch.js --resume C:/Users/dirty/projects/.worktrees/star-sling/perfect-tests/.tmp/report.md.job.json --prompt-file <next.md>`
- ANU: no emulator process was listed right after the stop. Check `anu_job` list for a queued or running job of this project before resuming.
- Nothing is running now.

## Update: everything stopped (about 3:00 PM CT)

- TaskStop had left the perfect-shot Codex worker running. Its local process tree and the ANU test run it started were ended by hand. A cut-off emulator disk may remain under `G:\star-sling-ci\perfect-663e13a6` or `G:\star-sling-ci\tmp`; check and delete before the next run (our folder only). `W\perfect-tests` may have changed after the 2:55 note: check `git status` there.
- The LAN mockup server is stopped (mockups are approved), so the phone links no longer open.
