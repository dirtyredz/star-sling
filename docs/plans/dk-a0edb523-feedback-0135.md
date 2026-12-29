# dk-a0edb523: 0.1.35 feedback

## Owner asks (verbatim)

Mailbox answer, 2026-12-29. All four 0.1.35 notes were confirmed ("Yes").

| # | Owner ask | Chosen scope |
|---|---|---|
| 1 | "on the version check for updates button remains beneath download and install buttons." | Kept: hide "Check for updates" while Download or Install is offered |
| 2 | "blank space at bottom of family scores page" | Kept |
| 3 | "add the emoji/picture for your player into the store." | Kept: a player picture section in the phone Store, reusing the existing picker and pictures, free |

## Plan

- Goal: the three asks above, in the phone app.
- Files: `settings/update/UpdatePanel.kt`, `scores/LeaderboardScreen.kt`, `store/StoreScreen.kt` (and the existing picture picker), with their tests.
- Acceptance: the table above. The Store choice changes the same player picture as the main menu's change-picture control. The Store's top-right picture icon stays gone.
- Out of scope: other screens, redesign, version bump.
- Fast gate: ANU `fastCheck` and `androidDebug`. No Gradle on Valhalla.

## Validation

- Metric: each ask on the changed screen.
- Method: before and after screenshots on a Folkvangr emulator (`-gpu host`), phone size: update panel with an update offered, Family scores scrolled to the end, Store.
- Target: (1) no "Check for updates" button while Download or Install shows, and it still shows otherwise; (2) 0 px empty strip below Family scores content beyond the system inset; (3) the Store offers the picture choice and a chosen picture shows on the main menu.
- Baseline: 21c51c2 (0.1.35 code).
