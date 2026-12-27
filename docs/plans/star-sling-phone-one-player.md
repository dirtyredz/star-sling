# Phone one-player home (dk-3a609342)

## Chosen scope

- Keep all three owner asks and all five approved views, one Android slice.
- Keep the upgrade seeding, hidden-primary restoration, scoped storage and picture paging: they protect existing data or match the approved mockup.
- Cut duplicate launch-mode detection: pass the existing `exitToBoard != null` through finish and retry unless that is more invasive than reading `SavedStateHandle`.
- Cut the three-player wrapper: apply `take(3)` at the one caller that needs it.
- Keep the FEATURES, DECISIONS and STRUCTURE notes (small; project doc rule).

## Owner asks (verbatim)

| #   | Owner's words (verbatim, with source)                                                                                                                                                                                                                                                                                                                                                                                                           | Slice | Real-data acceptance check                                                                                                                                | Status |
| --- | ----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- | ----- | --------------------------------------------------------------------------------------------------------------------------------------------------------- | ------ |
| 1   | “This is the main screen and I'd like it to show one player by defaults and you have to make a selection an option to add a player to the screen that way I'm not left with you know typing a name or selecting somebody to play you know when there's a when there's an option to add a second player it should be a toggle right I want to be able to show multiple like this screen has now or so just the one primary player” — dk-3a609342 | A     | Upgrade a phone with multiple played names. Play directly as the primary, toggle the grid, play another person, then toggle back to the original primary. | kept   |
| 2   | remember the "Show more players" switch across reopen — approved mockup, brief                                                                                                                                                                                                                                                                                                                                                                  | A     | Set each position, force-stop and reopen. Confirm the saved position both times.                                                                          | kept   |
| 3   | the first player to finish a turn becomes primary when none is set. — approved mockup, brief                                                                                                                                                                                                                                                                                                                                                    | A     | On a fresh phone, abandon one turn, finish another, reopen and confirm the finisher is primary.                                                           | kept   |

## Goal

Deliver the five approved phone views in one Android slice. A returning player can start without typing or choosing a name, while other players can take turns without changing the default.

Diagnosis: none (approved feature, no reported defect).

## Placement

Paths below are relative to `src/android/app/src/main/kotlin/com/dirtyredz/starsling/`.

| File                                   | Responsibility                                                                                                                                                             |
| -------------------------------------- | -------------------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| `players/PhonePlayerSettings.kt` (new) | Private preferences and testable primary resolution. Follow `BackgroundSetting`’s injectable read/write pattern.                                                           |
| `players/PhonePlayerHome.kt` (new)     | Phone-only single-player card, switch, multi-player grid and primary chooser. Extract the existing recent-player tiles from `NameScreen.kt` for reuse.                     |
| `players/NameScreen.kt`                | Route phone home and explicit Add flow. Retain shared name validation, board notices, footer, picture editing and existing wall routing.                                   |
| `players/PicturePicker.kt`             | Phone Add presentation with six pictures per page, More pictures, distinct Edit and Cancel actions. Preserve all 18 IDs and existing wall and edit grids.                  |
| `scores/BoardNames.kt`                 | Keep `NameState.recents` as the uncapped, visible, canonical local-player list. `players/NameScreen.kt` applies `take(3)` for wall entry.                                  |
| `session/GameViewModel.kt`             | Supply phone preferences and eligible players. Phone eligibility comes from `exitToBoard != null`, passed as `boardMode` through the existing finish and retry path.       |
| `session/SharingSession.kt`            | Initialize an unset primary after a successful eligible phone record inside the existing guarded save. Clear scoped primary preferences alongside disposable board caches. |

## Sequence

**A — essential. Phone home, persistence and entry flow.**

1. **essential** Add the uncapped player projection and settings with JVM tests. Persist `Show more players` device-wide, default false. Persist only `PlayerName.key` for primary in a private store using `Installation.preferenceSuffix`. Resolve current spelling and picture from existing data.
2. **essential** After loaded phone data is available, seed an unset primary once from the first eligible recent in stored order, then remembered names. Exclude remote-only standings and unplayed roster entries. Empty phones open Add. No database migration, rewriting or fabricated scores.
3. **essential** Wire `GameViewModel.finish` through `SharingSession.record`. After the guarded local commit, including a real zero, set primary only when unset. Cover retries and activity closure. Starting, editing, abandoning, syncing and subsequent turns never replace it. Wall launches never write phone choices.
4. **essential** Route `NameScreen` by the existing `boardMode` flag. Leave joined `BoardPlayerList` and unjoined wall entry intact. On phones reproduce `one`, `many` and `primary` from the approved mockup. Keep Settings and the existing context-sensitive footer.
5. **essential** Off shows the editable portrait and **Play as {name}** through `model.start`, preserving level selection. On shows primary first, followed by eligible local players in recent order, three per scrollable row with separate Edit actions. Changing primary marks and saves the selection without starting play or changing the switch.
6. **essential** Reproduce `add` and `picture`. **Pick a family player** opens the existing leaderboard when joined. Reuse `NameEntry`, `PickedName`, `PicturePicker` and existing save/start callbacks. Under-13 Family never offers typing. A completed turn adds the player through existing recents.
7. **essential** Keep transient navigation and drafts saveable within the active scope. Edit returns to the entered name, Cancel returns home, and Android Back steps out of the current phone subview. Preserve Settings coverage, keyboard usability and existing sharing warnings. Recheck visibility and `canPlay` before actions.

