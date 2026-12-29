## Owner asks (verbatim)

| #   | Owner's words (verbatim, with source)                                                                                                                                                                                       | Slice | Real-data acceptance check                                                                                                                                                                                                                             | Status |
| --- | --------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- | ----- | ------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------ | ------ |
| 1   | “the player picture inside the store looks out of place re mockup this store view, and future emojis will be for purchase so plan like the other items which are free at the moment” — Mailbox answer, 2026-12-29 on 0.1.36 | S1–S4 | On an upgraded phone, open Pictures in Store, unlock a different picture, reselect the previous one, restart and verify both remain owned. Compare the rendered Store with the revised mockup and verify another player's collection remains separate. | kept   |

## Chosen scope

Lead, 2026-12-29, after the plan trim. **This section wins over anything below it.** The owner approved the mockup and build on 2026-12-29 (Mailbox answer "Approve, build it", key ss-store-pictures-mockup-1229).

| Item                                                                                                                                        | Decision                                                                                                                                                                     | Why                                                  |
| ------------------------------------------------------------------------------------------------------------------------------------------- | ---------------------------------------------------------------------------------------------------------------------------------------------------------------------------- | ---------------------------------------------------- |
| Pictures tab on the phone Store, 18 pictures as ordinary cards, old picture row and dialog removed                                          | kept                                                                                                                                                                         | the ask                                              |
| Per-player ownership in the existing `.owned` set (price 0), current picture counted as owned; personal equip and `DeviceImport` include it | kept                                                                                                                                                                         | "plan like the other items"                          |
| Pin Family `sharedItems` to the three gear categories                                                                                       | kept                                                                                                                                                                         | without it Family sync gets rejected                 |
| Hook Family and Device ownership at `SharingSession.choose`                                                                                 | kept, replaces the repository notifications (S2.4)                                                                                                                           | covers Store and home picker                         |
| Pictures changed on another phone joining this phone's owned set                                                                            | deferred to dk-2dc7999f                                                                                                                                                      | costs nothing while free                             |
| Price rules in the other pickers and new-player choices (S3.5-7)                                                                            | deferred to dk-2dc7999f                                                                                                                                                      | no priced picture exists                             |
| Pending, retry and late-result states (S3.2-3)                                                                                              | cut                                                                                                                                                                          | local save; show "Just unlocked!" only after success |
| Extracting `Progress` and `StoreCategories` into new files                                                                                  | cut                                                                                                                                                                          | files are under any size cap                         |
| Four tabs wrap to two-by-two at large text, as drawn in the mockup                                                                          | kept, simplest form (no measuring machinery)                                                                                                                                 | the mockup shows one row would not fit               |
| Wall Store                                                                                                                                  | unchanged, three tabs                                                                                                                                                        | not asked                                            |
| Tests                                                                                                                                       | unlock, reselect, reopen, second player, the exact 18 Family gear IDs, picture-only change sends nothing, one personal and one import case, `StoreFlowTest` updated in place |                                                      |
| Docs                                                                                                                                        | `FEATURES.md`, one line in `DECISIONS.md`, fix `STRUCTURE.md`                                                                                                                |                                                      |

**Dependency on game-services: none for this release.** Family progress rejects picture IDs, so the app does not send them there; the chosen picture already syncs on its own. Account saves accept the new IDs (checked in `game-services/src/worker/accounts/progress.ts`). Catalogue IDs `picture.0` to `picture.17` are needed before pictures are sold or ownership is shared between phones.

## Goal

Replace the phone Store's separate picture editor with a fourth **Pictures** category containing the 18 existing pictures as ordinary Store cards. Preserve current pictures and per-player ownership, support future nonzero prices through the existing item rules, and keep every picture free today.

Diagnosis: none (owner-requested Store redesign and ownership extension).

## Placement

Android paths below are relative to `src/android/app/src/main/kotlin/com/dirtyredz/starsling/`. Tests mirror these paths in their respective source sets.

