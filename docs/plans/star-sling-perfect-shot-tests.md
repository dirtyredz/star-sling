## Chosen scope

Lead, 2026-12-25 (small test-only plan, not trimmed). S1-S3 kept. S4 kept (owner-adjacent: score saving). Amendment: the command must not assume a running emulator. A checked-in ANU script boots the headless AVD under G:\star-sling-ci, runs the tests, and shuts the emulator down, deleting nothing outside that folder.

## Owner asks (verbatim)

| # | Owner's words (verbatim, with source) | Slice | Real-data acceptance check | Status |
|---|---|---|---|---|
| 1 | “Starsling emulator shouldent be playing the game manually it should be loading the game and using preset tests that make it shoot perfect to advance a level type tests” — dk-663e13a6, 2026-12-25 1:48 PM CT via Skippy | S1–S4 | Launch the actual debug app on ANU, earn two consecutive clears through injected taps, finish on a partial stack and verify the saved score across relaunch. | kept |

## Goal

Provide repeatable Android instrumentation tests that play the real app on ANU’s API 36 emulator, covering perfect progression, partial completion, level selection, persistence and upload to a local fake. Leave production code unchanged.

Diagnosis: none (new test infrastructure, no reported defect).

## Placement

Paths relative to `src/android/`. Let `T` denote `app/src/androidTest/kotlin/com/dirtyredz/starsling/`.

| File | Responsibility |
|---|---|
| `gradle/libs.versions.toml` | Pin compatible AndroidX Test runner, JUnit extension and test core. Add Compose UI testing under the existing BOM. |
| `app/build.gradle.kts` | Configure `AndroidJUnitRunner` and instrumentation-only dependencies, including `ui-test-junit4`. |
| `T/play/ShotDriver.kt` | Control Compose frame time, observe aim, synchronize drawing and inject touches. |
| `T/session/PerfectRunTest.kt` | Launch the real activity, choose a player, play the scripted run and verify results and persistence. |
| `T/players/LevelPickerTest.kt` | Isolate current unlock expectations and chosen-level starting totals. |
| `T/scores/ScoreUploadTest.kt` | Exercise the real SQLite cache and repository against an in-memory recording transport. |
| `anu.commands.json` at repo root | Register the fixture instrumentation command and collect connected-test results. |

No production extraction. `GameViewModel` constructs its own engine and repository. Compose’s test clock and `ScoreRepository`’s existing constructor provide the needed boundaries.

## Sequence

1. **S1 — essential.** Wire instrumentation dependencies and register `androidInstrumented` in the existing `android36-jdk21`, `fixtureMode=true` template. Use `:app:connectedDebugAndroidTest`, timeout 600 seconds, and add `src/android/app/build/outputs/androidTest-results/connected` to report paths. Prove offline resolution and an activity-launch smoke test on ANU first.
2. **S2 — essential.** Implement `ShotDriver` and `PerfectRunTest`. Use an empty Compose test rule, check the debug application ID and blank `BuildConfig.SCORE_BASE` before explicitly launching `MainActivity` with `ActivityScenario`. Read the activity’s existing `GameViewModel` on the main thread. Disable automatic clock advancement before play. Advance bounded frames until the requested level is aiming within the target angle, synchronize the Android draw, then inject a center-screen pointer tap. Verify the resulting flight and advance through arrow exit. Never call `fire`, modify engine state or sleep to time a shot.
3. **S3 — essential.** Reopen the app with a fresh activity after a genuinely earned best. Exercise the recent-player picker and level selection. Keep expected available levels in one test-owned expectation so dk-65d7626c changes one place.
4. **S4 — essential.** Reopen `ScoreStore` after a completed scripted run and pass it to a test-owned `ScoreRepository` using `DeviceScores`, a recording `ScoreTransport` and an in-memory token store. Exercise refresh, acknowledgement and retry suppression. The tradeoff is that this covers the upload decision and submitted data through the transport boundary, excluding HTTP serialization and automatic network scheduling.

## Tests

