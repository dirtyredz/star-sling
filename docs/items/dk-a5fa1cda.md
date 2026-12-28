---
id: dk-a5fa1cda
type: task
created: 2026-12-24
status: done
since: 2026-12-27
area: android
priority: P2
rank: zzn
parent:
fixes: []
blocked_by: []
relates: []
---

# Move the Settings route into the app shell

Review of v0.1.2 (dk-53a73133). NameScreen owns the Settings route, its Back handler and its board-mode gate. Put them in the app shell and let NameScreen request navigation through a callback.

## Age check 2026-12-27

The app shell owns the Settings route and Back (settings/SettingsHost.kt); NameScreen handles only its own pages.
