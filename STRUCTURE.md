# Star Sling

## Layout
```
.github/workflows/    CI and release workflows
db/migrations/        D1 SQL
docs/                 living docs
scripts/android/      device install, verification (updater signer check kit) and sound synthesis
scripts/ci-runner/    ANU release runner install
scripts/cloudflare/   Cloudflare enrollment and guarded operations
scripts/release/      credential provisioning
src/android/          Gradle build and app
  releases/           release provenance and publisher
  vendor/game-services/  imported account library, never edited here
  app/src/main/kotlin/com/dirtyredz/starsling/gameplay/ one turn: game/ rules, play/ drawing and sound, results/
  app/src/main/kotlin/com/dirtyredz/starsling/players/pictures/ picture picker and saved pictures
  app/src/main/kotlin/com/dirtyredz/starsling/settings/update/  phone-only updater
  app/src/main/kotlin/com/dirtyredz/starsling/store/  Store catalog, screen, item card and ownership rules
  app/src/main/kotlin/com/dirtyredz/starsling/sharing/  membership and family setup
  app/src/main/kotlin/com/dirtyredz/starsling/accounts/ phone consent, credentials, recovery and save previews
  app/src/google/       Google sign-in prompt for builds with an audience
  app/src/noGoogle/     unavailable Google state for builds without one
src/worker/           scores API
tests/cloudflare/     offline operations and enrollment tests
tests/releases/       publisher tests
tests/worker/         API tests
```

