<#
.SYNOPSIS
Made-up data that upgrade-check.ps1 writes over the old app's storage. Dot-source it; it only defines data.
.DESCRIPTION
One history per ScoreHistory case, with different names so a screen shows which database it read.
#>

# Rows are name, score, pending, picture id, level reached. The first row of a history is its recent primary player.
$histories = @(
    @{ Database = 'scores.db'; Suffix = ''; Players = @(@('Ada', 61, 0, 3, 3), @('Bea', 40, 0, 12, 2)) }
    @{ Database = 'local.db'; Suffix = '-local.db'; Players = @(@('Cleo', 55, 0, 16, 4), @('Dot', 22, 0, 0, 1)) }
    @{ Database = 'board-0.db'; Suffix = '-board-0.db'; Players = @(@('Eve', 48, 0, 1, 2), @('Fay', 19, 1, 7, 1)) }
    @{ Database = 'board-7.db'; Suffix = '-board-7.db'; Players = @(@('Finn', 73, 1, 6, 5), @('Gus', 31, 0, 9, 2)) }
)

# Shared-board rows: a pending upload, confirmed and unavailable names, a removed name, picture sync states.
function Get-SeedSql($history) {
    'DELETE FROM shot_bests; DELETE FROM remembered; DELETE FROM board_names; DELETE FROM player_pictures;'
    $recent = 1
    foreach ($player in $history.Players) {
        $name, $score, $pending, $picture, $level = $player
        $key = $name.ToLower()
        "INSERT INTO shot_bests VALUES ('$key','$name',$score,$pending,$recent,45000,$level);"
        "INSERT INTO board_names VALUES ('$key',$(1 - $pending),0,0);"
        "INSERT INTO player_pictures VALUES ('$key','$name',$picture,$pending);"
        $recent = 0
    }
    "INSERT INTO remembered VALUES ('$($history.Players[1][0])');"
    "INSERT INTO board_names VALUES ('hal',0,0,1);"
    "INSERT INTO board_names VALUES ('ivy',2,0,0);"
}

# A joined, accepted adult device that moved from the first release. Fixture builds are offline, so
# `legacy` alone picks the history on screen: local.db when true, scores.db when false.
function Get-DevicePrefs([bool]$legacy) {
    @{
        token = 'upgrade-check-not-a-token'; legacy = $legacy; board = [long]7; terms = 1; required = 1
        enabled = $true; provisional = $false; age = 'Adult'; originalFamily = $false
    }
}

# Every preferences file the app reads, as name -> (key -> value). The value's type picks the XML tag.
function Get-SeedPrefs {
    $files = @{
        'device' = Get-DevicePrefs $true
        'settings' = @{ sound = $false; music = $false }
        'account-consent' = @{ saving = 'On' }
        # Off, so a build that still has the switch shows the primary player's home.
        'phonePlayers' = @{ showMore = 'false' }
        'personal-players' = @{}
    }
    # One saved player per account and save-status state: saved, waiting to save, needs review.
    $saves = @(
        @{ id = 'saved'; label = 'Jo'; version = 2; queued = 2; review = $false }
        @{ id = 'waiting'; label = 'Kim'; version = 3; queued = 2; review = $false }
        @{ id = 'review'; label = 'Lee'; version = 4; queued = 2; review = $true }
    )
    foreach ($save in $saves) {
        $files['personal-players']["upgrade-$($save.id)"] = [ordered]@{
            account = 'upgrade-account'; profile = "profile-$($save.id)"; revision = 3; saved = 1700000000
            version = $save.version; queued = $save.queued; review = $save.review; label = $save.label
            picture = 4; best = 33; level = 2; owned = @('background.beacon-bay', 'launcher.sunstrike')
            background = 'background.beacon-bay'; launcher = 'launcher.sunstrike'
        } | ConvertTo-Json -Compress
    }
    foreach ($history in $histories) {
        $files['phonePlayers']["primary$($history.Suffix)"] = $history.Players[0][0].ToLower()
        $levels = @{}
        $store = @{}
        foreach ($player in $history.Players) {
            $key = $player[0].ToLower()
            $levels[$key] = [int]$player[4]
            $store[$key] = 'background.tide-gates'
            $store["$key.launcher"] = 'launcher.ice-shard'
            $store["$key.balloons"] = 'balloon.ripples'
            $store["$key.owned"] = 'background.tide-gates,launcher.ice-shard,balloon.ripples'
        }
        $files["levels$($history.Suffix)"] = $levels
        $files["backgrounds$($history.Suffix)"] = $store
    }
    $files
}

function ConvertTo-PrefsXml($values) {
    '<?xml version="1.0" encoding="utf-8" standalone="yes" ?>'
    '<map>'
    foreach ($key in $values.Keys) {
        $value = $values[$key]
        $name = [Security.SecurityElement]::Escape($key)
        if ($value -is [bool]) { "<boolean name=`"$name`" value=`"$("$value".ToLower())`" />" }
        elseif ($value -is [int]) { "<int name=`"$name`" value=`"$value`" />" }
        elseif ($value -is [long]) { "<long name=`"$name`" value=`"$value`" />" }
        else { "<string name=`"$name`">$([Security.SecurityElement]::Escape($value))</string>" }
    }
    '</map>'
}
