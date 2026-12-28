---
id: dk-f95dcb5f
type: task
created: 2026-12-27
status: dropped
since: 2026-12-27
area:
priority: P1
rank: zzzzzz
parent:
fixes: []
blocked_by: []
relates: []
---

# Player hub bottom button reads Main Menu

Owner asks (2026-12-27, from a screenshot of the player hub): "On this screen the bottom button should say Main Menu"

The player hub bottom button reads "Switch player" today. It reads "Main Menu" and goes to the main menu.

## Validation

- Claim: the player hub bottom button reads "Main Menu" and tapping it opens the main menu (the first screen).
- Metric: the hub button label, and the screen shown after tapping it.
- Method: debug builds (`-PfixtureMode=true`) of v0.1.18 and 1d32036, one headless API 36 emulator on Folkvangr (`-gpu host`, 720x1600, 320 dpi), driven with adb and uiautomator: add a player, open the hub, read all four buttons and their bounds, tap the bottom one. Never production services.
- Runs: one per build.
- Target: before reads "Switch player"; after reads "Main Menu", all four buttons fully on screen, and the tap opens the main menu.
- Baseline: validator, 2026-12-27, v0.1.18 (24bfe5c): "Switch player", tap opens the first screen.
- Result: PASS at 1d32036: "Main Menu", four buttons fully on screen at 720x1600, tap opens the first screen (debug build, Folkvangr API 36). Release builds and board mode not measured.
- Post-install check: the owner sees "Main Menu" on the player hub on their phone and it opens the main menu.

## Age check 2026-12-27

Superseded by dk-e8490113 (v0.1.22), which replaced the bottom Main Menu button with a top-left Back.
