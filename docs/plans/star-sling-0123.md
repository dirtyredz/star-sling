# Star Sling 0.1.23: four small open items

Order: dk-a93350ed, dk-e0deeb76, dk-9c56eea0, dk-7e030ed0.

## Owner asks (verbatim)

| # | Ask | Item | Check |
| --- | --- | --- | --- |
| 1 | "there is no way to access the settings page, propose a new way of accessing settings from any page" (2026-12-25; owner then picked "A: Settings button on menus + in Pause") | dk-e0deeb76, Store page only | V2 |

The other three items are filed bugs from reviews, with no owner wording.

## Scope

- **dk-a93350ed:** system Back in board management dismisses an open leave or remove confirmation, and steps out of code entry, the same as the on-screen Back. One owner for that subpage state and its Back action (`sharing/BoardScreen.kt`).
- **dk-e0deeb76:** the Store header gets the same Settings button the other menu pages use. Back from Settings returns to the Store.
- **dk-9c56eea0:** on the Family scores list, names with no score sit below every ranked row (`scores/PhoneStandings.kt`).
- **dk-7e030ed0:** on the wall board, an Activity recreation keeps the running idle deadline instead of restarting three minutes.

Out of scope: any other item, Worker code, package moves, the wall-board device check.

## Fast gate

ANU `fastCheck` and `androidDebug`. Each fix gets a headless JVM test where the logic allows.

## Validation

- Claim: the four behaviours above are fixed on the built app.
- Method: debug builds (`-PfixtureMode=true` where no server is needed; this repo's Worker under local Wrangler where a board is needed, joined through the app's normal flow, scores earned by play) of the pre-change SHA and the candidate on a headless API 36 emulator on Folkvangr, adb and uiautomator, a screenshot per check. No production services.
  - V1: on the manage board page, with `input keyevent BACK` and each case separately: (a) with the leave confirmation open, it closes and the board page stays; (b) with the remove confirmation open (a second installation or name to remove, made through the app or the Worker's API), it closes and the board page stays; (c) in code entry, it returns to the board management page it came from. A further Back then leaves board management.
  - V2: the Store header shows Settings; it opens Settings, and Back returns to the Store.
  - V3: a board with ranked players and one unplayed name: the unplayed name is below the last ranked row.
  - V4: in wall-board mode, with no input, force an Activity recreation about 90 s in: the app exits about 180 s after the last input, not 180 s after the recreation (within 15 s).
- Runs: 1 per SHA.
- Target: V1 to V4 pass on the candidate.
- Baseline: the validator measures the pre-change SHA; all four are expected to fail there.
