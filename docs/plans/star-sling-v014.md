## Owner asks (verbatim)

| # | Owner's words (verbatim, with source) | Slice | Real-data acceptance check | Status |
|---|---|---|---|---|
| 1 | "lets make Level 1, 60, each level increaseing by 10 each time, and the score board doesnt contain level it just addes the numbers so if im on level 2 and hit 10 my new score is 40" — Owner, 2026-12-24, dk-583421de | S1–S4 | On the phone, measure successive swings at 60, 70 and 80°/s. Earn 30 then 10. Results and refreshed Family scores show 40 for an improved best, with no leaderboard level. | kept |
| 2 | "you have to get all thirty of the previous level to go to the next, and you always start at level 1" — Owner, 2026-12-24, dk-583421de | S2–S3 | Play a partial shot and see results. Clear 30 and see another playable stack. Miss the next shot and finish with 30. Play again and switch players, confirming both start at level 1 with zero. | kept |
| 3 | "Keep the old scores" — Owner, Mailbox answer, 2026-12-24, dk-583421de | S1–S2, S4 | Record existing family standings before deployment. After an in-place update, refresh and confirm the existing names and bests remain alongside a genuinely earned score above 30. A lower run leaves the old best intact. | kept |

## Chosen scope

Lead's cut of the draft below, 2026-12-24 (dk-583421de). **Where this section and the draft differ, this section wins.** No owner ask is cut or narrowed.

| Item | Decision | Why |
|---|---|---|
| S1 migration 0004, cap 9,999, `?totals=1` with legacy scores projected to at most 30 | kept | Public clients reject a score above 30, which would break their whole standings. |
| Exact per-level timing-5 minimum and its boundary table | cut | Use `durationMs >= floor(score / 30) * 2500`; no evidence of forged scores. |
| Android timing-version column and mixed-version metadata | cut | Every real pending row of 30 or less takes over 2,500 ms, so send timing 5 for all. |
| Legacy tie re-ordering | cut | Clients sort locally. |
| New files `ShotFlight.kt`, `Best.kt`, `WorkerScores.kt`, `scoreTiming.ts` | cut | The existing files are about 65 to 125 lines. |
| S2 and S3 | merged | One Android slice. |
| S4 version, docs, release order | kept | |
| Tests | kept, reduced | Engine cases, legacy vectors, a few timing-5 cases, migration retention, one pending total above 30. |
| Validation and owner acceptance checks | kept | Row checks unchanged. Reaching levels 2 and 3 on a phone needs perfect shots; anything not observed is recorded as outstanding, with engine tests covering 70 and 80 deg/s. |
| Release check matrix | reduced | One run with a pause on phone and board, plus the offline pending best. |

Slices: A = Worker (S1). B = Android (S2 + S3). C = version and docs (S4). One developer builds all three in one worktree.

Baseline: `1bb36a0`, from source: one shot per game, swing fixed at 80 deg/s, no levels, scores capped at 30 on app and Worker. The independent validator measures the compatibility driver on this SHA.

## Goal

Ship Star Sling **v0.1.4 (code 5)** with one piercing shot per level, a fresh 30-balloon stack after every perfect shot, and a cumulative score saved when the first incomplete shot exits the screen. Preserve the existing shared leaderboard and public client compatibility.

Diagnosis: none (new gameplay feature with an explicit owner ruling on score retention).

## Placement

Android paths below are relative to `src/android/app/src/main/kotlin/com/dirtyredz/starsling/`.

| File | Responsibility and change |
|---|---|
| `game/Difficulty.kt` | Keep the 30-balloon geometry and sweep limits. Replace constant speed with the level-dependent speed rule. |
| `game/ShotFlight.kt` **new** | Extract the existing locked ray, intersections, tip movement, camera hold, pop count and exit acceleration from `RunEngine`. Own one launch's transient state. |
| `game/RunEngine.kt` | Own level progression, cumulative score, active clock, current aim and shot lifecycle. Retain the drawing-facing properties that `PlayfieldGeometry` and `PlayfieldCanvas` consume. |
| `play/PlayScreen.kt` | Display level, current stack progress and total. Capture the displayed angle together with its level so a previous shot cannot launch the new one. |
| `results/ResultScreen.kt` | Present the completed run total. Remove the single-shot perfect test and out-of-30 wording. |
| `scores/Best.kt` **new** | Extract `Best`, maximum recording, standings and rank from `ScoreStore.kt`. Keep the duration and timing version belonging to each pending maximum together. |
| `scores/ScoreStore.kt` | SQLite schema 4, migration and persistence of larger scores and pending timing versions. |
| `scores/WorkerScores.kt` **new** | Extract the HTTP transport from `scores/ScoreApi.kt`. Own the new score-response capability and submission version serialization. Leave registration and authorization abstractions in `ScoreApi.kt`. |
| `src/android/app/version.properties` | Single version source for Gradle, Settings, release CI and provenance. |

