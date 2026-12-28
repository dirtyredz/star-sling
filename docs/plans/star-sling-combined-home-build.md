# Combined home: build plan (dk-a91298e8)

## Chosen scope

This section overrides anything below it. Base: `0676597` (0.1.28).

| Item                                                                                                                                                                             | Decision | Why                                                             |
| -------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- | -------- | --------------------------------------------------------------- |
| Combined phone home, no name or picture for solo, Family entry picks them, "Main menu" on solo Game complete                                                                     | keep     | The owner's approved flow                                       |
| Solo player is an ordinary `Player` record (existing primary, recent or picture-only player first); apply wherever a phone returns home; a joined phone never defaults to it     | keep     | Replaces a second store; scores, levels and gear work unchanged |
| Never let the defaulted `Player` record be uploaded or shown on a Family board (legacy `scores.db` as board 0): default only where that cannot happen, or exclude it from upload | keep     | Closes the one leak with a small condition                      |
| Separate `SoloProgress` store, reserved key, its tests, scoped-progress changes                                                                                                  | cut      | Solves only that legacy case                                    |
| `PlayerActions.kt` extraction                                                                                                                                                    | cut      | Make `HubButton` internal                                       |
| New Family first-entry wiring and name-surface rework                                                                                                                            | cut      | The existing branch already does it                             |
| Fast gate, six instrumented cases via `perfect-tests.ps1`, `upgrade-check.ps1` home assertions with `-Break`, clean-phone tap-to-Play case                                       | keep     | Data safety and the first owner ask                             |
| Extra instrumented cases and drivers, `STRUCTURE.md`/`GOTCHAS.md` notes                                                                                                          | cut      | Nothing new to record or cover                                  |
| Validator: clean launch to Play, install over earned progress (including before a finished turn), results and one wall screenshot, staging Family join if available              | keep     | Narrowed from every surface; wall code is untouched             |

Note for the owner: removing the portrait also removes the only picture-edit control for a solo phone player, as the approved mockup shows.

---

## Owner asks (verbatim)

| #   | Owner's words (verbatim, with source)                                                                                                                                                                                                                          | Slice | Real-data acceptance check                                                                                                                                                                                                           | Status |
| --- | -------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- | ----- | ------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------ | ------ |
| 1   | “Combine these screens. A name and emoji are not necessary to play the game on single player, once you've entered the public domain or a family board then you pick a name and emoji. Send me mock ups of full flow before approval” — dk-a91298e8, 2026-12-28 | S1–S3 | Compare against the approved gallery. Play on a clean phone, earn progress, join a real staging Family board and select a player (amended, see star-sling-0130-validation.md: local-Worker join stands in). No Public entry appears. | kept   |
| 2   | “done screens on here change existing screens that i didnt approve of changing like the game complete popup” — round 1, owner inbox                                                                                                                            | S2–S3 | Compare screenshots of completed runs against v0.1.28. Only the approved solo return label changes.                                                                                                                                  | kept   |

The December 28 owner answers settle all three questions in the gallery. Solo Game complete uses **Main menu**, future Public names remain automatic, and Family stays join-only.

## Goal

Replace the two phone menus with the approved single home. Allow immediate solo play while preserving existing progress, Family identities, account saves and the entire wall-board experience.

Diagnosis: none (approved feature).

## Placement

Paths relative to `src/android/app/src/main/kotlin/com/dirtyredz/starsling/` unless indicated.

| File                                                                                | Responsibility                                                                                                                                                                    |
| ----------------------------------------------------------------------------------- | --------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| `players/PlayerName.kt`                                                             | Represent a private solo identity with a reserved, unparseable storage key and a separate display fallback.                                                                       |
| `players/profiles/SoloProgress.kt` **new**                                          | Own the private phone best and initialization from existing Device progress. Keep anonymous records outside shared SQLite.                                                        |
| `session/BoardStorage.kt`, `session/SharingSession.kt`                              | Open scoped progress, expose recoverable local identities and guard solo commits against scope changes.                                                                           |
| `session/PlayerSession.kt`                                                          | Resolve the active player's best, levels, inventory, picture and account attachment.                                                                                              |
| `session/GameViewModel.kt`, `StarSlingApp.kt`                                       | Bind phone selection after loading and route navigation by launch mode and actual origin.                                                                                         |
| `players/PlayerActions.kt` **new**                                                  | Extract Play, conditional Change level, Open Store and their existing artwork from `PlayerHubScreen.kt`.                                                                          |
| `players/PlayerHubScreen.kt`, `players/PhonePlayerHome.kt`, `players/NameScreen.kt` | Retain the wall hub, replace the phone portrait card with shared actions, and confine phone identity entry to Family. Preserve `PhoneLink`, account cards and gated save actions. |
| `gameplay/results/ResultScreen.kt`                                                  | Apply the approved solo return label.                                                                                                                                             |
| `scores/PhoneStandings.kt`                                                          | Keep home selection from manufacturing an unplayed score entry.                                                                                                                   |
| `scripts/android/upgrade-check.ps1`                                                 | Recognize the two home formats while retaining strict upgrade comparisons.                                                                                                        |

