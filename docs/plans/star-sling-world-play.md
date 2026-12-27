## Chosen scope

Written by the star-sling lead, 2026-12-27, after the plan trimmer. Build only against this. No build until Skippy agrees it and sees the mockups.

| Item                                                                                                                                               | Decision                             | Why                                                                                                                           |
| -------------------------------------------------------------------------------------------------------------------------------------------------- | ------------------------------------ | ----------------------------------------------------------------------------------------------------------------------------- |
| Mockups and baseline (S0)                                                                                                                          | keep                                 | Required before any build.                                                                                                    |
| Vendor the shared library at one pinned SHA; storage adapter over the existing token                                                               | keep                                 | World needs only the token and registration.                                                                                  |
| Full Family adoption, file deletions and token migration (S3)                                                                                      | defer, dk-8fac9a1a                   | Largest and riskiest; replaces working code on real family data. No owner ask needs it.                                       |
| Game-services: closed-by-default switches, Store-ownership migration, report review command, rejected ranked turns leave the queue                 | keep                                 | World cannot open without them.                                                                                               |
| First release: consent, Google or key, attach, restore all players including Store and reached levels, devices, deletion, support pages; World off | keep                                 | Owner asks 2 and 8.                                                                                                           |
| Second release: World enrollment, standings, ranked turns, report, withdraw                                                                        | keep                                 | Owner ask 1.                                                                                                                  |
| Player blocking and self-service alias change                                                                                                      | keep                                 | On the approved mockups; dropping them needs the owner's OK.                                                                  |
| New sync classes, module splits, equipment validation and conflict screen                                                                          | cut                                  | The library already queues and retries; no reported failure behind the rest. Union owned items, last equipment save wins.     |
| Separate reached-level sync                                                                                                                        | cut as separate machinery            | Carry the level in the same saved data as Store items.                                                                        |
| New browser support-page mockups; long docs table                                                                                                  | cut                                  | Screenshot the existing pages; update only CLAUDE, FEATURES, ARCHITECTURE, DECISIONS, PRIVACY and the game-services API docs. |
| Instrumented tests                                                                                                                                 | keep two new (recovery, ranked turn) | Current five cases stay.                                                                                                      |
| Outside-top-100 check with real entries; three deletion timings                                                                                    | cut                                  | Server test, one deletion run.                                                                                                |

### Answers for game-services (2026-12-27)

1. **Publish:** no. The app does not use the library yet, and with Family adoption deferred (`dk-8fac9a1a`) Family names go through its own code, so no `AccountSession.publish` call is planned. Consequence: without published links, account or profile deletion does not remove that player's Family roster entries; member removal or reviewed support does, and the privacy copy must say so.
2. **Separate module:** yes. The vendored library is its own Gradle module, and the app's own Family code also registers the installation, so `InstallationStorage.credential` must be public to give both one registration path.

## Owner asks (verbatim)

**Approval required before any build.** Skippy must agree the plan and review the phone and portrait wall-board mockups. The previously settled account decisions remain in force. The treatment of two controls in the approved World mockups needs owner confirmation.

| #   | Owner's words (verbatim, with source)                                                                                                                                                                                                                  | Slice      | Real-data acceptance check                                                                                                                                                                                          | Status |
| --- | ------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------ | ---------- | ------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- | ------ |
| 1   | “Full world play (needs accounts)” — `dk-991b0719`, Mailbox, 2026-12-27                                                                                                                                                                                | S1–S10     | Two independently installed phones create accounts, compete through actual gameplay and see one another’s accepted scores and ranks.                                                                                | kept   |
| 2   | “This acct thing needs to be planned properly assuming a work wide audience. A person can play locally but needs an acct Google play to join the world eye and preserve their scores, an acct recovery section is needed.” — `dk-7fed9e04`, 2026-12-25 | S4–S9      | Play offline immediately, protect earned progress using Google and independently using a recovery key, then recover on replacement phones. World requires authentication.                                           | kept   |
| 3   | “I had lorelei install star sling and typed her name in and it recognized her previos account. Which I am glad it did but it needs to not do that in the future” — `dk-a46cb855`, 2026-12-25                                                           | S3, S5     | Preserve Lorelei’s existing family history. An unjoined installation typing the same name receives no shared or personal data. A legitimately joined device can play the shared name without acquiring the account. | kept   |
| 4   | “I intend to reuse the same Account & Recovery setup planned for Star Sling in other apps too, including Math Hyperdrive.” — `dk-4f25f349`, 2026-12-26                                                                                                 | S2–S6      | Recover several earned Star Sling profiles through the pinned library. At Math adoption, recover independently earned progress in both games using the same credentials and verify game isolation.                  | kept   |
| 5   | “That ask also applies to 13+ and kids names though.” — `dk-4f25f349`                                                                                                                                                                                  | S3, S4, S7 | Exercise all three age bands on installed clients. Verify an under-13 typed name stays local and no private name appears in real World responses or screens. Repeat at Math adoption.                               | kept   |
| 6   | “Essentially our own plugin becuase math hyperdrive will have family boards and world leader board aswell” — `dk-4f25f349`                                                                                                                             | S2–S9      | Star Sling joins, recovers and competes through game-services. At Math adoption, independently join and compete in that game without inheriting Star Sling membership or rankings.                                  | kept   |
| 7   | “no shared screens its api and app internals only each app build its own screens to connect” — game-services `docs/plans/game-services.md`, owner ruling, 2026-12-26                                                                                   | S2–S9      | Inspect the installed app’s account and World flows against the pinned headless library. Repeat using Math’s own screens at adoption.                                                                               | kept   |
| 8   | “Each device supports multiple players. Account recovery restores all players on that account, with their scores and progress.” — accounts plan, owner ruling 10                                                                                       | S5, S6     | Recover several separately played profiles onto a clean phone, including same-spelling profiles, and compare every acknowledged best, level, picture and collection.                                                | kept   |
| 9   | “A device identified as under 13 may join private family boards, but is excluded from the worldwide leaderboard, even when signed in.” — accounts plan, owner ruling 8                                                                                 | S4, S7, S8 | Join a real occupied Family board, correct a previously eligible installation to Under 13 and verify World access ends across every window and server operation.                                                    | kept   |
| 10  | “Typed names stay on the device” — accounts plan, Mailbox, 2026-12-26                                                                                                                                                                                  | S3–S5      | Type a distinct local name on an under-13 installation, play, join and reconnect. Inspect actual outgoing data and another member’s roster.                                                                         | kept   |
| 11  | “Yes, follow the player” — Store unlocks, `dk-66784681`, Mailbox, 2026-12-26                                                                                                                                                                           | S2, S5     | Unlock and equip different items for two players. Recover on a second phone and verify ownership, equipment and isolation.                                                                                          | kept   |

