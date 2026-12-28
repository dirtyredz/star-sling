# Star Sling
Type a first name, pick one of eighteen pictures in an image-only grid (change it later with Edit under a recent name), then choose Play on your player screen. Tap when the sling points straight up. Games start at level 1 at 60 degrees per second. Once a name has reached level 2 or higher, Play offers any reached level to start at; starting at level N begins the total at 30 x (N - 1). Clear all 30 balloons in one shot to advance and speed up by 10 degrees per second. A partial shot adds its pops and ends the game. Clear 30 and pop 10 more to score 40. Family scores keeps existing bests and shows each player's highest total.

Choose Open Store on your player screen to unlock and use a background, launcher or balloon style in one tap. All items are free for now. Your collection stays on this installation, with your player in the active score history.

The curved bow string releases as soon as you tap, then rebounds.

The app saves bests locally and synchronizes with the family Worker when Gradle receives STAR_SLING_API_BASE (an HTTPS origin). The release workflow supplies the public URL. Fixture mode stays local. Device play works offline. Family scores require membership. Choose Online options to check a member’s one-use code and accept the rules. Keep personal details out of nicknames.

See the [chosen scope](docs/plans/star-sling-v014.md#chosen-scope), [screen references](docs/mockups/README.md) and [fast gate](CLAUDE.md). The ANU `androidDebug` command targets `src/android/app/build/outputs/apk/debug/app-debug.apk` with application ID `com.dirtyredz.starsling.debug`.

## Worker deployment

**Game-services permanently operates the backend (dk-43ef71a7). Deploys and migrations happen there.** Star Sling keeps the app and read-only checks. The script command lines refuse writes before using a token or the network: `run.mjs` with `--live` for anything except the reads (`inventory`, `bookmark`, `versions`, `export`, `staging create` and `moderate names|members|reports|devices`), `login.mjs --live`, and `measurement.mjs seed|phone|wall`. There is no override. The write procedures described below are historical.

`npm run deploy` only bundles and checks the Worker. `wrangler.toml` holds the live D1 ID. Local migration tests use Wrangler's local SQLite state.

Historical: live changes were held for the [family boards cutover](docs/plans/star-sling-family-boards.md#chosen-scope). Keep the private bookmark and export, compare every score and picture, and review seeded installations. Never roll back to unrestricted access over the migrated database.

### One-time enrollment (historical)

Already done. `login.mjs --live` is now refused.

1. Open the [pre-filled token page](https://dash.cloudflare.com/?to=/:account/api-tokens&permissionGroupKeys=%5B%7B%22key%22%3A%22d1%22%2C%22type%22%3A%22edit%22%7D%5D&name=Star%20Sling) and pick the account. It fills in the name and D1 Edit. If the form does not open, go to Manage account > Account API tokens > Create token, name it Star Sling and add D1 Edit for the entire account.
2. Select Add policy. Set the scope to Specified Workers, pick only `star-sling` and `star-sling-staging`, and choose Editor.
3. Set Token expiration to No expiration. Add nothing else.
4. Select Review token. The summary should show only D1 Edit and Editor on those two Workers. Create it and copy it.
5. Run `node scripts/cloudflare/login.mjs --live` in an interactive terminal (use the absolute script path from elsewhere). Approve 1Password, paste the token at the hidden prompt and press Enter.

It ends with OK or FAILED. Omit `--live` to preview. It stops if the Agents item already exists and never overwrites it. With the token it reads both D1 databases and both Workers, and expects `family-hq` to be refused. It cannot check write access, extra permissions or other Workers, so check those in step 4. On FAILED nothing usable is stored unless it says vault cleanup is unconfirmed. Delete an unused token in the dashboard.

With `--live`, if the pinned dependency in `scripts/cloudflare/enrollment` is missing or stale, the script first runs `npm ci --ignore-scripts` from its lockfile (needs network). The offline root install leaves it alone. Keep FCC available until cutover. Do not grant Workers Admin or create a replacement database.

### Agent operations (reads only)

Preview with `node scripts/cloudflare/run.mjs <operation>`. For execution use the ordinary `mcp__onepassword-vault__run_with_secrets` tool with `cwd` set to this checkout and the following command and environment mapping. Substitute the selected operation and keep `--live` last. Never paste a token into a command.

```json
{
  "command": "node scripts/cloudflare/run.mjs staging inventory --live",
  "env": { "STAR_SLING_CF_TOKEN": "op://Agents/Star Sling Cloudflare/credential" }
}
```

- `--live` executes against the selected target. Prefix any operation with `staging` for the isolated database and workers.dev host. Unprefixed execution requires clean HEAD at origin/main, including reads.

Historical write procedures, now refused here and owned by game-services:

- Take a `bookmark`, run `inventory` and `export --output C:\private\fresh.sql` in a quiet period before changes. Use a private directory outside Git. Compare inventory again afterward.
- `migrate` applies reviewed pending SQL. Run `deploy --sharing off` separately. Both targets require an explicit deployment mode of `off`, `family` or `on`. Keep live sharing off during validation.
- `recover --bookmark <bookmark> --capture <private file>` puts up a maintenance Worker that answers 503 to everything, restores the database and keeps board 0 names, bests and pictures played since, plus added family names (after a restore to before 0007 it fails until you `migrate` and `--reapply`); `recover --reapply <file>` puts a capture back again. The maintenance Worker stays until you `deploy` or `rollback` (live `rollback` only once the membership tables are gone). `versions` lists Worker versions and `rollback <version-id>` puts one back. Cutover use is in the [F3 runbook](docs/plans/star-sling-f3-runbook.md).
- `staging create` verifies the existing pinned database. Then `staging migrate --ref 7702f68` and the historical staging deploy use the same F2 snapshot. Omit the staging ref for HEAD.
- `moderate names` and `moderate devices` supply IDs for `moderate delete <uppercase-hex>` and `moderate revoke <positive-id>`. Deletion removes the score, picture and family roster row. On the board schema removal also records a tombstone. Board commands include `names [board]`, `members [board]`, `reports [board]`, `remove <board> <hex>`, `admit <device>` and `unadmit <device>` after `moderate`.

## Leaderboard moderation

Preview board 0 with `node scripts/cloudflare/run.mjs moderate names 0`, `members 0` or `reports 0`. Removal is owned by game-services and refused here. Historically it used `remove <board> <name-id>`, deletes the player's score, picture and family roster row, and prevents replay. The FCC broker already supports pinned 0006, membership listing and device removal. Append `--live` to run a read, as under Agent operations.

## Owner provisioning and signing profile

The signing identity is already provisioned and the public pin is committed in `src/android/releases/signing-certificate.json`. Do not provision again; `scripts/release/provision.ps1 -Live` stops with `Already pinned`. Preserve the original identity for every update.

Add this member under `profiles` in `C:\Users\dirty\projects\mcp-servers\onepassword-vault-mcp\config\android-signing-profiles.json` after substituting `certificateSha256` from the committed file. The broker and publisher require the same fingerprint.

```json
{
  "star-sling": {
    "kind": "publish-script",
    "githubRepo": "dirtyredz/star-sling",
    "defaultBranch": "main",
    "tagPattern": "^v(0|[1-9][0-9]{0,4})[.](0|[1-9][0-9]{0,4})[.](0|[1-9][0-9]{0,4})$",
    "publishScript": "src/android/releases/publish.mjs",
    "certificatePath": "src/android/releases/signing-certificate.json",
    "certificateSha256": "<committed fingerprint>",
    "keystoreRef": "op://Agents/Star Sling signing key/file",
    "passwordRef": "op://Agents/Star Sling signing password/password",
    "keystoreEnv": "STAR_SLING_KEY_FILE",
    "passwordEnv": "STAR_SLING_SIGN_PASSWORD"
  }
}
```

Keep signing material off ANU. Limit tag creation and workflow changes to trusted maintainers.

## ANU release runner

`anu-star-sling` (label `star-sling-ci`) is an automatic Windows service on ANU running as the standard account `ss-ci`, so it returns after a reboot. `scripts/ci-runner/setup-runner.ps1` installs it; it previews unless given `-Apply`, and its header holds the command. Toolchain (copied from Family HQ's pinned tools), runner, work, caches, hook and setup log are in the `runner`, `w` and `gha-*` folders of `G:\star-sling-runner`. It sits outside anu-mcp's `G:\star-sling-ci`, so purging that project leaves the runner in place. A job waits until ANU has spare capacity and then runs at BelowNormal.

## Android release and update

Increase versionCode and versionName in `src/android/app/version.properties`. Tag the reviewed main commit `v<versionName>`. The tag workflow gates Android and stages the unsigned APK and provenance in a run-specific artifact and draft. Treat artifacts as public. Never approve fork workflows on the self-hosted runner.

After success invoke `sign_android_release_profile` with profile `star-sling`, the tag and successful runId. The broker host needs gh, Git, Node, Java and ANDROID_HOME with build-tools 35.0.0. The publisher checks main ancestry, provenance and prior signed versions, then signs and verifies the downloaded draft bytes before publishing. If interrupted during draft replacement, retry with the same tag and run ID; restore the draft by hand only if the publisher reports a provenance or asset mismatch.

On a phone with an updater-enabled build and a public release, open Settings from the name screen, tap "Check for updates", then "Download". When verification finishes, tap "Install". If Android asks, allow installs from Star Sling and return to continue automatically.

The board, older builds and private releases are updated by hand. Download the signed star-sling.apk and SHA256SUMS. On Windows with the same SDK tools plus platform-tools, preview `./scripts/android/install.ps1 -Serial <serial> -Apk .\star-sling.apk` against the attached device. Add `-Live` for in-place installation and readback. Use the board's maintenance window and confirm lock task returns afterward. Recover by releasing a higher versionCode with the original signer.
