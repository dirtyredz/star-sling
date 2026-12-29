## Chosen scope

Written by the lead, 2026-12-28, after plan-trimmer. This section overrides everything below it; the rest is background.

**Build (phone only, no game-services work):**

1. Kept: mockup first, owner approval before UI. One "bring these players" list with its variants (solo `player`, name already on board, under 13, skipped row) and the join and consent wording.
2. Kept: one import file in `sharing/` reading the Device database and preferences while joined, plus a small remembered mapping (board and Device player to Family name) so rejoin makes no duplicate.
3. Kept: review list after the first refresh following a join, and a "Bring device players" button in Manage board.
4. Kept: apply through existing paths (`SharingSession.record`, `choose` only where the board has no picture, `ReachedLevels.record`, a gear union that keeps existing choices).
5. Kept guards: skip rows the service would reject (keep them on Device and say so); under 13 writes only the picked name; an original-family phone takes only `recent` rows from `scores.db`.
6. Kept: unscored names only if `addPlayer` covers them cheaply (adults).

**Cut:** import endpoint, migration, receipts, journal, coordinator, capability marker, progress projection, effective-level display changes (no server work means nothing to show); departure protection; pending counts. **Deferred:** creation path, `FamilyAdmission` extraction, `MergePersistenceTest`.

**Owner ruled 2026-12-28** (Mailbox `ss-family-merge-mockups`, answer 0dbf1e38-fed2-4d45-967a-5b827deb7f1c): "Mockups: Approve" and "Gear and levels: B: sync them too (bigger)". So row 1 is kept whole, and this replaces the "no game-services work" line and the cuts that depend on it (the progress endpoint, migration, standings fields, removal and erasure cleanup are back in). The approved screens stand except the line "Gear and extra levels stay on this phone", which becomes wording that says they are shared. The server contract and the sync after ordinary play are being added in the amendment below.

## Amendment: gear and levels sync (owner ruled B)

This amends Chosen scope; where the two differ, this wins. The line "Gear and extra levels stay on this phone" is replaced, in the app and the mockup, by "Unlocked gear and reached levels are shared with Family." (text change only, no new mockup round). Baseline for both Validation sections: the pre-change build (9e314bb) has no import or gear/level sync path, so no players, items or levels move on join.

### Goal

Amend `dk-895d72e7` so each Family player shares the highest reached level and union of unlocked Store items across phones, at approved merge and after ordinary play. Equipment selection remains local to each phone.

Diagnosis: none (owner-requested extension of the approved feature).

### Placement

#### Game-services handoff

All paths relative to `C:/Users/dirty/projects/game-services/`. Its migration chain ends at 0011. Star Sling’s historical backend stays untouched.

| File                                                                                 | Responsibility                                                                                                                                                  |
| ------------------------------------------------------------------------------------ | --------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| `db/migrations/0012_family_progress.sql` — new                                       | One additive `family_progress` table keyed by `(board, canonical)`, board foreign key, checked reached level and bounded JSON ownership array. Initially empty. |
| `src/worker/familyProgress.ts` — new                                                 | Validate progress, perform guarded monotonic upsert, encode the shared progress fields.                                                                         |
| `src/worker/standings.ts` — new                                                      | Extract `standings` from `scores.ts` and extend its single query for progress. Continue using `scoreStore.ts` for board-zero routing.                           |
| `src/worker/index.ts`, `scores.ts`                                                   | Route the PUT and extracted read. Preserve score submission and legacy projections.                                                                             |
| `src/worker/moderation.ts`, `accounts/erasure.ts`, `scripts/cloudflare/moderate.mjs` | Delete matching progress during member removal, explicitly linked profile erasure and schema-aware operator removal.                                            |
| `scripts/cloudflare/deployment/data.mjs`, `rehearse.mjs`, `run.mjs`                  | Include progress in inventory, migration checks, populated rehearsal and deployment prerequisites, including accounts-off deployments.                          |

**Wire contract**

- `PUT /v2/progress`, existing installation bearer, current membership and accepted terms including board 0. Derive board from membership. Reject board selectors. Existing rate limits of 40 requests/device/minute and 120/IP/minute apply.
- Exact JSON body `{name, reachedLevel, ownedIds}`, maximum 1,024 UTF-8 bytes. Reuse `namedBody` normalization. Integer level 1–334 using `levelFor(maxScore)`. Array of 0–18 case-sensitive IDs from the current 18-item `StoreCatalog`, duplicates collapse. Keep the allowlist in `familyProgress.ts`. No equipment fields.
- Require an existing scored or `family_names` destination. In one D1 batch recheck membership, terms, removal and destination, merge maximum level and distinct item union against stored values, and return the committed result. Concurrent and repeated requests cannot lose progress. No new name, score, picture or roster slot.
- HTTP 200 `{name, reachedLevel, ownedIds}` with normalized name and sorted unique IDs. Existing no-store JSON errors `{error: status}`. Use 400 malformed or extra fields, 401 unknown bearer, 403 access or terms, 405 method, 409 destination absent, 410 tombstoned name, 413 size, 415 media type, 422 invalid name, level or catalogue data, 429 throttling and 503 unavailable.
- `GET /v2/scores?totals=1&roster=1` adds `reachedLevel` and `ownedIds` to both row types for accepted members, defaulting to `1` and `[]`. Preserve other reads, legacy board-zero access and score acknowledgements. No capability marker.
- Removal deletes progress in the existing tombstone batch. Erasure follows `profile_entries` only, before deleting links. Leaving or revoking membership preserves shared progress.

#### Android

Paths relative to `src/android/app/src/main/kotlin/com/dirtyredz/starsling/`.

