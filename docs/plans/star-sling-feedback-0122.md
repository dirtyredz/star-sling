# Star Sling 0.1.22: owner feedback on 0.1.21

## Owner asks (verbatim)

| # | Ask | Check |
| --- | --- | --- |
| 1 | "The manage board button should not be sticky at the bottom" | V1 |
| 2 | "Why do we have a device button here, how is that different from being on the family board." then "Device tab: Remove it; Family only" | V2 |
| 3 | "Switch player button should say Return to player and take you to the player screen" | V3 |
| 4 | "Open store should be a button that takes you to a new page it should be beneath change level." | V4 |
| 5 | "Main menu should be a bank button at the top left" (back button) | V5 |
| 6 | "the player screen shouldent have the star sling title at all." | V6 |

Also from the owner: "Ship now, old scores hidden; file merge-on-join as its own item" (dk-895d72e7).

## Fast gate

ANU `fastCheck`, `androidDebug`, `googleDebug`.

## Validation

- Claim: the release fixes asks 1 to 6 and keeps device scores on a phone that is not on a family board.
- Method: debug builds (`-PfixtureMode=true`) of both SHAs, one headless API 36 emulator on Folkvangr (`-gpu host`, 720x1600, 320 dpi), adb and uiautomator, synthetic adult names, local fake server, no production services. One run per SHA, pass or fail per check, a screenshot each.
  - V1: with a long Family list, Manage board is the last item of the scrolling list and nothing floats over the list.
  - V2: no Device or Family toggle. Not on a board, Scores shows this device's scores; on a board, Family only, including a phone that had chosen Device before upgrading in place.
  - V3: the Paused dialog reads "Return to player" and opens the player screen.
  - V4: Open Store is a button below Change level (in its place when Change level is hidden), outside the card, and opens the Store page; Back returns.
  - V5: the player screen has Back at the top left, same bounds as other screens, and no Main Menu button; Back goes to the main menu.
  - V6: the player screen has no Star Sling title.
  - V7: every player screen button is fully on screen without scrolling at 720x1600, 320 dpi, with Change level shown.
- Runs: 1 per SHA.
- Target: V1 to V7 pass on the after SHA.
- Baseline: the validator measures `71b5a34` (v0.1.21); V1 to V6 are expected to fail there.
