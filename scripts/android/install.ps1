[CmdletBinding()]
param(
    [Parameter(Mandatory)][ValidateNotNullOrEmpty()][string]$Serial,
    [Parameter(Mandatory)][ValidateNotNullOrEmpty()][string]$Apk,
    [switch]$Live
)
Set-StrictMode -Version Latest
$ErrorActionPreference = 'Stop'
$root = [IO.Path]::GetFullPath((Join-Path $PSScriptRoot '../..'))
$package = 'com.dirtyredz.starsling'
$pin = (Get-Content -Raw (Join-Path $root 'src/android/releases/signing-certificate.json') | ConvertFrom-Json).certificateSha256
if (!$pin -or $pin -cnotmatch '^[a-f0-9]{64}$' -or $pin -match '^0+$') { throw 'Provision signing first' }
$tools = Join-Path $env:ANDROID_HOME 'build-tools/35.0.0'
$adb = Join-Path $env:ANDROID_HOME 'platform-tools/adb.exe'
$Apk = (Resolve-Path -LiteralPath $Apk).Path

function Read-ApkIdentity([string]$File) {
    $output = & java -jar (Join-Path $tools 'lib/apksigner.jar') verify --print-certs $File
    if ($LASTEXITCODE) { throw 'APK verification failed' }
    $hashes = [regex]::Matches(($output -join "\n"), 'Signer #\d+ certificate SHA-256 digest: ([a-f0-9]+)')
    if ($hashes.Count -ne 1 -or $hashes[0].Groups[1].Value -cne $pin) { throw 'Unexpected signer' }
    $badging = & (Join-Path $tools 'aapt.exe') dump badging $File
    if ($LASTEXITCODE -or ($badging -join "\n") -cnotmatch "^package: name='com\.dirtyredz\.starsling' versionCode='(\d+)' versionName='([^']+)'") {
        throw 'Unexpected APK identity'
    }
    return @{ Code = [long]$Matches[1]; Name = $Matches[2] }
}

function Read-DeviceIdentity {
    $packages = & $adb -s $Serial shell pm list packages $package
    if ($LASTEXITCODE) { throw 'Package lookup failed' }
    if ($packages -cnotcontains "package:$package") { return $null }
    $paths = & $adb -s $Serial shell pm path $package
    if ($LASTEXITCODE -or @($paths).Count -ne 1 -or $paths -isnot [string] -or $paths -cnotmatch '^package:(/.+/base\.apk)$') {
        throw 'Expected one installed base APK'
    }
    $remote = $Matches[1]
    $file = Join-Path $root ('.tmp/installed-' + [guid]::NewGuid() + '.apk')
    try {
        $null = & $adb -s $Serial pull $remote $file
        if ($LASTEXITCODE) { throw 'Cannot read installed APK' }
        return Read-ApkIdentity $file
    } finally {
        if (Test-Path -LiteralPath $file) { Remove-Item -LiteralPath $file -Force }
    }
}

[void][IO.Directory]::CreateDirectory((Join-Path $root '.tmp'))
$target = Read-ApkIdentity $Apk
$installed = Read-DeviceIdentity
if ($installed -and ($installed.Code -gt $target.Code -or
    ($installed.Code -eq $target.Code -and $installed.Name -cne $target.Name))) { throw 'Version conflict' }
if (!$Live) {
    Write-Output "Dry run. Would install $package $($target.Name) ($($target.Code)) on $Serial"
    return
}
& $adb -s $Serial install -r $Apk
if ($LASTEXITCODE) { throw 'Installation failed' }
$after = Read-DeviceIdentity
if (!$after -or $after.Code -ne $target.Code -or $after.Name -cne $target.Name) { throw 'Installed version mismatch' }
Write-Output "Verified $package $($after.Name) ($($after.Code)) on $Serial"