| Repository path | Responsibility and change |
|---|---|
| `src/worker/scoreTiming.ts` **new** | Extract existing timing minima and version-specific score/duration validation from `scores.ts`. Add the multi-shot minimum. |
| `src/worker/scores.ts` | Retain input parsing, name validation, D1 maximum upsert and standings. Apply the requested response format to reads and acknowledgements. |
| `src/worker/index.ts` | Recognize the new client's score-response capability on the existing authenticated route and pass it to the score handlers. |
| `db/migrations/0004_level_scores.sql` **new** | Widen `shot_scores` in place through a replacement table and data copy. Preserve the existing table name and keys. |
| `tests/worker/contract.test.ts` | Migration, timing, mixed-client and API regression coverage. |
| `src/android/app/src/test/kotlin/com/dirtyredz/starsling/{game/RunEngineTest,scores/ScoreStoreTest,scores/ScoreRepositoryTest}.kt` | Engine, maximum retention and sync regression coverage in the existing mirrored test packages. |

Keep `GameViewModel`, `ScoreRepository`, `LeaderboardScreen`, `PlayfieldGeometry` and `PlayfieldCanvas` unchanged where their existing contracts suffice. The leaderboard already renders numeric scores. The ViewModel already creates a fresh engine on every start and saves only on `Finished`.

## Sequence

### S1 — essential — Widen the existing board and accept multi-shot runs

1. Add migration 0004. Preserve every `canonical`, `name` and `score` from `shot_scores`, including zeroes. Retain integer and name constraints, raising the upper score bound to **9,999**. Leave migrations 0001–0003, the retired `scores` table, devices and moderation commands untouched.
2. Extract timing validation. Preserve the unversioned v0.1.1, timing 3 and timing 4 contracts exactly, including their 30-point caps and distinct miss minima. Accept timing 5 with the existing four-field POST shape.
3. For timing 5, decompose the total into complete groups of 30 and a final remainder. For each complete group, use the current geometry's earliest tangent swing and shortest cruise to balloon 30 at that level's speed. Apply the same calculation to a positive remainder at the next speed. A zero remainder contributes zero additional time because the terminal shot can miss immediately.
4. Sum fractional milliseconds and floor once at the end, matching Android's cumulative clock. Exclude viewport-dependent exit flight from the lower bound. Reject invalid scores and durations before iterating.
5. Add `?totals=1` on the new client's GET and POST requests. Return true maxima for that capability. For existing clients, project returned scores to at most 30 on **both** standings and acknowledgements, ordering projected ties canonically. Always compare and store the true maximum.

All three public APKs reject a `Best` above 30 during parsing. The compatibility projection keeps their sync working. Its tradeoff is that older installations see perfect-shot ties where newer installations can distinguish larger totals. There remains one authoritative board.

**Fast gate:** Worker contract tests, typecheck, lint, formatting, unused checks, local migration and dry deployment from Verification.

### S2 — essential — Preserve Android scores across the update

1. Extract the score model and transport. Widen the local score range and remove its dependency on `Difficulty.count`.
2. Upgrade schema 3 to 4 transactionally by rebuilding `shot_bests`. Preserve canonical keys, spelling, row order, recent flags, pending flags, durations and `remembered`. Add a timing-version column. Fresh installs create schema 4 directly.
3. Assign existing pending rows timing 4, the previous upload contract that also covers older pending shots. Preserve schema 1/2 and JSON upgrades as remembered-name-only migrations.
4. Every newly earned maximum, including a first zero, records timing 5 and its actual duration together. An equal or lower run preserves the previous maximum's upload metadata. Remote-only rows need no timing metadata.
5. Have `WorkerScores` send the saved version and request full totals on both score methods, including when submitting a migrated timing-4 row. Keep `/v1/devices` unchanged.

The existing repository's maximum merge, retry and acknowledgement rules remain sufficient.

**Fast gate:** ANU `fastCheck`, including score storage and repository tests.

### S3 — essential — Implement levels and cumulative scoring