## Tests

Use the matching package under `src/android/app/src/{test,androidTest}/kotlin/com/dirtyredz/starsling/`.

- `test/players/PhonePlayerSettingsTest.kt` (new) covers defaults, reopen, upgrade seeding, first completion, subsequent turns, explicit replacement, canonical equality and scope isolation.
- `test/scores/BoardNamesTest.kt` covers a primary outside the latest three, remembered duplicates, remote-only rows, hidden, removed and unavailable names. Retain current recents assertions.
- `androidTest/play/ShotDriver.kt` opens Add when entry is hidden, preserving the shared perfect-run and upload tests. Update `androidTest/players/LevelPickerTest.kt` to select Robin through the new home after relaunch regardless of prior test order. Exercise switch persistence and primary selection there.

## Verification

- Lead runs `anu_sync`, then `anu_run` with `fastCheck` and `androidDebug` (`:app:assembleDebug`) from `anu.commands.json`. **No local Gradle or emulator.** Run `dk check` before pushing.
- Compare the running phone against `phone-one-player-{one,many,add,picture,primary}.png` and the HTML in the approved `phone-one-player-mockup/docs/mockups/` worktree. The owner's reopen ruling supersedes the HTML's proposed reset.
- Complete all three owner checks using actual played turns. Upgrade in place with the same package and signer. Compare existing names, bests, pictures, unlocked levels and pending scores before and after.
- On an existing joined phone verify adult and Under-13 entry, roster selection, hiding/restoring a primary, switching Device/Family and offline reopen. Check the compact wall list, fixed footer, picture editing and board exit remain intact. Fixture builds alone cannot verify joined Family behavior.

## Validation

- Claim: 0.1.15 keeps player data on an in-place upgrade from 0.1.14 and shows the two approved screens (dk-3a609342, dk-35a6a3d0).
- Metric: per check, pass or fail with a screenshot; saved names, bests, pictures and unlocked levels before and after; fully visible wall-board rows.
- Method: release builds of both SHAs signed with one throwaway key, on a headless ANU emulator, never the live backend (network off or staging only; joined family state may be seeded). Upgrade in place, then: one-player home by default; switch on shows the grid and survives a force-stop and reopen, and off too; Add a player; on a fresh install abandon one turn, finish another, reopen and see the finisher as primary; joined wall board at 1080x1920, 160 dpi, shows rows with the fixed footer.
- Target: saved data identical; every phone check passes; at least 8 rows fully visible without scrolling.
- Baseline: 6accbdc (0.1.14), measured by the validator in the same run.
- Runs: once.
- Joined-phone checks (Skippy, 2026-12-26): **debug** builds of both SHAs, built with `STAR_SLING_API_BASE=https://game-services-staging.dirtyredz60.workers.dev`, synthetic players only, staging writes only. Join on 0.1.14, upgrade in place to 0.1.15, then run every check in the "existing joined phone" line under Verification.
- Recorded gap: the joined-phone checks do not run on the release artifact, because release accepts only the production origin or local storage. The debug build differs in the debuggable flag, `.debug` app id and backend URL. The release-build upgrade and screen compare cover the release artifact.
- Result (independent validator, 2026-12-26): PASS on every joined-phone item, 6accbdc to 7133e6f, existing data byte-identical, 10 full wall rows. Evidence: `.tmp/validate-joined/report.md`. The offline wall rows were seeded in the cache.

## Docs

- `docs/FEATURES.md` — replace always-visible phone entry instructions with primary, switch, Add and first-turn behavior.
- `docs/DECISIONS.md` — record approved persistence, first finisher and upgrade selection.
- `STRUCTURE.md` — identify phone home and preference ownership under `players/`.

## Open questions / assumptions

- Upgrade uses the most recently played eligible name, falling back to remembered order. The first finisher rule applies when neither exists.
- If a saved primary becomes hidden or unavailable, show the next eligible player temporarily or Add if empty. Preserve the saved key for restoration. Never expose a concealed name or overwrite it during transient loading.
- The switch is phone-wide while primary follows the existing database scope. This keeps independent histories separate at the cost of potentially different defaults across tabs.
- Out of scope are Worker, backend, schema, membership, name-policy, scoring and wall-layout changes. No new account or player registry.