Keep the existing picker, Store, gameplay, ranking, account and wall components. No schema, API, vendor, asset or backend changes.

## Sequence

1. **S1 — essential — Preserve identity and progress.** Integrate post-v0.1.28 `main` first, including its joined-wall podium. On Device launch resolve the eligible scoped primary, then existing recent/remembered order. Recover a unique eligible pre-score identity from saved pictures or level/gear keys when there is no scored history. Never rename, merge, delete or overwrite existing players.

   For an empty history use a permanent reserved solo key, distinct even from a typed `Player`. Reuse `ReachedLevels`, `PlayerInventory` and process-level selection with that key. Persist the maximum separately in private preferences, distinguishing no completed run from zero. Project an earned solo best into phone Device standings and rank only. Never enqueue it, create a picture write, initialize a named primary from it, or expose it to Family or wall launches. Preserve the existing guarded, non-cancellable finish and retry behavior.

   This separation costs one small store. It avoids leaking anonymous progress when legacy `scores.db` subsequently becomes Family board 0.

2. **S2 — essential — Combine the phone home.** Keep `Screen.Names` as the phone root and `Screen.Hub` for wall players. Resolve selection once per loaded scope without overwriting an explicit choice on refresh or rotation. Render the approved title, Settings, shared action stack, current scores button and existing conditional online controls. Remove the phone portrait, named launch button and extra Back step. Preserve Change level eligibility and `hubStartLevel`.

   Update `selectPlayer`, `selectPersonal`, `openStore`, `deviceProgress`, `returnToPlayer` and `back`. Scores opened from home return home, scores opened from Results return there. Track that origin explicitly. Store, Levels, Results and phone Pause return to the combined home. Preserve replay, Settings overlays, personal-save access and Android Back at the root.

3. **S3 — essential — Family entry and name audit.** Keep code entry, consent and existing Family scores. Reuse the existing first-entry form when a joined phone lacks an eligible Family selection, including **Pick a family player**, nickname/picture setup and the under-13 picture-name path. A roster, podium or picker selection returns to the combined home with that player active. Preserve removal, membership loss, departure and re-entry isolation.

   Use the existing `Player` display fallback and deterministic picture for nameless solo wherever the current design requires identity. Never render the reserved key.

   | Surface                                                | Required behavior                                                                                                                      |
   | ------------------------------------------------------ | -------------------------------------------------------------------------------------------------------------------------------------- |
   | Level picker, gameplay HUD                             | Preserve name slots, artwork and layout.                                                                                               |
   | Store header, accessibility, ownership and return text | Preserve templates and equipment ownership.                                                                                            |
   | Game complete                                          | Preserve portrait, possessive score heading, rank, best, replay and scores. Use **Main menu** for solo. Keep named Family return text. |
   | Device standings and podium                            | Show earned solo scores, preserve named rows, ranks and accessible actions.                                                            |
   | Account cards, save preview, recovery and deletion     | Preserve labels, pictures, numbering, explicit attachment and UUID separation.                                                         |
   | Family picker, roster, management, wall entry and hub  | Existing real names and pictures only.                                                                                                 |

4. **S4 — essential — Update regression coverage and upgrade checks.** Replace obsolete phone-home expectations. In the upgrade script verify each version's own home, verify the selected history through Play/Levels or Store, and retain unchanged scores and storage comparisons. Keep the deliberate corruption failure check.

## Tests

Under the matching `test/kotlin/com/dirtyredz/starsling/` packages:

