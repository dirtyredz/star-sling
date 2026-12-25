# Star Sling: player pictures and public release

## Owner asks (verbatim)

**Owner ruled 2026-12-24** (Mailbox): see "Owner rulings" under Chosen scope. Picture build is approved.

Source for every row is the owner, 2026-12-24 at 11:14 PM CT, relayed by Skippy. The quotation is split at the individual asks without correcting the wording.

| # | Owner's words (verbatim, with source) | Slice | Real-data acceptance check | Status |
|---|---|---|---|---|
| 1 | “Slingshot, figure out what we would need to change to make thise game fully public on the playstore aside from the technical stuff of getting it on the palystore.” — Skippy relay | S2, S3 | A fresh installation plays without setup, exposes no existing family data and can safely enable sharing. Review its actual permissions, network traffic and deletion behaviour. | kept |
| 2 | “leaderboards,” — Skippy relay | S2 | Two unrelated players earning scores on separate installations have independent identities, bests and ranks. | kept |
| 3 | “security,” — Skippy relay | S2, S3 | A separate registered installation cannot read or change another household's scores. Legitimate completed runs survive the new checks. | kept |
| 4 | “how do devices/players have their own leaderboards with each other” — Skippy relay | S2 | Two households join by invitation, exchange actual earned scores and can leave. The existing family retains every best. | kept |
| 5 | “also we need to have selectable images for theplayers image, right now its random two faces.” — Skippy relay | S1 | Choose each picture on a phone, complete a turn and observe the chosen picture on the phone and board. Change it without improving the score and confirm both agree after refresh. | kept |

## Chosen scope

Written by the lead after `plan-trimmer`. **This section overrides everything below it.** The sections below are Astra's full draft, kept as the reference for deferred work (their slice numbers 1-8 are the draft's). No owner ask is dropped or narrowed.

### S1. Player pictures (first; needs mockup approval)
- Twelve original flat 2D Canvas pictures for all ages, permanent IDs 0-11 once approved: Fox, Orbit, DJ, Shark, Arcade, Hawk, Rocket, Ninja, Prism, Viper, Racer, Storm. This replaces the first mockup set (rejected as too childish, owner 2026-12-24 11:33 PM CT) and the draft's list. A name that has not chosen gets one of the twelve by name hash, and the old faces are removed.
- Picker flow as mocked (owner: layouts and flows are fine): a new name gets the picker before "Let's play"; a recent player has "Edit"; tapping a name still starts at once.
- Server: one additive table `player_pictures(board DEFAULT 0, canonical, picture_id)`, one authenticated `PUT /v2/picture`, last write wins; standings return the picture. Score POSTs do not change (the Worker checks the exact field count; old clients ignore extra response fields).
- Phone: one local table (name, picture, pending), retried in the existing refresh. Fix `onUpgrade` so upgrades from schemas 1-5 all create it. Update every `Animal` call.
- Mockups: branch `work/avatar-mockups` commit 3b94d2b, `docs/mockups/avatar-*.png`.

### S2. Private boards and safe public default
- A device is on at most one board. Join by a short single-use 15-minute code (stored hashed); create, join, leave; player cap per board (32).
- All current devices and rows become the family board; `shot_scores` stays where it is, so no import, no lost score and published clients keep working. Other boards use a new additive table.
- Before that migration, the owner reviews `moderate.mjs devices` and revokes anything that is not family (registration has been open and the repo is public).
- A new install is on no board and makes no server call until someone taps Create or Join. An existing stored token means sharing stays on. Devices on a board are exempt from the 90-day purge.
- New boards use typed names (owner ruling: "Typed on private boards, word-builder worldwide"), as the family board does: a server-side filter that discards rejects, report/hide, a board owner who can remove names, a safety reminder and a parent switch. A later worldwide board uses a word-builder (themed banks, re-roll, unlockable words), never typed names. So S2 also needs: terms accepted before posting, a stronger name filter, in-app report and block, and owner moderation by board. No board is opened to anyone outside the family until S3's check is done.
- Before planning S2, read `docs/research/typed-names-leaderboard.md` (commissioned by Skippy). It recommends, pending the owner's choice: typed names on private join-code boards with a server-side filter, report/hide, a board owner who can remove names and a parent switch; a word-builder for any worldwide board. It finds typed nicknames need no parental consent if personal information is stripped before display, which softens the consent concern in S3.
- Play build variant: no install-packages permission, no updater provider or updater UI. The family's direct builds keep the updater.

### S3. Before opening to strangers
- Privacy page on the Worker (data, retention, contact), linked from phone and board.
- "Delete player" and "Leave and delete"; email contact for a lost device.
- `moderate.mjs`: delete by board and close a board, dry run by default.
- Audience: a game that includes kids; no 13+ declaration.
- Cache the worldwide leaderboard read at the edge (30-60 s), and keep all database access behind the Worker API so the database can be swapped without an app update.
- A check of child-privacy (COPPA) and Play Families duties for the real data flow, including what typed names from children require (they likely count as personal information and may need parental consent). Public sharing stays off until it is done.

### Deferred (in Docket, with the trigger that brings it back)
| Deferred | Bring back when |
|---|---|
| Per-player identity, device grants, link codes, `/v3`, family import and legacy cutover | Board members need protection from each other |
| Server-checked start level, pending-run queue (a modified client can still claim up to 9,999 on its own board) | A faked score shows up, or before any worldwide board |
| Worldwide opt-in board; Play Integrity | Owner wants strangers ranked together |
| Host roles and in-app member removal (report and block are in S2) | Owner moderation is not enough |
| Rate-limit binding, HMAC IP digests, cursors and caching, paid tier | Before broad promotion |
| Invite links and QR; multiple boards per device | Players ask |

### Felt target and cost
- A friend joins your board before your next turn: under 30 seconds, no account.
- Boards are capped, so the unbounded standings read is bounded. Free tier covers a pilot; budget $5/month (Workers Paid) before promotion, since free limits are a hard stop.

### Validation
S1: `Validation: none (new feature with no comparative claim; the approved mockups and the owner's phone and board check cover row 5)`. S2 and S3 use the draft's Joining, Family preservation and Public default blocks, with baselines taken before each slice's build; family preservation means the same rows, maxima and pictures before and after the migration.

### Owner rulings (2026-12-24, recorded Mailbox answer)
| # | Question | Ruling |
|---|---|---|
| 1 | Redrawn picture set | Approved, build it |
| 2 | Private boards | Join code per board; anyone on it can play any name on it |
| 3 | Names on new boards | Typed names (needs report, block, moderation) |
| 4 | Worldwide board | Not scheduled; if built it uses the word-builder. 13+ is not the route. Stays deferred |
| 5 | Audience and privacy check | Treat it as a game that includes kids, no 13+ declaration, privacy check before strangers (Skippy, 2026-12-25, from the name-system answer) |
| 6 | Name system (2026-12-25) | Typed names on private join-code boards (filter, report/hide, board owner can remove names, parent switch); a themed word-builder on any worldwide board. See docs/research/typed-names-leaderboard.md |

