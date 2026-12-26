# Star Sling lead handoff (accounts release 1 and store, 2026-12-26 about 4:20 AM CT)

`W` = `C:\Users\dirty\projects\.worktrees\star-sling`. Report to Skippy only. Never run Gradle or an emulator on Valhalla. No score loss, ever. Replaces `star-sling-handoff-lead-backgrounds.md`.

## Done

- v0.1.12 (13) released, signed by Skippy, verified. Owner: background moves with the arrow and scores unchanged (`dk-e291afa5` done).
- `dk-df3b3882` (moon): unconfirmed, ask again at the next install.
- `dk-f8ab900f` (chooser): folded into the store build; the Settings chooser is removed there.
- Store and player hub mockups approved (`dk-66784681`).

## In flight

| Branch / worktree | State |
|---|---|
| `work/dk-7fed9e04/sf2` (`W\boards-f2`, `9b652f3`) | Accounts release 1, F2 built by Astra (includes F1, version 0.1.13/14). Root gate and ANU `fastCheck` pass; `androidDebug` job `j-my49q5s5b610571f`. Report `.tmp\report.md`. |
| `work/dk-66784681/smockups` (`W\store-mockups`, `dd130b0`) | Mockups plus `docs/plans/star-sling-store.md` (Chosen scope, 3 slices). Build after F2 is accepted. |
| `work/dk-7fed9e04/sf1` | Inside sf2; delete once sf2 merges. |

## Next for F2

Plan `docs/plans/star-sling-family-boards.md`. Validation-bar check (ask Skippy), then the independent validator (ANU emulator slot from Skippy), sign-off, then F3 (rehearsal and live cutover: D1 bookmark and export first, owner-approved member list, Skippy's go). `UNDER_13_ONLINE = false` in `sharing/BoardStore.kt` until the COPPA question is answered. Wall screens were built portrait; check them at 1080x1920.

## Update, about 5:00 AM CT

- F2 is at `7702f68`: ANU fastCheck, androidDebug and androidStaging pass; validation sized (plan amendments). Comparison APKs: `G:\star-sling-ci\f2-58449a8-n1e2wp\apks`.
- Staging Worker is NOT updated: `migrate --ref 7702f68` was held (request 40e02590-244a-4a16-b126-69b0d10f933b), then `deploy --ref 7702f68 --sharing family`, both via FCC `cloudflare-run -- star-sling staging`. Staging only.
- Emulator: Skippy says when it is free (after two Math Hyperdrive slots).
- Store art (slice 1) passed ANU fastCheck: `work/dk-66784681/s1` `75e1ce2` (`W\store-s1`), not merged.
- `dk-6fa0865c` (FCC live config accepting BOARD_SHARING) must land before any live release.

## Update, about 5:20 AM CT

- Store slices 2 and 3 built on top of F2: `work/dk-66784681/s2` `effc574` (`W\store-s2`); ANU fastCheck and androidDebug pass. Not run: connected tests, androidTest compile, captures, v0.1.12 upgrade (emulator).
- Cloudflare login (`dk-da56e5fe`): plan on `work/dk-da56e5fe/s1`. D1 cannot be scoped to one database (docs); owner ruling on account-wide D1 requested through Skippy. Build after the answer.

## Other

Older follow-ups (`dk-ba3d6bdc` board gfxinfo, `dk-da56e5fe`, old `boards-s2*` worktrees) are in the previous handoff.