The owner’s December 25 answers in the accounts plan settle Google **or** recovery key, equal Family membership, device-based age and the 30-day deletion target. The approved World sheets include player blocking and self-service alias changes. The later shared-service scope defers blocking and currently supplies operator alias reset only. **Needs owner OK** to omit either approved interaction from this release. S9 plans both unless that approval is recorded.

## Goal

Complete Release 2 protected accounts and recovery, then enable full opt-in World competition in Star Sling through the existing game-services backend and headless Android library. Preserve immediate guest play, existing Family history and the current player hub while making personal progress recoverable and worldwide rank independently earned.

Diagnosis: none (new product integration and activation of previously planned functionality).

## Placement

### Retain and amend the existing plan

`docs/plans/star-sling-accounts.md` remains the product specification. Add this implementation amendment ahead of its older draft.

| Existing scope              | Disposition                                                                                                                                                                                                                           |
| --------------------------- | ------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| A1–A4 Family release        | Already delivered. Preserve equal membership, invitation-only admission, provisional upgrades, picked child names and the 18 permanent picture IDs. Discard obsolete individual grants and cutover instructions.                      |
| A5–A7                       | Retain device consent, equivalent credentials, explicit profile attachment, recovery of all players, device management, scoped deletion and support. Adopt existing v3 implementations. Add the subsequent Store recovery commitment. |
| A8–A9                       | Retain independent World enrollment, generated aliases, ranked attempts, bounded standings, own rank and moderation. Use the implemented rules and receipt protocol.                                                                  |
| A10–A13                     | Keep Play Integrity, public Play packaging, broad rollout, earned words, pagination and scale infrastructure deferred. `dk-e82fda36` remains the Integrity follow-up.                                                                 |
| Worker, D1 and distribution | `dk-43ef71a7` transferred backend authority permanently. The old plan’s Star Sling Worker changes, migration numbers, deployment instructions and proposed Maven publication are stale.                                               |
| UI and progression          | The app tree is already at version `0.1.18`, with the revised hub and level picker. The old landscape account sheets and several level examples are stale. Confirm the actual released baseline before dispatch.                      |

Game-services already contains migrations `0008_accounts.sql` and `0009_world.sql`, the Worker implementations and Android clients. Its S1 handoff records both databases migrated through 0009. The production entry still requires `TEST_ACCOUNTS === true` for v3, support pages and account cleanup. The guarded deploy runner pins `WORLD=off`. Both barriers must be addressed.

### Game-services — separate implementation handoff

Paths below are relative to `C:\Users\dirty\projects\game-services`. **Skippy must assign a game-services engineer/operator.** The Star Sling engineer consumes its reviewed revision. No backend edits or operations belong in Star Sling.

`K/` = `src/android/game-services/src/main/kotlin/com/dirtyredz/gameservices/`.