| File                                                             | Responsibility                                                                                                                          |
| ---------------------------------------------------------------- | --------------------------------------------------------------------------------------------------------------------------------------- |
| `scores/ProgressApi.kt` — new                                    | PUT and optional standings-field codec through existing `WorkerTransport`.                                                              |
| `scores/FamilyProgress.kt` — new                                 | Compare and reconcile one scope’s local and remote progress. Own retry decisions.                                                       |
| `scores/ScoreApi.kt`, `ScoreRepository.kt`                       | Extend `Standing` with optional progress. Delegate reconciliation after final standings confirmation and ordinary score/picture merges. |
| `store/PlayerInventory.kt`                                       | Union ownership without changing selections. Include legacy equipped items.                                                             |
| `session/BoardStorage.kt`, `SharingSession.kt`                   | Bind reconciliation to the active storage and transport. Clear discarded Family progress and notify attached windows.                   |
| `session/PlayerSession.kt`, `GameViewModel.kt`                   | Trigger sharing on actual unlocks and newly reached levels. Refresh selected inventory and observable highest start after sync.         |
| `sharing/DeviceImport.kt` — approved import file                 | Apply approved Device progress to the mapped Family destination through the same local merge rules.                                     |
| `sharing/BoardScreen.kt`, `docs/mockups/family-merge/index.html` | Replace the approved sentence everywhere with “Unlocked gear and reached levels are shared with Family.”                                |

### Sequence

1. **A1 essential — Contract and persistence.** Agree the wire contract across repos. Game-services adds 0012, cleanup, rehearsal and deployment guards. Android can independently implement and test the codec, inventory union and reconciliation against that contract.
2. **A2 essential — Worker.** Implement PUT and standings projection. Preserve old clients and existing roster admission. Test the complete migration and Worker locally before deployment.
3. **A3 essential — Android.** Wire the approved import and ordinary play into one reconciliation path.
   - After approval, retain the chosen scope’s score, picture, mapping and adult `addPlayer` rules. Record the higher local level and union gear under the destination name. Refresh once after the batch.
   - On a new Store unlock or a level opening, persist locally first and request the existing coalesced `SharingSession.refresh()`. Keep foreground, completion, Scores entry and manual refresh triggers. No requests for equipment-only changes.
   - After verified standings, merge incoming progress into the latest scoped preferences. PUT only confirmed, visible destinations whose local level or ownership exceeds the remote values. Ignore implicit starter gear when comparing. Apply the response monotonically against current preferences. Serialize inventory read-modify-write with local equips. Never overwrite a newer selection.
   - The scoped `levels` and `backgrounds` preferences **are the pending state**. Recompute differences after restart or reconnect. A new player waits for their first accepted score or existing adult roster setup. Never invent a zero. Missing names suspend writes, 410 discards, 409 waits for fresh confirmation, and transient failures wait for the next normal trigger. Preserve local excess above level 334.
   - Missing progress fields or PUT 404/405 leave local progress intact and ordinary score/picture sync working. Stop progress PUTs for that refresh. No polling, receipts, journal or capability machinery.
   - Under 13, construct requests exclusively from the approved picked destination or confirmed Family identity. Never transmit a Device label or enumerate Device preferences during ordinary Family sync. Preserve the original-family `recent` import restriction and existing scope cancellation.
4. **A4 essential — Rollout.** The compatible Android client can build, test and ship before the endpoint, retaining local changes until the server catches up. Ship the unconditional sharing sentence with server availability. Game-services rehearses private exports, migrates staging, deploys and verifies staging, then repeats migration before Worker deployment in production. Preserve existing service switches. Worker rollback leaves 0012 intact. Confirm two-phone convergence before announcing shared progress.

### Tests

- **Game-services** — new `tests/worker/familyProgress.test.ts`; extend `tests/worker/{fixture,boards.test,contract.test}.ts` and `tests/worker/accounts/deletion.test.ts`. Cover board 0 and nonzero, scored and roster-only players, exact contracts and limits, simultaneous disjoint unions, lower retries, missing destinations, removal races, linked erasure, unrelated names and unchanged legacy reads.
- Extend `tests/cloudflare/{migrations,data,commands,cutover}.test.mjs` for empty and populated upgrades, unchanged existing inventories, pre-0012 operator compatibility and deployment refusal without 0012. Account fixtures already call the shared Worker fixture.
- **Android** — mirrored `src/android/app/src/test/kotlin/com/dirtyredz/starsling/` packages. Add `scores/FamilyProgressTest.kt`; extend `scores/ScoreRepositoryTest.kt`, `store/PlayerInventoryTest.kt`, `session/BoardStorageTest.kt`, `sharing/Under13Test.kt` and the approved `sharing/DeviceImportTest.kt`. Cover reopen, late replies, concurrent equips, no redundant PUT, missing fields, unsupported endpoint, throttling, scope retirement, picked-name provenance, gear-only changes and quitting immediately after a clear.

### Verification

Implementer runs the approved plan’s **Verification** commands unchanged, including both repositories’ complete fast gates, game-services `npm run migrate:local` and offline `npm run deploy`, and `dk check` in each repository.

Use `anu_sync` then `anu_run` for `fastCheck`, `androidDebug`, `androidTestApk`, `googleDebug` and `androidStaging`. **No local Gradle.** Retain the existing headless connected suite and Folkvangr upgrade checks. Fixture builds cannot establish online convergence.

Confirm the existing Store and level picker reflect refreshed ownership and unlocks without reopening the app. Preserve leaderboard labels, equipment choices and approved layouts.

### Validation

