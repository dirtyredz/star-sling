# Gotchas

- A warm Gradle wrapper cache alone is insufficient. Offline resolution also needs the exact transitive AARs, JARs and metadata. Run the gate on ANU when these are missing.
- Fixture builds and builds missing the API base URL stay local. Names differing only in case or composed accents share a score. Recent players appear after a completed turn.
- Never replay old pending totals, even those below 31. Only shot_bests syncs to /v2/scores. Registration still uses /v1/devices. Remote-only names disappear on refresh after moderation.

- A change to stack spacing, radius, sweep or flight needs a Worker update only when it alters the minimum accepted duration. Then update the versioned minima in src/worker/scores.ts, the timing tests and the client timingVersion, and roll out the Worker before the APK that sends it (4 for 0.1.3). At 80 degrees per second the perfect window lasts about 13.8 ms per pass.
- The playfield canvas is not clipped for the arrow, so it can cross the padding and leave the screen; clip anything else that should stay inside.
- The FCC board runs a device-owner lock-task kiosk; launching this app from it needs an FCC change (allowlist + hub tile). FCC must send the board-mode extra (see the launch contract in `ARCHITECTURE.md`), or there is no return button or idle exit.
- No `local.properties` is committed.
- Keep the permanent signing document and password through every update. A lost signing identity prevents in-place upgrades. Use board maintenance for installation. Calls may not ring while FCC is backgrounded.
- anu-mcp owns `G:\star-sling-ci` on ANU and its project purge deletes the whole folder. The release runner lives in `G:\star-sling-runner`; keep it outside.
