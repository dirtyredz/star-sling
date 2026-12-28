# Star Sling 0.1.24 cleanup batch

Plan: Astra, trimmed by plan-trimmer. Base `ba4d8f0`. Build only against the Chosen scope; it overrides the text below.

## Chosen scope

| Item | Decision | Why |
|---|---|---|
| S1 to S7 | kept | each closes a ticket |
| S8 | kept; `results/` goes to `gameplay/results/` | lead's call: dk-5e680e78 is newer than dk-d26d284a's "into scores"; no owner question open |
| S1 tests | cut to success plus one failure; one real `build HEAD` on ANU | one `finally` |
| S3/S4 new coverage, `SaveStatusTest` | cut; port existing tests only | moved code, already covered |
| S5 `BoardStorageTest` instrumentation | replaced by a JVM test of a pure "which files retire" function; keep the deletion calls verbatim | runs in every gate |
| S7 `UpdateCache.kt`, new updater tests | cut; cache stays in `ReleaseUpdater.kt` | one caller |
| Signer check | kept, API 29 only | only end-to-end proof of download and install |
| Manual phone/board walk, music check | cut to one in-place upgrade with earned data, one turn, one replay | existing instrumentation suite covers the rest |
| dk-a8d2cf77.1 audio listen | deferred to its own ticket | unconfirmed |
| `perfect-tests.ps1` stale expected method (now `aNameHiddenByAnEarlierReleaseShowsAgain`) | kept: fix that line | it fails today |
| Version 0.1.24 | developer bumps it as the last commit | |

## Owner asks (verbatim)

| # | Owner's words (verbatim, with source) | Slice | Real-data acceptance check | Status |
|---|---|---|---|---|
| 1 | “starting at 3 AM i want you to start getting more work done, we have plenty of backlog to work through” — owner, 2026-12-28 | S1–S8 | Candidate builds pass both ANU gates. Earned scores, pictures, levels and equipment survive an in-place upgrade. | kept |

Package placement is ticket text, not an owner ask: dk-d26d284a ("results into scores", filed by the F2 pre-push review) and dk-5e680e78 ("game/, play/ and results/ under a gameplay parent", filed by the Release 1 topology review) conflict. The lead chose `gameplay/results/`; Skippy confirmed it on 2026-12-28.

## Goal

Prepare the 0.1.24 internal cleanup batch against `ba4d8f0`, preserving gameplay, storage, sharing, audio and update behaviour. All nine items have remaining work. The `sharing/` Layout entry is already present, and the reported last-pop cutoff remains unproven.

## Placement

Android paths below are relative to `src/android/app/src/main/kotlin/com/dirtyredz/starsling/`. JVM and instrumentation tests mirror that root under `test` and `androidTest`.

| Slice | Files and responsibility |
|---|---|
| S1 | `scripts/android/measurement.mjs` owns temporary build lifetime and verified APK retention. |
| S2 | Extract `players/SaveStatus.kt` from `players/ProfileSelection.kt` for presentation. Extract `store/Inventory.kt` from `store/PlayerInventory.kt` for pure equipment rules shared with `players/ProtectedPlayers.kt`. |
| S3 | Extract `scores/Best.kt` from `scores/ScoreStore.kt` for the model, ceiling, recording, sorting and ranking. `scores/ScoreApi.kt` owns submission and acknowledgement values. `scores/ScoreRepository.kt` translates local records. |
| S4 | `scores/ScoreRepository.kt` requires `NameCache`. Keep the existing `scores/BoardNames.kt` implementation. |
| S5 | Extract `session/BoardStorage.kt` from `session/SharingSession.kt` for one scope's database and preferences. `session/PlayerSession.kt` consumes its stores. `scores/ReachedLevels.kt` and `store/PlayerInventory.kt` accept opened preferences. |
| S6 | `StarSlingApp.kt` owns the existing `BackgroundMusic()` call removed from `play/GameAudio.kt`. |
| S7 | Under `settings/`, extract `GitHubRelease.kt` for HTTP and release metadata, `UpdateCache.kt` for temporary APKs, `UpdateFlow.kt` for remembered UI state and actions. Keep `ReleaseUpdater.kt` for verified delivery using `PackageInspector.kt` and `UpdateInstaller.kt`. Reduce `SettingsScreen.kt` to rendering. Adapt `scripts/android/updater-signer-kit.mjs` to the extraction. |
| S8 | Move directly into the final package paths described below. Update declarations, imports, mirrored tests, path-sensitive tooling and `STRUCTURE.md` together. |

## Sequence

