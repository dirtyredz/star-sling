---
id: dk-8fe33b1a
type: task
created: 2026-12-26
status: todo
since: 2026-12-26
area:
priority: P3
rank: zzz
parent:
fixes: []
blocked_by: []
relates: []
---

# Share the ANU emulator admission and AVD lifecycle between perfect-tests.ps1 and updater-signer-check.ps1

Release 1 lens P2 (abstraction, componentization): updater-signer-check.ps1 duplicates the free-space threshold, process exclusions, wait loop, AVD setup, boot detection and teardown of perfect-tests.ps1. A change to ANU emulator handling has to land in both.
