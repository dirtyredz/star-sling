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

Diagnosis: [diagnosis.md](star-sling-v019-diagnosis.md). Pop latency is unproven.

## Placement

K = `src/android/app/src/main/kotlin/com/dirtyredz/starsling`, T = the same with main replaced by test, R = `src/android/app/src/main/res/raw`.

| Path | Responsibility |
|---|---|
| K/play/GameAudio.kt | Existing six-voice effects owner and the single call site for music. Keep existing priorities and mute semantics. |
| K/play/GameMusic.kt (new) | Run-scoped loop, load listener, saved-choice gate and lifecycle binding. A separate one-stream pool costs a bounded buffer and prevents effects from stealing or stopping music. |
| K/settings/SoundSetting.kt and K/settings/SettingsScreen.kt | Share the Boolean wrapper and factor the context factory by key. Keep settings/sound. Add settings/music default true. Put Music On/Off after Sound on phone and board outside the updater block. |
| scripts/android/generate-sounds.mjs, scripts/android/music.mjs (new), R/music.wav (new) | Keep a single generator entry point. Parameterize the WAV writer by sample rate with the existing effects default. The new module renders original music PCM. Render the effects at 48000 Hz. |
| T/play/GameMusicTest.kt (new), T/settings/SoundSettingTest.kt, scripts/android/sounds.test.mjs (new) | Loop transitions, saved choices and deterministic audio checks. |
| src/android/app/version.properties | Set versionName=0.1.9 and versionCode=10. |

Settings opens only inside NameScreen, so read Music on entering a run. StarSlingApp.kt only passes model.paused. Keep all modules under about 800 lines. No second effects engine, board timer, new runtime dependency, Worker, FCC or Slice 2 edits.

## Sequence

1. **essential A** Render the five effects at 48000 Hz. Keep input, scoring, visuals and hit times fixed.
2. **essential B** Synthesize eight bars of 4/4 at 120 BPM, 16 seconds of mono 16-bit PCM at 16 kHz, exactly 256,000 frames and 512,044 WAV bytes. Use original plucked melody, soft bass and light offbeats with a varied answer in bars five to eight. Leave space for effects. Wrap tails by frame index while maintaining note phase. Omit a duplicate endpoint and silence padding. Target whole-loop RMS -31 +/- 2 dBFS and peak <= -18 dBFS at unity gain. The pop averages -15.2 dBFS.
3. **essential B** Add the independent setting and tests. Preserve a saved Sound Off on upgrade. Keep Settings reachable on the board without exposing update controls.
4. **essential B** Bind one player per run only when enabled. Load the music asynchronously outside the frame loop using game/music attributes. Register completion before load. Serialize callbacks and lifecycle changes on the owning thread. On success reconcile current state. Play with loop=-1 only while resumed and unpaused. Retain the nonzero stream ID, pause on either pause reason and resume that ID only when both clear. A new level or recomposition must not restart the loop. Failed load or zero ID leaves play usable and silent without a retry loop. Ignore stale callbacks. Stop and release once on departure, replacement or disposal. MainActivity.kt:23-30 and board/BoardSession.kt:11-18 already finish the activity on board idle. [Android SoundPool](https://developer.android.com/reference/android/media/SoundPool) supports indefinite looping and per-stream pause/resume, with a one-megabyte decoded limit per sample. Verify decoded duration.
5. **essential A+B** Set the release version once. Repeat checks with Music off and on. Preserve the single integration call when Slice 2 merges and recheck exits. Leave the pop item open until the owner confirms by ear.

## Tests

1. In sounds.test.mjs check headers, effect rate, deterministic regeneration in scratch space, exact loop length and peak.
2. In GameMusicTest record player operations with a fake. Exercise load before/after resume, pause during load, both pause orders, foreground while manually paused, duplicate updates, disposal while loading, late callback, failed start and single release. In SoundSettingTest reopen the saved choices, existing sound=false with no music key, and fresh defaults.
3. Retain RunEngineTest, BoardSessionTest and existing effect and screen tests.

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

Update docs/FEATURES.md for independent defaults and music scope. Update docs/ARCHITECTURE.md for generation and loop ownership. Append the music decision to docs/DECISIONS.md preserving v0.1.8 history. Update STRUCTURE.md for music and tests under scripts/android. Record the decoded sample limit and regeneration check in docs/GOTCHAS.md.

## Open questions / assumptions

The affected model, route and first-hit versus sustained pattern are unknown. Music is proposed during Playing, including aim and level changes. Menus, saving, results and idle board have no music. Board idle means the existing three-minute finish. Rotation may recreate one loop from the beginning. The arrangement, mix and size are proposals. No owner listening verdict is implied.
