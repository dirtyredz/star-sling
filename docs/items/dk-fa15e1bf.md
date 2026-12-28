---
id: dk-fa15e1bf
type: task
created: 2026-12-24
status: dropped
since: 2026-12-27
area:
priority: P2
rank: z
parent:
fixes: []
blocked_by: []
relates: []
---

# Star Sling Cloudflare credential: proper path (allow-list entry or own scoped token)

On 2026-12-24 (about 5:35 PM CT) the first Star Sling deploy used Family HQ's scoped Cloudflare deploy token, op://FamilyHQ/fhq-cloudflare-api-token/credential (with FCC's account ID), outside FCC's cloudflare-run allow-list. This was a route-around and must not be repeated.

Created with it: Worker and custom domain starsling.dirtyredz.com (version 01d7b8cb-907a-456a-a938-3a779f58be9f), D1 database star-sling (042df20f-2b0c-4933-87b4-bfa70fa54495) with migration 0001_scores.sql, and the Worker secret STAR_SLING_KEY. No other project's resources were touched.

The allow-list lives in the family-command-center repo: scripts/secrets/agent-credentials/cloudflare-run.mjs (not the harness).

Acceptance: Star Sling deploys through an approved credential path, either an allow-list entry owned by FCC or its own scoped token. Until then, any deploy needs Skippy's OK first.

## Age check 2026-12-27

Superseded: dk-da56e5fe gave the project its own credential, then deploys moved to game-services.