| Files                                                                                                                         | Responsibility                                                                                                                                                                                                       |
| ----------------------------------------------------------------------------------------------------------------------------- | -------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| `src/worker/index.ts`, new `src/worker/accounts/availability.ts`                                                              | Extract production account availability, permitted game selection, support-route exposure and scheduled cleanup gating. Retire the test-only activation mechanism.                                                   |
| `src/worker/accounts/{accounts,eligibility,google,credentials,sessions}.ts`                                                   | Preserve game-bound authentication, consent, proof validation and revocation. Adjust callers for production availability and verify the shared-account boundary.                                                     |
| `src/worker/accounts/{saves,progress,erasure}.ts`, new `src/worker/accounts/starSlingProgress.ts`                             | Extend personal saves with Star Sling-specific recoverable progress and inventory. Keep game-specific validation outside general account handling. Preserve attributable deletion.                                   |
| `db/migrations/0010_star_sling_progress.sql`                                                                                  | Proposed next additive migration, subject to ledger confirmation. Store versioned Star Sling progress by immutable profile, including reached level, owned IDs and equipment. Leave historical migrations untouched. |
| `src/worker/accounts/support.ts`, `src/worker/{pictures,moderation}.ts`                                                       | Make support routes operational. Reconcile explicit profile publication and removal with the current Family roster and stale-write barriers.                                                                         |
| `src/worker/world/{enrollment,aliases,attempts,ranking}.ts`, new `src/worker/world/preferences.ts`                            | Retain existing ranked protocol and ranking queries. Isolate approved alias replacement and private blocking behaviour. Review the complete word catalogue.                                                          |
| `db/migrations/0011_world_preferences.sql`                                                                                    | Add profile-scoped blocking if retained, using the next available migration number. Exclude personal identifiers from public responses.                                                                              |
| `K/sharing/{BoardStore,FamilyState,SharingSession}.kt`, `K/scores/{BoardNames,ScoreStore}.kt`                                 | Bring the shared library up to the shipped app’s Family and phone-picker behaviour. Expose complete eligible recents, visibility and required score limits through public APIs.                                      |
| `K/accounts/{AccountClient,AccountSession,PlayerSave}.kt`, new `K/accounts/{StarSlingProgress,SaveSync}.kt`                   | Extend the shared save model, reconciliation and retries. Preserve existing `CredentialStore` and the shared installation registrar.                                                                                 |
| `K/world/WorldClient.kt`, new `K/world/RankedSync.kt`                                                                         | Keep existing World API. Own durable submission retry, terminal disposal, session invalidation and any approved preference operations inside the plugin.                                                             |
| `scripts/cloudflare/{run,targets,deploy,data,rehearse,world}.mjs`, new `scripts/cloudflare/serviceModes.mjs`, `wrangler.toml` | Extract validated deployment modes. Update generated settings, upload bindings, served-version checks, probes, migration checks, rehearsal and guarded World moderation. Keep offline defaults closed.               |
| `scripts/owner/star-sling-accounts.md`                                                                                        | Owner checklist for OAuth setup, legal/privacy review, support ownership, catalogue approval and activation. No credentials in source.                                                                               |

The existing `starSlingRules.ts` remains the single server definition of competitive scoring. No new leaderboard or authentication implementation.

### Star Sling — Android integration

`A/` = `src/android/app/src/main/kotlin/com/dirtyredz/starsling/`.

| Files                                                                                                                                                                                                               | Responsibility                                                                                                                                                                                                                       |
| ------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- | ------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------ |
| `src/android/{settings.gradle.kts,build.gradle.kts,gradle/libs.versions.toml,app/build.gradle.kts}`                                                                                                                 | Include the pinned Android library and Credential Manager dependencies. Configure distinct fixture, staging and release origins and OAuth audiences.                                                                                 |
| `src/android/vendor/game-services/`, `scripts/android/sync-game-services.mjs`                                                                                                                                       | Import the library module’s build definition, manifest and production Kotlin from one reviewed game-services SHA. Record provenance and verify deterministic synchronization. Preserve offline builds and `git archive src/android`. |
| `scripts/android/{measurement,measurement.test}.mjs`                                                                                                                                                                | Correct the retired staging origin to `https://game-services-staging.dirtyredz60.workers.dev`. Preserve the permanent freeze on Star Sling operational writes.                                                                       |
| `A/session/StarSlingApplication.kt`, new `A/session/ServiceSessions.kt`                                                                                                                                             | Create one application-scoped shared Family storage, Family session and account client. Preserve process-scoped chosen levels.                                                                                                       |
| Replace `A/session/SharingSession.kt` with `A/session/FamilyController.kt`                                                                                                                                          | Translate shared state and suspending actions into existing screen state, messages, navigation and phone-primary behaviour. Remove duplicate database, network and membership orchestration.                                         |
| Remove `A/sharing/{BoardApi,BoardStore}.kt`, `A/players/{PlayerName,PlayerPicture,SharedNamePolicy,PictureRepository,PictureStore}.kt`, `A/scores/{BoardNames,ScoreApi,ScoreRepository,ScoreSchema,ScoreStore}.kt`  | Switch callers to their shared equivalents in one adoption slice. The vendor copy is the sole implementation.                                                                                                                        |
| `A/sharing/{BoardScreen,FamilyPlayers}.kt`, `A/settings/SharingControls.kt`, `A/players/{NameScreen,PhonePlayerHome,PhonePlayerSettings,BoardPlayerList,PickedName,PicturePicker}.kt`, `A/play/PlayerPictureArt.kt` | Adapt existing screens and artwork to public library models, picked-name policy, visibility, origin and membership actions.                                                                                                          |
| `A/session/GameViewModel.kt`, new `A/session/{PlayerSession,TurnSession}.kt`                                                                                                                                        | Extract selected identity, scoped progress and turn lifetime. Keep the view model responsible for navigation and presentation.                                                                                                       |
| `A/StarSlingApp.kt`, `A/settings/{SettingsHost,SettingsRoute,SettingsScreen}.kt`                                                                                                                                    | Route account and World pages, restore foreground state and preserve Back, Pause and wall-board restrictions.                                                                                                                        |
| New `A/accounts/{AccountScreen,CredentialScreen,RecoveryScreen,SavePreviewScreen,DevicesScreen,DeletionScreen}.kt`                                                                                                  | Star Sling’s own Compose screens for enrollment, recovery, attachment, devices and destructive actions.                                                                                                                              |
| New `A/accounts/{AccountController,GoogleSignIn,ConsentSettings}.kt`                                                                                                                                                | Present shared account operations, obtain an interactive Google proof and supply live installation permissions. Keep credentials and protocol logic in the library.                                                                  |
| New `A/players/{ProtectedPlayers,ProfileSelection}.kt`, `A/scores/ReachedLevels.kt`, `A/store/{PlayerInventory,StoreScreen}.kt`                                                                                     | Persist opaque personal identity mappings and apply restored gameplay progress. Adapt existing player-scoped preferences and equipment.                                                                                              |
| New `A/world/{WorldController,WorldEntryScreen,WorldStandingsScreen,WorldPlayerOptions,RankedTurn}.kt`                                                                                                              | Present enrollment, public rows, safety actions and the association between a real `RunEngine` and a shared ranked attempt.                                                                                                          |
| `A/scores/LeaderboardScreen.kt`, `A/players/{PlayerHubScreen,LevelScreen}.kt`, `A/play/{PlayScreen,SoundCues}.kt`, `A/results/ResultScreen.kt`                                                                      | Render the selected competition context, ranked start availability, verification state and return paths. Keep World rows outside Family scoring.                                                                                     |
| `scripts/android/perfect-tests.ps1`, `anu.commands.json`, `.github/workflows/android-release.yml`                                                                                                                   | Maintain connected-test coverage, isolated staging builds, offline dependency readiness and production configuration checks.                                                                                                         |
| `docs/mockups/accounts-*.html`, corresponding PNGs, `accounts-index.html`, `accounts-overview.png`, `README.md`                                                                                                     | Reviewable phone and portrait wall-board flows, including updated states below.                                                                                                                                                      |