- Claim: Approved imports and subsequent ordinary Family play converge across phones without losing progress, changing another phone’s equipment or exposing typed child names.
- Metric: Counts of missing items, incorrect highest playable levels, changed equipment selections, duplicate players, resurrected removed progress and prohibited outbound names.
- Method: Independent `validator` under `agents/validator.md` extends the chosen-scope validation on two same-signer, online API 36 headless installs against an isolated game-services Worker and D1. Start with earned 0.1.30 history and an occupied six-player board. Acquire distinct gear on each phone and open a level beyond the completed best, then quit. Upgrade, approve merge and refresh both. Repeat with ordinary play offline, process death and reconnection, concurrent unlocks, a lost PUT reply, removal and rejoin. Inspect actual Store ownership, picker choices, private inventories and sanitized outbound child requests. Include an unscored adult-created player.
- Runs: 1 per SHA per deterministic scenario, 3 per SHA for concurrent writes.
- Target: All counts zero after successful refreshes on the upgraded service.
- Amended by the lead, 2026-12-28: the older-Worker scenario is dropped from this validation. The app ships only after production has the endpoint, and the 404/405 and missing-field fallbacks are covered by JVM tests. Approved by Skippy, 2026-12-28 about 8:38 PM CT (answer to a7080154-2776-419d-a4fb-30c7a4166aee): a validation-method line, not an owner-ask row.
- Baseline: nothing moves on join before this change (see the amendment).

### Docs

- Star Sling `docs/DECISIONS.md`, `FEATURES.md`, `PRIVACY.md` — shared ownership and reached levels, local equipment, child identity and retention.
- Star Sling `docs/ARCHITECTURE.md`, `GOTCHAS.md`, `STRUCTURE.md` — scoped reconciliation, offline retry by comparison, compatibility and module ownership. Supersede the installation-only Store description.
- Game-services `docs/API.md`, `ARCHITECTURE.md`, `GOTCHAS.md`, `STRUCTURE.md` — PUT, projection, catalogue limits, cleanup, 0012 rollout and module ownership.

### Open questions / assumptions

- Existing Family equipment wins. During initial import only, seed an unset slot from that phone’s Device choice. Subsequent sync shares ownership alone.
- The current 18 free items are the service allowlist. Future catalogue expansion requires a coordinated server update.
- The deliberate tradeoff is eventual convergence through existing refresh events. Unsent Family-only changes remain subject to the approved departure behavior. Device originals survive.
- All other chosen-scope cuts and deferrals stand. This amendment is based on read-only inspection. Builds, tests and independent measurements remain outstanding.

## Validation

- Claim: joining brings a phone's Device players, bests, pictures, reached levels and gear to a second member without duplicates, lowered bests or typed child names leaving the phone.
- Metric: counts of missing players, duplicates, lowered bests or levels, missing gear, lost Device records and prohibited outbound names.
- Method: two installs against a local Worker; earn progress on 0.1.30, upgrade, join, check the second install, leave and rejoin; one under-13 run with outbound capture.
- Runs: 1 per SHA.
- Target: all counts zero.
- Baseline: pending

This replaces the draft's Validation section further down.

## Owner asks (verbatim)

| #   | Owner's words (verbatim, with source)                                                                                                                                                                    | Slice  | Real-data acceptance check                                                                                                                                                                                                                           | Status |
| --- | -------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- | ------ | ---------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- | ------ |
| 1   | "when not on a family board its device, when on a family board everything on device is shared with family since the device joins the board" — owner, 2026-12-27, Mailbox note on the Device tab question | S1–S6  | Earn scores, unlock levels and equip gear on a phone before joining. Join an occupied Family board. A second installation sees the players and their progress. Leave, play locally and rejoin without losing progress or creating duplicate players. | kept   |
| 2   | "Ship now, old scores hidden; file merge-on-join as its own item (recommended)" — owner, 2026-12-27T23:12:14Z                                                                                            | S1, S6 | Upgrade an actual 0.1.30 installation with earned Device history. Confirm the earlier release remains unchanged and the new flow can bring that history into Family.                                                                                 | kept   |

**Approval gate:** Obtain owner approval of the phone mockups before building the UI. The second answer settled release sequencing. It does not require old scores to remain hidden in this feature.

## Goal

When a phone joins or creates a Family board, bring its existing Device players, earned bests, pictures, reached levels and Store collections into Family with informed consent. Preserve the original Device history independently, including across departure, retry and rejoin.

**Felt target.** “I joined my family and my game came with me.” An ordinary named player needs no retyping or replay. A solo player chooses their Family identity once. Another member can immediately continue from the imported progress after refresh.

**Familiar comparisons, from product knowledge:**

| App                           | Useful precedent                                                                         |
| ----------------------------- | ---------------------------------------------------------------------------------------- |
| Pokémon GO                    | Linking a sign-in method preserves the progress already earned.                          |
| Clash of Clans                | Existing and incoming progress require recognizable identity choices when they conflict. |
| Google Play Games cloud saves | A player can recognize which saved progress will survive a conflict.                     |

Star Sling can retain both collections and the higher best because its progress is largely cumulative. Avoid asking players to choose an entire winning save.

Diagnosis: none (dk-895d72e7 is a requested feature extending the intentionally separate Device and Family histories).

## Placement

Android paths below are relative to `src/android/app/src/main/kotlin/com/dirtyredz/starsling/`.

### Android