1. Extract flight calculations while retaining existing geometry, acceleration, camera hold and full-arrow exit behaviour.
2. Start every engine at level 1, zero total, angle −32°. Swing speed is `60 + 10 × (level − 1)` degrees per second. Maintain a level-local aim origin alongside the run-wide active clock.
3. Derive the visible total from completed levels and current-shot pops. After the arrow fully clears the screen, advance on exactly 30 hits. Reset flight, pop effects, angle and aim origin for the fresh stack. Preserve the viewport and cumulative duration. Otherwise enter `Finished` with all earned pops included.
4. Keep pause, rotation and resumed-frame accounting intact. Accept a tap only against an aim frame drawn for the current level. Never carry the preceding perfect angle into the next launch.
5. Update `PlayScreen` to show level, stack progress and running total without obscuring the phone or board playfield. Replace the one-shot instruction. Update results to show total balloons popped, best and rank. A 30-plus-zero run is a completed game.
6. Retain `GameViewModel.start()` for typed names, recent players, Play again and leaderboard Play as. `finish()` remains the sole normal save boundary. No intermediate results, uploads, level picker or checkpoint.

**Fast gate:** ANU `fastCheck`, including updated engine tests and the S2 score tests.

### S4 — essential — Version, document and release

Set `versionName=0.1.4` and `versionCode=5`. Update the living docs below. Run the complete gates, obtain independent compatibility results and follow the release order in Verification.

**Fast gate:** Complete Worker gate, ANU `fastCheck` and `dk check`.

## Tests

| Location | Coverage |
|---|---|
| `tests/worker/contract.test.ts` | Apply 0004 after inserting existing shot scores into the 0003 schema. Assert exact retention, unchanged retired data, valid widened integer storage, rejection above the new cap and maximum upserts across client versions. |
| Same | Preserve existing legacy timing vectors. Replace the current rejection of version 5 with an unknown version. Reject legacy scores above 30, malformed fields, invalid durations and unsupported versions. |
| Same | Assert timing-5 acceptance at the following independent millisecond boundaries and rejection one millisecond below. Cover zero, partial shots, complete stacks, multiple clears and the upper bound. |
| Same | Submit 40, then a smaller legacy score under the same name. Verify the legacy acknowledgement and GET remain parseable, the totals-capable GET still returns 40, ties sort correctly, and authentication and retired-route tests still pass. |
| `game/RunEngineTest.kt` | Replace hardcoded 80°/s and perfect-shot-finishes assumptions. Check 60/70/80°/s, fresh aim phase, 29 ending, 30 advancing, 30+0, 30+10, 30+30+10, repeated taps, stale displayed angles, pause across levels and duration accumulation. |
| Same | Retain both-edge collision, gap, skipped-frame, camera and viewport coverage. Use shot-local indices for geometry assertions after a clear. Verify the arrow exits before either transition. |
| `scores/ScoreStoreTest.kt` | Larger totals, ranking, ties, migrated timing-4 maximum retained on a lower run, and replacement by a timing-5 improvement with the corresponding duration. |
| `scores/ScoreRepositoryTest.kt` | Offline restart, pending maximum above 30, mixed timing versions, delayed acknowledgements, remote higher totals and refresh without duplication. |

Timing-5 reference values, flooring only the aggregate:

| Total | Minimum duration (ms) |
|---:|---:|
| 0 | 0 |
| 1 | 490 |
| 10 | 1,406 |
| 29 | 2,959 |
| 30 | 3,034 |
| 31 | 3,470 |
| 40 | 4,369 |
| 60 | 5,994 |
| 70 | 7,275 |
| 9,999 | 849,799 |

The existing Android JVM tests use in-memory score collections. Verify the actual SQLite upgrade on an installed device without introducing a new test framework.

## Verification

**Worker and repository gate.** From the Windows repository root with Node 22.22.1 and populated npm cache, run in order:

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

Plain `npm run deploy` is a dry run.

**Android gate.** Use `anu_sync` followed by `anu_run` for `fastCheck` from `anu.commands.json`, fixture mode, JDK 21 and SDK 36. **No local Gradle on Valhalla.** No windowed tests there.

**Release order**

