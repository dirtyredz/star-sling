## Owner asks (verbatim)

**Owner OK needed before cutover** for the legacy-device acceptance procedure, the designated family-board owner and the handling of any existing names that fail the stronger filter. No owner ask is dropped. Phone mockups require separate approval before UI implementation.

| # | Owner's words (verbatim, with source) | Slice | Real-data acceptance check | Status |
|---|---|---|---|---|
| 1 | “leaderboards,” — owner, Skippy relay, 2026-12-24, governing plan row 2 | S2a–S2d | Two households earn scores under the same spelling on separate boards. Their pictures, maxima, unlocks and ranks remain independent. | kept |
| 2 | “security,” — owner, Skippy relay, 2026-12-24, governing plan row 3 | S2a–S2e | A separately registered installation cannot read or modify either household's real standings. A used invitation cannot admit another device. | kept |
| 3 | “how do devices/players have their own leaderboards with each other” — owner, Skippy relay, 2026-12-24, governing plan row 4 | S2b–S2d | A phone creates a board, another device joins, both play the same existing name, exchange earned scores and picture edits, then leave. The original family retains every best and picture. | kept |
| 4 | “Join code per board; anyone on it can play any name on it” — governing plan, Owner rulings 2 | S2b–S2d | Join an occupied staging board and play an existing name without further linking. Confirm its shared level picker, best and picture on both devices. | kept |
| 5 | “Typed names on private join-code boards (filter, report/hide, board owner can remove names, parent switch); a themed word-builder on any worldwide board.” — governing plan, Owner rulings 6 | S2c–S2d | On two joined devices, enter an approved nickname, report and hide it on one, remove it as owner on the other, reconnect an offline device and confirm it stays removed. Turn sharing off and inspect traffic and screens. Worldwide remains deferred. | kept |

## Chosen scope

Written by the lead after `plan-trimmer`. **This section overrides everything below it**; the text below is the full draft, kept as reference. No owner ask or ruling is cut.

### Design (smallest safe)
- Migration `0006`, additive only: `boards(id, owner_device, invite_digest, invite_expires)` (one live code per board), `board_members(device_id, board, terms_version)`, `board_scores(board, canonical, name, score)`, `removed_names(board, canonical)`, `name_reports(board, canonical, device_id, reason)`.
- The family board is board 0 and stays in `shot_scores` and `player_pictures`, untouched. Non-revoked devices join board 0 in the migration. The server derives the board from the token; an unjoined device gets 403; members are exempt from the 90-day purge.
- Join: 8 random characters, digest only, 15 minutes, redeemed in one D1 batch. 32 players per board.
- Names: a strict server filter for names new to a non-family board; rejects are not stored or echoed. The family board keeps today's name rules plus the stronger word filter, and existing names are kept. A rejected, removed or over-cap name returns its own status so the app stops retrying.
- Report (name and fixed reason), local hide and unhide, board-owner removal of score and picture.
- Safety reminder and terms on one screen; parent switch, invites and removal behind one simple adult check.
- Board creation is switched off on the server until S3's check is done.
- Each non-family board has its own local database, deleted on leave. Leaving needs a connection.
- `moderate.mjs`: members, admit, owner, reports, board-aware names and remove; dry run stays the default.

- Cache the worldwide leaderboard read at the edge (30-60 s), and keep all database access behind the Worker API so the database can be swapped without an app update.

### Releasable sub-slices
1. **S2a** Worker family boundary: staging Worker and D1 first, owner device review, export or time-travel bookmark, migrate, compare members, scores and pictures.
2. **S2b** Worker board API with filter, report and removal; creation off.
3. **S2c** App: mockups approved first (about five sheets), then local default, create, join, leave, safety screen, parent switch, hide, report, remove. Ships together.

### Amendments to the parent scope
- The Play build variant moves to S3 (needed only before the Play release).
- Published clients now include v0.1.6; compatibility checks cover v0.1.1 to v0.1.6.

### Deferred
Adult PIN, offline report queue, early invite withdrawal, maintenance or freeze mode, name inventory and reconciliation, module refactors, extra runbooks. Trimmer's reasons apply; the PIN comes back if Play's Families rules need a stronger gate.

### Owner input needed before S2a
Which device owns the family board, and the device list review. Mockup approval before S2c.

## Goal

Deliver `dk-14706238` as invitation-only leaderboards with one board per installation, shared names within each board, preserved family history and local play without registration. Ship the child-safety controls and updater-free Play artifact in S2, keeping access outside the family disabled until S3 clears it.

Diagnosis: none (new feature, protocol extension and distribution work without a reported regression).

## Placement

`W/` means `src/worker/`. `A/` means `src/android/app/src/main/kotlin/com/dirtyredz/starsling/`. `T/` means the corresponding `src/test/kotlin/com/dirtyredz/starsling/` package.

### Worker, D1 and operations

