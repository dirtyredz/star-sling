# Star Sling lead handoff, 2026-12-27 (third)

You are the Star Sling project lead. Report to Skippy, not the owner.

## 1. Top priority: fix release for owner feedback (`dk-8a29a3f4`)

Owner, verbatim, on 0.1.20 and main:

- "Family boards dont need a hide or a report button, we also lost the top 3 stand above the list. lost the main menu button on the family board screen we have a back button"
- "the styling of the title of star sling on the player screen should be applied to the main menu screen, the player screen shouldent have the star sling title at all. manage board for the family scores should be at the bottom there should not be a manage board on the main menu there is some extra thick boder on the bottom of bottoms on various screens"
- "the manage board should not have Hide Here or Report, and is also to too tall"
- "the back button on the manage board is not at the top left like other screens"

**Open owner question (Skippy is asking): the Main Menu button.** Remove it from phone Scores (it is there now, beside the back button) or add one to Manage board (which never had one)? Leave it alone until Skippy answers.

State: branch `work/dk-8a29a3f4/s1`, worktree `C:\Users\dirty\projects\.worktrees\star-sling\scores-feedback`, head `27e6961` (items a to g at `d32e244`, plus no accounts probe while offline and no account wording on Family pages). **Not merged.** No Android code from this branch has passed a build yet.

- "Account & recovery" shows only when `<SCORE_BASE>/recovery-help` returns 200 or the phone already holds a session (`accounts/AccountProbe.kt`). No build flag.
- Thick border cause: `raised()` in `settings/TitledMenu.kt` (from `3f12369`) drew a dark copy under each menu button. Removed.
- Previously hidden names show again. Some of the new tests only scan source text.

Remaining, in order:

1. ANU gates on `27e6961`: sync `j-my6bw6fmecab4ab0`, then `j-my6bx9ir4a628712`, `j-my6bxai01ee54f9f`, `j-my6bxbmuae2450e1` (fastCheck, androidDebug, googleDebug; confirm each with `anu_job get`). A developer was waiting on them; if it did not report, read the jobs yourself. Cancel nothing that is still useful. Fix any compile or test failure.
2. Merge into `main`.
3. Screenshots on Folkvangr (`-gpu host`) of every changed screen: main menu title, player screen, Family scores with podium and Manage board at the bottom, Manage board (header, height), button borders. For the owner's check.
4. Sign-off: `gate-cli.js take` on main, then `cli.js review-launch codex-review` (Skippy go-ahead was "fast gate, then sign-off and ship once green").
5. Push, then the fix release from main (tags must be on main). **Skippy signs** with profile `star-sling`. Version is still 0.1.20 (code 21) in `src/android/app/version.properties`; bump it.

The release carries the hidden Release 1 account code. Release 1 itself is not validated.

## 2. Staging signer (`dk-ca7e77d3`)

- Branch `work/dk-ca7e77d3/s1`, worktree `...\star-sling\staging-signer`, head `157f8dc` when written. **Not merged.**
- SHA-1 sent to Skippy and forwarded to game-services: package `com.dirtyredz.starsling.staging`, `68:57:7E:52:8F:A2:B2:FE:B8:55:11:5D:6E:9A:86:E0:5F:68:32:56`.
- Key on ANU: `G:\star-sling-ci\signing\staging.p12` and `staging.properties`.
- **Key backup in progress** (Skippy asked): a developer is using the vault MCP if it can write, else a DPAPI copy on Valhalla under `~/.local-state/star-sling/`, with a verify step, recorded in the checklist. Check for a new commit on the branch and that verify passed; redo if it did not finish.
- Gates on `e2ddeb15` still needed: `j-my6bv67h00a02077` (androidStaging), `j-my6bv6tofac2786d`, `j-my6bv7l219d74283`, `j-my6bv8ejceb511d4`. Sync `j-my6bv3nvf24cec75`.
- Checklist: `docs/plans/star-sling-release1-staging-acceptance.md` (on the branch).
- Both branches touch docs, and the signer branch touches `gradle.properties` and `build.gradle.kts`; merge one, then check the other.

## 3. World play Release 1

- App side (S3 to S6 and review fixes) pushed to origin at `ee2d878`, no tag, no release. Sign-off PASS round 2. Upgrade from 0.1.20 kept 3/3 players and 50/50 fields (`.worktrees\star-sling\world-evidence-ee2d878\report.md`). Baseline: `world-evidence-28f0475`.
- Staging waits on the owner's Google clients (Needs You `star-sling-google-clients`), accounts enabled on staging, and the signer branch. Staging acceptance is still to run.
- `dk-d9ec1f20` is done. `dk-2bdced69` and `dk-8c8e06c8` are `verify` pending staging. Release 2 (S7 on) not started.
- The Google variant builds on ANU through `googleDebug`.
- Follow-ups: `dk-5e680e78`, `dk-7d4aa9a9`, `dk-b6780940` (full structure review after Release 1; do not start it).

## Still waiting on the owner

- Phone check of 0.1.19 and 0.1.20 items; wall board hub and Store check `dk-867f4728` (no input while the board is in use).

## Branches and worktrees

`main` is 5 or more commits ahead of `origin/main`, docs and tickets only (including this file). Worktrees under `C:\Users\dirty\projects\.worktrees\star-sling\`:

| Worktree | Branch | State |
| --- | --- | --- |
| `scores-feedback` | `work/dk-8a29a3f4/s1` `27e6961` | unmerged, in flight (next lead) |
| `staging-signer` | `work/dk-ca7e77d3/s1` `157f8dc` | unmerged, in flight (next lead) |
| `s3-library` | `work/dk-f5789d7b/s3` `49847bf` | landed; holds an untracked `.tmp` (empty) so the sweep keeps it; remove by hand |
| `s4-signin` | `work/dk-d9ec1f20/s4` `b38e461` | landed, daily sweep |
| `s5-players` | `work/dk-2bdced69/s5` `7ec6f22` | landed, daily sweep |
| `s6-manage` | `work/dk-8c8e06c8/s6` `cda1038` | landed, daily sweep |
| `review-fix` | `work/dk-2bdced69/review-fix` `24a6f2f` | landed, daily sweep |
| `delete-crash` | `work/dk-2bdced69/delete-crash` `6f05877` | landed, daily sweep |

`world-evidence-*` folders there are validation evidence, not worktrees. Keep them.

## Notes

- Never run Gradle on Valhalla. ANU's queue can stall on Command Deck CI; Folkvangr's MCP did not load in the last session (`query-restart-required`).
- ANU has no Node commands for this repo, so the root checks run on Valhalla.
- `visual` and some developer dispatches are redirected to Astra and send no notification.
- Astra heavy jobs need 25 GiB free on C:.
