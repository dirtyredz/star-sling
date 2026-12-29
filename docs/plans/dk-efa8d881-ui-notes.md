# dk-efa8d881: four UI notes on 0.1.34

## Owner asks (verbatim)

Mailbox answer, 2026-12-28. "david" is the current player's name in the button.

| # | Owner ask | Chosen scope |
|---|---|---|
| 1 | "choose a level fobt is not the same as the main menu," | Kept |
| 2 | "back to david button should just say back." | Kept |
| 3 | "on the main menu we need a apot to change icon." | Kept |
| 4 | "lose the icon button in the top right of the store page" | Kept |

## Plan

- Files: `players/LevelScreen.kt`, `players/NameScreen.kt`, `players/PhonePlayerHome.kt`, `players/PlayerHubScreen.kt`, `gameplay/results/ResultScreen.kt`, `store/StoreScreen.kt` and their tests.
- Out of scope: any screen or redesign not named above. No version bump in the developer's branch.
- Fast gate: ANU `fastCheck` and `androidDebug`. No Gradle on Valhalla.
- Release: 0.1.35 after the validator PASS and a narrow sign-off. Skippy approves signing.

## Validation

- Metric: each owner ask is visible on the changed screen.
- Method: screenshots of the same screens before and after, on a Folkvangr emulator with `-gpu host`, phone size. Screens: level chooser, results, phone main menu (plus the picture picker it opens), Store header.
- Target: all of the following on the after build.
  1. "Choose a level" uses the same title treatment as the main menu title.
  2. The level chooser and results buttons that read "Back to <player>" read "Back".
  3. The main menu has a visible control that changes the player's icon, and a changed icon shows on the main menu.
  4. The Store header has no player icon top right; Settings is still there.
  5. No other visible change on those screens.
- Baseline: the pre-change SHA (`main` before the `fix/ui-notes-0134` merge).

### Result and accepted gap

Validator (Astra high), before 8c9aa45, after 502ea9b: every reachable check passed. Report `.tmp/validate-ui-notes/report.md`. The verdict was INCONCLUSIVE for one sub-check: the named Results button cannot render offline in fixture builds (empty `SCORE_BASE`).

Method amendment (lead, after sign-off round 1 failed on this gap): measure that one screen on both SHAs with debug builds configured with a dummy HTTPS `STAR_SLING_API_BASE` (`https://star-sling.invalid`), built on ANU, run offline on Folkvangr with a synthetic joined board seeded in the app's own data. No backend or staging calls. Target unchanged.

Before that, Skippy had accepted that sub-check on 2026-12-28 (about 11:00 PM CT, ask `3a51d9a6`): `BoardBackButtonsTest` plus the one-line diff stand as its evidence. The owner's phone check after release covers it on a real device.

Result of the amendment: validator compare PASS on the named Results button, report `.tmp/validate-ui-notes/results/report.md`. All seven instrumented tests also passed on Folkvangr (`.tmp/device-tests/instrument.log`).

Second method amendment (Skippy approved, 2026-12-28 about 11:25 PM CT, ask `7c3d1a9e`): repeat the named Results check with a player joined through the app's normal join flow. Debug builds of both SHAs point at the isolated staging origin; one join code for synthetic board 4 comes from `node .tmp/staging-validator/board.mjs code` in game-services. Staging only, never production or the real family board. One final narrow sign-off round; no fourth.

Result: validator compare PASS with a player joined on staging through the normal flow ("Back to Fox" became "Back", both return home), report `.tmp/validate-ui-notes/staging/report.md`.
