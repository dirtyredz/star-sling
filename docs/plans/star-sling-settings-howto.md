## Owner asks (verbatim)

| # | Owner's words (verbatim, with source) | Slice | Real-data acceptance check | Status |
|---|---|---|---|---|
| 1 | “new issue, on the game complete page, there is no way to access the settings page, propose a new way of accessing settings from any page.” — Mailbox answer, 2026-12-25 | A — Settings access | Finish a real run on phone and wall board. Open Settings directly from Game complete, return to the same result, then repeat from every page and during a run. | kept |
| 2 | “settings should include a how to play with actual ingame screenshots” — Mailbox answer, 2026-12-25 | B — How to play | Open the installed guide offline on both devices. Compare each illustration with the corresponding live game screen and play a run following its instructions. | kept |

### Owner decision — where Settings belongs

**Recommend A.** Put a small Settings button in the upper-right corner of every menu, including Game complete. During a run, use the existing Pause button and put Settings inside the pause menu.

The aim is for someone picking up the game for the first time to find Settings immediately after playing, without losing a shot trying to open it.

**A. Settings on menus, Settings inside Pause during play**

```text
PHONE                     WALL BOARD
             [Settings]   [Back to Family HQ]     [Settings]
     Game complete!                  Game complete!
          42                               42
     [Play again]                     [Play again]

DURING PLAY               DURING PLAY
  Level   o    Best       [Back to Family HQ]
          o    [II]         Level     o           Best [II]
          Y                           Y

       Paused                         Paused
      [Resume]                       [Resume]
     [Settings]                     [Settings]
   [Switch player]                [Switch player]
```

One tap from Game complete and other menus, two during play. Keeps the shooting area exactly as it is. The extra tap during play is the tradeoff.

**B. A permanent gear on every screen**

```text
PHONE                     WALL BOARD
                [gear]    [Back to Family HQ]        [gear]
     Game complete!                  Game complete!

DURING PLAY               DURING PLAY
  Level   o    Best       [Back to Family HQ]
          o    [II]         Level     o           Best [II]
          o    [gear]                 o                [gear]
          Y                           Y
```

One tap everywhere, with automatic pause on opening. Easier to discover during play, but introduces another place where tapping for a shot opens a menu. Crowds the narrow phone's right-hand controls.

**C. One game menu everywhere**

```text
PHONE                     WALL BOARD
                [Menu]    [Back to Family HQ]        [Menu]
     Game complete!                  Game complete!

DURING PLAY               DURING PLAY
  Level   o    [Menu]       Level     o              [Menu]
          Y                           Y

       Game menu                     Game menu
      [Resume]                      [Resume]
     [Settings]                    [Settings]
    [How to play]                 [How to play]
```

One consistent control replaces Pause during play. It leaves the shooting area alone, but hides Settings behind an extra tap even on Game complete and adds a mostly empty menu elsewhere.

