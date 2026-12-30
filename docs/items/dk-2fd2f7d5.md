---
id: dk-2fd2f7d5
type: task
created: 2026-12-29
status: verify
since: 2026-12-29
area:
priority: P3
rank: zzzzzzzzzn
parent:
fixes: []
blocked_by: []
relates: [dk-a0edb523]
---
# Fold showCheck into the update panel's Idle branch

UpdateState.showCheck (settings/update/UpdatePanel.kt) has one production caller. Render the Check for updates action in the panel Idle branch and keep the UI assertions for Download and Install. From the dk-a0edb523 sign-off, P2.

## Notes

### 2026-12-30T04:26:32.111Z · open · agent

Built on branch work/dk-8fe33b1a/s2. Pending: merge to main and the checks listed in the developer report.
