---
id: dk-8fac9a1a
type: task
created: 2026-12-27
status: todo
since: 2026-12-27
area:
priority: P3
rank: zzzzzzn
parent:
fixes: []
blocked_by: []
relates: [dk-991b0719, dk-4f25f349]
---

# Move Star Sling Family boards onto the shared game-services library

Deferred from the world play plan (docs/plans/star-sling-world-play.md, slice S3). Star Sling keeps its own Family code for now; World and accounts use the shared library through a small storage adapter over the existing installation token. Revisit before Math Hyperdrive adopts the library. Precondition for the adapter: one shared registration path, so two callers cannot create two device tokens.
