# Gotchas

- A warm Gradle wrapper cache alone is insufficient. Offline resolution also needs the exact transitive AARs, JARs and metadata. Run the gate on ANU when these are missing.
- Fixture builds and builds missing either API setting stay local. Names differing only in case or composed accents share a score. Recent players appear after a completed turn.
- Keep the connected APK private. A bundled bearer key can be extracted. Rotate it independently of FCC.

- The FCC board runs a device-owner lock-task kiosk; launching this app from it needs an FCC change (allowlist + hub tile). FCC must send the board-mode extra (see the launch contract in `ARCHITECTURE.md`), or there is no return button or idle exit.
- No `local.properties` is committed. On Valhalla set `ANDROID_HOME` to `%LOCALAPPDATA%\Android\Sdk` before running Gradle.
- Keep the permanent signing document and password through every update. A lost signing identity prevents in-place upgrades. Use board maintenance for installation. Calls may not ring while FCC is backgrounded.
