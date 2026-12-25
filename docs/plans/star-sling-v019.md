# Star Sling v0.1.9 (10) | Pop timing and music

## Owner asks (verbatim)

| # | Owner's words (verbatim, with source) | Slice | Real-data acceptance check | Status |
|---|---|---|---|---|
| 1 | "the sound of popping is delayed from what i see visually." Owner, Mailbox, 2026-12-25, signed v0.1.8, dk-0ffd8daa | A | Compare actual burst-to-speaker timing with v0.1.8 on the same phone and family board. Owner hears single hits and streaks in sync. | kept |
| 2 | "there is no background music either" Same message, dk-a962c220 | B | On both devices hear a quiet seamless original loop, check saved choices, pause, background and silent board idle return. | kept |

## Chosen scope

Lead decision after the plan trimmer, 2026-12-25. Build only this; it overrides the sections below.

- Kept (pop, unproven precaution): render the five effects at 48000 Hz so they can take Android's low-latency path. Rising pops play above rate 1 and may not; the installed delay is not measured. dk-0ffd8daa stays open until the owner confirms by ear.
- Kept (music): one original 16 s loop, 16 kHz mono, from the same generator entry point; it must stay under SoundPool's 1 MB sample limit.
- Kept: `settings/music`, default on, Music On/Off beside Sound, also on the board. A saved Sound Off is preserved.
- Kept: a small `GameMusic` with one looping stream, driven from `rememberGameAudio`; `model.paused` passed at the `StarSlingApp.kt` call. No `PlayScreen.kt` edit. Plays only while Playing, resumed and unpaused; same stream resumed; stopped on leaving Playing; a late load reconciles.
- Kept: tests for effect rate, loop length and peak, deterministic regeneration, saved choices, pause and background transitions and late load; `dk check`, ANU `fastCheck` and `androidDebug`; version 0.1.9 (10); one-line doc updates.
- Cut: acoustic and video measurement (no device available to agents), instrumented builds, the diagnosis challenge (no cause is claimed), frame-rate test extension, tiled-synthesis comparison, APK size gate.
- Deferred to dk-0ffd8daa: cold-load ordering, cached preference read, frame-stall and backend remedies.

## Goal

Align pop sounds with visible bursts and add cheerful all-ages gameplay music. Preserve rising pitch, scoring, timing, controls and board exits.

Diagnosis: [diagnosis.md](star-sling-v019-diagnosis.md). Evidence: [evidence.md](star-sling-v019-diagnosis.md). Challenge: pending. No UPHELD report exists here. A is conditional. The lead sends only the evidence packet and diagnosis path to a fresh Sonnet diagnosis-challenger via `decide diagnosis-challenge`. Record the actual report path here. REFUTED returns to diagnosis. UNPROVEN requires the specified evidence. Only UPHELD advances the corresponding pop remedy. B is an independent proposal before build.

## Placement

K = `src/android/app/src/main/kotlin/com/dirtyredz/starsling`, T = the same with main replaced by test, R = `src/android/app/src/main/res/raw`.

| Path | Responsibility |
|---|---|
| K/play/GameAudio.kt | Existing six-voice effects owner. Observe load and submission temporarily. Change production behaviour only for a demonstrated bottleneck. Keep existing priorities and mute semantics. |
| K/play/PlayScreen.kt | Bind music to the current run and model.paused in one call beside run acquisition. Preserve inline frame dispatch. |
| K/play/GameMusic.kt (new) | Run-scoped loop, load listener and lifecycle binding. A separate one-stream pool costs a bounded buffer and prevents effects from stealing or stopping music. |
| K/settings/SoundSetting.kt and K/settings/SettingsScreen.kt | Share the Boolean wrapper and factor the context factory by key. Keep settings/sound. Add settings/music default true. Put Music On/Off after Sound on phone and board outside the updater block. |
| scripts/android/generate-sounds.mjs, scripts/android/music.mjs (new), R/music.wav (new) | Keep a single generator entry point. Parameterize the WAV writer by sample rate with the existing effects default. The new module renders original music PCM. Change R/pop.wav only for a validated asset change. |
| T/play/SoundCuesTest.kt, T/play/GameMusicTest.kt (new), T/settings/SoundSettingTest.kt, scripts/android/sounds.test.mjs (new) | Frame alignment, loop transitions, saved choices and deterministic audio checks. |
| src/android/app/version.properties | Set versionName=0.1.9 and versionCode=10. |

Settings opens only inside NameScreen, so read Music on entering a run. Leave StarSlingApp.kt untouched. Keep all modules under about 800 lines. No second effects engine, board timer, new runtime dependency, Worker, FCC or Slice 2 edits.

## Sequence

1. **essential A** Have the independent validator capture the baseline below first. Separate cold and warm hits, clean streaks and simultaneous Pop + Miss, regular and stalled frames. Submit observations for challenge. The 1.451 ms source onset and 164/164 matched simulated frames leave speaker timing open.
2. **essential A** Select only the intervention supported by the measurement and challenge. Keep input, scoring, visuals and hit times fixed.
   - If a cold request precedes readiness and returns zero, load Pop first in the existing app pool. Install the listener before loading, track success by ID and verify the earliest launch. Never replay an expired hit. If startup still races, revisit preload timing before acceptance.
   - If hit-to-call is slow, time mapping, preference access and preceding calls separately. For measured preference blocking, refresh Sound on entering play and on resume, preserving mute on results. For observed frame stalls, isolate and correct the measured stall source. Preserve all crossed hits. A synthetic 3.5 s gap alone cannot justify changing cadence.
   - If submission succeeds promptly but speaker onset lags, compare the same synthesized pop at the measured device output rate against 22,050 Hz, holding attack, gain, pitch progression and route constant. Test the entire pitch ramp. Retain a generator change only if Validation passes. If the offset persists, return the measured interval for backend diagnosis. Avoid speculative cue lead, delayed graphics, silent keepalive or blanket attribute changes.
