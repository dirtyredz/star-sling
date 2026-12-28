---
id: dk-0ffd8daa
type: bug
created: 2026-12-25
status: done
since: 2026-12-27
area:
priority: P1
rank: zzzn
parent:
fixes: []
blocked_by: []
relates: [dk-3afeab5c]
---

# Balloon pop sound lags behind the picture

Owner, 2026-12-25, after listening to signed v0.1.8 (Mailbox): "the sound of popping is delayed from what i see visually."

## Closed 2026-12-27 (age check)

Fixed in v0.1.10 by the low-latency pop track (play/PopTrack.kt, still in place). Owner on the v0.1.10 phone, 2026-12-25: "Feels instant". Wall board v0.1.10: median 75 ms tap-to-audio-output estimate. Reopen if a lag is reported again.

## Notes

### 2026-12-25T17:34:11.520Z · open · agent

Skippy, 2026-12-25: if lag persists after v0.1.9, the family board tablet has wireless debugging on (192.168.1.41, adb port last seen 42177, may change). A debug build logging pop event time, SoundPool play() return and output latency could measure it there. Ask Skippy before installing anything on the board.

### 2026-12-25T18:04:39.665Z · open · agent

Owner, 2026-12-25, on signed v0.1.9: 'Still lags'. The 48 kHz precaution did not fix it. Next: measure on the family board (needs Skippy's OK to install a debug build).

### 2026-12-25T20:37:49.136Z · open · agent

Owner 2026-12-25 2:36 PM CT, v0.1.10 on the phone (Mailbox): pop sound 'Feels instant'. Board timing log still to be read.

### 2026-12-25T20:42:37.422Z · open · agent

Wall board v0.1.10, one real game 2026-12-25 2:41-2:42 PM CT, 18 pops from SlingTiming: tap-to-audio-output estimate median 75 ms (71-79 ms); low-latency track granted, 960-frame buffer at 48 kHz. No v0.1.9 figure exists to compare. Acoustic and display delay not measured.
