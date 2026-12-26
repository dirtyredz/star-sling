## Chosen scope

Lead decision after the plan trimmer, 2026-12-26. It overrides the sections below. No Owner asks row is cut or narrowed.

1. **Art:** the approved backgrounds, launchers and balloon styles in the existing drawing code; shot geometry and audio untouched; split a file only if it gets mixed or large.
2. **Catalog and inventory:** one catalog (stable ids, price 0 = free); one small SharedPreferences class keyed by player name, like BackgroundSetting; the chosen background stays in the existing preference (no migration); owned = stored set plus defaults plus current selections.
3. **Hub, Store, navigation:** the approved screens and the navigation table below; one tap unlocks and uses.
4. **Amendment, 2026-12-26 (Skippy, after the owner's v0.1.12 answer):** background choice lives in the Store and hub. Remove the Settings background chooser; wherever the sections below adapt it to the inventory, delete it instead (the stored background preference stays). This slice closes dk-f8ab900f on the installed check.

Verification: ANU fastCheck and androidDebug; one JVM inventory test (upgrade with a non-default background, switch away and back, two players); one connected store flow; phone and board captures; in-place upgrade from v0.1.12.

Cut: StoreSession, versioned or async inventory, legacy import, scope binding (follow F2 if it scopes names), shot-parity and audio-latency campaigns. Build after F2 is accepted or rebase onto it.

## Owner asks (verbatim)

All asks are kept. Sources are `docs/items/dk-66784681.md`, 2026-12-26, relayed by Skippy. **M1** is Mailbox operation `af988084-dfe5-4eb2-b3ae-8459fc5d072b`. **M2** is Mailbox operation `64c9fa31-61ae-4431-a416-37289c5f880b`.

| # | Owner's words (verbatim, with source) | Slice | Real-data acceptance check | Status |
|---|---|---|---|---|
| 1 | "We will also want the store, to purchase new background and different launchers and balloons, for now make it free so i can test,  haven't decided how we will handle currency yet" — original ask | S1–S7 | Unlock an alternative in each category, complete a real turn wearing all three, restart and reselect previously unlocked items. No payment or balance appears. | kept |
| 2 | "Approve as shown" — M1, Store, `2e1e9f5` | S2, S3, S6 | Compare actual phone and board captures of every Store state against the approved sheets. | kept |
| 3 | "Yes, unlock and use in one tap" — M1 | S1, S4–S7 | Tap one locked card once, observe immediate selection, return to the hub and play with that item. | kept |
| 4 | "Yes, follow the player" — M1 | S4, S5, accounts release 2 | Now verify independent saved inventories across players, scopes and restarts. When personal accounts ship, recover an earned inventory on a second installation and verify isolation from another profile. | kept |
| 5 | "after clicking your player you should go into another main screen where you can see the store page see what's currently selected and a button to begin play" — M1 | S6, S7 | Enter through recents, a newly saved picture and Play as. Inspect the three live selections before beginning a turn. | kept |
| 6 | "Build after the background update ships." — M1 | S2, S4 | Upgrade an installation of `v0.1.12` with an existing non-default background and earned scores in place. | kept |
| 7 | "Approve as shown" — M2, player hub, `21ea863` | S6, S7 | Compare actual entry, return and gameplay captures on both targets. Exercise Play with and without an earned level choice. | kept |

## Goal

Ship the approved player hub and free Store together on Android. Each player can unlock and equip backgrounds, launchers and balloons in one tap, retain their collection offline and use it across levels without changing shot timing, collision geometry, audio responsiveness or existing progress.

Diagnosis: none (new feature with approved designs and interaction decisions).

## Placement

`A` denotes `src/android/app/src/main/kotlin/com/dirtyredz/starsling/`. `J` and `I` denote the same package under `src/test/kotlin/` and `src/androidTest/kotlin/` respectively, relative to `src/android/app/`. New files are marked **new**.

| Files under `A` | Responsibility and placement |
|---|---|
| `store/StoreCatalog.kt` **new** | Stable item IDs, category, display name, default item and abstract price. One catalog for the hub, Store and Settings. |
| `store/PlayerInventory.kt` **new** | Pure ownership and equipment rules, normalization and the single unlock-and-use operation. |
| `store/InventoryStore.kt` **new** | Private, versioned, per-player persistence, serialized updates and legacy background import. Keep commerce data independent of scores and pictures. |
| `store/StoreSession.kt` **new** | Observable inventory for the active player, loading, mutation, retry and stale-result rejection. Extract background selection ownership from `GameViewModel`. |
| `play/Scene.kt` **new**, `play/LevelScenery.kt`, `play/StoreScenery.kt` **new** | Extract scene definitions and palettes from `LevelScenery`. Keep the shipped landscapes there and place the four approved additions in `StoreScenery`. Share landscape bounds and drawing helpers. |
| `play/LauncherArt.kt` **new**, `play/SlingArt.kt` | Extract launcher-specific fork colors, ornaments and badges. Keep common cord motion, pivot, release and needle geometry in `SlingArt`. |
| `play/BalloonArt.kt` **new**, `play/Artwork.kt` | Extract the balloon body, face and style markings from `Artwork`. Leave shared jewels and star drawing there. |
| `play/PlayfieldCanvas.kt`, `play/PlayScreen.kt` | Supply resolved cosmetic choices to drawing. Preserve input, frame processing, audio dispatch and F2 run completion guards. |
| `store/ItemPreview.kt` **new** | Static, clipped previews using the production scene, launcher and balloon renderers. Shared by hub and Store. |
| `store/StoreScreen.kt`, `store/ItemCard.kt` **new** | Store page, category navigation and confirmation lifetime. Separate reusable card rendering and semantics. |
| `players/PlayerHubScreen.kt` **new** | Approved player menu, current picture, three selections and navigation actions. |
| `settings/BackgroundPicker.kt`, `settings/SettingsScreen.kt`, `settings/BackgroundSetting.kt` | Adapt the shipped chooser to the shared inventory. Reduce `BackgroundSetting` to legacy reading during migration. Remove independent writes. |
| `session/GameViewModel.kt`, `session/SharingSession.kt` (F2) | Own screen transitions and expose the active F2 scope and invalidation lifecycle to `StoreSession`. Keep persistence and catalog rules outside both session classes. |
| `StarSlingApp.kt`, `players/NameScreen.kt`, `players/PicturePicker.kt`, `players/LevelScreen.kt`, `scores/LeaderboardScreen.kt`, `results/ResultScreen.kt` | Route player selection, hub, Store, level selection and replay explicitly. Reuse `SettingsHost`, `MenuPage` and `TitledMenu`. |

Tests mirror production packages under `J` and `I`. The connected test manifest belongs in `scripts/android/perfect-tests.ps1`. Living documentation changes are listed under Docs.

No changes to `game/`, audio implementation, audio resources, score schemas, Worker, D1 or release provisioning. Keep every code file below approximately 800 lines.

## Sequence

### Integration order

The mockup branch at `687de57` contains released `v0.1.12` (`705beca`, code 13). The approved screens are in `docs/mockups/store/`. The background item's `wip` header is stale against the release tag.

F2 is still integrating Android on `work/dk-7fed9e04/sf2`. Its **Chosen scope** in `docs/plans/star-sling-family-boards.md` overrides the older implementation instructions below it. Release 1 supplies Device and Family membership. Personal accounts and recovery follow in release 2.

| Work | Sequencing constraint |
|---|---|
| S1–S3 | May proceed alongside F2 in independent catalog, drawing and test files. Keep current callers compiling with default styles. |
| S4–S7 | Rebase onto accepted F2 Android code first. Re-read its final scope, access checks, navigation and tests. Integrate once against those contracts. |
| Release | Keep the Store out of the family migration rehearsal and F3 cutover candidate. Carry the accepted F2/F3 changes forward before Store release verification. |

**Direct collisions** include `StarSlingApp.kt`, `session/GameViewModel.kt`, `players/{NameScreen,PicturePicker}.kt`, `scores/LeaderboardScreen.kt`, `results/ResultScreen.kt`, `settings/SettingsScreen.kt`, `play/PlayScreen.kt`, `STRUCTURE.md` and the living Android docs.

**Coordination points** include F2's `session/{SharingSession,StarSlingApplication}.kt`, `sharing/BoardStore.kt`, `scores/BoardNames.kt`, `players/SharedNamePolicy.kt`, `settings/{SettingsHost,SettingsRoute}.kt`, and connected test entry paths. Preserve F2's resolved `ScoreSchema.kt` unchanged.

Each slice below must compile independently. **Android gate** means ANU `fastCheck` and `androidDebug`. **Connected gate** means the dedicated ANU headless suite described under Verification.

### S1 — Catalog and ownership rules — essential

Define permanent namespaced string IDs independent of enum ordinals, display text and list positions. Give each item an abstract `price` defaulting to `Free`. Introduce no balance, currency, purchase service or payment UI.

The catalog contains 18 items.

| Category | Approved order and retained items |
|---|---|
| Backgrounds | Beacon Bay, Windrose Hill, Tide Gates, Comet Ridge, Sunset Clouds, Glacier Lake, Peach Canyon, Crystal Orbit, Aurora Pines, Midnight City |
| Launchers | Star Sling, Sunstrike, Ice Shard, Moonbeam |
| Balloons | Smiles, Starburst, Ripples, Facets |

Sunset Clouds, Star Sling and Smiles are always owned and initially equipped. Ownership is cumulative. Exactly one owned item per category is equipped. Selecting an owned item changes only its category. Unlocking a free item adds ownership and equips it in one operation. Repeated taps are idempotent.

**Acceptance** — Exercise all production catalog entries and each state transition, including switching back to defaults without losing ownership.

**Fast gate** — Android gate with catalog and inventory JVM tests.

### S2 — Approved background artwork — essential

Implement the lighthouse, windmills, sea arches and observatory from `screens.html`. Preserve all six existing scene names and artwork. Extract shared scene definitions and keep the existing `Sky` cache dependent on scene and size alone.

Extend every new foreground beyond the viewport by the full `skyTravel` distance plus overlap. Preserve circular celestial bodies, static sunset menus and the existing flight offset.

Replace `BackgroundPicker`'s unrestricted `Scene.entries` enumeration with the explicit shipped six until S5. Keep the legacy preference test restricted to valid shipped scenes.

**Acceptance** — All ten scenes render from the production drawing path. The four additions match the approved artwork and have continuous late-flight coverage. Existing selections remain available.

**Fast gate** — Android gate, `SkyTest` and legacy preference tests. Validate visible artwork in V1 and motion in V3.

### S3 — Cosmetic launcher and balloon renderers — essential

Implement Sunstrike's wings and lightning badge, Ice Shard's crystal fins, Moonbeam's crescent, and the Starburst, Ripples and Facets markings. Share the unchanged default artwork with previews and gameplay.

Retain the current `PlayfieldCanvas` transform, clipping, balloon visibility and burst logic. Preserve every balloon center and `Difficulty.radius(index)`. Keep the cord anchors, `drawMidpoint`, `stringMidpoint`, `needleLength`, arrow tip and exit length unchanged.

Prebuild reusable paths, brushes and strokes per style. Remember renderer instances by style. No catalog lookup, preference read, path parsing or additional animation clock in the frame loop.

**Acceptance** — Each style renders at its actual gameplay scale. Identical drawn angles produce identical hits, exits and scores with every alternative.

**Fast gate** — Android gate, existing engine, sling, sound cue and mixer tests. Connected gate with default styles. Validate parity in V3.

### S4 — Durable player inventory — essential

After F2, bind records to the effective Device scope or verified Family board ID plus `PlayerName.key`. Distinguish the wall-board launch flag from Family membership. Keep display spelling out of identity decisions.

Persist a versioned record containing owned IDs and one selected ID per category. Use app-private storage with one atomic replacement per player, serialized off the UI thread. Keep stable ownership IDs available for future account export, including unrecognized IDs from a newer catalog. Resolve unknown or invalid equipment to the appropriate default.

Import the existing `backgrounds` preference once using its `Scene.name` value. Grant and equip the saved scene. Only import into its F2-established original scope. Defer provisional legacy imports until F2 resolves membership. Never duplicate an unscoped choice into both Device and Family.

Keep score rows, pending work, pictures, level preferences and remembered names untouched. A failed save preserves the previous committed inventory and exposes a retry for that operation.

**Accounts handoff** — Release 2 associates this record with an explicitly linked immutable personal profile, unions owned IDs during reconciliation and validates equipment against the merged collection. Board membership or matching spelling alone must never transfer personal ownership. Actual account replication belongs to the personal-save implementation.

**Acceptance** — Upgrade two existing players in place, including one with a non-default scene. Reopen offline, switch players and exercise identical spellings across Device and Family. Confirm independent inventories and unchanged earned progress.

**Fast gate** — Android gate, `androidStaging`, persistence and migration tests. Validate in V2.

### S5 — Active selection, Settings and gameplay — essential

Bind `StoreSession` on successful player selection. Capture the originating scope and player for every load, write and retry. Recheck F2 visibility, scope validity and active selection before publishing results. Invalidate pending UI state on switch, reset, hide, removal, departure or lost access. Follow F2's cache-clearing rules. Local inventory operations must work offline.

Replace `GameViewModel.background`'s independent preference ownership with the active inventory. Keep Settings available from menus and Pause. Its six shipped scenes remain freely selectable through the same unlock-and-use operation. Include owned Store scenes and show the actual selection. Never expose a second unrestricted write path.

Pass resolved drawing choices from `PlayScreen` into `PlayfieldCanvas`. Preserve immediate paused-background changes, `model.finish(run)`, resumed frame timestamps, last-drawn angle and level capture, the full-screen touch surface and cue dispatch order.

**Acceptance** — A Settings choice appears in Store, hub and play. Changing a scene under Pause returns to the paused run with unchanged aim, score and duration. Switching player or losing access cannot display the previous inventory.

**Fast gate** — Android gate, `androidStaging`, connected gate and Settings route tests. Validate in V2 and V3.

### S6 — Store and hub presentation — essential

Build the two composables against the real catalog, active player and inventory.

- **Hub** — Use `MenuPage`, sunset sky, Settings, board return, player picture and name, three checked preview rows, mint Open Store, gold Play and Switch player.
- **Store** — Use `TitledMenu` directly inside `SettingsHost`, with its own title, back arrow, player chip, three segmented tabs and two-column cards. Open on Backgrounds each time. Keep the four approved backgrounds in the first two rows and continue scrolling to the shipped six.
- **Cards** — Locked shows lock, Free and Unlock & use. Owned inactive shows Unlocked and Select. Active shows gold, checked Selected and Unlocked. A successful new unlock briefly shows Just unlocked! before settling. Cancel stale confirmations on subsequent selection, player change or departure.
- **Footer** — Back to the current player on both targets, ownership copy on phone and the separate Back to Family HQ action on board.

Keep the existing single scrolling container. Size previews responsively, preserve touch targets and expose item name, ownership, selected state and action to accessibility. Handle long permitted names without obscuring controls. Reuse production art without embedding mockup screenshots.

**Acceptance** — Render the approved states using a real saved inventory, including a previously unlocked inactive item. Verify tab switching, scrolling, confirmation expiry and live thumbnails.

**Fast gate** — Android gate and connected Store presentation tests. Validate in V1.

### S7 — Player navigation and end-to-end integration — essential

Split player selection from beginning play. Add Hub and Store to the session screen model.

| Existing path | Result |
|---|---|
| Recent player, picture picker without a change, successful picture save for play, all permitted Play as actions | Load the authorized player and open Hub. |
| Picture Edit save or cancel | Preserve the existing return to player selection. |
| Open Store | Store, initially Backgrounds. |
| Store arrow, Back to player, phone system Back from Store | Hub with refreshed selections. |
| Hub Play | Recompute `highestStart`. Open Levels above 1, otherwise begin level 1. |
| Level choice | Preserve reached-level recording and carried total. |
| Phone Back from Levels | Hub. Explicit Switch player still returns to Names. |
| Play again | Preserve the existing replay and earned-level choice without an extra hub visit. |
| Switch player or phone Back from Hub | Clear active selection and return to Who's playing? |

Keep Settings and guide overlay behavior, score-save completion, F2 access checks and retry paths. No gameplay clock or warm pop stream begins while browsing. Preserve board hardware Back, explicit HQ exit and three-minute idle exit on both new screens.

Update every connected test entry path in this slice. Release the hub and Store together.

**Acceptance** — Complete all eight approved states on both targets. Earn 61 through two clears and one pop, restart, enter through recents, choose level 2 and verify a carried total of 30. Exercise board exit from each new page.

**Fast gate** — Android gate, `androidStaging`, connected gate and root gate. Validate in V1–V3.

## Tests

| Location | Coverage |
|---|---|
| `J/store/StoreCatalogTest.kt`, `PlayerInventoryTest.kt` **new** | Unique permanent IDs, complete 10/4/4 catalog, free price defaults, default ownership, one-tap equipment, independent categories, duplicate taps, unknown IDs and invalid selections. |
| `J/store/InventoryStoreTest.kt` **new**, `J/settings/BackgroundSettingTest.kt` | Serialization, reopening, import of all six legacy names, absent and invalid values, repeated migration, canonical names, scope isolation and failed writes. |
| `J/store/StoreSessionTest.kt` **new** | Delayed reads and saves across player switches, membership changes, hidden names and stale retries. Offline local operations and successive selections. |
| `J/play/{SkyTest,SlingArtTest,SoundCuesTest}.kt` | Landscape coverage, common release calculations and silent hub/Store transitions. Retain `RunEngineTest`, `PopMixerTest` and `GameMusicTest`. |
| `J/settings/SettingsRouteTest.kt` | Hub and Store navigation under Settings, guide and board Back. Preserve pause timing assertions. |
| `I/store/StoreFlowTest.kt` **new** | Actual unlock, equipment, confirmation, selection, restart, player isolation and in-place legacy preference recovery. |
| `I/play/CosmeticShotTest.kt` **new** | Real touch-driven shots with each alternative, including misses, partial hits and clears. Compare identical frame sequences to default artwork. |
| `I/play/ShotDriver.kt`, `I/players/LevelPickerTest.kt` | Wait for the loaded hub, freeze Compose time immediately before Play, wait for Android draw before tapping. Update the recent-player relaunch path. |
| `I/session/PerfectRunTest.kt`, `I/scores/ScoreUploadTest.kt` | Retain their shared driver and existing actual score, duration, persistence and acknowledgement assertions. |
| `scripts/android/perfect-tests.ps1` | Update the hardcoded runner success count, XML count, completion count and expected class/method inventory together. Require every existing and added case exactly once in direct and connected modes. |

Use distinct player names in connected cases to avoid earned-level contamination. Exercise actual UI saves and earned scores. Do not seed mockup inventories or manufacture score rows.

## Verification

Run the root gate from Windows with Node 22.22.1 and the populated npm cache, in order.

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

Plain `npm run deploy` is the documented dry run. No live deployment or migration is part of this feature.

**No local Gradle.** Use `anu_sync` and `anu_run` with JDK 21 and SDK 36 for `fastCheck`, `androidDebug` and, after F2, `androidStaging` from `anu.commands.json`.

From a dedicated, quiet checkout under `G:\star-sling-ci` on ANU, run the expanded API 36 headless suite.

```powershell
powershell -NoProfile -ExecutionPolicy Bypass -File .\scripts\android\perfect-tests.ps1 -Direct
```

Inspect the fresh runner log and connected XML. Verify all expected methods executed without failures or skips. Exercise both phone and board launch modes, rotation, long names, offline restart, Settings, Pause, guide, scores, switching and membership changes.

## Validation

Independent `validator` following `agents/validator.md` owns all measurements. Record baseline evidence on the applicable pre-change SHA before developer dispatch. Repeat integration comparisons against accepted F2 before release. Retain SHAs, device configuration, captures, logs and verdicts. Production family data stays private.

### V1 — Approved appearance and interaction, S2, S3, S6, S7

- **Claim:** The approved hub and Store work on phone and board, with one-tap unlock and immediately visible equipment.
- **Metric:** Matching approved states, taps to unlock and equip, misplaced controls, clipped labels and navigation failures.
- **Method:** On headless ANU API 36 devices capture 824×1830 phone and 1080×1920 portrait board with the board-mode extra. Follow `docs/mockups/store/index.html` through entry, locked, unlocked, selected, launchers, balloons, return and play. Use an actual player who has previously unlocked Tide Gates, then unlock Beacon Bay, Sunstrike and Starburst. Compare against the corresponding PNGs. Also exercise F2's 960×540 landscape target, long names and board exit.
- **Runs:** One deterministic walkthrough per SHA and target. Record missing pre-change screens as absent.
- **Target:** All 16 approved portrait states accounted for, one tap per unlock and equip, three correct returned selections, zero unreachable actions or incorrect player displays.
- **Baseline:** pending.

### V2 — Upgrade, ownership and isolation, S4–S7

- **Claim:** Existing background choices and earned progress survive upgrade, and cosmetic ownership remains independent per authorized player.
- **Metric:** Lost or altered records, incorrect equipment, cross-player disclosures and unintended network writes.
- **Method:** Use same-package, same-signature in-place upgrades from `v0.1.12` and accepted F2. Play two names, earn different scores, save a non-default scene and record existing progress and pictures. Upgrade without clearing data. Unlock different items, force-stop, reopen offline and switch repeatedly. On isolated F2 staging exercise Device and Family with matching names, membership loss, hide, unhide and removal. Inspect actual saved records and requests before and after. At personal-account release, repeat recovery on a second installation with explicitly linked profiles.
- **Runs:** One deterministic pass per upgrade and access path.
- **Target:** Zero unrelated changes, missing unlocks, scope leaks, stale UI or cosmetic network writes in this release. Future account recovery restores the linked player's owned IDs without granting them to another profile.
- **Baseline:** pending.

### V3 — Shot, drawing and audio parity, S2, S3, S5, S7

- **Claim:** Cosmetic alternatives preserve shot timing, hit geometry, scoring and audio responsiveness.
- **Metric:** Launch angle, hit and exit frame indices, score, active duration in milliseconds, scenery rebuilds per flight, missed cues and frame-to-output estimate in milliseconds.
- **Method:** Use the frozen-clock `ShotDriver` on matched phone and board viewports. Compare default and every alternative with identical frame schedules and real touches after draw. Include an immediate miss, partial shot, near-tangent hit, full clear, two clears followed by one pop and an earned restart. Inspect aim and late-flight captures for every scene. Use the temporary cache-count probe documented in `docs/plans/star-sling-backgrounds.md` on matched revisions. For audio, use authorized physical test hardware with Sound and Music enabled, matched output route, rate and buffer. Capture warmed full-stack runs using `adb logcat -d -s SlingTiming:I`. Compare frame-to-output estimates using `(trigger - frame + latencyNs) / 1,000,000`, cue counts, pitch order and output path. The headless runner uses `-no-audio` and cannot establish physical audio responsiveness.
- **Runs:** One per deterministic shot case and viewport. Three matched runs per SHA and measured style for numeric timing and drawing metrics.
- **Target:** Identical launch, hit, exit, duration and score traces at matched viewports. No scenery rebuild increase, no exposed edges and at most one additional scenery draw per flight. Thirty ordered pops per clear, no new fallback or cancellation, and median run p95 frame-to-output estimate within 5 ms of baseline. Missing comparable output timestamps leave the audio result inconclusive. Report perceived synchronization separately from the timestamp estimate.
- **Baseline:** pending.

## Docs

- `STRUCTURE.md` — Add `store/`, hub ownership, shared previews, extracted artwork and expanded connected tests.
- `docs/ARCHITECTURE.md` — Describe player selection before play, scoped inventory, migration, account handoff and drawing-only customization.
- `docs/DECISIONS.md` — Record both Mailbox approvals, free pricing, one-tap use and future personal ownership.
- `docs/FEATURES.md`, `README.md` — Replace immediate-play instructions with the hub flow, Store actions, Settings behavior and earned-level rules.
- `docs/GOTCHAS.md` — Document permanent item IDs, one-time legacy import, F2 invalidation, cached rendering and physical audio validation.
- `CLAUDE.md` — Update the connected suite description and retain the ANU-only requirement.

## Open questions / assumptions

- **Background catalog.** The approved four scenes differ from all six shipped scenes. Include all ten, with the approved four first. The additional scrolling preserves the approved opening composition and every existing choice.
- **Legacy ownership.** The old preference records only the last selection. Grant that scene and the defaults on migration. Other shipped alternatives remain free to unlock through Settings or Store.
- **Replay.** Play again retains its existing shortcut. Choosing a player always opens the hub.
- **Accounts.** Release 1 membership establishes scope. Personal ownership transfer and cross-device recovery become executable acceptance checks when release 2 supplies immutable profiles. No account protocol is introduced here.
- **Measurement tolerance.** The 5 ms audio tolerance is a proposed regression gate drawn from the earlier visual plan. It is not an owner-approved increase in latency.
- **Planning evidence.** F2 was mid-merge during inspection, so its final Android signatures require confirmation at integration. Docket read commands returned `DOCKET_NOT_A_REPO`; the checked-in item bodies supplied the owner wording. No files, work-item state, builds or tests were changed or executed as part of this plan.