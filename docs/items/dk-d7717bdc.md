---
id: dk-d7717bdc
type: bug
created: 2026-12-26
status: done
since: 2026-12-26
area:
priority: P2
rank: zzzzzzn
parent:
fixes: []
blocked_by: []
relates: [dk-a81c9954]
---

# D1 recovery does not capture family_names

scripts/cloudflare/recover.mjs captures board 0 bests and pictures, not family_names. After migration 0007, a recovery restore loses names added since the bookmark. An adult can add them again. Restoring to before 0007 drops the table.
