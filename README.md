# Star Sling
Type a first name, wait for the sling to line up and tap to pop balloons, 30 to a level. The app saves bests locally and synchronizes with the family Worker when both STAR_SLING_API_BASE (HTTPS origin without a path) and STAR_SLING_KEY are injected into Gradle's environment. Fixture mode ignores both. Use --no-configuration-cache --no-build-cache for connected builds and keep their outputs private.

See the [chosen scope](docs/plans/star-sling-android.md), [screen references](docs/mockups/README.md) and [fast gate](CLAUDE.md). The ANU `androidDebug` command targets `src/android/app/build/outputs/apk/debug/app-debug.apk` with application ID `com.dirtyredz.starsling.debug`.

## Worker deployment

`npm run deploy` only bundles and checks the Worker. The all-zero D1 ID is a placeholder. Local migration tests use Wrangler's local SQLite state.

For a separately authorized first deployment, inject `CLOUDFLARE_ACCOUNT_ID`, `CLOUDFLARE_API_TOKEN` and a dedicated printable, space-free `STAR_SLING_KEY` through the project vault. Use `npm run deploy -- --live --create` once to provision D1 and write its public ID to `wrangler.toml`. Review and commit the ID. If the database already exists, set its ID directly and omit `--create`.

`npm run deploy -- --live` applies remote migrations, deploys the custom domain, provisions the secret through stdin and checks denied and authorized GET responses. If a step fails after database creation, retain the ID and retry without creation. No FCC credentials belong here.
