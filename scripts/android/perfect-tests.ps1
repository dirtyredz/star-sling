$repo = (Resolve-Path "$PSScriptRoot\..\..").Path
if ($env:COMPUTERNAME -ne 'ANU' -or $repo -notlike 'G:\star-sling-ci\*') {
    throw 'Use a dedicated ANU checkout under G:\star-sling-ci'
}
Set-Location $repo
$ProgressPreference = 'SilentlyContinue'
$ErrorActionPreference = 'Stop'
(Get-Process -Id $PID).PriorityClass = 'BelowNormal'
$root = 'G:\star-sling-ci'
$tools = 'C:\Tools\family-hq-ci'
$env:JAVA_HOME = "$tools\java"
$env:ANDROID_HOME = "$tools\android-sdk"
$env:GRADLE_USER_HOME = "$root\cache\gradle"
$env:HOME = $env:USERPROFILE = "$PWD\home"
$env:TEMP = $env:TMP = "$PWD\temp"
$env:ANDROID_USER_HOME = "$PWD\android"
$env:APPDATA = "$env:HOME\AppData\Roaming"
$env:LOCALAPPDATA = "$env:HOME\AppData\Local"
New-Item -ItemType Directory -Force -Path $env:HOME,$env:TEMP,$env:ANDROID_USER_HOME,$env:APPDATA,$env:LOCALAPPDATA | Out-Null
$env:JAVA_TOOL_OPTIONS = "-Duser.home=$env:HOME"
$env:Path = "$env:JAVA_HOME\bin;$env:ANDROID_HOME\platform-tools;$env:ANDROID_HOME\emulator;$env:ANDROID_HOME\cmdline-tools\latest\bin;$env:Path"
$busy = Get-CimInstance Win32_Process | Where-Object CommandLine -Match 'GradleDaemon|GradleWrapperMain|qemu-system|emulator.exe'
if ($busy -or (Get-PSDrive G).Free -lt 40GB) {
    $busy.CommandLine
    throw 'Busy or low disk'
}

$template = (Get-Content anu.commands.json -Raw | ConvertFrom-Json).templates[0]
$command = $template.commands.androidInstrumented
if ($template.properties.fixtureMode -ne 'true' -or !$command) { throw 'Missing fixture command' }
$job = 'perfect-' + [guid]::NewGuid().ToString('N')
$timer = [Diagnostics.Stopwatch]::StartNew()
Write-Output "$job started $(Get-Date -Format o)"
$env:ANDROID_AVD_HOME = "$root\tmp\$job"
$avd = "$env:ANDROID_AVD_HOME\$job.avd"
$serial = 'emulator-5554'
$ownAdb = !(Get-Process adb -ErrorAction SilentlyContinue)
$emulator = $null

function Get-Targets {
    $devices = adb devices
    if ($LASTEXITCODE) { throw 'adb devices failed' }
    $devices | Select-Object -Skip 1 | Where-Object { $_.Trim() }
}

try {
    if (Get-Targets) { throw 'Need a dedicated emulator with no other targets' }
    New-Item -ItemType Directory -Path $avd | Out-Null
    Set-Content "$env:ANDROID_AVD_HOME\$job.ini" -Encoding Ascii -Value @(
        "path=$avd", 'target=android-36'
    )
    Set-Content "$avd\config.ini" -Encoding Ascii -Value @(
        "AvdId=$job", "avd.ini.displayname=$job", 'abi.type=x86_64', 'hw.cpu.arch=x86_64',
        'image.sysdir.1=system-images\android-36\google_apis\x86_64\', 'tag.id=google_apis',
        'hw.cpu.ncore=2', 'hw.ramSize=2048', 'hw.keyboard=yes', 'disk.dataPartition.size=4G',
        'hw.lcd.width=720', 'hw.lcd.height=1600', 'hw.lcd.density=320'
    )
    $emulator = Start-Process emulator.exe -WindowStyle Hidden -PassThru -ArgumentList @(
        '-avd', $job, '-port', '5554', '-no-window', '-no-snapshot', '-no-audio', '-gpu', 'swiftshader_indirect'
    ) -RedirectStandardOutput "$job.boot.log" -RedirectStandardError "$job.boot.err"
    $emulator.PriorityClass = 'BelowNormal'
    do {
        if ($emulator.HasExited -or $timer.Elapsed.TotalSeconds -gt 240) { throw "Boot failed, see $job.boot.log" }
        Start-Sleep -Seconds 2
    } until ((Get-Targets) -match "^$serial\s+device$" -and
        (adb -s $serial shell getprop sys.boot_completed) -eq '1')
    if (@(Get-Targets).Count -ne 1 -or (adb -s $serial shell getprop ro.build.version.sdk) -ne '36' -or
        (adb -s $serial emu avd name | Select-Object -First 1) -ne $job) { throw 'Unexpected target' }
    if ((Get-PSDrive G).Free -lt 40GB) { throw 'Low disk after boot' }
    Write-Output "$job booted at $($timer.Elapsed)"
    Set-Location $template.project
    $suite = [Diagnostics.Stopwatch]::StartNew()
    $build = Start-Process cmd.exe -WindowStyle Hidden -PassThru -ArgumentList @(
        '/d', '/c', 'gradlew.bat', ($command.tasks -join ' '), '-PfixtureMode=true', '--offline', '--no-daemon',
        '-Pkotlin.compiler.execution.strategy=in-process'
    ) -RedirectStandardOutput "$repo\$job.log" -RedirectStandardError "$repo\$job.err"
    $null = $build.Handle
    $build.PriorityClass = 'BelowNormal'
    if (!$build.WaitForExit(1000 * $command.timeoutSeconds)) {
        taskkill.exe /PID $build.Id /T /F
        throw 'Instrumentation timed out'
    }
    $build.WaitForExit()
    if ($build.ExitCode -ne 0) { throw "Gradle failed, see $job.err and $job.log" }
    $cases = @(Get-ChildItem app/build/outputs/androidTest-results/connected -Recurse -Filter 'TEST-*.xml' |
        ForEach-Object { ([xml](Get-Content $_.FullName -Raw)).SelectNodes('//testcase') })
    $classes = $cases | ForEach-Object { $_.classname.Split('.')[-1] } | Sort-Object
    if (($classes -join ',') -ne 'LevelPickerTest,PerfectRunTest,ScoreUploadTest' -or
        ($cases | Where-Object { $_.SelectSingleNode('failure|error|skipped') })) {
        throw 'Expected three passing connected tests'
    }
    Write-Output "$job passed in $($suite.Elapsed)"
} finally {
    Set-Location $repo
    if ($emulator -and !$emulator.HasExited) {
        if ((adb -s $serial emu avd name | Select-Object -First 1) -eq $job) { adb -s $serial emu kill }
        if (!$emulator.WaitForExit(20000)) { taskkill.exe /PID $emulator.Id /T /F }
    }
    if ($ownAdb) { adb kill-server }
    if ((Test-Path -LiteralPath $env:ANDROID_AVD_HOME) -and
        (Resolve-Path -LiteralPath $env:ANDROID_AVD_HOME).Path -eq "$root\tmp\$job") {
        Remove-Item -LiteralPath $env:ANDROID_AVD_HOME -Recurse -Force
    }
    Write-Output "$job elapsed $($timer.Elapsed)"
}
