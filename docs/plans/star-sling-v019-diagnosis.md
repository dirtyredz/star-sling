# Star Sling v0.1.8 audio diagnosis

## Symptom

On signed v0.1.8 the owner reports that pops sound late relative to the picture and there is no music. Acoustic offset and affected route unknown. The source has five effects and zero music assets. No device listening occurred here.

## Root cause

**Pop latency remains unproven.** High confidence in the asset and simulation findings, no attribution to a particular output path. K denotes src/android/app/src/main/kotlin/com/dirtyredz/starsling.

- The 90.023 ms pop is already audible in the signal near the start. Sample 1 is nonzero, sample 32 crosses -20 dBFS (1.451 ms), sample 113 is the absolute peak (5.125 ms). The 5 ms ramp in scripts/android/generate-sounds.mjs:9-20,64 leaves one initial zero sample. A long encoded pause is excluded. Attack perception in a mix is unmeasured.
- K/game/RunEngine.kt:41-46,57-65 and K/play/PlayfieldCanvas.kt:19-37 use the same crossing. K/play/PlayScreen.kt:37-55 calls K/play/SoundCues.kt:16-26 then K/play/GameAudio.kt:35-40 inline on the resumed frame. There is no additional app frame queue for pops. At 30/60/90/120 Hz, 164 of 164 simulated pops share the frame of the new burst predicate. This gives no wall-clock bound. Setting access, previous plays in the same batch, frame stalls, drawing and actual presentation still take time.
- A forced 3.5 s gap produces 25 outstanding pops on one level transition after the visible effects have expired. K/play/SoundCues.kt:18-21 explicitly preserves every count. Six voices cannot all play 25 concurrent requests. This is an observed stress case, with no evidence it happened to the owner. At 8 degrees the only pop and miss coincide, a mixing control for future listening.
- K/play/GameAudio.kt:13-40 uses game/sonification, preloads without observing completion and has no retry. The [AOSP implementation](https://github.com/aosp-mirror/platform_frameworks_base/blob/master/media/jni/soundpool/SoundPool.cpp#L122-L127) returns zero for an unready sound. A dropped first request could make a later pop sound like the first. No load timing or failure count was recorded on a device. The [AOSP stream implementation](https://github.com/aosp-mirror/platform_frameworks_base/blob/master/media/jni/soundpool/Stream.cpp#L265-L312) uses rate-adjusted samples. The 22.05 kHz asset and rising pitch alone cannot identify a slow route. Android output, hardware buffering and display delay remain unmeasured.

**Music absence is established by scope and source.** docs/plans/star-sling-v018.md:14 cut music. The generator at lines 57-71, Cue at K/play/SoundCues.kt:6 and the resource map at K/play/GameAudio.kt:21-30 contain effects only.

## What ran

See [evidence.md](evidence.md) for commands, paths, waveform table, environment and controls. HEAD 42864af3663c3a86fac6abd5ef8b9024107d6ad7 matches tag v0.1.8 080707ac6297ed5159f68602a05a83de1a7ef6bf for src/android and scripts/android. Five copied-generator outputs were byte-identical and 17 isolated JVM tests passed. No Gradle, emulator, device, window or new worktree. No production changes. Docket claims temporarily set both statuses to wip. Claims released, both original todo revisions restored via dk and git diff clean.

## Challenge status

Lead handoff is evidence.md plus this path. No independent verdict yet. Record the actual challenge report before advancing a pop remedy. The missing observations are cold/warm readiness, hit to play timing, return codes, frame gaps and calibrated visible-to-acoustic offset on the reported route.