| File                                                                  | Responsibility and change                                                                                                                                                 |
| --------------------------------------------------------------------- | ------------------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| `docs/mockups/store/screens.html`, `index.html`, `phone-pictures.png` | Extend the existing Store study with a phone Pictures view and review image. Reuse its card styling and approved picture artwork. Preserve the historical studies.        |
| `store/StoreCatalog.kt`                                               | Add `Category.Picture`, `Item.Picture` and the canonical picture catalogue. Define the three existing equipment categories explicitly for wall presentation.              |
| `store/Inventory.kt`                                                  | Centralize effective picture ownership, selection and free-or-owned eligibility alongside existing gear rules.                                                            |
| `store/PlayerInventory.kt`                                            | Persist picture ownership through the existing scoped `.owned` preference. Keep equipment preference writes limited to the three existing slots.                          |
| `scores/ProgressApi.kt`                                               | Pin the Family progress catalogue to the existing 18 gear IDs. Keep protocol eligibility independent of Store presentation.                                               |
| `players/profiles/Progress.kt` **new**                                | Extract `Progress` from `ProtectedPlayers.kt`. Own personal equipment, portrait, ownership, combination and account payload rules together.                               |
| `players/profiles/ProtectedPlayers.kt`                                | Retain profile persistence coordination, previews, reconciliation and receipts after the extraction.                                                                      |
| `players/pictures/PictureRepository.kt`                               | Report successful picture replacements with their previous choices, including accepted remote replacements. Keep SQLite, pending edits and acknowledgement handling here. |
| `session/SharingSession.kt`                                           | Connect committed picture changes to the active scope's ownership and refresh attached windows. Preserve scope and visibility checks.                                     |
| `sharing/DeviceImport.kt`                                             | Include each source's effective current picture in ownership before combining histories. Keep the existing explicit import and destination rules.                         |
| `session/PlayerSession.kt`                                            | Resolve effective Store inventory for the selected player, capture Device progress for attachment and route picture equipment to the correct save path.                   |
| `session/GameViewModel.kt`                                            | Coordinate Store picture saves without leaving Store. Preserve the existing navigation contract for other picture callers.                                                |
| `players/pictures/PicturePicker.kt`, `players/NameScreen.kt`          | Apply the same eligibility and ownership rules to cosmetic pickers, including the separate saved-account row editor.                                                      |
| `store/ItemPreview.kt`                                                | Render picture cards using existing `PlayerPictureArt`.                                                                                                                   |
| `store/StoreCategories.kt` **new**                                    | Extract the tab group and adaptive phone layout from `StoreScreen.kt`.                                                                                                    |
| `store/StoreScreen.kt`                                                | Remove the picture row and dialog, restore their space to the grid, and reuse `ItemCard` and its feedback for pictures.                                                   |

No new database table, preference namespace, account field, artwork library or purchase service. `FamilyProgress.kt` already filters outbound ownership through `sharedItems`. `ProfileSelection.kt` and `accounts/PlayerSaves.kt` already persist and transport picture and ownership separately.

## Sequence

### S1 — essential — Remock and establish catalogue boundaries

1. Add a Pictures study to the existing phone mockup, showing the four tabs and a two-column grid with selected, newly unlocked, owned and locked examples. Show the existing Back and Settings controls. Include the large-font arrangement in the review.
2. Follow `phone-unlocked.png` for card proportions, gold selection, mint actions and lock treatment. Its player chip and bottom navigation predate the current header and footer decisions. Keep the shipping navigation.
3. Before expanding `Category.entries`, decouple `ProgressApi.sharedItems` from it. Derive the protocol set explicitly from backgrounds, launchers and balloons. Retain strict inbound validation and the existing outbound intersection in `FamilyProgress.reconcile`.
4. Add the picture category and canonical items, one per `PlayerPicture`, with stable IDs such as `picture.0` and `picture.17`, existing titles and configurable prices defaulting to zero. Use permanent numeric IDs, never ordinal positions or display names.
5. Update exhaustive item and category branches together. Keep the new category out of the rendered tabs until its save path is ready.

### S2 — essential — Make ownership follow the player

1. Give `Inventory` a way to project the authoritative current picture into its effective ownership and selection. Keep the three equipment selections separately available to `SavePreviewScreen`, which already draws the portrait. Share the free-or-owned check across Store and cosmetic pickers.
2. Resolve the current picture from the existing saved choice or canonical fallback. Count it as owned even on a legacy installation. Avoid preference writes on reads, as `BoardStorage.progressKeys` participates in player discovery.
3. When a picture changes successfully, union the previous effective picture and the new picture into that player's existing `.owned` set. Use `PlayerInventory.merge` without seeding equipment. Preserve unknown IDs, gear and canonical-name scoping.
4. Have `PictureRepository` notify `SharingSession` of actual replacements after successful SQLite saves. Cover local choices and accepted remote changes. Exclude initial loading, unchanged acknowledgements, rejected stale responses and discards. Refresh attached inventories through `progressChanged(false)`. Never recreate ownership after removal or 410.
5. In extracted `Progress`, derive ownership from the portrait as well as existing equipment. Picture equip updates `picture` and `owned` in a single personal edit. Combining profiles unions both collections, including their previous portraits, while retaining the existing selection precedence. Preserve numeric `picture`, ownership deltas, unknown IDs and receipt semantics.
6. Update `PlayerSession.deviceProgress()` and `DeviceImport.read()` to include effective picture ownership before attachment or history reduction. Preserve `SharingSession.bring`'s existing Family-picture precedence.

