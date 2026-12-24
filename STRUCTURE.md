# Star Sling

## Layout
- `src/android/` holds the Gradle build and one Compose app. Under the Star Sling package, game owns pure rules, play owns drawing and input, session owns state, and players, results and scores own their screens and data.
- `src/worker/` holds the TypeScript scores API. Root package and Wrangler files configure its tools and binding.
- `db/migrations/` holds ordered D1 SQL.
- `scripts/cloudflare/` holds the deployment entry point.
- `src/android/releases/` owns unsigned provenance, the public certificate pin and the vault publisher. `.github/workflows/android-release.yml` stages private drafts on ANU. `scripts/release/` provisions credentials and `scripts/android/` installs releases.
- `tests/worker/` tests the API. Android JVM tests live in the app test source set.
- `anu.commands.json` lists remote Android checks and artifacts.
- `docs/` holds living docs, plans, mockups and Docket items.
