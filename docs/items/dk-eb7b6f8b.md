---
id: dk-eb7b6f8b
type: task
created: 2026-12-28
status: todo
since: 2026-12-28
area: android
priority: P2
rank: zzzzzzzzw
parent:
fixes: []
blocked_by: []
relates: [dk-c6c504f9]
---

# Upgrade check: cover sharing, account, save-status and leaderboard screens

scripts/android/upgrade-check.ps1 compares stored data and renders only the phone Home and Device scores screens. The family board, sharing, account, save-status and leaderboard screens need the score service, which fixture builds do not have. Split from dk-c6c504f9 (Skippy approved the narrower closure, 2026-12-28).
