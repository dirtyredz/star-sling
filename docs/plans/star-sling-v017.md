# v0.1.7: gameplay header and bow grip (dk-c514daf0)

Diagnosis: none (two visible layout defects, circled by the owner on a screenshot of the installed v0.1.6).

## Owner asks (verbatim)

| # | Owner's words | Change | Check on the installed app | Status |
|---|---|---|---|---|
| 1 | "I circled two areas that need to be fixed in starsling" (top circle: cut-off balloon; bottom circle: stub under the bow's star hub) | Draw the balloon column to the screen edge; remove the stray grip lines | Level 1 before launch: no balloon cut off under the header; no stub below the hub | kept |
| 2 | "The top the balloon should go to the top of the screen, move the level into to the side" | Level and progress move under the player card | The stack reaches the top edge and nothing but the device's own cutout can sit over it; Level and progress are at the side | kept |

## Plan

- Goal: fix the two circled defects on the gameplay screen.
- Files/area: `StarSlingApp.kt`, `play/PlayScreen.kt`, `play/PlayfieldCanvas.kt`, `game/PlayfieldGeometry.kt`, version file.
- Acceptance: the two rows above on phone and family board; timing, scoring and level rules unchanged.
- Out of scope: camera cutout inset (the owner asked for the top of the screen), slice 2, sound.
- Fast gate: ANU `fastCheck` and `androidDebug`; `dk check`. No local Gradle.

## Validation

Validation: none (visual bug fix with no measured claim).

Post-apply check (before/after on real devices, open until done): compare installed v0.1.6 (before: the owner's screenshot) with the signed v0.1.7 on the owner's phone and the family board, at Level 1 before launch. Record both rows above, plus: tapping a balloon beside "Family HQ" launches, and the button only exits. Nothing here has been seen on a device yet. `dk-c514daf0` stays open until this check passes.
