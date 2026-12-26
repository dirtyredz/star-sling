---
id: dk-ba3d6bdc
type: task
created: 2026-12-26
status: todo
since: 2026-12-26
area:
priority: P2
rank: zzzzn
parent:
fixes: []
blocked_by: []
relates: []
---
# Check frame time on the real wall board after the scrolling background ships


After the background scrolling (dk-e291afa5) is installed on the wall board: take a passive `adb shell dumpsys gfxinfo com.dirtyredz.starsling framestats` over a real game, never during family use and with no input. If frame time is worse than on v0.1.11, ship a fix release. Required follow-up from Skippy (2026-12-26, answer c7c85aa6); the headless emulator could not measure frame time (100-250 ms run-to-run noise).