- **`PerfectRunTest`** — Enter a fresh valid name, accept the default picture and tap “Let's play”. Clear levels 1 and 2 with drawn angles within ±0.5°. Assert 30 then 60 total, reset progress and the next aiming level after each exit. On level 3 target 7–8° for exactly one pop. Assert “Game complete!”, score and best 61, with no fourth level.
- **`LevelPickerTest`** — Obtain best 61 through the shared scripted run. Close and relaunch the activity, select the recent name and assert the visible clickable level set is exactly `{1, 2, 3}`. Select 2 and verify level 2, total 30 and `0/30`. Keep the expected set independent of `Difficulty.highestStart`.
- **`ScoreUploadTest`** — Use its own completed run. Read the committed pending, recent row with score 61, start level 1 and recorded duration of at least 5,000 ms. Assert exactly one submission with matching saved fields, successful acknowledgement, persisted pending clearance and no repeat submission on a second refresh.

Use independent player names and fresh fixture data per suite execution. Bound every wait and report the last level, stage, angle, pops and total on failure. Share the earned-run setup through the test driver. No test ordering dependency.

## Verification

- **No local Gradle or emulator on Valhalla.** Use `anu_sync`, then `anu_run` for `fastCheck`, `androidDebug` and `androidInstrumented` on ANU, with JDK 21 and SDK 36.
- Preflight the exact instrumentation dependency graph offline, including transitive AARs, JARs and metadata. ANU cache availability is unverified. Populate missing artifacts through the approved ANU cache preparation workflow and repeat offline resolution.
- Use one dedicated, fully booted API 36 AVD, headless with `-no-window -no-snapshot`. Confirm the intended emulator is the sole connected target. Earlier validation AVD disks were deleted, so provision one if needed.
- Confirm the connected XML contains all three executed tests and zero failures or skips. Run `dk check` before pushing.

## Validation

### Validator command for a candidate commit

Check the ANU project job list for queued or running work. Stage a clean export of the chosen commit under `G:\star-sling-ci\perfect-663e13a6\<sha>` on ANU. Export with `git archive <sha> src/android scripts/android/perfect-tests.ps1 anu.commands.json` from the source checkout, then transfer and extract the archive in that directory. The parent directory holds the prepared read-only Gradle cache. Substitute the exported commit ID for `<sha>` in this single ANU PowerShell command.

```powershell
& { $env:GRADLE_RO_DEP_CACHE = 'G:\star-sling-ci\perfect-663e13a6\test-cache'; powershell -NoProfile -ExecutionPolicy Bypass -File 'G:\star-sling-ci\perfect-663e13a6\<sha>\scripts\android\perfect-tests.ps1' -Direct }
```

Run once per measurement. Each invocation builds both fixture APKs offline, boots a fresh headless API 36 AVD, installs the APKs and runs AndroidJUnitRunner via adb. Keep the printed job ID, suite time, raw `<job>.log` and XML under `src/android/app/build/outputs/androidTest-results/connected/<job>/`. Direct mode derives the XML from runner statuses. It avoids the Gradle Unified Test Platform plugins missing from ANU's offline cache. With those plugins cached, omit `-Direct` to use `:app:connectedDebugAndroidTest`.

- **Claim:** A validator can reproduce perfect progression and score checks without manually playing the game.
- **Metric:** Consecutive successful suite executions and elapsed wall-clock seconds.
- **Method:** Independent `validator` following `agents/validator.md`. Sync the candidate SHA to ANU, prepare the dedicated headless API 36 emulator, reset only its debug fixture data between executions and invoke `androidInstrumented` three times. Confirm fresh XML, actual execution, identical progression and score 61, picker assertions and local transport acknowledgements. Retain job IDs, timings and reports.
- **Runs:** Three consecutive executions on the candidate SHA.
- **Target:** 3/3 passes, zero skips or manual gameplay, under 600 seconds per execution. Record aggregate time as well.
- **Baseline:** c0c052f54b08197a21a0e70f5b7e49c12935e5ad, suite absent, 0 runs (validator compare, 2026-12-25; after a0a396b PASS 3/3, median 282.6 s).

## Docs

- `CLAUDE.md` — Document the ANU instrumentation command, emulator prerequisite and validator invocation.
- `STRUCTURE.md` — Add the mirrored Android instrumentation source set and test-driver ownership.
- `docs/GOTCHAS.md` — Record offline dependency preparation, frozen-clock draw synchronization, dedicated emulator isolation and the local upload boundary.

## Open questions / assumptions

- The ten-minute limit applies to each suite execution on a booted emulator with prepared dependencies.
- dk-65d7626c landed in v0.1.11: the picker offers every reached level, 1 to best / 30 + 1.
- The PowerShell wrapper provisions and removes the emulator. The Gradle template alone requires a running emulator.
- No build, emulator execution or cache verification was performed during planning.
