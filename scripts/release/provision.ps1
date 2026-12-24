[CmdletBinding()]
param([switch]$DryRun)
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

function Write-ProvisionStep([string]$Message) {
    Add-Content -LiteralPath $log -Value "$(Get-Date -Format o) $Message"
}
function New-VaultPassword {
    $bytes = New-Object byte[] 32
    $rng = [Security.Cryptography.RandomNumberGenerator]::Create()
    try { $rng.GetBytes($bytes) } finally { $rng.Dispose() }
    return [Convert]::ToBase64String($bytes)
}
function Save-VaultPassword([string]$Title, [string]$Value) {
    $item = @{ title = $Title; category = 'PASSWORD'; fields = @(
        @{ id = 'password'; type = 'CONCEALED'; purpose = 'PASSWORD'; value = $Value }
    ) } | ConvertTo-Json -Depth 5
    $null = $item | & op item create --vault Agents --format json - 2>$null
    if ($LASTEXITCODE -ne 0) { throw 'Vault write failed' }
}

try {
    [void][IO.Directory]::CreateDirectory($tmp)
    if ($DryRun) {
        Write-ProvisionStep 'Dry run. Would create signing password, PKCS12 document and independent leaderboard key in Agents, then record public certificate.'
    } else {
        Write-ProvisionStep 'Checking local pin and Agents inventory'
        if ((Get-Content -LiteralPath $record -Raw | ConvertFrom-Json).certificateSha256) { throw 'Already pinned' }
        $names = @('Star Sling signing password', 'Star Sling signing key', 'Star Sling leaderboard API key')
        $inventory = & op item list --vault Agents --format json 2>$null
        if ($LASTEXITCODE -ne 0 -or !$inventory) { throw 'Vault unavailable' }
        foreach ($item in ($inventory | ConvertFrom-Json)) {
            if ($names -contains $item.title) { throw 'Existing vault item' }
        }

        Write-ProvisionStep 'Generating permanent signing identity'
        $env:STAR_SLING_SIGN_PASSWORD = New-VaultPassword
        & keytool -genkeypair -keystore $key -storetype PKCS12 -alias star-sling -keyalg RSA -keysize 4096 -validity 10000 -dname 'CN=Star Sling' -storepass:env STAR_SLING_SIGN_PASSWORD -keypass:env STAR_SLING_SIGN_PASSWORD *> $null
        if ($LASTEXITCODE -ne 0) { throw 'Key generation failed' }
        $cert = [Security.Cryptography.X509Certificates.X509Certificate2]::new(
            $key, $env:STAR_SLING_SIGN_PASSWORD, [Security.Cryptography.X509Certificates.X509KeyStorageFlags]::EphemeralKeySet)
        $sha = [Security.Cryptography.SHA256]::Create()
        try {
            $pin = [BitConverter]::ToString($sha.ComputeHash($cert.RawData)).Replace('-', '').ToLowerInvariant()
        } finally { $sha.Dispose(); $cert.Dispose() }

        Write-ProvisionStep 'Storing signing password'
        Save-VaultPassword $names[0] $env:STAR_SLING_SIGN_PASSWORD
        Write-ProvisionStep 'Storing keystore document'
        $null = & op document create $key --title $names[1] --vault Agents --format json 2>$null
        if ($LASTEXITCODE -ne 0) { throw 'Document storage failed' }
        Write-ProvisionStep 'Storing independent leaderboard key'
        Save-VaultPassword $names[2] (New-VaultPassword)
        Write-ProvisionStep 'Recording public certificate'
        $json = @{ certificateSha256 = $pin; status = 'Provisioned' } | ConvertTo-Json
        [IO.File]::WriteAllText($record, $json + [Environment]::NewLine, [Text.UTF8Encoding]::new($false))
        Write-Output $pin
    }
    $ok = $true
} catch {
    $ok = $false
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
