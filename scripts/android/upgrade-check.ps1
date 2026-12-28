<#
.SYNOPSIS
Release check for an in-place upgrade: seeds the old app, runs `adb install -r` and compares all app data (dk-c6c504f9).
.DESCRIPTION
Run from a dedicated Folkvangr checkout under C:\ci\validator\star-sling. -Old and -New are each a git ref,
built here as a fixture debug APK, or the path of a debuggable .debug APK (both signed by one key).
The data is in upgrade-seed.ps1. -Break alters one row after the upgrade, so the run must end FAILED.
-DryRun checks the inputs and reports the plan on any machine.

Not covered, because fixture builds have no score service: the family board, sharing, account, save-status
and add-player outcome screens, the shared leaderboard, and the account library's own encrypted storage.
Their app data is compared as files. board-N.db is compared but never shown.
.EXAMPLE
powershell -File scripts\android\upgrade-check.ps1 -Old v0.1.26 -New main
#>
param(
    [Parameter(Mandatory)][string]$Old,
    [string]$New = 'HEAD',
    [switch]$Break,
    [switch]$DryRun
)

$ErrorActionPreference = 'Stop'
$ProgressPreference = 'SilentlyContinue'
$repo = (Resolve-Path "$PSScriptRoot\..\..").Path
$root = 'C:\ci\validator\star-sling'
$tools = 'C:\Tools\family-hq-ci'
$api = 36
$package = 'com.dirtyredz.starsling.debug'
$image = "$tools\android-sdk\system-images\android-$api\google_apis\x86_64\system.img"
$onHost = $env:COMPUTERNAME -eq 'DESKTOP-SD91L5K' -and $repo -like "$root\*"

if (!(Get-Command git -ErrorAction SilentlyContinue)) { $env:Path = "$tools\git\cmd;$env:Path" }

function Resolve-Input([string]$value) {
    if ($value -like '*.apk') { return @{ Apk = (Resolve-Path $value).Path; Label = $value } }
    $sha = git -C $repo rev-parse --verify --quiet "$value^{commit}"
    if (!$sha) { throw "Not an APK or a git ref: $value" }
    @{ Sha = $sha; Label = "$value ($sha)" }
}

try {
    $inputs = @{ old = Resolve-Input $Old; new = Resolve-Input $New }
    if ($DryRun) {
        Write-Output "old: $($inputs.old.Label)"
        Write-Output "new: $($inputs.new.Label)"
        Write-Output "Emulator host checkout: $onHost. API $api system image installed: $(Test-Path $image)"
        Write-Output "Would build any refs, boot one disposable AVD, seed the old app, install -r the new one and compare.$(if ($Break) { ' One row would be altered.' })"
        Write-Output 'OK'
        exit 0
    }
    if (!$onHost) { throw "Use a dedicated Folkvangr checkout under $root" }
} catch {
    Write-Output "Error: $_"
    Write-Output 'FAILED'
    exit 1
}

. "$PSScriptRoot\upgrade-seed.ps1"
. "$tools\emulator-port.ps1"
(Get-Process -Id $PID).PriorityClass = 'BelowNormal'
$job = 'upgrade-' + [guid]::NewGuid().ToString('N').Substring(0, 8)
$work = "$repo\.tmp\ug"
$out = "$repo\.tmp\upgrade-check\$job"
if (Test-Path $work) { Remove-Item -LiteralPath $work -Recurse -Force }
New-Item -ItemType Directory -Force -Path $work, $out, "$work\home", 'C:\ci\validator\adb-user' | Out-Null
$env:JAVA_HOME = "$tools\java"
$env:ANDROID_HOME = "$tools\android-sdk"
$env:GRADLE_USER_HOME = "$root\cache\gradle"
$env:ANDROID_USER_HOME = 'C:\ci\validator\adb-user'
$env:HOME = $env:USERPROFILE = "$work\home"
$env:JAVA_TOOL_OPTIONS = "-Duser.home=$work\home"
$env:ANDROID_AVD_HOME = "$root\$job"
$env:Path = "$env:JAVA_HOME\bin;$env:ANDROID_HOME\platform-tools;$env:ANDROID_HOME\emulator;$env:Path"

function Log([string]$text) {
    $line = "$(Get-Date -Format HH:mm:ss) $text"
    Add-Content "$out\run.log" $line
    Write-Host $line
}