- `src/android/` holds the Gradle build and one Compose app. Under the Star Sling package, `gameplay/` groups one turn: `gameplay/game/` owns pure rules, `gameplay/play/` owns drawing, input and sound, and `gameplay/results/` presents the finished run and replay. Session owns state, board owns the board-launch idle deadline, and players and scores own their screens and data. `scores/ReachedLevels.kt` saves the highest level each name has opened in its own `levels` preferences store, apart from the score database. The shared menu header, Settings navigation, and offline guide live in settings, and the phone-only GitHub updater in `settings/update/`.
- Android `sharing/DeviceImport.kt` reads eligible Device history for a phone review and resolves destinations. `sharing/DevicePlayerList.kt` renders that review inside BoardScreen. `scores/ProgressApi.kt` handles the optional standings fields and PUT. `scores/FamilyProgress.kt` reconciles reached levels and ownership after confirmation.
- Android `sharing/` owns membership, device age, join codes and management. `sharing/FamilyPlayers.kt` provides the adult setup form and unscored Play row. `BoardScreen.kt` owns Manage names. `session/SharingSession.kt` coordinates the active database and network access across launches. `session/BoardStorage.kt` opens one scope's database and preferences and decides which files a departure retires. `scores/BoardNames.kt` stores visibility and confirmation flags. `scripts/android/measurement.mjs` prepares isolated ANU measurement builds.
- `src/android/vendor/game-services/` is the production source of the game-services Android module at the commit in its `snapshot.json`. `scripts/android/sync-game-services.mjs` imports it and `sync-game-services.test.mjs` fails on any local edit.
- `src/android/app/src/main/kotlin/com/dirtyredz/starsling/accounts/` owns phone account access. `AccountServices.kt` holds the one AccountClient. `ConsentSettings.kt` follows device eligibility and `AccountController.kt` coordinates the exchanges for `AccountScreen.kt` and `CredentialScreen.kt`. `AccountNumbers.kt` numbers saved players for every screen and `CoalescedJob.kt` keeps one background save running. `sharing/InstallationAdapter.kt` lends the account client the BoardStore token.
- `src/android/app/src/google/` owns the Credential Manager prompt in `GoogleSignIn.kt`.
- `src/android/app/src/noGoogle/` provides the unavailable state for builds without an audience.
- Android `session/PlayerSession.kt` keeps each window's selected player and routes level and Store changes. `players/profiles/ProtectedPlayers.kt` owns personal progress, merges and receipt reconciliation. `players/profiles/ProfileSelection.kt` persists the records and `players/profiles/SaveStatus.kt` words their save status. `accounts/PlayerSaves.kt` connects them to the signed-in session and `SavePreviewScreen.kt` presents attachment, conflict review and restore. `AccountManagement.kt` routes confirmed changes. `DevicesScreen.kt` lists devices and `DeletionScreen.kt` presents consequences and support links.
- Android `gameplay/play/Sky.kt` caches the star field and scenery and moves the layer during flight. `LevelScenery.kt` defines palettes and landscapes. `StoreScenery.kt` adds the four Store skies.
- Android `players/PlayerHubScreen.kt` shows the player, opens Play or Store, and offers Change level to reopen the level picker. `store/` owns StoreCatalog, ItemPreview and StoreScreen, including the phone-only Pictures tab. `session/SharingSession.kt` records previous and new pictures in PlayerInventory after a Device or Family choice. `store/Inventory.kt` holds the ownership and equip rules shared by the device's PlayerInventory and personal Progress.
- Android `gameplay/play/SlingArt.kt` owns the bow, string motion and needle drawn by PlayfieldCanvas.
- Android `gameplay/play/audio/GameAudio.kt` routes cues. `PopTrack.kt` owns streaming output and timing, `PopMixer.kt` owns pitch and overlap, and `GameMusic.kt` owns the app-wide loop, composed once by `StarSlingApp.kt`.
- Android `settings/update/GitHubRelease.kt` reads release metadata and downloads over trusted hosts, `ReleaseUpdater.kt` caches and verifies the APK using `PackageInspector.kt`, `UpdateInstaller.kt` hands it to Android, and `StarSlingApplication` holds one `UpdateFlow` for the process. `MainActivity` restores the interrupted phone update in Settings, where `UpdatePanel.kt` renders each phase.
- Android `players/pictures/` owns permanent picture IDs, the three-column picker and the wall board editor EditPicture, pending edits and cache. `players/NameScreen.kt` routes phones to `PhonePlayerHome.kt` and joined wall boards to the scrolling roster and fixed footer in `players/BoardPlayerList.kt`. `players/RecentPlayers.kt` owns the tiles that phone home and wall entry share. `players/profiles/PhonePlayerSettings.kt` stores per-database primary keys. `players/PickedName.kt` is the under-13 picture-as-name entry, and `players/SharedNamePolicy.kt` decides which names may be shared, enforced by `SharingSession.canPlay`. `gameplay/play/PlayerPictureArt.kt` draws the approved paths. `scores/Best.kt` owns the score model, sharing ceiling, recording and ranking. `scores/ScoreApi.kt` owns the submission and acknowledgement sent to the board. `scores/ScoreSchema.kt` owns SQLite creation and upgrades.
- `src/worker/` holds the TypeScript scores API with membership and invitations in `boards.ts`, shared name policy in `names.ts`, family setup in `roster.ts`, the combined standings read in `scores.ts`, reports and removal in `moderation.ts`, and picture writes in `pictures.ts`. Root package and Wrangler files configure its tools and binding.
- `db/migrations/` holds ordered D1 SQL.
- `scripts/cloudflare/` owns owner enrollment: login.mjs takes the pasted token and writes the vault item, token.mjs holds the dashboard link and read-only checks, and enrollment/ holds the isolated vault SDK installed from its lockfile by dependencies.mjs. run.mjs dispatches guarded operations. targets.mjs pins identities and snapshots, deploy.mjs bundles, uploads, lists Worker versions, rolls one back and puts up the maintenance Worker, data.mjs handles backups and applies pending migrations, recover.mjs restores D1 and puts back what was played since, moderate.mjs owns schema detection, SQL mutations and output columns, and rehearse.mjs applies 0006 offline to a private export. run.mjs is the only entry point for remote staging work. Game-services permanently operates the backend and owns deploys and migrations (dk-43ef71a7), so freeze.mjs refuses every write from the script command lines. This repo keeps the app and read-only checks. It never creates or deletes a Worker or D1.
- `scripts/ci-runner/` installs the ANU release runner (in `G:\star-sling-runner` on ANU) and its job-started capacity hook.
- `src/android/releases/` owns unsigned provenance, the public certificate pin and the vault publisher.
- `.github/workflows/` holds CI workflows. `android-release.yml` stages unsigned drafts on ANU.
- `scripts/release/` provisions release credentials.
- `scripts/android/` installs releases on devices and generates the original effects and music: `generate-sounds.mjs` is the shared entry point and `music.mjs` renders the loop. `sounds.test.mjs` checks the committed WAVs and `measurement.test.mjs` the ANU measurement commands. `staging-signer.ps1` creates the `.staging` signing key on ANU and prints its fingerprints; `staging-signer-backup.ps1` keeps a DPAPI copy on Valhalla and verifies or restores it. `updater-signer-check.ps1` compares the old and fixed updater on disposable Folkvangr emulators, with `updater-signer-kit.mjs` preparing its test-only sources and release feed.
- `tests/releases/` tests the publisher's draft handling.
- `tests/cloudflare/` tests enrollment and the guarded operations offline, with injected transports.
- `tests/worker/` tests the API. Android JVM tests live in the app test source set, in packages that mirror production, even for a single test file.
- `anu.commands.json` lists remote Android checks and artifacts.
- `scripts/android/upgrade-check.ps1` is the in-place upgrade release check. It runs on Folkvangr, seeds the old app with `upgrade-seed.ps1`, installs the new one over it and compares app data and the screens a fixture build can show.
- `scripts/android/perfect-tests.ps1` owns the disposable ANU emulator run and connected result checks. It and `updater-signer-check.ps1` share the free-host wait and the AVD create, boot and teardown steps in `test-emulator.ps1`. Android instrumentation tests mirror production packages in `src/android/app/src/androidTest/kotlin/`. The shared `gameplay/play/ShotDriver.kt` controls frame time and touch input for session, player and score tests.
- `docs/` holds living docs, plans, mockups and Docket items.