## Goal

Release selectable player pictures first, independently of the public-release work. Then make Star Sling available to strangers with anonymous guest play, original generated player names and invitation-only leaderboards, preserving the existing family's scores and shared-device experience.

**Recommended launch scope is slices 1–6.** Keep worldwide competition and Play Integrity separately releasable. A child-directed game with private competition is a substantially smaller operation for one developer.

Diagnosis: none (new features and public-release planning, with no reported regression).

## Placement

Paths below use `A/` for `src/android/app/src/main/kotlin/com/dirtyredz/starsling/` and `T/` for the corresponding `src/android/app/src/test/kotlin/com/dirtyredz/starsling/` package.

### Slice 1 — Pictures

| Path | Responsibility |
|---|---|
| `A/players/PlayerPicture.kt` | Stable picture IDs, accessibility names, validation and legacy fallback. |
| `A/play/PlayerPictureArt.kt` | Extract `Animal` from `Artwork.kt` into the dedicated Canvas renderer for all twelve pictures. |
| `A/play/Artwork.kt` | Retain stars, balloons, palette and the shared facial drawing primitive. Make the primitive reusable where appropriate. |
| `A/players/PicturePicker.kt` | Approved picker layout, selection and confirmation. |
| `A/players/NameScreen.kt` | New-player choice, recent-player badges and an explicit edit action. |
| `A/play/PlayScreen.kt`, `A/results/ResultScreen.kt`, `A/scores/LeaderboardScreen.kt` | Replace all remaining hash-based picture calls, including both podium and ordinary rows. |
| `A/players/PictureStore.kt`, `A/players/PictureRepository.kt` | SQLite picture rows and independent pending edits, revision handling and synchronization. |
| `A/scores/ScoreStore.kt`, `A/scores/ScoreMigrations.kt` | Existing database connection and extracted ordered schema migrations. Picture storage shares the database without participating in score-table rewrites. |
| `A/scores/ScoreApi.kt`, `A/scores/WorkerTransport.kt` | Extract HTTP, authentication and response handling from the existing combined file. Retain the score-facing contracts. |
| `A/players/PictureApi.kt`, `A/scores/ScoreRepository.kt`, `A/session/GameViewModel.kt` | Picture endpoint, coordinated refresh and presentation of the chosen picture. |
| `db/migrations/0005_player_pictures.sql` | Add picture ID and revision to `shot_scores`, plus the legacy standings index. |
| `src/worker/pictures.ts`, `src/worker/scores.ts`, `src/worker/index.ts` | Picture-specific validation and writes, opt-in enriched standings and routing. |

### Slices 2–6 — Public foundation

| Path | Responsibility |
|---|---|
| `A/players/PlayerProfile.kt`, `A/players/GeneratedNames.kt`, `A/players/ProfileStore.kt` | Immutable player identity, curated local display names and local-to-server identity mappings. Keep `PlayerName.kt` for legacy parsing. |
| `A/players/NameScreen.kt`, `A/players/LevelScreen.kt`, `A/play/PlayScreen.kt`, `A/results/ResultScreen.kt`, `A/scores/LeaderboardScreen.kt` | Profile selection, generated labels, scoped standings, personal unlocks and sharing state. |
| `A/scores/Best.kt`, `A/scores/ScoreStore.kt`, `A/scores/ScoreMigrations.kt` | Extract best/rank rules from SQLite. Add profile-keyed personal progress, scoped caches and a pending-run queue. |
| `A/scores/ScoreRepository.kt`, `A/scores/PrivateScoreApi.kt` | Personal and group synchronization, bounded snapshots, authorization failures and separate local and accepted bests. |
| `A/session/GameViewModel.kt`, `A/session/SharingSession.kt`, `A/StarSlingApp.kt` | Extract sharing coordination from gameplay state. Gate every automatic refresh and route the new screens. |
| `A/scores/GroupApi.kt`, `A/scores/GroupStore.kt`, `A/scores/GroupScreen.kt`, `A/scores/InviteScreen.kt` | Membership, invitations, household linking and group management. Keep these outside `board/`, which owns kiosk lifecycle. |
| `A/settings/PrivacyScreen.kt`, `A/settings/SharingControls.kt`, `A/settings/SettingsScreen.kt` | Notice, adult controls, deletion and access from phone and wall board. |
| `A/scores/ReportScreen.kt`, `A/scores/ModerationApi.kt` | Fixed-reason reports, blocks and their server operations. |
| `src/android/app/build.gradle.kts`, `src/android/app/src/main/AndroidManifest.xml`, `src/android/build.gradle.kts`, `anu.commands.json` | Add a Play distribution build type and its checks while retaining existing direct-distribution tasks. |
| `src/android/app/src/direct/AndroidManifest.xml`, `src/android/app/src/direct/res/xml/update_paths.xml`, `src/android/app/src/direct/kotlin/com/dirtyredz/starsling/settings/` | Move installer permission, provider, `ReleaseUpdater.kt`, `PackageInspector.kt`, `UpdateInstaller.kt` and extracted `DistributionUpdates.kt` here. Share this source set between existing debug and release builds. |
| `src/android/app/src/play/kotlin/com/dirtyredz/starsling/settings/DistributionUpdates.kt` | Play-managed update information without APK installation functionality. |
| `src/worker/access.ts`, `src/worker/limits.ts`, `src/worker/maintenance.ts` | Extract rate control and expiry. Authentication returns an authenticated installation ID to authorized route handlers. |
| `src/worker/scoreTiming.ts`, `src/worker/scores.ts` | Extract existing timing rules intact. Keep legacy protocol handling isolated. |
| `src/worker/profiles.ts`, `src/worker/generatedNames.ts`, `src/worker/privateScores.ts` | Server-owned identities, generated display labels, device grants, authorized score writes and reads. |
| `src/worker/groups.ts`, `src/worker/invitations.ts`, `src/worker/standings.ts` | Membership, single-use invitations and bounded, indexed standings. |
| `src/worker/moderation.ts`, `src/worker/deletion.ts`, `src/worker/privacy.ts` | Reports, blocks, erasure and public notice/deletion pages. |
| `src/worker/index.ts`, `wrangler.toml` | Route dispatch, scheduled maintenance, bindings and independently disabled public features. |
| `db/migrations/0006_profiles.sql`, `0007_groups.sql`, `0008_safety.sql`, `0009_family_import.sql` under `db/migrations/` | Ordered, additive schema for identities, membership, safety records and resumable family migration. |
| `scripts/cloudflare/moderate.mjs`, `scripts/cloudflare/family-import.mjs`, `scripts/cloudflare/deploy.mjs`, `knip.json` | Owner operations, dry-run migration reconciliation, deployment probes and script entry points. |