function Assert-FreeHost {
    $until = (Get-Date).AddMinutes(2)
    do {
        if ((Get-PSDrive C).Free -lt 40GB) { throw 'Less than 40 GB free on C:' }
        $ram = (Get-CimInstance Win32_OperatingSystem).FreePhysicalMemory * 1KB
        $cpu = (Get-CimInstance Win32_Processor | Measure-Object LoadPercentage -Average).Average
        if ($ram -ge 8GB -and $cpu -lt 50) { return }
        if ((Get-Date) -ge $until) { throw "Host busy: $([int]($ram / 1GB)) GB RAM free, CPU $cpu%" }
        Start-Sleep -Seconds 5
    } while ($true)
}

function Get-VersionCode([string]$source) {
    [int](Get-Content "$source\src\android\app\version.properties" | Where-Object { $_ -like 'versionCode=*' }).Split('=')[1]
}

function Copy-Source([string]$name) {
    git clone -q --shared --no-checkout $repo "$work\$name"
    if ($LASTEXITCODE) { throw "Clone for $name failed" }
    git -C "$work\$name" checkout -q $inputs[$name].Sha
    if ($LASTEXITCODE) { throw "Checkout for $name failed" }
}

function Build-Apk([string]$name) {
    Assert-FreeHost
    Log "Building $name"
    $project = "$work\$name\src\android"
    $process = Start-Process cmd.exe -WorkingDirectory $project -WindowStyle Hidden -PassThru -ArgumentList @(
        '/d', '/c', 'gradlew.bat', ':app:assembleDebug', '-PfixtureMode=true', '--no-daemon',
        '-Pkotlin.compiler.execution.strategy=in-process'
    ) -RedirectStandardOutput "$out\build-$name.log" -RedirectStandardError "$out\build-$name.err"
    $null = $process.Handle
    $process.PriorityClass = 'BelowNormal'
    if (!$process.WaitForExit(900000)) {
        taskkill.exe /PID $process.Id /T /F
        throw "Build $name timed out"
    }
    $process.WaitForExit()
    if ($process.ExitCode) { throw "Build $name failed, see $out\build-$name.err" }
    $inputs[$name].Apk = "$project\app\build\outputs\apk\debug\app-debug.apk"
}

function Adb {
    $result = & adb.exe -s $serial @args
    if ($LASTEXITCODE) { throw "adb $args failed" }
    $result
}

# Runs a device command inside the app's data directory, fed from a local file.
function Send-ToApp([string[]]$lines, [string]$command) {
    [IO.File]::WriteAllText("$work\send", (($lines -join "`n") + "`n"))
    Adb push -q "$work\send" /data/local/tmp/upgrade-send | Out-Null
    Adb shell "cat /data/local/tmp/upgrade-send | run-as $package $command"
}

function Set-Prefs([string]$name, $values) {
    Send-ToApp (ConvertTo-PrefsXml $values) "sh -c 'cat > shared_prefs/$name.xml'"
}

function Set-Seed {
    foreach ($history in $histories) {
        $database = $history.Database
        # The old app made scores.db, so every history gets the old schema and user_version.
        if ($database -ne 'scores.db') { Adb shell run-as $package cp databases/scores.db "databases/$database" }
        Send-ToApp (Get-SeedSql $history) "sqlite3 databases/$database"
    }
    $prefs = Get-SeedPrefs
    foreach ($name in $prefs.Keys) { Set-Prefs $name $prefs[$name] }
}

# Every preference value and database row, one line each.
function Save-Data([string]$name) {
    $lines = @(
        foreach ($file in @(Adb shell run-as $package ls shared_prefs) | Sort-Object) {
            $xml = [xml]((Adb shell run-as $package cat "shared_prefs/$file") -join "`n")
            $xml.map.ChildNodes | ForEach-Object {
                $value = if ($_.HasAttribute('value')) { $_.value } elseif ($_.LocalName -eq 'set') {
                    ($_.ChildNodes.InnerText | Sort-Object) -join ','
                } else { $_.InnerText }
                "$file $($_.LocalName) $($_.GetAttribute('name')) = $value"
            } | Sort-Object
        }
        foreach ($file in @(Adb shell run-as $package ls databases) -like '*.db' | Sort-Object) {
            "$file user_version = $(Adb shell run-as $package sqlite3 "databases/$file" "'PRAGMA user_version'")"
            Adb shell run-as $package sqlite3 "databases/$file" .dump | ForEach-Object { "$file $_" }
        }
    )
    Set-Content "$out\$name.txt" $lines -Encoding UTF8
    $lines
}

function Save-Screen([string]$name) {
    & adb.exe -s $serial shell screencap -p /sdcard/screen.png
    & adb.exe -s $serial pull -q /sdcard/screen.png "$out\$name.png" | Out-Null
}

