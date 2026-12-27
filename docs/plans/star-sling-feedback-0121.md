# Star Sling 0.1.21: owner feedback on 0.1.20 (dk-8a29a3f4)

## Owner asks (verbatim)

| #   | Ask                                                                                                                                                                    | Check                                                                 |
| --- | ---------------------------------------------------------------------------------------------------------------------------------------------------------------------- | --------------------------------------------------------------------- |
| 1   | "Family boards dont need a hide or a report button, we also lost the top 3 stand above the list."                                                                      | V1, V2                                                                |
| 2   | "lost the main menu button on the family board screen we have a back button"                                                                                           | V10 (owner 2026-12-27: "Remove it from the Scores screen (back button is enough)") |
| 3   | "the styling of the title of star sling on the player screen should be applied to the main menu screen, the player screen shouldent have the star sling title at all." | V3                                                                    |
| 4   | "manage board for the family scores should be at the bottom there should not be a manage board on the main menu"                                                       | V4                                                                    |
| 5   | "there is some extra thick boder on the bottom of bottoms on various screens"                                                                                          | V5                                                                    |
| 6   | "the manage board should not have Hide Here or Report, and is also to too tall"                                                                                        | V6                                                                    |
| 7   | "the back button on the manage board is not at the top left like other screens"                                                                                        | V7                                                                    |

## Out of scope

Release 1 account validation. Account & recovery stays hidden while `<SCORE_BASE>/recovery-help` is not 200.

## Fast gate

ANU `fastCheck`, `androidDebug`, `googleDebug`.

## Validation

- Claim: the release build fixes asks 1 to 7, keeps previously hidden names visible, and offers no account entry.
- Method: debug builds (`-PfixtureMode=true`) of both SHAs, one headless API 36 emulator on Folkvangr (`-gpu host`, 720x1600, 320 dpi), adb and uiautomator, synthetic adult names, no production services. A throwaway, uncommitted test seam or local fake is allowed to reach Family board screens if applied identically to both SHAs. One run per SHA, pass or fail per check, with a screenshot for each.
  - V1: no Hide, Report or Unhide control on any Family board screen.
  - V2: the top-three podium shows above the phone list.
  - V3: Main Menu shows the styled Star Sling title; the player screen shows no Star Sling title.
  - V4: Manage board sits at the bottom of Family scores and is not on Main Menu.
  - V5: menu buttons have no thicker dark edge at the bottom.
  - V6: Manage board has no Hide or Report, and its rows are shorter than before (measure bounds).
  - V7: Manage board Back is at the top left, in the same bounds as other screens.
  - V8: hide a name on the before build, upgrade in place to the after build: the name shows again.
  - V9: Settings shows no Account & recovery entry.
  - V10: the phone Scores screen has no Main Menu button, and Back still leaves it.
- Runs: 1 per SHA.
- Target: V1 to V10 pass on the after SHA.
- Baseline: the validator measures `28f0475` (v0.1.20); V1 to V8 and V10 are expected to fail there.
