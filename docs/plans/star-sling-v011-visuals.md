## Owner asks (verbatim)

| # | Owner's words (verbatim, with source) | Slice | Real-data acceptance check | Status |
|---|---|---|---|---|
| 1 | “Statsling feedback, the bigger stats in the background should have a majority at the top and non at the bottom.” — Owner, 2026-12-25 12:29 PM CT, dk-d8996140 | S1 | Capture actual menus and gameplay on phone and portrait board. Compare with `visual-stars.png` After. No large background stars in the bottom third. | kept |
| 2 | “Each level the background should change.” — Same message, dk-b1803cba | S2 | Play through consecutive levels and start directly at earned levels. Compare actual backgrounds against all six approved scenes, including the transition from 6 to 7. | kept |
| 3 | “No names on the face icons just the image, include some cute icons like hearts.” — Same message, dk-eb0adb32 | S3 | Open both picker modes with real players. Check all 18 images, save Heart, restart, refresh on another device and verify the previous family scores and unaffected pictures. | kept |
| 4 | “The bow string is 2 bars it should be a curved line that animate when shot” — Same message, dk-af495c90 | S4 | Record actual launches, including an immediate miss and a full clear. Inspect the continuous curve, release, rebound and next-level reset against `visual-bow.html`. | kept |

## Chosen scope

Lead, 2026-12-25, after plan-trimmer. Where this differs from the text below, this wins. All four owner asks are kept.

| Item | Decision | Why |
|---|---|---|
| S1 stars, S2 level scenes | kept, built together | Same files |
| S3 picture icons, S4 bow string | kept, one slice each | Owner asks |
| Background caching | cut to one cached draw layer | Enough to keep frames off the background |
| D1 widening | changed: additive `extra_id` column, read with `COALESCE`, no table rebuild | Cannot drop rows and needs no FCC rebuild approval. S3 developer must confirm the held 0006 migration carries it, else stop and report |
| Android schema 6 to 7 | kept | Real data change; needs a safe in-place upgrade |
| Tests | cut to: level-to-scene mapping (incl. 6 to 7), picture ids 0-17 and unchanged fallback, schema 6 to 7, one Worker contract test, one bow keyframe/early-release test, one engine pause/reset test | Rest retests unchanged code or constants |
| `androidDebug` and root gate | once at integration; `fastCheck` per slice | Less ANU time |
| D1 bookmark, private export, before/after inventory, in-place v0.1.10 upgrade | kept | Family scores must not be lost |
| Separate recovery rehearsal | cut | Bookmark, export and contract test cover it |
| Performance and audio validation claim | cut to one passive `SlingTiming` read on the board after release | No observed regression |
| Pre-change screenshots | cut | Mockups are the spec |
| Cross-device picture check | deferred to after release | Needs the board; no agent input on it |
| Validator | one pass: data preservation and the four screenshot checks | Sufficient |

## Goal

Deliver the four approved v0.1.11 visual changes on phones and the 1080×1920 portrait board, preserving existing scores, picture identities, shot timing and audio responsiveness. Use the original artwork and motion in `docs/mockups/visual-{stars,levels,picker,bow}.{html,png}` as the visual specification.

Diagnosis: none (all four Docket items are approved visual features).

## Placement

Android paths below are relative to `src/android/app/src/main/kotlin/com/dirtyredz/starsling/`. Test paths mirror that package under `src/android/app/src/test/kotlin/`.