# Waits for a screen showing $marker and returns the dump.
function Wait-Screen([string]$marker) {
    $until = (Get-Date).AddSeconds(90)
    while ((Get-Date) -lt $until) {
        & adb.exe -s $serial shell rm -f /sdcard/ui.xml
        & adb.exe -s $serial shell uiautomator dump /sdcard/ui.xml | Out-Null
        $text = (& adb.exe -s $serial shell cat /sdcard/ui.xml) -join ''
        if ($text -like '<?xml*') {
            $xml = [xml]$text
            if ($xml.SelectSingleNode("//node[@text='$marker']")) { return $xml }
        }
        Start-Sleep -Seconds 2
    }
    Save-Screen 'stuck'
    throw "UI never showed '$marker'"
}

function Get-Words($xml) {
    $xml.SelectNodes("//node[@package='$package']") | ForEach-Object { $_.text; $_.'content-desc' } | Where-Object { $_ }
}

function Tap-Word($screen, [string]$word) {
    $node = $screen.SelectSingleNode("//node[@text='$word']")
    if ($node.bounds -notmatch '^\[(\d+),(\d+)\]\[(\d+),(\d+)\]$') { throw "No bounds for $word" }
    Adb shell input tap (([int]$Matches[1] + [int]$Matches[3]) / 2) (([int]$Matches[2] + [int]$Matches[4]) / 2)
}

# Check each home independently. Only the unchanged scores screen is compared word for word.
function Read-Screens([string]$stage) {
    foreach ($history in $histories[0..1]) {
        Adb shell am force-stop $package
        Set-Prefs 'device' (Get-DevicePrefs ($history.Database -eq 'local.db'))
        Adb shell am start -W -n "$package/com.dirtyredz.starsling.MainActivity" | Out-Null
        $screen = Wait-Screen 'Device scores'
        $home_ = @(Get-Words $screen)
        Save-Screen "$stage-$($history.Database)-home"
        $primary = $history.Players[0][0]
        foreach ($word in 'Star Sling', 'Settings', 'Device scores') {
            if ($home_ -notcontains $word) { throw "$stage home missing $word" }
        }
        if ($stage -eq 'old' -and $home_ -contains "Play as $primary") {
            Tap-Word $screen "Play as $primary"
            $screen = Wait-Screen 'Change level'
        } elseif ($home_ -match '^Play as ' -or $home_ -contains 'Back') {
            throw "$stage home still has a named launch or Back step"
        }
        $actions = @(Get-Words $screen)
        foreach ($word in 'Play', 'Change level', 'Open Store') {
            if ($actions -notcontains $word) { throw "$stage missing $word for $primary" }
        }
        Tap-Word $screen 'Change level'
        $levels = @(Get-Words (Wait-Screen 'Choose a level'))
        if ($levels -notcontains "Back to $primary" -or $levels -notcontains "$($history.Players[0][4])") {
            throw "$stage wrong primary or reached level for $($history.Database)"
        }
        Adb shell input keyevent 4
        $screen = Wait-Screen 'Open Store'
        if ($stage -eq 'old' -and $home_ -contains "Play as $primary") {
            Adb shell input keyevent 4
            $screen = Wait-Screen 'Device scores'
        }
        Tap-Word $screen 'Device scores'
        $scores = @(Get-Words (Wait-Screen 'Best runs on this device'))
        Save-Screen "$stage-$($history.Database)-scores"
        foreach ($player in $history.Players) {
            if ($scores -notcontains $player[0] -or $scores -notcontains "$($player[1])") {
                throw "$stage app does not show $($player[0]) $($player[1]) from $($history.Database)"
            }
        }
        "$($history.Database) scores: $($scores -join ' | ')"
    }
    Adb shell am force-stop $package
}

function Assert-Same([string]$what, [string[]]$expected, [string[]]$actual) {
    $difference = @(Compare-Object $expected $actual -CaseSensitive -SyncWindow 0)
    if ($difference) {
        $difference | ForEach-Object { Log "  $($_.SideIndicator) $($_.InputObject)" }
        throw "$what differs (<= before, => now)"
    }
    Log "$what identical ($($expected.Count) lines)"
}

