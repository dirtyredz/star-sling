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

## Amendment after sign-off round 1 (2026-12-29, Skippy, correlation 1d7ddd36)

Rows 1 and 2 are re-measured on real data. Targets and scope are unchanged.

| # | Real-data method |
|---|---|
| 1 | Debug builds of both SHAs with a lowered version number, so the real GitHub release feed offers 0.1.35. Measure the real Download state. |
| 1 (Install) | UpdatePanelTest plus the injected screenshots: accepted by Skippy 2026-12-29, real Install proven by the owner's phone check after 0.1.36. |
| 2 | Debug builds of both SHAs on the staging origin, a board joined through the normal join flow, scores earned by play (the dk-efa8d881 staging method). |

Method change by the lead, 2026-12-29 (same target, harness only): debug builds never check for updates (`ReleaseUpdater.kt`), so row 1 uses non-debug release builds of both SHAs with a lowered version, signed with a throwaway key, never published or installed on a family device.

## Real-data results (2026-12-29)

| # | Result | Evidence |
|---|---|---|
| 1 | PASS: real GitHub v0.1.35 offer on release builds, check button 1 then 0 while Download shows, 1 when idle | `.tmp/validate-a0edb523/real-update/report.md` |
| 1 (Install) | accepted by Skippy 2026-12-29, real Install proven by the owner's phone check after 0.1.36 | UpdatePanelTest and the injected screenshots |
| 2 | PASS: staging board joined by the normal flow, scores earned by play, gap 72 px then 0 px (3 runs each) | `.tmp/validate-a0edb523/real/report.md` |
| 3 | PASS: Store picture chosen through the UI shows on the main menu | `.tmp/validate-a0edb523/report.md` |