| File | Responsibility and placement |
|---|---|
| `StarSlingApp.kt` | Extract the entire `Sky()` implementation. Retain application composition and selection of the menu background. |
| `play/Sky.kt` **new** | Shared full-screen background rendering, normalized star positions, dust and cached scene drawing. |
| `play/LevelScenery.kt` **new** | Six approved palettes and landscape drawings, deterministic level selection and reusable scenery shapes. |
| `play/PlayScreen.kt` | Supply its existing observable `level` to the gameplay background. Leave the frame and input loops intact. |
| `players/PlayerPicture.kt` | Permanent picture IDs and stable fallback selection. |
| `play/PlayerPictureArt.kt` | Extend the existing remembered drawing catalog with six original pictures and a shared smile helper. |
| `players/NameScreen.kt` | Give the edit picker its own card presentation without the surrounding recent-player list. |
| `players/PicturePicker.kt` | Image-only selection grid, selected portrait, accessible selection and existing edit/confirmation actions. |
| `players/PictureStore.kt` | Widen the local picture table's valid ID range. |
| `scores/ScoreSchema.kt` | Schema 7 and transactional upgrade of the picture table alone. |
| `db/migrations/0005_widen_player_pictures.sql` **new** | Widen the D1 picture constraint while preserving every existing row. Sort after `0005_player_pictures.sql` and before the held private-board migration. |
| `src/worker/pictures.ts` | Accept the six additional IDs on the existing authenticated PUT. |
| `game/RunEngine.kt` | Expose read-only elapsed aim and flight time from the existing active clock. |
| `play/SlingArt.kt` **new** | Extract sling and needle drawing from `PlayfieldCanvas.kt`. Own the curve, release interpolation and visual arrow attachment. |
| `play/PlayfieldCanvas.kt` | Retain lane transforms, clipping, balloon effects and the separate unclipped needle pass. Call the extracted renderer. |
| `play/SkyTest.kt`, `play/SlingArtTest.kt` **new tests** | Pure layout, scene selection and motion checks. |
| `players/PlayerPictureTest.kt`, `scores/ScoreSchemaTest.kt`, `scores/ScoreRepositoryTest.kt`, `game/RunEngineTest.kt` **existing tests** | Extend compatibility, persistence and timing coverage. |
| `tests/worker/contract.test.ts` | Exercise the actual migration SQL and picture API boundaries. |

Keep each file below approximately 800 lines. The existing picture drawing catalog is small and has one responsibility. Keeping its six additions beside the original twelve avoids a second drawing representation.

## Sequence

### S1 — dk-d8996140 · Stars — **essential**

1. Extract `Sky()` from `StarSlingApp.kt` into `play/Sky.kt`, retaining its single existing caller for this slice.
2. Replace the scattered large-star generation with the twelve exact `#high` positions from `visual-stars.html`, normalized against 412×915. Preserve alternating gold and cream, outlined five-point shapes and the approved size. Ten centers fall in the top third, the lowest at 461/915 of screen height.
3. Preserve the 72 small dust points across the sky and reproduce the three approved bottom cloud layers. Keep star sizing proportional to the smaller screen dimension. Leave `Artwork.star()` and its burst and sling callers unchanged.
4. Cache static drawing geometry by viewport size. Isolate the background from the playfield's frame invalidation. Verify the sunset scene independently before adding the other five.

### S2 — dk-b1803cba · Level backgrounds — **essential**

1. Move the sunset palette and clouds into `LevelScenery.kt`. Add the exact four-stop gradients, paths, colors and decorations from `visual-levels.html`.

   | Level | Approved scene |
   |---|---|
   | 1 | Sunset clouds |
   | 2 | Glacier lake, sun, mountains and reflections |
   | 3 | Peach canyon and sun |
   | 4 | Crystal orbit, ringed planet and crystals |
   | 5 | Aurora pines and layered hills |
   | 6 | Midnight city, crescent and illuminated skyline |

2. Select scenes cyclically with `(level - 1) % 6`. Retain the shared S1 star field. Preserve relative positions and bottom anchoring across device dimensions, keeping circles round. Exclude the mockup's example HUD, balloons and sling from the scenery.
3. `PlayScreen` draws the full-viewport background behind its existing padded gameplay column using its remembered `level`. `StarSlingApp` supplies sunset for menus and covered Settings routes. Ensure exactly one visible background, including when `SettingsHost` suppresses placement of the underlying game.
4. Cache the current scene's paths and brushes by size and scene. Use a separate static drawing layer. Never rebuild scenery from `tick`, camera movement, angle or pop count. Avoid six resident full-screen bitmaps and animated transitions.
5. Check direct level starts, normal advancement, rotation, pause, Settings return and replay. Preserve the existing `GameViewModel.play`, `LevelScreen` and level-unlock contracts.

