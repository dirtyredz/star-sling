# 0.1.27 batch validation

Baseline: v0.1.26 (tag). Candidate: main after the batch merges. Folkvangr only, headless, `-gpu host`.

## Owner asks (verbatim, 2026-12-28)

| Ask                                                                                                                                                                                                                              | Check                                                                                                                                      |
| -------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- | ------------------------------------------------------------------------------------------------------------------------------------------ |
| "Remove change player, add player, change primary player for phone, they assume 1 player, but can still use family board to play another player if they want"                                                                    | Phone home shows none of the three; upgrade from 0.1.26 keeps player and scores; board mode can still play as other players                |
| "Remove the 3 selected store items from above the play button. They can be viewed from inside the store"                                                                                                                         | No equipped rows on phone and board player screens; store shows what is selected; equipping still applies in game                          |
| "right now on star sling i see Version 0.1.26 (27), can we remove the (27) part as well"                                                                                                                                         | Settings shows "Version x.y.z" only                                                                                                        |
| "On the board, remove the back to family hq and back to davids buttons, we have the back button at the top, add a back to family hq inside the settings menu"                                                                    | Board screens have no bottom back buttons; arrow navigates back; Settings > Back to Family HQ returns                                      |
| "Remove family hq button here" (gameplay)                                                                                                                                                                                        | No pill on board gameplay; pause works                                                                                                     |
| "Remove family hq button here" (board player screen)                                                                                                                                                                             | No bottom button; Open Store fully visible and tappable                                                                                    |
| "Switch to player button here should say main menu"                                                                                                                                                                              | Board Paused dialog says Main menu and lands on the main screen                                                                            |
| "when downloading an update the \"install button\" doesnt do anything and leads the user to thinking its broken, after hitting download replace with a downloading progress bar, then after downloaded switch to install button" | Local test feed: Download, progress bar, no Install until verified, one tap opens the system installer, also with permission initially off |

## Validation

- Metric: each check above on screen (screenshot or UI dump), before and after.
- Method: drive both builds with adb on one disposable AVD at a time; updater with the local test feed from `scripts/android/updater-signer-kit.mjs`; upgrade with `scripts/android/upgrade-check.ps1`; the six instrumented cases on the candidate.
- Target: every check holds on the candidate; upgrade OK; instrumented all pass.
- Baseline: the validator records what v0.1.26 shows for each row.
- dk-4e34780e: run `ReachedLevelsTest` on `b21c726` (must FAIL, level lost) and on the candidate (must PASS), on ANU (never androidInstrumented).
- Not measurable before release: a real published-release update (needs the fix already installed).

## Release evidence for 0.1.27

Validator PASS: `.tmp/val-0127/report.md` (12fe60d) and `.tmp/val-0127b/report.md` (3f8b31f).

Unmeasured before release:

- Joined-board multiplayer through the normal join flow: needs the score service, which fixture builds lack; join and pick code is unchanged in this batch (Skippy ruling 2026-12-28). Pending post-install check on the real wall board, dk-feef2d58.
- Settings > Back to Family HQ with the real Family HQ app: dk-feef2d58.
- An update from a real published release (needs the fix installed first).
- The live leaderboard.

Follow-ups: dk-feef2d58, dk-eb7b6f8b, the second-window update cancel (dk-a0a16f7a).
