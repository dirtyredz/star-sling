# Gotchas

- A warm Gradle wrapper cache alone is insufficient. Offline resolution also needs the exact transitive AARs, JARs and metadata. Run the gate on ANU when these are missing.
- The prototype leaderboard is device-local. Names differing only in case or composed accents share a score. Recent players appear after a completed turn.
- Keep the future connected APK private. A bundled bearer key can be extracted. Rotate it independently of FCC.

- The FCC board runs a device-owner lock-task kiosk; launching this app from it needs an FCC change (allowlist + hub tile).
- No `local.properties` is committed. On Valhalla set `ANDROID_HOME` to `%LOCALAPPDATA%\Android\Sdk` before running Gradle.
