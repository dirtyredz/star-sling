# Star Sling
Type a first name, wait for the sling to line up and tap to pop balloons, 30 to a level. The app saves bests locally and synchronizes with the family Worker when both STAR_SLING_API_BASE (HTTPS origin without a path) and STAR_SLING_KEY are injected into Gradle's environment. Fixture mode ignores both. Use --no-configuration-cache --no-build-cache for connected builds and keep their outputs private.

See the [chosen scope](docs/plans/star-sling-android.md), [screen references](docs/mockups/README.md) and [fast gate](CLAUDE.md). The ANU `androidDebug` command targets `src/android/app/build/outputs/apk/debug/app-debug.apk` with application ID `com.dirtyredz.starsling.debug`.

## Worker deployment

`npm run deploy` only bundles and checks the Worker. `wrangler.toml` holds the live D1 ID. Local migration tests use Wrangler's local SQLite state.

The first deployment is done. For a rebuild from nothing, inject `CLOUDFLARE_ACCOUNT_ID`, `CLOUDFLARE_API_TOKEN` and a dedicated printable, space-free `STAR_SLING_KEY` through the project vault. Set the D1 ID to all zeros and use `npm run deploy -- --live --create` once to provision D1 and write its public ID to `wrangler.toml`. Review and commit the ID. If the database already exists, set its ID directly and omit `--create`.

`npm run deploy -- --live` applies remote migrations, deploys the custom domain, provisions the secret through stdin and checks denied and authorized GET responses. If a step fails after database creation, retain the ID and retry without creation. No FCC credentials belong here.

## Owner provisioning and signing profile

Use an attended PowerShell session with JDK 21 keytool and 1Password CLI signed in to Agents. `./scripts/release/provision.ps1` previews by default (`-DryRun` is also accepted) and writes nothing to the vault. Run `./scripts/release/provision.ps1 -Live` once with owner authorization. It creates the PKCS12 document, password and separate leaderboard key. It prints the log path (`.tmp/provision-*.log`) and ends OK or FAILED; a failure names the step and error. On partial failure inspect Agents before retrying. Preserve the original identity for every update. Commit only the public pin in `src/android/releases/signing-certificate.json`.

Add this member under `profiles` in `C:\Users\dirty\projects\mcp-servers\onepassword-vault-mcp\config\android-signing-profiles.json` after substituting the printed 64 lowercase hex digits. The broker and publisher require the same fingerprint.

```json
{
  "star-sling": {
    "kind": "publish-script",
    "githubRepo": "dirtyredz/star-sling",
    "defaultBranch": "main",
    "tagPattern": "^v(0|[1-9][0-9]{0,4})[.](0|[1-9][0-9]{0,4})[.](0|[1-9][0-9]{0,4})$",
    "publishScript": "src/android/releases/publish.mjs",
    "certificatePath": "src/android/releases/signing-certificate.json",
    "certificateSha256": "<printed fingerprint>",
    "keystoreRef": "op://Agents/Star Sling signing key/file",
    "passwordRef": "op://Agents/Star Sling signing password/password",
    "keystoreEnv": "STAR_SLING_KEY_FILE",
    "passwordEnv": "STAR_SLING_SIGN_PASSWORD"
  }
}
```

Use `op://Agents/Star Sling leaderboard API key/password` for both the Worker and private repository Actions secret `STAR_SLING_KEY`. Set the second Actions secret `STAR_SLING_API_BASE` to the Worker HTTPS origin from the architecture doc. Keep signing material off ANU. Limit tag creation and workflow changes to trusted maintainers.

## ANU release runner

`anu-star-sling` (label `star-sling-ci`) is an automatic Windows service on ANU running as the standard account `ss-ci`, so it returns after a reboot. `scripts/ci-runner/setup-runner.ps1` installs it; it previews unless given `-Apply`, and its header holds the command. Toolchain (copied from Family HQ's pinned tools), runner, work, caches, hook and setup log are in the `runner`, `w` and `gha-*` folders of `G:\\star-sling-ci`. The rest of that folder belongs to anu-mcp, whose purge of this project would remove the runner too. A job waits until ANU has spare capacity and then runs at BelowNormal.

## Private release and update

Increase versionCode and versionName in `src/android/app/version.properties`. Tag the reviewed main commit `v<versionName>`. The tag workflow gates Android and stages the unsigned APK and provenance in a run-specific private artifact and draft. Both contain or accompany the extractable family key. Keep access private.

After success invoke `sign_android_release_profile` with profile `star-sling`, the tag and successful runId. The broker host needs gh, Git, Node, Java and ANDROID_HOME with build-tools 35.0.0. The publisher checks main ancestry, provenance and prior signed versions, then signs and verifies the downloaded draft bytes before publishing. If interrupted during draft replacement, retry with the same tag and run ID; restore the draft by hand only if the publisher reports a provenance or asset mismatch.

Download the same signed star-sling.apk and SHA256SUMS for both devices. On Windows with the same SDK tools plus platform-tools, preview `./scripts/android/install.ps1 -Serial <serial> -Apk .\star-sling.apk` against the attached device. Add `-Live` for in-place installation and readback. Use the board's maintenance window and confirm lock task returns afterward. Recover by releasing a higher versionCode with the original signer.
