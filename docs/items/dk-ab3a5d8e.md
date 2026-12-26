---
id: dk-ab3a5d8e
type: task
created: 2026-12-26
status: todo
since: 2026-12-26
area:
priority: P2
rank: zzzzzt
parent:
fixes: []
blocked_by: []
relates: []
---
# Require NameCache in ScoreRepository and delete the paths only tests use


The app's only constructor call (SharingSession) always passes a NameCache. The standings merge and deletion paths for a missing cache are used only by tests, so several repository tests exercise behavior the app never runs. Require NameCache, pass an in-memory cache in JVM tests and BoardNames in instrumentation, and delete the nullable branches and the snapshot parameter. From the F2 pre-push review.
