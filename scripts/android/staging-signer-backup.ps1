<#
.SYNOPSIS
Backs up the ANU staging signing key to this PC, DPAPI-encrypted, and verifies or restores it.
#>
# Default: back up (dry run; -Apply writes). -Verify compares the backup with ANU. -Restore puts
# missing files back on ANU (dry run; -Apply writes). Nothing different is ever overwritten.
# The key and password are only held in memory here: never printed, logged or written in plaintext.
# DPAPI CurrentUser: only this Windows user on this PC can decrypt the backup.
param(
  [switch]$Apply,
  [switch]$DryRun,
  [switch]$Verify,
  [switch]$Restore,
  [string]$RemoteFolder = 'G:\star-sling-ci\signing'
)
$ErrorActionPreference = 'Stop'
if ($DryRun) { $Apply = $false }
Add-Type -AssemblyName System.Security

$names = 'staging.p12', 'staging.properties'
$sha1 = '68:57:7E:52:8F:A2:B2:FE:B8:55:11:5D:6E:9A:86:E0:5F:68:32:56'
$state = Join-Path $env:USERPROFILE '.local-state\star-sling'
$backup = Join-Path $state 'staging-signer'
$log = Join-Path $state 'staging-signer-backup.log'

function Write-Log([string]$message) {
  Write-Output $message
  Add-Content -Path $log -Value "$(Get-Date -Format s) $message"
}

# Runs a script on ANU. Secrets travel on stdin and stdout only, never on a command line.
function Invoke-Anu([string]$script, [string[]]$stdin) {
  $prelude = "`$ErrorActionPreference='Stop';`$ProgressPreference='SilentlyContinue';`$folder='$RemoteFolder';"
  $encoded = [Convert]::ToBase64String([Text.Encoding]::Unicode.GetBytes($prelude + $script))
  $output = $stdin | ssh anu "powershell -NoProfile -NonInteractive -EncodedCommand $encoded"
  if ($LASTEXITCODE -ne 0) { throw 'The command on ANU failed' }
  $output
}

function Get-Sha256([byte[]]$bytes) {
  [BitConverter]::ToString([Security.Cryptography.SHA256]::Create().ComputeHash($bytes)).Replace('-', '')
}

# SHA-256 of each file on ANU, or 'missing'.
function Get-AnuHash {
  $hashes = @{}
  $script = @'
foreach ($name in 'staging.p12', 'staging.properties') {
  $path = Join-Path $folder $name
  if (Test-Path -LiteralPath $path) { "$name $((Get-FileHash -LiteralPath $path -Algorithm SHA256).Hash)" }
  else { "$name missing" }
}
'@
  foreach ($line in Invoke-Anu $script) {
    $name, $hash = $line -split ' ', 2
    $hashes[$name] = $hash
  }
  foreach ($name in $names) { if (-not $hashes[$name]) { throw "ANU did not report $name" } }
  $hashes
}

# Decrypted backup bytes by file name; files not backed up yet are absent.
function Read-Backup {
  $files = @{}
  foreach ($name in $names) {
    $path = Join-Path $backup "$name.dpapi"
    if (Test-Path -LiteralPath $path) {
      $files[$name] = [Security.Cryptography.ProtectedData]::Unprotect(
        [IO.File]::ReadAllBytes($path), $null, 'CurrentUser')
    }
  }
  $files
}

# Proves the backed-up password opens the backed-up key and that it is the registered certificate.
function Test-Certificate($files) {
  $line = [Text.Encoding]::UTF8.GetString($files['staging.properties']) -split "`n" |
    Where-Object { $_ -like 'storePassword=*' }
  $password = $line.Trim().Substring('storePassword='.Length)
  $flags = [Security.Cryptography.X509Certificates.X509KeyStorageFlags]::EphemeralKeySet
  $certificate = New-Object Security.Cryptography.X509Certificates.X509Certificate2(
    $files['staging.p12'], $password, $flags)
  $thumbprint = ($certificate.Thumbprint -replace '(..)(?!$)', '$1:')
  if ($thumbprint -ne $sha1) { throw "Certificate SHA-1 is $thumbprint, expected $sha1" }
  Write-Log "Backup opens with its password. Certificate SHA-1 $thumbprint"
}

function Invoke-Backup {
  $anu = Get-AnuHash
  $files = Read-Backup
  foreach ($name in $names) {
    if ($anu[$name] -eq 'missing') { throw "$name is missing on ANU. Nothing was changed." }
    if ($files[$name] -and (Get-Sha256 $files[$name]) -ne $anu[$name]) {
      throw "The backup of $name differs from ANU. Nothing was changed."
    }
  }
  $needed = @($names | Where-Object { -not $files[$_] })
  if (-not $needed) { Write-Log "Backup in $backup already matches ANU."; return }
  if (-not $Apply) {
    Write-Log "DRY RUN: would back up $($needed -join ', ') to $backup. Run again with -Apply."
    return
  }

  New-Item -ItemType Directory -Force $backup | Out-Null
  $sid = [Security.Principal.WindowsIdentity]::GetCurrent().User.Value
  icacls $backup /inheritance:r /grant:r "*${sid}:(OI)(CI)F" | Out-Null
  if ($LASTEXITCODE -ne 0) { throw 'Cannot restrict the backup folder' }

  $script = @'
foreach ($name in 'staging.p12', 'staging.properties') {
  "$name $([Convert]::ToBase64String([IO.File]::ReadAllBytes((Join-Path $folder $name))))"
}
'@
  foreach ($line in Invoke-Anu $script) {
    $name, $data = $line -split ' ', 2
    if ($needed -notcontains $name) { continue }
    $bytes = [Convert]::FromBase64String($data)
    if ((Get-Sha256 $bytes) -ne $anu[$name]) { throw "$name changed or was damaged in transit" }
    $sealed = [Security.Cryptography.ProtectedData]::Protect($bytes, $null, 'CurrentUser')
    $stream = [IO.File]::Open((Join-Path $backup "$name.dpapi"), 'CreateNew')
    try { $stream.Write($sealed, 0, $sealed.Length) } finally { $stream.Dispose() }
    Write-Log "Backed up $name"
  }
  Invoke-Verify
}

