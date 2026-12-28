---
id: dk-b1aa4d20
type: task
created: 2026-12-26
status: done
since: 2026-12-28
area:
priority: P3
rank: zzzz
parent:
fixes: []
blocked_by: []
relates: []
---

# Give the recent-player tiles their own file instead of phone home owning them for wall entry

RecentPlayers lives in players/PhonePlayerHome.kt but NameScreen also uses it for wall entry. Move the shared tiles out of the phone-only file. Follow-up to dk-3a609342.
