---
id: dk-6ada4e4c
type: bug
created: 2026-12-28
status: todo
since: 2026-12-28
area:
priority: P2
rank: zzzzzzzzzn
parent:
fixes: []
blocked_by: []
relates: []
---

# review-launch exit 1 left no sign-off receipt and gate clear refused with 'claim changed'

0.1.30 sign-off round 2 (2026-12-28, job e3a2f854-923c-4ec9-b2ae-c5961da5acab): review-launch wrote a VERDICT: PASS report (.tmp/signoff-0130/result2.md) but exited 1, and gate-cli clear then refused with 'the claim changed after the recorded sign-off'. Code unchanged at 5f64bd6, claim 233beca5672c7ac7. An identical third launch (job e163b77e-4d62-45bd-a850-4e411ad1319a) exited 0 and cleared. The claim had first been taken by a launch refused with 'Command Deck host unavailable'. Cause unconfirmed; the code is in the global harness (hooks/usage/review-launch.js, hooks/structure/internals/signoff.js).
