---
id: dk-42caba0c
type: bug
created: 2026-12-28
status: verify
since: 2026-12-28
area: scores
priority: P1
rank: zzzzzzzzz
parent:
fixes: []
blocked_by: []
relates: [dk-4f603f76]
---
# Podium: third place stands as tall as first when it carries the YOU pill

Owner, 2026-12-28 5:18 PM CT, relayed by Skippy with a phone screenshot of Scores: "#3 podium is same height as 1st place". #1 Lorelei 416, #2 Graeme 353, #3 David 295 with the YOU pill; the #3 card top is level with #1.

Cause by code reading, unreproduced: scores/Podium.kt sizes each stand by its content, so PlayerFlags (YOU, pending) adds height; #2 and #3 also have no rank step between them.

Acceptance: 1st tallest, 2nd next, 3rd shortest (equal ranks equal height) whatever badges a stand carries, on phone and board, with a layout test putting YOU on each spot. Ships with the next release.

On installed 0.1.31 the ranks are ordered correctly but barely staggered. Make adjacent ranks clearly distinct on phone Scores, board Scores and the board player picker. Require at least 32 dp between adjacent stand tops (64 px at 320 dpi), with a common baseline and no clipped content or displaced controls.

## Notes

### 2026-12-29T01:00:07.475Z · resolved · agent

Owner on installed 0.1.31 (relayed by Skippy, 2026-12-28), verbatim: "all three still to close they are staggered correctly but barely / the button is gone but the text "unlocked items belong to David" still exists". Not closed; fix for 0.1.32.