| File                                                                                    | Responsibility                                                                                                                                                                               |
| --------------------------------------------------------------------------------------- | -------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| `sharing/merge/DeviceSnapshot.kt` **new**                                               | Read a consistent, immutable inventory of Device players from the existing score, picture, remembered-name, level and gear stores. Preserve score evidence and distinguish no run from zero. |
| `sharing/merge/FamilyMerge.kt` **new**                                                  | Pure eligibility, identity matching, collision decisions and progress combination rules. No Android storage, Compose or HTTP.                                                                |
| `sharing/merge/MergeJournal.kt` **new**                                                 | Persist the private review, approved destinations and outstanding transfers across process death. Use one app-private atomic file, independent of disposable board caches.                   |
| `sharing/merge/MergeApi.kt` **new**                                                     | Encode and validate the Family import contract through the existing `WorkerTransport`.                                                                                                       |
| `sharing/merge/MergeCoordinator.kt` **new**                                             | Coordinate capture, approval, verified submission, acknowledgement and recovery. Keep this work out of `SharingSession`.                                                                     |
| `sharing/merge/MergeReview.kt` **new**                                                  | Phone-only review, destination choices, conflict explanation and incomplete-transfer feedback. Reuse existing picture art, `PagedPictures`, panels and actions.                              |
| `sharing/FamilyAdmission.kt` **new**                                                    | Extract the code-entry and consent panels from `BoardScreen.kt`. Own the phone's admission copy and the shared rules presentation.                                                           |
| `sharing/BoardScreen.kt`                                                                | Retain page navigation, management, removal and departure. Host admission and review within the current grown-up gate.                                                                       |
| `sharing/BoardApi.kt`                                                                   | Preserve `admit` and membership recovery. Read `createEnabled` and support the existing gated creation contract.                                                                             |
| `sharing/BoardStore.kt`                                                                 | Represent the membership capability and expose an explicit Device-source classification using the existing history rules.                                                                    |
| `session/BoardStorage.kt`                                                               | Supply coherent reads of the current Device stores. Keep responsibility for cache retirement.                                                                                                |
| `session/SharingSession.kt`                                                             | Integrate admission, scope changes, refresh, consent invalidation and departure with the coordinator. Retain the existing write lock and network lifecycle.                                  |
| `players/PlayerName.kt`, `players/profiles/PhonePlayerSettings.kt`                      | Extract the existing round-trip-safe recovery of a name from a progress key into `PlayerName`; reuse it for home selection and snapshot enumeration.                                         |
| `scores/ScoreApi.kt`                                                                    | Decode the optional Family progress projection alongside scored and unscored standings.                                                                                                      |
| `scores/ScoreRepository.kt`                                                             | Apply the received progress through a scoped callback during the existing standings merge. Leave ordinary score submission unchanged.                                                        |
| `scores/FamilyProgress.kt` **new**                                                      | Apply monotonic Family progress to scoped levels and inventory, respecting existing local equipment choices.                                                                                 |
| `store/PlayerInventory.kt`                                                              | Add collection union and initial equipment persistence using existing stable IDs and legacy background preferences.                                                                          |
| `session/PlayerSession.kt`, `session/GameViewModel.kt`                                  | Refresh selected inventory after import and expose the effective reached level for each displayed player.                                                                                    |
| `scores/PhoneStandings.kt`, `scores/LeaderboardScreen.kt`, `players/BoardPlayerList.kt` | Use effective reached levels in existing level labels. Show outstanding import feedback on phone Family scores only.                                                                         |
| `settings/SharingControls.kt`                                                           | Update the description of what the online switch controls.                                                                                                                                   |
| `docs/mockups/family-merge/index.html` **new**                                          | Owner-review gallery using the shipped phone flow and actual screen captures.                                                                                                                |
| `scripts/android/perfect-tests.ps1`                                                     | Register the additional connected persistence test in the exact expected-case list.                                                                                                          |

Keep `StarSlingApp.kt`, the combined home, gameplay, account saves, vendored game-services library and FCC tile untouched. Reuse `BoardScreen` inside `Screen.Boards` and the existing Family picker primitives. No new top-level navigation destination or Android score schema.

**Structural tradeoff.** `SharingSession` remains the application-wide owner of membership and storage transitions. Extracting the import lifecycle and admission UI prevents it and `BoardScreen` from accumulating a second persistence or presentation subsystem. Keep every file below approximately 800 lines.

### Separate handoff — game-services

All following paths belong to `C:/Users/dirty/projects/game-services/`. Its engineer owns implementation, migration, operational checks, rollout and rollback.

| File                                                                                                      | Responsibility                                                                                                                                               |
| --------------------------------------------------------------------------------------------------------- | ------------------------------------------------------------------------------------------------------------------------------------------------------------ |
| `db/migrations/0012_family_progress.sql` **new**                                                          | Add Family progress keyed by board and canonical name, plus durable idempotency receipts. Confirm the next available migration number before implementation. |
| `src/worker/familyImport.ts` **new**                                                                      | Validate a single import, enforce membership and consent preconditions, and execute the atomic mutation.                                                     |
| `src/worker/familyProgress.ts` **new**                                                                    | Validate catalogue IDs, combine progress, project it into standings and own removal statements.                                                              |
| `src/worker/index.ts`                                                                                     | Route the new request and opt-in standings projection through existing access controls.                                                                      |
| `src/worker/names.ts`, `scoreStore.ts`, `pictures.ts`, `roster.ts`                                        | Extract reusable guarded mutation statements from existing publication paths. Keep board-zero score routing exclusively in `scoreStore.ts`.                  |
| `src/worker/scores.ts`                                                                                    | Include progress on the requested standings projection. Preserve historical score contracts.                                                                 |
| `src/worker/moderation.ts`, `src/worker/accounts/erasure.ts`, `scripts/cloudflare/moderate.mjs`           | Remove matching progress and prevent stale imports from resurrecting removed identities. Preserve existing account ownership boundaries.                     |
| `scripts/cloudflare/deployment/data.mjs`, `scripts/cloudflare/rehearse.mjs`, `scripts/cloudflare/run.mjs` | Extend schema detection, inventory, populated-data rehearsal and deployment prerequisites for the additive migration.                                        |
| `docs/API.md`, `STRUCTURE.md`                                                                             | Document the Family contract and ownership.                                                                                                                  |

