# v0.1.3 play feedback (dk-03de0846)

## Owner asks (verbatim, owner 12-24 after playing v0.1.2, relayed by Skippy)

"after the game deternines its going to miss the next balloon, dont end the game immediatly allow for an accelerated arrow to go above the screenw hile the screen stoppes following it, lose the helper dots, and make it a smidge faster"

| # | Ask | Real-device acceptance check | Status |
|---|---|---|---|
| 1 | Arrow leaves the screen after the last hit | The camera holds, the arrow accelerates and leaves the screen (top; a wide miss may leave by a side), then the result shows. | kept (owner OK on the side exit: "Side exit is fine", Mailbox answer 2026-12-25T02:53:15Z) |
| 2 | Remove the helper dots | No aim dots are drawn. | kept |
| 3 | A smidge faster | The swing is slightly faster than v0.1.2 (70 -> 80 degrees per second). | kept |

## Plan

- Once no further balloon will be hit, the camera stops following; the arrow accelerates up off the top; the result shows only after it has left the screen. Never cut off a later hit.
- Remove the aim dots.
- Swing 70 -> 80 degrees per second, one constant. "Faster" is read as swing speed.
- Server: the Worker's duration check follows the new timing and still accepts v0.1.1, v0.1.2 and the private /v1 path.
- Version 0.1.3 (code 4).

Out of scope: levels, multi-shot, sounds, family-command-center, public flip.

## Validation

Baseline (v0.1.2, b5bb4e2): the result shows at the last hit, helper dots are drawn, swing is 70 deg/s. After: the owner repeats the three checks on the phone.

## Compatibility and closure

- The ticket stays open until the owner records a phone result for each Owner asks row (post-apply check, after deploy and install).
- Worker compatibility check (before deploy): an independent validator runs one driver against the Worker at `b5bb4e2` and at the candidate, locally: valid v0.1.1 `/v2`, v0.1.2 `/v2` and `/v1` submissions are accepted by both; valid v0.1.3 submissions, including score 0 wide misses, are accepted by the candidate.
