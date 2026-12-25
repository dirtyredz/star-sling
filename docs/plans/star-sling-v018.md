# v0.1.8: sound effects (dk-3afeab5c)

## Owner asks (verbatim)

| # | Owner's words | Change | Check on the installed app | Status |
|---|---|---|---|---|
| 1 | "We also have no sound in the game" | Short original effects, with a Sound On/Off setting | On the phone and the family board: effects are heard during a run; Sound: Off silences them and stays off after reopening the app | kept |

## Chosen scope

- Kept: effects for launch, pop (rising along a shot), miss, level clear and new best.
- Kept: Sound On/Off in Settings, on by default, remembered per device.
- Kept: a Settings button on the family board, without update controls.
- Cut: music.

## Plan

- Goal: the game has sound, and each device can turn it off.
- Files/area: `play/GameAudio.kt`, `play/SoundCues.kt`, `settings/`, `players/NameScreen.kt`, `res/raw/`, `scripts/android/generate-sounds.mjs`, version file.
- Acceptance: the row above; the v0.1.7 whole-playfield tap and play labels are unchanged.
- Out of scope: music, volume control, other gameplay changes.
- Fast gate: ANU `fastCheck` and `androidDebug`; `dk check`. No local Gradle.

## Validation

Validation: none (new feature, no comparative claim).

Post-apply check (open until done), on the phone and the family board:

- Before: installed v0.1.7 (`4a04d7b`). Launch a shot and pop a balloon; no sound is heard. The v0.1.7 source has no audio code or sound resources, and the owner reported "We also have no sound in the game".
- After: signed v0.1.8. The same launch and pop are heard, as are the other effects during a run. Then Sound: Off silences them and stays off after reopening the app.

Nothing has been heard yet, on any device or emulator. `dk-3afeab5c` stays open until this check passes.
