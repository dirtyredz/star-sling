---
id: dk-d9b99de5
type: task
created: 2026-12-24
status: dropped
since: 2026-12-27
area:
priority: P3
rank: t
parent:
fixes: []
blocked_by: []
relates: []
---

# Cap shared roster at 100 names if growth appears

Each new canonical name adds a permanent D1 row (src/worker/scores.ts) that Android caches. Only if family play shows sustained growth: cap at 100 names, still updating existing bests.

Moved to game-services dk-c01f38f1 (2026-12-27).
