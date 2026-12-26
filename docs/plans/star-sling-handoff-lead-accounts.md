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

## Other

Older follow-ups (`dk-ba3d6bdc` board gfxinfo, `dk-da56e5fe`, old `boards-s2*` worktrees) are in the previous handoff.