**Tradeoff.** Device and Family picture selection remains in SQLite while ownership remains in preferences. Reconstructing current ownership on every read protects the active picture without introducing a migration or a second selection field. The two stores do not provide a joint transaction.

### S3 — essential — Route every cosmetic selection through the same rules

1. Extend Store equip to distinguish ordinary gear, personal pictures and Device/Family pictures. Keep `GameViewModel`'s Store and eligibility guards. Personal pictures use `PlayerSaves.edit(localId)` and `Progress.equip`.
2. For Device/Family pictures, reuse the scope-checked `SharingSession.choose` and existing picture repository. Return an explicit successful-save outcome so stale or invisible targets cannot report an unlock. Request the existing Family refresh after success.
3. Keep Store composed throughout the asynchronous save. Disable repeat picture taps while pending, retain the category and scroll position, and show unlock feedback only after successful persistence. On failure retain the old selection and offer an inline retry for that picture. Ignore late UI results after changing player, scope or screen.
4. Preserve `choosePicture(..., playNow)` and its existing menu, roster, new-player and retry navigation. Do not send Store through its `Screen.Saving` transition or generic run retry.
5. Replace both personal `copy(picture = …)` editor paths with the shared equip operation. Resolve eligibility against the actual target player, including roster edits and account rows outside the active selection.
6. Keep all current pictures available today. When prices arrive, cosmetic editors offer free and already-owned pictures, with free selection unlocking immediately. New players receive free choices and a free fallback. Reject unowned nonzero-price items at the mutation boundary as well as in the UI.
7. Keep under-13 identity selection independent of cosmetic filtering. Preserve `PickedName`, all existing `sharedName` values, `startPicked`'s existing-picture protection, and the Family review's fresh-identity rules. Reserve the existing identity and fallback pictures as free when introducing future priced artwork.

### S4 — essential — Replace the phone row with Store cards

1. Remove the phone picture row, dialog, editing state, `pictureRowHeight` and `pictureSpace`. Remove their allowance from `previewHeight` and `rowsFill`.
2. Show Backgrounds, Launchers, Balloons and Pictures on phones, including Family phones. Use the launch mode already supplied through `exitToBoard` to retain three tabs and today's layout on the wall.
3. In `StoreCategories`, measure the available width and rendered labels using the actual zoom and font scale. Use a single segmented row when all four fit, otherwise a two-by-two arrangement with full labels, wrapping where necessary, and at least 48 dp touch targets. Account for the extra row in grid sizing. Preserve selectable-group and tab semantics.
4. Render the 18 pictures as nine scrolling pairs using the same `ItemCard`. Center the approved art in a consistent preview area with no duplicated accessibility description. Reset category scroll through `TitledMenu.page` when switching categories.
5. Use the existing states **Free / Unlock & use**, **Just unlocked! / Selected**, **Unlocked / Select** and **Unlocked / Selected**. Retain the 1.8-second confirmation. A future unowned priced item must never advertise Free or execute a free unlock. Leave payment UI and transactions out.
6. Preserve Backgrounds as the initial category, the personal save-status footer, header navigation and the existing short-grid stretching behaviour.

## Tests

Under `src/android/app/src/test/kotlin/com/dirtyredz/starsling/`:

