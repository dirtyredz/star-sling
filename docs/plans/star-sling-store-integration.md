## Chosen scope

Lead decision after the plan trimmer, 2026-12-26. It overrides the sections below. No Owner asks row is cut or narrowed. **Owner picked A (Mailbox, 2026-12-26, answer operation d0bce947-ceed-4d37-aa91-b76fd9c663b7): "A: every player tap opens the hub".** This settles row 5 and every routing open question below: Play as, grid tile, wall recent and row, picked name, leaderboard Play as and unplayed family player all open the hub; Back and Switch player return home with the switch unchanged; Levels and Store go back to the hub; Play again keeps its shortcut. The Settings background chooser is removed, so no mid-game change from Pause. Labels and layouts follow `docs/mockups/store-home/` option A.

Kept:

- One merge slice (B and C together): storage contract, the three conflict resolutions, caller table, `canPlay` and `BoardScope` guards, schema 8.
- Gate: ANU `fastCheck`, `androidDebug`, the five-case connected suite once; the root fast gate from `CLAUDE.md`; diff review against main for reversions.
- One validator run, baseline 0.1.15 measured in the same run, on the joined `.debug` pair: Device and Family history before upgrade, offline whole-data diff of `databases/` and `shared_prefs/` (only intended inventory keys differ), Under-13 and adult access through the new routes, separate collections, hidden player unreachable, queued items upload once, approved Store and hub states on phone and wall, Back, HQ exit, idle exit.
- One short release-pair smoke: chosen background and a finished turn survive `install -r`.
- Docs: STRUCTURE, DECISIONS, FEATURES, one GOTCHAS entry (permanent IDs, bare and companion keys), five cases in `CLAUDE.md`.

Cut: separate pre-dispatch baseline run; staged default-rendering slice; full release-pair data diff; v0.1.12 upgrade smoke; hand-earned score fixtures; departure/rejoin and request-inspection checks (diff review covers them); `androidStaging`; pre-change screenshots; appending to the old store plan; README unless it mentions the Settings chooser.

Deferred: 960x540 landscape, extra inventory scope tests, ARCHITECTURE note. Ten-player wall density check runs only if the merge changes `BoardPlayerList` layout.

## Owner asks (verbatim)

**Row 5 settled.** The approved hub predated the direct-play phone home; the owner picked option A (see Chosen scope).

Rows 1–7 come from `docs/items/dk-66784681.md` and the branch’s `docs/plans/star-sling-store.md`. M1 is Mailbox `af988084-dfe5-4eb2-b3ae-8459fc5d072b`. M2 is Mailbox `64c9fa31-61ae-4431-a416-37289c5f880b`.

| # | Owner's words (verbatim, with source) | Slice | Real-data acceptance check | Status |
|---|---|---|---|---|
| 1 | "We will also want the store, to purchase new background and different launchers and balloons, for now make it free so i can test,  haven't decided how we will handle currency yet" — original ask | B–D | Unlock all three kinds, finish a turn wearing them, restart and reselect previously unlocked items. No payment or balance appears. | kept |
| 2 | "Approve as shown" — M1, Store, `2e1e9f5` | A, C–D | Compare installed phone and board Store states against the approved sheets using an actual saved collection. | kept |
| 3 | "Yes, unlock and use in one tap" — M1 | B–D | Tap a locked card once, observe immediate selection and play wearing it. | kept |
| 4 | "Yes, follow the player" — M1 | B–D, accounts release 2 | Switch real players and score histories, restart offline and verify independent collections. At accounts release, recover the linked player's unlocks on another installation. | kept |
| 5 | "after clicking your player you should go into another main screen where you can see the store page see what's currently selected and a button to begin play" — M1 | A, C–D | Exercise each approved entry from the upgraded phone and wall roster. Verify the selected player, three current choices, Store and Play. | kept (owner picked A) |
| 6 | "Build after the background update ships." — M1 | A, D | Upgrade an installation with a background chosen in the shipped chooser and earned progress. | kept |
| 7 | "Approve as shown" — M2, player hub, `21ea863` | A, C–D | Compare installed entry, return and play on both targets. Exercise players with and without earned level choices. | kept |
| 8 | "there appears to only be 6 backgrounds, instead of repeating reserve these other backgrounds and purchasable background you can change, for now make a setting that allows a player to choose the background keep the first background default" — `dk-f8ab900f`, 2026-12-25 | B–D | On the installed build verify Sunset Clouds for a new player, preservation of a previous choice, switching back and persistence across levels and restart. | kept |
| 9 | "the smallest plan to land the store on current main without losing or altering any saved data (scores, names, pictures, levels, pending uploads, primary player, chosen background) on an in-place upgrade from 0.1.15." — integration brief | B–D | Compare every existing database and relevant preference record before and after upgrading the same installation, offline before any new play. | kept |