### S3 — dk-eb0adb32 · Picture catalog and picker — **essential**

Build these substeps separately, then integrate them as one feature.

**S3a — Storage and API — essential**

- Append permanent IDs 12 Heart, 13 Bunny, 14 Bloom, 15 Kitten, 16 Berry and 17 Bee. Preserve IDs 0–11 and their order. Freeze the spelling-based fallback to the original twelve choices so unchosen players also retain their appearance.
- Widen Android `createPictures` to 0–17. For schema 6, rename the existing picture table, create its replacement, copy `canonical`, `name`, `picture_id` and `pending`, then drop the old table inside SQLiteOpenHelper's upgrade transaction. Fresh installs and upgrades from 1–5 create the widened table directly. Preserve existing score and remembered-name migrations.
- Apply the equivalent D1 table replacement, retaining `STRICT`, `board DEFAULT 0`, the composite primary key and every board/canonical/picture tuple, including picture-only players. Leave historical migrations untouched.
- Widen `putPicture` validation to 17. Preserve authentication, exact field counts, score POST formats, standings joins and existing acknowledgement behavior. Existing clients already ignore unfamiliar picture IDs while parsing the score.
- Keep `ScoreStore`, `PictureRepository`, `ScoreRepository`, `WorkerScores` and `GameViewModel` contracts unchanged.

**S3b — Artwork and selection — essential**

- Port the six SVG groups from `visual-picker.html` into the existing 100-unit drawing system, including their transforms, outlines, highlights and shared smile. Retain remembered paths and the original twelve drawings.
- Match the approved three-column, six-row grid on both portrait targets. Use the lavender tiles, gold selected tile and mint check, with the approved image proportions. Remove visible icon-name labels. Give each selectable tile one spoken picture name, radio role and selected state.
- For Edit, match the overlapping gold portrait, cream outlined card, dynamic player heading, instruction and text Cancel. Suppress the outer name-entry heading and recents during editing. Preserve scrolling, readable text and accessible touch targets.
- Reuse the grid in new-player selection, retaining name confirmation, Edit and Let's play. Preserve immediate save in Edit, deferred confirmation for new players, cancellation, saved selection and Settings/Back behavior.
- Verify the shared renderer in recent players, gameplay, results and Family scores. Retain player names on these surfaces.

**S3c — Release compatibility — essential**

- Rehearse both migrations before production. Confirm Wrangler and the deployment broker recognize the proposed migration filename in the intended order. Coordinate the exact-file rebuild approval with the FCC lead through Skippy.
- Before authorized live migration, obtain a D1 recovery bookmark and private export. Compare complete score and picture inventories before and after. Stop rollout on any discrepancy and use the rehearsed recovery procedure, preserving intervening higher scores.
- Release in order of picture migration, compatible Worker, then signed Android update. Keep private-board `0006_private_boards.sql` and its deployment held. No FCC edits, uninstall or clear-data operation.

### S4 — dk-af495c90 · Animated bow string — **essential**

1. Extract the existing fork, emblem, tips and needle into `SlingArt.kt`. Preserve the current angle transform, scale and separate unclipped needle pass.
2. Draw one quadratic curve between `(-65,-62)` and `(65,-62)` with control Y `2 × midpointY + 62`. Stroke the same path in rounded plum at width 10 and pink `#ff487f` at width 4. Draw the tips over its endpoints. Preserve the approved fork and badge layering.
3. Reproduce the HTML's cosine interpolation. Use active aim time for the initial 400 ms draw from midpoint −53 to −36, then hold until launch. Use accepted launch time for the release.

   | Elapsed after launch (ms) | 0 | 73 | 166 | 249 | 340 | 450 |
   |---|---:|---:|---:|---:|---:|---:|
   | Midpoint Y | −36 | −79 | −46 | −57 | −52 | −53 |