| Path | Responsibility |
|---|---|
| `db/migrations/0006_private_boards.sql` | Add board metadata, installation membership, invitations, private scores, name inventory, moderation and acceptance records. Keep migrations 0001–0005 untouched. |
| `W/index.ts` | Dispatch routes, retain bounded requests and no-store responses, enforce rollout configuration and invoke maintenance. |
| `W/access.ts`, `W/limits.ts`, `W/maintenance.ts` | Return authenticated device identity from access. Extract counters and scheduled expiry into their own modules. |
| `W/boards.ts`, `W/invitations.ts` | Membership, owner authority, creation, leave and atomic invitation issuance/redemption. |
| `W/requestBody.ts`, `W/names.ts`, `W/namePolicy.ts` | Extract bounded JSON parsing and canonicalization from `scores.ts`. Keep the stricter publication policy and curated rejection vocabulary separately reviewable. |
| `W/scoreTiming.ts`, `W/scores.ts`, `W/standings.ts`, `W/pictures.ts` | Extract existing timing rules intact. Keep maximum writes, ordered reads and picture writes separate, all scoped by authenticated membership. |
| `W/moderation.ts` | Terms acceptance, name inventory enforcement, reports and durable name removal. |
| `wrangler.toml` | Default-closed sharing configuration. Keep the existing D1 binding and five-minute cron. |
| `scripts/cloudflare/moderate.mjs`, `scripts/cloudflare/moderation-queries.mjs` | Retain the command entry point. Extract validated, board-specific operations and migration reconciliation queries. |
| `scripts/cloudflare/deploy.mjs` | Preserve unauthenticated denial probe and add a closed-admission deployment check. Do not use automatic live migration during this cutover. |

### Android

| Path | Responsibility |
|---|---|
| `A/sharing/BoardApi.kt`, `A/sharing/BoardStore.kt`, `A/sharing/BoardMembership.kt` | Board operations, persistent installation state and explicit membership transitions. Keep these out of `board/`, which owns FCC launch behaviour. |
| `A/sharing/ModerationApi.kt`, `A/sharing/SharingPolicy.kt` | Fixed-reason reports, removal, current terms, parent controls and eligibility for network operations. |
| `A/session/SharingSession.kt`, `A/session/GameViewModel.kt` | Extract repository construction, refresh coalescing, scope changes and sharing state from gameplay coordination. |
| `A/scores/WorkerTransport.kt`, `A/scores/ScoreApi.kt` | Extract common HTTP and bearer transport. Remove implicit registration from the new score client. Retain score parsing and timing payloads. |
| `A/scores/Best.kt`, `A/scores/ScoreStore.kt`, `A/scores/ScoreSchema.kt` | Extract pure best, rank and record rules. Retain transactional SQLite and historical upgrades. Make the database scope explicit. |
| `A/scores/ScoreRepository.kt`, `A/players/PictureStore.kt`, `A/players/PictureRepository.kt` | Scope pending work, reconcile authoritative removals and preserve independent picture synchronization. |
| `A/players/SharedNamePolicy.kt` | Immediate shared-name input feedback. Preserve `PlayerName.kt` as the historical parser. |
| `A/StarSlingApp.kt`, `A/players/NameScreen.kt`, `A/players/PicturePicker.kt`, `A/scores/LeaderboardScreen.kt`, `A/results/ResultScreen.kt` | Approved navigation, scoped labels, safe name entry, board actions and moderation entry points. |
| `A/sharing/BoardScreen.kt`, `A/sharing/InvitationScreen.kt`, `A/sharing/ReportScreen.kt`, `A/settings/SharingControls.kt` | Dedicated management, code entry/display, report/hide and adult-controlled settings surfaces. |
| `A/settings/SettingsScreen.kt` | Common settings and version display. Delegate distribution-specific update controls. |

### Distribution

| Path | Responsibility |
|---|---|
| `src/android/app/build.gradle.kts`, `src/android/build.gradle.kts`, `anu.commands.json` | Add a release-derived `play` build type and remote checks without renaming existing debug or release tasks. |
| `src/android/app/src/main/AndroidManifest.xml` | Common permissions and activity only. |
| `src/android/app/src/direct/AndroidManifest.xml`, `src/android/app/src/direct/res/xml/update_paths.xml` | Move installer permission, update provider and file paths into a source set shared by debug and release. |
| `src/android/app/src/direct/kotlin/com/dirtyredz/starsling/settings/` | Move `ReleaseUpdater.kt`, `PackageInspector.kt`, `UpdateInstaller.kt` and extracted `DistributionUpdates.kt` here. |
| `src/android/app/src/play/kotlin/com/dirtyredz/starsling/settings/DistributionUpdates.kt` | Supply the common settings hook without installer controls or update requests. |
| `src/android/app/src/testDebug/kotlin/com/dirtyredz/starsling/settings/ReleaseUpdaterTest.kt` | Move the existing updater test alongside its direct-only dependencies. |