## Goal

Land the existing free Store and player hub from `work/dk-66784681/s2` on current main, preserving 0.1.15’s family protections, phone preferences, compact wall layout and every saved record through an in-place upgrade. Ship the two screens together after the owner approves their integration with the newer entry flows.

Diagnosis: none (integration of an existing feature, with no reported defect).

## Placement

Use main `5471336` as the integration base. Its Android tree matches released `v0.1.15` (`7c1735d`, version code 16). Bring forward the Store branch through `effc574`, including its final board-title fix. The common ancestor is `7702f68`.

The branch plan’s **Chosen scope** overrides its older implementation sections. Its F2 sequencing and upgrade assumptions predate current main. The latest main handoff also predates the release confirmation in this brief.

`A` denotes `src/android/app/src/main/kotlin/com/dirtyredz/starsling/`. `J` and `I` denote the equivalent package under `src/test/kotlin/` and `src/androidTest/kotlin/` within the app.

| Path under `A` | Integration responsibility |
|---|---|
| `store/{StoreCatalog,PlayerInventory,ItemPreview,StoreScreen}.kt` | Bring forward the four branch files. Keep catalog, private inventory, production-art previews and Store presentation together. |
| `play/{Artwork,LevelScenery,StoreScenery,Sky,SlingArt,PlayfieldCanvas,PlayScreen}.kt` | Reuse branch artwork and equipment inputs. Preserve main’s frame loop, touch handling and board-aware finish call. |
| `sharing/BoardScreen.kt` | Take the branch’s `BalloonArt` title change alone. Retain all current family management, age and roster behavior. |
| `players/PlayerHubScreen.kt` | Bring forward the approved player menu and its live selection previews. |
| `players/{NameScreen,PhonePlayerHome,BoardPlayerList,PicturePicker,PickedName}.kt` | Keep main’s responsive entry screens and reconcile their actions and labels with the owner-approved route. |
| `sharing/FamilyPlayers.kt`, `scores/LeaderboardScreen.kt`, `results/ResultScreen.kt` | Route unplayed family names, scored players, current-player actions and replay correctly. |
| `session/GameViewModel.kt`, `StarSlingApp.kt` | Integrate selection, Store and gameplay destinations into the existing session and Compose host. Keep authorization and storage policy in their current owners. |
| `settings/{SettingsScreen,TitledMenu}.kt` | Apply the approved chooser removal and expose the shared title renderer to the hub. |
| `settings/{BackgroundPicker,BackgroundSetting}.kt` | Remove with the branch. `PlayerInventory` takes over the existing preference contract. Preserve the preference files. |

Additional paths:

- `J/store/PlayerInventoryTest.kt`, `J/play/{CosmeticArtTest,StoreSceneryTest}.kt` — bring forward branch coverage and correct its obsolete scope assumption. Retire `J/settings/BackgroundSettingTest.kt` after carrying over its assertions.
- `I/play/ShotDriver.kt`, `I/players/LevelPickerTest.kt`, `I/store/StoreFlowTest.kt`, `scripts/android/perfect-tests.ps1` — reconcile the real entry paths and connected suite.
- `docs/mockups/store/`, `docs/plans/star-sling-store.md` — retain the approved branch materials. Put any revised integration mockups alongside the approved sheets without overwriting them.
- Living docs listed under Docs.

No new persistence layer, navigation framework or broad extraction. The branch already separates the collection and Store from session coordination. Leave the existing shared recent-player tiles and combined level-picker scenarios in place for their separate follow-ups, `dk-b1aa4d20` and `dk-95af7f2d`. This keeps the integration review focused at the cost of retaining those two existing responsibility overlaps.