4. An early tap releases from the current drawn position immediately. Keep the needle's tail visually attached during aim and transition smoothly to the normal flight drawing on release. Preserve the authoritative tip, angle, arrow length for exit calculations, collision timing and camera. The replay's 580 ms preparation is illustrative and adds no launch delay.
5. Derive motion from `RunEngine`'s existing `activeNanos`, `aimNanos` and `launchNanos`. Pause freezes it, skipped frames sample the current position, and a new level resets it. Reuse drawing paths and strokes. Add no animator, coroutine, audio cue, per-frame collection or second clock.

### Integration — **essential**

Rebase each slice against the latest integrated work before verification.

- `work/dk-f98e32c0/s1` directly overlaps `StarSlingApp.kt`, particularly routing and `Panel`. Preserve its `SettingsHost.kt`, `TitledMenu.kt`, `SettingsScreen.kt` and `LeaderboardScreen.kt` behavior. Keep picker-specific styling local.
- `work/dk-65d7626c/s1` directly overlaps `game/RunEngine.kt`, `game/RunEngineTest.kt` and living docs. Its newer `c7b3dd0` adds the reached-level callback and `ReachedLevels` persistence. Preserve both, including `GameViewModel` integration. The earlier handoff's best-only description is stale.
- The later family-board branches also touch `pictures.ts`, migration order and Android schema 7. Record the new ID range and require their future Android schema upgrade to build on the released picture schema. Do not merge their held functionality into this release.

## Tests

| Test file | Required coverage |
|---|---|
| `play/SkyTest.kt` | Exact normalized star positions, count, top-third majority and bottom exclusion on phone and board. Six distinct ordered scenes, adjacent changes through 6→7, direct starts and high levels including 334. |
| `players/PlayerPictureTest.kt` | Exact mapping of all 18 IDs, rejection of −1, 18 and null, unchanged legacy fallback for canonical names and accented variants. |
| `scores/ScoreSchemaTest.kt` | Fresh and every supported upgrade path through schema 6. Assert safe copy-before-drop ordering, widened constraint and unchanged score migration paths. |
| `scores/ScoreRepositoryTest.kt` | New-ID offline save, restart, upload, remote refresh, late acknowledgement and independent score maxima. Retain legacy-ID cases. |
| `tests/worker/contract.test.ts` | Populate the old schema before migration, including multiple board keys and a picture without a score. Verify exact preservation, successful PUT/GET for 12 and 17, rejection of 18 and malformed values, legacy score projections and no manufactured score. Update both existing rejection checks for 12. |
| `play/SlingArtTest.kt` | Exact rest, draw, overshoot and settling positions, early release continuity, endpoint geometry and skipped-frame sampling. |
| `game/RunEngineTest.kt` | Active elapsed time across pause, accepted and rejected launches, next-level reset and unchanged flight/score outcomes. Preserve the parallel branch's reached-level tests. |

Run the existing `SoundCuesTest`, `PopMixerTest`, score and geometry suites unchanged. Exercise an actual SQLite upgrade on ANU in addition to the JVM schema statement checks.

## Verification

**Android builds and tests on ANU only. No local Gradle or emulator.** After each Android slice and again after integration, use `anu_sync` and `anu_run` with `anu.commands.json` commands `fastCheck` and `androidDebug` (JDK 21, SDK 36, fixture mode).

For S3 and final integration, run the documented Windows root gate with Node 22.22.1 and the populated cache, in order.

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

The unflagged deploy command is a dry run. Live migration, deployment and signing remain separate approved operations.

On ANU, exercise phone and 1080×1920 board-mode layouts, including safe insets, larger font scale, scrolling, Settings coverage and return controls. Use the real app's gameplay and picker flows. Check a populated v0.1.10 installation upgraded in place. Fixture builds cannot establish live family synchronization.

Respect the v0.1.11 handoff's physical-device restrictions. No board input for the remainder of December 25, no access to the excluded phone, and no debug-package kiosk workaround. Family HQ handles the board's signed update.

## Validation

Independent `validator` following `agents/validator.md`. The orchestrator records pre-change evidence before developer dispatch.