3. **essential B** Synthesize eight bars of 4/4 at 120 BPM, 16 seconds of mono 16-bit PCM at 16 kHz, exactly 256,000 frames and 512,044 WAV bytes. Use original plucked melody, soft bass and light offbeats with a varied answer in bars five to eight. Leave space for effects. Wrap tails by frame index while maintaining note phase. Omit a duplicate endpoint and silence padding. Target whole-loop RMS -31 +/- 2 dBFS and peak <= -18 dBFS at unity gain. The pop averages -15.2 dBFS.
4. **essential B** Add the independent setting and tests. Preserve a saved Sound Off on upgrade. Keep Settings reachable on the board without exposing update controls.
5. **essential B** Bind one player per run only when enabled. Load the music asynchronously outside the frame loop using game/music attributes. Register completion before load. Serialize callbacks and lifecycle changes on the owning thread. On success reconcile current state. Play with loop=-1 only while resumed and unpaused. Retain the nonzero stream ID, pause on either pause reason and resume that ID only when both clear. A new level or recomposition must not restart the loop. Failed load or zero ID leaves play usable and silent without a retry loop. Ignore stale callbacks. Stop and release once on departure, replacement or disposal. MainActivity.kt:23-30 and board/BoardSession.kt:11-18 already finish the activity on board idle. [Android SoundPool](https://developer.android.com/reference/android/media/SoundPool) supports indefinite looping and per-stream pause/resume, with a one-megabyte decoded limit per sample. Verify decoded duration.
6. **essential A+B** Set the release version once. Repeat checks with Music off and on. Preserve the single integration call when Slice 2 merges and recheck exits. Leave the pop item open while the mechanism or installed result remains unresolved.

## Tests

1. **Reproducer first.** Capture real v0.1.8 offsets, missed first requests and hit-to-call times as below. Extend SoundCuesTest at 30/60/90/120 Hz for 0, 1.88, 8 and 32 degrees. Compare new visible burst predicates to pop counts per regular frame. From 90 to 210 ms at center assert two rising pops in that callback. Cover skipped clear, last pop with miss, pause/resume and no repeats. This JVM guard cannot measure acoustic lag.
2. In sounds.test.mjs check headers, onset, deterministic regeneration in scratch space, unaffected WAV hashes, exact loop length and levels. Compare two tiled periods to continuous two-period synthesis across the boundary including tails. Check clipping, silent padding and anomalous boundary jumps. Listen through at least three joins.
3. In GameMusicTest record stream operations with a fake. Exercise load before/after resume, pause during load, both pause orders, foreground while manually paused, duplicate updates, level change, new run, disposal while loading, late callback, failed start and single release. In SoundSettingTest reopen all four combinations, existing sound=false with no music key, and fresh defaults.
4. Retain RunEngineTest, BoardSessionTest and existing effect and screen tests. Check launch, misses, clear, new best, pitch reset and stopping on departure.

## Verification

In the implementation worktree run `node --test scripts/android/sounds.test.mjs`, then `node scripts/android/generate-sounds.mjs` twice. Verify identical second output, review `git diff --stat` and run `dk check`. Use `anu_sync` and `anu_run` with the anu.commands.json fixtures `fastCheck` then `androidDebug` on ANU when available. No local Gradle, windowed tests on Valhalla or current ANU emulator use. Check narrow layouts, phone-only updates and board Settings Back. Use the existing signed release process for final checks.

## Validation

Validation: post-apply (the outcome is only observable on an installed device).

- Claim: pops sound closer to the visible burst, and gameplay has quiet looping music that pauses, stops and can be switched off.
- Metric: owner listening on phone and family board.
- Method and before leg: signed v0.1.8 (`080707a`) against signed v0.1.9: first shot, a streak, music seams, pause, background, saved choices, silent return to Family HQ. v0.1.8 has no music and the owner reported the delay there.
- Target: the owner hears hits in sync and the music behaves as claimed. If lag remains, dk-0ffd8daa stays open.
- Baseline: owner report on signed v0.1.8, 2026-12-25. No timing number exists.

## Docs

Update docs/FEATURES.md for independent defaults and music scope. Update docs/ARCHITECTURE.md for generation, loop ownership and the verified pop path. Append the music decision to docs/DECISIONS.md preserving v0.1.8 history. Update STRUCTURE.md for music and tests under scripts/android. Record the decoded sample limit and regeneration check in docs/GOTCHAS.md. Carry diagnosis, challenge and validation paths into docs/plans/star-sling-v019.md when adopted.

## Open questions / assumptions

The affected model, route and first-hit versus sustained pattern are unknown. Music is proposed during Playing, including aim and level changes. Menus, saving, results and idle board have no music. Board idle means the existing three-minute finish. Rotation may recreate one loop from the beginning. The arrangement, mix, size and timing thresholds are proposals. No owner listening or challenge verdict is implied.
