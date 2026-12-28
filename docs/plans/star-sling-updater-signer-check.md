# Updater signer check on Android 9 and 10 (dk-90a633b9)

The claim, metric and target are in the `## Validation` section of [the item](../items/dk-90a633b9.md). A shakedown of the kit is not the validation.

## Method

The kit drives the phone updater with `adb` and `uiautomator`. The default historical source uses Settings, Check for updates, Install update. Pass `-Source HEAD` for the candidate. The kit taps Download, captures the throttled transfer and waits for the verification trace. It taps Install once on success and checks that rejection offers no Install. Stop at the system installer without confirming.

- Both variants use the selected source (default `3f0bb53`). Old substitutes the inspector from before `96cabd0`. Fixed keeps the selected inspector.
- Both download the same forward APK (the fixed source at version 0.1.99, code 99) from the same feed.

Both builds differ from production in the same ways:

- A throwaway key signs all three APKs, and its certificate replaces the pin. The signing schemes are `apksigner` defaults, as in the publisher.
- The updater reads `http://127.0.0.1:8765` through `adb reverse` instead of GitHub over HTTPS, and cleartext traffic is allowed.
- Added log lines (tag `UpdaterKit`) report the parsed identities and the outcome.
- `fixtureMode=true`, so no score service. `lintVitalRelease` is skipped.
- Unknown-source installs are allowed with `appops` instead of the Settings screen.

Not covered: GitHub URLs, redirects and TLS, the production key, the permission screen, completing the install and upgrade, physical devices and vendor package installers, API 26, 27 and 30+.

## Folkvangr

The check runs on Folkvangr because ANU's emulators crash (dk-5dc488f9). It runs headless with `-gpu host` and follows the sharing rules in anu-mcp's `docs/runbooks/folkvangr.md` ("Android validator emulator"): it claims a free emulator port, shares the adb server and `ANDROID_USER_HOME`, and removes only its own directories.

Needed: `system-images;android-28;google_apis;x86_64` and `system-images;android-29;google_apis;x86_64` (installed 2026-12-27). To reinstall them, when no emulator or Gradle job is running:

```powershell
ssh folkvangr '$env:JAVA_HOME="C:\Tools\family-hq-ci\java"; C:\Tools\family-hq-ci\android-sdk\cmdline-tools\latest\bin\sdkmanager.bat "system-images;android-28;google_apis;x86_64" "system-images;android-29;google_apis;x86_64"'
```

## Run

From any checkout of this repo on Valhalla in PowerShell. The bundle carries the history the old build needs. Until the port is merged, use `work/dk-90a633b9/sfolk` in place of `main`. Use a new checkout name if it exists. The emulator dies with the ssh session, so keep the last command's session open for the whole run.

```powershell
git bundle create "$env:TEMP\updater-kit.bundle" main
scp "$env:TEMP\updater-kit.bundle" folkvangr:C:/ci/validator/star-sling/updater-kit.bundle
ssh folkvangr 'C:\Tools\family-hq-ci\git\cmd\git.exe clone -b main C:\ci\validator\star-sling\updater-kit.bundle C:\ci\validator\star-sling\updater-check'
ssh -o ServerAliveInterval=30 folkvangr 'powershell -NoProfile -ExecutionPolicy Bypass -File C:\ci\validator\star-sling\updater-check\scripts\android\updater-signer-check.ps1'
```

The script needs 40 GB free on C:, 8 GB free RAM, CPU below 50% and a free emulator port. It runs outside the Folkvangr queue's admission. Gradle downloads missing release dependencies into `C:\ci\validator\star-sling\cache\gradle`. The box reboots daily at 6 AM CT, which ends any run. `-Apis 29` runs one level. `-DryRun` reports the images only. It ends `OK` when old rejects the APK with empty archive signers and fixed hands it to the installer on every level, otherwise `FAILED`. Evidence (log, logcat, screenshots, server log, build logs) is in `.tmp\updater-check\<job>` in the checkout. The AVDs with their disks, sources, test key and APKs are deleted, also on failure.
