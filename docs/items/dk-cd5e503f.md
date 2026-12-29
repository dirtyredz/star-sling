---
id: dk-cd5e503f
type: task
created: 2026-12-29
status: todo
since: 2026-12-29
area:
priority: P3
rank: zzzzzzzzzz
parent:
fixes: []
blocked_by: []
relates: []
---
# Title style test checks source strings, not the rendered outline

From the dk-6f6e8268 sign-off (P2): TitleScaleTest.kt asserts exact source strings, so a formatting change can fail it while a removed outline passes. Use a rendered assertion for the title outline when automated visual coverage is added.
