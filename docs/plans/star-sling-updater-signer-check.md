# Updater signer check on Android 9 and 10 (dk-90a633b9)

The claim, metric and target are in the `## Validation` section of [the item](../items/dk-90a633b9.md). The kit has not yet run on an emulator.

## Method

The installed release build's phone-mode updater, driven through the UI with `adb` and `uiautomator`: Settings, Check for updates, Install update. It stops when Android's package installer is in front; it does not confirm the install.

- Old is `3f0bb53` with `PackageInspector.kt` as it was before `96cabd0`. Fixed is `3f0bb53` unchanged.
- Both download the same forward APK (the fixed source at version 0.1.99, code 99) from the same feed.

Both builds differ from production in the same ways:

- A throwaway key signs all three APKs, and its certificate replaces the pin. The signing schemes are `apksigner` defaults, as in the publisher.
- The updater reads `http://127.0.0.1:8765` through `adb reverse` instead of GitHub over HTTPS, and cleartext traffic is allowed.
- Added log lines (tag `UpdaterKit`) report the parsed identities and the outcome.
- `fixtureMode=true`, so no score service. `lintVitalRelease` is skipped.
- Unknown-source installs are allowed with `appops` instead of the Settings screen.

Not covered: GitHub URLs, redirects and TLS, the production key, the permission screen, completing the install and upgrade, physical devices and vendor package installers, API 26, 27 and 30+.

## ANU system images

Needed: `system-images;android-28;google_apis;x86_64` and `system-images;android-29;google_apis;x86_64`. On 2026-12-26 only `android-36` was installed. The SDK is shared under `C:\Tools\family-hq-ci`, so install once, when no Android job is running:

```powershell
ssh anu '$env:JAVA_HOME=''C:\Tools\family-hq-ci\java''; C:\Tools\family-hq-ci\android-sdk\cmdline-tools\latest\bin\sdkmanager.bat ''system-images;android-28;google_apis;x86_64'' ''system-images;android-29;google_apis;x86_64'''
```

## Run

From any checkout of this repo on Valhalla in PowerShell. The bundle carries the history the old build needs. Once the kit is merged, use `main` in place of the branch. Use a new checkout name if it exists.

```powershell
git bundle create "$env:TEMP\updater-kit.bundle" work/updater-signer/kit
scp "$env:TEMP\updater-kit.bundle" anu:G:/star-sling-ci/updater-kit.bundle
ssh anu 'git clone -b work/updater-signer/kit G:\star-sling-ci\updater-kit.bundle G:\star-sling-ci\updater-check'
ssh anu 'powershell -NoProfile -ExecutionPolicy Bypass -File G:\star-sling-ci\updater-check\scripts\android\updater-signer-check.ps1'
```

The script needs 40 GB free on G:, no Gradle job and no other emulator. It runs outside ANU job admission. Gradle may download missing release dependencies into the Star Sling cache. `-Apis 29` runs one level. `-DryRun` reports the images only. It ends `OK` when old rejects the APK with empty archive signers and fixed hands it to the installer on every level, otherwise `FAILED`. Evidence (log, logcat, screenshots, server log, build logs) is in `.tmp\updater-check\<job>` in the checkout. The AVDs with their disks, sources, test key and APKs are deleted, also on failure.