### Optional extensions

| Path | Responsibility |
|---|---|
| `src/worker/globalStandings.ts`, `db/migrations/0010_global.sql`, `A/scores/GlobalLeaderboardScreen.kt` | Explicit worldwide participation, top scores and personal position. |
| `src/worker/integrity.ts`, `A/scores/IntegrityCheck.kt`, `src/android/gradle/libs.versions.toml`, `src/android/app/build.gradle.kts` | Optional Play Integrity integration, confined to the Play distribution. |

Use the existing Android packages and Worker source root. Keep each code file below approximately 800 lines. Test files follow the same responsibility boundaries.

**Deliberate tradeoff.** Two protocol generations coexist during migration. This adds temporary maintenance work but avoids forcing score-history migration into the picture release.

## Sequence

### 1. Selectable player pictures — essential

Ship this first against the existing family leaderboard.

**1a. Establish a permanent picture catalogue.**

The current code chooses deterministically from **three** kinds using the canonical name's hash. The owner's description of seeing two faces is consistent with several people receiving the same kind.

Provide twelve original Canvas characters with distinct silhouettes, including recognizable versions of the existing three.

| ID | Picture | ID | Picture |
|---|---|---|---|
| 0 | Rabbit | 6 | Frog |
| 1 | Cat | 7 | Owl |
| 2 | Bear | 8 | Penguin |
| 3 | Fox | 9 | Koala |
| 4 | Panda | 10 | Lion |
| 5 | Puppy | 11 | Axolotl |

IDs are permanent and independent of catalogue order, name and future player ID. Reuse the game's plum outlines and existing visual language. Use shapes and markings that remain distinguishable at the 36 dp gameplay size.

Until someone chooses a picture, render the previous three-way hash result. Unknown future IDs get a safe fallback without invalidating a leaderboard.

**1b. Persist the choice independently of scores.**

Advance Android SQLite from schema 5 to 6. Add a `player_pictures` table keyed by the existing canonical name, containing picture ID, accepted server revision and pending local edit state.

- A choice survives process death, offline play, a cancelled run and a score of zero.
- Changing a picture requires no better score.
- Preserve remembered names, row order, pending duration, `startLevel` and all previous upgrade paths.
- Refactor `onUpgrade` into sequential migrations. Its current early returns for schemas 3 and 4 would otherwise bypass the new table.
- Leave `shot_bests` recording semantics intact. Its current delete-and-reinsert transaction must never erase picture changes.
- Separate picture-save retry from `GameViewModel.retryStorage()`, which currently assumes a selected player implies a completed run.

**1c. Deploy backwards-compatible synchronization.**

Migration 0005 adds nullable `picture_id` constrained to 0–11, `picture_revision` defaulting to zero and a `(score DESC, canonical ASC)` index.

Keep existing score posts unchanged. Add an authenticated `PUT /v2/picture` accepting the canonicalizable name, picture ID and expected revision. Return the committed picture and revision. Add `pictures=1` to new clients' standings requests to receive those fields.

A picture edit for an existing score updates only the picture. A player without a server row keeps the choice locally until the first real score is acknowledged. Never invent a score to create a picture record.

Use atomic revision checks. A stale edit receives the current choice and revision. Acknowledge matching edits, retain newer local edits made during an upload and surface genuinely conflicting choices for confirmation. Refresh both score and picture state through the existing event-driven sync cycle.

**Published-client compatibility, checked against the five Git tags**

| Client | SQLite | POST timing / exact fields | GET and acknowledgement |
|---|---:|---|---|
| v0.1.1 | 3 | Unversioned / 3 | Maximum 30 |
| v0.1.2 | 3 | 3 / 4 | Maximum 30 |
| v0.1.3 | 3 | 4 / 4 | Maximum 30 |
| v0.1.4 | 4 | 5 / 4 | `totals=1`, maximum 9,999 |
| v0.1.5 | 5 | 6 / 5 | `totals=1`, maximum 9,999 |

All five `WorkerScores.parse` implementations read `name` and `score` and ignore extra response members. All five require names accepted by `PlayerName.parse`. The Worker uses an exact field count on incoming scores. Adding a picture to an existing score POST would break it.

Keep both legacy response projections, ordering, timing vectors, size limits and strict field counts. An old client's score improvement must preserve the chosen picture. Old applications continue drawing their old badges until upgraded.

The existing open registration model means a legacy picture, like a legacy best, cannot establish ownership. Accept this only during the existing-family transition. Do not market this release to strangers.

**1d. Build the approved picker.**

Wait for owner approval of the separate picture mockups. Storage, contracts and art can proceed independently.

Support choosing before first play and editing an existing recent player without losing the current one-tap start. Preserve keyboard Done, Let's play, replay, level selection, rotation and board exit behaviour.

Update all five `Animal` call sites across name entry, gameplay, results and both leaderboard layouts. Provide spoken picture names, selected-state semantics and sufficiently large tap targets.

**Release order:** local and Worker tests, migration 0005, Worker, compatibility checks, approved Android UI, phone and board verification.

Prefer additive migrations throughout. `docs/GOTCHAS.md` requires an exact externally approved file hash for table rebuilds. If tooling refuses any migration, obtain the pin through the owning team. Never edit `family-command-center` or work around its migration guard.

### 2. Make the public application safe by default — essential

Deliver a playable public-distribution candidate with online sharing disabled.

