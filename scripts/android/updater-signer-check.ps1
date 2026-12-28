<#
.SYNOPSIS
Runs the old and fixed in-app updater on disposable Folkvangr emulators (dk-90a633b9).
.DESCRIPTION
See docs/plans/star-sling-updater-signer-check.md. -DryRun only reports the plan and the system images.
#>
param([string]$Apis = '28,29', [string]$Source = '3f0bb53', [switch]$DryRun)

$repo = (Resolve-Path "$PSScriptRoot\..\..").Path
if ($env:COMPUTERNAME -ne 'DESKTOP-SD91L5K' -or $repo -notlike 'C:\ci\validator\star-sling\*') {
    throw 'Use a dedicated Folkvangr checkout under C:\ci\validator\star-sling'
}
Set-Location $repo
if ($DryRun) {
    foreach ($api in $Apis.Split(',')) {
        $image = 'C:\Tools\family-hq-ci\android-sdk\system-images\android-' + $api + '\google_apis\x86_64\system.img'
        Write-Output "API ${api}: system image installed = $(Test-Path $image)"
    }
    Write-Output "Would build old, fixed and forward APKs from $Source, boot one disposable AVD per API and remove it."
    Write-Output 'OK'
    return
}
$ProgressPreference = 'SilentlyContinue'
$ErrorActionPreference = 'Stop'
(Get-Process -Id $PID).PriorityClass = 'BelowNormal'
$root = 'C:\ci\validator\star-sling'
$tools = 'C:\Tools\family-hq-ci'
$env:JAVA_HOME = "$tools\java"
$env:ANDROID_HOME = "$tools\android-sdk"
$env:GRADLE_USER_HOME = "$root\cache\gradle"
$job = 'updater-' + [guid]::NewGuid().ToString('N')
$work = "$repo\.tmp\uk"
$out = "$repo\.tmp\updater-check\$job"
if (Test-Path $work) { Remove-Item -LiteralPath $work -Recurse -Force }
New-Item -ItemType Directory -Force -Path $work, $out, "$work\home", 'C:\ci\validator\adb-user' | Out-Null
$env:HOME = $env:USERPROFILE = "$work\home"
# Shared by every run on the host: one adb server and key. TEMP stays the account's.
$env:ANDROID_USER_HOME = 'C:\ci\validator\adb-user'
$env:APPDATA = "$env:HOME\AppData\Roaming"
$env:LOCALAPPDATA = "$env:HOME\AppData\Local"
New-Item -ItemType Directory -Force -Path $env:APPDATA, $env:LOCALAPPDATA | Out-Null
$env:JAVA_TOOL_OPTIONS = "-Duser.home=$env:HOME"
$env:Path = "$env:JAVA_HOME\bin;$tools\node;$tools\git\cmd;$env:ANDROID_HOME\platform-tools;$env:ANDROID_HOME\emulator;$env:Path"
$buildTools = "$env:ANDROID_HOME\build-tools\35.0.0"
$package = 'com.dirtyredz.starsling'
$env:ANDROID_AVD_HOME = "$root\$job"
. "$tools\emulator-port.ps1"

function Log([string]$text) {
    $line = "$(Get-Date -Format HH:mm:ss) $text"
    Add-Content "$out\run.log" $line
    Write-Host $line
}

function Assert-FreeHost([int]$graceSeconds = 0) {
    $until = (Get-Date).AddSeconds($graceSeconds)
    do {
        if ((Get-PSDrive C).Free -lt 40GB) { throw 'Less than 40 GB free on C:' }
        $ram = (Get-CimInstance Win32_OperatingSystem).FreePhysicalMemory * 1KB
        $cpu = (Get-CimInstance Win32_Processor | Measure-Object LoadPercentage -Average).Average
        if ($ram -ge 8GB -and $cpu -lt 50) { return }
        if ((Get-Date) -ge $until) { throw "Host busy: $([int]($ram / 1GB)) GB RAM free, CPU $cpu%" }
        Start-Sleep -Seconds 5
    } while ($true)
}

