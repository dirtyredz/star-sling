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

The first compiles debug Kotlin, runs lint and executes headless JVM tests. **Never run Gradle on Valhalla** (owner is using it): the two commands above are what ANU runs; run them only through `anu_sync` / `anu_run`, and put "no local Gradle" in every developer brief. Fixture mode always uses local scores and requires no credentials. Skippy approves deploys and signing.
