---
id: dk-a0a16f7a
type: bug
created: 2026-12-28
status: done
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

Sign-off round 2 (P2, 2026-12-28): each phone Settings window could cancel the process-wide update when it closed.

Fix (bfe87b0): UpdateFlow remembers the window that last started a check or download, and only its Settings cancels.

Released in 0.1.29 (45dbbda, CI 52387020322, signed and published). Two-window case measured on an emulator: validator PASS, sign-off PASS.