## Sequence

### A — Reconcile approvals and establish the baseline — essential

1. Have the independent validator capture the 0.1.15 baseline before developer dispatch.
2. Resolve the product questions below. Compare `docs/mockups/store/index.html` with the five approved views on `work/dk-3a609342/smockup` and main’s `docs/mockups/board-player-list-rows-{4,10}.png`.
3. Obtain owner approval for any changed phone or board mockup before building the affected UI. Record the agreed routes, wording and exceptions. The existing Store and hub approvals remain applicable to unchanged screens.
4. Start from current main and integrate the branch as one reviewed merge. Preserve main’s Docket state through `dk`; the branch’s `docs/items/dk-66784681.md` change is only an old `todo` → `wip` transition.

### B — Bring forward artwork, catalog and compatible inventory — essential

Apply the independent branch artwork and inventory changes first, retaining default rendering until C connects equipment. Include the board-title caller. Run the Android fast gate.

Keep all 18 stable catalog entries, ordered as approved, with ten backgrounds, four launchers and four balloon styles. Every price is zero. Defaults are Sunset Clouds, Star Sling and Smiles.

**Storage contract**

| Concern | Required behavior |
|---|---|
| Identity | Use `PlayerName.key` from the existing trimmed, NFC-normalized, lowercase identity. Preserve display spelling. |
| Existing selection | Read and write the original bare player key in `backgrounds` plus `Installation.preferenceSuffix`. The original six values remain their exact `Scene.name` strings. |
| Additional equipment | Use the branch’s `.launcher`, `.balloons` and `.owned` companion keys. The current player-name grammar excludes dots, so these cannot collide with legal player keys. |
| Ownership | Union stored IDs, defaults and current selections. Include the previous scene before changing it. Save ownership and the changed selection in one preference edit. Duplicate taps do nothing. |
| Upgrade | Reading, selecting a player or opening the Store must leave existing records untouched. No migration, default backfill, key normalization pass or preference copying. |

Use `Installation.preferenceSuffix` directly throughout. Its effective mapping on main is:

| Active history | Inventory preference file |
|---|---|
| `scores.db` — fresh Device, provisional or refused legacy verification, and attached original adult/teen Family board 0 | `backgrounds` |
| `local.db` — separate legacy Device history after verified board 0 or detachment | `backgrounds-local.db` |
| `board-0.db` — separate board 0 cache, including Under-13 Family and detached rejoin | `backgrounds-board-0.db` |
| `board-<id>.db` — other Family boards | `backgrounds-board-<id>.db` |

The database determines identity scope, including the deliberate continuity between provisional history and verified original Family history. Wall launch mode never determines scope.

Reuse `SharingSession.transition` cleanup of disposable board preferences. Switching tabs or stopping sharing retains the relevant collections. Preserve existing departure, detachment and loss-of-access behavior. Hidden or temporarily unavailable players retain inaccessible saved choices.

Leave `ScoreSchema` at 8. No changes to scores, pictures, reached levels, phone preferences, sharing protocols or backend.

### C — Merge the hub and every entry path — essential

Land the owner-approved routing in one compiling slice, including its connected test updates.

**Resolve the three production conflicts explicitly.**

- `NameScreen.kt` — keep main’s scoped pages, phone home, joined wall roster, notices, keyboard behavior, editing and Back handling. The branch’s old inline recent-player and board-card implementation has moved elsewhere.
- `PicturePicker.kt` — retain main’s six-picture phone pages, all 18 permanent IDs, full board grid, Edit and Cancel. Route unchanged choices and successful play-intended picture saves through the same approved selection path.
- `GameViewModel.kt` — integrate `Hub`, `Store`, `selectPlayer`, `openStore`, `equip` and `begin`. Preserve main’s `startPicked`, primary initialization and selection, picture retry, run identity, scope checks, `finish` and `retryStorage` board-mode arguments.

Apply the approved decision to every additional caller, including those Git merges cleanly.

