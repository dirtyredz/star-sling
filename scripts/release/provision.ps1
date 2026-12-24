<#
.SYNOPSIS
Creates the Star Sling signing identity and leaderboard key in the vault. Owner-run.
.DESCRIPTION
Dry run by default (-DryRun also accepted); -Live performs the vault writes. Logs to .tmp and ends OK or FAILED.
#>
[CmdletBinding()]
param([switch]$Live, [switch]$DryRun)
Set-StrictMode -Version Latest
$ErrorActionPreference = 'Stop'
$root = [IO.Path]::GetFullPath((Join-Path $PSScriptRoot '../..'))
$record = Join-Path $root 'src/android/releases/signing-certificate.json'
$tmp = Join-Path $root '.tmp'
$id = [guid]::NewGuid().ToString()
$key = Join-Path $tmp "signing-$id.p12"
$log = Join-Path $tmp "provision-$id.log"
$previous = $env:STAR_SLING_SIGN_PASSWORD
$ok = $false
$step = 'Preparing log'
$secrets = @()

function Write-ProvisionStep([string]$Message) {
    $script:step = $Message
    Add-Content -LiteralPath $log -Value "$(Get-Date -Format o) $Message"
}
function New-VaultPassword {
    $bytes = New-Object byte[] 32
    $rng = [Security.Cryptography.RandomNumberGenerator]::Create()
    try { $rng.GetBytes($bytes) } finally { $rng.Dispose() }
    return [Convert]::ToBase64String($bytes)
}
# Windows PowerShell 5.1 turns redirected native stderr into a terminating error under 'Stop'.
function Invoke-Native([string]$Failure, [scriptblock]$Command, [switch]$ReportStdout) {
    $ErrorActionPreference = 'Continue'
    $output = @(& $Command 2>&1)
    if ($LASTEXITCODE -ne 0) {
        $detail = @($output | Where-Object { $ReportStdout -or $_ -is [Management.Automation.ErrorRecord] }) -join ' '
        throw "$Failure (exit $LASTEXITCODE): $detail"
    }
    $output | Where-Object { $_ -isnot [Management.Automation.ErrorRecord] }
}
function Save-VaultPassword([string]$Title, [string]$Value) {
    $item = @{ title = $Title; category = 'PASSWORD'; fields = @(
        @{ id = 'password'; type = 'CONCEALED'; purpose = 'PASSWORD'; value = $Value }
    ) } | ConvertTo-Json -Depth 5
    $null = Invoke-Native 'Vault write failed' { $item | & op item create --vault Agents --format json - }
}

try {
    [void][IO.Directory]::CreateDirectory($tmp)
    Write-Output "Log: $log"
    if ($DryRun -or !$Live) {
        Write-ProvisionStep 'Dry run. Would create signing password, PKCS12 document and independent leaderboard key in Agents, then record public certificate.'
        Write-Output 'Dry run: nothing was written to the vault. Pass -Live to provision.'
    } else {
        Write-ProvisionStep 'Checking local pin and Agents inventory'
        if ((Get-Content -LiteralPath $record -Raw | ConvertFrom-Json).certificateSha256) { throw 'Already pinned' }
        $names = @('Star Sling signing password', 'Star Sling signing key', 'Star Sling leaderboard API key')
        $inventory = Invoke-Native 'Vault unavailable' { & op item list --vault Agents --format json }
        if (!$inventory) { throw 'Vault unavailable: empty inventory' }
        foreach ($item in ($inventory | ConvertFrom-Json)) {
            if ($names -contains $item.title) { throw 'Existing vault item' }
        }

        Write-ProvisionStep 'Generating permanent signing identity'
        $env:STAR_SLING_SIGN_PASSWORD = New-VaultPassword
        $secrets += $env:STAR_SLING_SIGN_PASSWORD
        $null = Invoke-Native 'Key generation failed' -ReportStdout {
            & keytool -genkeypair -keystore $key -storetype PKCS12 -alias star-sling -keyalg RSA -keysize 4096 -validity 10000 -dname 'CN=Star Sling' -storepass:env STAR_SLING_SIGN_PASSWORD -keypass:env STAR_SLING_SIGN_PASSWORD
        }
        $cert = [Security.Cryptography.X509Certificates.X509Certificate2]::new(
            $key, $env:STAR_SLING_SIGN_PASSWORD, [Security.Cryptography.X509Certificates.X509KeyStorageFlags]::EphemeralKeySet)
        $sha = [Security.Cryptography.SHA256]::Create()
        try {
            $pin = [BitConverter]::ToString($sha.ComputeHash($cert.RawData)).Replace('-', '').ToLowerInvariant()
        } finally { $sha.Dispose(); $cert.Dispose() }

        Write-ProvisionStep 'Storing signing password'
        Save-VaultPassword $names[0] $env:STAR_SLING_SIGN_PASSWORD
        Write-ProvisionStep 'Storing keystore document'
        $null = Invoke-Native 'Document storage failed' { & op document create $key --title $names[1] --vault Agents --format json }
        Write-ProvisionStep 'Storing independent leaderboard key'
        $apiKey = New-VaultPassword
        $secrets += $apiKey
        Save-VaultPassword $names[2] $apiKey
        Write-ProvisionStep 'Recording public certificate'
        $json = @{ certificateSha256 = $pin; status = 'Provisioned' } | ConvertTo-Json
        [IO.File]::WriteAllText($record, $json + [Environment]::NewLine, [Text.UTF8Encoding]::new($false))
        Write-Output $pin
    }
    $ok = $true
} catch {
    $ok = $false
    $message = $_.Exception.Message
    foreach ($secret in $secrets) { $message = $message.Replace($secret, '[redacted]') }
    $failure = "Failed step: $step. Error: $message"
    Write-Output $failure
    try { Add-Content -LiteralPath $log -Value "$(Get-Date -Format o) $failure" } catch { Write-Output 'Log write failed' }
} finally {
    $env:STAR_SLING_SIGN_PASSWORD = $previous
    try {
        if (Test-Path -LiteralPath $key) { Remove-Item -LiteralPath $key -Force }
    } catch { $ok = $false }
}
$status = if ($ok) { 'OK' } else { 'FAILED' }
try { Write-ProvisionStep $status } catch { $status = 'FAILED' }
Write-Output $status
if ($status -eq 'FAILED') { exit 1 }
exit 0
