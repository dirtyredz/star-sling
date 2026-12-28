# Board player podium

Owner asks: "Missing the podium here" on the board's "Who's playing?" screen. The owner approved the mockup with "Build it".

## Validation

- **Metric** — Compare the joined Family board's "Who's playing?" screen with [the approved mockup](../mockups/board-players-podium.png).
- **Method** — Build debug APKs with `-PfixtureMode=true` at baseline `90c6a66` and the candidate SHA. If needed, apply the same uncommitted local fake or test seam to both revisions to reach a joined Family board with eight players and identical scores. Use one headless Folkvangr emulator with `-gpu host` at 1080 × 1920 in portrait. Capture the picker and Family scores on each build. On the candidate, tap each podium spot and record which player opens.
- **Baseline** — The picker on `90c6a66` has no podium.
- **Target** — The podium matches the top three in Family scores in rank order. Each spot opens the corresponding player. All eight players fit on screen without scrolling.