- Claim: The four approved visuals appear during actual use on both portrait targets, with family history and picture identities preserved.
- Metric: Four visual acceptance checks per target, count of changed or missing existing score and picture records, and successful cross-device picture refresh.
- Method: Capture pre-change and candidate app screens and launch recordings for the owner-asks table. Use actual played levels and earned starts. Compare against the approved HTML and PNGs. Privately compare the complete real family inventory before migration and after upgrade, including the existing eight-player board reference in `.tmp/board-v0110/`. Verify an owner-authorized new picture edit across two connected installations. Keep production data out of synthetic staging.
- Runs: One deterministic pass per SHA and target, plus one authorized in-place upgrade and synchronization check.
- Target: All four visual checks pass on both targets. Zero lost scores, unintended picture changes or missing pending edits. The chosen new picture survives restart and refresh.
- Baseline: pending

- Claim: The visual changes preserve shot responsiveness and pop-audio timing.
- Metric: Frame duration p95 in milliseconds, missed-frame percentage, and median and p95 frame-to-output estimate in milliseconds.
- Method: On the same ANU device profiles, compare matched full-stack runs and immediate misses with Sound and Music enabled. Collect `adb shell dumpsys gfxinfo com.dirtyredz.starsling.debug framestats` and `adb logcat -d -s SlingTiming:I`. Compare matching AudioTrack paths, rates and buffers. Compute frame-to-output from `(trigger - frame + latencyNs) / 1,000,000`. Report unavailable timestamps separately. Confirm release behavior through authorized passive board observation. This estimate excludes physical acoustic delay.
- Runs: Three matched runs per SHA per target.
- Target: No added launch frame or changed hit/score sequence. Median run p95 frame duration increases by at most 1 ms, missed frames by at most one percentage point, and median and p95 audio estimates by at most 5 ms. Missing comparable timing evidence is inconclusive.
- Baseline: pending

## Docs

- `README.md` and `docs/FEATURES.md` — eighteen image-only choices, six repeating level backgrounds and animated release. Preserve the parallel resume-level wording.
- `docs/DECISIONS.md` — append permanent IDs 12–17, retain the original fallback mapping and record the approved six-scene cycle.
- `docs/ARCHITECTURE.md` — schema 7 picture migration, widened Worker contract and visual timing derived from the active game clock.
- `docs/GOTCHAS.md` — migration approval and rollout order, reserved private-board migration, future schema conflict and static background caching.
- `STRUCTURE.md` — identify the extracted background, scenery and sling drawing responsibilities under `play/`.

## Open questions / assumptions

- The approved mockups supply six backgrounds. Repeat in order after level 6, ensuring every consecutive level changes. No additional art direction is required.
- The picker mockup depicts Edit mode. Apply its image grid to both modes while preserving the new-player confirmation flow.
- The board uses the approved three-column portrait grid. Scrolling remains available where safe areas or text scaling reduce available height.
- The proposed picture migration filename preserves the pinned private-board filename. Confirm migration discovery and broker support before adopting it. If the broker requires unique numeric prefixes, coordinate a distinct compatible filename without releasing or rewriting the held migration.
- Performance tolerances above are proposed engineering acceptance thresholds. The validator must establish comparable baselines independently.
- `dk show --json` failed because this sandbox denied Docket's Git subprocess. All four item bodies were verified through Docket's underlying read-only detail reader using the Git-confirmed worktree. No item writes, builds or tests were performed.
## Sign-off round 2 dispositions

Decided by Skippy, 2026-12-25. Round 3 judges item 2 and that items 1 and 3 are recorded here.

1. `ReachedLevels` ignores a failed `commit()`: deferred to dk-4e34780e. No real failure seen.
2. Header owner-ask line and connected Refresh control: fixed in dk-f98e32c0 and measured by a narrow validator run at 2284012.
3. Real family inventory comparison: release gate at the live picture migration, after Skippy's ready. Take the D1 bookmark and private export, compare every score and picture before and after, then check a new picture on a second installation. v0.1.11 is not closed until this passes.