1. **essential — S1, dk-863528a1.** Allocate the unique temporary directory outside preparation. Wrap archive creation, extraction, build, verification and retention in one `try/finally`. Move only the verified APK to a unique sibling path in `.tmp`, print that surviving path, then remove the owned temporary tree on every exit. Preserve existing origin, host, install and freeze guards.

2. **essential — S2, dk-7d4aa9a9.** Move both save-message helpers unchanged within `players`, preserving all five screen callers. Give `Inventory.equip` the price, ownership and slot rules. Have `PlayerInventory.use` and `Progress.equip` share them. Preserve local no-write reselection, previous ownership, legacy background preference values and personal IDs. Update only the selected personal slot so unrelated null or unknown values survive.

3. **essential — S3, dk-ad255168.** Move score rules unchanged within `scores`. Replace `Best` in `ScoreApi.submit` and `WorkerScores` with a submission containing player, score, duration and start level, returning a player/score acknowledgement. Preserve timing version 6, request fields and roster semantics. Repository checks acknowledgement identity and maximum before merging against current local state. Update both test transports.

4. **essential — S4, dk-ab3a5d8e.** Require names in every repository construction. Production `SharingSession` already supplies them. Delete nullable branches and `snapshot` filtering. Keep empty-response verification fail-closed and preserve the session's membership callback. Retain absent maxima and pending edits until explicit removal or 410. Replace test-only deletion and pruning expectations with production semantics.

5. **essential — S5, dk-47af3427.** Pair one storage owner with each `BoardScope`. Open the shared `ScoreStore`, name and picture stores, levels and inventory there. Keep `Installation` routing and `BoardScope` request/save guards unchanged. Preserve refresh draining, write locking and non-cancellable transition order. After saving the next installation, close the old database. Delete only when the previous board was active, membership changed and the old database was not `scores.db`. Clear only that suffix's primary, levels and backgrounds. `PlayerSession` resolves current storage dynamically while each started run retains its original levels handle.

6. **essential — S6, dk-a8d2cf77.2.** Compose music once beside `rememberGameAudio`, outside screen branches. Leave cue timing, track disposal, pause and resume untouched.

7. **essential — S7, dk-33e0b7f1 and dk-a8d2cf77.3.** Move version comparison, busy state, available release, messages and coroutine handling into the composition-scoped flow. Preserve phone-only presentation, debug exclusion, live `canInstall`, permission-before-download and retry behaviour. Keep raw files internal. Preserve trusted redirects, size limits, exact checksum, installed package identity, strictly increasing version code, singleton pinned signer and Android 9/10 signature fallback. Delete failed or cancelled downloads, retain successful handoffs for Android's read grant and existing 24-hour pruning. Keep the signer kit's historical source lookup and test-only patches working throughout. No new installation framework.

8. **essential — S8, dk-d26d284a and dk-5e680e78.** After the concurrent developer's changes land, rebase and move packages mechanically.
   - `game/` → `gameplay/game/`, `play/` → `gameplay/play/`.
   - `players/{PicturePicker,PlayerPicture,PictureRepository,PictureStore}.kt` → `players/pictures/`. Keep picture art with drawing and preserve permanent IDs and shared names.
   - All S7 updater files → `settings/update/`. Retain the historical inspector path in the signer kit and correct its injected package declaration.
   - Move `results/ResultScreen.kt` once to the approved destination. Update `StarSlingApp` and all callers, including account, session, player, sharing, score and Store imports. Move `ShotDriver.kt` and correct `PauseMenuTest`'s literal source path.

**Parallelism.** S1, S2, S3, S6 and S7 can proceed independently. Serialize S3 → S4 → S5 and S2 → S5. Reserve S8 for last. Avoid edits to `scores/LeaderboardScreen.kt`, `sharing/BoardScreen.kt` and `session/GameViewModel.kt` until S8, then reconcile imports against dk-75f8e4c7 and dk-8a70711f without changing their logic.

## Tests

- **S1.** Extend `scripts/android/measurement.test.mjs` for successful retention, preparation/build/verification failures, repeated revisions and unrelated-file preservation.
- **S2.** Extend `store/PlayerInventoryTest.kt` and `players/ProtectedPlayersTest.kt` for all slots, ownership, reselection and untouched nullable slots. Add `players/SaveStatusTest.kt` for review precedence, pending, saved and never-saved wording.
- **S3–S4.** Rename `scores/ScoreStoreTest.kt` to `BestTest.kt`. Extend `scores/ScoreRepositoryTest.kt` with a stateful in-memory name cache shared across reopen, including discard and confirmation. Cover late acknowledgements, zero versus unscored, empty replies, restored names and terminal responses. In instrumentation `scores/ScoreUploadTest.kt`, pass `BoardNames(store)` and return acknowledged standings across reopen.
- **S5.** Add instrumentation `session/BoardStorageTest.kt` covering real SQLite and preference retirement versus retention, including legacy and under-13 board zero, toggles and unrelated histories. Update `scripts/android/perfect-tests.ps1`'s exact count and expected methods. Its current visibility test name is already stale.
- **S6–S8.** Retain music and cue tests. Extend `settings/ReleaseUpdaterTest.kt` and `PackageInspectorTest.kt` for eligibility, rejection and cleanup. Move tests with production packages and rerun the signer kit against the candidate.

