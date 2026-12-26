## Chosen scope

Lead, 2026-12-25, after plan-trimmer. This section overrides everything below it. Skippy confirmed the product reading (no per-level changes, sunset default, others free, saved per player on the device): answer fc35aa4b.

One build, three changes. Android paths as under Placement.

- Keep: scroll. An offset read inside Sky's existing `graphicsLayer` block, a small pure function in `play/Sky.kt`, reset at each aim, about 10% of height, landscape bottoms extended so no seam shows. Cached drawing stays dependent only on scene and size.
- Keep: chooser. Per-player device preference following `scores/ReachedLevels.kt` (key `player.key`, value `Scene.name`, default SunsetClouds); six clipped thumbnails in Settings (`settings/BackgroundPicker.kt`), selected one marked, the five others carry a short "free for now" line (future purchasables); section hidden with no player; `sceneForLevel` removed; menus stay on sunset.
- Keep: moon. Move the crescent and its pivot in `LevelScenery.kt` up about 70-90 design units, clear of the skyline and the board score panel. Diagnosis: none (fixed art constants, LevelScenery.kt:134,140).
- Keep: tests. SkyTest offset checks (zero at aim, rises, bounded) replace the cycle test; one preference test. Gate: ANU `fastCheck` and `androidDebug`; no local Gradle.
- Keep: docs FEATURES, DECISIONS (replaces dk-b1803cba), and any README/STRUCTURE line made false.
- Cut: mockups and the S3 diagnosis (asks are clear); SkyMotion, Scene and UpdatePanel extractions; separate storage keys; LevelPickerTest extension; no-player text; pop-latency/AudioTrack/75 ms evidence (no audio or shot code changes).
- Deferred: purchasing itself (noted on dk-f8ab900f).

## Validation

Replaces the original validation section below. Independent `validator`, compare mode, before = the pre-change main SHA, after = the build branch HEAD, on the ANU emulator at phone (824x1830, 320 dpi) and board (1080x1920, 160 dpi) sizes, fixture builds.

- Claim: scenery rises during flight, the chosen scene persists per player across levels and restarts, the moon is clear of the city, with no frame cost regression and no score loss.
- Metric: p95 frame duration (gfxinfo) for one matched flight set per size, before and after (repeat once if worse); mid-flight captures of each scene at phone size and one at board size; moon captures before and after; selection check with two players across a restart; scores unchanged by switching backgrounds and by an in-place upgrade.
- Target: visible upward travel without seams; correct independent selection, sunset default, no cycling; clear sky under the moon; p95 not worse beyond run noise; zero missing or changed records.
- Baseline: pending (measured in the compare run).

**Amendment, 2026-12-26 (performance leg only; Skippy, answer c7c85aa6).** The p95 frame-time metric and target above are replaced. Reason: headless emulator frame timing cannot tell the difference (100-250 ms run-to-run noise against a 27 ms delta), and the change only moves an already cached layer. The other legs and their 2026-12-26 PASS results stand.