Star Sling's `src/worker/` and `db/migrations/` are historical copies ending at 0007. The operated service already contains migrations through 0011, including personal progress and World changes. **Do not implement a second backend here.**

### Separate handoff — API contract

Keep registration, code check, membership, terms, invitation, creation and leave contracts intact.

| Operation                                     | Contract                                                                                                                                                                                                           |
| --------------------------------------------- | ------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------ |
| `POST /v2/board/import`                       | Authenticated, one player per request, JSON, existing 1,024-byte limit. Body shape `operation, expectedBoard, termsVersion, mode, name, run?, pictureId?, reachedLevel, ownedIds, background, launcher, balloons`. |
| `mode`                                        | `new` requires an available canonical name. `combine` requires a currently listed destination explicitly approved on the phone.                                                                                    |
| `run`                                         | Optional `{score, durationMs, timingVersion, startLevel}` using timing 6 and existing `validCarried` checks. Omission means no earned score to publish.                                                            |
| Success                                       | HTTP 200 with `operation, board, name, score, pictureId, reachedLevel, ownedIds, background, launcher, balloons`. Nullable score represents an unscored player.                                                    |
| `GET /v2/scores?totals=1&roster=1&progress=1` | Existing scores and roster arrays with optional progress fields on each row and a top-level `progressVersion: 1` capability marker. All earlier response shapes remain compatible.                                 |

- Derive authorization from the installation bearer. `expectedBoard` is a precondition, never a board selector. Require current terms even on board 0. Reject board query parameters as today.
- Keep the existing NFC/lowercase identity, name policy, 32-name union limit, removal barrier, rate limits and no-store responses. Preserve existing adult-only unscored player setup rules.
- Validate pictures 0–17, reached levels 1–334, stable catalogue IDs and equipped-item ownership. Retain full values locally above sharing ceilings. Never fabricate a capped score or timing evidence.
- Apply the score maximum, roster visibility, picture, progress and receipt in one guarded D1 batch. A failed precondition changes nothing.
- Key receipts by installation, board and immutable operation UUID. Record the request fingerprint and result. Identical retries return the acknowledged result. Different content under the same operation returns 409. Recheck membership and removal before replaying any receipt. Bound retained receipts and document expiry. An expired receipt requires fresh standings reconciliation before retry.
- Return distinct machine-readable reasons for 409 capacity, occupied destination, changed destination and operation mismatch. Use 410 for removal, 422 for policy rejection, 400 for invalid evidence, 401/403 for access, 429 for throttling and 5xx for retryable service failure.
- No account requirement, ownership claim, World publication, typed Device label field or device-age upload. Android retains its existing age enforcement. A child's payload can be constructed only from an independently picked Family identity.

### Screen inventory

| Screen or state                                                                | Approval scope                                                                                                                     |
| ------------------------------------------------------------------------------ | ---------------------------------------------------------------------------------------------------------------------------------- |
| Phone Online options, join-code step                                           | **Changed** — remove the obsolete promise of separate scores and explain the upcoming transfer.                                    |
| Phone rules and consent                                                        | **Changed** — explain shared progress, who can use it, retention after leaving and child naming.                                   |
| Phone transfer review                                                          | **Changed** — new inline state for ready players, identity choices, conflicts and retained local exceptions.                       |
| Phone Family scores                                                            | **Changed** — short pending/completion feedback and effective level values. Preserve podium, rows and scrolling management button. |
| Phone Manage board and Leave Family                                            | **Changed** — resume incomplete transfers and explain what stays on each side.                                                     |
| Phone sharing switch                                                           | **Changed** — descriptive copy only.                                                                                               |
| Phone creation, where explicitly enabled                                       | **Changed** — use the same consent and review. No production creation control while Family remains join-only.                      |
| Device-age question and grown-up arithmetic                                    | **Unchanged**                                                                                                                      |
| Combined phone home, Device scores, regular Family nickname and picture picker | **Unchanged**                                                                                                                      |
| Level picker, Store, gameplay, pause, Game complete and replay                 | **Unchanged**                                                                                                                      |
| Settings navigation, guide, updater, account and recovery screens              | **Unchanged**                                                                                                                      |
| Wall player list and wall Scores                                               | **Unchanged** layout and interactions. Existing level labels consume corrected data.                                               |
| Wall hub, board launch, idle exit, FCC tile                                    | **Unchanged**                                                                                                                      |

Mock up only the Changed states. Include an empty phone, one ordinary player, anonymous solo progress, child selection, duplicate name, full board and interrupted transfer. Do not redraw gameplay or the approved home.

## Sequence

### S1 — essential — Agree the experience and prototype the rules

1. Produce the phone gallery before UI implementation. Obtain owner approval for the changed states, especially identity matching and departure wording.
2. Prototype `DeviceSnapshot` and `FamilyMerge` against real, privately captured Device histories and actual Family standings, with no writes or network publication.
3. Demonstrate the resulting player mapping and progress on an ordinary phone, an upgraded phone and an Under-13 phone. Establish the original values before hardening persistence or transport.

Use the shipped **Chosen scope** of `star-sling-combined-home-build.md`. Its superseded body describes a reserved solo store that does not exist. The installed app uses ordinary canonical `player`, indistinguishable from someone who typed Player.