- Add the Play build type using Android's existing [build variant facilities](https://developer.android.com/build/build-variants). Preserve current direct-distribution APK builds and GitHub updater behaviour.
- Remove `REQUEST_INSTALL_PACKAGES`, the updater provider, installer code and GitHub update requests from the Play artifact. Google restricts that permission and self-updating behaviour under its [installation policy](https://support.google.com/googleplay/android-developer/answer/12085295).
- Replace typed public player names with a curated, original adjective-and-animal catalogue. Let players choose between several generated combinations or shuffle. No arbitrary text, uploaded images, contact books, chat or location.
- Make all gameplay available before connecting. Keep the existing family client on its legacy protocol during transition.
- Put the sharing gate ahead of `GameViewModel.load()` refresh, foreground refresh, completion, leaderboard entry and manual refresh. A new public installation makes no scoring-service requests before sharing is enabled.
- Place privacy and sharing controls within reach of board users. Existing Settings is phone-only. Keep updater availability separate from those controls.
- Preserve the FCC launch contract, three-minute idle return and soft-keyboard activity notification. The board-mode intent is presentation state and confers no privileges.

This creates an independently usable offline release and a safe fallback if online approval takes longer.

### 3. Separate players from names and secure the API — essential

Deploy the new service behind a disabled-by-default feature switch. Enable it first for an isolated pilot.

#### Identity

| Model | Benefit | Cost and suitability |
|---|---|---|
| Anonymous installation token with player profiles | No sign-in, supports a shared wall board, works offline | Recovery requires explicit device linking or help. Clearing storage loses unlinked access. **Recommended.** |
| First-party accounts | Recovery, durable ownership across devices | Authentication, parent consent, account security, recovery support and deletion obligations. |
| Play Games Services v2 | Managed public and social boards, player profiles and platform integrations | Google advises primarily child-directed apps against Google-account APIs, including PGS. Mixed-audience use must remain optional. Shared kiosk players also fit poorly. [Google API policy](https://developers.google.com/terms/api-services-user-data-policy) · [PGS leaderboards](https://developer.android.com/games/pgs/leaderboards) |

Introduce `/v3` registrations, profiles and scores. Keep `/v2` isolated.

Use these distinct identities:

- **Installation** — random bearer token stored privately, with its hash on the server.
- **Player** — opaque random server ID, generated display name, picture, revision and personal progress.
- **Device grant** — explicit permission for one installation to play as one player.
- **Group membership** — permission for that player to participate in a particular board.

An installation may have several players. A player may have several authorized installations. Never grant access through a matching name, local remembered row, IP address or board-mode extra.

The server assigns or validates the generated name from its own catalogue. Resolve collisions with a short stable discriminator. Names and pictures can coincide without merging identities. Make them presentation fields throughout Android, including `YOU`, recents, results and unlock calculations.

Advance local SQLite to schema 7 with profile mappings, per-profile progress, picture ownership and a durable pending-run queue. Copy existing picture selections through the mapping when a family player is linked. A generated rename never selects a new picture.

#### Score integrity

The legacy Worker already rejects malformed payloads and impossible durations. Its timing 6 accepts claimed `startLevel` through 334. The existing contract test explicitly demonstrates that a claimed 9,999 can pass at that start level with zero elapsed time. The server has no independent proof of the unlock or the run.

For new authorized scores:

1. Derive the maximum legal start from the player's previously accepted best using the game's existing `max(1, floor(best / 30))` rule.
2. Validate the start, carried total, integer bounds and real elapsed-time floor using the existing timing rules.
3. Accept the maximum atomically against the authorized profile. Carry a unique submission ID to make retries safe.
4. Preserve prerequisite improvements in order when offline. Today's single pending maximum can discard the earlier run required to establish a later starting level.
5. Keep totals above 9,999 local and display why they are absent from shared standings.
6. Keep historic imported family bests eligible for private-family unlocks. Exclude them from any future independently verified worldwide competition.

These checks remove the unearned-start shortcut. A modified client can still fabricate plausible timings and results. Do not claim cheat-proof competition. Preserve moderation and introduce anomaly review for unusually rapid progression.

#### Abuse controls

There is no shared APK key today. Keep it that way. A public repository and APK cannot conceal a common registration secret.

| Current control | Public treatment |
|---|---|
| 120 requests/IP/minute | Add an inexpensive edge burst limit. Avoid penalizing whole schools or households for one device. |
| 5 registrations/IP/minute | Retain a stricter registration limit and add graduated cooldowns and registration monitoring. |
| 40 requests/device/minute | Retain per-installation control, with separate tighter limits on profile creation, invitations and reports. |
| 10,000 device rows | Replace the fixed lifetime-style ceiling with monitored configurable capacity, bounded profile counts and admission control. |
| 90-day inactive-device purge | Retain expiry of unused grants and tokens. Define separate retention for player history, revoked credentials and unclaimed groups. |
| Minute-dependent IP hashes | Replace the current unkeyed hash with a server-secret keyed, time-windowed digest. Never log raw IPs or authorization headers in application logs. |

Move routine burst accounting to the [Workers rate limiting binding](https://developers.cloudflare.com/workers/runtime-apis/bindings/rate-limit/) where available. Its counters are approximate, per Cloudflare location and use 10- or 60-second windows. Preserve transactional D1 limits for scarce operations such as group capacity and invite use. Confirm binding availability and price on the actual account.

Avoid writing `last_seen` on every read. Update it at a bounded interval and index expiry. Add backoff for 429 and transient failures.

A v3 expired token must never silently recreate ownership through the legacy one-registration retry. Offer explicit relinking or a new local guest. Revoked credentials stay denied.

### 4. Invitation-only leaderboards — essential

Release private groups independently of worldwide rankings.

**Recommended user experience**

1. An adult enables sharing and taps **Create board**.
2. The app shows a short invitation code.
3. The friend opens **Join board**, types the code and confirms the preview.
4. Both see the board immediately. The friend's first earned score appears after synchronization.

**Felt target:** “I can get my friend onto our scoreboard before my next turn.” From an already enabled guest profile, joining should take at most 30 seconds, with no account creation, contact access or external app.

| Design choice | Recommendation |
|---|---|
| Membership | One active group per player initially. Several players on the same installation may belong to different groups. |
| Capacity | 32 players per board initially. Configurable and checked against the real existing family before migration. |
| Invitation | Eight unambiguous random characters, one redemption, 15-minute expiry, revocable by the host. |
| Sharing method | Manual code first. An optional HTTPS invitation link or QR can carry the same single-use invitation later. |
| Public discovery | None. No searchable groups or directory of children. |
| Standings | All participating members' accepted personal bests, descending, with equal scores sharing rank. |
| Administrative controls | Host can revoke invitations and remove members. Adults can disable sharing, block, report and leave. |

Use server-side random invitation material with only its digest stored. Rate-limit attempts before expensive lookup. Redeem atomically with the membership change. Give expired, invalid and used codes the same safe failure presentation.

A group invitation grants membership only. It must never authorize playing as an existing member.

**Phone and wall board in one house.** A parent creates the household group on the phone. The board joins with an invitation. The adult then explicitly links each existing player to the board using a separate, short-lived, single-use player-link code from an authorized device. A child can select their picture on either device and see the same player, best, unlocks and picture on both.

Show only locally authorized players in the player picker. Membership alone does not populate it with other people's playable profiles. Make shared-device access clear during linking.

Leaving removes the membership and clears that group's cached rows. Personal progress survives. Removing a member revokes their group access immediately. The last host must transfer administration through an approved grant or close the board. Prevent removed members from recovering access through old invitations.

Use a separate local cache per group. Never pass a bounded or partial list into the existing full-snapshot merge, which currently removes absent remote rows and derives ranks locally.

**Tradeoff.** One group per player prevents simultaneous school, household and friends boards. It avoids a group switcher, accidental cross-group disclosure and multi-board moderation for the initial release. Use a membership join table so the limit can be relaxed later.

### 5. Protect children and provide moderation and deletion — essential

These controls must be operational before allowing the public to enable sharing.

#### Audience and privacy

Assume Star Sling is child-directed, including ages 6–8 and 9–12, subject to the owner's actual audience decision. Provide the same child-safe experience to everyone initially.

The game's art and presentation make a nominal 13+ designation risky. Google requires apps targeting children to follow its [target-audience requirements](https://support.google.com/googleplay/android-developer/answer/9867159) and [Families policies](https://support.google.com/googleplay/android-developer/answer/9893335).

Keep advertising, third-party analytics, hardware identifiers, contacts, location access and social-login SDKs out of scope.

| Data | Purpose | Proposed retention |
|---|---|---|
| Installation-token hash and grants | Authenticate installations | Expire after 90 days of inactivity, with a documented relinking path. |
| Generated player label, picture ID, opaque profile ID and best | Gameplay and authorized competition | While used, until deletion or a disclosed inactivity deadline. Propose 12 months of profile inactivity. |
| Memberships and group roles | Control visibility | Until departure, removal, closure or profile deletion. |
| Invitation digests | Authorize joins | Expire after 15 minutes and purge promptly. |
| Keyed IP-window digests and counters | Abuse prevention | Minute windows, removed by scheduled cleanup within minutes. |
| Run identifiers and minimum validation metadata | Retry protection and abuse review | Bounded retry window, proposed seven days. |
| Reports and enforcement records | Moderation and safety | Proposed 30 days after resolution unless a documented safety reason requires longer. |
| Legacy typed names | Family migration | Restricted migration mapping only, with a defined removal date after reconciliation. |

Publish accessible HTTPS privacy and deletion pages on the existing Worker domain, linked inside both app modes. Include operator contact, collection, purposes, recipients including Cloudflare, safeguards, retention periods, backup handling and parent rights. Inventory actual infrastructure logs and vendor processing separately from D1.

Complete the [Data safety assessment](https://support.google.com/googleplay/android-developer/answer/10787469) against the resulting traffic, including pseudonymous IDs, nicknames where applicable and gameplay information. Document IP handling according to its actual use. Follow Google's [user-data policy](https://support.google.com/googleplay/android-developer/answer/10144311).

#### COPPA release gate

The amended US rule's general compliance date was April 22, 2026. Treat it as effective. Persistent identifiers and information combined with them require careful treatment under [16 CFR 312.2](https://www.law.cornell.edu/cfr/text/16/312.2).

The [internal-operations exception](https://www.law.cornell.edu/cfr/text/16/312.5) is narrow. It requires collection of only the qualifying persistent identifier and use solely for permitted internal operations. A generated name reduces exposure, but private competition involving linked players and disclosures to other households cannot automatically be assumed to qualify.

Before enabling child sharing:

- Obtain a documented assessment of the actual data flow, including invitations, leaderboards and connected identifiers.
- If the exception is relied upon, document its precise purpose and safeguards in the [required notice](https://www.law.cornell.edu/cfr/text/16/312.4).
- Maintain a written [security program](https://www.law.cornell.edu/cfr/text/16/312.8), [retention policy](https://www.law.cornell.edu/cfr/text/16/312.10) and parent review/deletion process.
- If verifiable parental consent is required, implement an appropriate consent flow before collection or keep sharing disabled. A simple adult settings gate does not establish legal consent.

A limited child-privacy legal review is the one outside expense worth considering. The supplied research does not establish worldwide legal compliance. Review additional jurisdictions before offering online sharing there.

#### Moderation

The current five-word profanity list and owner SQL tool suit a family deployment. They do not provide public moderation.

Use curated combinations, reserved labels and fixed report reasons. Screen the catalogue for objectionable combinations and impersonation of official roles. Do not allow arbitrary group titles or player biographies.

Provide:

- A brief online-safety reminder and adult-managed sharing controls.
- In-app player reporting and blocking, even with generated names.
- A report queue with status, timestamps, offending profile ID and relevant score evidence.
- Host removal and owner-level score removal, profile suspension and installation revocation.
- Server-enforced visibility restrictions and a documented escalation and appeal process.

Extend `scripts/cloudflare/moderate.mjs` beyond `names`, `devices`, `delete` and `revoke`. Preserve dry-run defaults, validated identifiers and explicit live execution. The existing name deletion permits recreation and has no ownership attribution.

If the owner retains typed names on public boards, plan a separate scope covering terms acceptance, stronger filtering, human review, removal, reporting and blocking. Treat typed public names conservatively as user-generated content under [Google's UGC policy](https://support.google.com/googleplay/android-developer/answer/9876937).

#### Delete my data

Offer **Delete this player and my scores** and **Remove this device** as different actions. Explain their effects before confirmation.

Authenticated deletion removes the player's scores, grants, memberships, invitations, associated picture and pending uploads. Clear local mappings and caches. Ensure stale devices cannot repost deleted progress.

Provide a parent-accessible web or email deletion route with proportionate ownership verification for a lost device. Never delete someone else's player based on knowledge of a nickname. Document the backup recovery window and reapply deletions after a restore.

This also addresses uncertainty about whether a persistent guest profile could be treated as an account under [Play's account-deletion requirements](https://support.google.com/googleplay/android-developer/answer/13327111).

### 6. Preserve the family and open public access — essential

#### Family migration

The existing `shot_scores` table contains canonical name, display spelling and maximum score. It provides **no evidence of which installation owns a row**. A token-to-name association cannot be recovered from the current schema.

1. Rehearse the import on staging using an authorized copy of the actual family standings. Keep real names and exports out of Git and reports.
2. Create one private family group. If its real member count exceeds the proposed cap, grandfather that group at its actual size.
3. Import every `shot_scores` row, including zeroes, ties, legacy single-shot bests and picture selections. Give each a new opaque player ID and generated label. Preserve the old canonical-to-profile mapping in restricted migration storage.
4. Keep original family names as device-local labels if desired. Never expose those labels to unrelated installations.
5. Have the owner explicitly map existing family players to the phone and board. Preserve the historic shared best where two people already shared a canonical name. The database cannot reconstruct their individual scores.
6. Reconcile outstanding real pending runs from the known family installations. Freeze legacy writes for cutover, repeat the import idempotently and compare row count, every maximum, picture and mapping before enabling the group.
7. Disable public access to `/v2/scores` and its picture endpoint. Preserve a clear upgrade-required failure that old clients handle without deleting local history. Keep the old data restricted for the approved rollback period.
8. Remove obsolete typed-name data according to the agreed retention policy after owner reconciliation. Do not resurrect the retired v0.1.0 `scores` table.

**Owner ruling required.** Slice 1 preserves synchronization compatibility with v0.1.1–v0.1.5. The later private-family cutover ends their remote access. Continuing to serve those clients unrestricted would leave the family's names and scores publicly readable.

Rollback must disable new sharing and retain recorded progress. Never restore the old unrestricted family endpoint as a rollback shortcut.

#### Cloudflare scale and cost

`standings()` currently returns every row. Every refresh also conducts D1-based rate accounting. Android then reads the entire response, sorts it, derives ranks and rewrites its cache. This cannot be the public leaderboard protocol.

- Private groups return their bounded membership set using indexed membership and score lookups.
- Personal progress has a separate authenticated read, independent of leaderboard pagination.
- The optional worldwide board returns the top 50 and a separate personal position. Use a stable score/ID cursor for any further pages.
- Index global scores by descending score and stable player ID. Preserve equal-score ranks.
- Keep private responses `no-store`. Cache only a genuinely public, sanitized top list if that feature ships. Invalidate on moderation and erasure.
- Measure actual D1 rows read and written, query plans, CPU, response bytes, errors, registrations and rejected requests using aggregate infrastructure operations data.
- Set budget alerts and feature switches for registration and sharing. Gameplay must remain available during a Worker outage.

| Cloudflare resource | Free | Workers Paid |
|---|---:|---:|
| Base subscription | $0 | $5/month minimum |
| Worker requests | 100,000/day | 10M/month, then $0.30/M |
| CPU | 10 ms/request | 30M CPU-ms/month, then $0.02/M |
| D1 rows read | 5M/day | 25B/month, then $0.001/M |
| D1 rows written | 100,000/day | 50M/month, then $1/M |
| D1 storage included | 5 GB total | 5 GB, then $0.75/GB-month |

Sources include [Workers pricing](https://developers.cloudflare.com/workers/platform/pricing/), [Workers limits](https://developers.cloudflare.com/workers/platform/limits/) and [D1 pricing](https://developers.cloudflare.com/d1/platform/pricing/). D1 indexes reduce scanning while increasing some write counts.

For illustration, 1,000 daily players making ten scoring requests each generate 10,000 requests/day. At three D1 writes per request, that is approximately 30,000 row writes/day before scores, registrations, indexes and maintenance. At 5,000 such players, the same pattern exceeds the free D1 write allowance.

Start the pilot on existing capacity. Use the Cloudflare paid tier before broad promotion. Confirm actual subscription usage and binding costs first. No separate database or authentication subscription is proposed.

### 7. Worldwide competition — optional

**Recommendation: defer the global board and make it opt-in if introduced.** The existing family leaderboard becomes a private group.

A worldwide board would have:

- Explicit adult-managed participation, off by default.
- Generated labels and original pictures only.
- Fresh eligible competition records, with no imported family scores.
- Bounded top scores, a personal rank and separate group rankings.
- Stronger abuse review and immediate removal when participation is withdrawn.

A worldwide leaderboard increases moderation volume, cheating incentives and the scope of disclosure to strangers. It is unnecessary for family and friends competition.

**Invite-link extension:** add verified links or QR redemption after the code flow works. Reuse the same expiring invitation record and explicit preview. Links must not silently join a player or expose a permanent board credential.

### 8. Play Integrity — optional

Evaluate this before enabling worldwide competition or when observed abuse justifies it.

Use standard requests with a `requestHash` covering the stable score submission and server-side verification. Start in observation mode, with at most one check per submitted score. Retain existing server validation and document quota exhaustion, unsupported devices and outages.

Google's [Integrity overview](https://developer.android.com/google/play/integrity/overview), [standard request guidance](https://developer.android.com/google/play/integrity/standard) and [quota documentation](https://developer.android.com/google/play/integrity/setup) describe app, licensing and device signals and default daily quotas of 10,000 relevant token preparations/requests and 10,000 server decryptions per project.

It cannot establish that a human actually earned a score. Enforcing Play recognition universally would also interfere with the existing directly installed family and board builds.

Review [Integrity data handling](https://developer.android.com/google/play/integrity/terms) and child-directed suitability before integration. Keep it out of the initial child-safe guest release until that assessment is complete.

### Comparable games and expected experience

Research basis is `.tmp/public-research.md`, dated 2026-12-24, supplemented by the linked policy checks. No games were installed. These are documented models, not measured in-app experiences.

| Game | Identity | Friends and ranking | Children and display names |
|---|---|---|---|
| [Subway Surfers](https://sybogames.com/privacy-policy/) | Guest play, optional Facebook for eligible ages | Player tag or QR, friend comparisons and no friend chat, confirmed by the [eSafety Commissioner](https://www.esafety.gov.au/key-topics/esafety-guide/subway-surfers) | SYBO documents automatically assigned, unchangeable child display names. |
| [Crossy Road](https://www.crossyroad.com/privacy) | Guest and optional external linking. [Google Play progress sync](https://www.crossyroad.com/support-blog/how-can-i-sync-my-progress-with-google-play) is documented. | Exact current friends-board model unverified. | Launch age gate. The developer says the game does not target under-13s. |
| [Doodle Jump](https://limasky.com/privacy.html) | Guest with optional Facebook features | Facebook friends leaderboard documented. Global identity model unverified. | Older policy dated December 2020. Current Families commitment and detailed child experience remain unverified. |
| **Star Sling proposal** | Guest profiles, many per installation | Private invitation code, explicit linking and no chat | Generated names and twelve selectable original pictures for everyone. |

Ketchapp Stack, Flappy-style comparators and contact-based discovery remain unverified. Do not base requirements on them.

## Tests

### Android

| Test path | Coverage |
|---|---|
| `T/players/PlayerPictureTest.kt` | Twelve permanent IDs, fallback for existing names, unknown IDs and stable selection across rename. |
| `T/players/PictureRepositoryTest.kt` | Offline choice, no score yet, edit without improvement, stale acknowledgement, competing edits and refresh. |
| `T/scores/ScoreStoreTest.kt`, `T/scores/ScoreRepositoryTest.kt` | Retain existing cancellation, retry and maximum tests. Add independent picture persistence, prerequisite-run ordering, profile isolation and group snapshot behaviour. |
| `T/players/PlayerProfileTest.kt`, `T/players/GeneratedNamesTest.kt` | Duplicate display labels, immutable identity, curated combinations and linkage. |
| `T/scores/GroupStoreTest.kt`, `T/session/SharingSessionTest.kt` | Join, leave, revoked grants, cached data isolation and zero automatic network calls while sharing is disabled. |
| `T/settings/SharingControlsTest.kt` | Deletion, disconnect and consent-state transitions. |
| `T/board/BoardSessionTest.kt` | Invite-code input and existing three-minute return behaviour. |
| `src/android/app/src/testDebug/kotlin/com/dirtyredz/starsling/settings/ReleaseUpdaterTest.kt` | Move existing direct-distribution updater tests to the matching source set. |
| `src/android/app/src/androidTest/kotlin/com/dirtyredz/starsling/scores/ScoreMigrationTest.kt` | Exercise real SQLite upgrades from schemas 1–5 to 6 and 7, fresh creation and direct skipped-version upgrades. |

Current `ScoreStoreTest.kt` exercises pure Kotlin list operations. It does not establish SQLite migration correctness. Add an approved remote Android test path for the database tests or require equivalent operator-observed in-place upgrades before release.

### Worker and owner tooling

| Test path | Coverage |
|---|---|
| `tests/worker/fixture.ts`, `tests/worker/contract.test.ts` | Extract the existing SQLite harness, load ordered migrations, support bound reads and transactional batches. Preserve exact historical payloads and timing boundaries. |
| `tests/worker/pictures.test.ts` | ID bounds, absent choice, revision conflicts, picture-only edits, old POST preservation and unchanged legacy projections. |
| `tests/worker/profiles.test.ts`, `tests/worker/privateScores.test.ts` | Unauthorized player access, duplicate labels, device grants, accepted unlocks, retries and high-score limits. |
| `tests/worker/groups.test.ts`, `tests/worker/invitations.test.ts` | Capacity, expiry, simultaneous redemption, cross-group isolation, host removal and revoked access. |
| `tests/worker/limits.test.ts`, `tests/worker/maintenance.test.ts` | Burst fallback, registration exhaustion, expiry, revocation and bounded maintenance. |
| `tests/worker/moderation.test.ts`, `tests/worker/deletion.test.ts` | Blocks, reports, safe CLI previews, deletion, stale replay and unrelated profile preservation. |
| `tests/worker/family-import.test.ts` | Idempotency, canonical collisions, complete maxima and picture preservation, interrupted migration and reconciliation failure. |
| `tests/worker/standings.test.ts` | Bounded results, ties, deterministic ordering, authorized scopes and indexed query plans. |
| `tests/worker/globalStandings.test.ts`, `tests/worker/integrity.test.ts` | Optional features only, including opt-out, eligibility, missing verdicts and quota failures. |

Fix the existing test harness's positional `INSERT INTO shot_scores VALUES` constraint checks when adding columns. Otherwise an incorrect column count could make an invalid-score test pass for the wrong reason.

Use isolated test data for automated boundary tests. Owner acceptance and independent validation require actual gameplay and authorized real historical rows.

## Verification

No builds, migrations, deployments or tests were performed during planning.

The implementer runs the documented Windows gate from the repository root, in order, with Node 22.22.1 and the populated cache.

1. `npm ci --offline --ignore-scripts --no-audit --no-fund`
2. `npm run typecheck`
3. `npm run lint`
4. `npm run format:check`
5. `npm run check:unused`
6. `npm test`
7. `npm run migrate:local`
8. `npx --offline wrangler deploy --dry-run`
9. `npm run deploy`
10. `dk check`

`npm run deploy` alone is a dry run. The repository's direct `--live` script applies migrations, while the external `cloudflare-run -- star-sling deploy` wrapper uploads only the Worker. Follow the approved deployment path and explicitly verify the migration state before activating new routes.

**No local Gradle.** Run `anu_sync`, then ANU's `fastCheck` and `androidDebug` definitions through `anu_run` and collect the results through `anu_job`. Add and run the Play build and schema-test definitions on ANU as their slices land.

The existing ANU commands use `fixtureMode=true`. They cannot establish cross-device synchronization. Use separately provisioned staging-connected builds and an isolated Worker/D1 for those checks.

Verify on actual phone and board layouts:

- Picker accessibility, keyboard visibility, small picture readability and no accidental gameplay touches.
- Existing level selection at bests below and above 60, replay and offline saving.
- A linked player's appearance and best in both directions.
- Unlinked devices cannot select another player's profile.
- An unrelated household sees no family data.
- Leaving, blocking, deletion and token expiry remove the correct access.
- Board Back, Family HQ, keep-awake and three-minute idle exit on every new screen.
- The Play artifact contains no APK installer permission, updater provider or executable GitHub update flow.
- Sharing disabled produces no scoring-service traffic.

Retain the repository's public-runner restrictions and owner-approved deployment process. Follow Docket's guide before the first item write, claim and release implementation work through `dk`, and never edit item bodies directly.

## Validation

Independent `validator` agent under `~/.claude/agents/validator.md`. The orchestrator obtains the baseline against the pre-change SHA before dispatching each relevant implementation slice. Use the same approved method and environment on both SHAs, interleaving comparative runs.

Use pre-provisioned, isolated Android phone and board environments with a staging Worker and D1. A device operator may perform physical interactions while the validator independently observes and records results. No production database, owner credentials, live installation changes or synthetic scores. If the required environment or real-data authorization is unavailable, report **INCONCLUSIVE**.

### Pictures

- Claim: A player can choose a persistent picture independently of their score and see it on both devices.
- Metric: Number of selectable pictures and mismatched displays after synchronization.
- Method: Use the same existing family player on staging. Record the current badge and best. Choose each of the twelve pictures in turn, refresh the second device, restart the first and inspect recents, gameplay, results and leaderboard. Include an offline picture change followed by reconnection and a completed run below the existing best. Record any unavailable action as absent.
- Runs: 1 per SHA.
- Target: 12 selectable pictures, zero mismatches after successful refresh, zero unintended score changes.
- Baseline: pending

### Joining and household isolation

- Claim: A friend can join a private board quickly without gaining control over existing players.
- Metric: Seconds from opening Join board to seeing the shared standings, plus unauthorized rows and unauthorized playable profiles.
- Method: Use separate staging installations with real completed runs and sharing enabled. Have an operator read the host's newly issued code, open Join board on the second device, enter it and confirm. Time through the first rendered shared standings. Observe a third unrelated installation before and after joining. Repeat with fresh invitations and equivalent clean membership state. Record missing join functionality as unavailable.
- Runs: 3 per SHA for elapsed time, 1 per SHA for deterministic access checks.
- Target: Median join time ≤30 seconds, zero unrelated rows, zero unauthorized playable profiles. Where the earlier SHA lacks joining entirely, report feature availability separately from elapsed time.
- Baseline: pending

### Family preservation

- Claim: The existing family becomes a private group without losing a historical best or chosen picture.
- Metric: Missing rows, changed maxima, changed selected pictures and unauthorized visible family rows.
- Method: Use the same authorized historical family snapshot in isolated staging on both SHAs. Record the complete legacy inventory, exercise the migration and repeat it, compare each entry through its mapping, then observe standings from authorized phone and board profiles and an unrelated guest. Keep identifiable evidence restricted.
- Runs: 1 per SHA.
- Target: Zero missing rows, zero changed maxima, zero changed selected pictures, zero unauthorized family rows and no duplicates after rerun.
- Baseline: pending

### Public-default privacy and deletion

- Claim: A fresh installation can play locally without automatic scoring-service collection, and an authorized deletion removes shared progress.
- Metric: Scoring-service requests before enabling sharing, surviving deleted records and lost unrelated records.
- Method: From a clean staging profile, observe network requests through launch, a completed turn, foreground return and leaderboard entry. Enable sharing, earn and synchronize a score, perform deletion, reconnect a previously linked installation and refresh the group. Observe authorized staging records and UI independently.
- Runs: 1 per SHA.
- Target: Zero pre-enable scoring-service requests, zero reappearing deleted player records and zero unrelated player losses.
- Baseline: pending

## Docs

| Document | Update |
|---|---|
| `docs/DECISIONS.md` | Record owner rulings on pictures, guest profiles, generated labels, private groups, legacy retirement, audience and worldwide competition. |
| `docs/FEATURES.md` | Explain picture choice, player linking, invitations, personal progress, reporting, leaving and deletion in player language. |
| `docs/ARCHITECTURE.md` | Document SQLite and D1 changes, protocol generations, authorization, timing, picture revisions, bounded standings and distribution differences. |
| `docs/GOTCHAS.md` | Retain migration pinning, old response ceilings, strict field counts, pending-run dependencies, stale caches and the legacy cutover sequence. |
| `STRUCTURE.md` | Add responsibilities for the new modules, distribution source sets, migration tests and operational scripts. |
| `README.md`, `CLAUDE.md` | Replace obsolete public first-name and updater descriptions as each transition ships. Document current remote checks and moderation operations. |
| `docs/PRIVACY.md` | Maintain the reviewed public privacy-policy content, retention schedule and parent contact/deletion instructions. |
| `docs/SECURITY.md` | Maintain security ownership, annual review, incident handling, access controls, abuse response and restore/deletion procedures. |
| `docs/FAMILY-MIGRATION.md` | Record the rehearsal, reconciliation criteria, cutover, rollback and legacy decommissioning runbook without private family data. |
| `docs/mockups/README.md` | Reference the separately approved picker mockups and their phone and board acceptance criteria. |

The current architecture documents the published v0.1.5 score protocol accurately. The README's chosen-scope link still points to v0.1.4. The historical plan's proposed separate timing module does not exist in the current tree. The timing implementation remains in `src/worker/scores.ts`.

## Decisions for the owner

| Decision | Recommendation | Alternative and its cost |
|---|---|---|
| First release | **Ship pictures independently.** Approve the phone mockups before UI implementation. | Bundle with public identity changes and delay a visible, independently useful improvement. |
| Picture catalogue | Twelve original Canvas animals with permanent IDs and the existing three preserved. | Uploaded pictures introduce storage, moderation, child privacy and image-processing obligations. |
| Audience | Treat the entire experience as child-safe, including younger players. | Mixed audiences with differentiated features introduce neutral age screening and additional compliance paths. |
| Identity | Anonymous installations with explicitly linked player profiles. | Accounts improve recovery but introduce authentication support and additional child-data obligations. |
| Names | Generated names for sharing. Keep familiar first names only as local family labels. | Typed shared names require greater moderation, impersonation prevention and privacy review. |
| Competition | Invitation-only boards at launch. | Immediate worldwide competition creates a stronger cheating incentive and substantially more moderation work. |
| Number of boards | One active group per player initially, up to 32 members. | Multiple groups require switching, additional consent and more complicated cached visibility and deletion. |
| Joining | Short, expiring, single-use codes. | Links and QR improve convenience but add deep-link handling, extra testing and leakage risks. |
| Family migration | Import every historic best into one private group with owner-assisted profile mapping. | Automatic assignment by name permits impersonation. Starting empty loses established progress. |
| Old clients | Preserve compatibility through the picture release, then require an upgrade for private sharing. | Leaving old remote access open defeats the protection of the family board. |
| Score security | Enforce server-known unlocks and retain timing validation. | Full authoritative run verification is a substantial game-protocol project and still requires abuse monitoring. |
| Play Integrity | Evaluate before worldwide competition, initially observation-only. | Mandatory launch enforcement adds SDK policy review, quotas and failures on directly installed devices. |
| Privacy | Obtain a narrow child-privacy assessment before enabling public online sharing. | Unreviewed assumptions about the internal-operations exception create legal and platform risk. |
| Cloudflare | Pilot on existing capacity and budget $5/month minimum before broad promotion. | Remaining on Free risks a hard outage when daily limits are exhausted. |
| Distribution | Keep the existing family updater only in direct builds. | Removing it everywhere simplifies builds but takes away the owner's current phone-update workflow. |

## Open questions / assumptions

- **Picker approval is outstanding.** The proposed animal list establishes the storage contract and is subject to the separately approved artwork.
- **The worldwide leaderboard decision is outstanding.** The plan assumes private boards are sufficient for the initial public release and preserves an explicit future opt-in path.
- **The owner must approve ending legacy remote sharing.** This is the principal compatibility tradeoff required to protect the existing family.
- **One group per player is an initial product assumption.** A player who needs simultaneous family and school rankings would justify expanding that slice.
- **Recovery is intentionally limited.** A surviving authorized device can link another installation. Losing every authorized device requires an adult-assisted recovery process or starting again.
- **The existing family inventory has not been inspected.** The migration must measure the actual row count, ambiguous identities and outstanding device uploads before choosing its final capacity and cutover date.
- **Child-data classification remains unresolved.** The plan assumes public online sharing stays disabled until its documented legal and platform assessment is complete. No advertising or analytics SDKs are assumed.
- **Production costs are estimates.** Recheck current Cloudflare plan allowances, binding availability and actual D1 usage before launch.
- **No Play listing, signing or upload work is included.** Application permissions, privacy behaviour and distribution-specific update code remain in scope because they affect the safety and eligibility of the installed game.