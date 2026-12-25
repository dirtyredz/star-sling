# Star Sling v0.1.10 audio

## Owner asks

| 2026-12-25 | Owner words | Delivery |
| --- | --- | --- |
| dk-0ffd8daa | "Still lags" (originally "the sound of popping is delayed from what i see visually.") | Preload every pitch, mix overlapping pops on a warm native-rate low-latency AudioTrack and log frame, trigger, write and output timing under SlingTiming. Leave visuals unchanged. |
| dk-a962c220 | "music should play on every screen" | Keep one foreground loop across menus, play, pause and results. Respect Music Off, background and exit. |

## Validation: post-apply

Check generated samples and Docket locally. Lead runs ANU fastCheck and androidDebug. On the installed release compare timing and perceived sync, check overlapping streaks, both switches, navigation, background and silent board exit. Keep both items open for that check.