Keep each implementation file below approximately 800 lines. The shared source snapshot duplicates files across repositories for reproducible builds. Its tradeoff is explicit synchronization and drift checking. No hand edits under `vendor/`.

## Sequence

### S0 — Agree the amendment and mockups — essential

Confirm the released `dk-b0c0a289` and small-phone hub baseline. Record the app and service SHAs, existing production version, migration ledger and disabled flags. Obtain independent pre-change validation before developer dispatch.

Send Skippy a single indexed review pack **before any implementation build**.

| Surface                                    | Reuse                                                                                           | Required revision or additional state                                                                                                                                                                                                       |
| ------------------------------------------ | ----------------------------------------------------------------------------------------------- | ------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| Phone, 412×915                             | `accounts-start`, `accounts-scores`, `accounts-join`, `accounts-privacy`                        | Current one-player home, signed-out World entry, separate save and World permissions, skipped age, under-13 restrictions, service unavailable.                                                                                              |
| Phone                                      | `accounts-protect`, `accounts-save`, `accounts-recovery`, `accounts-restore`                    | Google/key creation, saved-key confirmation, wrong login, cross-game enrollment, explicit attachment, duplicate names, picture conflict, pending saves, all-player restore and Store ownership.                                             |
| Phone                                      | `accounts-devices`, `accounts-delete`                                                           | Lost-device revocation, key replacement, sign-out scope, delete player, remove this game, delete shared account, support request and completion.                                                                                            |
| Phone                                      | `accounts-compete`, `accounts-world`                                                            | Generated alias with discriminator, public preview, ranked hub, first level choice, Change level, Play again, offline/local fallback, pending/rejected/expired verification, ties, own rank, report, blocking, alias change and withdrawal. |
| Desktop/wall board, **1080×1920 portrait** | `accounts-wall-entry`, `accounts-wall-players`, `accounts-wall-scores`, `accounts-wall-privacy` | Redraw all four landscape sheets using the current scrolling roster, fixed footer and Family HQ return. Include restricted Settings, player hub and Results. No credential entry, personal recovery or World competition.                   |
| Browser, desktop and mobile                | Existing game-services support pages                                                            | Recovery help, deletion request, ownership review instructions and reference confirmation.                                                                                                                                                  |

Include small-phone 720×1600 at 320 dpi checks for the hub and new controls. Keep the approved visual language and existing artwork. Update inaccurate level examples, unsupported control promises and privacy copy before sign-off.

### S1 — Establish release authority and real credentials — essential

Skippy assigns the game-services lead or engineer, vault-enabled operator, support contact and moderation reviewer. Agree the pinned API and Android delivery revision.

**Owner-only runbook**