## Verification

Implementer must run the following checks. No builds or tests were executed during planning.

- Root, Node 22.22.1 — `npm ci --offline --ignore-scripts --no-audit --no-fund`, `npm run typecheck`, `npm run lint`, `npm run format:check`, `npm run check:unused`, `npm test`, `npm run migrate:local`, `npx --offline wrangler deploy --dry-run`, `npm run deploy`, `dk check`. Preserve the backend freeze.
- ANU only — `anu_sync`, then `anu_run` for `fastCheck` and `androidDebug` from `anu.commands.json`. **No local Gradle on Valhalla.** Run `node scripts/android/measurement.mjs build HEAD` twice in the dedicated ANU workspace and inspect retained artifacts and cleanup.
- Folkvangr, `-gpu host` — run the instrumentation APK with AndroidJUnitRunner on API 36. Use a preserved same-signer installation with genuinely earned scores, unlocked levels, pictures and equipment. Verify phone and board navigation, replay, storage after restart, music continuity and Settings eligibility. Run `scripts/android/updater-signer-check.ps1 -Source <candidate SHA>` on APIs 28 and 29, confirming historical rejection and successful verified installer launch.
- **optional — dk-a8d2cf77.1.** Listen on an audio-enabled installed build with Sound on and Music off during partial shots through Saving and Results. Track disposal flushes queued audio, but arrow exit precedes completion and the remaining audible duration is unknown. Record the observation separately and leave this point open.

## Validation

The cleanups claim no outcome. The one visible change in the batch (dk-75f8e4c7, with dk-8a70711f) is measured by the independent validator.

- Claim: on a joined wall board, Family scores lists unplayed names below the ranked players, and phone Back on the sharing page still cancels a checked code before leaving.
- Metric: rendered row order (pass/fail); Back sequence (pass/fail).
- Method: same steps on both SHAs on a Folkvangr emulator (API 29, `-gpu host`, networking off), a fixed joined roster from a staging-only offline fake containing both scored and unscored rows.
- Why this covers the change: dk-75f8e4c7 only reorders rows by whether they have a score, so where the scores came from does not affect the ordering (Skippy ruling, 2026-12-28).
- Runs: 1 per SHA.
- Target: before, unplayed names above ranked rows; after, below. Back behaves the same on both.
- Baseline: ba4d8f0 shows Yui, Zed (unplayed) above Ann to Eve (validator, 2026-12-28).
- Result: PASS, independent validator, ba4d8f0 vs 0d3b0ee (later commits are docs only). After: Ann to Eve, then Yui, Zed; Back cancels the checked code, then leaves, on both. Harness: staging-only offline fake, API 29. Screenshots in .tmp/val-0124/shots/.

## Docs

- `STRUCTURE.md` — final package tree, score model, storage owner, equipment, updater and measurement responsibilities. Keep the existing `sharing/` entry.
- `docs/ARCHITECTURE.md` — replace stale `BackgroundSetting` ownership with `PlayerSession` and inventory storage. Describe scope retirement and updater boundaries.
- `docs/GOTCHAS.md` — retained measurement APK location and signer-kit historical source dependency.
- `CLAUDE.md` — synchronize the instrumentation case count if adding the storage test.
- `docs/DECISIONS.md` and `docs/FEATURES.md` — no product change. Record the package ruling only if the owner requests it.

## Open questions / assumptions

- **Owner ruling required for S8 results placement.** Recommend `gameplay/results/` because `ResultScreen` presents a completed run and controls replay. `scores/` remains responsible for ranking and persistence. Until settled, leave that single file in place and proceed with the other moves.
- **Diagnosis: none (dk-a8d2cf77 is scoped to its two structural moves. The audible symptom has no confirmed reproduction).** No audio fix or bug closure is authorized by this plan.
- Keep the updater's existing concrete collaborators and composition lifetime. The tradeoff is less isolated flow testing in exchange for a small change with the existing signer verification intact.
- Assume release versioning and publication remain with the release owner. The current tree is `0.1.23`, version code `24`. No schema, backend, vendor, signing identity or release workflow changes are planned.