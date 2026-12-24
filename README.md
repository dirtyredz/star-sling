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

## Register ANU once

Follow Family HQ's repo-specific runner label and environment-token pattern with Command Deck's interactive registration mode. Use a dedicated standard local account `ss-ci` with a fresh Windows x64 Actions runner in `G:\star-sling-ci\runner`, private work and cache directories, and account-local PATH for Git, Node 22, gh, JDK 21 and Android SDK 36. Set JAVA_HOME and ANDROID_HOME there. Leave other runner accounts, tools, drives and services untouched. In that account's PowerShell session with temporary repository-admin gh authentication, register once.

```powershell
Set-Location G:\star-sling-ci\runner
$env:ACTIONS_RUNNER_INPUT_TOKEN = gh api -X POST repos/dirtyredz/star-sling/actions/runners/registration-token --jq .token
try {
    if ($LASTEXITCODE -or !$env:ACTIONS_RUNNER_INPUT_TOKEN) { throw 'Registration token missing' }
    .\config.cmd --unattended --url https://github.com/dirtyredz/star-sling --name anu-star-sling --labels star-sling-ci --work G:\star-sling-ci\w
    if ($LASTEXITCODE) { throw 'Registration failed' }
} finally { Remove-Item Env:ACTIONS_RUNNER_INPUT_TOKEN -ErrorAction SilentlyContinue }
gh api repos/dirtyredz/star-sling/actions/runners --jq '.runners[].name'
```

Remove temporary admin authentication before starting jobs. When ANU is free of other heavy builds, run `G:\star-sling-ci\runner\run.cmd` from its directory with `GRADLE_USER_HOME=G:\star-sling-ci\cache\gradle` in the runner environment. Keep this dedicated runner online for the job.

## Private release and update

Increase versionCode and versionName in `src/android/app/version.properties`. Tag the reviewed main commit `v<versionName>`. The tag workflow gates Android and stages the unsigned APK and provenance in a run-specific private artifact and draft. Both contain or accompany the extractable family key. Keep access private.

After success invoke `sign_android_release_profile` with profile `star-sling`, the tag and successful runId. The broker host needs gh, Git, Node, Java and ANDROID_HOME with build-tools 35.0.0. The publisher checks main ancestry, provenance and prior signed versions, then signs and verifies the downloaded draft bytes before publishing. If interrupted during draft replacement, retry with the same tag and run ID; restore the draft by hand only if the publisher reports a provenance or asset mismatch.

Download the same signed star-sling.apk and SHA256SUMS for both devices. On Windows with the same SDK tools plus platform-tools, preview `./scripts/android/install.ps1 -Serial <serial> -Apk .\star-sling.apk` against the attached device. Add `-Live` for in-place installation and readback. Use the board's maintenance window and confirm lock task returns afterward. Recover by releasing a higher versionCode with the original signer.
