<#
.SYNOPSIS
Creates the .staging signing key on ANU once and prints its certificate fingerprints.
#>
# Creates the isolated signing key for the .staging build on ANU, once, and prints its public fingerprints.
# Dry run by default; -Apply creates the key. An existing key is never overwritten.
# The key and password stay in G:\star-sling-ci\signing on ANU. anu-mcp's project purge deletes that folder.
param(
  [switch]$Apply,
  [switch]$DryRun,
  [switch]$Direct
)
$ErrorActionPreference = 'Stop'
if ($DryRun) { $Apply = $false }

if (-not $Direct -and $env:COMPUTERNAME -ne 'ANU') {
  $remote = 'star-sling-staging-signer.ps1'
  scp -q $PSCommandPath "anu:$remote"
  if ($LASTEXITCODE -ne 0) { Write-Output 'FAILED: cannot copy to ANU'; exit 1 }
  $flags = if ($Apply) { '-Direct -Apply' } else { '-Direct' }
  ssh anu "powershell -NoProfile -ExecutionPolicy Bypass -File .\$remote $flags; `$code = `$LASTEXITCODE; Remove-Item .\$remote; exit `$code"
  exit $LASTEXITCODE
}

$folder = 'G:\star-sling-ci\signing'
$store = Join-Path $folder 'staging.p12'
$settings = Join-Path $folder 'staging.properties'
$alias = 'starsling-staging'
$keytool = 'C:\Tools\temurin-17\bin\keytool.exe'
$log = Join-Path $env:TEMP 'star-sling-staging-signer.log'
Start-Transcript -Path $log -Append | Out-Null
try {
  if (-not (Test-Path $keytool)) { throw "keytool not found at $keytool" }
  $haveStore = Test-Path $store
  $haveSettings = Test-Path $settings
  if ($haveStore -ne $haveSettings) { throw "Only one of $store and $settings exists. Nothing was changed." }

  if (-not $haveStore) {
    if (-not $Apply) {
      Write-Output "DRY RUN: would create $store and $settings. Run again with -Apply."
      Write-Output 'OK'
      return
    }
    New-Item -ItemType Directory -Force $folder | Out-Null
    # Build jobs (anu-jobs) may read the key but not replace it.
    icacls $folder /inheritance:r /grant:r 'SYSTEM:(OI)(CI)F' 'Administrators:(OI)(CI)F' 'anu-jobs:(OI)(CI)R' | Out-Null
    if ($LASTEXITCODE -ne 0) { throw 'Cannot restrict the signing folder' }
    $bytes = New-Object byte[] 32
    [Security.Cryptography.RandomNumberGenerator]::Create().GetBytes($bytes)
    $env:STAGING_STORE_PASSWORD = [BitConverter]::ToString($bytes).Replace('-', '')
    & $keytool -genkeypair -keystore $store -storetype PKCS12 -storepass:env STAGING_STORE_PASSWORD `
      -alias $alias -keyalg RSA -keysize 4096 -validity 10000 -dname 'CN=Star Sling Staging'
    if ($LASTEXITCODE -ne 0) { throw 'keytool could not create the key' }
    $lines = @(
      'storeFile=staging.p12'
      "storePassword=$($env:STAGING_STORE_PASSWORD)"
      "keyAlias=$alias"
      "keyPassword=$($env:STAGING_STORE_PASSWORD)"
    )
    [IO.File]::WriteAllText($settings, ($lines -join "`n") + "`n")
  } else {
    Write-Output "Key already exists at $store; keeping it."
    $password = Get-Content $settings | Where-Object { $_ -like 'storePassword=*' }
    $env:STAGING_STORE_PASSWORD = $password.Substring('storePassword='.Length)
  }

  $listing = & $keytool -list -v -keystore $store -storepass:env STAGING_STORE_PASSWORD -alias $alias
  if ($LASTEXITCODE -ne 0) { throw 'keytool could not read the key' }
  $listing | Where-Object { $_ -match '^\s*SHA(1|256):' } | ForEach-Object { Write-Output $_.Trim() }
  Write-Output 'OK'
} catch {
  Write-Output "FAILED: $($_.Exception.Message)"
  exit 1
} finally {
  Remove-Item Env:STAGING_STORE_PASSWORD -ErrorAction SilentlyContinue
  Stop-Transcript | Out-Null
}