1. Select the Google Cloud project and configure branding, audience, approved testers and consent details.
2. Register Android OAuth clients for the production application ID and actual signing certificate SHA-1, plus the isolated staging application ID and its stable test signer. Obtain the fingerprints through the signing owner. [Google client authentication](https://developers.google.com/android/guides/client-auth).
3. Create the web OAuth client ID for each environment. Supply the matching public client ID to Android and `GOOGLE_STAR_SLING` to the Worker. Never distribute a client secret in the APK. [Credential Manager guidance](https://developer.android.com/identity/sign-in/credential-manager-siwg-implementation).
4. Approve privacy disclosures, permitted audiences, account support and deletion verification, backup expiry, alias combinations and moderation responsibility.
5. Approve signing and each production activation separately.

No Play Console release is implied by this slice.

### S2 — Complete the shared service contract — essential

Game-services implements the following as independently gated changes.

1. Replace test-only admission with explicit production account availability, closed by default and restricted initially to Star Sling. Keep `WORLD` separately switchable. Preserve Family-only deployment, scheduled account cleanup and public help pages appropriate to each mode.
2. Extend the guarded runner through parsing, generated config, upload, served-version inspection and mode-specific route probes. Reject inconsistent combinations, test bindings and unexpected audiences. Preserve `BOARD_SHARING=family`.
3. Extend account saves and restore for Store ownership, equipment and separately reached personal levels. Union owned IDs, retain unknown IDs during reconciliation, validate equipped items and preserve maxima. Keep the existing best-derived progress field compatible. Include extensions in revision checks, idempotency and deletion.
4. Verify explicit Family publication creates a visible roster entry and that profile erasure removes every attributable score, picture and roster entry with stale-write protection. Preserve unrelated board data.
5. Close Android adoption gaps. The shared recents implementation currently truncates to three, unlike the shipped phone picker. Return complete eligible recents, expose the visibility needed by forms, preserve scoped preference cleanup and provide a supported way to test persisted uploads.
6. Ensure terminal ranked rejections leave the retry queue and make moderation executable through the authorized operator path.

Exit with a reviewed service SHA, API and adoption documentation, offline gates and staging deployment with accounts enabled and World off.

### S3 — Adopt the shared Family library without account UI — essential

Sync the reviewed source snapshot. Replace duplicate Android internals and switch all existing callers listed in Placement.

Open `SharingSession` asynchronously once using `AndroidFamilyStorage`, the configured origin and application scope. Pass that same storage object to `AccountClient`. Never construct an account HTTP client for a blank fixture origin.

Preserve schema 8, legacy token migration, provisional checks, board 0, database selection, picked-name restrictions, pending queues, remembered order, phone primary and Show more players. Preserve the existing installation’s primary cleanup when deleting disposable Family caches.

Translate `FamilyState` into the host’s loading, error and navigation states. Reset every active window when the origin changes or a player becomes unavailable. Keep the unscored roster distinct from earned zeroes.

Exit with successful same-signer upgrade and Family regression checks. Do not expose accounts yet.

### S4 — Add consent, sign-in and recovery entry — essential

Reuse the neutral device age screen and grown-up controls. Add separate save permission and World permission, initially off. Local play remains immediate. Unknown age, disabled sharing and fixture mode prevent automatic account activity.

On eligible phones expose Settings → Account & recovery. Offer explicit creation and recovery through Google or a saved key. Obtain a fresh server nonce for every deliberate Google attempt and return the proof through the shared client. Require confirmation before completing key registration.

Handle cancellation, expired challenges, wrong credentials, `switch_credential` and `enrollment_required`. Require deliberate enrollment in another game. Never create accounts as a recovery fallback.

Update live consent before submitting changes. Every consent submission invalidates sessions and challenges, so avoid submitting unchanged policy on startup. Clear cached account and World views immediately on permission loss and require recovery after a change.

Under-13 devices retain Device and Family play, picked names and existing shared roster access. No World surface, Google initialization or typed-name upload. Restrict any permitted closed-family recovery to the reviewed shared policy.

### S5 — Attach and restore personal players — essential

Introduce a durable opaque local player ID and explicit mapping to game, account and profile ID. Keep Device, Family and protected identities separate even when spelling matches.

Offer attachment only from a deliberately selected player. Preview local and acknowledged data, resolve picture and equipment choices and preserve the higher compatible personal progress. Never bulk-import Family standings or infer personal ownership from a roster.

Recovery fetches all acknowledged profiles and makes each independently playable. Preserve other local players and unsent progress. Restore pictures, earned bests, reached levels and collections without populating Family or World queues.

Persist personal changes before network submission. Use shared operation receipts, one outstanding change per player, reconciliation after lost replies, revision-conflict previews and reconnect retries. Distinguish last successful save from pending work.

Store changes and newly reached levels must participate in personal synchronization even when a turn does not produce a new best. Excess scores remain local under the existing 9,999 sharing ceiling.

### S6 — Complete device management and deletion — essential

Expose device listing, lost-device revocation, sign-out, sign-out everywhere, backup-key replacement and fresh authentication for sensitive operations within the existing five-minute window.

Separate leaving Family, withdrawing World, deleting a player, removing Star Sling enrollment and deleting the shared account. Explain effects across games and devices before confirmation.

Purge only affected local personal mappings, caches and pending work after confirmed deletion. Reconcile ambiguous failures through recovery. Refresh Family membership after revocation. Preserve guest history and unrelated members.

Enable `/recovery-help` and `/delete-account` with an operational support route. A browser request opens reviewed ownership verification. Its reference alone grants no access.

This is the Release 2 acceptance boundary. Demonstrate recovery, deletion and Family preservation before enabling World.

### S7 — Add World enrollment and standings — essential

Enable World first on isolated game-services staging.

Add World alongside Device and Family on eligible phones. Signed-out players see account creation or recovery. Signed-in players choose an acknowledged profile, grant device permission and separately approve the exact public alias and picture.

Use the shared catalogue preview, reroll and selection functions. Display the server-generated color, object and three-digit discriminator. Resolve collisions by refreshing status and offering another choice.

Render the leading 100 in server order and the separate nullable own row. Preserve tied ranks. An enrolled profile without an accepted score has no ranked row.

Show only generated alias, approved picture, accepted best and rank. Never provide Family-style “Play as” actions for World opponents. Keep standings ephemeral and clear them on identity, permission, session or service changes.

### S8 — Connect real ranked gameplay — essential

Extract turn ownership from `GameViewModel`. Bind each turn to its selected identity, storage origin, session generation, play mode and optional issued attempt.

1. Preserve the existing hub, first level choice, remembered level, Change level and Play again behaviour. Keep ranked choices separate from local choices.
2. For ranked play, obtain fresh World status and successfully issue an attempt before starting the engine. A replay requires a new attempt.
3. Use the service’s actual `maxStart = floor(accepted World best / 30) + 1`. A best of 30 opens level 2, 60 opens level 3 and 9,990 opens level 334. The earlier accounts draft’s formula is obsolete.
4. Pass the existing carried total and active `RunEngine.durationMs`. Preserve the 2,500 ms minimum per newly completed stack, server elapsed-time checks, rules version and 9,999 ceiling.
5. Commit the legitimate local turn independently. Persist the completed ranked attempt before submission. Retry identical pending submissions after reconnect or restart until acknowledgement or the 30-minute expiry.
6. Display verified, pending, rejected, expired and local-only outcomes separately. Refresh status after a lost acknowledgement. Only accepted competitive progress unlocks ranked starts.
7. Reject stale callbacks and avoid duplicate completion on rotation, retry or navigation. A failed issue offers local play explicitly. Never promote an offline turn retrospectively.

Personal saves and existing Family recording continue according to their own selected scope. World acceptance cannot erase or lower either.

### S9 — Finish safety and withdrawal — essential

Provide alias and score reports against real ranked rows, operator review, alias reset, suspension and confirmed withdrawal.

Implement the approved private blocking and alias-change controls through the shared service unless the owner accepts the later reduction. Blocking affects the viewer’s presentation without renumbering other players. Alias replacement must preserve the existing competitive best and reject collisions.

Withdrawal removes the public entry and outstanding attempts. Rejoining starts fresh. Explain that disabling World on one device alone leaves an existing public entry elsewhere.

Verify that correcting age, switching accounts, revoking access and disabling the service immediately remove World state from every window.

### S10 — Release and controlled activation — essential

1. Rehearse additive migrations against an authorized private export. Compare existing Family inventories and preserve the unusual staging migration order.
2. Game-services verifies pinned targets, backup, bookmark, migration history and serving-version evidence. Apply only new approved migrations.
3. Deploy accounts with World off. Validate v2 compatibility, v3, support pages, Google and key recovery, deletion and scheduled cleanup.
4. Publish the approved compatible APK through Star Sling’s existing signing process.
5. After independent acceptance and supervisor authorization, enable World through game-services. Run real competition, moderation and withdrawal checks.
6. On failure, turn World off first while keeping account recovery and Family available. Restore the verified compatible Worker if necessary. Preserve D1 and all newly earned data.

Rehearse that rollback before activation. The old S1 baseline rollback alone cannot serve as the normal post-account recovery procedure.

## Tests

Use mirrored production packages under `src/android/app/src/test/kotlin/com/dirtyredz/starsling/` and `src/android/app/src/androidTest/kotlin/com/dirtyredz/starsling/`.

| Location                                                                                                                                                                                                                              | Coverage                                                                                                                                                                                                                                           |
| ------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- | -------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| game-services `tests/worker/index.test.ts`, `tests/worker/accounts/{accountFixture,accounts,saves,deletion,world,attempts,ranking}.test.ts` where applicable, new `tests/worker/accounts/{availability,progress,preferences}.test.ts` | Deployment admission, genuine authorization boundaries, consent changes, credential decisions, game isolation, inventory reconciliation, deletion, alias operations, ranked rules and idempotency. Update the existing `accountFixture.ts` helper. |
| game-services `tests/cloudflare/{commands,cutover,migrations}.test.mjs`                                                                                                                                                               | Closed defaults, valid and invalid flag combinations, binding verification, route probes, migration preservation, moderation and rollback. Exercise empty and previously populated account databases.                                              |
| game-services Android `src/android/game-services/src/test/kotlin/com/dirtyredz/gameservices/`                                                                                                                                         | Extend `SharingSessionTest`, `SharedInstallationTest`, `BoardNamesTest`, `AccountClientTest`, `WorldClientTest`. Add `accounts/SaveSyncTest.kt` and `world/RankedSyncTest.kt` for persistence, races, retry disposal and revocation.               |
| Star Sling `session/{FamilyControllerTest,PlayerSessionTest,TurnSessionTest}.kt`                                                                                                                                                      | Multiple windows, origin changes, full recents, phone primary, storage failures, cancellation, stale completion and scoped level selection.                                                                                                        |
| Star Sling `accounts/{AccountControllerTest,ConsentSettingsTest}.kt`, `players/ProtectedPlayersTest.kt`, `store/PlayerInventoryTest.kt`, `scores/ReachedLevelsTest.kt`                                                                | No automatic enrollment, age correction, same-name isolation, all-player recovery, picture conflicts, owned-item union and missing catalog items.                                                                                                  |
| Star Sling `world/{WorldControllerTest,RankedTurnTest}.kt`, `session/HubStartTest.kt`, `settings/SettingsRouteTest.kt`, `play/SoundCuesTest.kt`                                                                                       | Eligibility, pending results, replay, tied ranks, acknowledgement-only unlocks, Back and unavailable-service behaviour.                                                                                                                            |
| Android instrumentation `scores/{ScoreUploadTest,BoardNamesPersistenceTest}.kt`, `players/LevelPickerTest.kt`, `session/PerfectRunTest.kt`, `store/StoreFlowTest.kt`                                                                  | Adapt existing tests to supported library boundaries without exposing private production internals. Retain all five current cases.                                                                                                                 |
| New Android instrumentation `accounts/{RecoveryFlowTest,AccountUpgradeTest}.kt`, `world/{WorldFlowTest,WorldRestrictionsTest}.kt`                                                                                                     | Navigation, keyboard and recreation, scoped restore, restricted wall screens, ranked play and service loss. Reuse `play/ShotDriver.kt`. Update the runner’s exact expected test list and counts.                                                   |
| `scripts/android/sync-game-services.test.mjs`, `measurement.test.mjs`                                                                                                                                                                 | Reproducible import, SHA drift, missing files, staging origin and release isolation.                                                                                                                                                               |

Move duplicate implementation tests to game-services where coverage is missing. Retain host integration assertions in Star Sling. Fixture tests never establish real-world acceptance.

## Verification

**No local Gradle.** No windowed tests on Valhalla. The following are implementer gates, not results from this planning session.

**Star Sling**, Windows, Node 22.22.1, populated cache, in order:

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

The Star Sling Worker commands remain offline checks only. Never bypass `scripts/cloudflare/freeze.mjs`.

**Game-services**, Windows, Node 22.22.1:

```powershell
npm ci --offline
npm run typecheck
npm run test:fast
npm run lint
npm run format:check
npm run check:unused
powershell -NoProfile -ExecutionPolicy Bypass -File scripts/owner/owner-run.test.ps1
npm run migrate:local
npm run deploy
dk check
```

**Android on ANU only**

- Sync committed revisions through `anu_sync`, wait for completion, then use `anu_run` with the corresponding SHA. Queue one heavy job at a time.
- Game-services runs `fastCheck`. Star Sling runs `fastCheck`, `androidDebug` and `androidStaging`.
- Prepare the exact offline Credential Manager dependencies and isolated test signer before connected testing.
- Run the documented headless API 36 connected suite from the dedicated ANU checkout with `powershell -NoProfile -ExecutionPolicy Bypass -File .\scripts\android\perfect-tests.ps1 -Direct`.
- Verify the same-package, same-signer upgrade separately. A `.staging` APK cannot establish a `.debug` upgrade.
- Inspect release configuration for the production origin, audience, disabled backup and exclusion of test credentials.

Confirm guest play, Family roster and management, phone primary, hub, Store, Pause, Settings, foreground refresh, personal recovery and ranked Results on installed apps. Verify portrait wall-mode return and three-minute idle exit.

For each repository, follow Docket’s guide before the first item write, claim work in its worktree, release when finished and run `dk check` before pushing.

## Validation

Independent `validator` agent under `agents/validator.md`. The orchestrator records both pre-change SHAs and the deployed service version **before developer dispatch**. Use actual installations, real credential exchanges and scores earned through gameplay. No inserted score rows, fabricated responses or producer screenshots as acceptance evidence.

### Existing household and guest preservation

- Claim: The upgrade preserves existing Family play and guest progress without granting ownership by spelling.
- Metric: Changed historical values, missing eligible players, unintended account attachments and unauthorized disclosures, in counts.
- Method: On preserved same-signer installations, inventory the existing Family roster, pictures, scores, reached levels, selections and phone primary. Upgrade without clearing data. Exercise the owner-authorized Lorelei installation and portrait wall board. Repeat with a fresh unjoined phone using the same spelling, then join through a real member invitation. Inspect independent before/after evidence privately.
- Runs: 1 per SHA for each deterministic scenario.
- Target: Zero unintended changes, zero unauthorized access, all existing members retain permitted play.
- Baseline: pending

### Accounts, recovery and Store

- Claim: An account restores every acknowledged player and their protected progress on a replacement phone.
- Metric: Seconds from credential submission to playable restored roster, incorrect or missing recovered values, cross-profile contamination and accepted revoked operations.
- Method: Use two isolated phones per credential route against the authorized staging Worker. Earn distinct scores, levels, pictures and gear for at least three profiles. Restore after reinstall and onto a replacement phone. Exercise wrong credentials, overlapping names, unsent progress, interrupted synchronization and lost-device revocation.
- Runs: 3 per SHA per credential route for recovery time, 1 per SHA per deterministic failure case.
- Target: Median recovery within 60 seconds under normal connectivity, every acknowledged value restored, zero unrelated transfers or accepted revoked operations.
- Baseline: pending

### World eligibility and privacy

- Claim: Only eligible signed-in installations with explicit opt-in can access World, and no private player name is published.
- Metric: Unauthorized successful requests, private identifiers in public payloads or displays and surviving restricted views, in counts.
- Method: Exercise unknown, Under 13, 13–17 and 18+ device bands, including an eligible installation subsequently corrected to Under 13. Use distinctive private names on real household test profiles. Inspect actual public responses from another installation, the child’s outbound traffic and every visible phone and wall-board route. Repeat after sign-out, revocation and switch-off.
- Runs: 1 per SHA per permission transition.
- Target: Zero unauthorized access, zero private identifiers and zero retained World views after invalidation.
- Baseline: pending

### Competitive play and standings

- Claim: World ranks actual accepted turns independently of personal and Family history.
- Metric: Incorrect scores, ranks, unlocks, duplicate submissions and lost legitimate local results, in counts.
- Method: Use independently installed clients and separate accounts. Earn a personal best before enrollment. Start World at level 1, earn real clears and ties, replay, change levels, interrupt connectivity after issue and after submission, restart, recover on another phone and withdraw. Compare the independent clients’ rankings with authorized service records. Verify the own-row boundary using an established pilot population exceeding 100 earned entries when available.
- Runs: 1 per SHA per deterministic scenario.
- Target: Correct carried totals and tied ranks, no advancement before acknowledgement, no duplicate credit, no lost local turns and no private profile leakage. Keep the outside-top-100 acceptance open until sufficient real entries exist.
- Baseline: pending

### Deletion, moderation and rollback

- Claim: Public entries and deleted personal data cannot return through stale clients, and World can be disabled independently.
- Metric: Remaining visible entries, successful revoked operations, unrelated record losses and elapsed days to reviewed erasure.
- Method: Use accounts with acknowledged progress and two connected installations. Report an actual ranked entry, perform authorized operator review, withdraw, delete a profile and then a separate account. Reconnect stale clients. Submit a browser deletion request and complete the reviewed process. Exercise the staging World-off procedure while checking Family and recovery.
- Runs: 1 per SHA per deterministic route, 3 reviewed requests per SHA for elapsed-time measurement.
- Target: Immediate public suppression and session invalidation on confirmed removal, zero resurrection or unrelated losses, reviewed active-system erasure within 30 days, Family and recovery remain usable during World shutdown.
- Baseline: pending

## Docs

| Document                                                                                                            | Update                                                                                                                                                             |
| ------------------------------------------------------------------------------------------------------------------- | ------------------------------------------------------------------------------------------------------------------------------------------------------------------ |
| Star Sling `docs/plans/star-sling-accounts.md`                                                                      | Add governing implementation amendment, superseded assumptions, shared dependency and release gates.                                                               |
| Star Sling `CLAUDE.md`, `README.md`                                                                                 | Replace the obsolete no-accounts description. Retain backend freeze, signing and ANU boundaries.                                                                   |
| Star Sling `STRUCTURE.md`                                                                                           | Update Layout for the pinned library, synchronization script, host controllers, account screens, World and mirrored tests.                                         |
| Star Sling `docs/DECISIONS.md`                                                                                      | Record protected identity, consent scope, inventory recovery, ranked authority and approved wall restrictions.                                                     |
| Star Sling `docs/FEATURES.md`                                                                                       | Explain creation, recovery, multiple profiles, verified turns, offline outcomes, safety and deletion.                                                              |
| Star Sling `docs/ARCHITECTURE.md`                                                                                   | Document shared session ownership, scoped player storage, v2/v3 separation, progress reconciliation and attempt lifecycle.                                         |
| Star Sling `docs/GOTCHAS.md`                                                                                        | Record staging origin, migration of the device bearer, phone-recents differences, session invalidation, signer constraints and terminal retries.                   |
| Star Sling `docs/mockups/README.md`                                                                                 | Catalogue approved portrait replacements and the corrected account and World states.                                                                               |
| Both repositories’ `docs/PRIVACY.md`                                                                                | Publish reviewed collection, age, consent, third-party credential, visibility, support and retention disclosures.                                                  |
| Game-services `README.md`, `STRUCTURE.md`, `docs/{ADOPTION,API,ARCHITECTURE,DECISIONS,FEATURES,GOTCHAS,ROADMAP}.md` | Replace scaffold/test-only descriptions as each gate opens. Document production modes, new profile fields, library pin, safety operations, migration and rollback. |
| Game-services `docs/plans/game-services.md`, `docs/plans/game-services-handoff-lead.md`                             | Record delivered S2–S5 capabilities, operator ownership, evidence and remaining Math adoption work.                                                                |

## Open questions / assumptions

| Decision                | Planning assumption                                                                                                                                                                                                                                                           |
| ----------------------- | ----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| Approved World controls | Include blocking and self-service alias change. Obtain recorded owner approval before reducing either interaction to the later service scope.                                                                                                                                 |
| Desktop                 | The requested desktop game surface is the existing 1080×1920 portrait FCC wall board. Browser account support also receives desktop review. Credentials and competition remain phone-only.                                                                                    |
| Under-13 accounts       | Preserve the shared plan’s closed-family recovery allowance only where reviewed and authorized. Device and Family remain available. World is always prohibited.                                                                                                               |
| Progress                | Recover acknowledged personal bests, reached levels, pictures and Store unlocks. Keep competitive unlocks exclusively server-authorized. No currency or purchase implementation.                                                                                              |
| Family attribution      | Preserve equal member powers. Explicitly published profile entries can be removed on deletion. Historical ownership cannot be inferred from names. Ambiguous history goes through reviewed support.                                                                           |
| Math Hyperdrive         | Its `dk-1d117372` remains a later consumer. Shared credentials require explicit game enrollment. Membership, saves and rankings remain game-scoped. Math’s current patrol and promotion rules need their own adapter before World admission.                                  |
| Release authority       | Skippy assigns the absent game-services lead and authorizes staging, signing and production operations. The existing Cloudflare credential does not itself grant release approval.                                                                                            |
| Baseline evidence       | The checked-out app advertises `0.1.18`. Confirm release and deployment state independently. Docket read commands returned `DOCKET_NOT_A_REPO` in this sandbox, so the requested item bodies were read directly. No item writes, builds, tests or deployments were performed. |
