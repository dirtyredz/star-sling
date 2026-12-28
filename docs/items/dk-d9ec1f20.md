---
id: dk-d9ec1f20
type: feature
created: 2026-12-27
status: done
since: 2026-12-27
area: android
priority: P1
rank: zzzzzzw
parent:
fixes: []
blocked_by: []
relates: []
---

# World play S4: consent, sign-in and recovery screens

Release 1, slice S4 of docs/plans/star-sling-world-play.md. Phone only; under-13 stays device and family.

## Notes

### 2026-12-27T18:47:52.092Z · resolved · agent

Google provider (google/GoogleSignIn.kt) has never been compiled: ANU's offline Gradle cache lacks androidx.credentials:credentials:1.5.0, credentials-play-services-auth:1.5.0 and com.google.android.libraries.identity.googleid:googleid:1.1.1. It builds only when a Google client ID is configured. Compile it before release.

### 2026-12-27T19:16:21.104Z · resolved · agent

Cache seeded on ANU (anu-mcp dk-7ec33d2a); the Google provider compiled for debug with a dummy client ID. Before release: add a committed way for ANU to build the Google variant (anu.commands.json entry, likely a Gradle property fallback for the client ID), after S5 merges. Staging and release variants are not built yet.