### S2 — essential — Establish the Device snapshot and matching rules

Capture under the session write lock before replacing Device storage. Drain active saves and refreshes. Use the same snapshot for the review and approved transfer.

Enumerate all eligible keys from `shot_bests`, remembered players, pictures, reached levels and inventory preferences. Preserve display spelling, real zeroes, duration, start level, chosen picture, highest opened level, owned IDs and equipment. Deduplicate by canonical key.

Exclude personal UUID saves, remote-only cached Family rows, removed or unavailable names and retired score formats. Remembered-only players can become unscored roster entries under the existing setup rules. Never manufacture a zero. A completely empty default `Player` creates nothing.

| Situation                                                   | Required result                                                                                                                                                                                                               |
| ----------------------------------------------------------- | ----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| Valid named Device player, destination unused               | Propose that name and original picture. One bulk confirmation covers all ready players.                                                                                                                                       |
| Same canonical name on another phone or existing board      | Show both progress summaries. Offer **Combine** or a different permitted Family identity. Never infer ownership from spelling.                                                                                                |
| Canonical `player`, including ambiguous historical spelling | Require a Family identity. Never automatically publish the solo fallback.                                                                                                                                                     |
| Under 13                                                    | Identify local histories privately by picture, best and level. Require an explicit catalogue picture name or a freshly returned board player. Never derive an outgoing name from Device text, including a coincidental match. |
| Rejected nickname                                           | Offer a permitted replacement. Keep the original unchanged.                                                                                                                                                                   |
| Full board                                                  | Existing destinations remain usable. Retain unmatched players locally for later review.                                                                                                                                       |
| Removed destination                                         | Block replay and automatic reassignment. Require a new, independently approved destination.                                                                                                                                   |
| Unscored child or teen requiring a new roster entry         | Retain progress for selection of an existing player or adult-created roster entry. Preserve adult-only setup.                                                                                                                 |
| Unshareable score or missing timing evidence                | Retain the original, explain the exception and transfer independently eligible progress.                                                                                                                                      |

For a confirmed combination, keep the higher earned best, the higher reached level and the union of owned items. Keep the established Family spelling, picture and equipment. Seed missing choices from Device. Never add scores together. Require explicit confirmation before mapping two local players into one destination.

Use `Installation.age` during admission because `pickedNamesOnly` becomes true only after membership activates. Retain `SharedNamePolicy.allowedOn` and `SharingSession.canPlay` as the normal play guards.

**Legacy storage:** classify fresh `scores.db` and detached `local.db` using `Installation.scoreHistory`. An attached legacy `scores.db` may already contain board-zero data. Never export its remote history to another board. For an adult or teen entering its existing board-zero store, avoid self-copy and duplicate submission. Preserve the existing detachment rules. Under-13 Family always opens `board-<id>.db`, including board 0. Any permitted Device snapshot occurs before that transition.

### S3 — essential — Separate game-services handoff and vertical prototype

The game-services engineer implements the contract in Placement.

1. Exercise one earned player through the new endpoint against an isolated, migrated service with a second authenticated installation.
2. Demonstrate the complete result through the opt-in standings read, including a reached level exceeding the score-derived level and a nondefault collection.
3. Add transactional collision handling, receipts, limits, removal, erasure and compatibility coverage.
4. Rehearse the migration against a protected populated export. Compare all existing Family data digests and account/World records. The new tables begin empty.
5. Game-services alone authorizes migration and Worker rollout. Deploy service capability before releasing Android.

Do not flip production sharing to `on`. Creation can be exercised in an isolated game-services environment with creation enabled and accounts off. The current `family` mode stays invite-only.

### S4 — essential — Connect admission, consent and durable transfer

Extract admission panels and introduce the coordinator. Route `SharingSession.checkCode`, `enter`, `verifyUpgrade` and the gated create path through one admission result.

1. Preserve code checking as a terms-only request. No board identities or Device progress travel with the code.
2. Explain the transfer before redemption. Keep membership consent distinct from approval of the player mapping.
3. Persist the private snapshot before changing scope. After successful membership verification and accepted terms, fetch the actual roster and capability marker.
4. Present ready players together. Resolve exceptional identities through the approved inline review. Allow **Later** without deleting the snapshot or blocking Family use. No transfer begins until approval.
5. Persist approved operations before sending. Bind each to the installation, board, age, terms, local source identity and immutable payload. Send sequentially through the current `BoardScope`, outside storage transactions.
6. Apply verified acknowledgements individually. Refresh standings once after the batch. Show actual completed and remaining counts. Never report completion based solely on membership success.
7. Reuse `admit` for lost join/create replies. A recovered membership, ordinary foreground check, terms renewal, toggle or age correction never constitutes transfer consent.
8. Offer the same review from Manage board for phones joined before this release. Recover their isolated Device history through a dedicated private capture path. For Under-13 installations, prepare that snapshot only in Device scope, with the existing sharing-off transition available for capture. Never attach Device databases to the child Family scope.

A service lacking `progressVersion: 1` leaves the transfer pending and explains that sharing progress is unavailable. Do not fall back to independent score and picture POSTs.

### S5 — essential — Make imported progress usable and recoverable

Integrate the standings projection into `ScoreRepository.refresh` and the `BoardStorage` associated with that request.

