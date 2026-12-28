---
id: dk-95af7f2d
type: task
created: 2026-12-26
status: todo
since: 2026-12-26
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