function Build-Apk([string]$build, [string]$name) {
    Assert-FreeHost -graceSeconds 120
    Log "Building $name"
    $project = "$work\$build\src\android"
    $process = Start-Process cmd.exe -WorkingDirectory $project -WindowStyle Hidden -PassThru -ArgumentList @(
        '/d', '/c', 'gradlew.bat', ':app:assembleRelease', '-x', 'lintVitalRelease', '-PfixtureMode=true',
        '--no-daemon', '-Pkotlin.compiler.execution.strategy=in-process'
    ) -RedirectStandardOutput "$out\build-$name.log" -RedirectStandardError "$out\build-$name.err"
    $null = $process.Handle
    $process.PriorityClass = 'BelowNormal'
    if (!$process.WaitForExit(900000)) {
        taskkill.exe /PID $process.Id /T /F
        throw "Build $name timed out"
    }
    $process.WaitForExit()
    if ($process.ExitCode) { throw "Build $name failed, see $out\build-$name.err" }
    & "$buildTools\zipalign.exe" -f -p 4 "$project\app\build\outputs\apk\release\app-release-unsigned.apk" "$work\$name.aligned"
    if ($LASTEXITCODE) { throw "zipalign $name failed" }
    # Signing schemes are apksigner's defaults, as in src/android/releases/publish.mjs.
    & java -jar "$buildTools\lib\apksigner.jar" sign --ks "$work\test.p12" --ks-key-alias test --ks-pass pass:throwaway --out "$work\$name.apk" "$work\$name.aligned"
    if ($LASTEXITCODE) { throw "Signing $name failed" }
}

function Adb {
    $result = & adb.exe -s $serial @args
    if ($LASTEXITCODE) { throw "adb $args failed" }
    $result
}

# Taps the node whose attribute matches, scrolling down until it shows.
function Tap-Node([string]$attribute, [string]$value) {
    $until = (Get-Date).AddSeconds(90)
    while ((Get-Date) -lt $until) {
        & adb.exe -s $serial shell rm -f /sdcard/ui.xml
        & adb.exe -s $serial shell uiautomator dump /sdcard/ui.xml | Out-Null
        $text = (& adb.exe -s $serial shell cat /sdcard/ui.xml) -join ''
        if ($text -like '<?xml*') {
            $node = ([xml]$text).SelectSingleNode("//node[@$attribute='$value']")
            if ($node -and $node.bounds -match '^\[(\d+),(\d+)\]\[(\d+),(\d+)\]$') {
                $x = ([int]$Matches[1] + [int]$Matches[3]) / 2
                $y = ([int]$Matches[2] + [int]$Matches[4]) / 2
                Adb shell input tap $x $y
                return
            }
            Adb shell input swipe 360 1200 360 700 400
        }
        Start-Sleep -Seconds 2
    }
    Save-Screen 'stuck'
    throw "UI never showed $attribute '$value'"
}

function Save-Screen([string]$name) {
    & adb.exe -s $serial shell screencap -p /sdcard/screen.png
    & adb.exe -s $serial pull /sdcard/screen.png "$out\api$api-$name.png" | Out-Null
}

