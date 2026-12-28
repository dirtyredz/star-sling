---
id: dk-ec5b00d7
type: bug
created: 2026-12-27
status: done
since: 2026-12-27
area:
priority: P2
rank: zzzzzzzzt
parent:
fixes: []
blocked_by: []
relates: [dk-e8490113]
---

# LevelPickerTest fails after system Back with no Compose hierarchy

Validator run on 0771fd6: assertHubFits passed, then the step at line 97 (tap Device scores, system Back, expect Play as Robin) found no Compose hierarchy. Cause undetermined: test timing or Back leaving the app. StoreFlowTest passed. Log: feedback-evidence-0771fd6/instrument.log.