- Persist reached levels using `ReachedLevels.record`. Union collections using `PlayerInventory`, preserving old background formats and existing local choices. Seed imported equipment where no local Family choice exists.
- Refresh `PlayerSession`'s cached inventory when the selected player changes through sync. Compute effective level consistently for the picker and existing score labels. Never mark imported remote players as locally played recents or overwrite an explicit primary.
- Keep score and picture edits made during refresh. Apply acknowledgements only to the exact operation and active scope. A newer local change survives an older reply.
- Preserve the existing phone home and Family picker. A transferred identity is selectable through Family scores, including an unscored roster entry.

| Event                                          | Required behavior                                                                                                                                                   |
| ---------------------------------------------- | ------------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| Offline before admission                       | Keep Device active and unchanged. Explain that connection is required. Never invent membership or queue a code indefinitely.                                        |
| Connection lost after admission                | Keep verified Family access, private snapshot and approved pending operations. Resume on foreground, Family scores entry or Refresh.                                |
| Timeout, process death or lost acknowledgement | Recover journal, verify membership and replay the same operation. One board player and one effective mutation.                                                      |
| 429 or transient service error                 | Retain work. Respect throttling and retry on a later existing sync trigger. No polling loop.                                                                        |
| 409, 410 or 422                                | Stop that player's automatic retry. Explain the actionable reason and preserve independent players' transfers.                                                      |
| Sharing off, missing age, changed age or terms | Stop requests immediately, invalidate incompatible approvals and require renewed review before sending.                                                             |
| Leave or revoked membership                    | Cancel and drain transfers before retiring the board cache. Preserve Device history. Never send remaining work to another board.                                    |
| Rejoin same board                              | Read fresh standings, recover the prior approved destination where still eligible and compare current progress. Transfer only uncovered improvements after consent. |
| Join different board                           | Start from Device history and fresh consent. Never copy the previous board cache, destination choices or remote progress.                                           |

Protect voluntary departure against discarding unresolved Family writes. Attempt sync first and explain remaining work if it cannot complete. Keep imported Device originals intact regardless of departure. Preserve existing access-revocation and moderation boundaries.

### S6 — essential — Upgrade, compatibility and release evidence

Exercise in-place upgrades, repeated joins, recovery and two-device concurrency. Confirm the game-services migration and client compatibility evidence before Android release.

Update living docs and the connected test whitelist. Keep release signing and deployment outside this change.

## Tests

Android JVM tests belong under `src/android/app/src/test/kotlin/com/dirtyredz/starsling/`.

| Test file                                                                               | Coverage                                                                                                                                                                        |
| --------------------------------------------------------------------------------------- | ------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| `sharing/merge/DeviceSnapshotTest.kt` **new**                                           | Multiple players, canonical duplicates, genuine zero, no turn, retired histories, picture-only, level-only, gear-only, legacy sources, absent timing and ceiling overflow.      |
| `sharing/merge/FamilyMergeTest.kt` **new**                                              | Higher/lower/tied bests, reached-level maximum, collection union, equipment precedence, anonymous Player, same-name ambiguity, approved aliases and repeated combinations.      |
| `sharing/merge/MergeJournalTest.kt` **new**                                             | Restart before and after acknowledgement, partial completion, immutable operations, board changes, age invalidation and expired receipts.                                       |
| `sharing/merge/MergeCoordinatorTest.kt` **new**                                         | Offline admission, lost join response, membership recovery without permission, stale scope, cancellation, throttle, terminal errors, rejoin and unavailable backend capability. |
| `sharing/Under13Test.kt`, `BoardTest.kt`, `BoardBackTest.kt`                            | Picked-name provenance, exact outbound identity, rejected typed sentinel, board 0, enabled creation, membership recovery and Back behavior.                                     |
| `session/BoardStorageTest.kt`, `players/profiles/PhonePlayerSettingsTest.kt`            | Source classification, original history preservation, correct preference suffixes, scoped primary and safe key recovery.                                                        |
| `scores/ScoreRepositoryTest.kt`, `ReachedLevelsTest.kt`, `store/PlayerInventoryTest.kt` | Progress projection, late responses, local edits, gear ownership, legacy preferences and effective levels.                                                                      |
| `scores/FamilyControlsTest.kt`, `StandingsLayoutTest.kt`                                | Preserve Family-only scores, phone management placement and wall layout.                                                                                                        |

Add `src/android/app/src/androidTest/kotlin/com/dirtyredz/starsling/sharing/merge/MergePersistenceTest.kt`. Exercise actual SQLite and preferences, process-level reopening, real zero, equipment, departure and rejoin. Register its method in `scripts/android/perfect-tests.ps1`.

**Game-services tests:** add `tests/worker/familyImport.test.ts`. Extend `tests/worker/fixture.ts`, `tests/worker/boards.test.ts`, `tests/worker/contract.test.ts`, `tests/worker/accounts/accountFixture.ts` and `tests/worker/accounts/deletion.test.ts`. Cover both score tables, old clients, unscored roster visibility, concurrent last-slot requests, stale actions, duplicate operations, atomic failure, removal, erasure and invalid catalogue/timing inputs.

Extend `tests/cloudflare/{migrations,data,commands,cutover}.test.mjs` for migration history, populated rehearsal, operator removal and deployment gates.

Synthetic tests establish invariants. Owner acceptance requires earned gameplay and actual independent member installations.

## Verification

The implementer must run these checks. **No local Gradle. Never run Gradle on Valhalla.**

**Star Sling fast gate**, from the repository root with Node 22.22.1 and populated cache, in order:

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

Here `npm run deploy` performs the repository's offline bundle check only. No live Worker operations.

**Android:** use `anu_sync` and `anu_run` on the committed revision with JDK 21 and SDK 36. Run `fastCheck`, `androidDebug`, `androidTestApk`, `googleDebug` and `androidStaging`.

