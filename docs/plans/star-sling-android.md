See [Public-safe leaderboard](star-sling-public-safe.md) for the current API, device registration and release requirements. It also replaces the gameplay rules here: a game is one piercing shot, score 0..30, with no levels, multi-shot run or miss-ends-run. Text below that says otherwise (build order, the rows 4/5 amendment, S1 and the tests) is historical. The Owner asks table stands.

## Chosen scope

Written by the lead 2026-12-24. Where this and the draft below disagree, this wins. All three Owner asks rows are kept.

**Build order**
1. **S1 playable core** (debug APK on the owner's phone first): layout, FCC Gradle setup, engine, canvas, 30 balloons, difficulty table, retry.
2. **S2 family play:** name entry + recent names, local best per name, phone/board/both orientations, original art per `docs/mockups/`.
3. **S3 Worker + D1:** one table, GET/POST, max-score upsert, device token, `starsling.dirtyredz.com`, one deploy script (dry-run default).
4. **S4 sync:** SQLite cache + pending bests; upload at run end; flush + refresh on app foreground, leaderboard entry and refresh button; "Waiting to share".
5. **S5 signed APK:** release workflow/draft, `publish.mjs`, vault signing profile, `install.ps1`.
6. **S6 FCC handoff** (FCC lead builds): allowlist reconcile fix, hub tile + launcher + `<queries>`; in game "Back to Family HQ", Back, fixed 3-minute idle exit.

**Cut:** WorkManager background retry; `verify.mjs` and release tests (unless the signing broker requires them); `build.ps1` wrapper; separate create/migrate/deploy scripts; shared contract-case dir; FCC maintenance-plan and cleanup changes (FCC lead confirms); `VERIFY.md`/`DEPLOY.md` (gate goes in CLAUDE.md, deploy in README).

**Amendment (owner rows 4, 5), replaced by [the piercing shot](star-sling-public-safe.md) except shrinking balloons and the steady swing:** balloon size and hit half-width shrink with stack height (about 9° at balloon 1 to 5° at balloon 30, visible size matching hit geometry, same on every screen). The swing speed is constant within a level. Clearing 30 starts the next level (fresh stack) with a faster swing: about 40°/s at level 1, +12°/s per level, tune from play. A miss ends the run. Score and leaderboard best = total balloons popped in the run (level 2, balloon 5 = 35), so the Worker/app allow 0..999, not 0..30. HUD shows level and n/30. This replaces the S1 six-band speed table and constant 9°.

**Deferred (Docket):** sounds and mute (after first play), 10 s leaderboard polling, FCC timeout passthrough, S7 tuning.

**Validation change:** no staging Worker or extra devices. Real phone and board, real play; the validator reads the server's GET response through a device token. Same six steps (the offline step syncs when the game is reopened).

## Owner asks (verbatim)

| # | Owner's words (verbatim, with source) | Slice | Real-data acceptance check | Status |
|---|---|---|---|---|
| 1 | “Stand up a new lead and create this app game for me, it should scale to phone ore the board. Keep track of high scores and allow kids to put their name in to track their high score with a leaderboard soni can play on my phone and kida on the board” — owner, 12-24 ~3:30 PM CT | S1–S5 | Star Sling has its own lead and repository. Family members type their first names and play on both physical devices. Each person's best survives retries, another player's turn and reopening the app. | kept |
| 2 | “Leader board needs to exist outsife the app so i can see kids score on my phone and vise versa” — owner, 12-24 ~3:40 PM CT | S3–S4 | Earn a score on the board and read it on the phone. Beat it on the phone and read the new best on the board. Repeat across an offline interval. | kept |
| 3 | “why not an android app that both can install” — owner, 12-24, answering how the board should show it | S1, S5–S6 | Install the identical signed APK on the owner's phone and the Android 16 board. Launch from the phone launcher and the FCC hub respectively. | kept |
| 4 | “Remember the balloons get smaller the higher you go making it a challenge” — owner, 12-24, relayed by Skippy | S1 (follow-up after first build) | On both devices, each balloon higher in the stack is visibly smaller than the one below, and its hit window shrinks with it, through all 30. | kept |
| 5 | “It should be a steady swing, poddible levels make the swing faster” — owner, 12-24, relayed by Skippy | S1 (same follow-up) | The swing keeps one speed for all 30 balloons of a level. Clearing a level starts the next one with a visibly faster swing. | steady swing kept; levels dropped with owner OK (12-24, choice card) |

## Goal

Build **Star Sling**, one native Kotlin/Compose timing game in which the family takes turns popping 30 balloons and competing on a shared, first-name leaderboard. Make the first few pops approachable for a young child and a perfect run worth chasing for an adult.

Diagnosis: none (greenfield feature with no reported regression).

## Placement

The repository currently contains documentation and empty plan placeholders. There is no implementation to extract. Establish the layout before adding source files, since `STRUCTURE.md` currently permits only `docs/`.

### Android

Use one Gradle project under `src/android/`, one `:app` module and one release application ID, `com.dirtyredz.starsling`.

| Path under `src/android/` | Responsibility |
|---|---|
| `settings.gradle.kts`, `build.gradle.kts`, `gradle.properties`, `gradlew`, `gradlew.bat`, `gradle/wrapper/*`, `gradle/libs.versions.toml` | FCC's pinned build conventions, wrapper checksum, version catalog and aggregate `fastCheck` task. |
| `app/build.gradle.kts`, `app/version.properties` | Application identity, monotonic version, Compose configuration, injected API configuration and unsigned release build. |
| `app/src/main/AndroidManifest.xml`, `app/src/main/res/{values,drawable,mipmap,raw}/` | Launcher activity, network permission, original theme, icon, strings and game effects. Disable backup and cleartext traffic. |
| `releases/signing-certificate.json`, `releases/publish.mjs`, `releases/verify.mjs` | Public signer fingerprint, vault-invoked publication and independent artifact/provenance checks. |

Under `app/src/main/kotlin/com/dirtyredz/starsling/`:

| File | Responsibility |
|---|---|
| `MainActivity.kt`, `StarSlingApp.kt` | Android entry point, lifecycle and screen selection. |
| `game/RunEngine.kt` | Pure Kotlin run state, elapsed-time aiming, shot resolution, scoring and terminal states. |
| `game/Difficulty.kt` | The 30-target timing curve and hit geometry. |
| `game/PlayfieldGeometry.kt` | Uniform transformation between logical game coordinates and available screen space. |
| `play/PlayScreen.kt`, `play/PlayfieldCanvas.kt` | Frame/input integration and original vector rendering respectively. |
| `play/PopEffects.kt`, `play/GameAudio.kt` | Bounded confetti, praise animation and short original sound effects. |
| `session/GameViewModel.kt` | Selected player, run lifecycle, score submission and screen transitions. |
| `players/NameScreen.kt`, `players/PlayerName.kt` | First-name entry, selection and normalization. |
| `results/ResultScreen.kt`, `scores/LeaderboardScreen.kt` | Retry, personal best, ranked family scores and sync feedback. |
| `scores/ScoreStore.kt` | Atomic local persistence of cached scores and pending personal bests. |
| `scores/ScoreApi.kt`, `scores/ScoreRepository.kt` | HTTP transport and reconciliation of local and remote scores. |
| `scores/ScoreSyncWorker.kt` | Network-constrained, persistent retries through WorkManager. |
| `board/BoardSession.kt` | Board launch parameters, inactivity deadline and return-to-FCC behavior. |

Keep the engine independent of Android. A single application module is sufficient at this scale. Split rendering and persistence immediately so neither the activity nor ViewModel becomes a catch-all. Keep individual files below approximately 800 lines.

### Worker and operations

| Path | Responsibility |
|---|---|
| `src/worker/index.ts` | HTTP dispatch and bounded error responses. |
| `src/worker/access.ts` | Device registration and access controls. |
| `src/worker/scores.ts` | Request validation, canonical names, D1 maximum-score writes and ordered reads. |
| `db/migrations/0001_scores.sql` | Initial leaderboard schema and constraints. |
| `wrangler.toml` | Worker entry, dedicated hostname and D1 binding. |
| `package.json`, `package-lock.json`, `tsconfig.json`, `.oxlintrc.json`, `.prettierrc.json`, `.prettierignore`, `knip.json` | Reproducible Worker tooling and fast gate. |
| `scripts/cloudflare/{create-d1,migrate,deploy}.mjs` | Database creation, migration, Worker secret provisioning, custom-domain deployment and smoke checks. |
| `scripts/android/{build,install}.ps1` | Unsigned build dispatch and serial-specific signed APK installation. |
| `.github/workflows/android-release.yml` | ANU release build and private draft handoff. |
| `.gitignore` | Gradle outputs, SDK paths, local configuration, secret files and release scratch space. |

Use Maoin's custom-domain and D1 conventions with FCC's API-only approach. A direct TypeScript Worker needs neither sibling's generated Pages router nor a frontend build.

## Sequence

### S1 — essential — Stand up the playable prototype (gameplay rules replaced by the piercing shot)

1. Establish the Star Sling lead's ownership, Docket work and layout. The orchestrator retains project ownership assignments. Run `docket guide` before the first item write and claim work in the assigned worktree.
2. Adapt FCC's `src/android/` setup. Pin Gradle 8.13, AGP 8.13.2, Kotlin and Compose plugin 2.3.21, Compose BOM 2026.03.01, JVM target 17, min SDK 26 and compile/target SDK 36. Use a `.debug` suffix and credential-free fixture mode.
3. Implement the engine and Canvas first. Launch directly into a playable run for this slice, with an in-memory best. No backend dependency.
4. Render a vertical procession of 30 individually coloured balloons. Show the nearest few at readable size, advancing the column one position after each success. Keep the launcher anchored near the bottom.
5. Sweep the launcher left and right continuously. Capture the displayed aim on pointer-down, launch one visible needle and resolve its intersection with the nearest balloon. Ignore additional touches during flight. A hit awards exactly one point, praise and confetti. A miss ends the run. The thirtieth hit wins.
6. Display an original progress label such as **“12 / 30 stars collected”**, a personal-best badge and a one-tap retry after either ending. Retry starts a fresh sweep without firing a shot.

**Feel benchmark** — qualitative comparisons from existing game knowledge, without adopting their art or layouts.

| Game | Useful lesson | Star Sling target |
|---|---|---|
| *Stack* | One input and an immediately understandable timing error. | A child can understand the second attempt without reading instructions. |
| *Color Switch* | Clear visual anticipation before committing a tap. | See the launcher lining up before firing, with no hidden timing rule. |
| *Fruit Ninja* | Hits feel rewarding through motion, colour and sound. | Every balloon feels satisfying, including the very first one. |

**Difficulty.** Use a constant-speed triangular sweep through ±32°. Give the nearest balloon an effective angular half-width of 9°, derived from its visible size and distance. Keep that geometry identical across displays.

| Balloons | Swing speed | Approximate full hit window per crossing |
|---|---:|---:|
| 1–5 | 36°/s | 500 ms |
| 6–10 | 45°/s | 400 ms |
| 11–15 | 56°/s | 321 ms |
| 16–20 | 68°/s | 265 ms |
| 21–25 | 84°/s | 214 ms |
| 26–30 | 100°/s | 180 ms |

Preserve sweep phase and direction across pops. Use elapsed monotonic time, suspend on backgrounding and resume without a phase jump. Keep the needle flight short and lock its trajectory at firing.

The felt target is **“I can get a few straight away, I nearly had that one, let me try again.”** A younger player should have time to wait for the next crossing. An adult should need concentration for the last five. Tune after watching the family play.

### S2 — essential — Make it a family game

1. Replace direct entry with first-name entry and recently used name buttons. Let players switch names from results and the leaderboard. Never require a password, account or FCC profile.
2. Normalize surrounding whitespace, Unicode composition and case consistently in Kotlin and TypeScript. Accept 1–24 Unicode letters with internal apostrophes or hyphens. Keep a display spelling. Explain that identical first names share a score.
3. Persist each completed run's maximum locally, including an initial zero. Save before allowing the result to be discarded. Show a distinct celebration for a new best and for completing all 30.
4. Use responsive Compose constraints, safe insets and keyboard-aware entry. Keep gameplay geometry uniform. Portrait stacks the HUD over the playfield. Landscape gives the playfield its own centered lane with controls and scores alongside. Use at least 48 dp touch targets on phones and 64 dp on the board.
5. Create original visual assets and wording. Suggested direction is a warm twilight sky, jewel-coloured balloons, a crescent-shaped launcher and star-shaped paper confetti. Use original short launch, pop and finish effects generated through Sound, with a mute control. Gameplay remains clear when muted.

**Mockup list** under `docs/mockups/`, coordinated with the separate design pass:

- Phone portrait, 412 × 915 — name entry/picker, gameplay, miss/result, leaderboard.
- Board portrait, 1080 × 1920 — gameplay and leaderboard, plus a keyboard-open name-entry check.
- Landscape, 1920 × 1080 — gameplay with side HUD.
- Show win, new-best, empty leaderboard and pending-sync variants within those screens.

### S3 — essential — Establish the shared leaderboard

1. Create a dedicated `star-sling` D1 database. Store only canonical first name, display first name and best score, constrained to integers from 0 through 999. Keep device registrations separate.
2. Expose `GET /v1/scores` and `POST /v1/scores`. POST accepts a first name, score and run duration and returns the authoritative personal best. GET returns all family rows ordered by descending score, then canonical name. Equal scores share rank.
3. Use one parameterized atomic maximum-score upsert. Duplicate submissions, delayed lower scores and simultaneous finishes must preserve the highest score.
4. Require a device token on both score routes. Reject invalid credentials, malformed input and oversized requests. Keep names and tokens out of logs. Return `Cache-Control: no-store`.
5. Use `starsling.dirtyredz.com` as the proposed custom domain, disable `workers_dev` and preview URLs, and retain primary-only D1 reads for straightforward cross-device visibility. [Cloudflare D1 consistency guidance](https://developers.cloudflare.com/d1/best-practices/read-replication/).
6. Give the deployment scripts explicit dry-run and live operation. Create D1 once, record its returned nonsecret ID in Wrangler configuration, migrate before deployment and check authenticated and unauthenticated behavior afterward.

**Tradeoff.** Anyone can register and see the shared standings.

### S4 — essential — Connect both devices and survive offline play

1. Change `GameViewModel` to consume `ScoreRepository`. Use one small transactional SQLite store containing cached bests and pending maxima keyed by canonical first name.
2. On completion, atomically update the local maximum and queue an improved score. Attempt immediate upload asynchronously. Gameplay and retry never wait for HTTP.
3. On successful acknowledgment, clear only pending values covered by the returned best. A higher score earned during an upload must remain queued.
4. Schedule persistent network-constrained WorkManager retries with backoff for connectivity failures, throttling and server errors. Surface permanent validation or authorization failures without endless retries.
5. Refresh on app foreground, leaderboard entry and explicit refresh. While the leaderboard is visible online, refresh every ten seconds. Stop polling when hidden.
6. Merge server and pending maxima without lowering a score. Mark unsent rows **“Waiting to share”** and distinguish offline cached results from confirmed shared standings.

This deliberately avoids WebSockets, per-run event storage and conflict-resolution infrastructure. Maximum-score semantics make retries inexpensive and idempotent.

### S5 — essential — Deliver one signed APK

1. Establish a GitHub remote and register Star Sling's ANU build commands. Neither a remote nor a Star Sling registration was present during inspection.
2. Follow FCC's versioned unsigned build and release handoff. Run the gate and unsigned release assembly on ANU. Stage the APK, commit SHA, version and digest in a private draft and a run-specific ANU artifact location.
3. Use Household Remote's `src/android/releases/publish.mjs` as the general signing-profile precedent. Its public-repository requirement is unsuitable here. Configure a dedicated `star-sling` profile in the external `onepassword-vault-mcp` registry, with its own permanent signing identity and matching committed public certificate fingerprint.
4. Invoke `sign_android_release_profile` with `profile`, `tag` and successful `runId`. The broker invokes the checked-in publisher. Verify repository, workflow, tag ancestry, SHA, draft, artifact digest, package, increasing version and signer. Publish the verified signed APK and checksums after download verification. Never expose signing secrets or use the Command Deck-specific tools.
5. `install.ps1` requires an explicit device serial, defaults to dry-run, verifies the APK and installed identity and performs an in-place `adb install -r` in live mode. Recheck package, version and signer afterward. Install exactly the same release on both devices.

FCC's phone and board have separate release channels and update coordinators. Its unattended board updater targets the device-owner package itself. Star Sling starts with scripted in-place updates on both devices. A separate self-updater adds little to the prototype and cannot inherit FCC's device-owner authority.

### S6 — essential — Integrate the board through the FCC lead

**External handoff only. Do not edit FCC from this repository.** Paths below are relative to FCC's `src/android/board/src/main/kotlin/com/dirtyredz/familyhq/board/` unless specified.

| FCC location | Required change |
|---|---|
| `device/owner/BoardOwnerApplier.kt` | Reconcile the actual allowlist against both board and `com.dirtyredz.starsling` on normal READY/MANAGED enforcement. Preserve unrelated packages. Remove both managed entries on cleanup. The current line 37 board-only comparison would skip an already enrolled board. |
| `device/owner/BoardOwnerPolicies.kt`, `device/owner/maintenance/BoardMaintenancePlan.kt` | Verify game-package cleanup independently of FCC's containment bit. Relax both managed entries during maintenance and restore the captured baseline. Preserve existing feature masks and recovery checks. |
| `navigation/BoardRoutes.kt` | Append a Star Sling `HUB_LINKS` entry and handle it in `ProfilesRoute.onHub` like the Timer action. No new navigation destination. |
| `device/kiosk/StarSlingLauncher.kt` | Launch the explicit release activity from the resumed board activity only during stable MANAGED/LOCKED operation, with permission readback. Handle missing or denied packages visibly. |
| `src/android/board/src/main/AndroidManifest.xml` | Add the exact game package to `<queries>` for installation preflight. |
| `device/kiosk/ExternalLaunchGate.kt` | Leave its general restriction intact. The dedicated game launcher is the narrow exception. |

**Return contract.** Launch the game's standard activity in the existing FCC task without `NEW_TASK`. Pass board-session context and the timeout from `IdleController.timeoutMs(bootstrap.data?.settings)`. After successful launch, leave FCC at its Idle destination underneath. Star Sling displays a persistent **“Back to Family HQ”** action. That action, Android Back and inactivity finish the game activity. Star Sling never starts or stops lock task. This follows Android's [lock-task activity rules](https://developer.android.com/work/dpc/dedicated-devices/lock-task-mode) and [standard activity stack behavior](https://developer.android.com/guide/components/activities/tasks-and-back-stack).

**Idle contract.** Use three minutes when no valid timeout is supplied. Reset on touch, key or text-entry activity. Keep the screen awake while the board game is visible. Discard an unfinished run on timeout and retain completed scores. Normal phone launches have no kiosk timeout.

**Installation.** The owner opens FCC Recovery with the offline PIN, selects **Open maintenance (30 min)** and waits for **Maintenance is ready**. Enable authorized debugging through Developer options if needed, run the Star Sling installer against the board's explicit serial, verify the installation and select **End maintenance now**. Confirm restored lock task. Install the FCC tile release through FCC's own release path after maintenance restoration. No re-enrollment, factory reset or ownership transfer.

FCC's `BoardApplication.background()` disconnects its foreground call socket. Calls may not ring on the board while Star Sling is foreground. Record this limitation for the FCC lead and verify timer interruptions and return behavior physically.

### S7 — optional — Tune from observed play

Adjust the six difficulty bands, feedback duration and board typography after real family use. Add richer effects or a phone update prompt only in response to observed friction. Keep one scoring curve for everyone sharing the leaderboard.

## Tests

| Location | Coverage |
|---|---|
| `src/android/app/src/test/kotlin/com/dirtyredz/starsling/game/RunEngineTest.kt` | Hit boundaries, misses, double taps, one point per balloon, terminal 30, restart, pause/resume and elapsed-time equivalence across frame rates. |
| `…/game/DifficultyTest.kt`, `…/game/PlayfieldGeometryTest.kt` | All 30 speeds, angle windows, orientation changes and equivalent hit decisions across phone and board dimensions. |
| `…/players/PlayerNameTest.kt` | Normalization, accented names, punctuation, invalid input and canonical collisions. |
| `…/scores/ScoreRepositoryTest.kt`, `…/scores/ScoreStoreTest.kt` | Offline restart, pending maximum coalescing, concurrent acknowledgment, stale server responses, recovery and permanent errors. |
| `…/board/BoardSessionTest.kt` | Timeout defaults, interaction resets, expiry, manual return and ordinary phone behavior. |
| `tests/worker/{access,scores,contract}.test.ts` | Authentication, bounds, malformed inputs, duplicate submissions, ties, ordered reads and lower-score rejection using the real migration against SQLite. |
| `tests/releases/{verify,publish}.test.mjs` | Wrong SHA, package, signer, version regression, draft mismatch and failed publication verification. |

Use shared normalization and score-contract cases under `tests/contracts/`. Keep JVM tests headless. Unit-test doubles are suitable for failure paths. Owner acceptance requires real gameplay and server persistence.

FCC's lead updates `GroceryHubTest.kt`, `BoardOwnerApplierTest.kt` and maintenance-plan tests, including the already-allowlisted board upgrade case, unrelated package preservation and verified cleanup.

## Verification

The implementer must establish and document these commands in `docs/VERIFY.md`. No builds or tests were run during planning.

**Worker gate**, from repository root:

- `npm ci`
- `npm run typecheck`
- `npm run lint` — oxlint
- `npm run format:check` — Prettier
- `npm run check:unused` — Knip
- `npm test`
- `npm run migrate:local`
- `npx wrangler deploy --dry-run`

**Android gate**, from `src/android/`:

- `.\gradlew.bat fastCheck -PfixtureMode=true --no-daemon`
- Define `fastCheck` to depend on `:app:compileDebugKotlin`, `:app:lintDebug` and `:app:testDebugUnitTest`.
- On ANU, run `.\gradlew.bat :app:assembleDebug -PfixtureMode=true --no-daemon` and the release workflow's `:app:assembleRelease -PunsignedRelease=true --no-daemon --no-configuration-cache` with vault-provisioned API configuration.

Valhalla runs only headless, emulator-free checks. Route heavy Gradle work through registered ANU commands. Run `dk check` before pushing.

**Checked-in deployment entry points:**

| Operation | Command |
|---|---|
| Create database | `npm run db:create -- --live` |
| Apply production migration | `npm run migrate:remote -- --live` |
| Provision Worker secret and custom domain | `npm run deploy -- --live` |
| Dispatch unsigned release | `.\scripts\android\build.ps1 -Tag <tag> -Live` |
| Sign and publish | `sign_android_release_profile` with the registered Star Sling profile and verified run |
| Install or update | `.\scripts\android\install.ps1 -Serial <serial> -Apk <signed-apk> -Live` |

Use project-scoped vault injection for Cloudflare and build credentials. FCC's existing Cloudflare command broker is scoped to `family-hq` and cannot be reused as-is.

**Physical acceptance** — play on the owner's phone and the mounted 22-inch Android 16 board. Check portrait, landscape, keyboard visibility, reachable controls, readable standings from across the room, rapid retries, rotation during flight, offline recovery and score retention across an in-place update. Verify locked hub launch, manual return, idle return, Home/Recents containment and FCC recovery.

## Validation

- **Claim:** A score earned on either device becomes visible to the other through the shared server leaderboard, including after offline recovery.
- **Metric:** Bidirectional visibility, monotonic personal best and offline recovery, each recorded as pass/fail against independently observed completed runs.
- **Method:** Independent `validator` agent follows `agents/validator.md`. Use an isolated staging Worker and D1 with the release-equivalent APK configured for staging. Arrange two independently provisioned physical Android devices with separate app data. The validator never installs software or accesses production credentials. Coordinate real player interaction through the device operator and independently inspect the observed scores and authenticated staging responses. (1) Record both initial standings. (2) Have a player earn a new best on the board. Refresh the phone and confirm the exact name and score. (3) Earn a higher score under that name on the phone, then confirm it on the board. (4) Complete a lower run and confirm the best remains unchanged. (5) Disconnect the board, earn an improved score for another player, close and reopen the game, reconnect, and confirm the queued result reaches the phone. (6) Confirm one D1 row per participating name. Never insert synthetic scores or use a developer-supplied score report as evidence. If independent observation of the devices is unavailable, report INCONCLUSIVE and retain physical acceptance as outstanding.
- **Runs:** One deterministic end-to-end sequence per SHA. The pre-change repository contains no application, so record capability absence on the baseline SHA before implementation.
- **Target:** Both directions display the exact earned best on refresh, lower scores never replace it, offline progress survives reopening and synchronizes after reconnection, and no duplicate player rows occur.
- **Baseline:** capability absent (no application existed at c9a826c).

## Docs

| File | Update |
|---|---|
| `STRUCTURE.md` | Establish enforceable layout bullets for `src/android/`, `src/worker/`, `db/migrations/`, `scripts/`, `tests/`, `.github/workflows/` and `docs/`. |
| `CLAUDE.md` | Add the fast gate, ANU boundary, release authority and FCC ownership boundary. |
| `README.md` | Project purpose, development entry points and link to the adopted plan. |
| `docs/ARCHITECTURE.md` | Android game loop, local score queue, Worker/D1 contract and device ownership boundary. |
| `docs/DECISIONS.md` | One APK, original presentation, first-name identity, open registration, maximum-score reconciliation and scripted updates. |
| `docs/FEATURES.md` | Play rules, difficulty, personal bests, shared standings and offline behavior. |
| `docs/GOTCHAS.md` | Duplicate first names, device revocation, board call interruption, allowlist reconciliation and maintenance installation. |
| `docs/VERIFY.md` | Exact gates, device checks and independent validation procedure. |
| `docs/DEPLOY.md` | Vault profile provisioning, ANU registration, D1 creation, migration, domain, signing, installation and forward-version recovery. |
| `docs/mockups/README.md` | Screen inventory, original visual direction and approved responsive references. |

The existing `STRUCTURE.md`, `README.md` and architecture stub reference `docs/plans/star-sling.md`. Reconcile that placeholder with the adopted Android plan so there is one authoritative plan.

## Open questions / assumptions

- **Lead and dispatch.** Planning ran on Lorelei. The orchestrator assigns the ongoing Star Sling lead. No implementation or FCC changes belong to this planning dispatch.
- **Web build.** It would incur meaningful additional work for rendering, input, persistence, authentication, distribution and testing. Only the Worker contract and some game mathematics would transfer directly. Omit it.
- **Public identity.** Proceed with Star Sling, `com.dirtyredz.starsling` and `starsling.dirtyredz.com`, subject to availability before permanent signing and deployment.
- **Household identity.** Identical normalized first names intentionally share a row. No PIN, surname, account or device identity is collected.
- **Release prerequisites.** The inspected signing registry currently supports Command Deck and Household Remote. Star Sling needs its own approved profile, permanent certificate, remote and ANU registration. These dependencies can proceed alongside prototype development.
- **Validation environment.** Independent physical-device observation needs arrangement under the validator's staging and no-install restrictions. Headless unit results alone cannot establish the owner's cross-device outcome.
- **Docket.** The filtered `dk list --json` lookup reported `DOCKET_NOT_A_REPO` despite Git recognizing the worktree. Resolve that tooling discrepancy before the first implementation item write. No work-item IDs or ranks were invented.