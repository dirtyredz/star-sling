param([switch]$Direct)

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
if (Test-Path "$repo\test-cache\modules-2") {
    $env:GRADLE_RO_DEP_CACHE = "$repo\test-cache"
}
$env:HOME = $env:USERPROFILE = "$PWD\home"
$env:TEMP = $env:TMP = "$PWD\temp"
$env:ANDROID_USER_HOME = "$PWD\android"
$env:APPDATA = "$env:HOME\AppData\Roaming"
$env:LOCALAPPDATA = "$env:HOME\AppData\Local"
New-Item -ItemType Directory -Force -Path $env:HOME,$env:TEMP,$env:ANDROID_USER_HOME,$env:APPDATA,$env:LOCALAPPDATA | Out-Null
$env:JAVA_TOOL_OPTIONS = "-Duser.home=$env:HOME"
$env:Path = "$env:JAVA_HOME\bin;$env:ANDROID_HOME\platform-tools;$env:ANDROID_HOME\emulator;$env:ANDROID_HOME\cmdline-tools\latest\bin;$env:Path"
function Assert-FreeHost([int]$graceSeconds = 0) {
    $until = (Get-Date).AddSeconds($graceSeconds)
    do {
        if ((Get-PSDrive G).Free -lt 40GB) { throw 'Less than 40 GB free on G:' }
        $busy = Get-CimInstance Win32_Process | Where-Object {
            $_.CommandLine -match 'GradleDaemon|GradleWrapperMain' -or
                ($_.Name -match '^(qemu-system|emulator\.exe)' -and $_.CommandLine -notlike "*$job*")
        }
        if (!$busy) { return }
        if ((Get-Date) -ge $until) { throw "Android job already running, PID $($busy.ProcessId)" }
        Start-Sleep -Seconds 1
    } while ($true)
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

$expected = @(
    'BoardNamesPersistenceTest.aNameHiddenByAnEarlierReleaseShowsAgain'
    'LevelPickerTest.relaunchOffersReachedLevelsAndCarriesTheTotal'
    'PerfectRunTest.twoClearsThenOnePopEndsTheRun'
    'PodiumLayoutTest.standHeightsFollowRankWithBadgesWrappedNamesAndTies'
    'ScoreUploadTest.savedScoreIsAcknowledgedOnce'
    'StoreFlowTest.unlocksFollowThePlayerAcrossTurnsAndRelaunch'
    'UpdatePanelTest.installIsAbsentUntilTheLastByteHasBeenVerified'
)

function Get-Targets {
    $devices = adb devices
    if ($LASTEXITCODE) { throw 'adb devices failed' }
    $devices | Select-Object -Skip 1 | Where-Object { $_.Trim() }
}

function Invoke-FixtureGradle([string]$tasks, [string]$log) {
    $build = Start-Process cmd.exe -WorkingDirectory (Resolve-Path $template.project).Path -WindowStyle Hidden -PassThru -ArgumentList @(
        '/d', '/c', 'gradlew.bat', $tasks, '-PfixtureMode=true', '--offline', '--no-daemon',
        '-Pkotlin.compiler.execution.strategy=in-process'
    ) -RedirectStandardOutput "$repo\$log.log" -RedirectStandardError "$repo\$log.err"
    $null = $build.Handle
    $build.PriorityClass = 'BelowNormal'
    if (!$build.WaitForExit(1000 * $command.timeoutSeconds)) {
        taskkill.exe /PID $build.Id /T /F
        throw "$tasks timed out"
    }
    $build.WaitForExit()
    if ($build.ExitCode -ne 0) { throw "Gradle failed, see $log.err and $log.log" }
}

function Invoke-DeviceTests {
    $apk = 'app/build/outputs/apk'
    foreach ($file in "$apk/debug/app-debug.apk", "$apk/androidTest/debug/app-debug-androidTest.apk") {
        adb -s $serial install -t $file
        if ($LASTEXITCODE) { throw "Could not install $file" }
    }
    $runner = 'com.dirtyredz.starsling.debug.test/androidx.test.runner.AndroidJUnitRunner'
    $process = Start-Process adb.exe -WindowStyle Hidden -PassThru -ArgumentList @(
        '-s', $serial, 'shell', 'am', 'instrument', '-w', '-r', $runner
    ) -RedirectStandardOutput "$repo\$job.log" -RedirectStandardError "$repo\$job.err"
    $null = $process.Handle
    if (!$process.WaitForExit([int](1000 * $command.timeoutSeconds - $suite.ElapsedMilliseconds))) {
        Stop-Process -Id $process.Id
        throw 'Instrumentation timed out'
    }
    $process.WaitForExit()
    $lines = Get-Content "$repo\$job.log"
    if ($process.ExitCode -or !($lines -match '^INSTRUMENTATION_CODE: -1$') -or
        !($lines -match "^OK \($($expected.Count) tests\)$")) { throw "Instrumentation failed, see $job.log" }

    # AndroidJUnitRunner reports one status bundle per start and completion.
    $report = [xml]'<testsuite name="AndroidJUnitRunner" errors="0" failures="0" skipped="0"/>'
    $report.DocumentElement.SetAttribute('tests', $expected.Count)
    $class = $method = $null
    foreach ($line in $lines) {
        if ($line -match '^INSTRUMENTATION_STATUS: class=(.+)$') { $class = $Matches[1] }
        if ($line -match '^INSTRUMENTATION_STATUS: test=(.+)$') { $method = $Matches[1] }
        if ($line -match '^INSTRUMENTATION_STATUS_CODE: (.+)$') {
            if ($Matches[1] -eq '0' -and $class -and $method) {
                $case = $report.CreateElement('testcase')
                $case.SetAttribute('classname', $class)
                $case.SetAttribute('name', $method)
                $null = $report.DocumentElement.AppendChild($case)
            } elseif ($Matches[1] -ne '1') { throw "Unexpected status in $job.log" }
            $class = $method = $null
        }
    }
    if ($report.SelectNodes('//testcase').Count -ne $expected.Count) { throw "Incomplete statuses in $job.log" }
    $dir = New-Item -ItemType Directory -Force -Path "app/build/outputs/androidTest-results/connected/$job"
    $report.Save("$($dir.FullName)\TEST-AndroidJUnitRunner.xml")
    Write-Output "Recorded AndroidJUnitRunner results in $dir"
}

Assert-FreeHost
Invoke-FixtureGradle ':app:assembleDebug :app:assembleDebugAndroidTest' "$job.preflight"
# A single-use Gradle daemon may still be exiting after the wrapper returns.
Assert-FreeHost -graceSeconds 10
$boot = [Diagnostics.Stopwatch]::StartNew()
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
        '-avd', $job, '-port', '5554', '-no-window', '-no-snapshot', '-no-boot-anim', '-no-audio', '-gpu', 'swiftshader_indirect'
    ) -RedirectStandardOutput "$job.boot.log" -RedirectStandardError "$job.boot.err"
    $emulator.PriorityClass = 'BelowNormal'
    do {
        if ($emulator.HasExited -or $boot.Elapsed.TotalSeconds -gt 300) { throw "Boot failed, see $job.boot.log" }
        Assert-FreeHost
        Start-Sleep -Seconds 2
    } until ((Get-Targets) -match "^$serial\s+device$" -and
        (adb -s $serial shell getprop sys.boot_completed) -eq '1')
    if (@(Get-Targets).Count -ne 1 -or (adb -s $serial shell getprop ro.build.version.sdk) -ne '36' -or
        (adb -s $serial emu avd name | Select-Object -First 1) -ne $job) { throw 'Unexpected target' }
    Write-Output "$job booted at $($timer.Elapsed)"
    Assert-FreeHost
    $suite = [Diagnostics.Stopwatch]::StartNew()
    $results = 'app/build/outputs/androidTest-results/connected'
    if ($Direct) {
        Set-Location $template.project
        Invoke-DeviceTests
        $results += "/$job"
    } else {
        Invoke-FixtureGradle ($command.tasks -join ' ') $job
        Set-Location $template.project
    }
    $cases = @(Get-ChildItem $results -Recurse -Filter 'TEST-*.xml' |
        ForEach-Object { ([xml](Get-Content $_.FullName -Raw)).SelectNodes('//testcase') })
    $actual = $cases | ForEach-Object { $_.classname.Split('.')[-1] + '.' + $_.name } | Sort-Object
    if (($actual -join ',') -cne ($expected -join ',') -or
        ($cases | Where-Object { $_.SelectSingleNode('failure|error|skipped') })) {
        throw "Expected $($expected.Count) passing connected tests, got $actual"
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
