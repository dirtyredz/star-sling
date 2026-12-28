---
id: dk-a8d2cf77
type: bug
created: 2026-12-25
status: done
since: 2026-12-28
area:
priority: P2
rank: zzzw
parent:
fixes: []
blocked_by: []
relates: []
---

# v0.1.10 review follow-ups: last pop may be cut at run end; music and updater placement

Structure review of v0.1.10 (bd8b732), non-blocking notes, unverified on a device:

1. GameAudio.kt: the Saving screen closes PopTrack and flushes audio, so the last pop's tail may be cut off; SoundCues.silences() means to let it finish. Listen for this on the installed build.
2. GameAudio.kt: rememberGameAudio starts the app-wide music as a side effect; call BackgroundMusic() from StarSlingApp.
3. SettingsScreen.kt: move the update check/download/install flow into its own state holder next time the updater changes.