function Invoke-Verify {
  $anu = Get-AnuHash
  $files = Read-Backup
  foreach ($name in $names) {
    if (-not $files[$name]) { throw "No backup of $name in $backup" }
    if ((Get-Sha256 $files[$name]) -ne $anu[$name]) { throw "$name on ANU is $($anu[$name]) and does not match the backup" }
    Write-Log "$name matches ANU, SHA-256 $($anu[$name])"
  }
  Test-Certificate $files
}

function Invoke-Restore {
  $files = Read-Backup
  foreach ($name in $names) { if (-not $files[$name]) { throw "No backup of $name in $backup" } }
  Test-Certificate $files
  $anu = Get-AnuHash
  foreach ($name in $names) {
    if ($anu[$name] -ne 'missing' -and $anu[$name] -ne (Get-Sha256 $files[$name])) {
      throw "$name on ANU differs from the backup. Nothing was changed."
    }
  }
  $needed = @($names | Where-Object { $anu[$_] -eq 'missing' })
  if (-not $needed) { Write-Log "Nothing to restore: $RemoteFolder already matches the backup."; return }
  if (-not $Apply) {
    Write-Log "DRY RUN: would restore $($needed -join ', ') to $RemoteFolder. Run again with -Apply."
    return
  }

  # Same folder permissions as staging-signer.ps1: build jobs read the key but cannot replace it.
  # An existing folder, such as one left by a failed run, is checked before each write and never loosened.
  $script = @'
function Test-Restricted {
  $acl = Get-Acl -LiteralPath $folder
  $sid = [Security.Principal.SecurityIdentifier]
  $jobs = (New-Object Security.Principal.NTAccount('anu-jobs')).Translate($sid).Value
  $read = [int][Security.AccessControl.FileSystemRights]'Read, Synchronize'
  $broad = $acl.GetAccessRules($true, $true, $sid) | Where-Object {
    $_.AccessControlType -eq 'Allow' -and $_.IdentityReference.Value -notin 'S-1-5-18', 'S-1-5-32-544' -and
    ($_.IdentityReference.Value -ne $jobs -or ([int]$_.FileSystemRights -band -bnot $read))
  }
  $acl.AreAccessRulesProtected -and -not $broad
}
if (-not (Test-Path -LiteralPath $folder)) {
  New-Item -ItemType Directory -Force $folder | Out-Null
  icacls $folder /inheritance:r /grant:r 'SYSTEM:(OI)(CI)F' 'Administrators:(OI)(CI)F' 'anu-jobs:(OI)(CI)R' | Out-Null
  if ($LASTEXITCODE -ne 0) { throw 'Cannot restrict the signing folder' }
}
foreach ($line in ([Console]::In.ReadToEnd() -split "`n")) {
  # Windows PowerShell 5.1 can put a byte-order mark before the first name, so match the names.
  if ($line -notmatch '(staging\.(?:p12|properties)) ([A-Za-z0-9+/=]+)') { continue }
  $name = $Matches[1]
  $bytes = [Convert]::FromBase64String($Matches[2])
  if (-not (Test-Restricted)) { "REFUSED $folder has broader permissions than the signing folder"; exit 0 }
  $stream = [IO.File]::Open((Join-Path $folder $name), 'CreateNew')
  try { $stream.Write($bytes, 0, $bytes.Length) } finally { $stream.Dispose() }
}
'@
  $result = Invoke-Anu $script @($needed | ForEach-Object { "$_ $([Convert]::ToBase64String($files[$_]))" })
  $refused = $result | Where-Object { $_ -like 'REFUSED *' }
  if ($refused) { throw "$refused. Nothing was written there. Fix or remove the folder, then run again." }
  $anu = Get-AnuHash
  foreach ($name in $needed) {
    if ($anu[$name] -ne (Get-Sha256 $files[$name])) { throw "$name was not restored correctly" }
    Write-Log "Restored $name to $RemoteFolder"
  }
}

try {
  New-Item -ItemType Directory -Force $state | Out-Null
  if ($Verify) { Invoke-Verify } elseif ($Restore) { Invoke-Restore } else { Invoke-Backup }
  Write-Log 'OK'
} catch {
  Write-Log "FAILED: $($_.Exception.Message)"
  exit 1
}
