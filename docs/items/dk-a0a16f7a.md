---
id: dk-a0a16f7a
type: bug
created: 2026-12-28
status: verify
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

Sign-off round 2 (P2, 2026-12-28): each phone Settings window could cancel the process-wide update when it closed. Closing Settings in a second window could discard a transfer started in the first.

Fix (branch work/dk-a0a16f7a/s1, bfe87b0): UpdateFlow remembers the window (GameViewModel) that last started a check or download, and only its Settings cancels. When that window is destroyed, any window's Settings can cancel again, so a recreated activity behaves as before (dk-f5b06ef0).

Checked: the new UpdateFlowTest case failed at 0497f30 (ANU j-my7mgtzj1f633db5) and fastCheck passed at bfe87b0 (ANU j-my7moo2z34ada4ff).

What's left: merge and release; the two-window case has not been tried on a device.
