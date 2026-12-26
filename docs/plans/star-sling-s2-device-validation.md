# Family boards device validation on ANU

Independent validator and device operator only. Follow [Validation](star-sling-family-boards.md#chosen-scope) with synthetic staging data. The lead owns Worker changes, seed credentials, inventory and queue reads. No live installs, production data, updater checks or codes in commands, logs, screenshots or files. Keep tokens in restricted storage. Missing inputs or observations are inconclusive.

## Prepare once

ANU has Windows Hypervisor Platform enabled, an active hypervisor and the API 36 Google APIs x86_64 image. Use an interactive ANU desktop, a dedicated checkout under `G:\star-sling-ci\` with local tag refs and the cached SDK tools below. Before each build or emulator, check `Get-CimInstance Win32_Process | Where-Object CommandLine -Match 'GradleDaemon|GradleWrapperMain|qemu-system|emulator.exe'`. Wait for other jobs. Run one at a time, in the foreground. The lead runs ANU MCP `fastCheck`, `androidDebug` and `androidStaging` on the candidate SHA. Only the last produces `app-staging.apk` under `src/android/app/build/outputs/apk/staging`. Copy that artifact into the operator checkout as `.tmp\app-staging.apk`.

In each ANU PowerShell, from the checkout root:

```powershell
$root = 'G:\star-sling-ci'
$tools = 'C:\Tools\family-hq-ci'
$env:JAVA_HOME = "$tools\java"
$env:ANDROID_HOME = "$tools\android-sdk"
$env:GRADLE_USER_HOME = "$root\cache\gradle"
$env:ANDROID_USER_HOME = "$root\tmp\s2-android"
$env:ANDROID_AVD_HOME = "$env:ANDROID_USER_HOME\avd"
$env:TEMP = $env:TMP = "$root\tmp\s2-temp"
New-Item -ItemType Directory -Force $env:TEMP,$env:ANDROID_AVD_HOME,.tmp | Out-Null
$env:Path = "$tools\node;$tools\git\cmd;$env:JAVA_HOME\bin;$env:ANDROID_HOME\platform-tools;$env:ANDROID_HOME\emulator;$env:ANDROID_HOME\cmdline-tools\latest\bin;$env:Path"
$d = 'scripts/android/measurement.mjs'
$s = 'emulator-5554'
```

Build before boot. Each command archives the unmodified Android tree, overrides only the score origin for its debug build, checks the package and DEX, and prints SHA and APK path. Build the two versions known on family devices, v0.1.11 and v0.1.12 (baseline), and the candidate. Add other installed versions only if the read-only check before cutover finds them.

```powershell
node $d build v0.1.11
node $d build v0.1.12
node $d build HEAD
# Preserve data across boots. Wall is portrait 1080 x 1920.
foreach ($role in 'phone','wall','friend','third','legacy') {
    'no' | avdmanager.bat create avd -n "s2-$role" -k 'system-images;android-36;google_apis;x86_64'
}
emulator -avd s2-phone -port 5554 -no-window -no-snapshot -gpu swiftshader_indirect
```

In another configured shell after boot, on a clean AVD:

```powershell
node $d $s staging install .tmp\app-staging.apk
# Only for seeded family preservation, before first launch. Omit for fresh roles.
node $d $s staging seed .tmp\staging\devices.json phone
node $d $s staging phone
# On the wall AVD use seed role wallboard and launch action wall instead.
# For traffic start this in a separate shell BEFORE launch. Stop with Ctrl+C.
node $d $s staging trace
# At role switch, wait for exit before starting the next AVD.
adb -s $s emu kill
```

Use a dedicated AVD per historical role. No command creates `devices.json`. Use the lead's existing file, or choose an age group, turn sharing on and check an invitation code on the fresh install (it registers when the device checks a code, not at launch), then admit it with `node scripts/cloudflare/run.mjs staging moderate devices` and `staging moderate admit <id>` (add `--live` as under README agent operations). For an in-place upgrade use the printed debug APK paths, the same debug signer and one AVD. The staging package has a different application ID. Run node $d $s debug install <old-apk>, seed once before first launch, then node $d $s debug phone. Earn bests and leave one improvement and picture pending offline. Install HEAD over that package with node $d $s debug install <candidate-apk>. Never seed an existing installation. Stop the dedicated adb server after the last AVD if you started it.

## Readouts

Use synthetic staging in family mode. Record candidate SHA, Worker revision and device. Never capture codes or credentials. Use the approved account sheets at 412×915, 960×540 and portrait wall 1080×1920. Check keyboard Done, Settings, pause, audio, backgrounds, Family HQ return and idle exit.

- Compare spelling, order, maxima, levels and all picture IDs with the lead’s before and after inventory. Check picture-only rows in inventory. Before verification only Device is visible. Pick an eligible device band, check membership, agree and verify pending work on a second device. Compare earned improvements from installed family versions. Confirm the old capped projection where applicable. Any unexplained difference stops the rehearsal.
- Time one candidate join from opening online options through the first painted shared scores, including age, adult check, code and terms. Target ≤30 seconds. If it takes over 25 seconds, use Leave between runs and time three, targeting a median ≤30 seconds. Check spent and expired codes, no pre-acceptance roster, isolated same-spelling Device players, member invites, creator departure and rejoining.
- Count SlingScores attempts before and after a genuine local turn, relaunch, and Device scores. Repeat with sharing off and on a dedicated under-13 device. Target zero. Confirm tracing on a successful eligible join. The Device tab leaves the parent switch unchanged. Worker off blocks codes while existing sync continues.
- Report a played name and verify the operator queue. Hide it, cold restart offline, reconnect and inspect every screen and accessibility tree for zero appearances. Use Unhide all names. Queue an improvement and picture offline, remove that name elsewhere, reconnect twice and verify no resurrection or unrelated losses. Verify stale legacy writes return 410.
- Lead checks rollback and exact inventory recovery separately. Missing observations remain inconclusive.