1. Record the independent baseline before implementation. Complete the gates and independent Worker compatibility check against the reviewed candidate.
2. Capture existing shared standings. With Skippy's deployment approval, run `npm run deploy -- --live` through the approved credential path. It applies remote migrations before deploying the Worker.
3. Verify anonymous GET still returns 401, authenticated existing installations refresh successfully, and old scores remain. Stop release progression on a failed migration or compatibility check.
4. Tag the reviewed main commit `v0.1.4`. Wait for the ANU `android-release.yml` workflow to succeed and stage the connected unsigned APK, provenance and draft.
5. With Skippy's signing approval, invoke `sign_android_release_profile` using profile `star-sling`, tag `v0.1.4` and the successful workflow run ID. The existing publisher signs, verifies and publishes.
6. Update the phone in place through Settings. Verify version 0.1.4 (5). Install the same signed APK on the board during maintenance using `scripts/android/install.ps1` preview followed by `-Live` and verify kiosk recovery.
7. Record the three owner acceptance results before closing dk-583421de. Verify an existing offline pending best survives the upgrade and shares after reconnection. Check portrait, landscape, pause, rotation and board exit during an unfinished run.

## Validation

- **Claim:** A player advances only after a perfect stack, gains 10°/s per level from 60°/s, and shares the completed cumulative best on the existing board.
- **Metric:** Swing speed in degrees per second, advancement and restart pass/fail, exact earned versus displayed and shared scores, and preservation of existing bests.
- **Method:** Independent `validator` following `agents/validator.md`. Before developer dispatch, inspect pre-change SHA `1bb36a0` and observe the installed public gameplay and existing family standings. After installation, use real phone gameplay and frame-timestamped screen recordings. Measure each complete −32° to +32° traversal as 64° divided by elapsed seconds. Observe levels 1–3, a partial first shot, a perfect clear followed by a miss, and a genuine 30-plus-10 run under a name whose previous best is lower. Refresh Family scores independently on the other device and compare against the observed pops and pre-upgrade board. Verify Play again and switching players. Record unavailable physical evidence as outstanding.
- **Runs:** Three complete swing traversals per available level per SHA. One observed sequence per deterministic scoring, restart and retention check. Record absent baseline capabilities explicitly.
- **Target:** Median speeds within 2°/s of 60, 70 and 80 respectively. Exact progression and totals, including 40 for 30+10. Every fresh game begins at level 1. Existing maxima survive, with no leaderboard level field.
- **Baseline:** see Chosen scope.

**Independent compatibility check before deployment.** Run the same local request driver against `1bb36a0` and the candidate using their respective migrations. Confirm valid public v0.1.1–v0.1.3 submissions remain accepted. On the candidate, confirm timing-5 boundaries, preserved migrated scores and readable legacy responses after a larger total exists. Keep synthetic submissions off the live board.

## Docs

| File | Update |
|---|---|
| `README.md` | Replace the single-shot introduction with the progression and cumulative best rules. |
| `docs/FEATURES.md` | Describe level speed, perfect-clear advancement, total scoring, restarts and retained standings. Remove stale fresh-board and pre-public-release wording. |
| `docs/ARCHITECTURE.md` | Document run versus shot state, schema 4, migration 0004, timing 5 and legacy response compatibility. |
| `docs/DECISIONS.md` | Record the owner's superseding level and same-board rulings. Preserve the historical reason for retiring v0.1.0 totals. |
| `docs/GOTCHAS.md` | Document aggregate timing, migrated pending versions, the legacy 30-point parser constraint and Worker-first rollout. |
| `STRUCTURE.md` | No change needed. All additions fit existing layout responsibilities. |

Keep `docs/plans/star-sling-v013.md` historical. Its private `/v1/scores` compatibility requirement was superseded by the public release. That route remains retired.

## Open questions / assumptions

- **Score cap.** Use 9,999 as the new submission ceiling, allowing 333 complete stacks plus nine pops while bounding Worker validation work. The owner specified a higher cap without choosing a number. Keep this separate from advancement and never truncate an earned total.
- **Level transition.** Automatically present the fresh stack after the existing exit animation. No additional confirmation screen or delay.
- **Old scores.** Retain all current `shot_scores` and `shot_bests` records. The retired v0.1.0 board stays isolated.
- **Scope.** No new route, account system, per-shot history, replay protocol, background synchronization, sound, artwork or FCC changes.
- **Docket.** `dk show --json dk-583421de` reported `DOCKET_NOT_A_REPO` despite Git recognizing the worktree. The tracked ticket body confirms the brief. Resolve the Docket environment before claiming implementation work, run `docket guide` before the first item write, and release the claim when finished.
- **Planning status.** Read-only review completed. No files changed, builds run, tests executed or deployment performed.
