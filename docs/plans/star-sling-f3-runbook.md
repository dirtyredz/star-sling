# F3 runbook: rehearsal and live cutover (dk-7fed9e04)

Follows [Chosen scope](star-sling-family-boards.md#chosen-scope) and account step A4. The lead runs it in order. Skippy's "go" comes before section C. **Do not publish release 0.1.13 until C9 passes.**

## How to run a command

Every `node scripts/cloudflare/run.mjs ...` command ending in `--live` goes through `mcp__onepassword-vault__run_with_secrets`, never a shell. The steps below show only the arguments after `run.mjs`.

```json
{
  "cwd": "C:\\Users\\dirty\\projects\\star-sling",
  "command": "node scripts/cloudflare/run.mjs inventory --live",
  "env": { "STAR_SLING_CF_TOKEN": "op://Agents/Star Sling Cloudflare/credential" }
}
```

`--live` means "execute"; without it the runner prints a preview. No `staging` prefix means production. Live commands, reads included, need a clean checkout with `HEAD` equal to `origin/main`, so merge and push this code first and add no local commits during the cutover.

Tags: **[read]** changes nothing remote. **[mutates]** changes staging or production.

Save every output under `C:\private\star-sling\f3\` (outside Git). Names, IDs and exports never go into Git, tickets or staging.

## A. Live inventory (before the window)

1. **[read]** `inventory --live`: row counts and digests for `scores`, `shot_scores`, `player_pictures`.
2. **[read]** `moderate names 0 --live`: each name's best and picture ID. Note the `nolo` picture ID.
3. **[read]** `moderate devices --live`: device ID, last seen, revoked.
4. **[read]** `versions --live`: the version ID with the newest timestamp is the running Worker. Record it as `OLD_VERSION`.
5. Build the approved list (owner step). Each family device (owner phone, Lorelei's, wall board, others) opens the standings at a noted time; repeat step 3 and match on last seen. Record the installed app versions too. Get the owner's approval of the device IDs.
6. **[read]** `bookmark --live`.
7. **[read]** `export --output C:\private\star-sling\f3\before.sql --live`. D1 export can briefly interrupt the database. The plan names `.tmp/private/`; the runner refuses any path inside a repository.
8. Offline, no token, real-data rehearsal of the migration, from the checkout: `node scripts/cloudflare/rehearse.mjs C:\private\star-sling\f3\before.sql`. The "Before 0006" digests must equal the "After 0006" ones and step 1's, `board_scores` must show 0 rows, and the seeded count must equal the unrevoked devices.

## B. Staging rehearsal

Migrations are 0001 to 0006. **There is no 0007**: the Chosen scope cut it. Staging already has 0006, so the 0005 to 0006 step cannot be repeated there (A8 and `npm test` cover it).

1. **[read]** `staging inventory --live`, `staging moderate names 0 --live`, `staging versions --live` (record the newest ID as `STAGING_VERSION`).
2. **[mutates]** `staging migrate --live` (expected no-op), then `staging deploy --sharing family --live`.
3. **[read]** `staging bookmark --live` (record `STAGING_MARK`).
4. **[mutates]** A best written after the snapshot: `staging moderate raise <HEXID> <higher score> --live` on a synthetic name. Then `staging moderate names 0 --live` and save it.
5. **[mutates]** `staging restore --bookmark STAGING_MARK --live`. Record the printed undo bookmark.
6. **[read]** `staging moderate names 0 --live`: the raised best is gone, and `staging inventory --live` equals step 1.
7. **[mutates]** `staging moderate raise <HEXID> <higher score> --live` again from the file saved in step 4; read it back.
8. **[mutates]** Worker rollback: `staging rollback STAGING_VERSION --live`, **[read]** `staging versions --live`, then **[mutates]** `staging deploy --sharing family --live` to return.

## C. Live cutover (quiet window)

There is no maintenance or closed state (cut from scope). The old Worker keeps serving through steps 2 to 5; it ignores membership, so keep family devices idle. Members are fixed before the new Worker is deployed, so it never serves an unreviewed member.

1. **[read]** Repeat A1, A2, A3, A6 and A7 (export to `cutover-before.sql`). These are the baseline; record `MARK` from A6 and the time.
2. **[mutates]** `migrate --release-0006 --live`. This option is the only lift of the live 0006 hold; the migration's bytes stay pinned.
3. **[read]** `inventory --live` and `moderate names 0 --live`: `scores`, `shot_scores`, `player_pictures` and every best and picture ID equal step 1, and `board_scores` has 0 rows. A higher best from a real turn in between is the only acceptable difference. Otherwise go to D.
4. **[read]** `moderate members 0 --live`. Compare with the approved list (ask Skippy "ready" first).
5. **[mutates]** `moderate unadmit <id> --live` for each unapproved ID; `moderate admit <id> --live` for an approved one that is missing. Repeat step 4 until it matches.
6. **[mutates]** `deploy --sharing family --live`. It uploads the Worker at `HEAD` and checks bindings, cron and that a request without a token gets 401. If it fails, read `versions --live` before retrying.
7. **[mutates: adds one non-member device row that expires after 90 days]** Denied path, in PowerShell (no secret needed):

    ```powershell
    $h = 'https://starsling.dirtyredz.com'
    $t = (Invoke-RestMethod -Method Post "$h/v1/devices").token
    foreach ($m in 'Get','Post') {
      try { Invoke-RestMethod -Method $m "$h/v2/scores" -Headers @{Authorization="Bearer $t"} | Out-Null; "FAILED: $m allowed" }
      catch { "$m $([int]$_.Exception.Response.StatusCode)" }
    }
    ```

    Expect `Get 403` and `Post 403`.
8. Allowed path: the owner opens family standings on an installed device and sees the names. **[read]** `moderate devices --live` shows that ID just seen.
9. **[read]** `inventory --live` and `moderate names 0 --live` once more, compared with step 1. Only then publish release 0.1.13; install over the old app (no reinstall or data clear) and have the owner confirm the family data, including the `nolo` picture.

## D. Rollback

Never put the old Worker over migrated data; the runner refuses a live `rollback` while the membership tables exist.

1. **[read]** `moderate names 0 --live`, `inventory --live` and `export --output C:\private\star-sling\f3\failed.sql --live`, so writes made since the baseline are kept.
2. **[mutates, overwrites the whole database]** `restore --bookmark MARK --live`. Record the undo bookmark. If the new Worker is deployed it answers 503 until step 3; apps keep pending scores.
3. **[mutates]** Only if C6 ran: `rollback OLD_VERSION --live`, then **[read]** `versions --live`.
4. **[read]** `inventory --live` and `moderate names 0 --live` must equal the baseline.
5. **[mutates]** For each best in step 1 that is higher than the baseline: `moderate raise <HEXID> <score> --live`. It only raises an existing board 0 name.

The runner cannot re-apply a name first played, or a picture changed, after the baseline. Both are in `failed.sql`; tell Skippy.

A fault only in sharing (invitations, joining) does not need D: **[mutates]** `deploy --sharing off --live` blocks codes while member sync continues.

## Not built

| Plan item | State | Safe without it? |
|---|---|---|
| Migration 0007, membership generation, repeat reconciliation | Cut | Yes: C4 and C5 reconcile once. Devices registering after 0006 are not members. |
| Maintenance mode and drain | Cut | Yes in a quiet window: C3 compares and D restores. A turn played during C2 to C5 is saved by the old Worker. |
| Legacy bridge and retirement window | Cut | Yes: older apps on member devices keep syncing. |
| 0005 to 0006 apply on staging | Not possible, already applied | Covered by A8 and tests. Restore and Worker rollback are rehearsed in B. |
| Device names or app versions in `moderate devices` | Never planned | Yes: devices are matched by last seen (A5). |
