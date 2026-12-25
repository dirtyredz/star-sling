---
id: dk-7dfb7c62
type: task
created: 2026-12-24
status: todo
since: 2026-12-24
area:
priority: P2
rank: zw
parent:
fixes: []
blocked_by: []
relates: []
---
# Define the shot parameters once for Android and the Worker timing check


src/worker/scores.ts restates the swing, balloon geometry and flight values that Android uses (game/Difficulty.kt, game/RunEngine.kt). Define one versioned set consumed by the engine and the Worker duration check, so an Android-only change cannot make the Worker reject real scores.
