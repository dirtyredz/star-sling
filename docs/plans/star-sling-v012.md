# v0.1.2 play feedback (dk-53a73133)

## Owner asks (verbatim, owner 12-24 after playing v0.1.1, relayed by Skippy)

"It needs to swing faster, it doesnt meed to keep flying to the top once its stopped hitting balloons, the spacing between ballons can be reduced. A setting page showing current version and waynto check and install updates. When clicking david it shouldent fill my name in, it should take me directly to playing"

| # | Ask | Real-device acceptance check | Status |
|---|---|---|---|
| 1 | Faster swing | The swing is clearly faster than v0.1.1 and keeps one steady speed. | kept |
| 2 | End the shot once it stops hitting | After the last pop the result shows at once; the arrow does not fly on to the top. | kept |
| 3 | Smaller gaps between balloons | The stack is visibly tighter. | kept |
| 4 | Settings page: version, check and install updates | Settings shows the installed version; "Check for updates" finds a newer signed release and hands it to Android's installer. | kept |
| 5 | Tapping a saved player starts playing | One tap on a saved name opens the game. | kept |

## Plan

- Swing: one constant, 40 -> 70 degrees per second.
- Shot end: the outcome ends right after the last balloon on the locked path (a miss ends within a short readable moment). Never cut off a later hit.
- Stack: reduce the gap between balloons to about half; balloons still shrink with height and never overlap; drawing matches hit geometry. Report the new aim windows for 30, 20 and 10.
- Server: the Worker's duration check follows the new timing and must still accept v0.1.1 shots and the private /v1 path. Keep the parameters versioned so neither client is rejected.
- Settings: opened from the name screen. Shows versionName (versionCode). Check reads the latest release of dirtyredz/star-sling on GitHub without any token (copy household-remote's in-app updater), verifies package, higher versionCode and the pinned signer before handing the APK to Android's installer. While the repo is private the check says updates are not available yet, without an error dump. Never in board mode.
- Saved player tap starts a game; typing a new name still uses "Let's play".
- Version 0.1.2 (code 3).

Out of scope: levels, multi-shot, sounds, FCC changes.

## Validation

Baseline (v0.1.1, 54275c9, from source): 40 deg/s; the shot flies the whole stack; current gap; no settings or update check; tapping a saved tile only fills the name. After: the owner repeats the five checks on the phone after installing v0.1.2.

## Compatibility and closure

- The ticket stays open until each Owner asks row has a recorded phone result. Row 4 can only be shown once the repo is public and a newer release exists.
- Worker compatibility check (before deploy): an independent validator runs one driver against the Worker at `54275c9` and at the candidate, locally: valid v0.1.1 `/v2` and `/v1` submissions are accepted by both; valid v0.1.2 submissions are accepted by the candidate.