| Caller | Required integration |
|---|---|
| `PhonePlayerHome` | Primary action and shared `RecentPlayers` tiles, including wall recents. Preserve picture editing, switch persistence and explicit primary selection. |
| `BoardPlayerList` | Both unscored and scored rows. Preserve separate scored-row pencil, ordering, row sizes, scrolling and fixed footer. |
| `PickedName` → `startPicked` | Reuse an existing shared picture. Save the selected picture only when required, then follow the agreed entry. |
| `FamilyPlayers.UnscoredPlayer` | Allow the existing parent-entered roster entry without creating a best, rank or recent. |
| `LeaderboardScreen` | Current-player footer and configured scored-player actions. |
| `ResultScreen` | Preserve the replay shortcut through the common authorized start logic. |

Keep `SharingSession.canPlay` authoritative on selection, picture completion and retry, Store entry, equipment changes, beginning play and level selection. Preserve the originating `BoardScope` guards across asynchronous saves. Clear active inventory on switch, reset and discard, including when remaining on Scores.

Under-13 Family continues to allow only permanent picture names or confirmed board players, including board 0. Typed names remain local. Retain strict new-name filtering and adult-only family setup with accepted terms. Never use inventory presence as authorization.

Keep phone primary seeding after database load and first eligible completed phone turn, including zero. Browsing, choosing a picture, abandoning a turn, unlocking items and wall play must never create or replace a primary.

Render Hub under `MenuPage` and Store under `SettingsHost` using `TitledMenu`. Keep sunset menus, current equipment across levels, existing level unlock calculations and carried totals. Preserve board hardware Back, HQ exit and three-minute idle exit.

### D — Prove the merge and complete installed acceptance — essential

Resolve the remaining five reported conflicts through the Tests and Docs instructions below. Review the merged diff against main for accidental reversions, including cleanly merged callers and documentation.

Run both gates and independent validation. Hold integration acceptance on any unexplained record difference, lost entry route, inaccessible player or scope leak. Keep release signing and publication under the existing owner-controlled process.

## Tests

| Location | Required coverage |
|---|---|
| `J/store/PlayerInventoryTest.kt` | Correct `sameNameUsesSeparateDeviceAndFamilyFilesIncludingLegacyBoardZero`. The saved Glacier Lake must be visible while provisional and after attached adult verification. Add refused verification, Under-13 board 0, detached rejoin, distinct boards and Device checks using main’s `Installation`. |
| Same file | All six original serialized names, non-writing reads, two players, case and composed-accent equality, valid punctuation, companion-key separation, unknown equipment fallback, previous-choice ownership, repeated selection and catalog completeness. |
| `J/play/{CosmeticArtTest,StoreSceneryTest}.kt` | Retain branch ID, collision-radius, crop and full-travel coverage. Keep existing engine, sound and drawing tests passing. |
| `I/play/ShotDriver.kt` | Resolve the conflict by combining main’s Add-if-hidden behavior and `finishMiss` with the branch’s selection helper and optional pre-play Store actions. Wait for the approved destination and freeze Compose time immediately before actual gameplay. Retain the draw wait. |
| `I/players/LevelPickerTest.kt` | Preserve Wren’s zero, Sam’s picture paging and cancellation, primary selection, switch persistence and Robin’s earned 61. Follow the approved primary route and verify levels 1–3 and level 2 carrying 30. |
| `I/store/StoreFlowTest.kt` | Retain Nico’s unlock, confirmation expiry, three selections, actual turn, reopening and Sage isolation. Replace the branch’s unconditional `tap("Nico")` with deterministic entry through the current home. Restore switch state so suite order cannot change results. |
| `scripts/android/perfect-tests.ps1` | Take the branch’s five-case manifest and matching runner, XML and completion counts. Require each method exactly once with no skips. |

Main’s connected runner and `CLAUDE.md` still describe three cases, although main contains four. The integrated five are `BoardNamesPersistenceTest`, `LevelPickerTest`, `PerfectRunTest`, `ScoreUploadTest` and `StoreFlowTest`. Preserve existing persistence and acknowledgement assertions.

Keep existing `BoardTest`, `Under13Test`, `SharedNamePolicyTest`, `PhonePlayerSettingsTest`, `BoardPlayerListTest`, `BoardNamesTest` and score-repository coverage intact.

