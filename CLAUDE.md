# Star Sling

Family timing game (balloon pop), a native Android app for a phone and the family wall board, with one shared server-side leaderboard.
See `STRUCTURE.md`, `docs/`. Work items: Docket (`dk`, see AGENTS.md).

- Original art, name, sounds, UI text and layout. Never copy another game's assets.
- Standings contain first names and scores. Device token hashes and temporary IP hashes support abuse controls. No accounts or passwords.
- No windowed tests on Valhalla: headless only.
- Board tile work belongs to family-command-center's lead; never edit that repo from here.

## Fast gate

From the root on Windows with Node 22.22.1 and a populated npm cache, run each command in order.

```powershell
npm ci --offline --ignore-scripts --no-audit --no-fund
npm run typecheck
npm run lint
npm run format:check
npm run check:unused
npm test
npm run migrate:local
npx --offline wrangler deploy --dry-run
npm run deploy
dk check
```

Use ANU's `fastCheck` and `androidDebug` definitions in `anu.commands.json` for Android. Their equivalents from `src/android/` with JDK 21 and SDK 36 are below.

```powershell
.\gradlew.bat fastCheck -PfixtureMode=true --no-daemon
.\gradlew.bat :app:assembleDebug -PfixtureMode=true --no-daemon
```

The first compiles debug Kotlin, runs lint and executes headless JVM tests. **Never run Gradle on Valhalla** (owner is using it): the two commands above are what ANU runs; run them only through `anu_sync` / `anu_run`, and put "no local Gradle" in every developer brief. Fixture mode always uses local scores and requires no credentials. Skippy approves signing. Backend deploys happen in game-services.

## Cloudflare operations

**Game-services permanently operates the backend (dk-43ef71a7).** Deploys, migrations and all other writes happen there. Star Sling keeps the app and read-only checks. Never get around `scripts/cloudflare/freeze.mjs` or call Wrangler directly to write.

See [Worker deployment](README.md#worker-deployment). Reads only, for example `node scripts/cloudflare/run.mjs staging inventory --live`. The key is enrolled (2026-12-26). Use ordinary `run_with_secrets` with only `STAR_SLING_CF_TOKEN` from `op://Agents/Star Sling Cloudflare/credential`. Use `staging` before the verb for staging, and append `--live` to execute. Keep Android signing separate.

## Perfect-shot validation

Sync the revision to a dedicated ANU checkout under `G:\star-sling-ci`. From its root on ANU run

```powershell
powershell -NoProfile -ExecutionPolicy Bypass -File .\scripts\android\perfect-tests.ps1 -Direct
```

Use the installed android36-jdk21 tools with the API 36 Google APIs x86_64 image, prepared Gradle cache, 40 GB free on G: and no other Android job or attached device. The script boots its own headless AVD, runs AndroidJUnitRunner and checks five cases covering perfect shots, reached levels, score upload, board visibility and the Store in `src/android/app/build/outputs/androidTest-results/connected`. It shuts down and removes its AVD even on failure. Omit `-Direct` to run the `androidInstrumented` Gradle command when Unified Test Platform plugins are cached. See `docs/plans/star-sling-perfect-shot-tests.md` for the candidate commit command.