function Test-Updater([string]$build) {
    Log "API $api ${build}: install and drive Settings"
    Adb install "$work\$build.apk" | Out-Null
    Adb shell appops set $package REQUEST_INSTALL_PACKAGES allow
    Adb logcat -c
    Adb shell am start -W -n "$package/$package.MainActivity" | Out-Null
    Tap-Node 'content-desc' 'Settings'
    Tap-Node 'text' 'Check for updates'
    if ($downloadFirst) {
        Tap-Node 'text' 'Download'
        Save-Screen "$build-transfer"
    } else {
        Tap-Node 'text' 'Install update'
    }
    $until = (Get-Date).AddSeconds(90)
    do {
        Start-Sleep -Seconds 3
        $trace = @(Adb logcat -d -s 'UpdaterKit:I')
    } until (($trace -match 'UpdaterKit.*: (verified|rejected)') -or (Get-Date) -ge $until)
    if ($downloadFirst) {
        if ($trace -match 'UpdaterKit.*: rejected') {
            Adb shell rm -f /sdcard/ui.xml
            Adb shell uiautomator dump /sdcard/ui.xml | Out-Null
            $screen = [xml]((Adb shell cat /sdcard/ui.xml) -join '')
            if ($screen.SelectSingleNode("//node[@text='Install']")) { throw 'Rejected APK offered Install' }
        } elseif ($trace -match 'UpdaterKit.*: verified') {
            Tap-Node 'text' 'Install'
        } else {
            throw 'Missing verification trace'
        }
    }
    Start-Sleep -Seconds 8
    $resumed = (@(Adb shell dumpsys activity activities) -match 'mResumedActivity') -join ' '
    Save-Screen $build
    Set-Content "$out\api$api-$build.logcat.txt" $trace
    $trace -match 'UpdaterKit' | ForEach-Object { Log "  $_" }
    Log "  resumed: $($resumed.Trim())"
    & adb.exe -s $serial shell am force-stop $package
    & adb.exe -s $serial shell input keyevent KEYCODE_HOME
    Adb uninstall $package | Out-Null
    [pscustomobject]@{
        Api = $api
        Build = $build
        EmptyArchiveSigners = [bool]($trace -match 'archive=PackageIdentity\(.*signers=\[\]\)')
        Verified = [bool]($trace -match 'UpdaterKit.*: verified')
        Rejected = [bool]($trace -match 'UpdaterKit.*: rejected')
        Installer = $resumed -match 'packageinstaller'
    }
}

function Stop-Emulator {
    if ($script:emulator -and !$script:emulator.HasExited) {
        if ((& adb.exe -s $serial emu avd name | Select-Object -First 1) -eq $script:avdName) { & adb.exe -s $serial emu kill | Out-Null }
        if (!$script:emulator.WaitForExit(20000)) { taskkill.exe /PID $script:emulator.Id /T /F | Out-Null }
    }
    $script:emulator = $null
}

function Start-Emulator {
    Assert-FreeHost -graceSeconds 120
    $script:avdName = "$job-$api"
    $avd = "$env:ANDROID_AVD_HOME\$avdName.avd"
    New-Item -ItemType Directory -Force -Path $avd | Out-Null
    Set-Content "$env:ANDROID_AVD_HOME\$avdName.ini" -Encoding Ascii -Value "path=$avd", "target=android-$api"
    Set-Content "$avd\config.ini" -Encoding Ascii -Value @(
        "AvdId=$avdName", "avd.ini.displayname=$avdName", 'abi.type=x86_64', 'hw.cpu.arch=x86_64',
        "image.sysdir.1=system-images\android-$api\google_apis\x86_64\", 'tag.id=google_apis',
        'hw.cpu.ncore=2', 'hw.ramSize=2048', 'hw.keyboard=yes', 'disk.dataPartition.size=4G',
        'hw.lcd.width=720', 'hw.lcd.height=1600', 'hw.lcd.density=320'
    )
    Log "Booting API $api"
    $script:emulator = Start-Process emulator.exe -WindowStyle Hidden -PassThru -ArgumentList @(
        '-avd', $avdName, '-port', $claim.Port, '-no-window', '-no-snapshot', '-no-boot-anim', '-no-audio', '-gpu', 'host'
    ) -RedirectStandardOutput "$out\boot-$api.log" -RedirectStandardError "$out\boot-$api.err"
    $script:emulator.PriorityClass = 'BelowNormal'
    $boot = [Diagnostics.Stopwatch]::StartNew()
    do {
        if ($script:emulator.HasExited -or $boot.Elapsed.TotalSeconds -gt 300) { throw "Boot failed, see $out\boot-$api.log" }
        Start-Sleep -Seconds 3
    } until (((& adb.exe devices) -match "^$serial\s+device$") -and
        (& adb.exe -s $serial shell getprop sys.boot_completed) -eq '1')
    if ((Adb shell getprop ro.build.version.sdk) -ne "$api") { throw 'Unexpected target' }
    Start-Sleep -Seconds 20
    Adb shell input keyevent 82
}