## Verification

**No local Gradle or emulator.** Use `anu_sync` and `anu_run` with `anu.commands.json`, JDK 21 and SDK 36 for `fastCheck`, `androidDebug` and `androidStaging`. The staging build checks compilation and lint. Joined upgrade validation uses the separate matching debug pair below.

On a dedicated, quiet ANU checkout under `G:\star-sling-ci`, run:

```powershell
powershell -NoProfile -ExecutionPolicy Bypass -File .\scripts\android\perfect-tests.ps1 -Direct
```

Inspect fresh runner output and connected XML for all five passing methods. Exercise phone and wall navigation, rotation, long permitted names, Settings, guide, Pause, replay and membership transitions.

Run the documented root gate using Node 22.22.1 and the populated cache:

```powershell
npm ci --offline --ignore-scripts --no-audit --no-fund
npm run typecheck
npm run lint
npm run format:check
npm run check:unused
npm test
npm run migrate:local
npx --offline wrangler deploy --dry-run
npm run deploy
dk check
```

The two deployment checks are offline dry runs. Game-services retains all backend operations. No live migration or deployment.

## Validation

Amended 2026-12-26 to the Chosen scope (Skippy: validator uses a Folkvangr emulator; ANU's has been crashing). The independent `validator` under `agents/validator.md` owns the evidence.

- **Claim:** Upgrading 0.1.15 to the store build keeps every existing player record and selection, keeps Family and Under-13 access rules, and delivers the hub (option A) and Store.
- **Metric:** changed, missing or fabricated saved records; unauthorized access or scope leaks; pass or fail per screen check with a screenshot.
- **Method:** headless API 36 emulator on Folkvangr (ssh, one emulator job at a time). Matching debug APKs of both SHAs with `STAR_SLING_API_BASE` set to game-services staging, same signer; synthetic players, staging board 4, codes from `board.mjs`; never production.
  1. Data: on 0.1.15 create Device history before joining and Family history after, with two or more players, distinct pictures (one extended ID), a zero, an earned level choice, non-default backgrounds, a chosen primary and a queued offline score and picture. `install -r` offline. Compare all `databases/` and `shared_prefs/` before, after browsing hub and Store, and after switching a background away and back.
  2. Access: Under-13 cannot type and picture and board names reach hub, Store and play; adult entry works; Device and Family collections stay separate; a hidden player is unreachable by the new routes; after reconnecting, queued items upload once.
  3. Screens: every player tap opens the hub (option A); approved Store and hub states at 824x1830 and 1080x1920; unlock all three kinds, one tap each; play, restart, reselect; sunset for a new player; level carry; Back, Switch player, HQ exit, idle exit.
  4. Release pair (one throwaway signer): choose a background and finish a turn on 0.1.15, `install -r`, both survive.
  5. Connected suite `scripts/android/perfect-tests.ps1 -Direct` on the candidate: five methods pass, none skipped.
  6. Legs added after the bar check (2026-12-26):
     - Store: all three kinds are free with no price, payment or balance shown; one tap unlocks and equips each, and a turn is finished wearing it.
     - Collections: two or more players with distinct score histories keep their own collection and selections after switching players and an offline restart.
     - Hub: from each phone and wall entry it shows the right player, the three current selections, Store and Play; Play is run with and without earned level choices.
     - Navigation: Back and Switch player keep the home switch, in both switch positions; Levels and Store return to the hub; Play again keeps its shortcut; Settings and Pause offer no background chooser.
     - Uploads: after one reconnect each queued item's pending flag clears and staging standings show that score and picture once under that name; a second reconnect changes no local record.
- **Target:** zero unexplained record changes before intentional actions and only intentional inventory keys after; zero scope leaks or unauthorized selections; every screen check and all five connected methods pass.
- **Baseline:** 0.1.15 (`7c1735d`), measured by the validator in the same run before the upgrade.
- **Runs:** once.
- **Result (independent validator, 2026-12-26/27):** legs 1-4 and 6 PASS on `3ee323b` (`.tmp/validate-store/report.md`). The first leg 5 run was interrupted by a QEMU access violation; the single re-run with `-gpu host` passed 5/5 (`.tmp/validate-store2/`). After the footer and wall-width fix, the screen leg and `StoreFlowTest` passed on `79f422d` (`.tmp/validate-store3/report.md`).
- **Recorded gap:** the joined checks run on debug builds, because release accepts only the production origin or local storage; the release pair covers the upgrade on the release artifact.

## Docs

- `STRUCTURE.md` — Resolve the conflict by retaining main’s phone, family, board and backend ownership and adding Store, hub, rendering and connected-test responsibilities.
- `docs/DECISIONS.md` — Preserve current decisions. Record the two Store approvals, subsequent owner rulings, free pricing and local collection scope.
- `docs/FEATURES.md` — Reconcile the conflicting direct-play descriptions with the approved entry routes, retaining current phone, child, roster and wall instructions.
- `docs/ARCHITECTURE.md` — Explain selection before gameplay, equipment persistence and the deliberate legacy database continuity.
- `docs/GOTCHAS.md` — Record permanent IDs, bare-key compatibility, companion keys, provisional history and previous-selection ownership.
- `README.md` — Update player-facing Store and background instructions.
- `CLAUDE.md` — Correct the connected-suite inventory to five cases and preserve ANU-only execution.
- `docs/plans/star-sling-store.md` — Append the accepted integration decisions and updated 0.1.15 validation reference above the historical plan.

**Closing `dk-f8ab900f`.** The existing `fc35aa4b` decision establishes a fixed per-player scene and Sunset Clouds default. The branch’s Chosen scope amendment moves selection to the Store and hub. Close only after the owner confirms the installed integrated build preserves a previous choice, permits changing and reselecting backgrounds, keeps the choice across levels and relaunch, and defaults new players to sunset. Raise both open Docket notes with the owner and settle them before changing the body or resolving the notes. A passing build alone does not close the item.

## Open questions / assumptions

### Product decisions requiring owner approval

| Question | Recommendation |
|---|---|
| Should the primary phone’s **Play as {name}** still start immediately, or open the hub? | Open the hub consistently and approve a revised primary-action label that describes the destination. This adds one tap. If direct play must remain, approve a separate visible hub entry on the single-player card. |
| Should tapping a secondary phone tile or wall recent still start immediately? | Open that player's hub. Update the current “Tap your name to play” instruction while preserving guest turns and the saved primary. |
| Should the compact joined wall row and its **▶ Play** action open the hub? | Open the hub from the whole playable row and approve corresponding wording. Preserve compact dimensions, scored-only pencil and fixed footer. |
| Should **Let’s play**, picked picture names, leaderboard **Play as** and parent-entered unplayed players all visit the hub? | Use the same authorized selection route for all. Keep picture editing, primary selection and adult roster setup as separate actions. |
| Where should **Switch player** and phone Back from Hub return when the phone defaults to one player? | Return to the current home with its saved switch position. Do not force the grid or change the primary. |
| Should Back from Levels return to Hub, including after replay? | Follow the approved branch navigation. Levels and Store return to Hub, Hub returns to home, and Play again retains its shortcut to the earned-level decision. Board hardware Back continues to exit. |
| Should the Settings background chooser disappear even during Pause, and should Store omit its own Settings gear? | Follow the branch amendment and approved Store header. Change backgrounds through Store before play, expose Settings from Hub and preserve the remaining Pause settings. Confirm the loss of mid-run background switching explicitly. |

### Implementation assumptions

- Recommendations above are proposed integration behavior. Any exception requires recorded owner approval and corresponding mockups before UI work.
- Personal account transfer remains the previously approved future work. This release has no account, currency, purchase or backend implementation.
- Preserve main’s storage lifecycle exactly. Sharing one canonical name within one history intentionally shares its collection. Independent databases remain independent.
- The branch’s older `StoreSession`, migration, physical audio and exhaustive shot-parity proposals remain excluded by Chosen scope.
- Docket read commands returned `DOCKET_NOT_A_REPO` in this sandbox. The checked-in item bodies and branch plan supplied the planning evidence. No item writes, checkout, builds or tests were performed. The implementing worktree must run `docket guide` before its first item write, claim and release the work through `dk`, and run `dk check` before pushing.