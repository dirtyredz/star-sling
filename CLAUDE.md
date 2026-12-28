# Star Sling

Family timing game (balloon pop), a native Android app for a phone and the family wall board, with one shared server-side leaderboard.
See `STRUCTURE.md`, `docs/`. Work items: Docket (`dk`, see AGENTS.md).

- Original art, name, sounds, UI text and layout. Never copy another game's assets.
- Standings contain first names and scores. Device token hashes and temporary IP hashes support abuse controls. Optional phone accounts use Google or a recovery key. The service is off pending rollout.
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

**Game-services permanently operates the backend (dk-43ef71a7).** Deploys, migrations, other writes and live reads happen there. Star Sling keeps the app. Never get around `scripts/cloudflare/freeze.mjs` or call Wrangler directly to write.

For a live backend read, ask the game-services lead, or Skippy when none is open. Do not use this repo's `--live` commands: the old "Star Sling Cloudflare" token they need is being deleted (2026-12-27). Keep Android signing separate.

## Perfect-shot validation

Sync the revision to a dedicated ANU checkout under `G:\star-sling-ci`. From its root on ANU run

```powershell
powershell -NoProfile -ExecutionPolicy Bypass -File .\scripts\android\perfect-tests.ps1 -Direct
```

Use the installed android36-jdk21 tools with the API 36 Google APIs x86_64 image, prepared Gradle cache, 40 GB free on G: and no other Android job or attached device. The script boots its own headless AVD, runs AndroidJUnitRunner and checks seven cases covering perfect shots, reached levels, score upload, board visibility, podium heights, the Store and update progress in `src/android/app/build/outputs/androidTest-results/connected`. It shuts down and removes its AVD even on failure. Omit `-Direct` to run the `androidInstrumented` Gradle command when Unified Test Platform plugins are cached. See `docs/plans/star-sling-perfect-shot-tests.md` for the candidate commit command.
