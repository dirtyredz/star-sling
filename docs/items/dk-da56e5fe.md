---
id: dk-da56e5fe
type: task
created: 2026-12-25
status: done
since: 2026-12-26
area:
priority: P1
rank: zzzzy
parent:
fixes: []
blocked_by: []
relates: []
---

# Give Star Sling its own Cloudflare login and deploy/backup script (stop depending on FCC's cloudflare-run)

Owner ask (12-25, verbatim): "Yes please", replying to Skippy's offer: "If you'd rather Star Sling have its own Cloudflare login and script, so it doesn't depend on the FCC repo, I can file that as a ticket."

Today Star Sling's D1 database and Worker live in the same Cloudflare account as Family HQ. The only approved agent path is family-command-center's `npm run secrets -- cloudflare-run -- star-sling <migrate|deploy|moderate|bookmark|inventory|export>` (FCC dk-c44cf0d6 added bookmark/inventory/export on 12-25, aff71d70). The rule in dk-fa15e1bf stops agents from borrowing FCC's token directly.

Goal: Star Sling gets its own scoped Cloudflare API token in the vault (D1 + Workers for the star-sling resources only), plus a checked-in Star Sling script (scripts/cloudflare/<verb>.ps1 or an npm secrets wrapper, copying FCC's pattern) covering migrate, deploy, moderate, bookmark, inventory and export, run via run_with_secrets. Keep FCC's commands working until the switch is verified, then retire the star-sling commands from FCC.

Notes: creating the scoped token is probably a one-time owner step; make it one scripted command (dry-run by default). Keep the WRANGLER_WRITE_LOGS=false fix from FCC aff71d70 so signed export URLs never reach disk logs. Start after v0.1.11 ships.

## Notes

### 2026-12-26T10:41:09.700Z · open · agent

Raised to P1 (Skippy, 2026-12-26): the F2 staging deploy waits on owner approval of an FCC-credential D1 read, and FCC's staging deploy hardcodes BOARD_SHARING=on (need family|off).

### 2026-12-26T11:09:37.219Z · open · agent

Step 0 (docs only, 2026-12-26): D1 permissions cannot be limited to one database (account-wide; export needs D1 Write); per-Worker scoping documented; token minting via cf OAuth scope account_api_tokens:create. Owner ruling on account-wide D1 requested through Skippy.