- **New** `players/profiles/SoloProgressTest.kt` — empty versus zero, maximum, restart, collision with `Player`, pre-score progress, multiple histories and no shared writes.
- Extend `players/profiles/PhonePlayerSettingsTest.kt`, `session/BoardStorageTest.kt` and `scores/StandingsLayoutTest.kt` for primary precedence, legacy board 0 transitions, scoped isolation and real-score-only ranking.
- Update `players/PlayerHubLayoutTest.kt`, `settings/BoardBackButtonsTest.kt` and `accounts/AccountProbeTest.kt` for extracted actions, phone return behavior and preserved account gating.

Under `androidTest/kotlin/com/dirtyredz/starsling/`, update `gameplay/play/ShotDriver.kt`, `players/LevelPickerTest.kt` and `store/StoreFlowTest.kt`. Exercise clean solo through actual taps, earned levels, replay, Store before first score, relaunch and both Scores return paths. Retain a separate named driver path for `PerfectRunTest` and `ScoreUploadTest`, including the existing pending/acknowledgement assertions. Keep picture-picker coverage on Family entry.

## Verification

- **No local Gradle.** Use `anu_sync` then `anu_run` on ANU with JDK 21 and SDK 36 for `fastCheck`, `androidDebug` and `androidStaging`. Assemble the fixture test APK on ANU with `:app:assembleDebugAndroidTest -PfixtureMode=true`. Add an assembly-only definition to `anu.commands.json` if needed.
- Run the APKs headlessly on Folkvangr, API 36, 720×1600, 320 dpi, `-gpu host`. Install both fixture APKs with `adb install -t`, then run `adb shell am instrument -w -r com.dirtyredz.starsling.debug.test/androidx.test.runner.AndroidJUnitRunner`. Require all six existing cases to pass.
- On Folkvangr run `scripts/android/upgrade-check.ps1 -Old <baseline.apk> -New <candidate.apk>` with same-signer ANU artifacts. Repeat with `-Break` and require `FAILED`. Passing APK paths avoids invoking Gradle there.
- Run `dk check` before pushing. No release or deployment.

## Validation

- **Claim:** One phone home permits immediate solo play without losing progress or changing the approved surrounding screens.
- **Metric:** Required identity inputs and intermediate menus before first Play, retained scores/levels/owned and equipped items, and screenshot/interaction checks per owner row.
- **Method:** Independent `validator` using `agents/validator.md`. Pin post-v0.1.28 `main` (`0676597` in this checkout) before developer dispatch. Use same-signer ANU APKs on Folkvangr API 36, headless `-gpu host`. Capture clean launch, picker, gameplay, results, replay, Store and navigation on both SHAs. Earn a best and unlock levels and gear through gameplay on the baseline, preserve the installation, then `adb install -r` the candidate and compare after restart. Repeat with gear acquired before a completed turn. On authorized staging, join through a real invitation, select scored and unscored players, exercise nickname and child-picture entry, verify anonymous progress stays private, and compare a joined wall launch including its podium. Record screenshots and UI dumps. Seeded upgrade checks supplement this evidence. Mark unavailable staging checks unverified.
- **Runs:** One per SHA per deterministic scenario.
- **Target:** Zero required solo identity inputs, zero intermediate player menus, all earned progress retained, every owner check passes, zero unapproved visual or wall changes.
- Baseline: 0676597: 1 name, 1 picture confirmation, 1 intermediate menu; best 30, level 2, 7 owned, 3 equipped.

## Docs

- `docs/DECISIONS.md` — record the December 28 approval and three settled answers.
- `docs/FEATURES.md` — replace named phone onboarding and hub directions with the combined flow.
- `docs/ARCHITECTURE.md`, `STRUCTURE.md` — document solo persistence, scoped selection and extracted actions.
- `docs/GOTCHAS.md` — explain legacy board 0 isolation and the ANU/Folkvangr split.
- `docs/plans/star-sling-combined-home.md` — replace stale pending-approval wording and questions with the recorded answers.

## Open questions / assumptions

- **Display fallback:** `Player` reuses existing account vocabulary and preserves surrounding text and artwork without asking for an identity. It has no relationship to a real player named Player.
- **Ambiguous pre-score histories:** Preserve every record. Never combine multiple candidates or infer ownership. Use the existing primary/order where available.
- **Scope:** Public remains deferred. No new screens, replacement artwork, new controls or unrelated copy changes.
- **Planning limitation:** Docket CLI reads failed to recognize the checkout. The item body was readable on `main`. No files were changed, builds run or acceptance results claimed.
