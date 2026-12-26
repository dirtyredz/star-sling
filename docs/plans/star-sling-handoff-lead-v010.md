# Star Sling lead handoff (mid v0.1.10, 2026-12-25)

The lead reports to Skippy only. Never run Gradle or an emulator on Valhalla (ANU only). Code changes go through developer subagents. `W` below is `C:\Users\dirty\projects\.worktrees\star-sling`.

## Update, about 12:55 PM CT (read first; overrides the tables below)

- **Slice 2 validator finished: INCONCLUSIVE, one FAIL.** Report `W\s2-evidence-1225\report.md`; pending lead reads in `readouts.md` beside it. No re-run now (Skippy).
- **Settings build still running** (`W\settings-v0110`, `work/dk-e0deeb76/s1`). Six live captures are committed (9ed43f0), then 97992e4 fixes a resource import; it was rebuilding on ANU. Report lands in `.tmp\report.md`; resume with its `.job.json` if it died.
- **After it finishes:** delete `G:\star-sling-ci\tmp\s2-android` (~16 GB emulator disks, our CI folder only) on ANU with no emulator running. That clears the disk hold on the queued audio `fastCheck`.
- **Accounts plan** now carries the owner's rulings through 2c84adb: device-level age, World needs sign-in, multi-player recovery, members' equal board powers, board survives its creator, plus flagged items (COPPA consent, abuse guard, a board with no member device left, decisions 1 and 2).

**Final state (supersedes the Settings and disk bullets above):** no jobs of the previous lead are still running. The Settings build is done at 53af8c8 on `work/dk-e0deeb76/s1` (version 0.1.10, code 11; six real captures, 140 KB; ANU `assembleDebug` passed). Still to do for it: ANU `fastCheck` and `androidDebug` via the MCP, merge the audio branch `work/dk-0ffd8daa/s2`, lenses, sign-off, validator against 7773129, merge, tag. The emulator disks are deleted (G: 45.1 GB free), so the queued audio `fastCheck` `j-my3bp1vg710003fe` can run; check it. The accounts decisions card was answered only "this is old card": decisions 1 and 2 stay open.

## Acceptance checks for the amended family boards

From the slice 2 validator (`dk-14706238`, `dk-7fed9e04`):

- A hidden name shows nowhere after restart, including "Hidden here" (`dk-963d16f1`, failed).
- Gameplay on every published client (a4c7ba1 and v0.1.1–8), confirmed on a second client.
- Migration inventory: scores, spellings and pictures preserved (phone pickers showed picture 8 for `nolo`; the reference said 7).
- A report reaches the operator queue.
- Code expiry leaves membership unchanged.
- Offline pending improvements, owner removal and stale uploads cannot restore a removed name.
- Behaviour with the Worker's sharing switch off.
- Join median stays within 30 s (measured 25.8 s; one run 34.7 s).

## Background jobs still running at handoff

They are Codex jobs started by the previous lead's session. If closing that session kills one, resume it on the same account with `node ~/.claude/hooks/usage/accounts/dispatch.js --resume <output>.job.json --prompt-file <next.md>`. Each writes its final report to the output file (empty until done); progress is in `<output>.events.jsonl`.

| Job | Worktree / branch | Output file | State when written |
|---|---|---|---|
| Slice 2 validator (Astra, started about 11:25 AM CT, 90 min budget) | `W\validate-s2` (detached cb821ba); its own `s2-before-1225`, `s2-after-1225` | `W\validate-s2\.tmp\verdict.md` | running; may list lead reads or a sharing-off redeploy it needs |
| v0.1.10 Settings + How to play (Astra) | `W\settings-v0110`, `work/dk-e0deeb76/s1` at 91e79fa | `W\settings-v0110\.tmp\report.md` | code committed (version 0.1.10, code 11); screenshots pending the ANU emulator |

Finished, not yet verified: **v0.1.10 audio**, `work/dk-0ffd8daa/s2` at 877429b (`W\audio-v0110`, report `.tmp\report.md`). ANU `fastCheck` job `j-my3bp1vg710003fe` (sync `j-my3bozn4815442e9`) is queued; `androidDebug` not yet queued.

**ANU disk hold:** G: has 37.3 GiB free and jobs need 40. `G:\star-sling-ci\tmp\s2-android` (15.8 GB) is the validator's emulator AVDs. Delete it once the validator and the Settings screenshots are done. Also `G:\star-sling-ci\s2-1225`, `settings-0110`.

## v0.1.10: contents and remaining steps

