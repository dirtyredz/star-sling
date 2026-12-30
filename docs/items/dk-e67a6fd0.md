---
id: dk-e67a6fd0
type: bug
created: 2026-12-29
status: todo
since: 2026-12-29
area:
priority: P2
rank: zzzzzzzzzy
parent:
fixes: []
blocked_by: []
relates: [dk-24b0771e]
---
# perfect-tests.ps1 teardown: inherited ADB socket and Kill() race (round 3 FAIL)

Round 3 sign-off on work/dk-24b0771e/s1 @ 5501384 gave VERDICT: FAIL with two P1s; Skippy ruled no round 4, so the branch stays unmerged.
(a) scripts/android/perfect-tests.ps1:128: an inherited ADB_SERVER_SOCKET takes precedence over ANDROID_ADB_SERVER_PORT, so startup and cleanup can still target the shared daemon; the listener check also races startup and $ownAdb is set before ownership is established.
(b) scripts/android/test-emulator.ps1:58: $adb.Kill() can throw on Windows PowerShell if adb exits just after the 10 s wait, skipping the emulator force-kill fallback.
