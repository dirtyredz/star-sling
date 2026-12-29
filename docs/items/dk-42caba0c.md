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
