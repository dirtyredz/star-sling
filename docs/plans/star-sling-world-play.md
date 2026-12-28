## Chosen scope

Revised 2026-12-27 following the owner's mockup review, `dk-991b0719`. This section governs implementation. **The owner answered “Change something”. No build until the revised plan and phone and portrait wall-board mockups are approved.**

**Needs owner OK** on automatic name changes (public-score eligibility was answered 2026-12-27, see Owner approval). See [Open questions / assumptions](#open-questions--assumptions).

| Item                                                                                                                                       | Decision                                  | Why                                                                                    |
| ------------------------------------------------------------------------------------------------------------------------------------------ | ----------------------------------------- | -------------------------------------------------------------------------------------- |
| Mockups and independent baseline (S0)                                                                                                      | keep                                      | Required before implementation.                                                        |
| Shared library at one pinned SHA, storage adapter over the existing token                                                                  | keep                                      | Accounts and public scores share registration with Family.                             |
| Full Family adoption, file deletions and token migration                                                                                   | defer, `dk-8fac9a1a`                      | Preserve working code and household history.                                           |
| Game-services switches, Store migration, report review, rejected submissions leaving the queue                                             | keep                                      | Required for release.                                                                  |
| First release — consent, Google or key, attachment, recovery of all players including Store and reached levels, devices, deletion, support | keep, World off                           | Protect progress independently of public visibility.                                   |
| Second release — optional public scores, standings, safety and withdrawal                                                                  | revise                                    | One ordinary game, one Play button, one set of levels.                                 |
| Public identity                                                                                                                            | revise                                    | Automatically generated name and the player's existing picture.                        |
| Star Sling account wording                                                                                                                 | revise                                    | Every screen and support page speaks only about Star Sling and the player's account.   |
| Blocking and self-service name change                                                                                                      | keep blocking, propose random replacement | Retain control without a name-building screen. Replacement needs owner OK.             |
| New sync classes, module splits, equipment validation and conflict screen                                                                  | cut                                       | Use the library's existing queues. Union owned items and keep the last equipment save. |
| Separate reached-level sync                                                                                                                | cut as separate machinery                 | Include the level in the Store save extension.                                         |
| Browser mockups and expanded documentation                                                                                                 | cut                                       | Review screenshots of the actual support pages. Keep the living-doc updates below.     |
| Instrumented tests                                                                                                                         | keep two new                              | Recovery and ordinary play with public scores. Retain the existing five.               |
| Real population exceeding 100 entries and three deletion timings                                                                           | cut                                       | Cover the rank boundary in server tests. Validate one reviewed deletion.               |

## Owner approval (2026-12-27, Mailbox `star-sling-world-play-v3-1227`)

- Mockups and plan: **Approve**. Skippy and the lead may dispatch build slices, Release 1 first.
- Existing best scores: "Only new, server-checked games go public (harder to fake)".
- Start a public game at any saved level: **Yes**.
- Note (Owner ask 17): the server check must stay invisible. No screen, message or control differs between a shared and an unshared player beyond the sharing switch and the public listing. Before building S7/S8, review every Results and offline sharing message against this.
- Not answered: the "Give me another random name" control and the Scores footer label.

## Owner asks (verbatim)

Rows 12–15 come from the owner's **“Change something”** response, Mailbox `star-sling-world-play-approve-1227`, 2026-12-27. The proposed limitations in rows 12 and 15 await approval.

| #   | Owner's words (verbatim, with source)                                                                                                                                                                                                                  | Slice      | Real-data acceptance check                                                                                                                                                                                               | Status         |
| --- | ------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------ | ---------- | ------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------ | -------------- |
| 1   | "Full world play (needs accounts)" - `dk-991b0719`, Mailbox, 2026-12-27                                                                                                                                                                                | S1–S10     | Two independently installed phones sign in, play normally and see each other's accepted scores and ranks.                                                                                                                | kept           |
| 2   | "This acct thing needs to be planned properly assuming a work wide audience. A person can play locally but needs an acct Google play to join the world eye and preserve their scores, an acct recovery section is needed." - `dk-7fed9e04`, 2026-12-25 | S4–S9      | Play offline immediately. Protect and recover earned progress independently through Google and a recovery key. Require authentication for public scores.                                                                 | kept           |
| 3   | "I had lorelei install star sling and typed her name in and it recognized her previos account. Which I am glad it did but it needs to not do that in the future" - `dk-a46cb855`, 2026-12-25                                                           | S3, S5     | Preserve Lorelei's existing Family history. A fresh installation using the same spelling receives no history or account. Joining permits Family play without personal ownership.                                         | kept           |
| 4   | "I intend to reuse the same Account & Recovery setup planned for Star Sling in other apps too, including Math Hyperdrive." - `dk-4f25f349`, 2026-12-26                                                                                                 | S2–S6      | Recover several earned profiles through the pinned library. At Math adoption, recover independently earned progress using the same credentials and verify isolation.                                                     | kept           |
| 5   | "That ask also applies to 13+ and kids names though." - `dk-4f25f349`                                                                                                                                                                                  | S3–S7      | Exercise all age bands on installed clients. Check actual requests and public responses for private names. Repeat at Math adoption.                                                                                      | kept           |
| 6   | "Essentially our own plugin becuase math hyperdrive will have family boards and world leader board aswell" - `dk-4f25f349`                                                                                                                             | S2–S9      | Use Family, recovery and public scores through game-services. At Math adoption, independently join and compete without inheriting membership or rankings.                                                                | kept           |
| 7   | "no shared screens its api and app internals only each app build its own screens to connect" - game-services `docs/plans/game-services.md`, owner ruling, 2026-12-26                                                                                   | S2–S9      | Inspect installed Star Sling screens using the pinned headless library. Repeat with Math's own screens at adoption.                                                                                                      | kept           |
| 8   | "Each device supports multiple players. Account recovery restores all players on that account, with their scores and progress." - accounts plan, owner ruling 10                                                                                       | S5, S6     | Recover three separately played profiles, including matching names, onto a clean phone. Compare acknowledged bests, levels, pictures and collections.                                                                    | kept           |
| 9   | "A device identified as under 13 may join private family boards, but is excluded from the worldwide leaderboard, even when signed in." - accounts plan, owner ruling 8                                                                                 | S4, S7, S8 | Join an occupied Family board. Correct an eligible installation to Under 13 and verify public access ends in every window and at the server.                                                                             | kept           |
| 10  | "Typed names stay on the device" - accounts plan, Mailbox, 2026-12-26                                                                                                                                                                                  | S3–S5      | Type a distinctive name on an under-13 device, play, join and reconnect. Inspect outgoing requests and another member's roster.                                                                                          | kept           |
| 11  | "Yes, follow the player" - Store unlocks, `dk-66784681`, Mailbox, 2026-12-26                                                                                                                                                                           | S2, S5     | Unlock and equip different items for two players. Recover both on another phone and verify ownership, equipment and isolation.                                                                                           | kept           |
| 12  | "random account names created auto matically," - Mailbox `star-sling-world-play-approve-1227`, 2026-12-27                                                                                                                                              | S7, S9     | Enable public scores for two saved players without entering or selecting a name. Request another random name and verify the existing score survives.                                                                     | needs owner OK |
| 13  | "the picture they choose for their game should be what the world sees," - same Mailbox response                                                                                                                                                        | S5, S7     | Choose a picture in the ordinary picker, publish a score and change the picture without improving the score. A second phone sees both choices after synchronization.                                                     | kept           |
| 14  | "we shouldent be mentioning other games in this game." - same Mailbox response                                                                                                                                                                         | S4, S6, S7 | Exercise account creation, existing credentials, recovery, devices, errors, deletion and linked support pages. Inspect every visible message and accessibility label.                                                    | kept           |
| 15  | "why are we seperating world play and local play they are the same the only thing you're doing is allowing your score to be public" - same Mailbox response                                                                                            | S7, S8     | Compare the same player's hub, levels, gameplay, Results and replay before and after sharing. Exercise a previous best, higher start, offline start and interrupted upload. Check the public outcome from another phone. | needs owner OK |
| 16  | "This is to congested for mobile" - owner, phone Scores screenshot, 2026-12-27 (`dk-df8e5657`)                                                                                                                                                         | S7         | On the installed phone, the Scores screen shows each family member on one line with Play as, Hide and Report still reachable.                                                                                            | kept           |

The December 25 account rulings settle Google or recovery key, equal Family membership, device-based age and the 30-day deletion target. The latest review supersedes the separate competitive screens and manually constructed public identity.

## Goal

Let a player protect their progress, recover it on another phone and optionally make scores public without changing how they play. Preserve immediate offline play, household history, the ordinary player hub and the existing level progression.

Diagnosis: none (planned feature integration revised following owner design review).

## Placement

`docs/plans/star-sling-accounts.md` remains the earlier product specification. This plan supersedes its separate competitive progression, word builder, legacy backend ownership and obsolete wall layouts. The checked-out Android app is `0.1.18`, code 19. Confirm the published baseline independently.

### Star Sling

`A/` = `src/android/app/src/main/kotlin/com/dirtyredz/starsling/`.

| Files                                                                                                                 | Responsibility                                                                                                                                             |
| --------------------------------------------------------------------------------------------------------------------- | ---------------------------------------------------------------------------------------------------------------------------------------------------------- |
| `src/android/{settings.gradle.kts,build.gradle.kts,gradle/libs.versions.toml,app/build.gradle.kts}`                   | Include the pinned library and Credential Manager dependencies. Separate offline, staging and production configuration.                                    |
| `src/android/vendor/game-services/`, `scripts/android/sync-game-services.mjs`                                         | Import the reviewed module's build definition, manifest and production Kotlin. Record the SHA and verify reproducible synchronization.                     |
| `scripts/android/{measurement,measurement.test}.mjs`                                                                  | Replace the retired staging origin with `https://game-services-staging.dirtyredz60.workers.dev`. Preserve the operational freeze.                          |
| `A/session/StarSlingApplication.kt`, new `A/accounts/AccountServices.kt`, `A/sharing/InstallationAdapter.kt`          | Own the application-scoped account client and adapt the existing `BoardStore` token. Keep account state separate from Family orchestration.                |
| `A/session/SharingSession.kt`                                                                                         | Route initial registration and rejected-token replacement in `checkCode` through the shared registrar. Retain the current Family implementation.           |
| `A/session/GameViewModel.kt`, new `A/session/{PlayerSession,TurnSession}.kt`                                          | Extract player identity, scoped progress and turn lifetime. Keep navigation and presentation in the view model.                                            |
| `A/StarSlingApp.kt`, `A/settings/{SettingsHost,SettingsRoute,SettingsScreen,SharingControls}.kt`                      | Route phone account controls, enforce per-window board restrictions, refresh on foreground and describe the actual sharing settings.                       |
| New `A/accounts/{AccountController,ConsentSettings,GoogleSignIn}.kt`                                                  | Coordinate consent, credential exchange, attachment, recovery and account actions through the library.                                                     |
| New `A/accounts/{AccountScreen,CredentialScreen,RecoveryScreen,SavePreviewScreen,DevicesScreen,DeletionScreen}.kt`    | Own the Star Sling account screens and confirmations.                                                                                                      |
| New `A/players/{ProtectedPlayers,ProfileSelection}.kt`, `A/players/{NameScreen,PhonePlayerHome,PicturePicker}.kt`     | Persist opaque player mappings, expose restored players and reuse the ordinary picture editor.                                                             |
| `A/scores/ReachedLevels.kt`, `A/store/PlayerInventory.kt`                                                             | Read, apply and snapshot protected personal progress using the correct player identity. Preserve existing guest and Family preference keys.                |
| New `A/world/{WorldController,PublicScoresSettings,WorldStandingsScreen,WorldPlayerOptions,PublicScoreSubmission}.kt` | Present visibility, standings and safety actions. Associate an ordinary turn with its optional server attempt. No second game session or submission queue. |
| `A/players/PlayerHubScreen.kt`, `A/scores/LeaderboardScreen.kt`, `A/results/ResultScreen.kt`                          | Use the selected player's scoped data, offer World as a standings view and show concise publication status on ordinary Results.                            |
| `scripts/android/perfect-tests.ps1`, `anu.commands.json`, `.github/workflows/android-release.yml`                     | Maintain the connected test inventory, offline dependency readiness and release configuration checks.                                                      |
| `docs/mockups/world-play/{index.html,pack.js,sheets.html,sheets.js,sheets.css}` and eight PNGs                        | Revise the review pack and regenerate matching previews.                                                                                                   |

Keep `RunEngine`, `HubStart`, `LevelScreen`, `PlayScreen` and the existing art and scoring rules unchanged unless a caller signature requires adaptation. Keep implementation files under approximately 800 lines.

Vendoring duplicates library source across repositories in exchange for reproducible offline builds and self-contained Android release archives. Never hand-edit the snapshot.

### Game-services — separate implementation handoff

Relative to `C:\Users\dirty\projects\game-services`, read alongside `docs/plans/game-services-world-play.md` and `docs/plans/game-services-handoff-2026-12-27.md`. Skippy assigns the engineer and operator. Star Sling consumes a reviewed SHA and performs no backend operations.

**Answers to the December 27 handoff**

1. **Publish — no.** Star Sling will not call `AccountSession.publish`. Drop G2.4 for this adoption. Existing Family entries remain independently managed. Never promise that deleting a protected player removes an unlinked Family name.
2. **Separate module — yes.** Make `InstallationStorage.credential` public so the retained Family caller and `AccountClient` serialize registration and replacement against the same installation token.

`W/` = `src/worker/`, `C/` = `scripts/cloudflare/`, `K/` = `src/android/game-services/src/main/kotlin/com/dirtyredz/gameservices/`.

| Handoff                     | Files and required outcome                                                                                                                                                                                                                                                               |
| --------------------------- | ---------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| G1 `dk-98de62d3`            | `W/index.ts`, `W/accounts/{accounts,support}.ts`, `wrangler.toml`, `C/{run,targets,deploy}.mjs`. Replace test-only activation with closed production switches. Restore Star Sling-specific support-page filtering for GET and POST. Remove the game selector and shared-account wording. |
| G2 `dk-2873d237`            | `W/accounts/{progress,saves,erasure}.ts`, `K/accounts/{PlayerSave,AccountSession}.kt`, `K/sharing/InstallationStorage.kt`. Extend protected saves and recovery, expose the registrar and retain existing save receipts.                                                                  |
| Migration                   | One proposed `db/migrations/0010_star_sling_progress.sql`, confirmed against the ledger, containing profile progress columns and private blocks. Update `C/{data,rehearse}.mjs` inventories. Retain all historical migration bytes.                                                      |
| G3 `dk-1167b4bf`            | `C/{run,world}.mjs`. Provide guarded report review, reset and suspension with stale-review protection.                                                                                                                                                                                   |
| G4 `dk-7ef1728c`            | `K/world/WorldClient.kt`, `K/accounts/AccountClient.kt`. Remove terminally rejected submissions without reviving invalid sessions or disturbing sibling attempts. Distinguish public-profile refusal from account authentication failure.                                                |
| G5 `dk-4c0f334c`            | `W/world/{aliases,enrollment,ranking}.ts`, `W/accounts/{saves,erasure}.ts`, `K/world/WorldClient.kt`. Generate names automatically, support approved random replacement, retain blocking and synchronize the ordinary picture.                                                           |
| Revised start authorization | `W/world/{attempts,enrollment}.ts`, `K/world/WorldClient.kt`. Implement the S8 start-level decision consistently in status, issuance, transactional guards, receipts and Android validation. Keep `W/starSlingRules.ts` authoritative.                                                   |

Use the existing server catalogue and uniqueness constraint. The empty preview request already generates a random choice. The current enrollment guard prevents replacement and the stored public picture does not follow profile edits. Both require attention.

The December 27 handoff records unified `GAME_SERVICES_CF_TOKEN` use, the FCC write freeze and the Android lint gate. Owner token narrowing and retirement of the old credential remain pending under `dk-86386f99` and `dk-3efd7654`. Skippy verifies the resulting access. A successful read alone does not establish deploy rights.

### Release 1 service slices and API contract (for the game-services lead)

Release 1 is accounts and recovery with World off. Build in this order. The files are in the handoff table above.

1. **G1 `dk-98de62d3`: production switches and support pages.** `ACCOUNTS=off|star-sling` and `WORLD=off|on`; both `off` leaves Family service as it is. Invalid combinations, test bindings and wrong audiences are rejected. `BOARD_SHARING=family` stays. Support pages (GET and POST) name Star Sling only.
2. **G2 `dk-2873d237`: protected saves and recovery**, with migration `0010_star_sling_progress.sql` (confirm the number against the ledger). The existing profile save gains highest reached level, owned item IDs and equipped background, launcher and balloons. Owned IDs are unioned and unknown ones kept, levels and bests keep the maximum, equipment is last write wins, and omitted fields keep their values. Legacy receipt digests, revision guards, the 8,192-byte request limit, restore and erasure still hold.
3. **Android library:** `InstallationStorage.credential` is public. Star Sling never calls `AccountSession.publish`.

Game-services names the new wire fields and records them in its `docs/API.md` before Star Sling consumes a reviewed SHA. Agree the G3 to G5 and public start-level contract (S2, S8) before the migration is final. G3 to G5 ship with Release 2.

## Sequence

### S0 — Review the revised experience — essential

Record both repository SHAs, installed versions, service version, migration ledger and disabled flags. Obtain independent baseline evidence before developer dispatch.

Prepare the indexed review pack described in [Mockup changes](#mockup-changes). Review phone layouts at 412×915 and 360×800, including a 720×1600 device at 320 dpi. Desktop means the 1080×1920 portrait wall board.

Obtain the owner's decisions on names and public score eligibility. Send the updated handoff through Skippy before game-services implementation.

### S1 — Establish release authority — essential

Skippy assigns the game-services engineer, authorized operator, support contact and moderation reviewer.

The owner configures Google branding, audience, testers, Android application IDs and signing-certificate fingerprints for production and isolated staging. Supply matching public web client IDs to Android and the corresponding `GOOGLE_STAR_SLING` audiences to the Worker. Keep secrets out of the APK.

Approve privacy disclosures, credential handling, alias catalogue, deletion review and backup expiry. Signing and production activation each require authorization.

### S2 — Complete the service contract — essential

Deliver G1 and G2 first.

- `ACCOUNTS=off` and `WORLD=off` preserve existing Family service. `ACCOUNTS=star-sling` enables protected accounts, support and cleanup. Public scores require independent `WORLD=on`.
- Reject invalid combinations, test bindings and incorrect audiences. Preserve `BOARD_SHARING=family` and verify the serving version and routes.
- Add highest reached level, owned item IDs and equipped background, launcher and balloons to the existing profile save. Union ownership, preserve maxima and unknown owned IDs, and use the last supplied equipment selection. Omitted fields preserve prior values.
- Preserve legacy receipt digests, revision guards, the 8,192-byte request limit, restoration and erasure.
- Deliver the public registrar and the Star Sling-only support pages.

Agree G3–G5 and the public start-level contract before finalizing the migration. Deliver those capabilities before the second release.

### S3 — Connect the library without replacing Family — essential

Import the reviewed snapshot. Open `AccountClient` once per application with the installation adapter over `BoardStore`. Update `SharingSession.checkCode` to use the same serialized registration and rejected-token replacement.

Never construct the account HTTP client for a blank fixture origin.

Preserve the schema-8 database, provisional upgrade checks, board 0, history selection, pending work, complete recents, phone primary, picked-name policy and disposable-cache cleanup. Leave the existing Family files in place.

Verify same-signer upgrade and concurrent registration before exposing account controls.

### S4 — Add consent, sign-in and recovery — essential

Reuse the device age answer and grown-up controls. Saving and permission to share scores start off. No account activity on skipped age, disabled online access or fixture builds.

Expose **Settings → Account & recovery** on phones. Offer Google and saved-key creation or recovery. Obtain a fresh nonce for each deliberate Google attempt and require saved-key confirmation.

Handle cancellation, expired challenges and wrong credentials without creating a replacement account. If the service returns `enrollment_required`, offer a neutral **Set up your Star Sling saves** confirmation and obtain fresh proof. Never explain how the credential was recognized.

Submit changed eligibility only. The service invalidates sessions, challenges and outstanding attempts when eligibility changes. Clear restricted views immediately across windows and require recovery when necessary.

Under-13 devices keep Device and private Family play with picked or existing board names, no public surfaces, no Google initialization and no typed-name upload. Retain the reviewed closed-family recovery allowance.

### S5 — Protect and restore players — essential

Give each protected player a durable local ID mapped to account and immutable profile ID. Keep private display labels separate from public identity. Never infer ownership from spelling or attach a Family roster automatically.

Offer deliberate attachment from the selected personal player. Preview the saved and device records, preserve the higher compatible personal progress, union owned items and retain the selected player's current picture and equipment. Keep an explicit option to save separately.

Recover all acknowledged players, including same-spelling profiles, without overwriting unrelated device history or unsent changes. Use the existing picture fallback when there is no saved choice.

Persist edits locally before synchronization. Use `AccountSession.attach`, `save`, `status` and `sync` with one outstanding operation per player. Resnapshot newer local changes after acknowledgement. Reconcile lost responses and revision conflicts through the existing preview and receipt protocol.

Synchronize newly reached levels, picture edits and Store purchases or equipment changes even when the best score is unchanged. Keep excess scores above 9,999 locally.

### S6 — Complete account management and ship recovery — essential

Provide device listing, lost-device revocation, sign-out here or everywhere, backup-key replacement and fresh authentication within the service's five-minute window for sensitive actions.

Use distinct, accurate confirmations for deleting a player, clearing all saved Star Sling data, deleting the account and leaving Family. Describe credentials, saved progress, affected devices and irreversible consequences in ordinary language. Never display game identifiers, shared-account explanations or a “Remove this game” action.

Clear affected protected mappings, caches and pending operations only after confirmed deletion. Reconcile ambiguous responses by recovery. Refresh Family access following revocation. Explain that independently created Family entries require member removal or reviewed support.

Enable `/recovery-help` and `/delete-account`. A request opens ownership review and returns a reference that grants no access.

**First release boundary.** Require staging validator PASS for recovery, deletion and Family preservation. Release the approved APK with public scores disabled.

### S7 — Add public visibility and standings — essential

Enable the feature on isolated staging first.

On eligible phones, offer **Make my scores public** for the selected saved player. Explain what will appear publicly in that setting. Obtain device permission and explicit profile consent without introducing another player-selection or naming journey.

- Generate the public name automatically from the reviewed catalogue, for example `Amber Comet 047`. Store it once per profile. Resolve collisions automatically with a bounded retry and status reconciliation.
- Use the picture already displayed for the player. `PlayerPicture.kt` defines 18 bundled illustrations, permanent IDs 0–17. There are no photos, camera imports or user-supplied images. An unchosen picture uses the existing canonical-name hash modulo twelve. Save its resolved ID before sharing.
- Bind enrollment to the acknowledged profile picture. Update an enrolled entry atomically when an authorized picture edit is acknowledged, including edits without a new best. Reject stale enrollment data and preserve pending local choices. No separate public picture picker.
- Keep the public profile hidden until an eligible score exists under the approved S8 rule.

Add World to **Scores** as a phone-only standings view. Opening it must not call `selectFamily`, change the active database, select a different player or alter the next turn.

Render the leading 100 and nullable own row with server-provided tied ranks. Public rows contain only generated name, picture, best and rank. Opponents have report and block actions. Clear standings on permission, identity, session or service loss.

### S8 — Publish ordinary turns — essential

Use the following proposed rules pending owner approval.

**One game path.** `GameViewModel.begin`, `chooseLevel` and `playAgain` already converge on `play(level)`. Preserve that convergence in `TurnSession`. Keep the existing Store hub, first-choice picker, remembered level, Change level and direct replay.

The ordinary highest start remains the greater of `floor(personal best / 30) + 1` and the level recorded immediately on a clear. Key remembered choices by the same player and history regardless of visibility.

**Server change.** Today the Worker and Android client permit starts only through `floor(accepted public best / 30) + 1`. This would force an experienced player to earn their levels again.

For Star Sling, propose authorizing a public attempt through the greatest of the acknowledged personal best-derived level, acknowledged reached level and accepted public best-derived level, capped at 334. Check the owned profile transactionally during issuance. Never derive authorization from Family data or an arbitrary level supplied by Android.

Update the Android `maxStart` checks for status and receipts accordingly. The returned limit governs submission eligibility only. It never restricts the ordinary picker.

This intentionally trusts acknowledged personal progression for carried points. The existing save API accepts client-reported progress, so this weakens the current protection against forged higher starts. Owner approval is required before changing that trust boundary.

**Attempt lifecycle**

1. Before starting an eligible signed-in player's ordinary turn, silently request a fresh attempt for the chosen level. Repeat for every replay. No attempt for guests, unlinked Family identities, restricted devices or wall launches.
2. Keep offline play immediate. Use a short bounded request opportunity when online. On timeout, refusal, unavailable service or an unsynchronized higher level, start the same ordinary turn at the selected level without an attempt. Ignore late issuance. Never open a fallback dialog.
3. Bind an issued attempt to the player, session generation, originating storage scope, start level and `RunEngine` instance. Preserve the existing gameplay clock, scoring, pause and rotation behaviour.
4. Commit the legitimate local result independently using the existing non-cancellable save. Capture the completed turn through `WorldClient.complete`, including turns below the previous personal best. Never reconstruct a turn from `shot_bests`.
5. Submit the actual carried total and active duration. Keep rules version 1, 30 points per skipped level, 2,500 ms per newly completed stack, server elapsed-time checks, the 9,999 ceiling and the 30-minute attempt lifetime.
6. Retry an identical completed submission after connectivity returns or the app restarts, within expiry. Match receipts and reconcile lost replies. Dispose an actual submit 409 or 422 without treating a refresh failure as a submission rejection.
7. Results always retain the ordinary score, personal best and Play again. Add a small sharing status when relevant. A failed submission cannot undo progress or impose another level choice.

| Situation                                               | Proposed public outcome                                                                                |
| ------------------------------------------------------- | ------------------------------------------------------------------------------------------------------ |
| Best earned before enabling visibility                  | Retain privately. Do not manufacture a historical attempt.                                             |
| New turn from an acknowledged higher personal level     | Authorize the selected level under the revised rule and accept the ordinary carried total if verified. |
| Level opened locally before its save reaches the server | Play immediately. A later turn can qualify once progress is acknowledged.                              |
| Offline before issuance                                 | Save personal progress. No retrospective public submission.                                            |
| Offline after issuance                                  | Persist and retry the actual completion until expiry.                                                  |
| Rejection, expiry or service shutdown                   | Preserve the ordinary result and explain its publication status briefly.                               |
| Personal score above the sharing ceiling                | Preserve locally.                                                                                      |

### S9 — Finish safety and withdrawal — essential

Retain report-name, report-score, private block and unblock. Apply blocks after global rank calculation. Keep the guarded operator review, name reset and suspension procedures.

Propose **Give me another random name** under public score settings. Generate a replacement automatically, preserve the public best and resolve collisions internally. Remove word selection and manual editing. Await owner approval for this reduction of the earlier name-change controls.

Turning off **Make my scores public** withdraws that profile, removes its public entry and outstanding attempts, and preserves personal saves. Re-enabling starts a fresh public entry under the approved score rule.

Distinguish withdrawal from disabling permissions on one device or signing out. Complete withdrawal while authorized. If offline, show that removal is awaiting confirmation and stop new submissions immediately.

### S10 — Release and controlled activation — essential

1. Game-services verifies migration inventory, serving versions, target pins, backup and bookmark. Preserve the unusual staging migration order and existing Family data.
2. Rehearse the account release and public-score shutdown independently. Reuse the existing guarded rollback facilities without rewinding D1.
3. Obtain joint independent staging PASS before each production change.
4. Publish the second approved APK through the existing Star Sling signing process and separately authorize public-score activation.
5. Verify ordinary gameplay, publication, standings, moderation and withdrawal on installed clients.
6. On failure disable World first. Keep Family, account recovery and deletion available.

## Tests

Use mirrored packages under the existing Android `test` and `androidTest` Kotlin source sets.

| Location                                                                                                                                                                                                            | Coverage                                                                                                                                                                                                                                                     |
| ------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- | ------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------ |
| Game-services `tests/worker/index.test.ts`, `tests/worker/accounts/{accountFixture,worldFixture}.ts`, `{accounts,saves,deletion,world,attempts,ranking}.test.ts`, new `{availability,progress,preferences}.test.ts` | Closed defaults, support copy and form admission, profile isolation, progress reconciliation, automatic naming, picture propagation, blocks, erasure, authorized starts, carried totals, timing, expiry, idempotency, ties and own rank outside the top 100. |
| Game-services `tests/cloudflare/{commands,cutover,data,migrations}.test.mjs`                                                                                                                                        | Mode validation, served bindings, migration preservation, report review, stale actions and rollback.                                                                                                                                                         |
| Game-services Android `accounts/AccountClientTest.kt`, `sharing/SharedInstallationTest.kt`, `world/WorldClientTest.kt`                                                                                              | One registration, save receipts, revised start limits, random replacement, 409/422 disposal, refresh failure, sibling attempts, restart and revocation.                                                                                                      |
| Star Sling `session/{PlayerSessionTest,TurnSessionTest,HubStartTest}.kt`                                                                                                                                            | Identical progression with sharing off and on, first picker, remembered choice, replay, higher starts, late issuance, rotation, cancellation, storage retry and multiple windows.                                                                            |
| `accounts/{AccountControllerTest,ConsentSettingsTest}.kt`, `players/{ProtectedPlayersTest,PlayerPictureTest}.kt`, `scores/ReachedLevelsTest.kt`, `store/PlayerInventoryTest.kt`                                     | Age transitions, explicit attachment, all-player recovery, same-name isolation, fallback pictures, pending edits, owned-item union and immediate level persistence.                                                                                          |
| `world/{WorldControllerTest,PublicScoreSubmissionTest}.kt`, `settings/SettingsRouteTest.kt`                                                                                                                         | Visibility without mode changes, no retrospective submissions, ordinary Results, lost acknowledgements, withdrawal, restricted routes and session invalidation.                                                                                              |
| Existing instrumentation `scores/{ScoreUploadTest,BoardNamesPersistenceTest}.kt`, `players/LevelPickerTest.kt`, `session/PerfectRunTest.kt`, `store/StoreFlowTest.kt`                                               | Retain all five cases and small-phone hub visibility assertions.                                                                                                                                                                                             |
| New instrumentation `accounts/RecoveryFlowTest.kt`, `world/PublicScoresFlowTest.kt`                                                                                                                                 | Two new cases covering recovery navigation and the unchanged ordinary game path with sharing enabled. Include restricted wall paths. Reuse `play/ShotDriver.kt`. Update the runner's exact inventory and counts to seven.                                    |
| `scripts/android/{sync-game-services,measurement}.test.mjs`                                                                                                                                                         | Reproducible import, SHA drift, staging origin and release isolation.                                                                                                                                                                                        |

Fixture tests establish integration behaviour. Real acceptance requires independently operated installations and actual earned scores.

## Verification

**No local Gradle. No windowed tests on Valhalla.** These are implementation gates. No builds, tests or deployments were performed during planning.

Star Sling, from the repository root with Node 22.22.1 and a populated cache, in order:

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

Keep Star Sling's Worker checks offline. Never bypass `scripts/cloudflare/freeze.mjs`.

Game-services, by its assigned engineer:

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

On ANU, use `anu_sync` for each committed revision, wait for completion and run `anu_run` with that SHA. Queue one heavy job at a time. Game-services runs `fastCheck`, including ktlint and warnings-as-errors. Star Sling runs `fastCheck`, `androidDebug` and `androidStaging`.

Prepare cached credential dependencies and the isolated staging signer. Run the documented headless API 36 connected suite from the dedicated ANU checkout:

```powershell
powershell -NoProfile -ExecutionPolicy Bypass -File .\scripts\android\perfect-tests.ps1 -Direct
```

Verify same-package, same-signer upgrades separately. Inspect production origin, OAuth audience, disabled backup and release exclusion of test credentials.

Confirm guest play, phone primary, Family management, Store, ordinary levels, Pause, Settings, recovery and optional publication on installed clients. Check portrait board return and three-minute idle exit.

Follow each repository's Docket guide before the first item write. Claim implementation work in its worktree and release it when finished.

## Validation

Independent `validator` under `agents/validator.md`, jointly for Star Sling and game-services. The orchestrator records both pre-change SHAs and serving version before developer dispatch. Use authorized staging credentials, independently installed clients and actual gameplay. No inserted scores, fabricated responses or producer screenshots as acceptance evidence.

### Household preservation and recovery

- Claim: The upgrade preserves household history and restores every acknowledged personal player and their progress.
- Metric: Missing or changed historical values, unauthorized attachments, incorrect restored fields and recovery time in seconds.
- Method: Inventory preserved same-signer installations privately. Upgrade without clearing data. Check Lorelei's authorized history, a fresh device using the same spelling and a real invitation. On staging, earn different scores, levels, pictures and equipment for three profiles. Recover onto a replacement phone through each credential route. Exercise same-name profiles, unsent changes and lost-device revocation.
- Runs: 3 per SHA per credential route for recovery time, 1 per SHA per deterministic scenario.
- Target: Median recovery within 60 seconds under normal connectivity, all acknowledged values restored and zero unintended changes or transfers.
- Baseline: 28f0475, median 0/3 players and 0/50 fields restored on a clean install (50/50 kept across restart), report C:/Users/dirty/projects/.worktrees/star-sling/world-evidence-28f0475/report.md. No duplicate-spelling second profile could be produced (the app reopens the existing one).

### One game and public scores

- Claim: Enabling public scores preserves the ordinary play experience and publishes eligible turns under the approved rule.
- Metric: Additional play choices, inaccessible earned levels, incorrect public scores or ranks, duplicate submissions and lost personal results, in counts.
- Method: On two independently installed phones, earn a best of at least 120 before opting in. Record the normal level picker and replay. Enable sharing, start at level 5, earn an ordinary score, replay and change levels. Repeat offline before issuance, disconnected after issuance and after a lost response. Restart, reconnect and compare the other phone's standings. Exercise a real terminal rejection by withdrawing and re-enabling on a second installation while a completed attempt is offline.
- Runs: 1 per SHA per deterministic scenario.
- Target: Zero additional play choices, zero lost levels or results, correct carried totals and tied ranks, no duplicate credit and no terminal retry after restart. Historical and offline results follow the recorded owner decision.
- Baseline: pending

### Identity, eligibility and wording

- Claim: Public entries use automatic names and the player's ordinary picture, with no private-name disclosure or references to other games.
- Metric: Unnecessary identity steps, mismatched pictures, unauthorized accesses, private identifiers and prohibited copy, in counts.
- Method: Exercise unknown, Under 13, 13–17 and 18+ installations. Enable sharing on two eligible profiles, change one picture without improving the score and inspect the other phone. Correct an eligible device to Under 13. Inspect redacted requests, account and support flows, accessibility labels and all wall-board routes.
- Runs: 1 per SHA per deterministic scenario.
- Target: Zero naming or public-picture selection steps, zero mismatches after acknowledgement, zero prohibited disclosures and zero restricted access.
- Baseline: pending

### Safety, deletion and shutdown

- Claim: Withdrawal, account deletion and moderation remove the intended public data without damaging unrelated progress.
- Metric: Surviving entries, accepted revoked operations, unrelated losses and reviewed erasure completion within 30 days.
- Method: Report, block, unblock and moderate actual entries. Exercise random replacement if approved. Withdraw, delete a protected player and delete a separate account. Reconnect stale installations. Complete one reviewed browser deletion request. Disable World on staging and verify Family and recovery remain usable.
- Runs: 1 per SHA per deterministic route, one reviewed deletion.
- Target: Immediate suppression on confirmed removal, no resurrection or unrelated loss, independently managed Family history preserved and reviewed active-system erasure within 30 days.
- Baseline: pending

## Docs

- `CLAUDE.md` — replace the obsolete no-accounts description while retaining ANU and backend ownership boundaries.
- `docs/FEATURES.md` — explain recovery, automatic public identity, visibility, ordinary gameplay and offline outcomes.
- `docs/ARCHITECTURE.md` — document the shared registrar, opaque profile identity, save reconciliation, optional attempts and progression authority.
- `docs/DECISIONS.md` — record the owner's approved score eligibility and random-name decisions, two releases and phone-only public controls.
- `docs/PRIVACY.md` in both repositories — describe actual collection, consent, public fields, independent Family entries, support and retention.
- Game-services `docs/API.md` — document production switches, save extension, picture synchronization, naming, start authorization, terminal responses and private blocking.

## Open questions / assumptions

**Why were World and local play separated?** The server was designed to count only turns it knew about before they started, so someone couldn't simply upload a made-up high score. That led the earlier design to give public scores their own levels and Play button. We can keep one game and do the checks quietly.

| Owner decision                                                                                           | Planning assumption                                                                                                                                                                                                                                                                                                                                                                                                   |
| -------------------------------------------------------------------------------------------------------- | --------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| **Should turning on public scores show the best a player already has, including scores earned offline?** | Recommend counting new turns the server can check, while letting players start at any level already saved to their account. Existing bests and offline starts remain personal. This requires accepting the weaker protection around previously earned levels.                                                                                                                                                         |
| **Would you prefer the public score to always match the player's saved personal best?**                  | If yes, game-services should publish the acknowledged personal maximum on opt-in and update it with subsequent saves, including offline progress after reconnect. This is the simplest exact match to the visibility-only request. It replaces mandatory pre-issued attempts as the condition for public ranking and accepts the resulting reduction in score verification. Record the choice before implementing S8. |
| **Should players be able to ask for another random name?**                                               | Recommend keeping **Give me another random name** in settings. No word builder or initial naming step. This preserves self-service replacement with fewer choices and needs owner OK.                                                                                                                                                                                                                                 |

Other assumptions remain settled.

- Public visibility belongs to an explicitly selected protected profile. A shared Family name alone cannot authorize personal publication.
- The player picture is bundled artwork. No photo support or image-upload service is required.
- Desktop means the existing portrait FCC wall board. Credentials, personal recovery and public scores remain phone-only.
- Backend account reuse and game-specific isolation remain intact. All visible Star Sling wording stays within this app.
- Play Integrity, broad promotion, pagination and scale infrastructure remain deferred. `dk-e82fda36` remains the Integrity follow-up.
- Skippy authorizes staging, signing and production separately. The service handoff records both ledgers through 0009. Confirm current deployment evidence independently.
- Docket returned `DOCKET_NOT_A_REPO` in this planning environment. The relevant item bodies were read directly. Neither repository was modified.

## Mockup changes

Revise `docs/mockups/world-play/` before implementation approval. Retain the existing artwork, colour scheme and eight-sheet review format.

Update `sheets.js`, `pack.js`, `sheets.html`, `sheets.css` and `index.html` together. Regenerate all PNGs, captions, thumbnail crops, navigation and frame links. Replace the review title with **Accounts & public scores**. Remove stale reuse links to competing-mode examples, particularly `accounts-scores.png` frame 3.

### 01 — `access.png` — Home & permissions

1. Keep the one-player home and ordinary **Play as Zavi**. Show the local-only explanation only when applicable.
2. Keep skipped age and immediate play.
3. Replace **Allow World play** with **Allow public scores**. Explain that each saved player chooses whether to share. Keep saving permission separate and initially off.
4. Keep Under 13, picked names and Device/Family only.
5. Replace the unavailable screen's **Play locally** branch with **Public scores are unavailable**, **Try again** and **Back**. Ordinary Play remains available.
6. Add signed-out account entry offering creation or recovery without a competing-mode invitation.

### 02 — `saves.png` — Save & restore

1. Replace **Add this game?** with **Set up your Star Sling saves**. Remove the other title, account-origin explanation and game enrollment language.
2. Keep explicit attachment, maximum progress and the option to save separately.
3. Replace the picture and gear conflict screen with a single save summary showing the player's existing picture, current equipment and combined ownership. No additional picture selection.
4. Keep the Store pending-save example.
5. Keep restoration of all acknowledged players, pictures, levels and collections.
6. Keep same-spelling players visibly separate and route either selection to the ordinary hub.

### 03 — `control.png` — Account controls

1. Remove the linked-games warning from key replacement. Explain that the old key stops working and sign-in will be required again.
2. Keep sign-out choices and unsaved-progress warning.
3. Correct player deletion to remove protected progress and public entry. Explain that independently added Family names remain.
4. Replace **Remove game** with **Delete all saved players**. Explain deletion of Star Sling saves and affected device access, with the account retained.
5. Replace **All games** and the multi-title roster with **Delete account forever**. Describe all account data, loss of credentials and affected devices.
6. Keep reviewed deletion help and the warning about recovery keys.
7. Replace shared-account completion with **Account deleted**, an accurate summary of what remains and **Back to Star Sling**.

Check reused device-list and revocation frames for game identifiers. Review actual support pages after game-services removes the selector and cross-title copy.

### 04 — `ranked.png` — Sharing & ordinary play

Retain the filename for existing review links. Replace its title and all six frames.

1. Selected saved player with **Make my scores public** off.
2. Same setting with the automatic name and existing picture shown together, a short explanation of eligible scores and one confirmation. No word controls, picture chooser or separate naming page.
3. The ordinary player hub with the existing gear, Store, one Play button, Change level and Main Menu. No Local/Ranked selector.
4. The ordinary picker showing levels 1–5 for a player with a best of 134. Remove verified-level restrictions.
5. The same hub after choosing level 2. Play remembers the choice. No separate public-level memory.
6. Replace the offline fallback dialog with an ordinary offline play example. No retry-before-play decision or additional Play button.

### 05 — `turns.png` — Results

Keep the five ordinary Results examples with identical scores, controls and navigation. Vary only the small publication message.

1. **Score shared** with the accepted public best and rank.
2. **Waiting to share** with the remaining retry window.
3. **Score saved. Couldn't share this turn.** No repeated rejection.
4. **Score saved. Sharing time expired.**
5. **Score saved on this phone** for an offline start under the proposed eligibility rule.

Remove public unlock announcements and mode-specific replay promises. Every frame has the same **Play again**, **Scores** and **Back to Zavi** actions. Adjust examples 2–5 if the owner chooses publication of all acknowledged personal bests.

### 06 — `world.png` — Scores & safety

1. Keep Device, Family and World standings tabs, ties, leading 100 and separate own rank. Remove **Play ranked**. Add the empty own-row state before a qualifying score.
2. Keep name and score reporting and blocking.
3. Keep the private blocked list and unblock action.
4. Replace **My World entry** with **My public scores**. Show the automatic name and matching ordinary picture. Link picture editing to the existing player editor.
5. Replace word steppers with **Give me another random name**, pending owner approval. Explain that the score and rank remain.
6. Remove **Name taken**. Replace it with successful automatic replacement or a temporary failure that preserves the current name.
7. Replace **Leave World** with **Stop sharing my scores**. State what disappears publicly and what remains saved. Include removal awaiting confirmation when offline.

Use actual catalogue examples throughout, such as `Amber Comet 047`, `Blue Nova 082` and `Jade Orbit 031`. Remove invented colour/object combinations and two-digit discriminators.

### 07 — `board.png` — Wall entry & play

Keep all four 1080×1920 portrait frames.

- Preserve Device entry, Family invitation, scrolling roster, fixed footer, ordinary hub and Results.
- Keep **Back to Family HQ** throughout.
- Ensure shared rendering helpers add no public names, permissions, credentials, submission statuses or public-score actions.
- Retain existing Family pictures, levels and scores.

### 08 — `family.png` — Wall scores & privacy

Keep the three 1080×1920 portrait frames.

- Show Device and Family standings only.
- Preserve restricted Settings, sound, music and Family sharing controls.
- Remove **Check for updates** from wall Settings to match the shipped phone-only updater.
- Keep invitation, hide, report, removal and leave controls. No account, recovery or public-score entry points.

## Compatibility note from game-services (2026-12-27)

G5 (kids' names) is pushed in game-services at `24b460e` and not deployed. Published 0.1.22 keeps working: it calls none of the changed World preview or enrollment routes, sends `world=false`, and account routes stay 404 while accounts are off. **Any Star Sling release that turns World on must vendor the game-services library at `24b460e` or later.**