Test and documentation files are listed below. Keep each code file under approximately 800 lines.

The governing main-tree plan supersedes the older S1-worktree copy. The draft's profile model, picture revisions, generated names and family import do not describe this implementation. S1 already has `ScoreSchema.kt`, separate picture storage and permanent IDs 0–11.

## Sequence

### S2a — Establish the private family boundary — essential

**1. Prepare the cutover and inventory.**

Before live migration, provide a maintenance mode that temporarily suspends registrations, score/picture mutations and device expiry. Disable family reads during the final review window. Drain outstanding requests and verify the freeze before taking the final inventory.

Have the owner inspect `moderate.mjs devices`, identify trusted installations and revoke every unrecognised one. Record the chosen family-owner device ID privately. Device ID and last-seen time alone cannot prove household membership. Resolve ambiguous devices with the owner before granting access.

Inventory the union of `shot_scores` and `player_pictures` at board 0, including picture-only names. Record counts, canonical keys, display spellings, exact maxima and picture IDs in restricted staging evidence. Review names that would fail the new policy. Never commit family exports, credentials or acceptance records.

**2. Apply one additive D1 migration.**

| Relation | Required shape and invariant |
|---|---|
| `boards` | Integer ID, creation time, nullable owner device, active/frozen state. Reserve 0 for family. |
| `board_members` | Device ID primary key, board ID, joined time, random membership generation, reviewed-legacy flag. Index board membership. |
| `board_scores` | Positive board ID and canonical name as composite key, display spelling, integer maximum 0–9,999. Index board, descending score and canonical name. |
| `board_names` | Board and canonical name as composite key, opaque row reference, display spelling when available, active/removed state. One inventory entry per score or picture identity. |
| `board_invites` | Board, unique code digest, expiry, issuance and consumption state. At most one live code per board. |
| `terms_acceptances` | Device, terms version, acceptance time and acceptance source. |
| `name_reports` | Board, name reference, reporting device, fixed reason, creation time, status and resolution time. Deduplicate outstanding reports from the same installation for the same name. |

Keep `devices`, `limits_by_window`, retired `scores`, all `shot_scores` and all `player_pictures` intact. Bind board 0 explicitly for existing pictures. Other boards reuse the S1 picture table.

Populate board 0 membership from the frozen, owner-reviewed nonrevoked set exactly once. Seed its name inventory from the union above. Preserve picture-only keys without fabricating display spellings or zero scores. Set the owner through a reviewed operational command.

Reconciliation must be repeatable without admitting registrations made after cutover, resetting membership, restoring removed names or duplicating rows. Never rerun a blanket device backfill.

Cap active canonical names at 32, including picture-only names. If family already exceeds 32, retain every entry and disallow new names until below the limit. Existing names remain playable and editable.

**3. Enforce authorization and preserve published protocols.**

`POST /v1/devices` still accepts an empty body and returns an installation token. New registration grants no board. Resolve the board from the authenticated device on every protected request. Reject client-supplied board selectors.

Keep the existing score and picture routes. Board 0 uses `shot_scores`. Positive board IDs use `board_scores`. Require active membership for both reads and writes, including picture-only operations. Check the same membership and name state in the database mutation to prevent a concurrent leave or removal authorizing stale work.

| Published client | Score submission | Read and acknowledgement |
|---|---|---|
| v0.1.1 | Unversioned, three fields | Maximum 30 |
| v0.1.2 | Timing 3, four fields | Maximum 30 |
| v0.1.3 | Timing 4, four fields | Maximum 30 |
| v0.1.4 | Timing 5, four fields | `totals=1`, maximum 9,999 |
| v0.1.5 | Timing 6, five fields including `startLevel` | `totals=1`, maximum 9,999 |

Preserve exact field counts, timing vectors, 1,024-byte limit, NFC lowercase keys, maximum upserts, true-total ordering before projection, ties and independent picture writes. Retain `/v1/scores` retirement.

Use 401 for unknown credentials and 403 for revoked or unjoined installations on protected routes. Preserve the existing 120/IP, five registrations/IP and 40/device per-minute limits and 10,000-device capacity. Exempt active members from the 90-day purge. Keep revocations and expire unused codes.

**Compatibility boundary.** All five published versions can continue synchronizing on reviewed family installations. None carries invitation, terms or membership data. An arbitrary fresh legacy installation cannot safely inherit family access. For a replacement legacy installation, require an explicitly verified owner-operated admission and recorded terms acceptance, or use the upgraded client to join. Never infer approval from version, name, network address or possession of a newly registered token.

Release this boundary independently after rehearsal and owner review. Keep creation and new invitations closed.

### S2b — Create, join and leave — essential

**4. Introduce authenticated board operations.**