function Start-Emulator {
    Assert-FreeHost
    $avd = "$env:ANDROID_AVD_HOME\$job.avd"
    New-Item -ItemType Directory -Force -Path $avd | Out-Null
    Set-Content "$env:ANDROID_AVD_HOME\$job.ini" -Encoding Ascii -Value "path=$avd", "target=android-$api"
    Set-Content "$avd\config.ini" -Encoding Ascii -Value @(
        "AvdId=$job", "avd.ini.displayname=$job", 'abi.type=x86_64', 'hw.cpu.arch=x86_64',
        "image.sysdir.1=system-images\android-$api\google_apis\x86_64\", 'tag.id=google_apis',
        'hw.cpu.ncore=2', 'hw.ramSize=2048', 'hw.keyboard=yes', 'disk.dataPartition.size=4G',
        'hw.lcd.width=720', 'hw.lcd.height=1600', 'hw.lcd.density=320'
    )
    (Start-Process adb.exe -ArgumentList 'start-server' -WorkingDirectory 'C:\ci\validator' -WindowStyle Hidden -PassThru).WaitForExit(60000) | Out-Null
    Log "Booting API $api on $serial"
    $script:emulator = Start-Process emulator.exe -WindowStyle Hidden -PassThru -ArgumentList @(
        '-avd', $job, '-port', $claim.Port, '-no-window', '-no-snapshot', '-no-boot-anim', '-no-audio', '-gpu', 'host'
    ) -RedirectStandardOutput "$out\boot.log" -RedirectStandardError "$out\boot.err"
    $script:emulator.PriorityClass = 'BelowNormal'
    $boot = [Diagnostics.Stopwatch]::StartNew()
    do {
        if ($script:emulator.HasExited -or $boot.Elapsed.TotalSeconds -gt 300) { throw "Boot failed, see $out\boot.log" }
        Start-Sleep -Seconds 3
    } until (((& adb.exe devices) -match "^$serial\s+device$") -and
        (& adb.exe -s $serial shell getprop sys.boot_completed) -eq '1')
    Start-Sleep -Seconds 20
    Adb shell input keyevent 82
}

$emulator = $claim = $null
$status = 'FAILED'
try {
    Log "$job old $($inputs.old.Label), new $($inputs.new.Label), evidence in $out"
    if (!(Test-Path $image)) { throw "Missing system image system-images;android-$api;google_apis;x86_64" }
    $built = @('old', 'new' | Where-Object { $inputs[$_].Sha })
    $built | ForEach-Object { Copy-Source $_ }
    # Only the throwaway copy: the upgrade has to be a forward one.
    if ($built -contains 'new' -and $built -contains 'old') {
        $code = Get-VersionCode "$work\old"
        if ((Get-VersionCode "$work\new") -le $code) {
            Set-Content "$work\new\src\android\app\version.properties" -Encoding Ascii -Value "versionCode=$($code + 1)", "versionName=0.0.$($code + 1)-check"
        }
    }
    $built | ForEach-Object { Build-Apk $_ }

    $claim = Lock-EmulatorPort
    $serial = $claim.Serial
    Start-Emulator
    Adb install $inputs.old.Apk | Out-Null
    # The first launch creates the data directories and scores.db.
    Adb shell am start -W -n "$package/com.dirtyredz.starsling.MainActivity" | Out-Null
    Start-Sleep -Seconds 10
    Adb shell am force-stop $package
    Set-Seed
    $seeded = Save-Data 'seeded'
    $shownBefore = @(Read-Screens 'old')
    $before = Save-Data 'before'
    Assert-Same 'Seed after the old app ran' $seeded $before

    Log 'adb install -r'
    Adb install -r $inputs.new.Apk | Out-Null
    if ($Break) {
        Log 'Break: altering one row in board-7.db'
        Send-ToApp "UPDATE shot_bests SET score=score+1 WHERE canonical='finn';" 'sqlite3 databases/board-7.db'
    }
    Assert-Same 'Data after install' $before (Save-Data 'upgraded')
    $shownAfter = @(Read-Screens 'new')
    Assert-Same 'Screens after upgrade' $shownBefore $shownAfter
    Assert-Same 'Data after the new app ran' $before (Save-Data 'after')
    $status = 'OK'
} catch {
    Log "Error: $_"
} finally {
    if ($emulator -and !$emulator.HasExited) {
        & adb.exe -s $serial emu kill | Out-Null
        if (!$emulator.WaitForExit(30000)) { taskkill.exe /PID $emulator.Id /T /F | Out-Null }
    }
    if ($claim) { $claim.Lock.Dispose() }
    Set-Location $repo
    foreach ($path in $env:ANDROID_AVD_HOME, $work) {
        if (Test-Path -LiteralPath $path) { Remove-Item -LiteralPath $path -Recurse -Force -ErrorAction Continue }
    }
    Log "$status (evidence in $out)"
}
if ($status -ne 'OK') { exit 1 }
