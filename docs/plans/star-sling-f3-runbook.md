# F3 runbook: rehearsal and live cutover (dk-7fed9e04)

> **Retired (dk-43ef71a7).** Game-services is the permanent production operator of this backend. The deploy, migrate, rollback and recover steps below must not be run from Star Sling, and its command lines refuse them. Kept as history.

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
2. **[read]** `moderate names 0 --live`: each name's best and picture ID. Note every picture ID; this list is the picture baseline. (The `nolo` picture named in the older plan is not on the server: production inventory of 2026-12-26 has no such name, so it is at most on a device, which the cutover does not touch.)
3. **[read]** `moderate devices --live`: device ID, last seen, revoked.
4. **[read]** `versions --live`: the version ID with the newest timestamp is the running Worker. Record it as `OLD_VERSION`.
5. Approved list: **Skippy accepted the default 2026-12-26**: every unrevoked device stays approved (what 0006 seeds, and no more access than today's open board). No owner approval step; the owner can remove any device later (`moderate unadmit <id>`). A family device not in step 3 was never registered and needs a join code.
6. **[read]** `bookmark --live`.
7. **[read]** `export --output C:\private\star-sling\f3\before.sql --live`. D1 export can briefly interrupt the database. The plan names `.tmp/private/`; the runner refuses any path inside a repository.
8. Offline, no token, real-data rehearsal of the migration, from the checkout: `node scripts/cloudflare/rehearse.mjs C:\private\star-sling\f3\before.sql`. The "Before 0006" digests must equal the "After 0006" ones and step 1's, `board_scores` must show 0 rows, and the seeded count must equal the unrevoked devices.

## B. Staging rehearsal

Release 1 is migrations 0001 to 0006 and **no 0007**. `HEAD` now includes 0007, so add `--ref 46d68c9` (release 1) to both `staging deploy` commands below; the family names rehearsal is E1. Staging already has 0006, so the 0005 to 0006 step cannot be repeated there (A8 and `npm test` cover it).

1. **[read]** `staging inventory --live`, `staging moderate names 0 --live`, `staging versions --live` (record the newest ID as `STAGING_VERSION`).
2. **[mutates]** `staging deploy --ref 46d68c9 --sharing family --live`. No `staging migrate` is needed for this step. Staging recorded `0005_widen_player_pictures` after `0006_private_boards`, which the runner accepts on staging only. Production order is correct.
3. **[read]** `staging bookmark --live` (record `STAGING_MARK`).
4. **[mutates]** Writes after the snapshot. Save this as `C:\private\star-sling\f3\synthetic.json`, using an existing synthetic name for `ava` with a score above its best, then run `staging recover --reapply C:\private\star-sling\f3\synthetic.json --live`:

    ```json
    {
      "scores": [
        { "canonical": "ava", "name": "Ava", "score": 999 },
        { "canonical": "zed", "name": "Zed", "score": 7 }
      ],
      "pictures": [{ "canonical": "zed", "picture_id": 0, "extra_id": 14 }]
    }
    ```

5. **[read]** `staging moderate names 0 --live` and save it.
6. **[mutates]** `staging recover --bookmark STAGING_MARK --capture C:\private\star-sling\f3\staging-capture.json --live`. Record the printed undo bookmark. This leaves the maintenance Worker on staging (503 to everything) until step 8. A failure saying the maintenance Worker was not confirmed restores nothing.
7. **[read]** `staging moderate names 0 --live` must equal step 5: the new name, the raised best and the picture survived. This is also the first real run of the upload block; any failure stops the cutover.
8. **[mutates]** Worker rollback: `staging rollback STAGING_VERSION --live`, **[read]** `staging versions --live`, then **[mutates]** `staging deploy --ref 46d68c9 --sharing family --live` to return.

## C. Live cutover (quiet window)

Done: production is at 0006 with the release 1 Worker (v0.1.13 = `46d68c9`, version `cde1be8d-341b-405f-aa45-a74fa8525af8`). The next live change is [E](#e-family-names-rollout-migration-0007).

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
9. **[read]** `inventory --live` and `moderate names 0 --live` once more, compared with step 1. Only then does Skippy sign: **signing publishes** (`sign_android_release_profile` runs `src/android/releases/publish.mjs`, which ends by publishing the release to the family updater), so the draft stays unsigned until F3 is verified; follow [Family devices after publish](#family-devices-after-publish), install over the old app (no reinstall or data clear) and have the owner confirm the family data, including each name's picture.

## D. Rollback

Restore D1 first, then put a Worker back that matches the restored schema. The bookmark decides which case applies. The runner refuses a live `rollback` while the membership tables exist.

**Once the family names APK is published, never deploy a Worker without the roster response** (the pre-0006 Worker, release 1 `cde1be8d` or `46d68c9`, or a revert to either). That APK requires `roster` in `/v2/scores?totals=1&roster=1`; without it family sync stops and queued scores stay on the devices, although `deploy`'s own checks still pass. The fallback is a roster-capable Worker: roll forward, or revert in a way that keeps the roster response.

A fault in the Worker only, with good data, needs no restore: fix it on `main` (or revert, within the rule above), then **[mutates]** `deploy --sharing family --live`.

### Check after any fallback Worker

Needed once the APK is published; `deploy` only checks that a request without a token gets 401. Run it from an already approved family device with the installed app. Do not register or admit any device for it.

1. **[read]** `moderate members 0 --live` and save it.
2. **[mutates]** On that device, play a turn that beats that player's best (one queued while sync was down also counts), then open family standings and see them show and refresh. The app cannot do that unless the Worker returns `roster`.
3. **[read]** `moderate names 0 --live` shows that score, and `moderate members 0 --live` has the same member IDs and `revoked` flags as step 1 (compare only those: `last_seen` changes when the device syncs). Never post a made-up score to live.

### D1. Restore (both cases)

**[mutates, deploys the Worker and overwrites the whole database]** `recover --bookmark <MARK> --capture C:\private\star-sling\f3\capture.json --live`, with a capture file that does not exist yet. In one run it blocks score, picture and family name writes, captures every board 0 name, best and picture and the whole `family_names` table, deploys a maintenance Worker that answers 503 to everything, confirms from the Cloudflare deployments API that it is the only version serving, restores, then puts back missing names, higher bests, changed pictures and missing family names (skipping removed ones, never respelling). It never lowers a best. Record the undo bookmark.

- It ends in one of two results. `OK. Reapplied ...` means everything is back. A failure reading `Reapplied ... but NOT <n> family names` means the database now predates 0007: scores and pictures are back, family names are in the capture file only.
- The apps keep a refused upload queued. The restore removes the database block, so the maintenance Worker takes over until D2 or D3 finishes, whatever the database holds.
- If it fails before restoring, including when the maintenance Worker is not confirmed, it drops the database block; run it again with a new capture file. The maintenance Worker may still be serving, so nothing syncs until a rerun finishes or a Worker is put back.
- If it fails after the capture file is written and the restore happened, without either result above, run **[mutates]** `recover --reapply C:\private\star-sling\f3\capture.json --live`, as often as needed. Never rerun `--bookmark` for this: the new capture would hold only the restored data.

Keep the capture file in all cases.

### D2. The restore ends before 0006 (`MARK` from C1)

**Only before the family names APK is published.** After that, do not put the old Worker back: installed new APKs could not sync with it. Leave the maintenance Worker up (scores stay queued) and go straight to the four "return to family boards" steps below, then run the [check](#check-after-any-fallback-worker).

Before publication the old Worker comes back. It cannot show family names; the capture file keeps them for a later replay.

1. **[mutates]** After either D1 result: `rollback OLD_VERSION --live`, where `OLD_VERSION` is the pre-0006 Worker from A4 (never `cde1be8d`, which needs the 0006 tables). Needed even if C6 never ran.
2. **[read]** `versions --live`, `inventory --live` and `moderate names 0 --live`: the baseline plus what the capture added.

To return to family boards later:

1. **[mutates]** `migrate --release-0006 --live` (applies 0006 and 0007 from `HEAD`).
2. **[mutates]** `recover --reapply C:\private\star-sling\f3\capture.json --live`. This also puts the captured board 0 pictures back over any changed since.
3. Review members again (C4 and C5): 0006 seeds every unrevoked device.
4. **[mutates]** `deploy --sharing family --live`.

### D3. The restore ends at 0006 or 0007 (includes a failed 0007 rollout, `MARK7` from E)

The membership tables are there, so `rollback` is refused. Deploy a Worker instead. Live `deploy` uploads `HEAD`, which must equal `origin/main`, so `main` must hold the Worker you have verified.

1. **[mutates]** `migrate --live`. It applies 0007 if the database is at 0006 and does nothing at 0007. No `--release-0006`.
2. **[mutates]** `recover --reapply C:\private\star-sling\f3\capture.json --live`. Required after a `NOT <n> family names` result, harmless after `OK`. Expect `Reapplied ... family names` when the capture had any.
3. **[mutates]** `deploy --sharing family --live`. This replaces the maintenance Worker and reopens uploads.
4. **[read]** `versions --live`, `inventory --live` and `moderate names 0 --live`: the baseline plus what the capture added. Once the APK is published, also run the [check](#check-after-any-fallback-worker).

Residual risk:

- Removals made by members after the baseline come back; repeat them with `moderate delete`.
- A phone that registered after the baseline loses its registration.
- The API confirms which version is deployed, not that every Cloudflare location has switched. An old instance still running after the confirmation could accept a picture that the reapply then overwrites. Keep family devices idle.
- Nothing stops a `deploy` or `rollback` run before the "Reapplied" result, or a `--reapply` run after a Worker is back; either can overwrite a newer picture.
- If the run is killed between blocking and restoring, uploads stay refused (and queued) until `recover` is run again.

A fault only in sharing (invitations, joining) does not need D: **[mutates]** `deploy --sharing off --live` blocks codes while member sync continues. It does not stop score or picture writes.

## E. Family names rollout (migration 0007)

Lead runs it with Skippy's "go", in a quiet window.

1. **[mutates staging]** Rehearse: `staging migrate --ref <sha> --live`, then `staging deploy --ref <sha> --sharing family --live`, with the same full `<sha>` of the commit to be released. Migrate first: that Worker reads `family_names`.
2. **[read]** `inventory --live`, `moderate names 0 --live`, `versions --live`, `bookmark --live` (record as `MARK7`) and `export --output C:\private\star-sling\f3\before-0007.sql --live`.
3. **[mutates]** `migrate --live`. No `--release-0006`: live history already holds 0006, so only 0007 is pending. The runner checks it is additive and applies it from `HEAD`. The release 1 Worker keeps serving and ignores the table.
4. **[read]** `inventory --live`: equal to step 2 except `family_names: 0 rows`. Any other difference: D1 with `MARK7`, then D3.
5. **[mutates]** `deploy --sharing family --live`, then **[read]** `versions --live`. A data problem: D1 with `MARK7`, then D3.
6. Release the APK last. From then on the [roster rule in D](#d-rollback) applies to every deploy.

## Family devices after publish

After updating, a device that played before still shows its old names, bests, pictures and levels before anyone answers anything. To share them with the family: **Join a family board** (a phone shows **Online options**) > age **13 to 17** or **18 or older** > the grown-ups multiplication > **Check membership** > **Agree & share**.

- **Before tapping Check membership:** the cutover (C) is done and `moderate members 0 --live` lists that device's ID.
- A "not a member" answer, 401 or 403 keeps the old history shown, and the check can be retried.
- **Under 13 mis-tap:** behind the grown-ups multiplication, **Change age group**, then answer 13 or older. Do not leave at the age question: the device looks empty until it is answered.
- **Wall board (owner decision 2026-12-26):** answer **13 to 17** or **18 or older**, not Under 13. It is a shared family device that a grown-up sets up, and this answer keeps all its old scores visible (`dk-92dcda1b` stays deferred). That grown-up installs by hand, does the taps immediately and checks that the old names and bests show before leaving it.

## Not built

| Plan item | State | Safe without it? |
|---|---|---|
| Membership generation migration, repeat reconciliation | Cut | Yes: C4 and C5 reconcile once. Devices registering after 0006 are not members. |
| Maintenance mode and drain | Cut | Yes in a quiet window: C3 compares and D restores. A turn played during C2 to C5 is saved by the old Worker. |
| Legacy bridge and retirement window | Cut | Yes: older apps on member devices keep syncing. |
| 0005 to 0006 apply on staging | Not possible, already applied | Covered by A8 and tests. Recovery and Worker rollback are rehearsed in B. |
| Device names or app versions in `moderate devices` | Never planned | Yes: devices are matched by last seen (A5). |
