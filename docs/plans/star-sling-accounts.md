## Owner asks (verbatim)

**Owner OK needed before implementation.** Google explicitly requires mixed-audience applications to make their entire functionality accessible without Google sign-in. The recommended design requires a Star Sling account for worldwide competition and recoverable personal scores, offers Google sign-in, and provides an equivalent recovery-key route. Requiring Google exclusively needs a policy resolution before it can ship. The owner must also approve the new private-player linking rule and family cutover.

| # | Owner's words (verbatim, with source) | Slice | Real-data acceptance check | Status |
|---|---|---|---|---|
| 1 | “This acct thing needs to be planned properly assuming a work wide audience.” — owner, Skippy relay, 2026-12-25, `dk-7fed9e04` | A0–A12 | Two unrelated households on separate installations use the released identity, recovery and worldwide flows without exposing their private players to each other. | kept |
| 2 | “A person can play locally but needs an acct Google play to join the world eye and preserve their scores,” — same source | A2–A10 | A fresh phone completes and retains real turns offline. A player explicitly creates an account, publishes an earned worldwide best and restores it on another phone. Check Google and equivalent non-Google routes independently. | needs owner OK |
| 3 | “an acct recovery section is needed.” — same source | A6–A7 | Starting in Settings on a replacement phone, recover a real synchronized player, picture and best. Revoke the lost installation and verify its next synchronization is refused. | kept |
| 4 | “I had lorelei install star sling and typed her name in and it recognized her previos account. Which I am glad it did but it needs to not do that in the future” — owner, 2026-12-25, `dk-a46cb855` | A1–A4 | The owner confirms Lorelei's present link survives the approved upgrade. Another installation typing the same spelling cannot assume her player, edit her picture or acquire her unlocks. | kept |
| 5 | “Join code per board; anyone on it can play any name on it” — public-release plan, owner ruling 2 | A3–A4 | Join a real occupied private board by invitation. An existing player's use requires explicit authorization, including when selected through standings. | needs owner OK |
| 6 | “Typed names on private join-code boards (filter, report/hide, board owner can remove names, parent switch); a themed word-builder on any worldwide board.” — public-release plan, owner ruling 6 | A3–A4, A8 | Publish a typed private nickname and a separately chosen worldwide name. Inspect both boards from another device and exercise report, hide, removal and parent controls. | kept |
| 7 | “Age restrictions apply to the device. Player names have no age classification. Adding a child's name on an adult's device leaves the device's status unchanged.” — owner via Skippy relay 12-25 | A5 | Add a child's name on an adult's device; the device keeps adult access. | kept |
| 8 | “A device identified as under 13 may join private family boards, but is excluded from the worldwide leaderboard, even when signed in.” — owner via Skippy relay 12-25 | A4, A5, A8 | An under-13 device joins a family board and is refused World, signed out and signed in. | kept |
| 9 | “World access requires sign-in. Local play works immediately without sign-in.” — owner via Skippy relay 12-25 | A2, A8 | A fresh device plays at once; World refuses it until sign-in. | kept |
| 10 | “Each device supports multiple players. Account recovery restores all players on that account, with their scores and progress.” — owner via Skippy relay 12-25 | A6, A7 | Recover an account with several players onto a clean device; all return with scores and progress. | kept |
| 11 | “A private board belongs to all its members. Multiple accounts and local-only players can share it. The server should retain the shared board data so any authorized member can recover it, even when the original creator is unavailable. This applies to shared board data only.” — owner via Skippy relay 12-25 | A1, A4, A6, A7 | With the creator's device and account gone, another authorized member recovers the shared board data; no personal player data comes with it. | kept |
| 12 | Board powers: “All members have equal powers” — owner, Mailbox answer 12-25 | A3, A4 | Any member can remove names, moderate and make join codes; the creator has nothing extra. | kept |
| 13 | Creator deletes their account: “Board continues for the other members” — same answer | A4, A7 | Delete the creator's account; the other members keep the board and its data. | kept |
| 14 | Authorized member: “Any device currently on the board; a new device rejoins with a code from another member” — same answer | A3, A4, A7 | A current member's code brings a new device back with the shared data, with the creator gone. | kept |
| 15 | Player deletes their data: “Their entries leave the board; the board stays” — same answer | A4, A7 | Delete a player; their entries disappear and everyone else's remain. | kept |
| 16 | “I intend to reuse the same Account & Recovery setup planned for Star Sling in other apps too, including Math Hyperdrive.” — owner, Skippy relay, 2026-12-26 | Release 2 planning | The release 2 plan separates shared account, recovery, age and name pieces from Star Sling specifics before building (dk-4f25f349). | kept |
| 17 | “That ask also applies to 13+ and kids names though.” — same source, extending the ask above | Release 2 planning | The release 2 plan separates shared account, recovery, age and name pieces from Star Sling specifics before building (dk-4f25f349). | kept |
| 18 | “Essentially our own plugin becuase math hyperdrive will have family boards and world leader board aswell” — owner, Skippy relay, 2026-12-26 | Plugin plan before release 2 (dk-4f25f349); covers family boards, release 2 and World release 3 | Accounts, age, names, family boards and world leaderboard are built inside the shared plugin that Math Hyperdrive can adopt. | kept |

**Owner answers, 2026-12-25 (Command Deck Mailbox, relayed by Skippy; override any "needs owner OK", "working default", "pending owner objection" or "Flag" wording about these four points):** the mockups are approved as shown; a joined device can play any name on the board (this narrows row 4 to devices not on the board, accepted by the owner); device age groups Under 13 / 13-17 / 18+ are OK; the 30-day deletion target is OK. Rows 2, 4 and 5 are settled: Google or recovery key, and no hand-approved family links.

## Chosen scope

Lead decision after the plan trimmer, 2026-12-25. A proposal until the owner approves it; nothing is built yet. It overrides the sections below.

**Releases, in order**

1. **Family private boards, amended (A1, A2, A4; A3 reduced).** S2 does not ship as built: 0006 admits every non-revoked installation, the sharing switch does not cover score and picture writes, and existing names can be played by any member. Reconcile the trusted family installations before reopening; keep Lorelei's link and the wall board roster; refuse unauthorized use of an existing name (family links set by hand). External admission stays closed.
2. **Protected saves and recovery (A5–A7).** Optional account, Google sign-in plus an equal recovery-key route, Settings recovery, lost-device revocation, in-app deletion and a public deletion request form.
3. **World (A8, A9 reduced).** Opt-in, themed word-builder, separate competitive best, one bounded leading page plus own rank, server-checked start level. A ranked start unlocks only after acknowledgement.
4. **Public Play release (A11, A12).** Play artifact, privacy and SDK review, consent, closed pilot, controlled rollout.

**Cut or deferred (Docket when work starts):** owner-phone approval flow (A3 option C), independent web sign-in portal for deletion, earned word unlocks, ordered dependent-run queue, Play Integrity (revisit on pilot abuse evidence, before broad promotion), pagination and shared caching, scale infrastructure, parent-managed child profiles, standalone module refactors, A13.

**Owner decisions**