**Comparable games.** [Subway Surfers](https://sybo.helpshift.com/hc/en/5-subway-surfers/faq/131-game-language/?p=all) uses a top-right home-screen gear. [Angry Birds 2](https://roviosupport.helpshift.com/hc/en/10-angry-birds-2/faq/2002-request-delete-my-data/?p=all) places its settings gear in a corner of the main flock screen. [Picture Cross Color](https://appynation.helpshift.com/hc/en/20-picture-cross-color/faq/399-adjusting-game-settings/?l=en&p=ios&s=contact-us) combines pause and settings during play. A borrows the familiar corner placement and pause convention while protecting Star Sling's timing mechanic.

**Decision requested before any build** — A, B or C. The implementation below assumes A. All three retain the wall board's dedicated exit, three-minute idle timeout and phone-only updater.

## Chosen scope

Lead decision after the plan trimmer, 2026-12-25. Owner chose design A. This overrides the sections below.

- Kept: Settings in a shared header on every non-playing screen (board keeps Back to Family HQ), Settings between Resume and Switch player in the pause panel, input isolation, Back precedence, idle handling, paused run unchanged, pause a run that starts while Settings covers it (a save can finish behind it), no install during an unfinished turn.
- Kept: Sound and Music toggles (`AudioChoice.entries`), phone updater, How to play with three steps and six real emulator screenshots (phone and board), guide resources at most 512 KiB, offline.
- Kept: version 0.1.10 (11), JVM tests for the route and pause, ANU builds, one independent validator comparison against v0.1.9 (`7773129`), owner device check.
- Cut: reopening A/B/C, waiting for private boards, mandatory `PausePanel`/`UpdateControls` extraction (extract only if a file would become tangled), alternate-orientation captures, extra doc essays.
- Deferred to slice 2 (it merges this later): private-board screens, sharing warnings and membership handling.

### Guide captures for 0.1.10 (11)

Captured on ANU from the offline debug APK at `cea039b`, using two dedicated headless API 36 AVDs. Enter Nova, choose Fox and play normally. Tap Play again to repeat until the arrow is upright or pops are visible. The phone result is 6 and the board result is 10. The guide selects by launch extra, even after rotation.

| Mode | Source PNGs in G:\star-sling-ci\settings-0110 | Crop (width × height, top) |
| --- | --- | --- |
| Phone, 824 × 1830, 320 dpi | phone-new3, phone-trial0a, phone-result0 | 824 × 1684, 96 |
| BOARD_MODE, 1920 × 1080, 160 dpi | board-aim4, board-trial0a, board-trial0b | 1920 × 1024, 24 (960 high for result to omit the partly visible next button) |

Use serial-targeted ADB screencap and pull, then FFmpeg libwebp quality 82 with proportional scaling to a 960 px long edge. The six WebPs total 140,094 bytes. Recapture when the playfield, HUD or results change.

## Goal

Make Settings reachable from every app page, preserve the player's place when returning, and teach the actual timing and scoring rules through a short offline guide illustrated with genuine phone and board gameplay.

Diagnosis: none (new navigation and instructional features requested against the existing v0.1.8 experience).

## Placement

`A` below means `src/android/app/src/main/kotlin/com/dirtyredz/starsling/`. `T` means the corresponding `src/test/kotlin/com/dirtyredz/starsling/` package under the app.

| File | Responsibility |
|---|---|
| `A/StarSlingApp.kt` | Wire the settings host, existing screen dispatch and board exit together. Extract the non-playing screen container and its HQ control. Keep lifecycle, audio and gameplay routing here. |
| `A/settings/SettingsHost.kt` **new** | Own the full-screen Settings and How to play presentation, shared safe-area menu header, input isolation and return handling. One host for all callers. |
| `A/settings/SettingsRoute.kt` **new** | Small pure state model for Closed, Settings and HowToPlay, including one-level Back transitions. |
| `A/players/NameScreen.kt` | Remove its private Settings flag, Settings branch, associated Back handler and menu button. Retain all player and picker state. |
| `A/play/PlayScreen.kt` | Pass the open-settings callback into the extracted pause panel. Preserve the full-screen launch handler, geometry and frame loop. |
| `A/play/PausePanel.kt` **new** | Extract the existing paused panel, add Settings and support short landscape windows. |
| `A/settings/SettingsScreen.kt` | Present How to play alongside sound, version and existing sharing controls. Extract the updater UI and its coroutine state. |
| `A/settings/UpdateControls.kt` **new** | Own the existing phone-only check, download, permission and installation UI. Retain existing updater and verification classes. |
| `A/settings/HowToPlayScreen.kt` **new** | Own the three illustrated instructions, device-specific resource selection and accessible scrolling layout. |
| `src/android/app/src/main/res/drawable-nodpi/howto_{phone,board}_{aim,flight,result}.webp` **new** | Six optimized captures of the shipped game UI. |
| `docs/plans/star-sling-settings-howto.md` **new** | Owner proposal, approval record and reproducible capture instructions with asset provenance. |

`ResultScreen`, `LevelScreen`, `LeaderboardScreen` and `PicturePicker` inherit the common header. No individual Settings buttons, new navigation dependency, activity, score schema, Worker change or gameplay-rule change.

## Sequence

1. **essential — A, settle design and integration base.** Present the proposal to the owner before building, as recorded in `dk-e0deeb76`. After approval, take the independent baseline on the actual integration SHA. Land the private-board changes first, then branch this work from their merged main. At inspection, s2b contains Worker work, s2c contains the overlapping Android changes, and s2d already reconciles v0.1.8 sound and full-screen play with private boards in `674eb2a`. Use that reconciliation as the reference. Avoid implementing competing root-screen changes on all three branches.

2. **essential — A, extract the presentation boundaries.** Extract `PausePanel` and `UpdateControls` without changing their behavior. Introduce the settings route and host. Keep Settings outside `session.Screen` so entering it cannot retrigger results, replace the run or change score synchronization. Keep the underlying menu composed while covered to preserve text, picker selections, scroll positions and private-board forms. Exclude covered content from pointer, focus and accessibility interaction. Clear text focus on opening.

3. **essential — A, provide menu access.** Move Settings ownership from `NameScreen` to the host. Place a cream, plum-outlined Settings control at the upper end of a fixed safe-area header above the scrolling content. Keep the board's HQ exit at the opposite end. Use a compact original gear with an accessible Settings description where the label cannot fit. Minimum targets are 48 dp on phones and 64 dp on boards. Respect display cutouts and the keyboard without covering the page title or field.

   Cover Names, new/edit picture, Levels, Results, Scores, storage failure and transient loading/saving screens. Include merged private-board Entry, Boards, join, terms, reporting and confirmation views. The header remains accessible while typing. Settings itself gets Back, and the guide gets Back to Settings.

4. **essential — A, protect the run and return path.** Add Settings between Resume and Switch player in the existing pause panel. Retain the current `Ⅱ` hit target and whole-playfield pointer-down behavior. Keep gameplay paused through Settings and the guide. Returning reveals Paused and requires Resume. Preserve the same engine, angle, flight, active duration and score.

   - Phone Android Back closes the guide, then Settings, then delegates to existing page-specific Back behavior. Give the visible layer priority over picker, reporting and board-form handlers.
   - Board Android Back and Back to Family HQ always finish the activity. The visible in-app Back button steps through the guide and Settings. Keep both within the activity so touches, keys and scrolling continue to count as interaction.
   - Allow asynchronous saves and loads to complete. If a covered operation enters Playing, pause it before frames or launch input begin. Closing reveals the current valid screen. A sharing change, lost membership or removed player must never resurrect an obsolete run or form. Preserve s2c's `finish(run)` identity and database-scope checks.
   - Preserve the grown-up check for sharing. Explain that changing sharing can end the current turn before applying that change. Keep installation unavailable during an unfinished turn, with a short explanation. Sound and help remain available.

5. **essential — B, capture real gameplay on ANU.** After A and the private-board UI settle, build the offline debug APK. Reuse s2d's API 36 emulator preparation with fresh, dedicated phone and wall AVDs, one at a time, headless with `-no-window -no-snapshot`. Its `measurement.mjs` installer requires a staging origin, so use serial-targeted ADB for this local-only APK without weakening that guard.

   - Capture portrait phone at 412 × 915 design proportions and landscape wall at 1920 × 1080, with the actual board launch extra. Check the board in portrait as well.
   - Enter an anonymous nickname through the normal UI. Play real shots to obtain an upright aiming view, a visible pop during flight, and a completed run with an earned total. Repeat naturally until each image teaches its intended point.
   - Use Android's [ADB screenshot capture](https://developer.android.com/tools/adb#screencap), saving PNGs on the emulator and pulling them to ANU. Exclude system notifications, real family information, debug overlays and private-board codes. No mockups, redrawn shots, seeded scores or release capture hooks.
   - Crop only irrelevant system chrome and resize proportionally using [cwebp](https://developers.google.com/speed/webp/docs/cwebp). Start around quality 82, maximum 960 px long edge. Commit only the six WebPs. Budget **512 KiB combined compressed APK contribution**. Retain source captures outside the APK for review.
   - Record source SHA, APK version, AVD dimensions, launch mode, actions, crop and encoding settings beside the plan. Recapture affected frames whenever gameplay artwork, HUD, scoring instructions or results layout change. Include a visual comparison in release review.

6. **essential — B, build the guide.** Place How to play near the top of Settings, before parent and update controls. Use three scrollable illustrated sections with the existing violet, cream and plum styling. Use original, direct language suitable for the family.

   | Live image | Heading | Instruction |
   |---|---|---|
   | Aim | **Watch the swing** | Wait until the sling points straight up. Tap the playfield to launch. You get one shot per level. |
   | Flight | **Pop all 30** | The arrow pops every balloon it touches. Clear the whole stack and the next level swings faster. |
   | Result | **Beat your best** | Leave any balloons behind and your turn ends. Every balloon you popped counts, including those on your last shot. |

   Add a short note explaining that completed levels become available as starting points and earlier cleared levels count toward the total. Select captures by board launch mode, independent of rotation. Use proportional image fitting, meaningful image descriptions, readable wrapping and a visible return control. Keep the illustration separate from instructional text. No network dependency, forced tutorial or new sound.

7. **optional — B, additional orientation captures.** Add alternate orientation images only if the installed guide proves difficult to interpret on a rotated device. Reassess the asset budget first.

## Tests

| Location | Coverage |
|---|---|
| `T/settings/SettingsRouteTest.kt` **new** | Open, repeated open, guide navigation, single-step Back, close, board exit precedence and return to paused gameplay. |
| `T/game/RunEngineTest.kt` | Extend existing pause coverage through a long settings visit in Aim and Flight. Assert stable angle, tip, score, duration and correct first resumed frame. |
| `T/play/SoundCuesTest.kt` | Preserve existing results fanfare and gameplay cue tests. Verify pause and return do not generate an additional launch, pop or best cue. |
| `T/board/BoardSessionTest.kt` | Retain existing 180-second deadline and input-reset tests. Verify actual Settings interactions separately on the emulator. |
| `docs/plans/star-sling-settings-howto.md` | Record the repeatable installed-app matrix for navigation, input isolation, capture fidelity, accessibility and merged private-board screens. |

Use the existing JVM test setup. A new instrumentation framework solely for this feature would add disproportionate maintenance. The independent device checks cover Compose behavior that pure tests cannot establish.

## Verification

**No local Gradle. No windowed tests on Valhalla.** The implementer must use `anu_sync`, then `anu_run` with `fastCheck` and `androidDebug` from `anu.commands.json`, checking both job results. Run `androidStaging` once s2d is integrated to exercise configured private-board screens.

The documented Android commands, executed only through ANU, are:

- `.\gradlew.bat fastCheck -PfixtureMode=true --no-daemon`
- `.\gradlew.bat :app:assembleDebug -PfixtureMode=true --no-daemon`

Run `dk check` before pushing. Follow the merged branch's additional gate requirements.

Check on the installed app:

- Narrow 320 dp phone, standard portrait phone, landscape phone, camera-cutout phone, portrait board and landscape board. Test with the keyboard open and enlarged text.
- Game complete → Settings → guide → Settings → Game complete retains the earned score, selected player and replay behavior.
- Pause during aiming and flight. Confirm no launch, no skipped movement, no extra score and no repeated sound on returning. A balloon beside HQ still launches a shot. HQ itself only exits.
- Confirm picture selection, typed name, leaderboard position and private-board forms survive ordinary round trips. Verify a sharing reset returns to valid data.
- Confirm board update controls are absent, phone updater behavior remains intact, sound persists, and the guide renders offline.
- Compare the candidate APK against the same build type and configuration at baseline. Inspect compressed sizes of all six packaged guide resources.

## Validation

Independent `validator` agent only. The orchestrator records the baseline on the approved integration SHA before developer dispatch.

- **Claim:** Players can reach Settings from every page, consult genuine gameplay instructions and return without accidentally firing or losing an active turn.
- **Metric:** Taps to Settings, pages with working access / pages visited, unintended shots, retained state, board exit behavior, matching screenshot count and compressed guide bytes.
- **Method:** On ANU, install baseline and candidate APKs separately on clean API 36 phone and wall AVDs. Launch `com.dirtyredz.starsling.debug/com.dirtyredz.starsling.MainActivity` normally and with `--ez com.dirtyredz.starsling.extra.BOARD_MODE true`. Earn results and level unlocks through actual play. Exercise the navigation matrix above, including paused aim and flight, an open keyboard, and both board orientations. Independently compare the six guide images with fresh gameplay. On a configured staging build, visit the merged private-board flows through normal UI actions. Confirm the three-minute idle exit from Settings and the guide, restarting the timer with a real interaction. Confirm actual return to Family HQ on the installed wall board during device acceptance. Inspect APK ZIP entries independently.
- **Runs:** One per SHA for deterministic navigation, rendering, idle and input checks. Three per SHA for measured tap counts and APK contribution. Record unavailable baseline features explicitly.
- **Target:** Under A, one tap from every non-playing page and Paused, two from active play, 100% reachable pages, zero unintended shots, unchanged valid return state, all six images matching real gameplay, zero board update controls, exit after 180 seconds without input, combined guide resources ≤512 KiB.
- **Baseline:** pending

## Docs

| File | Update |
|---|---|
| `docs/FEATURES.md` | Replace name-screen-only Settings directions with the approved access paths, pause behavior and illustrated guide. |
| `docs/ARCHITECTURE.md` | Document presentation state separate from game state, Back precedence and handling of asynchronous screen changes. |
| `docs/DECISIONS.md` | Record the owner's selected design and its timing-game tradeoff after approval. |
| `docs/GOTCHAS.md` | Preserve full-screen launch geometry, board idle handling and real screenshot refresh requirements. |
| `STRUCTURE.md` | Assign shared settings presentation and guide resources to `settings/`, with the pause panel in `play/`. |
| `docs/plans/star-sling-settings-howto.md` | Retain the approved proposal, capture recipe, provenance, validation results and device checklist. |

## Open questions / assumptions

- **Owner decision pending:** A, B or C. A is the planning assumption. Both requested features remain in scope.
- The six-image budget and three-step guide are proposed implementation choices. A representative phone and board orientation each keep the initial APK contribution small.
- The existing v0.1.8 handoff predates the sound merge. Main already contains sound and the full-screen HUD. The inspected s2d worktree contains the combined Android implementation, although the private-board work remains unmerged.
- This is a read-only proposal. No files were changed, builds run, screenshots produced or validation completed. Docket's CLI reported `DOCKET_NOT_A_REPO` despite Git recognizing the worktree. The checked-in `dk-e0deeb76` body confirms owner review is required before building.
## Score preservation gate (owner, 2026-12-25)

"Its imperative that through these updates my family not lose its scores". v0.1.10 changes no scores.db schema or score write path (diff 7773129..bd8b732). The validator installs it over v0.1.9 with played data and requires every name, best, level and picture unchanged. No reinstall or clear-data step on any family device.

## Validation result (2026-12-25, v0.1.10)

Baseline 7773129, candidate bd8b732: **INCONCLUSIVE**, no failures. Upgrade without score loss measured PASS (phone rows and UI, wall rows; debug builds). Skippy accepted partial results on condition that this check passed.

Check on the real board after install: every family score still there; wall navigation; 180 s idle exit; Back to Family HQ; unclipped last pop; pop lag (`SlingTiming`); music on every screen.