- Metric: scenery draw work during arrow flight, counted not timed: executions of Sky's `drawWithCache` build block (cache/bitmap rebuilds) and of its `onDrawBehind` block, per flight.
- Method: in throwaway worktrees of both SHAs only, add the same temporary log line to each of those two blocks in `play/Sky.kt` (never committed); build fixture debug APKs; on one headless emulator, clear logcat once aiming has settled, fire a shot, and count the lines from launch until the arrow exits (before the next level or result replaces the scene). Also record frames rendered during the same window to show frames were produced. One flight per scene per SHA at phone size (the before SHA's scenes are those its level cycle shows) and one at board size.
- Target: no meaningful increase: after-build rebuilds during flight are not above the before build, and draw executions during flight are not above the before build by more than 1.
- Baseline: pending (measured in the compare run).

**Amendment 2, 2026-12-26 (verdict rule for the draw-work leg only; Skippy, answer 5c282436).** A no-regression target against a zero baseline cannot show an improvement larger than the run spread. For this leg PASS = the Target above is met on every before/after pair, with no improvement-over-spread requirement, and one positive-control run of the same probe, with a Sky rebuild and draw deliberately forced during flight, shows a non-zero count.

Follow-up after install, not part of this gate: passive `gfxinfo` over a real game on the wall board, never during family use; a fix release if worse.

Installed confirmation on phone and board happens at release (never uninstall or clear data).

## Owner asks (verbatim)

All three rows are kept; the product reading is confirmed (fc35aa4b).

| # | Owner's words (verbatim, with source) | Slice | Real-data acceptance check | Status |
|---|---|---|---|---|
| 1 | "as the arrow is flying up the background should be going up as well on all levels." (Owner, 2026-12-25, Mailbox answer on the v0.1.11 phone install, dk-e291afa5) | S1 | Record actual launches on phone and board. Track visible scenery moving upward throughout misses, partial shots and clears across all six scenes and successive levels. | kept |
| 2 | "on level 6 the moon is too close to the city." (Owner, 2026-12-25, Mailbox answer on the v0.1.11 phone install, dk-df3b3882) | S3 | Capture actual Midnight City gameplay on phone and board. Verify clear sky between the crescent and skyline during aim and flight. | kept |
| 3 | "there appears to only be 6 backgrounds, instead of repeating reserve these other backgrounds and purchasable background you can change, for now make a setting that allows a player to choose the background keep the first background default" (Owner, 2026-12-25, Mailbox answer on the v0.1.11 phone install, dk-f8ab900f) | S2 | With two existing players, select different scenes, restart, play consecutive and directly selected earned levels. Verify independent choices, sunset for an unset name, all six available and existing family scores intact. | kept |

## Goal

Make the gameplay background rise with each flying arrow, let each player keep a preferred scene across levels, and give Midnight City’s moon clear separation from its skyline. Preserve shot timing, frame cost, audio responsiveness and all existing scores.

Diagnosis: none (S1 and S2 are feature requests).

Diagnosis: missing for S3. Challenge: missing for S3. Obtain both reports and advance S3 only on an evidenced UPHELD verdict.

## Placement

Android paths are relative to `src/android/app/src/main/kotlin/com/dirtyredz/starsling/`. Tests mirror that package under the indicated source set.

| File | Responsibility |
|---|---|
| `play/Sky.kt` | Retain cached scenery drawing. Apply gameplay translation outside its geometry cache, with a fixed viewport clip. Keep the existing static menu caller compatible. |
| `play/SkyMotion.kt` **new** | Pure flight-time-to-offset calculation and maximum travel shared with scenery coverage. |
| `play/LevelScenery.kt` | Extend foreground coverage below the viewport, remove `sceneForLevel` in S2, and adjust Midnight City artwork in S3 subject to diagnosis. |
| `play/Scene.kt` **new** | Extract the six scene definitions and palettes from `LevelScenery.kt`. Give each a permanent storage key and readable label. |
| `play/PlayScreen.kt` | Supply the existing flight clock and selected scene to Sky. Preserve the frame, audio and launch loops. |
| `settings/BackgroundSetting.kt` **new** | Private device preferences keyed by `PlayerName.key`, with stable scene lookup and sunset fallback. |
| `session/GameViewModel.kt` | Bind the active player to their observable selection and expose a selection action. Delegate persistence to `BackgroundSetting`. |
| `settings/SettingsHost.kt`, `settings/SettingsScreen.kt` | Pass active-player selection and callback into the existing Settings content. |
| `settings/BackgroundPicker.kt` **new** | Accessible six-scene selector with the active player's name, original previews and selected state. |
| `settings/UpdatePanel.kt` **new** | Extract the existing version and updater panel from `SettingsScreen.kt` unchanged, leaving the screen responsible for assembling settings. |
| `test/.../play/SkyTest.kt`, `test/.../settings/BackgroundSettingTest.kt` **new latter** | Motion and selection contracts. |
| `androidTest/.../players/LevelPickerTest.kt` | Extend the existing earned-level and relaunch scenario. |
| `docs/mockups/backgrounds.html` **new** | Astra's phone and board picker, motion keyframes and proposed moon spacing using existing original artwork. |

Keep the existing `LevelScenery.kt` filename to avoid unnecessary churn. Its remaining responsibility is landscape rendering. No changes to `RunEngine`, `PlayfieldGeometry`, `PlayfieldCanvas`, audio, SQLite, Worker, D1 or release tooling.

## Sequence

### S1 — Flight scrolling — essential

**Visual, Astra.** Prepare aim, mid-flight and late-flight mockup frames first. Reuse `docs/mockups/visual-levels.html` and the existing phone and board proportions.

1. Introduce a bounded, monotonically increasing upward displacement from `flightElapsedNanos`. Start at zero, approach 10% of viewport height smoothly, and reset at the next aim. Use elapsed active flight time so movement continues through camera hold and complete misses.
2. Extend each landscape's closed foreground shapes through the maximum travel plus a small overlap. Preserve the original 412×915 viewport mapping, star positions and circular-body scaling. Clip the translated scene to the screen. Avoid exposed edges, repeated skylines and stretched artwork.
3. Have `PlayScreen` supply a deferred read of its existing tick and flight time. Read these only in the translation `graphicsLayer` block. Keep cached drawing dependent solely on scene and viewport. Retain one current scene layer, with no extra animation clock or frame-driven composition.
4. Keep the existing level mapping for this independently shippable slice. `StarSlingApp` continues to show static sunset on menus and covered Settings.

### S2 — Player background preference — essential

**Visual picker, Astra.** Mock up the selected, unselected and no-active-player states before building. Obtain the owner ruling on ending level cycling.

1. Extract `Scene` and add persistent string keys independent of ordinal, label and ordering. Store choices in a dedicated private `backgrounds` preferences file. Unknown or absent values resolve to `SunsetClouds`. Never write a score or create a player to save a choice.
2. Load the choice in `GameViewModel.start(name)` and clear active selection on `switchPlayer()`. Existing recent-name, picture-confirmation, replay and leaderboard callers already converge on `start`. Direct level starts and consecutive clears retain the selection.
3. Extract `UpdatePanel`. Wire `SettingsHost` and `SettingsScreen` to an inline picker using the existing scrolling menu. Show the player's name and six labeled, accessible choices with lightweight original previews. Without an active player, explain how to select one first. Reuse existing scene drawing at preview size.
4. Apply a selection immediately and persist it. Returning from Settings during a shot must preserve the paused engine, angle, elapsed time and progress. Replace `PlayScreen`'s level lookup with the current selection and remove the cycling function and obsolete assertions.
5. Leave menus on sunset. Keep all six choices available, with no prices, locks, billing, entitlement model or server synchronization. Permanent keys preserve future purchase options.

### S3 — Midnight City clearance — essential

**Visual, Astra.** Obtain the diagnosis and challenge before implementation. Capture the existing real scene and prepare a phone and board spacing mockup against it.

1. Establish the failing visual check first. If the upheld diagnosis supports a placement adjustment, move the crescent and its roundness-preserving pivot together in `LevelScenery.kt`. Preserve the approved skyline and other scenes.
2. Check clearance from buildings, stars and HUD at rest and throughout S1 travel. Apply the correction to Midnight City wherever selected, including level 6.

## Tests

- **S1 — `play/SkyTest.kt`.** Exercise zero aim offset, upward movement, bounded travel, pause/resume, camera hold, immediate miss, next-level reset and viewport scaling using the real `RunEngine`. Retain existing cycle tests until S2.
- **S2 — `settings/BackgroundSettingTest.kt`.** Cover all six stable-key round trips, sunset fallback, canonical-name equivalence, independent players and replacement of an existing choice.
- **S2 — `players/LevelPickerTest.kt`.** Extend its current test to choose a scene for the player who earned 61, relaunch, verify the selection and surviving best, then start earned level 2 with total 30. Preserve the runner's three-test contract.
- **S3 — visual reproduction first.** Record the failing baseline at both target sizes and repeat the identical capture after the upheld correction. Avoid a test that merely asserts the new drawing constants.

## Verification

**No local Gradle or emulator on Valhalla.** Implementers use `anu_sync` followed by `anu_run` with `anu.commands.json`, JDK 21 and SDK 36.

- Run `fastCheck` after each slice and `androidDebug` on integration.
- The release handoff records inconclusive perfect-shot validation. Obtain Skippy's clearance before another round. On ANU, from a dedicated checkout, run `powershell -NoProfile -ExecutionPolicy Bypass -File .\scripts\android\perfect-tests.ps1 -Direct`. Require all three cases executed with no failures or skips.
- Run the documented root gate in `CLAUDE.md` in order, including `dk check` before pushing. No live deployment or migration.
- Exercise portrait phone, portrait wall board and landscape, including larger text, pause, rotation, guide return, player switching, board return and idle exit. Keep the phone updater and Sound/Music controls working.
- Preserve signing identity and use in-place upgrades. Never uninstall or clear family-device data. Stop on any missing score or changed saved record.

## Validation

Independent `validator` following `agents/validator.md`. The orchestrator obtains baselines before developer dispatch. Installed v0.1.11 is `c0c052f`. Current HEAD `0296f1e` has identical production Android sources.

Use the existing ANU phone profile (824×1830, 320 dpi) and board profile (1080×1920, 160 dpi, board mode), with actual gameplay and earned levels. Confirm installed-device outcomes through authorized evidence. Respect the release handoff's prohibition on agent phone input and requirement for Skippy's readiness before board input.

### S1 — Motion and timing

- Claim: Scenery rises throughout flight without increasing frame cost or changing shot or pop timing.
- Metric: Landmark displacement in pixels, launch and hit sequence, p95 frame duration in ms, missed-frame percentage, median pop trigger-to-output estimate in ms.
- Method: Record matched warmed full clears, partial hits and immediate misses with Sound and Music enabled. Track the same scenery landmarks from launch through exit. Collect `adb shell dumpsys gfxinfo com.dirtyredz.starsling.debug framestats` and `adb logcat -d -s SlingTiming:I`. Compare matching AudioTrack rates, buffers and modes. Convert valid `latencyNs` to ms and report missing timestamps separately.
- Runs: Three matched runs per SHA per target. One deterministic visual pass across every scene.
- Target: Upward travel, no seams, frozen pause, clean reset, identical shot outcomes and no added launch frame. No increase in median run p95 frame duration, missed-frame percentage or median comparable pop latency. Compare the board separately against the historical 75 ms reference. Missing comparable evidence is inconclusive.
- Baseline: pending

### S2 — Selection and data preservation

- Claim: Each player retains one selected gameplay background across levels and restarts without losing existing scores.
- Metric: Correct scene and selected control, count of missing or unintentionally changed saved records.
- Method: Capture existing family standings, pictures, personal bests and earned levels before an authorized in-place upgrade. Use two existing names to select different scenes. Restart, switch names, start directly at earned levels and clear consecutive levels. Exercise all six choices and an unset preference. Compare saved records before and after selection without completing additional scoring runs between inventory captures.
- Runs: One deterministic pass per SHA per target.
- Target: Correct independent selection, sunset fallback, no cycling, no purchase controls and zero missing or unintentionally changed records.
- Baseline: pending

### S3 — Moon clearance

- Claim: Midnight City’s crescent is visibly separated from its skyline on both layouts.
- Metric: Minimum visible gap between crescent and skyline in pixels, normalized by viewport height.
- Method: Capture actual level 6 on v0.1.11 and Midnight City on the candidate at matching dimensions. Compare aim and late-flight frames against the approved spacing mockup.
- Runs: One deterministic capture sequence per SHA per target.
- Target: Continuous clear sky meeting the approved mockup gap, with no crescent clipping or HUD obstruction.
- Baseline: pending

## Docs

- `README.md`, `docs/FEATURES.md` — Replace the six-level cycle description with player selection, sunset default and flight motion.
- `docs/DECISIONS.md` — Record the confirmed replacement of dk-b1803cba, device-local choices and deferred purchases.
- `docs/ARCHITECTURE.md` — Describe preference ownership, gameplay selection and the static menu background.
- `docs/GOTCHAS.md` — Clarify that only the layer transform observes flight time. Preserve the scene cache and viewport mapping.
- `STRUCTURE.md` — Update the enforced layout bullets for scene definitions, motion, preferences and picker ownership.

## Open questions / assumptions

- **Owner ruling required for S2.** Proceed under the requested planning assumption of one scene on every level, six free choices and per-player device-local storage. Record confirmation before replacing the existing cycling decision.
- Assume only gameplay uses the selected background. Settings before player selection remains informative, with no global preference.
- The proposed 10% travel bound is a visual starting point for Astra's mockup. The historical 75 ms figure is a reference from earlier board evidence, not a measured v0.1.11 baseline.
- S3 awaits the missing diagnosis and challenge reports. A REFUTED verdict returns to diagnosis. UNPROVEN requires the missing evidence.
- Read-only planning only. Docket CLI could not resolve this checkout, so the authoritative item Markdown was read directly. No files, claims, builds or tests were performed.