Run the updated connected suite in the dedicated ANU checkout with the API 36 headless image and no competing Android job.

```powershell
powershell -NoProfile -ExecutionPolicy Bypass -File .\scripts\android\perfect-tests.ps1 -Direct
```

On Folkvangr, use same-signer ANU-built APK paths:

```powershell
scripts/android/upgrade-check.ps1 -Old <0.1.30.apk> -New <candidate.apk>
scripts/android/upgrade-check.ps1 -Old <0.1.30.apk> -New <candidate.apk> -Break
```

Require normal success and deliberate corruption failure. Fixture mode cannot verify online sharing.

**Game-services engineer**, from that repository:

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

Verify the candidate visually against approved mockups. Check entry, review, connection loss, partial completion, resumed sharing, departure, combined home and unchanged Game complete. Use a disposable wall-mode emulator for passive layout checks. Never operate the household wall board during use.

## Validation

- **Claim:** Joining or creating a Family board makes the phone's eligible existing players and progress usable by another member without losing Device history, duplicating players or exposing prohibited names.
- **Metric:** Missing eligible players, duplicate canonical destinations, lowered bests or reached levels, missing owned items, incorrect equipment, lost Device records, prohibited outbound names and unnecessary replayed turns, all measured as counts. Also record identity prompts for ordinary named players.
- **Method:** Independent `validator` following `agents/validator.md`. Pin the pre-change SHA before developer dispatch. Use same-signer ANU-built online APKs on two independent headless API 36 installations and a real isolated game-services Worker with migrated D1. Obtain the environment through game-services. Use a third installation for passive wall-mode inspection. Record screenshots, UI dumps, sanitized request evidence and before/after private storage inventories.
  1. On the baseline APK, earn progress through actual gameplay. Include a real zero, a cleared level, an unfinished higher level, changed equipment, gear obtained before a completed run and an older multi-player installation. Preserve those installations for candidate upgrades.
  2. Establish an occupied board containing at least the six-player scale recorded in `dk-4718ee96`, including an independently earned higher best and a matching name with different spelling. Join through a real invitation. Exercise the same flow through creation in an isolated creation-enabled environment.
  3. Refresh the second member. Open transferred players, inspect their levels and collections and continue playing. Compare the result to the independently captured source and destination values.
  4. Interrupt connectivity before redemption, after redemption and after a committed import before acknowledgement. Kill and reopen the app. Retry, leave, improve Device progress and rejoin. Repeat with simultaneous same-name submissions and a board filled to 32 through normal application actions.
  5. On a child installation with a distinctive previously typed name, join boards 0 and N. Select a picture identity and a board-returned player. Capture requests with a positive control. Change age, interrupt transfer and reconnect. Verify the typed source never appears in outbound traffic or another member's data.
  6. Compare the original Device history after departure, a different-board join, removal and lost access. Capture the unchanged wall presentation without household-board input.
- **Runs:** One per SHA for each deterministic scenario. Repeat the concurrency scenario three times per SHA.
- **Target:** Zero missing eligible transfers, duplicate destinations, reduced maxima, lost items or Device records, unauthorized publications and required replayed turns. Zero retyping for ordinary eligible named players. Every blocked transfer has a visible reason and recoverable original. All existing screen approvals remain intact.
- **Baseline:** pending

## Docs

- `docs/DECISIONS.md` — record approved merge-on-join, consent, identity conflict policy, progress precedence and retained Device originals.
- `docs/FEATURES.md` — explain review, child choices, shared progress, offline recovery, departure and rejoin.
- `docs/ARCHITECTURE.md` — document snapshot ownership, journal lifecycle, scoped application and the game-services contract.
- `docs/GOTCHAS.md` — document ordinary `Player` ambiguity, mixed legacy history, genuine zero, age enforcement, immutable retries and service compatibility.
- `docs/PRIVACY.md` — distinguish Family progress sharing from optional personal account saving and describe retention after leaving.
- `STRUCTURE.md` — add `sharing/merge/`, Family progress application and mirrored tests to the enforced layout.
- `CLAUDE.md` — update the connected-suite case count and retain the ANU-only and backend-ownership rules.
- Game-services `docs/API.md` and `STRUCTURE.md` — record import semantics, progress projection, compatibility, migration and cleanup ownership.

## Open questions / assumptions

- **Consent and conflict UX.** Plan under one bulk confirmation for eligible players, with explicit choices for anonymous, ambiguous or conflicting identities. Owner approval of the mockups settles the presentation before build.
- **Meaning of progress.** Include reached levels, owned Store items and equipped choices alongside scores and pictures. Exclude account records, credentials, settings, sound preferences and transient level selection. Personal saves retain their separate consent and ownership.
- **Transfer direction.** Copy Device progress into Family. Family progress remains on the board after departure. There is no automatic reverse copy of other members' histories into Device. Subsequent ordinary play retains its existing score and picture sync. Continuous cross-device synchronization of later Store edits is a separate capability.
- **Creation.** The December 28 combined-home decision keeps production Family join-only. Implement the creation-compatible admission path and validate it where the service permits creation. Opening creation publicly requires a separate owner decision.
- **Legacy ambiguity.** Preserve mixed original Family history instead of guessing which historical remote records belonged to the phone. Surface any unresolved local candidates for review. Never silently publish another board's history.
- **Repository evidence.** The inspected checkout is `c6c3468`, differing from `008875f` only in two Docket status files. `dk show` reported that it could not recognize the worktree, so the ticket body was read directly. Its waiting-on-release wording is superseded by the supplied owner sequencing answer and shipped 0.1.30 evidence. No files were changed, builds run or tests executed.
