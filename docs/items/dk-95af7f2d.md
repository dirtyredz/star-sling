---
id: dk-95af7f2d
type: task
created: 2026-12-26
status: verify
since: 2026-12-29
area:
priority: P3
rank: zzzzn
parent:
fixes: []
blocked_by: []
relates: []
---

# Split LevelPickerTest, which covers too many scenarios

androidTest/players/LevelPickerTest.kt now also exercises the phone home switch persistence and primary selection besides level picking. Split by scenario. Follow-up to dk-3a609342.

## Notes

### 2026-12-30T04:26:40.836Z · open · agent

Built on branch work/dk-8fe33b1a/s2. Pending: merge to main and the checks listed in the developer report.
