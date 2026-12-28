<#
.SYNOPSIS
Disposable headless emulator steps shared by perfect-tests.ps1 and updater-signer-check.ps1.
.DESCRIPTION
Dot-source it. Each caller keeps its own host, admission test, timing and cleanup order.
#>

# Waits while $busy returns a reason, and throws that reason once the grace period is over.
function Wait-FreeHost([string]$drive, [scriptblock]$busy, [int]$graceSeconds, [int]$pollSeconds) {
    $until = (Get-Date).AddSeconds($graceSeconds)
    do {
        if ((Get-PSDrive $drive).Free -lt 40GB) { throw "Less than 40 GB free on ${drive}:" }
        $reason = & $busy
        if (!$reason) { return }
        if ((Get-Date) -ge $until) { throw $reason }
        Start-Sleep -Seconds $pollSeconds
    } while ($true)
}

# Writes the AVD into ANDROID_AVD_HOME.
function New-TestAvd([string]$name, [string]$api) {
    $avd = "$env:ANDROID_AVD_HOME\$name.avd"
    New-Item -ItemType Directory -Force -Path $avd | Out-Null
    Set-Content "$env:ANDROID_AVD_HOME\$name.ini" -Encoding Ascii -Value "path=$avd", "target=android-$api"
    Set-Content "$avd\config.ini" -Encoding Ascii -Value @(
        "AvdId=$name", "avd.ini.displayname=$name", 'abi.type=x86_64', 'hw.cpu.arch=x86_64',
        "image.sysdir.1=system-images\android-$api\google_apis\x86_64\", 'tag.id=google_apis',
        'hw.cpu.ncore=2', 'hw.ramSize=2048', 'hw.keyboard=yes', 'disk.dataPartition.size=4G',
        'hw.lcd.width=720', 'hw.lcd.height=1600', 'hw.lcd.density=320'
    )
}

function Start-TestEmulator([string]$name, [int]$port, [string]$gpu, [string]$log, [string]$errorLog) {
    Start-Process emulator.exe -WindowStyle Hidden -PassThru -ArgumentList @(
        '-avd', $name, '-port', $port, '-no-window', '-no-snapshot', '-no-boot-anim', '-no-audio', '-gpu', $gpu
    ) -RedirectStandardOutput $log -RedirectStandardError $errorLog
}

# $devices lists the adb targets. $timer is the caller's, so it decides where the 300 seconds start.
function Wait-Boot($process, [Diagnostics.Stopwatch]$timer, [string]$serial, [string]$log,
    [int]$pollSeconds, [scriptblock]$devices, [scriptblock]$onPoll = {}) {
    do {
        if ($process.HasExited -or $timer.Elapsed.TotalSeconds -gt 300) { throw "Boot failed, see $log" }
        & $onPoll
        Start-Sleep -Seconds $pollSeconds
    } until (((& $devices) -match "^$serial\s+device$") -and
        (& adb.exe -s $serial shell getprop sys.boot_completed) -eq '1')
}

# Only asks the emulator to quit if it still answers to our AVD name, then forces the process.
function Stop-TestEmulator($process, [string]$serial, [string]$name) {
    if ($process -and !$process.HasExited) {
        if ((& adb.exe -s $serial emu avd name | Select-Object -First 1) -eq $name) { & adb.exe -s $serial emu kill }
        if (!$process.WaitForExit(20000)) { taskkill.exe /PID $process.Id /T /F }
    }
}

# Removes ANDROID_AVD_HOME only when it resolves to the directory this run made.
function Remove-AvdHome([string]$expected) {
    if ((Test-Path -LiteralPath $env:ANDROID_AVD_HOME) -and
        (Resolve-Path -LiteralPath $env:ANDROID_AVD_HOME).Path -eq $expected) {
        Remove-Item -LiteralPath $env:ANDROID_AVD_HOME -Recurse -Force
    }
}
