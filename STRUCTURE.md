# Star Sling

## Layout
```
.github/workflows/    CI and release workflows
db/migrations/        D1 SQL
docs/                 living docs
scripts/android/      device install and sound synthesis
scripts/ci-runner/    ANU release runner install
scripts/cloudflare/   API deploy and D1 moderation
scripts/release/      credential provisioning
src/android/          Gradle build and app
  releases/           release provenance and publisher
src/worker/           scores API
tests/releases/       publisher tests
tests/worker/         API tests
tests/cloudflare/     staging command tests
tests/android/        ANU measurement command tests
```

- `src/android/` holds the Gradle build and one Compose app. Under the Star Sling package, game owns pure rules, play owns drawing, input and sound, session owns state, board owns the board-launch idle deadline, and players, results and scores own their screens and data. `scores/ReachedLevels.kt` saves the highest level each name has opened in its own `levels` preferences store, apart from the score database. The shared menu header, Settings navigation, offline guide and phone-only GitHub updater live in settings.
- Android `play/Sky.kt` caches the star field and scenery and moves the layer during flight. `play/LevelScenery.kt` defines SkyScene and the six shipped scenes. `play/StoreScenery.kt` draws four more landscapes with separate play and card framing.
- Android `play/SlingArt.kt` owns launcher styles, string motion and the needle. `play/Artwork.kt` owns balloon styles, jewels and stars. `play/PlayfieldCanvas.kt` remembers the renderers by style.
- Android `sharing/` owns membership, device age, join codes and management. `session/SharingSession.kt` coordinates the active database and network access across launches. `scores/BoardNames.kt` stores visibility and confirmation flags. `scripts/android/measurement.mjs` prepares isolated ANU measurement builds.
- Android `play/GameAudio.kt` routes cues. `PopTrack.kt` owns streaming output and timing, `PopMixer.kt` owns pitch and overlap, and `GameMusic.kt` owns the app-wide loop.
- Android `store/` owns the free catalog, scoped player preferences, shared artwork previews and Store screen. `players/PlayerHubScreen.kt` shows the equipped items. `session/GameViewModel.kt` handles selection, equipment and starting play.
- Android `players/` owns permanent picture IDs, the shared three-column picker, pending edits and cache. `play/PlayerPictureArt.kt` draws the approved paths. `scores/ScoreSchema.kt` owns SQLite creation and upgrades.
- `src/worker/` holds the TypeScript scores API with membership and invitations in `boards.ts`, shared name policy in `names.ts`, reports and removal in `moderation.ts`, and picture writes in `pictures.ts`. Root package and Wrangler files configure its tools and binding.
- `db/migrations/` holds ordered D1 SQL.
- `scripts/cloudflare/` holds the deployment, staging and device moderation commands.
- `scripts/ci-runner/` installs the ANU release runner (in `G:\star-sling-runner` on ANU) and its job-started capacity hook.
- `src/android/releases/` owns unsigned provenance, the public certificate pin and the vault publisher.
- `.github/workflows/` holds CI workflows. `android-release.yml` stages unsigned drafts on ANU.
- `scripts/release/` provisions release credentials.
- `scripts/android/` installs releases on devices and generates the original effects and music: `generate-sounds.mjs` is the shared entry point and `music.mjs` renders the loop. `sounds.test.mjs` checks the committed WAVs.
- `tests/releases/` tests the publisher's draft handling.
- `tests/worker/` tests the API. Android JVM tests live in the app test source set, in packages that mirror production, even for a single test file.
- `anu.commands.json` lists remote Android checks and artifacts.
- `scripts/android/perfect-tests.ps1` owns the disposable ANU emulator and connected result checks. Android instrumentation tests mirror production packages in `src/android/app/src/androidTest/kotlin/`. The shared `play/ShotDriver.kt` controls frame time and touch input for session, player, Store and score tests.
- `docs/` holds living docs, plans, mockups and Docket items.
