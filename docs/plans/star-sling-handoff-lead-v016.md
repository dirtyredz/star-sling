# Star Sling lead handoff (after v0.1.6, 2026-12-25 about 12:25 AM CT)

The lead reports to Skippy only. Never run Gradle on Valhalla (ANU only). Code changes go through developer subagents.

## State
- v0.1.6 (player pictures) is signed and published; `star-sling.apk` matches `SHA256SUMS`. D1 migration 0005 and Worker 9153d5bf are live.
- dk-98c37afe stays wip until the owner checks on a real phone and board: all twelve pictures can be chosen, both agree after refresh, and a picture-only change leaves the best unchanged. Record the build and result, then close it.
- Plans: `star-sling-public-release.md` (rulings) and `star-sling-private-boards.md` (slice 2; its Chosen scope governs).

## Next step (slice 2, dk-14706238)
1. Mockups before any app work: `decide visual`, phone and board, about five sheets (entry and safety reminder, create and join by code, scores with hide and report, manage and parent switch, settings), in a fresh worktree.
2. Send Skippy the mockup paths together with the device question; Skippy puts both to the owner in one Needs You.
3. Device question and recommendation: the owner's phone owns the family board. The device list has only row id, last-seen time and revoked flag, so the owner cannot recognise devices by name. Read it live at S2a time (`scripts/cloudflare/run.mjs moderate devices --live`; no access path was tried from a lead session), compare the count and last-seen times with the devices the family actually uses, and revoke the rest.
4. Then S2a (Worker family boundary, staging Worker and D1 first), S2b (board API), S2c (app).

## Known issues
- Command Deck: host-managed `visual` launches to Astra exited 2 right after being accepted, three of three, with no log. A `large-coding` launch worked. An `Agent` dispatch is redirected to a detached Astra job that works; its result file path is in the hook message.
- Open P2s from the slice 1 review: `CLAUDE.md` still says standings hold first names and scores (now pictures too); pictures saved for names with no score are not listed by `moderate.mjs`; server picture rows have no expiry.

## Release recipe
Reviews only with Skippy's OK. Deploy heads-up, wait for "go", then `cloudflare-run -- star-sling migrate` and `... deploy` through family-command-center's secrets script (needs a clean working tree, untracked files included). Then an annotated `vX.Y.Z` tag, give Skippy the run ID to sign, verify releases/latest.

## Branches
No unmerged branches. Worktrees under `.worktrees/star-sling` (`avatar-mockups` with an untracked headless profile, `dk-0b2c6c6e`, `pictures-s1`, `v016`, `visual-SFxTZTruriXQ4WgZ`, which has no commits) are merged or empty and left for the daily sweep.
