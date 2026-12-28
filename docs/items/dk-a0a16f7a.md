---
id: dk-a0a16f7a
type: bug
created: 2026-12-28
status: todo
since: 2026-12-28
area: android
priority: P2
rank: zzzzzzzzz
parent:
fixes: []
blocked_by: []
relates: [dk-f5b06ef0]
---

# Closing Settings in a second window can cancel an update started in the first

Sign-off round 2 (P2, 2026-12-28): each phone Settings window can cancel the process-wide update when it closes (settings/update/UpdateInstaller.kt near line 40). Closing Settings in a second window can discard a transfer started in the first. Fix direction: tie cancellation to the window that started the update.

What's left: everything. Filed from the 0.1.27 sign-off, not fixed; ships as a known P2.