1. Row 2: **settled by the owner (2026-12-25):** create or recover an account with Google **or** a recovery key. Google-only conflicts with Play policy for a game that includes children.
2. Rows 4 and 5: **settled by the owner (2026-12-25):** a device not yet on a board cannot take over an existing player by typing the name. Once it joins with a member's code it is a member and plays like any member device (rows 5, 12, 14). No hand-approved family links. This default overrides the refusal and grant rules in A1, A3, A4, Validation and the mockup list wherever they restrict a member device.
   The owner accepted that a joined device can play any name, which limits row 4 (`dk-a46cb855`) to devices not on the board.
3. Settled by the owner on 12-25 (rows 7–10), replacing "kids offline-only": age applies to the device, never to a player name; an under-13 device may join private family boards but never World, signed in or not; World needs sign-in; local play needs none; a device holds several players and recovery restores all of them.

4. Settled by the owner on 12-25 (row 11): a private board belongs to all its members, accounts and local-only players alike. The server keeps the shared board data, and any authorized member can recover it even if the creator is unavailable. This covers shared board data only, never a player's personal account data.

**Row 11 follow-ups, settled by the owner on 12-25 (rows 12–15):**
- All members have equal powers: remove names, moderate and make join codes. There is no special creator or owner-phone role.
- The board continues when its creator deletes their account or leaves; it is not closed.
- An authorized member is any device currently on the board, with or without an account. A new device rejoins with a code from another member.
- A player who deletes their data has their entries removed from the board; the board stays.

This changes S2 as built (only the owner invites, removes names and manages the board), so A1–A4 must implement it. Not covered by these answers: a board whose last member device is gone has nobody to issue a code.

**Flag, not decided (abuse risk of equal powers):** any one member can remove names and act on reports, so one person (or one lost or borrowed device) could wipe the others' entries or bury a report about themselves. Lightest guard proposed: removal hides rather than erases, with a removal log every member can see and any member able to undo for 30 days. Player-requested data deletion (row 15) stays immediate and is not undoable. Operator reports are kept even when a member hides a name.

**Flag, not decided:** launch countries are open.

**Answered for family boards (owner, Mailbox, 2026-12-26), verbatim:** "Typed names stay on the device". The chosen option read: "typed names stay on the child's device; others on the board see a picked name or picture." Under-13 devices may join family boards under this rule, still never World.

Phone mockups (list at the end) come before the owner approves any UI.

## Goal

Keep Star Sling immediately playable offline, preserve the existing family's players, and add recoverable personal accounts with an explicitly joined worldwide leaderboard. A player's identity survives a phone change, while knowing their name or joining their private board never gives another installation control of their progress.

Diagnosis: none (new product requirements and an explicit reconsideration of existing identity rules).

### Decisions this plan supersedes

| Existing ruling or slice | Disposition |
|---|---|
| Public-release S1 and ruling 1 | Complete. Retain the twelve approved picture IDs and artwork. |
| Public-release ruling 2 | Retain invitation-only boards. Replace automatic use of any existing name with explicit player grants, subject to owner approval. |
| Rulings 3, 5 and 6 | Retain typed private names, the kids-included audience, privacy review and worldwide word-builder. |
| Ruling 4 | Replace the worldwide scheduling hold. Worldwide competition becomes planned work. Keep its naming and audience constraints. |
| `CLAUDE.md` and `docs/DECISIONS.md` | Replace the prohibition on accounts and the assumption that shared spellings confer shared ownership. Keep password-free access and installation credentials. |
| Public-release S2 and `dk-14706238` | **Amend.** Reuse the unmerged private-board implementation. Hold live migration 0006, Worker deployment and APK until A1–A4 and the cutover gates are satisfied. |
| Private-board S2a–S2d | Retain membership, invitations, local default, moderation and scoped storage. Amend family admission, name ownership, every play/edit path and stale-write handling. |
| Public-release S3, `dk-5a53281e` | Expand into the release gate for private sharing, accounts, recovery, deletion and worldwide competition. The Play build remains here, as moved by the private-board chosen scope. |
| Deferred identity `dk-bf06613c`, timing `dk-685e5112`, worldwide/Integrity `dk-e82fda36` | Activate now. The parent draft's identity, worldwide and Integrity work is replaced by A1–A10 below. |
| Scale work `dk-ad46d820` | Bring forward bounded reads, rate limits, caching and capacity planning. Multiple boards and invitation links remain deferred. |

The existing historical drafts remain reference material. Their proposed schemas and slice numbering are not implementation instructions.

### Policy and product decision

Choose **Sign in with Google through Android Credential Manager**, backed by Star Sling's own account service.

Google's [Play Games platform authentication documentation](https://developer.android.com/games/pgs/platform-authentication) separates platform identity from game accounts, prohibits using Play Games Services as the primary game-account system, and describes automatic launch authentication. That conflicts with the desired quiet guest experience. Credential Manager supports deliberate sign-in and a server-verifiable identity.

The decisive constraint is Google's [API Services User Data Policy](https://developers.google.com/terms/api-services-user-data-policy). Mixed-audience applications must make their entirety accessible without Google authentication. Primarily child-directed applications face stronger restrictions. Making local play available while reserving World for Google users does not establish compliance.

Recommend a required **Star Sling account** for World and cloud preservation, with two equivalent credentials:

- **Continue with Google** for eligible users, initiated through a deliberate action.
- **Create or recover with a Star Sling recovery key**, available without a Google account and offering the same features, subject to the same age and consent rules.

An owner preference cannot waive Google's requirements. If the owner insists on Google-exclusive World access, keep the feature closed pending a documented policy determination. Do not silently ship the alternative as though approved.

### Comparable games and felt target

