<#
.SYNOPSIS
  Installs Star Sling's GitHub Actions runner `anu-star-sling` on ANU. Run it ON ANU, elevated.
.DESCRIPTION
  Dry run unless -Apply. Creates the standard account ss-ci, copies the toolchain from Family HQ's pinned
  folder (read only), verifies and unpacks the runner, and registers it as an automatic Windows service.
  Writes only under G:\star-sling-runner, outside anu-mcp's G:\star-sling-ci, which its project purge deletes.
  The registration token is read from stdin; the account password lives only in memory.
  ssh stdin does not reach a nested powershell on its own, so forward it (from Git Bash):
    gh api -X POST repos/dirtyredz/star-sling/actions/runners/registration-token --jq .token |
      ssh anu '[Console]::In.ReadLine() | powershell -NoProfile -ExecutionPolicy Bypass -File G:\star-sling-runner\stage\setup-runner.ps1 -Apply -TokenFromStdin'
  (Copy this folder's .ps1 files to its stage\ first.)
#>
[CmdletBinding()]
param([switch]$Apply, [switch]$TokenFromStdin)
$ErrorActionPreference = 'Stop'
$ProgressPreference = 'SilentlyContinue'
[Net.ServicePointManager]::SecurityProtocol = [Net.SecurityProtocolType]::Tls12

$root = 'G:\star-sling-runner'
$account = 'ss-ci'
$service = 'actions.runner.dirtyredz-star-sling.anu-star-sling'
$source = 'C:\Tools\family-hq-ci'
$runnerUrl = 'https://github.com/actions/runner/releases/download/v2.338.0/actions-runner-win-x64-2.338.0.zip'
$runnerSha = 'f48e0750a21812bca5f82de5f7f5aeae71abee647fab5a582f1742d07eba455f'
$runner = "$root\runner"; $tools = "$root\gha-tools"; $logs = "$root\gha-logs"
$configured = Test-Path -LiteralPath "$runner\.runner"

if (!$Apply) {
    "DRY RUN: would set up $account, $tools (from $source), $runner and service $service. Configured: $configured"
    'OK'; exit 0
}
$token = if ($TokenFromStdin) { "$([Console]::In.ReadLine())".Trim() }
if (!$configured -and !$token) { 'FAILED: pass the registration token with -TokenFromStdin'; exit 1 }

New-Item -ItemType Directory -Force $logs | Out-Null
Start-Transcript "$logs\setup.log" | Out-Null
try {
    $password = $null
    if (!$configured) {
        $bytes = New-Object byte[] 24
        [Security.Cryptography.RandomNumberGenerator]::Create().GetBytes($bytes)
        $password = 'aA1!' + [Convert]::ToBase64String($bytes)
        $secure = ConvertTo-SecureString $password -AsPlainText -Force
        $user = Get-LocalUser $account -ErrorAction SilentlyContinue
        if ($user -and $user.Description -ne 'Star Sling CI runner') { throw "$account exists and is not ours" }
        if ($user) { Set-LocalUser $account -Password $secure }
        else {
            New-LocalUser $account -Password $secure -Description 'Star Sling CI runner' -PasswordNeverExpires -UserMayNotChangePassword -AccountNeverExpires | Out-Null
            Add-LocalGroupMember -SID 'S-1-5-32-545' -Member $account
        }
    } else { Stop-Service $service }

    Set-Content "$root\README.txt" 'Star Sling GitHub Actions runner anu-star-sling (account ss-ci). Installed by scripts/ci-runner/setup-runner.ps1 in dirtyredz/star-sling.'
    & icacls.exe $root /inheritance:r /grant 'SYSTEM:(OI)(CI)F' 'Administrators:(OI)(CI)F' "${account}:(RX)" /Q | Out-Null
    if ($LASTEXITCODE) { throw "icacls failed on $root" }
    # Own ACLs: anu-mcp build jobs (anu-jobs) must not be able to change the runner that holds secrets.
    $rights = [ordered]@{ runner = 'M'; w = 'M'; 'gha-temp' = 'M'; 'gha-cache' = 'M'; 'gha-tools' = 'RX'; 'gha-hooks' = 'RX'; 'gha-logs' = 'RX' }
    foreach ($name in $rights.Keys) {
        New-Item -ItemType Directory -Force "$root\$name" | Out-Null
        & icacls.exe "$root\$name" /inheritance:r /grant 'SYSTEM:(OI)(CI)F' 'Administrators:(OI)(CI)F' "${account}:(OI)(CI)$($rights[$name])" /Q | Out-Null
        if ($LASTEXITCODE) { throw "icacls failed on $name" }
    }

    foreach ($tool in 'node', 'git', 'gh', 'java', 'android-sdk') {
        if (Test-Path "$tools\$tool\.copied") { continue }
        & robocopy.exe "$source\$tool" "$tools\$tool" /E /R:1 /W:1 /NFL /NDL /NJH /NJS /XD "$source\android-sdk\emulator" "$source\android-sdk\system-images" "$source\android-sdk\.temp" | Out-Null
        if ($LASTEXITCODE -ge 8) { throw "copy of $tool failed ($LASTEXITCODE)" }
        Set-Content "$tools\$tool\.copied" $source
        "copied $tool"
    }
    # Gradle may add SDK packages.
    & icacls.exe "$tools\android-sdk" /grant "${account}:(OI)(CI)M" /T /Q | Out-Null

    if (!(Test-Path "$runner\config.cmd")) {
        $zip = "$root\gha-temp\runner.zip"
        Invoke-WebRequest $runnerUrl -OutFile $zip -UseBasicParsing
        if ((Get-FileHash $zip -Algorithm SHA256).Hash -ne $runnerSha) { throw 'runner download digest mismatch' }
        Expand-Archive $zip $runner -Force
        Remove-Item -LiteralPath $zip
    }
    Copy-Item "$PSScriptRoot\job-started.ps1" "$root\gha-hooks\job-started.ps1" -Force

    $path = @("$tools\node", "$tools\git\cmd", "$tools\git\bin", "$tools\gh\bin", "$tools\java\bin",
        [Environment]::GetEnvironmentVariable('Path', 'Machine')) -join ';'
    $vars = @("PATH=$path", "JAVA_HOME=$tools\java", "ANDROID_HOME=$tools\android-sdk",
        "GRADLE_USER_HOME=$root\gha-cache\gradle", "npm_config_cache=$root\gha-cache\npm",
        "TEMP=$root\gha-temp", "TMP=$root\gha-temp", 'PSExecutionPolicyPreference=Bypass',
        "ACTIONS_RUNNER_HOOK_JOB_STARTED=$root\gha-hooks\job-started.ps1")
    $utf8 = New-Object Text.UTF8Encoding $false
    [IO.File]::WriteAllText("$runner\.env", ($vars -join "`r`n"), $utf8)
    [IO.File]::WriteAllText("$runner\.path", $path, $utf8)

    if (!$configured) {
        $env:ACTIONS_RUNNER_INPUT_TOKEN = $token
        $env:ACTIONS_RUNNER_INPUT_WINDOWSLOGONPASSWORD = $password
        try {
            Push-Location $runner
            & .\config.cmd --unattended --url https://github.com/dirtyredz/star-sling --name anu-star-sling --labels star-sling-ci --work "$root\w" --runasservice --windowslogonaccount ".\$account"
            if ($LASTEXITCODE) { throw "registration failed ($LASTEXITCODE)" }
        } finally {
            Pop-Location
            Remove-Item Env:ACTIONS_RUNNER_INPUT_TOKEN, Env:ACTIONS_RUNNER_INPUT_WINDOWSLOGONPASSWORD -ErrorAction SilentlyContinue
        }
    }
    Restart-Service $service
    $info = Get-WmiObject Win32_Service -Filter "Name='$service'"
    "service $($info.State) $($info.StartMode) $($info.StartName)"
    'OK'
} catch {
    "FAILED: $($_.Exception.Message)"
    exit 1
} finally { Stop-Transcript | Out-Null }
