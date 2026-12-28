---
id: dk-a07c89bb
type: task
created: 2026-12-28
status: done
since: 2026-12-28
area: android
priority: P3
rank: zzzzzzzw
parent:
fixes: []
blocked_by: []
relates: [dk-47af3427, dk-33e0b7f1]
---

# Retire a board's files and primary player in one operation, and keep release asset URLs in GitHubRelease

0.1.24 reviews (P2): SharingSession.transition clears the primary-player selection beside BoardFiles retirement (move both into BoardStorage.kt). ReleaseUpdater.kt builds asset URLs from names GitHubRelease.kt validates (expose checksum and APK reads by tag from GitHubRelease).