| Operation | Contract |
|---|---|
| `GET /v2/board` | Return unjoined or current board, membership generation, owner capability, terms status and admission availability. Never enumerate boards or members. |
| `POST /v2/board` | Create a board and its creator membership together. Require accepted terms and no existing membership. |
| `POST /v2/board/invite` | Owner issues a fresh invitation, invalidating the previous one. Return plaintext once and an expiry. |
| `DELETE /v2/board/invite` | Owner invalidates the outstanding invitation. |
| `POST /v2/board/join` | Redeem a code and establish membership atomically. Return current membership. |
| `DELETE /v2/board` | Leave this membership. Retain shared scores and pictures. |

Use eight uniformly random unambiguous characters, case-insensitive entry and optional visual grouping. Generate with Worker cryptographic randomness. Store only the digest, expire after 900 seconds using server time and never include codes in URLs, logs, analytics or persistent Android state.

Apply tighter operation-specific limits through the existing counters. Start with five redemption attempts per device and ten per IP per minute, three invitation rotations per board per minute and three creations per device per hour. Preserve the existing overall limits.

Return the same failed-join response for malformed, expired, withdrawn, nonexistent and consumed codes. No board preview or name disclosure before redemption.

Use conditional database writes in a [D1 transactional batch](https://developers.cloudflare.com/d1/worker-api/d1-database/). Tie membership insertion to the successful claim of that exact invitation by that device. A zero-row update must not authorize subsequent writes. Concurrent redemptions yield one membership. An already-joined device cannot consume another board's invitation.

On an ambiguous timeout, query membership before repeating creation or redemption. A recovered membership is success. Never create a second board or silently switch boards.

**5. Define ownership without accounts.**

The creator installation owns a board. The family owner is appointed during migration. Any current member can play any active name, upload its maximum or change its picture. Only the owner can issue or withdraw codes and remove names.

The bearer token and server membership confer authority. Display names, invitation possession after redemption and the FCC launch extra confer none.

An owner may leave after a clear warning. Invalidate invitations and clear ownership atomically. Remaining members retain play and reporting. Suspend invitation and owner-removal functions until the operator verifies and appoints a surviving installation. Lost or revoked owners follow the same recovery path. Never promote an arbitrary member automatically.

This deliberately leaves infrequent recovery with the operator. Accounts, transfer screens, host roles and member expulsion remain deferred.

### S2c — Safe typed names and moderation — essential

**6. Enforce publication rules before storage.**

Require current versioned terms before creation, joining or submitting shared content. Provide `POST /v2/terms` with an explicit version and record affirmative acceptance server-side. Include objectionable behaviour, bullying, impersonation, personal contact information, moderation and the fact that any member can use a shared name.

For existing clients, record real acceptance by the responsible family adult through the operator procedure before enabling their reviewed tokens. Do not synthesize consent from registration. New clients handle a terms-version change before resuming uploads.

Apply one server policy to score submissions and picture PUTs on every board:

- Normalize NFC, trim outer whitespace and retain the established lowercase canonical identity.
- For new shared names, allow one word of 2–12 Latin letters, including supported accented letters. Reject internal whitespace, punctuation, digits, invisible characters, mixed scripts and nonletter separators.
- Reject contact markers, URL and handle patterns, common joined full-name/contact constructions, impersonation of official roles, profanity and abusive variants using a normalized comparison form. Maintain a reviewed local vocabulary. Do not call an external moderation service.
- Reject the complete input. Never repair a rejected string into a different player's name. Return a generic reason category without echoing the value. Do not persist rejected bodies, diagnostic samples or hashes of rejected content.
- Preserve historical parsing for accepted family entries. Review exceptional historical spellings individually and allow only specifically approved existing canonical keys. Quarantine genuinely unsafe entries from display pending owner resolution while preserving the underlying inventory.

A letters-only nickname can also be a real concatenated name or an externally reused handle. No syntax filter can establish otherwise. The reminder, reporting, removal and S3 assessment remain necessary.

Atomically admit a previously unseen canonical key into `board_names` on its first accepted score or picture write, subject to capacity and removal state. Existing keys bypass the capacity check. Ensure concurrent picture and score submissions cannot create a 33rd active name.

**7. Provide effective reporting, hiding and removal.**

Add an opt-in enriched standings response for the S2 client containing stable opaque name references and the current membership generation. Retain the published response shape for ordinary requests. Supply a bounded management inventory so the owner can also remove picture-only names.

- **Hide/block** immediately hides the selected canonical identity on this installation and board, including recents, podium, standings and reusable player actions. Persist across restart. Offer an adult-managed unblock action.
- **Report** lets a member select a fixed reason such as personal information, abusive name, impersonation or suspicious score. Send only the name reference and reason. Offer immediate hiding and a visible queued/sent state. Restrict reporting to a current board entry and rate-limit submissions.
- **Remove name** requires owner confirmation and server-side ownership. Atomically mark the name removed, remove its score and picture, and prevent recreation by delayed uploads or spelling-case variants. Return removed references to S2 members on synchronization. Do not expose removed spellings to new members.
- **Operator review** remains available independent of the board owner. Keep reports actionable, mark resolved outcomes and document who checks the queue. Revocation remains installation-wide. A shared name alone cannot prove which person or device authored it.

Use a minimal board-scoped removal marker to prevent replay. Document its retention for S3 review. Older applications may retain a locally remembered name, but the server must deny every attempt to republish it.

Extend `moderate.mjs` with `boards`, `devices`, `names <board>`, `reports <board>`, `resolve <board> <report-id>`, `remove <board> <name-id>`, `owner <board> <device-id>`, reviewed family admission/acceptance and reconciliation. Preserve `revoke <device-id>` and explicit dry-run behaviour. Retain pre-migration `devices` support. Reject unsafe, ambiguous or cross-board identifiers. No unscoped destructive name operation after cutover.

S3 owns board closure, privacy deletion and lost-device deletion requests.

### S2d — Android sharing, offline play and approved UI — essential

**8. Separate local and shared storage before exposing navigation.**

Use a persistent local database and one active membership cache. Reuse the schema-6 score/picture structure through parameterized `ScoreStore` instances, with a separate `BoardStore` for membership, consent, hiding, queued reports and transitions.

- Existing `scores.db` with a stored legacy token remains the family cache pending membership verification. Preserve all recent names, remembered rows, pending maxima, durations, start levels and picture choices.
- Existing no-token installations retain their data locally. Fresh installations start locally. Never upload historical local-only names merely because someone subsequently joins a board.
- Use a distinct cache for each new membership generation. Never reuse a previous board's cache through a matching name. Limit the legacy `bests.json` import and cleanup to the original database.
- Persist scope selection before exposing data. On leave, revoke or switch, invalidate the session, finish outstanding local commits, clear board-specific UI and pending work, and remove the departed cache after confirmed departure. Preserve independent device-local progress.
- Keep existing upgrade paths from schemas 1–5 intact. No new rebuild of historical Android tables is needed.

The additional database boundary avoids replacing canonical primary keys throughout S1. The cost is explicit cache lifecycle management and separation of local and shared progress.

**9. Gate network traffic and handle failures.**

Replace the current `api != null` connectivity decision and automatic registration/401 retry in `DeviceScores`. `SharingSession` owns the selected repository, membership generation, parent state and refresh lifecycle.

A fresh configured installation makes zero scoring-service calls until Create or Join is explicitly initiated. Missing API configuration and fixture builds always stay local. Existing stored tokens preserve the intent to share, subject to membership and terms verification.

Gate initialization, `LifecycleStartEffect`, picture selection, completed runs, leaderboard entry, manual refresh and queued `refreshAgain` requests. Preserve noncancellable commits and event-driven refresh without a background worker.

Send the expected membership generation on S2 board-scoped requests, outside strict score bodies. Reject mismatches server-side. Bind every network reply, saved retry and display callback to its originating session. Legacy requests without this field are permitted only for explicitly reviewed family credentials.

| Situation | Behaviour |
|---|---|
| Offline joined device | Play cached names, save maxima and picture changes, retain pending state and retry on existing refresh events. Label cached standings. |
| New typed name offline | Permit device-local play. Require online publication checks before sharing a new identity. Never silently transfer local progress into a different board. |
| Registration, create, join or invitation failure | Stay local or on the existing board. Keep codes out of durable storage. Reconcile ambiguous completion through membership status. |
| 401, 403 or lost membership | Stop uploads and conceal shared data on confirmed loss. Explain recovery. Never automatically register into a replacement identity. |
| Rejected name, capacity or removal | Stop repeatedly submitting that item. Reconcile removed keys across scores, remembered names, pending pictures and current selection. Preserve unrelated pending work. |
| Offline leave | Disable sharing and hide the cache immediately. Persist pending departure, complete it on an explicit reconnect, and prevent joining elsewhere until settled. |
| Offline report | Hide immediately if selected. Queue the reference and reason for the same membership only. |

Introduce an authoritative removal reconciliation path. The present `ScoreRepository.merge()` retains recent/pending rows and `PictureRepository.merge()` never removes absent entries. Both must handle explicit removals without treating an empty or failed response as deletion.

Preserve S1 picture-only edits, matching acknowledgements, score maxima, carried-level timing, the 9,999 sharing ceiling and three recent-player shortcuts. Keep unlocks and ranks scoped to the selected board.

**10. Obtain phone mockup approval before building UI.**

Prepare reviewable 412 × 915 HTML/PNG pairs under `docs/mockups/` using these basenames.

| Mockup | Required states |
|---|---|
| `boards-home-phone` | Local entry, existing family member, joined member, owner and disabled sharing. |
| `boards-safety-phone` | Online safety reminder, terms acceptance/refusal, adult setup and parent switch. |
| `boards-create-phone` | Create confirmation, invitation display, expiry, replacement and withdrawal. |
| `boards-join-phone` | Keyboard-open code entry, confirmation, joining, invalid/used/expired code and offline failure. |
| `boards-names-phone` | Typed nickname guidance, rejected name, board full, existing-name play and picture selection. |
| `boards-scores-phone` | Local/shared standings, podium and ordinary-row actions, cached and pending states, result rank. |
| `boards-report-phone` | Report reasons, hide, queued acknowledgement and unblock. |
| `boards-manage-phone` | Owner removal, ordinary leave, owner departure warning and lost-access recovery. |
| `boards-settings-phone` | Direct updater and Play settings differences. |

Use S1's approved art and visual language. Show that using an existing name shares its score and picture. Include keyboard, large-text, error and confirmation states. Record owner approval in `docs/mockups/README.md` before implementing affected Compose screens.

**11. Implement approved screens and parent controls.**

Expose board management from both phone and FCC name/standings flows. Keep GitHub update settings phone-only. Offer **Play as** on every visible board name, retaining recent-name one-tap launch and existing level selection.

Before enabling shared typed names, present a short safety reminder covering nicknames, contact details, real-world contact and sharing invitation codes only with trusted people. Require an adult-controlled setup and locally protected adult PIN to enable or re-enable sharing, manage invitations and perform owner actions. Store no raw PIN or birthdate. Throttle failed unlocks and clear unlocked state on backgrounding or idle exit.

Turning the switch off immediately stops sharing traffic, hides shared content and returns to independent local play. Retain membership for adult re-enablement. Leaving is separate. Do not introduce the worldwide word-builder.

Keep names and codes out of saved navigation state after rejection, departure or expiry. Preserve FCC Back, Family HQ, keep-awake, three-minute idle exit and soft-keyboard activity notifications. Close invalidated active-player screens safely before clearing their selected player.

The design follows the safeguards described in [Google Play's UGC policy](https://support.google.com/googleplay/android-developer/answer/9876937?hl=en) and [Families social-feature requirements](https://support.google.com/googleplay/android-developer/answer/9893335?hl=en). The parent control does not establish legally sufficient parental consent.

### S2e — Play distribution and release gate — essential

**12. Isolate the updater.**

Add `play` alongside existing `debug` and `release`. Share direct-only Kotlin, manifest and resources between the existing build types. Preserve their application IDs, signing pin, task names and APK paths used by `.github/workflows/android-release.yml` and `src/android/releases/stage.mjs`.

The Play artifact must contain no `REQUEST_INSTALL_PACKAGES`, `.updates` provider, update-path resource, GitHub release client, APK-download/install code or updater controls. Retain HTTPS scoring configuration and fixture isolation.

Add ANU `androidPlay` for `:app:assemblePlay` and include `:app:lintPlay` and `:app:testPlayUnitTest` in the remote gate. Collect Play artifact and manifest reports. No store upload or signing changes.

**13. Rehearse, cut over and keep public access closed.**

1. Rehearse with isolated Worker/D1 and authorized family inventory. Verify the freeze, review, migration, reconciliation and recovery sequence.
2. Confirm migration 0005 exists. Freeze the live service under owner approval, review devices again and obtain the approved inventory.
3. Apply 0006 using the approved `cloudflare-run -- star-sling migrate` path. Check migration status before deploying the membership-aware Worker with `cloudflare-run -- star-sling deploy`.
4. Reconcile all rows and pictures, test reviewed and unrelated installations, then resume family access. Never roll back to the old open-registration Worker. On failure, retain additive data and return to maintenance mode.
5. Enable invitation flows only in isolated staging or for explicitly approved family pilot installations. Enforce the admission restriction on the Worker, including redemption. A hidden Android button is insufficient.
6. Keep public sharing disabled until S3 supplies the privacy page, deletion flows, retention and security documentation, child-privacy assessment and any required consent mechanism. Require an operating report-review process before enabling any external sharing.

No worldwide leaderboard, per-player identity, `/v3`, run-verification redesign, account recovery system, QR links or multiple simultaneous memberships.

## Tests

### Worker and operations

| Path | Coverage |
|---|---|
| `tests/worker/fixture.ts`, `tests/worker/contract.test.ts` | Extract SQLite fixture, support bound reads and transactional batches, migrate in order, distinguish reviewed pre-cutover credentials from fresh ones. Preserve every published timing, body, projection and picture contract. |
| `tests/worker/family.test.ts` | Frozen inventory, revoked devices, repeatable reconciliation, picture-only rows, grandfathered capacity, unknown credentials, legacy terms and no accidental post-cutover admission. |
| `tests/worker/boards.test.ts` | One membership, same canonical name on different boards, owner authorization, departure, revocation, stale generations and closed rollout. |
| `tests/worker/invitations.test.ts` | Digest-only storage, expiry boundary, rotation, withdrawal, simultaneous redemption, already-joined attempts, rate limits and lost-response recovery. |
| `tests/worker/names.test.ts` | Full names, emails, phones, URLs, handles, invisible characters, mixed scripts, normalization, abusive variants, historical exceptions and absence of rejected text in storage or replies. |
| `tests/worker/standings.test.ts` | Tied ranks, true-total ordering, board-specific pictures, concurrent maximum and picture writes, picture-only capacity, existing names at capacity and 32nd/33rd races. |
| `tests/worker/moderation.test.ts` | Terms versioning, fixed reasons, deduplication, cross-board denial, owner removal, stale upload suppression and safe CLI previews. |
| `tests/worker/maintenance.test.ts` | Member protection, unused-device expiry, retained revocations, invitation cleanup, rate windows and maintenance freeze. |

Retain the existing historical parser tests separately from stricter new-publication tests. Execute race-sensitive cases against isolated D1 as well as the SQLite fixture.

### Android

| Path | Coverage |
|---|---|
| `T/scores/ScoreSchemaTest.kt`, `T/scores/ScoreStoreTest.kt` | Fresh and historical schema paths, local and family separation, recent ordering, pending durations, start levels and score ceiling. |
| `T/scores/ScoreRepositoryTest.kt`, `T/players/PictureRepositoryTest.kt` | Replace automatic registration expectations. Preserve cancellation and late acknowledgements. Test removal during pending upload, offline recovery and scope changes. |
| `T/players/SharedNamePolicyTest.kt`, `T/players/PlayerNameTest.kt` | New entry feedback and unchanged historical parsing. |
| `T/sharing/BoardMembershipTest.kt`, `T/sharing/SharingPolicyTest.kt` | Explicit registration, acceptance versions, adult gate, disabled traffic, lost ownership and pending departure. |
| `T/session/SharingSessionTest.kt` | Every refresh caller, queued refresh, stale replies, remembered/picture eviction, hidden players, restart and ambiguous joins. |
| `T/board/BoardSessionTest.kt` | Invitation and PIN keyboard input, existing idle deadline and exit behaviour. |
| `src/android/app/src/testDebug/kotlin/com/dirtyredz/starsling/settings/ReleaseUpdaterTest.kt` | Existing direct-distribution verification and installer safeguards. |

The existing schema tests inspect SQL strings. Require operator-observed upgrades using actual Android SQLite databases from all five published versions and S1, including pending offline changes. Do not treat list tests as migration evidence.

## Verification

No builds, tests, migrations or deployment were performed during planning.

Run the documented Windows gate from the repository root using Node 22.22.1 and a populated npm cache, in order.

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

**No local Gradle.** Use `anu_sync`, then `anu_run` for `fastCheck`, `androidDebug` and the new `androidPlay` definition. Collect results through `anu_job`. Retain headless-only execution on Valhalla.

Fixture builds cannot establish network behaviour. Provision separate staging-connected artifacts for authorized phone and wall-board checks.

Verify the following before release.

- Inspect merged manifests and packaged APK contents for both distribution types. Confirm the direct release still follows the existing provenance and update workflow.
- Exercise all five tagged clients against staged board 0, including a legitimate improvement above 30 observed through both projections.
- Verify actual Android upgrades preserve maxima, picture selections, recents and pending work. Confirm the outstanding S1 phone/board picture check.
- Test joining, same-name play, level selection, picture-only edits, hiding, reporting, owner removal, disabled sharing, offline recovery and leaving in both directions.
- Confirm keyboard accessibility, rotation, narrow phones, replay, FCC exit and three-minute idle behaviour on every new screen.
- Inspect the migration through the approved deployment tooling. If its guard rejects the file, obtain the required exact-file hash approval through the owning team. Never edit FCC or bypass the guard.
- Run `docket guide` before the first implementation item write, claim `dk-14706238` in the implementation worktree and release it when finished. Docket's read commands returned `DOCKET_NOT_A_REPO` during planning despite Git recognizing this worktree. Recheck that integration before claiming.

## Validation

Independent `validator` under `~/.claude/agents/validator.md`. The orchestrator obtains each baseline before the corresponding implementation dispatch. Use the same authorized staging environments and methods on both SHAs, interleaving comparative runs. A device operator performs physical interactions while the validator observes and records results. No production data access, live-installation changes, owner credentials or synthetic scores. Missing authorization, environments or historical evidence yields **INCONCLUSIVE**.

### Joining and household isolation

- **Claim:** A friend can join a private board within 30 seconds and play any name on that board without gaining access to another household.
- **Metric:** Seconds to rendered standings, unauthorized visible rows, unauthorized successful mutations and successful duplicate redemptions.
- **Method:** Use pre-provisioned staging phone and board installations with sharing enabled and actual completed runs. Have the owner issue a fresh code. Start timing when the second device opens Join board and stop at the first rendered shared standings. Play an existing name and refresh both devices. Attempt redemption on a third unrelated installation, then check its independent board using the same spelling. Restore equivalent clean membership state with fresh codes for each timed run.
- **Runs:** 3 per SHA for timing, 1 per SHA for deterministic access checks.
- **Target:** Median joining time ≤30 seconds, zero unrelated rows, zero unauthorized mutations, zero successful code reuses and successful same-board shared-name play. Record missing baseline functionality as unavailable.
- **Baseline:** pending

### Family preservation

- **Claim:** Every historical family score and chosen picture survives the private-board migration and remains usable by authorized published clients.
- **Metric:** Missing or duplicated canonical entries, changed spellings, changed maxima, changed picture IDs, unauthorized family rows and failed legitimate legacy synchronizations.
- **Method:** Use the same authorized historical snapshot on isolated staging D1 for both SHAs. Inventory the union of scores and pictures before migration. Apply migration and repeat reconciliation. Compare every entry, including picture-only names. Observe actual authorized phone and board standings, exercise each tagged client with real completed runs and check an unrelated registration. Keep identifying evidence restricted.
- **Runs:** 1 per SHA.
- **Target:** Zero missing or duplicated entries, unintended spelling changes, changed maxima, changed pictures, unauthorized family rows and failed authorized legacy synchronizations.
- **Baseline:** pending

### Public-default privacy and moderation

- **Claim:** Fresh installations can play without scoring-service collection, adults can disable sharing and removed names cannot return through stale uploads.
- **Metric:** Pre-enable requests, disabled-sharing requests, visible blocked names, reappearing removed names, unrelated lost records and Play updater components.
- **Method:** Observe staging network traffic through clean launch, local name and picture selection, a real completed turn, foreground return, standings entry and refresh. Join an authorized staging board. Report and hide an actual participating nickname, remove it from the owner device while another member is offline with pending work, reconnect and refresh. Disable sharing, repeat gameplay and inspect the packaged Play artifact against the direct artifact.
- **Runs:** 1 per SHA.
- **Target:** Zero pre-enable or disabled-sharing scoring requests, zero blocked names displayed after hiding, zero reappearing removed entries, zero unrelated losses and zero Play updater components. A report reaches the operator queue.
- **Baseline:** pending

S3 retains the governing plan's separate deletion and previously connected-device replay validation.

## Docs

| Document | Update |
|---|---|
| `STRUCTURE.md` | Add sharing, transport, policy, moderation, direct/Play source sets and test responsibilities. |
| `docs/ARCHITECTURE.md` | Describe installation authority, board 0, additive D1 storage, scoped Android caches, atomic redemption, terms and refresh transitions. |
| `docs/DECISIONS.md` | Record shared-name semantics, creator ownership, reviewed legacy access, parent-off behaviour and deferred worldwide competition. |
| `docs/FEATURES.md` | Explain local play, invitations, shared names and pictures, reporting, blocking, removal and leaving in player language. |
| `docs/GOTCHAS.md` | Record migration freeze and pinning, admission races, strict legacy formats, picture-only capacity, stale responses and unsafe rollback. |
| `docs/FAMILY-MIGRATION.md` | Provide the restricted inventory procedure, owner review, rehearsal, acceptance recording, reconciliation and maintenance recovery runbook. |
| `docs/SECURITY.md` | Document report handling, escalation, installation revocation, owner recovery, filter limitations and outstanding S3 release gates. |
| `docs/mockups/README.md` | Index approved S2 phone states and required board adaptations. |
| `README.md`, `CLAUDE.md` | Replace automatic open-signup descriptions, correct the outdated chosen-scope link, document moderation commands, ANU checks and distribution differences. |

## Open questions / assumptions

- **Legacy acceptance and owner designation need owner OK.** Assume an actual adult acceptance can be recorded operationally for reviewed family installations. If unavailable, hold cutover until an approved compatible procedure exists. No automatic acceptance.
- **Historical names need owner review.** Preserve every score and picture. Resolve any unsafe spelling before display without silently renaming, merging or deleting history.
- **Audience.** The governing plan records a children-included ruling, while the brief describes the audience as unsettled. Apply the stricter children-included assumption throughout. S3 determines the formal declarations, consent requirements and permissible launch jurisdictions.
- **Parent switch.** Assume off means independent local play with no shared-name exchange. This keeps the worldwide word-builder entirely outside S2.
- **Membership recovery.** Assume operator-assisted owner appointment is acceptable for the initial family-scale release. Clearing application storage loses installation authority.
- **Score integrity.** Existing timing validation and trusted claimed start levels remain unchanged. A modified client can fabricate plausible scores within its own board. The governing plan defers stronger verification until observed abuse or worldwide competition.
- **Release boundary.** S2 can ship privately to the family after its gates pass. Public invitation access remains closed until S3 is complete. Neither the name filter nor the adult PIN alone establishes child-privacy compliance.