$levels = $Apis.Split(',')
$emulator = $server = $claim = $null
$status = 'FAILED'
try {
    Log "$job started, evidence in $out"
    foreach ($api in $levels) {
        if (!(Test-Path "$env:ANDROID_HOME\system-images\android-$api\google_apis\x86_64\system.img")) {
            throw "Missing system image system-images;android-$api;google_apis;x86_64"
        }
    }
    Assert-FreeHost
    # One claim for the whole run. The shared adb server outlives it, so start it without this session's output.
    $claim = Lock-EmulatorPort
    $serial = $claim.Serial
    Log "Claimed $serial"
    (Start-Process adb.exe -ArgumentList 'start-server' -WorkingDirectory 'C:\ci\validator' -WindowStyle Hidden -PassThru).WaitForExit(60000) | Out-Null

    & keytool.exe -genkeypair -keystore "$work\test.p12" -storetype PKCS12 -storepass throwaway -alias test -keyalg RSA -keysize 2048 -validity 2 -dname 'CN=updater-check'
    if ($LASTEXITCODE) { throw 'keytool failed' }
    & keytool.exe -exportcert -keystore "$work\test.p12" -storepass throwaway -alias test -file "$work\test.cer"
    if ($LASTEXITCODE) { throw 'Certificate export failed' }
    $pin = (Get-FileHash "$work\test.cer" -Algorithm SHA256).Hash.ToLower()
    & node.exe scripts\android\updater-signer-kit.mjs prepare $Source $work $pin
    if ($LASTEXITCODE) { throw 'Source preparation failed' }
    $downloadFirst = (Get-Content "$work\flow.txt" -Raw) -eq 'download'

    Build-Apk 'old' 'old'
    Build-Apk 'fixed' 'fixed'
    Set-Content "$work\fixed\src\android\app\version.properties" -Encoding Ascii -Value 'versionCode=99', 'versionName=0.1.99'
    Build-Apk 'fixed' 'forward'
    foreach ($name in 'old', 'fixed', 'forward') { Log "$name.apk sha256 $((Get-FileHash "$work\$name.apk").Hash.ToLower())" }
    Log "test certificate pin $pin"

    $server = Start-Process node.exe -WindowStyle Hidden -PassThru -ArgumentList @(
        'scripts\android\updater-signer-kit.mjs', 'serve', "`"$work\forward.apk`""
    ) -RedirectStandardOutput "$out\server.log" -RedirectStandardError "$out\server.err"

    $results = foreach ($api in $levels) {
        Start-Emulator
        if ($server.HasExited) { throw "Feed server exited, see $out\server.err" }
        Adb reverse tcp:8765 tcp:8765 | Out-Null
        Test-Updater 'old'
        Test-Updater 'fixed'
        Stop-Emulator
    }
    $results | Format-Table -AutoSize | Out-String | ForEach-Object { Log $_.Trim() }
    $missed = @($results | Where-Object {
        if ($_.Build -eq 'old') { !($_.EmptyArchiveSigners -and $_.Rejected -and !$_.Installer) }
        else { !($_.Verified -and !$_.EmptyArchiveSigners -and $_.Installer) }
    })
    if (!$missed) { $status = 'OK' }
} catch {
    Log "Error: $_"
} finally {
    Stop-Emulator
    if ($server -and !$server.HasExited) { Stop-Process -Id $server.Id -Force }
    if ($claim) { $claim.Lock.Dispose() }
    if ((Test-Path -LiteralPath $env:ANDROID_AVD_HOME) -and
        (Resolve-Path -LiteralPath $env:ANDROID_AVD_HOME).Path -eq "$root\$job") {
        Remove-Item -LiteralPath $env:ANDROID_AVD_HOME -Recurse -Force
    }
    # Sources, test key, APKs and private homes.
    Set-Location $repo
    Remove-Item -LiteralPath $work -Recurse -Force -ErrorAction Continue
    Log "$status (evidence in $out)"
}
if ($status -ne 'OK') { exit 1 }