- Settings design A on every menu screen and in Pause; How to play with real emulator screenshots; Sound and Music toggles.
- Low-latency pop path (warm AudioTrack), always-on `SlingTiming` logcat line per pop, music on every screen including pause (silent when backgrounded, exited or Music Off).
- Steps: collect the Settings build, merge `s2` audio into `s1` (both touch `StarSlingApp.kt`; audio did not change the version), ANU `fastCheck` + `androidDebug`, review lenses and sign-off (`cli.js review-launch`), independent validator comparison for Settings against v0.1.9 (plan's Validation), merge, push main, tag `v0.1.10` (push main and the tag in separate commands), send Skippy the release run ID. Skippy signs.
- Plans: `docs/plans/star-sling-settings-howto.md` (on `s1`), `docs/plans/star-sling-v0110-audio.md` (on `s2`). Skippy has approved the review for this release path.
- **After the owner installs:** read the board's numbers with read-only adb, `adb -s 192.168.1.41:42177 logcat -d -s SlingTiming` (port may change; `adb mdns services`). adb is at `%LOCALAPPDATA%\Android\Sdk\platform-tools`. Report measured lag to Skippy; `dk-0ffd8daa` stays open until the owner's ears agree. Don't touch the device at .83.

## Kiosk finding

The family board runs a device-owner lock task. A second package installs but cannot open (`am` error 101), and `adb shell am task lock stop` cannot end it. No kiosk or allowlist changes (Skippy). On 2026-12-25 the board was verified afterwards: `mLockTaskModeState=LOCKED`, Family HQ in front, `.debug` copy removed. The throwaway probe is in `W\diag-pop` (delete when v0.1.10 ships).

## Holds

- **Live 0006 migrate and deploy, and the S2c APK: held** until the accounts plan says whether S2 stands.
- Staging stays up (`https://star-sling-staging.dirtyredz60.workers.dev`, synthetic data). Teardown after device validation (superseded 2026-12-26: never tear it down, `scripts/cloudflare/run.mjs` pins its D1 ID). Staging Cloudflare steps are owner-tier; run from the lead's root session only.

## Accounts (`dk-7fed9e04`)

Plan `docs/plans/star-sling-accounts.md` with its Chosen scope; trimmer done; web research `.tmp\accounts-research.md`. Sent to Skippy, who puts it to the owner. Not started: the phone mockups (Astra, `decide visual`) listed at the end of the plan. It settles `dk-a46cb855` (don't ask separately). S2 is amended, not shipped as built, so the 0006/S2c hold stays.

## Open items

- `dk-3afeab5c`, `dk-0ffd8daa` (pop lag), `dk-a962c220` (music): wait for the owner's check of v0.1.10.
- `dk-e0deeb76` (settings, v0.1.10), `dk-14706238` (slice 2), `dk-a46cb855`, `dk-7fed9e04`.
- Earlier follow-ups: `dk-ccdcfd57`, `dk-3c696bf9`, `dk-ee45c819`, `dk-670a5bf9` (slice 2 branches), `dk-673750e1` (main).

## Next visual work

Owner feedback, 2026-12-25 12:29 PM CT (the items quote it in full). Astra visual lane (`decide visual`); mockups for the new pictures come before building.

- `dk-d8996140`: big background stars mostly at the top, none at the bottom.
- `dk-b1803cba`: a different background on each level.
- `dk-eb0adb32`: picture icons show the image only; add cute pictures such as hearts.
- `dk-af495c90`: the bow string becomes one curved line that animates on the shot.

## Branches and worktrees

Main is d1b599e plus the accounts scope and this handoff, ahead of origin (7773129) by docs, Docket notes and the ANU `androidStaging` command; not pushed.

| Branch (worktree) | SHA | State |
|---|---|---|
| `work/dk-e0deeb76/s1` (`settings-v0110`) | 91e79fa | in flight: Settings build job |
| `work/dk-0ffd8daa/s2` (`audio-v0110`) | 877429b | in flight: lead, awaiting ANU |
| `work/dk-e0deeb76/smockups` (`settings-mockups`) | b3b6669 | landed into `s1` |
| `work/dk-0ffd8daa/s1` (`sound-v019`) | 68f7262 | landed (7773129, v0.1.9) |
| `work/dk-3afeab5c/sound` (`sound`) | 4306e3e | landed (080707a, v0.1.8) |
| `work/dk-14706238/s2d` (`boards-s2d`) | cb821ba | in flight: held, under validation; not reviewed |
| `work/dk-14706238/s2b`, `s2c`, `sstaging` (`boards-s2b`, `boards-s2c`, `boards-staging`) | 4cd20c6, e8dc164, 01d367f | contained in s2d (s2b sign-off round 2 and s2c sign-off not run) |
| `work/dk-14706238/s2a`, `smockups` | 964c801, 7590c7c | contained in s2b |
| `diag-sound`, `diag-pop` (detached) | 42864af, acab6bc | throwaway, delete |
| `work/v017` (`hud-v017`) | 4a04d7b | landed; remove by hand (inflight marker) |
| `work/dk-98c37afe/s1`, `v016`, `work/dk-0b2c6c6e/ssync`, `work/avatar-mockups`, `visual/SFxTZTruriXQ4WgZ` | | merged or empty, left for the daily sweep |
