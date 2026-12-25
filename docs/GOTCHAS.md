# Gotchas

- A warm Gradle wrapper cache alone is insufficient. Offline resolution also needs the exact transitive AARs, JARs and metadata. Run the gate on ANU when these are missing.
- Fixture builds and builds missing the API base URL stay local. Names differing only in case or composed accents share a score. Recent players appear after a completed turn.
- Never replay retired v0.1.0 pending totals, even those below 31. Only shot_bests syncs to /v2/scores. Registration still uses /v1/devices. Remote-only names disappear on refresh after moderation.

- Apply additive migration 0005 before the picture Worker. Keep pictureId out of score POSTs because each published timing version requires an exact field count. Save pictures outside shot_bests, which is replaced on score updates. Never create a zero score to publish a picture.
- Deploy migration 0004 and the Worker before releasing v0.1.4. Public v0.1.1–v0.1.3 clients reject a whole response if any score exceeds 30. Preserve the projection for both reads and acknowledgements without `?totals=1`.
- Timing 5 requires `durationMs >= floor(score / 30) * 2500`. Check the fastest full flight before changing geometry or cruise speed. Keep legacy timing vectors intact. All pending shot_bests upload with timing 6; rows migrated to schema 5 default to start level 1. A pending row must keep its start level, because a carried run is too short to pass as a run from level 1. A previously earned 30 already took more than 2,500 ms and smaller scores require no minimum.
- The padded playfield sets the camera scale and arrow exit timing. Extend both the stack clip and balloon visibility checks to the screen top through that padding. Keep the HUD and board return button to the sides. The launch tap handler covers the whole screen (`PlayScreen`), including the safe-area insets. The arrow can cross all padding to leave the screen.
- The FCC board runs a device-owner lock-task kiosk; launching this app from it needs an FCC change (allowlist + hub tile). FCC must send the board-mode extra (see the launch contract in `ARCHITECTURE.md`), or there is no return button or idle exit.
- Keep each SoundPool sample under 1 MB decoded. The 16-second mono loop uses 512,000 PCM bytes. Run `node --test scripts/android/sounds.test.mjs` to check levels, rates and byte-for-byte regeneration.
- No `local.properties` is committed.
- Keep the permanent signing document and password through every update. A lost signing identity prevents in-place upgrades. Use board maintenance for installation. Calls may not ring while FCC is backgrounded.
- anu-mcp owns `G:\star-sling-ci` on ANU and its project purge deletes the whole folder. The release runner lives in `G:\star-sling-runner`; keep it outside.
- `cloudflare-run -- star-sling deploy` uploads the Worker only; run `star-sling migrate` for pending D1 migrations. It refuses a table rebuild unless family-command-center pins the exact file by hash (0004 was pinned with owner OK, 2026-12-24).
