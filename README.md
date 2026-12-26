# Star Sling
Type a first name, pick one of eighteen pictures in an image-only grid (change it later with Edit under a recent name), then tap when the sling points straight up. Games start at level 1 at 60 degrees per second. Once a name has reached level 2 or higher, a second screen offers any reached level to start at; starting at level N begins the total at 30 x (N - 1). Clear all 30 balloons in one shot to advance and speed up by 10 degrees per second. A partial shot adds its pops and ends the game. Clear 30 and pop 10 more to score 40. Family scores keeps existing bests and shows each player's highest total.

Choose a background in Settings after selecting a player. It starts on Sunset Clouds and rises with the arrow on every level.

The curved bow string releases as soon as you tap, then rebounds.

The app saves bests locally and synchronizes with the family Worker when Gradle receives STAR_SLING_API_BASE (an HTTPS origin). The release workflow supplies the public URL. Fixture mode stays local. Each install registers automatically. Anyone can register and read first names, chosen pictures and scores, so use only a first name or nickname.

See the [chosen scope](docs/plans/star-sling-v014.md#chosen-scope), [screen references](docs/mockups/README.md) and [fast gate](CLAUDE.md). The ANU `androidDebug` command targets `src/android/app/build/outputs/apk/debug/app-debug.apk` with application ID `com.dirtyredz.starsling.debug`.

## Worker deployment

`npm run deploy` only bundles and checks the Worker. `wrangler.toml` holds the live D1 ID. Local migration tests use Wrangler's local SQLite state.

The first deployment is done. For a rebuild from nothing, inject `CLOUDFLARE_ACCOUNT_ID` and `CLOUDFLARE_API_TOKEN` through the project vault. Set the D1 ID to all zeros and use `npm run deploy -- --live --create` once to provision D1 and write its public ID to `wrangler.toml`. Review and commit the ID. If the database already exists, set its ID directly and omit `--create`.

`npm run deploy -- --live` applies remote migrations, deploys the custom domain and checks that unauthenticated reads fail. If a step fails after database creation, retain the ID and retry without creation. No FCC credentials belong here.

## Leaderboard moderation

Use `node scripts/cloudflare/moderate.mjs names` or `node scripts/cloudflare/moderate.mjs devices`. Replace the last argument with `delete <name-id>` or `revoke <device-id>` using the exact ID from the corresponding listing. All four commands preview SQL by default. Append `--live` with the Cloudflare deploy credentials to execute against remote D1. Device IDs are independent of names. Revocation blocks that installation token. Deleting a name removes the shared score row and its chosen picture, and a later run can submit it again.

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

On a phone with an updater-enabled build and a public release, open Settings from the name screen, tap "Check for updates", then "Install update". The first time, allow installs from Star Sling and tap "Install update" again.

The board, older builds and private releases are updated by hand. Download the signed star-sling.apk and SHA256SUMS. On Windows with the same SDK tools plus platform-tools, preview `./scripts/android/install.ps1 -Serial <serial> -Apk .\star-sling.apk` against the attached device. Add `-Live` for in-place installation and readback. Use the board's maintenance window and confirm lock task returns afterward. Recover by releasing a higher versionCode with the original signer.