| Game | Documented experience | Lesson for Star Sling |
|---|---|---|
| [Subway Surfers](https://sybo.helpshift.com/hc/en/5-subway-surfers/faq/161-transfer-my-game-progress-to-another-device/) | Connect an online-save provider on the original device and use the same provider on the replacement. | Make protection an explicit Settings action and explain it before a device is lost. |
| [Crossy Road](https://www.hipsterwhale.com/crossy-road-support) | Google Play Games synchronization requires the same account and a prior sync. Its support page warns of delays up to an hour and excludes coins. | Display exactly what has synchronized and what recovery will return. Avoid ambiguous success messages. |

**Felt target:** a guest starts their first turn without an account prompt. A friend reaches private standings within 30 seconds. An already protected player can get back to their picture, best and unlocked level within 60 seconds on a replacement phone under normal connectivity, excluding time waiting for an external parental-verification decision. An outstanding save is always distinguishable from a saved one.

## Placement

`W/` means `src/worker/`. `A/` means `src/android/app/src/main/kotlin/com/dirtyredz/starsling/`. `T/` means the corresponding `src/android/app/src/test/kotlin/com/dirtyredz/starsling/` package. Brace groups below enumerate individual files.

### Worker, database and operations

| Path | Responsibility and reason |
|---|---|
| `db/migrations/0006_private_boards.sql` | Retain the exact reviewed S2 migration. Its family-seeding trigger requires a controlled cutover. |
| `db/migrations/0007_player_grants.sql` | Immutable private players, mapping to existing board rows, device grants, link requests and revocation generations. |
| `db/migrations/0008_accounts.sql` | Accounts, credentials, profile ownership, sessions, protected progress and consent records. |
| `db/migrations/0009_worldwide.sql` | Worldwide participation, word choices, accepted scores, run receipts, indexed ordering and rank counts. |
| `db/migrations/0010_account_erasure.sql` | Deletion state, bounded cleanup and minimal replay protection. Apply before enabling account creation. |
| `W/index.ts`, `W/routes.ts` | Retain the Worker entry point. Extract routing so legacy, account, World and public web handlers have distinct authentication and body limits. |
| `W/access.ts`, `W/limits.ts`, `W/maintenance.ts` | Retain device authentication. Extract rate accounting and scheduled expiry, including session, grant and deletion maintenance. |
| `W/boards.ts`, `W/moderation.ts`, `W/names.ts`, `W/pictures.ts`, `W/scores.ts` | Amend S2 board and legacy writes to enforce grants, membership, terms, removal and scope atomically. |
| `W/requestBody.ts`, `W/scoreTiming.ts` | Keep bounded JSON parsing. Extract the existing timing-version checks from `scores.ts` without changing historical vectors. |
| `W/players/{profiles,grants,linking,legacy}.ts` | Player creation and lookup, authorized devices, owner approval and family migration mapping. |
| `W/accounts/{accounts,google,recoveryKeys,sessions,progress,consent,deletion}.ts` | Separate account lifecycle, Google verification, recovery credentials, revocable sessions, synchronization, eligibility and erasure. |
| `W/world/{participation,words,runs,standings,ranks,moderation}.ts` | Explicit enrollment, curated names, run validation, bounded reads, rank maintenance and public moderation. |
| `W/integrity/{googleAuth,verdicts}.ts` | Google service-account authorization and server-side request verification. Keep these separate from player sign-in. |
| `W/web/{privacy,recovery,deletion}.ts` | Public, accessible privacy and account-help pages and an authenticated browser deletion flow. |
| `scripts/cloudflare/{moderate,staging,deploy}.mjs` | Extend existing commands, isolated staging setup and deployment probes. |
| `scripts/cloudflare/{family-review,account-moderation}.mjs` | Extract family reconciliation and account-specific operations from the general moderation CLI. Dry run by default. |
| `wrangler.toml`, `package.json`, `package-lock.json` | Approved bindings and a maintained Worker-compatible Google token-verification dependency. No embedded secrets. |

Keep all database access behind the Worker. Keep 0001–0005 and historical score formats intact. Resolve migration numbering against the integrated tree before implementation.

### Android

| Path | Responsibility and reason |
|---|---|
| `A/session/{StarSlingApplication,SharingSession,GameViewModel}.kt`, `A/StarSlingApp.kt` | Retain app-wide sharing ownership and game lifecycle. Route screens and bind each run to its original identity and scope. |
| `A/session/{PlayerSession,AccountSession,SyncCoordinator}.kt` | Extract active-player authorization, account transitions and synchronization ordering from `SharingSession`. |
| `A/sharing/{BoardStore,BoardApi,BoardScreen}.kt` | Amend membership, provisional family access, owner actions and invitation copy. |
| `A/sharing/{PlayerGrantApi,PlayerGrantStore,PlayerLinkScreen}.kt` | Per-player permissions and owner-phone approval. Board membership stays distinct. |
| `A/players/{PlayerProfile,ProfileStore}.kt` | Immutable profile IDs and persistent local-to-private-to-account mappings. |
| `A/players/{NameScreen,SharedNamePolicy,PicturePicker,PictureStore,PictureRepository,LevelScreen}.kt` | Authorize explicit player selection, edits and level access. Keep existing picture IDs and local naming. |
| `A/scores/{ScoreApi,ScoreRepository,ScoreSchema,ScoreStore,BoardNames,LeaderboardScreen}.kt` | Preserve complete private snapshots and historical upgrades. Add scoped profile references and separate access failures from moderation removals. |
| `A/scores/{WorkerTransport,Best,PendingRunStore}.kt` | Extract HTTP from `ScoreApi.kt`, best/rank rules from storage, and ordered run persistence into dedicated modules. |
| `A/accounts/{AccountApi,CredentialStore,RecoveryKey,AccountScreen,RecoveryScreen,DeviceScreen,DeleteAccountScreen}.kt` | Account client, protected local credentials and dedicated account/recovery screens. |
| `A/safety/{Eligibility,ConsentApi,AgeScreen,ParentScreen}.kt` | Local eligibility decision, consent evidence and parent-facing controls. |
| `A/world/{WorldApi,WorldStore,WorldRepository,WordBuilder,WorldScreen,WorldJoinScreen}.kt` | Independent worldwide cache, submissions, identity choices and standings. Never feed partial World pages into the private repository. |
| `A/results/ResultScreen.kt`, `A/play/PlayScreen.kt` | Display the active scope, personal save status, World eligibility and replay restrictions. |
| `A/settings/{SettingsScreen,SharingControls}.kt` | Account and recovery entry points, privacy, parent controls and distribution-specific update hook. |
| `src/android/app/src/main/AndroidManifest.xml`, `src/android/app/src/direct/AndroidManifest.xml`, `src/android/app/src/direct/res/xml/update_paths.xml` | Move the installer permission, provider and paths into direct distribution only. Keep backup disabled. |
| `src/android/app/src/direct/kotlin/com/dirtyredz/starsling/settings/{ReleaseUpdater,PackageInspector,UpdateInstaller,DistributionUpdates}.kt` | Move the three existing updater files and extract their UI for direct builds. |
| `src/android/app/src/{direct,play}/kotlin/com/dirtyredz/starsling/accounts/GoogleSignIn.kt` and `.../integrity/PlayIntegrity.kt` | Distribution-specific capabilities. Direct builds use the recovery-key path and do not initialize Play-only services. |
| `src/android/app/src/play/kotlin/com/dirtyredz/starsling/settings/DistributionUpdates.kt` | Play implementation with no installer or GitHub-update behavior. |
| `src/android/{build.gradle.kts,gradle/libs.versions.toml}`, `src/android/app/{build.gradle.kts,version.properties}`, `anu.commands.json` | Add release-derived Play and isolated connected-test builds, dependency versions, remote verification and the next available app version. |
| `scripts/android/measurement.mjs` | Extend the existing staging device measurement workflow with account and identity scenarios. |

Use the existing package boundaries. `board/` continues to own FCC launch behavior exclusively. Keep files below approximately 800 lines. Do not introduce a general authentication framework for two credential types.

### Existing patterns and branch reconciliation

- Main `60e53d2` contains v0.1.9, schema 6, automatic device registration and name-keyed synchronization. `DeviceScores` retries registration after a 401. That behavior cannot recover a player.
- S2b `4cd20c6` and S2d `cb821ba` share the Worker and migration implementation. S2d contains the integrated Android sharing and synthetic-staging work. Use it as the integration source and reconcile with main. Both trees claim version code 10, while S2d lacks main's latest music and separate audio settings. Preserve main's audio and age the release forward.
- The private-board chosen scope supersedes its older draft. The implementation already has schema 7, `SharingSession`, `BoardStore` and `BoardApi`. `WorkerTransport` is still inside `ScoreApi.kt`. The Play artifact is absent.
- No sibling project surveyed implements Google user sign-in or Google-backed player recovery. Adapt the parent-issued, expiring, single-use device capability and revocation pattern from `family-command-center/functions/_lib/kid-access/enrollment.ts`. Its `functions/_lib/integrations/fcm/oauth.ts` provides a useful server-token caching pattern for Integrity. Neither authenticates a Google player.
- The FCC broker already pins the exact S2b 0006 migration and exposes board-0 membership inspection. Its current live operations do not cover the new approval, picture inventory, account moderation or configuration needs. Coordinate those changes with the FCC lead. Never edit that repository from this task.

## Sequence

### A0 — Settle product and privacy boundaries — essential

Record the owner decisions below, commission the policy review and approve the new phone flows before implementing them. `dk-a46cb855` explicitly requires a design choice before building.

Specify four distinct concepts throughout the API and UI.

| Concept | Authority | What it permits |
|---|---|---|
| Installation | Existing device bearer | Device membership and approved private-player grants. |
| Player | Immutable random player ID | One person's profile, picture and progress. Names remain labels. |
| Account | Random account ID with one or more verified credentials | Recovery and management of owned profiles and authorized installations. |
| World participation | Explicit enrollment for one eligible profile | A separate generated alias and independently verified public competitive score. |

An account may manage several profiles to support a parent's phone. An installation may play several authorized profiles. Limit each profile to one controlling account at a time. Keep one active private board per installation.

A local player may remain local indefinitely. A private board may retain shared family history without an account. Only an account promises personal cross-device recovery. Explain that distinction before joining or saving.

### A1 — Establish the family and player boundary — essential

Integrate the S2 Worker and migration into a staging candidate without enabling its external sharing switch.

0006 currently seeds **every non-revoked device** into board 0. Open registration means that population cannot be assumed to consist of family devices. Existing score and picture tables contain no reliable installation-to-player relationship.

1. Add a reversible closed-maintenance state around legacy registration, reads, mutations and expiry. Drain requests before the live admission review.
2. Have the owner identify trusted family installations, including Lorelei's existing installation, the wall board and the owner phone. Resolve ambiguous entries explicitly.
3. Apply the exact pinned 0006 followed by 0007 under closure. Reconcile membership against the approved list before reopening anything.
4. Create immutable player mappings from the union of board-0 `shot_scores` and `player_pictures` keys. Preserve spelling, canonical key, exact best, selected picture and picture-only entries. Retain existing storage so historical totals remain intact.
5. Establish explicit grants for each confirmed installation/player pair. Every board 0 member device has equal board powers (row 12). Give the wall board the approved household roster without account-management privileges.
6. Keep unresolved players intact and unclaimed. Do not assign ownership from a remembered name, recent row, cached standings, shared spelling or possession of an invitation.

The current installation token proves possession of an installation. It provides no historical proof about which human used a particular name. **Owner confirmation is indispensable for Lorelei's current link.**

Preserve historic API reads and timing projections for authorized family installations during a bounded upgrade window. Restrict legacy score and picture writes to preapproved mappings. Refuse creation of new shared identities through old endpoints after cutover. Require the new client for new links and registrations into private play.

Tradeoff: upgraded identity protection restricts some old-client actions. Leaving unrestricted legacy writes would defeat the new ownership boundary.

### A2 — Preserve guest play and move Android to scoped identity — essential

Integrate the S2d Android changes into main without regressing v0.1.9.

- Replace automatic registration in the main synchronization path with the S2 explicit sharing entry. A clean guest produces no Worker, Google authentication or Integrity requests on launch, play, foreground, results or local standings.
- Retain `scores.db` for verified legacy family installations, `local.db` for their local play and separate `board-<id>.db` files where S2 uses them. Preserve provisional-token handling.
- Upgrade schema 7 to the next schema with immutable profile references, grants, migration state and pending-run storage. Exercise fresh installs and every supported earlier schema.
- Preserve locally earned maxima, durations, starting levels, recent order, remembered names, valid pending pictures and local scores above 9,999. Never revive retired v0.1.0 totals.
- Separate locally owned progress from downloaded standings. A remote row or missing row cannot create, transfer or destroy account ownership.
- Bind picture edits, retries and completed runs to the originating profile, membership and session generation. Close the old scope before changing players or accounts. Save a completed turn transactionally before showing Results.
- Keep the FCC three-minute idle exit, immediate return behavior and incomplete-run discard. No Google account screens, account credentials or owner approvals on the wall board.

Retain event-driven synchronization. No background polling or dependency on network availability to finish a guest turn.

### A3 — Resolve `dk-a46cb855`: refuse existing names — essential

Settled (decision 2, owner 2026-12-25): only a device that is not on the board is refused an existing name. A joined member device plays any name; the grant rules below apply to non-members only.

- An invitation gives board membership only. Keep S2's eight-character, hashed, single-use, 15-minute invitations and 32-player cap.
- Creating a genuinely new private player gives the creating installation an initial grant. Resolve concurrent same-name creation atomically.
- Enforce grants on the server inside score and picture mutations, including picture-only players and legacy routes. Invalidate grants when membership ends, authority changes or a player is removed.
- Enforce the same check on every client path: typed submission, keyboard Done, recent selection, Edit, picture selection, standings “Play as”, level selection, replay and retry.

A joining device may see an existing player's standing. It cannot become that player by tapping it.

### A4 — Finish private-board safety and conduct family cutover — essential

Retain S2's typed-name policy, terms, report, hide/unhide, owner removal, membership and sharing-off behavior. Update the terms and UI that currently promise anyone on the board can play any name.

- Reject unsuitable new names before storage or display. Never log rejected input. Apply the approved stronger rules to publication and review existing exceptions without deleting historical family data.
- Provide server-enforced reporting and blocking where applicable. Retain local hiding as immediate relief. Moderation must cover picture-only names, pending changes and already cached profiles.
- Separate authorization failure from permanent removal. S2's 410 removal currently discards a local key. Losing a grant must preserve an independently owned local save and block further publication.
- Warn about outstanding saves before leaving, switching or deleting. An online leave revokes membership and clears the appropriate private cache. A sharing-off action immediately stops requests.
- Replace the current arithmetic grown-up check wherever stronger adult verification is required. It can remain an accidental-tap safeguard where approved.

**Release gate for amended S2:** independently rehearse migration and rollback, confirm owner-approved mapping, verify the actual authorized family inventory through the approved operational procedure, then deploy the bounded Worker before distributing the compatible family APK. Keep new external board admission off until A5 and A11 clear it.

The private-board supervisor ruling permits synthetic staging inventories only. Never export or copy production data to staging. Reconcile real family evidence privately at an authorized cutover. If the real inventory cannot be checked, family acceptance remains outstanding.

Rollback means close sharing, retain accepted mappings and data, restore the last compatible restricted Worker and reconcile pending installations. Never reopen the unrestricted main Worker over migrated data.

### A5 — Establish age, consent and privacy controls — essential

Before any new online collection, present a neutral, local age screen with no suggested answer, prefilled age or incentive to select an older group. Keep local play available when skipped. Store the minimum eligibility result needed. Do not transmit a birth date simply to select an experience.

| Situation | Default |
|---|---|
| Guest, unknown age or declined screen | Local gameplay and local scores. No automatic online SDK initialization. |
| Eligible older player | Optional account protection and separate private/World opt-ins. |
| Device identified as under 13 | Local play and private family boards. Never World, even when signed in. |
| Adult's device with a child's name added | Device status unchanged; player names carry no age classification. |

Treat the product as including children. Do not use a 13+ declaration to sidestep review.

- Google's [Families requirements](https://support.google.com/googleplay/android-developer/answer/9893335) restrict unapproved SDKs and require adult management and safety measures for social features. Review actual SDK startup, identifiers, requests and transitive dependencies. Treat typed private names as social content and apply [UGC moderation requirements](https://support.google.com/googleplay/android-developer/answer/9876937).
- Under the amended [COPPA definitions](https://www.law.cornell.edu/cfr/text/16/312.2) and [parental-consent provisions](https://www.law.cornell.edu/cfr/text/16/312.5), persistent identifiers, account-linked information and public disclosure require separate assessment. The internal-operations exception is too narrow to assume coverage for this entire account and World design.
- Obtain reviewed verifiable parental consent when required, with separate disclosure permission where applicable. Record policy version, allowed purposes, method, date, expiry or withdrawal and responsible account. Support review, correction, deletion and withdrawal. A Google login or family-board approval alone does not establish parental consent.
- Document a proportional [information-security program](https://www.law.cornell.edu/cfr/text/16/312.8), responsible person, vendor review, incident handling and [retention schedule](https://www.law.cornell.edu/cfr/text/16/312.10).
- Review regional requirements before availability. [GDPR Article 8](https://eur-lex.europa.eu/eli/reg/2016/679/oj/eng) allows national consent thresholds from 13 to 16 where consent is the relevant basis. Apply the UK [high-privacy defaults](https://ico.org.uk/for-organisations/uk-gdpr-guidance-and-resources/designing-products-that-protect-privacy/childrens-code-design-guidance/protect-children-s-privacy-by-default/) and review applicable age-assurance laws by release territory.

The research has not established supervised Google sign-in compatibility, child eligibility for Integrity, the exact classification of this leaderboard as a social feature, or the adequacy of a particular parental-verification service. Keep those items open in the release review. Do not infer approval from the presence of an SDK in a Google catalogue.

### A6 — Add password-free accounts and protected saves — essential

Implement account endpoints under a separate `/v3` boundary. Retain installation authentication for private membership. A device bearer alone cannot manage accounts or publish to World.

1. Create an opaque account ID and credential bindings only after explicit enrollment. Let the user choose Google or a recovery-key account.
2. For Google, use Credential Manager's deliberate sign-in action, a server-generated single-use nonce and the configured server client ID. Verify signature, issuer, audience, expiry and nonce server-side. Use the stable provider subject as the credential key. Never use the email address, display name or Google profile photo as player identity. Follow [Credential Manager implementation guidance](https://developer.android.com/identity/sign-in/credential-manager-siwg-implementation) and [Google's token verification guidance](https://developers.google.com/identity/gsi/web/guides/verify-google-id-token).
3. Generate a high-entropy, human-transcribable recovery key with a checksum and printable representation. Store only a protected verifier server-side. Require confirmation that the key was saved before presenting a key-only account as recoverable. Offer a backup key to Google-linked users.
4. Issue revocable, scoped access and rotating refresh credentials. Protect stored credentials with Android Keystore-backed storage, exclude them from backup, redact logs and require fresh authentication for destructive actions, credential changes and ownership transfer.
5. Create or claim a specific profile. Preview the selected local player and cloud state before linking. For historical private players, require the approved player grant and explicit owner-confirmed account claim. Prevent duplicate claims and silent merges.
6. Preserve the higher compatible personal best, derive its level unlock from that best and show picture conflicts for explicit resolution. Keep the original family history and its private-board mapping. Do not upload unrelated recents or the whole household.
7. Synchronize personal progress separately from private and worldwide standings. Use idempotent writes, monotonic maxima, revision-aware picture writes and a visible last successful save time.

Recovery restores the last acknowledged personal score, chosen picture, eligible unlocks and participation state. Device-only history and unsent work on a destroyed device cannot be reconstructed.

### A7 — Ship the recovery section and deletion paths — essential

Provide **Settings → Account & recovery** on phones, with a signed-out recovery entry that remains reachable on a fresh installation.

| Situation | Required behavior |
|---|---|
| New phone or reinstall | Choose the same Google account or enter the recovery key. Restore all players on the account, with their scores and progress; show each with last sync and picture. |
| Lost or stolen phone | Recover from another device, inspect linked installations and revoke the lost one. Offer sign-out everywhere and recovery-key rotation. |
| Wrong Google account | Show that no existing save was found for that credential. Offer switching accounts before creating anything. Never replace local progress silently. |
| Child's name on a parent's account | It is one of the account's players. Age rules follow the device in use, not the name. |
| Google access lost or revoked | Use the previously saved recovery key or an authenticated surviving account-management session. Follow Google's own recovery process for the Google account. Star Sling cannot reset it. |
| No remaining credential | Explain the limit and provide a reviewed support route. Do not restore account ownership from a name, score, screenshot or board invitation. Another member may restore board access with a join code (rows 12 and 14). |
| Local-only player | Clearly explain what is still on this device and what was never backed up. |
| Delete account | Explain affected profiles, worldwide entries, devices and permanent consequences before fresh authentication and confirmation. |

Provide distinct actions for **Sign out**, **Leave board**, **Hide my worldwide entry**, **Delete player** and **Delete account**.

Implement both in-app deletion and a public, mobile-friendly `/delete-account` page on the existing Worker origin. The browser flow must work without reinstalling the game, support both credential routes, identify Star Sling, explain retention, allow an authenticated request and provide confirmation or status. Protect browser sessions and sensitive submissions appropriately. Include the URL in Play Console as required by [Google's account deletion policy](https://support.google.com/googleplay/android-developer/answer/13327111).

On deletion, immediately revoke sessions, credentials and grants, remove public visibility and prevent stale uploads from restoring deleted entries. Process associated profile, score, picture, moderation and consent data under the reviewed erasure policy. Preserve unrelated household members. The board continues for its other members with equal powers (rows 11–13). The deleted player's entries leave the board (row 15). Distinguish intentionally retained local-only saves from synchronized caches.

Proposed operational target is removal from active systems within 30 days, with immediate access revocation and public suppression. Declare precise backup expiry and justified security or legal exceptions before launch. Do not retain raw deleted names indefinitely as tombstones.

### A8 — Add the worldwide board and word-builder — essential

Create a separately joined **World** surface alongside Device and Family standings.

- World is available to eligible account profiles after explicit consent to public display. Account creation and private-board membership never enroll a player automatically.
- Use one World entry per profile and one active generated alias. Display approved picture, generated alias, accepted best and rank only.
- Build names from reviewed themed word-bank IDs, with reroll, preview and earned word unlocks. Validate every choice and entitlement on the Worker. Review combinations in supported languages. Add a short generated discriminator where needed.
- Never publish a typed name, real name, Google name, account identifier, household affiliation, email, location or device information.
- Show the leading standings and the current player's own position, including ties. Preserve the game's existing tied-rank convention. Use a stable internal ordering for ties.
- Permit withdrawal, alias reset, report and block. Provide operator removal and suspension. Keep chat, user-entered biographies, external links and uploaded pictures out of scope.
- Make the World score visibly distinct from personal and family progress. Only newly eligible, verified World runs contribute to worldwide rank.

The last rule preserves historical scores without granting unverified historical totals a competitive advantage.

### A9 — Validate competitive runs and starting levels — essential

Extract existing timing rules, then add a separate competitive submission contract with immutable profile ID, rule version, server-issued run ID, approved start level, score, active duration and verification state.

- The Worker determines the highest start from the profile's **accepted competitive best**, using the existing game rule `max(1, floor(best / 30))`. A best of 59 permits level 1, 60 permits level 2, and 9,999 permits level 333. The legacy timing-6 parser's allowance of 334 is insufficient for authorization.
- Issue a short-lived, single-use run authorization before a ranked attempt. Bind it to profile, starting level, rule version and session. Preserve normal offline gameplay. Indicate when a turn can contribute only to personal progress.
- Continue the carried-total rule, 30 points per cleared stack, 9,999 shared ceiling and minimum 2,500 ms per actually completed stack. Validate against server elapsed time as an additional plausibility check.
- Persist completed competitive attempts in an ordered queue before synchronization. Preserve dependencies where an earlier accepted score unlocks a later starting level. Retry idempotently and avoid replacing required intermediate attempts with a single higher maximum.
- Reject replayed or altered run identities, revoked sessions, invalid starts and incompatible rules. Distinguish retryable connectivity failures from competitive rejection. A rejected World submission cannot erase a legitimate local turn.
- Record server acceptance and update competitive progress, ranking counts and run receipt atomically.
- Retain a review path for anomalous improvements and top positions. Timing and attestation reduce abuse but cannot prove that every shot was played honestly.

Keep legacy private scoring compatible with its published versions. Do not automatically convert family totals, restored cloud maxima or imported local runs into World unlock authority.

### A10 — Add Play Integrity with an explicit capacity policy — essential

Use standard Integrity requests for selected competitive actions. Apply only after eligibility and SDK review.

- Prepare the provider after deliberate online participation. Use a request digest covering the relevant run authorization and submitted content. Verify the returned request details, freshness, package, approved signing certificate, build version, application recognition and device verdict on the server. Review licensing separately from account authentication.
- Follow Google's [standard request binding guidance](https://developer.android.com/google/play/integrity/standard) and [verdict definitions](https://developer.android.com/google/play/integrity/verdicts). Never treat an Integrity result as age evidence or unique player identity.
- Start with observation in a closed Play test. Require verification for proposed leading entries and high-risk improvements before their publication. Use a bounded sample of ordinary submissions. Keep pending verification distinct from rejection.
- Require a reviewed alternative abuse-control path for users or distributions that cannot use Integrity. Preserve equivalent account features and gameplay. If a fair, compliant competitive path cannot be established for a cohort, resolve that release boundary before advertising worldwide availability.
- Do not block guest play, account recovery or deletion on an Integrity verdict.

Google's [current quota documentation](https://developer.android.com/google/play/integrity/setup) gives 10,000 daily classic requests/standard preparations and a separate 10,000 daily server decryptions per associated Cloud project. Monitor both counters. Request increases before sustained demand, allowing at least a week for processing.

At the research scenario of 20,000 daily players and ten turns each, checking every turn would demand 200,000 decryptions daily. Even one provider preparation per daily player could exceed the default. Begin with a measured pilot, reserve capacity for high-risk submissions and stop automatic enrollment expansion before exhaustion. Do not assume unlimited or free capacity.

### A11 — Bound worldwide cost and finish Play distribution — essential

**Ranking and traffic**

- Index active World scores by descending score and stable player ID. Serve a bounded leading page, initially 100 entries, with keyset pagination.
- Maintain score frequencies and grouped counts over the finite 0–9,999 score range. Compute tied rank as one plus the number of players with a higher score. Use groups of 100 and at most one partial group for a bounded exact lookup. Maintain counts on improvement, removal, reinstatement and deletion.
- Cache the public leading page for 30–60 seconds. Keep authenticated personal state, private boards, credentials and deletion routes out of shared caches. Purge or suppress withdrawn entries promptly.
- Keep a reconciliation job for rank counts outside the request path. Inspect query plans and D1 rows read and written. Never compute each player's rank by scanning the full standings.
- Replace the existing registration-wide `count(*) < 10000` ceiling with reviewed capacity limits and abuse controls before broad availability. Avoid updating device activity and multiple D1 rate-counter rows on every cacheable leaderboard read. Use approved rate-limit bindings, bounded activity updates and short-lived keyed IP digests.
- Preserve the Worker API as the database boundary. D1 remains the initial store. Reassess throughput and contention from measured usage before introducing further infrastructure.

**Planning cost, excluding verification services, support and unmeasured account traffic**

| Assumed audience | Modeled requests | Monthly estimate |
|---|---:|---:|
| 1,000 monthly players, 20% daily, ten turns, two calls per turn | 4,000/day | Potentially within Free allowances |
| 100,000 monthly players, same assumptions | 400,000/day | About $6.20 at 5 CPU-ms per call, before additional writes, storage and account traffic |

The model uses [Workers Standard pricing](https://developers.cloudflare.com/workers/platform/pricing/) and [D1 pricing](https://developers.cloudflare.com/d1/platform/pricing/). The latter includes 25 billion monthly reads and 50 million monthly writes on Paid. The research's four writes per score would yield 24 million monthly writes at the larger scale. New sessions, receipts, counters and indexes can materially change that figure. A 100,000-row rank scan repeated six million times would alone produce roughly 600 billion reads and approximately $575 in excess read charges.

Budget Workers Paid before broad promotion. Require measured pilot usage, billing alerts, quota alerts and independent switches for private admission, account enrollment and World publication.

**Play distribution**

- Create a release-derived `play` build type, preserving existing `debug`, `staging` and `release` task names and the direct publisher's APK paths.
- Exclude installer permission, updater provider, update paths, GitHub updater classes and update UI from Play. Retain the direct phone updater and manual board update arrangements.
- Provision distinct approved OAuth client configurations and signing-certificate associations for testing and Play App Signing. Keep Google service-account credentials and signing material outside the app and repository.
- Verify fixture builds remain offline. Provide a connected, isolated test configuration for actual Google and Integrity checks. A sideloaded debug APK cannot establish Play licensing behavior.
- Complete target-audience, privacy-policy, SDK, account-deletion and [Data safety](https://support.google.com/googleplay/android-developer/answer/10787469) declarations from observed traffic, including nicknames, account identifiers, installation identifiers, gameplay activity and relevant provider collection.

### A12 — Controlled rollout — essential

Release in independently reversible stages.

1. Amended family-only private boards with confirmed links and no outside admission.
2. Privacy-reviewed account protection and recovery on an approved closed test.
3. External invitation-only boards after safety and moderation readiness.
4. World opt-in on a limited Play test, with verification observation, abuse review and capacity measurement.
5. Broader rollout only after deletion, recovery, policy, competitive verification and cost acceptance.

Keep recovery and deletion available during admission or competition shutdowns. Never distribute a client that assumes a newer server contract before its compatible Worker has passed deployment probes.

### A13 — Additional convenience — optional

Add QR-based private linking, translated expanded word banks, easier authenticated transfer between surviving phones and additional leaderboard browsing once the essential flows operate reliably. Defer multiple simultaneous private boards, social discovery and automatic credential restoration.

## Tests

| Location | Required coverage |
|---|---|
| `tests/worker/fixture.ts`, `contract.test.ts`, `boards.test.ts` | Extend migration enumeration and legacy contracts. Preserve strict timing field counts, pre-totals score projection, no-store responses and S2 membership/terms behavior. Test all legacy score and picture authorization paths. |
| `tests/worker/player-grants.test.ts`, `family-migration.test.ts` | Same-name collisions, simultaneous creation, picture-only mappings, repeat migrations, ambiguous players, revoked devices, single-use approvals, wall grants and the registration race around 0006. |
| `tests/worker/accounts.test.ts`, `recovery.test.ts`, `consent.test.ts` | Provider verification failures, nonce reuse, credential collisions, key rotation, session expiry, device revocation, sibling isolation, parent authority and withdrawal. |
| `tests/worker/deletion.test.ts`, `web.test.ts` | In-app and browser requests, fresh authentication, duplicate requests, cache removal, protection of unrelated household members and stale-client resurrection prevention. |
| `tests/worker/world.test.ts`, `world-runs.test.ts`, `world-ranks.test.ts`, `integrity.test.ts` | Word-bank enforcement, opt-in, visibility, start boundaries, carried totals, ordered receipts, retry after acknowledgement loss, concurrent improvements, tied rankings, counter reconciliation, verdict handling and quota exhaustion. |
| `tests/cloudflare/{staging,family-review,moderation}.test.mjs` | Closed-by-default deployment, dry runs, approved operations, staging isolation, redaction and cutover refusal on mismatched inventory. |
| `T/scores/{ScoreSchema,ScoreStore,ScoreRepository,PendingRunStore}Test.kt` | Migrations from schemas 1–7, picture-only profiles, pending metadata, local-only scores, account isolation, incomplete snapshots and scope changes during writes. |
| `T/sharing/{Board,PlayerGrant}Test.kt`, `T/players/{PlayerName,SharedNamePolicy,PlayerPicture,ProfileStore}Test.kt` | Explicit authorization for every picker, edit and replay route. Verify existing family spelling and pictures survive. |
| `T/session/{PlayerSession,AccountSession,SyncCoordinator}Test.kt` | Account switch during gameplay, sign-out during refresh, rotation, stale responses, authorization loss and concurrent phone/FCC sessions. |
| `T/accounts/{RecoveryKey,AccountRecovery,AccountDeletion}Test.kt`, `T/safety/EligibilityTest.kt` | Reinstall, wrong credential, lost phone, child profiles, unknown age, no automatic SDK activity and permanent deletion behavior. |
| `T/world/{WordBuilder,WorldRepository,WorldRanking}Test.kt` | Curated choices, stable ties, cached pages, offline status and independent personal/competitive bests. |
| `T/game/RunEngineTest.kt`, `T/board/BoardSessionTest.kt`, `T/settings/SoundSettingTest.kt` | Preserve existing scoring, idle exit and v0.1.9 sound/music behavior. |
| `src/android/app/src/testDebug/kotlin/com/dirtyredz/starsling/settings/ReleaseUpdaterTest.kt`, `tests/android/distribution.test.mjs` | Move direct updater coverage alongside its implementation. Inspect actual Play and direct manifests, packaged classes, origins and permissions. |

Use deterministic test doubles for failure contracts and timing boundaries. They cannot establish real Google authentication, actual parental consent, Play Integrity eligibility, family preservation or owner-visible acceptance.

## Verification

**No local Gradle.** Run the documented Windows root gate in order with Node 22.22.1 and a populated cache.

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

The repository's plain `npm run deploy` is a dry run. Do not add `--live`. Use the approved FCC broker for any separately authorized live migration and deployment. Skippy approves deployments and signing.

Through `anu_sync` and `anu_run` on ANU with JDK 21 and SDK 36, run:

- Existing `fastCheck` and `androidDebug` fixture definitions.
- Integrated S2 `androidStaging` for the isolated staging APK and lint.
- Add `androidPlayCheck` for Play Kotlin compilation, lint, unit tests and the unsigned Play bundle. Verify the resulting artifact and merged manifest.
- Build the direct release through the established release origin and signing-provenance workflow. Confirm `assembleRelease` and its existing artifact paths remain intact.

Use `docs/plans/star-sling-s2-device-validation.md` and the integrated `scripts/android/measurement.mjs` for ANU device checks, updated through v0.1.9. Use genuine Play-installed test artifacts for provider and Integrity checks. Confirm the release signer and OAuth configuration in the authorized test environment.

Exercise the guest, family, account, recovery, deletion and World flows on a phone and the approved family subset on a landscape wall board. Include process restart, rotation, interrupted connectivity, a fresh installation and an in-place upgrade. Verify that signed-out and child-restricted experiences make no unintended provider calls.

The existing `docs/plans/star-sling-s2-staging-compare.md` is **INCONCLUSIVE** overall and demonstrates the previous shared-name behavior. Its HTTP results do not establish these new device acceptance criteria.

## Validation

Independent `validator` agent under `agents/validator.md`. The orchestrator records pre-change evidence before each applicable developer dispatch. Use the same approved conditions for both SHAs. No producer-generated scores, fabricated provider identities or copied production database. Actual completed turns and independently observed client/server results are required. Missing access or environments yield **INCONCLUSIVE**.

### Guest experience

- Claim: A fresh player can play and retain progress without account setup or online collection.
- Metric: Account prompts, scoring requests, authentication/Integrity requests and lost completed scores.
- Method: On a clean ANU phone environment, observe traffic from cold launch through player creation, picture choice, a completed turn, local standings, foreground return and restart. Repeat offline and with sharing disabled. Check the actual saved result.
- Runs: 1 per SHA for each deterministic condition.
- Target: Zero account prompts, zero online-service requests and zero lost completed scores.
- Baseline: pending

### Family preservation and private-player authorization

- Claim: Existing authorized family players retain their history and new installations cannot assume an existing player by name.
- Metric: Missing or changed maxima, picture mismatches, lost approved links, unauthorized player operations and duplicated mappings.
- Method: Rehearse using the approved isolated staging procedure with real completed client turns and selected pictures. Separately have the owner confirm the actual family inventory, Lorelei's current installation and wall-board roster through the authorized cutover procedure. On another installation try typing, recent selection, standings selection, editing, replay and pending synchronization before and after approval. Repeat migration reconciliation.
- Runs: 1 per SHA.
- Target: Zero lost or altered historical values, zero lost approved links, zero unauthorized operations and zero duplicate mappings. Actual family acceptance remains pending without owner-confirmed evidence.
- Baseline: pending

### Private joining

- Claim: A friend can reach an existing private board before the next turn.
- Metric: Seconds from tapping Join to the first rendered shared standings.
- Method: Use two isolated phones, an occupied board with earned scores and a fresh owner-issued invitation per run. Include the adult action, terms, code entry and standings render. Measure player approval separately.
- Runs: 3 per SHA.
- Target: Median at most 30 seconds. No existing player becomes playable merely by joining.
- Baseline: pending

### Account recovery

- Claim: An already protected player can recover their synchronized progress on another phone.
- Metric: Seconds to restored playable profile, incorrect scores, picture mismatches, incorrect unlocks and unauthorized sessions.
- Method: Use authorized test accounts, actual Google and recovery-key enrollment, completed turns and distinct selected pictures. Confirm a successful save, then restore on a clean phone and after reinstall. Repeat with sibling profiles, a deliberately wrong login, lost-device revocation and outstanding offline work.
- Runs: 3 per SHA for restore time per credential route, 1 per SHA for deterministic failure cases.
- Target: Median at most 60 seconds under normal connectivity, excluding external parental-verification waiting time. Zero incorrect synchronized values, sibling disclosures or accepted revoked-session writes.
- Baseline: pending

### Worldwide standings and competitive integrity

- Claim: World displays only opted-in generated identities and accepted competitive progress.
- Metric: Private identifiers exposed, incorrect ranks, incorrectly accepted starts, replayed receipts, lost legitimate eligible runs and D1 rows read per rank lookup.
- Method: On approved Play-installed test devices, earn real scores using distinct profiles, join World, check ties and placement from another device, exercise level selection, transfer and withdrawal. Inspect real request decisions for out-of-scope starts and repeated receipts. Compare indexed query plans and D1 read metadata against the real pilot population.
- Runs: 1 per SHA for deterministic decisions, 3 per SHA for measured rank reads.
- Target: Zero private identity disclosures or incorrect competitive decisions. Correct tied ranks. No full population scan and a bounded rank-count lookup independent of player population.
- Baseline: pending

### Privacy and deletion

- Claim: Account deletion works without an installed app and prevents deleted data returning through another device.
- Metric: Remaining public entries, usable sessions, restored deleted records, unrelated profile losses and time to suppression.
- Method: Use two independently created protected test profiles with earned results and a linked second installation. Delete one through the app and another through a clean browser without the app. Reconnect stale clients, refresh public/private standings and inspect authorized retention evidence.
- Runs: 1 per SHA per route.
- Target: Immediate revocation, zero visible entries after invalidation, zero resurrection, zero unrelated losses and completed erasure within the published retention deadline.
- Baseline: pending

## Docs

| Document | Update |
|---|---|
| `docs/plans/star-sling-accounts.md` | Record this plan, owner decisions and slice dependencies as the governing account scope. |
| `docs/plans/star-sling-public-release.md`, `docs/plans/star-sling-private-boards.md` | Mark superseded rulings, amended S2 scope, current compatibility window and expanded S3 gate. |
| `CLAUDE.md`, `README.md` | Replace the obsolete account prohibition and universal name-sharing description. Document distribution and verification boundaries. |
| `STRUCTURE.md` | Add account, identity, safety, World, Integrity, web and distribution responsibilities to Layout. |
| `docs/DECISIONS.md` | Record the provider decision, non-Google equivalence, immutable identity, account recovery, owner approval and competitive score provenance. |
| `docs/FEATURES.md` | Explain guest play, private grants, protected saves, World, recovery and deletion in player language. |
| `docs/ARCHITECTURE.md` | Document schema progression, versioned contracts, credential boundaries, offline ordering, ranking counts and session revocation. |
| `docs/GOTCHAS.md` | Record 0006 admission behavior, picture-only players, partial snapshots, stale grants, legacy timing, Integrity quota and release configuration traps. |
| `docs/PRIVACY.md`, `docs/SECURITY.md` | Maintain reviewed public disclosures, consent and retention schedules, vendor responsibilities, security ownership and incident procedures. |
| `docs/FAMILY-MIGRATION.md` | Restricted-operation checklist, owner reconciliation, deployment order, rollback and criteria for retiring legacy writes. No family identifiers or credentials in the document. |
| `docs/plans/star-sling-s2-device-validation.md` | Replace previous automatic same-name acceptance with grant checks and extend coverage through current releases. |
| `docs/mockups/README.md` | Catalogue approved account, recovery and World flows and identify changes to S2 mockups. |

**Phone mockups requiring approval**

Use `docs/mockups/accounts-*.html` and corresponding PNG previews.

1. First launch with immediate local play and optional online entry.
2. Device, Family and World standings navigation.
3. Existing-name refusal.
4. Device management.
5. Account protection and credential choice.
6. Neutral device age screen and sharing permissions.
7. Local-to-account claim preview, picture conflict and successful save state.
8. Account & recovery home, new phone, reinstall, wrong account, key recovery and lost device.
9. Several players on one device and restoring them all.
10. World opt-in, curated word-builder, competitive level picker and ranked/offline Results.
11. Worldwide standings, personal rank, pending verification, report, block and withdrawal.
12. Delete player, leave board, delete account and completed deletion.

Retain the approved S2 visual language where possible. Include landscape previews for changed wall-board entry, player selection, restricted standings and privacy controls. Keep credential and recovery management phone-only.

## Open questions / assumptions

| Owner decision | Recommendation used in this plan |
|---|---|
| **1. Google-exclusive account requirement** (settled) | Google sign-in or an equivalent recovery key. |
| **2. Private player collision** (settled) | A non-member cannot take over a player by typing the name; a joined member device plays any name. |
| **3. Existing family links** | Confirm the owner phone, Lorelei's current installation, authorized household player/device pairs, wall roster and handling of ambiguous or previously shared names before cutover. |
| **4. Child participation** (settled, rows 7–10) | Age applies to the device; under 13 may use family boards, never World. |
| **5. Historical score eligibility** | Preserve and recover all compatible family and personal bests. Start World competition from independently accepted competitive runs. |
| **6. Legacy compatibility** | Approve a bounded upgrade window with restricted legacy writes and eventual retirement of name-only remote operations. |
| **7. Public launch and spending** | Approve a closed Play pilot, paid Worker capacity before promotion, quota increases and an operating budget for verification and moderation. |
| **8. Deletion and retention** | Approve the reviewed retention schedule, the equal-powers board model (rows 11–15), and the proposed 30-day active-system erasure target. |
| **9. Launch territories** | Select initial territories after child-privacy, consent, age-assurance and SDK review. Keep worldwide identity and ranking architecture independent of that rollout decision. |

Assume “work wide” means worldwide and “world eye” means the worldwide leaderboard. Assume preserving scores means recoverable personal progress across devices, with guest saves remaining available locally and private family history surviving the migration.

The repository currently has no reliable historical player-ownership evidence, no implemented Google player authentication and no completed policy determination for the supervised-user flows. Those are real release dependencies. The plan does not claim any build, test, live migration or deployment. Docket's read commands returned `DOCKET_NOT_A_REPO` in this environment, so the referenced item bodies were inspected directly without changing them.