| File                                                              | Coverage                                                                                                                                                                                                                                                                         |
| ----------------------------------------------------------------- | -------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| `store/PlayerInventoryTest.kt`                                    | Replace the global 18-item assumption with category counts 10/4/4/18 and 36 unique stable IDs. Exercise free unlock, prior explicit and fallback ownership, reselection, reopening, canonical names, separate scopes, unchanged gear and rejection of an unowned priced picture. |
| `store/StoreLayoutTest.kt`                                        | Replace the obsolete shared-editor source assertion. Test phone versus wall category lists, measured tab fallback, revised height boundaries, nine-row scrolling and large fonts.                                                                                                |
| `players/profiles/ProtectedPlayersTest.kt`                        | Legacy portrait ownership, personal equip, combined collections, attachment and restore, same-label profile isolation, ownership payload deltas and retry after a lost acknowledgement.                                                                                          |
| `scores/FamilyProgressTest.kt`                                    | Assert the exact 18 permitted gear IDs. Picture ownership alone produces no progress PUT. Mixed ownership uploads only eligible gear and levels, retains local pictures after replies and converges without repeat writes.                                                       |
| `scores/ScoreRepositoryTest.kt`                                   | Successful picture replacement, remote replacement, pending precedence, late acknowledgement, failed save and discard without ownership resurrection.                                                                                                                            |
| `sharing/DeviceImportTest.kt`                                     | Preserve imported picture ownership even when the destination's picture wins.                                                                                                                                                                                                    |
| `players/pictures/PlayerPictureTest.kt`, `sharing/Under13Test.kt` | Preserve permanent IDs, fallback mapping and all existing child identity options independently of cosmetic price eligibility.                                                                                                                                                    |

Under `src/android/app/src/androidTest/kotlin/com/dirtyredz/starsling/store/StoreFlowTest.kt`, update `unlocksFollowThePlayerAcrossTurnsAndRelaunch` in place. The ANU runner expects this exact method and seven total cases.

Exercise home selection of Rocket, Store selection of Fox, immediate feedback without navigation, reselection, return home, relaunch and a second player's independent ownership. Retain existing gear, viewport and Back assertions. Verify that the former **Player picture** row is absent.

## Verification

- **No local Gradle on Valhalla.** Use `anu_sync`, then `anu_run` with `fastCheck` and `androidDebug` from `anu.commands.json`, in that order.
- From a dedicated ANU checkout under `G:\star-sling-ci`, run `powershell -NoProfile -ExecutionPolicy Bypass -File .\scripts\android\perfect-tests.ps1 -Direct` under the documented emulator prerequisites. Require all seven cases to pass.
- Confirm phone Store at normal and enlarged text, Settings round-trip, picture persistence, account save status and unchanged wall Store.
- Run `dk check` before pushing. No backend deployment or vendored-library changes.

## Validation

- Claim: pictures are ordinary free Store cards, and an upgrade keeps the chosen picture and ownership per player.
- Metric: standalone picture rows, clipped tab labels, ownership states after upgrade and restart.
- Method: independent `validator`, one headless API 36 emulator. On 0.1.36 (`40a8b0c`) choose Rocket and screenshot the Store. Upgrade in place, unlock Fox, reselect Rocket, restart, check a second player, screenshot Pictures at normal and large text.
- Runs: 1 per SHA.
- Target: Fox and Rocket both owned, Rocket on the main menu, second player unaffected, no picture row, readable tabs.
- Baseline: 1 standalone "Player picture" row and 0 picture cards on the Store (independent validator screenshot `.tmp/validate-a0edb523/after-store.png` of 738a417; app code unchanged to 40a8b0c / 0.1.36).

## Docs

- `docs/FEATURES.md` — Replace the separate Store picker instructions with Pictures cards, free unlocking and the distinction between shared Family pictures and locally retained picture collections.
- `docs/ARCHITECTURE.md` — Document authoritative picture selection, derived ownership, account saves and the fixed Family progress catalogue.
- `docs/DECISIONS.md` — Record the 2026-12-29 owner direction superseding the 0.1.36 Store row, with purchasing deferred.
- `docs/GOTCHAS.md` — Warn against deriving Family wire IDs from all Store categories or filtering child identities by price.
- `STRUCTURE.md` — Record the extracted `Progress` and `StoreCategories` responsibilities and remove the obsolete claim that Store shares the home editor.

## Open questions / assumptions

- **Family ownership.** The current server rejects picture IDs in `ownedIds` with 422. Picture ownership therefore remains per player within the local Family scope, while the selected picture continues to sync through `/v2/picture`. Personal accounts can round-trip picture ownership today.
- **Separate backend request.** Before cross-phone Family picture collections or purchasing, request a versioned catalogue extension from game-services that preserves legacy clients' strict response parsing. Future artwork beyond ID 17 also requires coordinated picture-range support. Neither change blocks this release.
- **Mockup interpretation.** Use the existing study's card treatment and the current app's header and navigation. The responsive two-row tab arrangement is the proposed large-font tradeoff.
- **Planning limitations.** `dk show` and filtered `dk list` returned `DOCKET_NOT_A_REPO` despite Git recognizing the checkout. The supplied brief is the planning authority here. No item writes, builds or tests were performed.
