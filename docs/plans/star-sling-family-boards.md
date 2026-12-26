## Owner asks (verbatim)

Sources: **A** = `docs/plans/star-sling-accounts.md`, matching row number. **P** = `docs/plans/star-sling-private-boards.md`. The 2026-12-25 Mailbox answers supersede the earlier approval flags.

| # | Owner's words (verbatim, with source) | Slice | Real-data acceptance check | Status |
|---|---|---|---|---|
| 1 | “This acct thing needs to be planned properly assuming a work wide audience.” — A1 | F1–F3, later releases | Two households play independently under identical names. | kept |
| 2 | “A person can play locally but needs an acct Google play to join the world eye and preserve their scores,” — A2 | F2, releases 2–3 | Offline turn survives restart. Later verify both account routes and World. | kept |
| 3 | “an acct recovery section is needed.” — A3 | Release 2 | Recover actual saved players on a replacement phone. | kept |
| 4 | “I had lorelei install star sling and typed her name in and it recognized her previos account. Which I am glad it did but it needs to not do that in the future” — A4 | F1–F3 | Lorelei retains family history. An unrelated phone typing her name receives none. | narrowed — owner OK 12-25 |
| 5 | “Join code per board; anyone on it can play any name on it” — A5 | F1–F2 | Join, select an existing player and improve their shared best. | kept |
| 6 | “Typed names on private join-code boards (filter, report/hide, board owner can remove names, parent switch); a themed word-builder on any worldwide board.” — A6 | F1–F2, release 3 | Exercise every private control against a played nickname. World naming follows later. | kept |
| 7 | “Age restrictions apply to the device. Player names have no age classification. Adding a child's name on an adult's device leaves the device's status unchanged.” — A7 | F2 | Add a player and restart. Device age remains unchanged. | kept |
| 8 | “A device identified as under 13 may join private family boards, but is excluded from the worldwide leaderboard, even when signed in.” — A8 | F2, release 3 | Join and play Family on an under-13 device. No World access. | kept |
| 9 | “World access requires sign-in. Local play works immediately without sign-in.” — A9 | F2, release 3 | Complete a fresh offline turn without an account prompt. | kept |
| 10 | “Each device supports multiple players. Account recovery restores all players on that account, with their scores and progress.” — A10 | F2, release 2 | Alternate between actual players. Later recover all saved players together. | kept |
| 11 | “A private board belongs to all its members. Multiple accounts and local-only players can share it. The server should retain the shared board data so any authorized member can recover it, even when the original creator is unavailable. This applies to shared board data only.” — A11 | F1–F2, release 2 | Creator leaves. Another member restores the played roster to a new device without personal saves. | kept |
| 12 | “All members have equal powers” — A12 | F1–F2 | A joining member issues codes, reports and removes names. | kept |
| 13 | “Board continues for the other members” — A13 | F1, release 2 | Creator leaves or is revoked. Other members continue playing and inviting. | kept |
| 14 | “Any device currently on the board; a new device rejoins with a code from another member” — A14 | F1–F2 | Rejoin through a surviving member's code. | kept |
| 15 | “Their entries leave the board; the board stays” — A15 | F1–F2, release 2 | Remove a played entry and its picture. Other entries remain. Verify account deletion later. | kept |
| P1–3 | “leaderboards,” “security,” “how do devices/players have their own leaderboards with each other” — P1–3 | F1–F3 | Exchange earned scores within a board and verify isolation from another installation. | kept |

## Chosen scope

Lead decision after the plan trimmer, 2026-12-25. It overrides the sections below. No Owner asks row is cut or narrowed.

**Kept**
- Integrate `cb821ba` once onto the released v0.1.10, keeping its Settings, audio and updater.
- Worker, no 0007: remove the owner-only checks and `owner` response fields (board 0 has no owner after migration); `BOARD_SHARING` is `off | family | on` (`family` allows join and invite, not create); add the non-consuming code check; tests for equal powers, creator departure, unjoined 403, create refused, single use.
- Android: remove owner UI; approved join and privacy screens (the existing-name panel is guidance only, with no name lookup before joining); per-device age band; name-free unhide with a JVM test (`dk-963d16f1`, Diagnosis: none, the cause is visible in `LeaderboardScreen.kt` and the validator reproduced it).
- Unreviewed devices are removed from board 0 by a small `unadmit` in `moderate.mjs`; reviewed devices are simply members.
- Rehearsal: root and ANU gates; apply 0006 under the old Worker once; one in-place upgrade from v0.1.10; legacy sync for the versions installed on family devices; independent validator (candidate join time, three runs), review and sign-off.
- Cutover: D1 bookmark and snapshot of devices and names; apply pinned 0006; compare members with the approved list (owner step; ask Skippy "ready" first); deploy in `family` mode; check one allowed and one denied path; then ship the APK and have the owner confirm the family data, including the `nolo` picture.

**Score preservation gate (row 16; overrides the cuts below on rollback)**
- Before the live 0006: D1 Time Travel bookmark plus a full production export to a private gitignored location (`.tmp/private/`), never to staging. Record row counts and per-name bests and pictures before and after. Any mismatch means immediate rollback.
- Rollback is tested in the rehearsal. Cut over in a quiet window; after any restore, compare against the export and re-apply any higher best written in between.
- App upgrades install over the old app on every family device, wall board included. No reinstall or clear-data steps.

**Cut** (nothing has failed that needs them): 0007 and membership generation; maintenance mode and drain; legacy bridge and retirement window; full historical-client device matrix; new name filter and error statuses; lifecycle-race test suite; extra closure drills (rollback itself is tested; never redeploy the unrestricted Worker over migrated data); FCC broker additions beyond 0006, member list and device removal.

**Deferred to Docket:** picture-only roster sync; write blocking when sharing is off; module extractions; removal log and 30-day undo.

## Goal

Ship the amended family boards from `work/dk-14706238/s2d` (`cb821ba`) on top of released v0.1.10, with invitation-based membership, equal powers, preserved family history and immediate private local play. Keep external board creation closed.

Diagnosis: none for the feature changes (settled product amendments).

**`dk-963d16f1` evidence gate:** `../.worktrees/star-sling/s2-evidence-1225/report.md` records the failure. No diagnosis or challenge report was found. Obtain the diagnosis and independently UPHELD challenge before advancing the bug fix within F2. The validator report supplies the reproduction.

## Placement

`W` = `src/worker/`. `A` = `src/android/app/src/main/kotlin/com/dirtyredz/starsling/`. Paths below are relative to those roots where indicated.

| Slice | Files and responsibility |
|---|---|
| F1 | `db/migrations/0006_private_boards.sql` unchanged. New `0007_family_membership.sql` for reviewed legacy eligibility, membership generation and reconciliation. Retain existing board/name keys and tables. |
| F1 | `W/index.ts`, `access.ts`, new `sharingPolicy.ts` for routing, authentication and service modes. `boards.ts`, extracted `invitations.ts` for membership and codes. `moderation.ts`, `names.ts`, `scores.ts`, `pictures.ts`, new `roster.ts` for equal authority, guarded writes and complete member inventory. |
| F1 | `scripts/cloudflare/{moderate,staging}.mjs`, `wrangler.toml` for safe operations and independently selectable modes. Retain S2's root `package.json`, `knip.json` tooling changes. |
| F2 | `A/sharing/{BoardApi,BoardStore,BoardScreen}.kt`, new `DeviceAge.kt`, `JoinScreen.kt`, `ManageBoardScreen.kt`. Separate device preferences, joining and management from navigation. `A/settings/{SharingControls,SettingsHost,SettingsScreen,SettingsRoute}.kt` integrates with v0.1.10 Settings. |
| F2 | `A/session/{SharingSession,GameViewModel,StarSlingApplication}.kt`, `A/scores/{ScoreApi,ScoreRepository,ScoreStore,ScoreSchema,BoardNames}.kt`, extracted `scores/WorkerTransport.kt`, `players/{PictureRepository,PictureStore,SharedNamePolicy}.kt`. Own scope transitions, transport, inventory and local persistence. |
| F2 | `A/StarSlingApp.kt`, `players/{NameScreen,PicturePicker}.kt`, `scores/LeaderboardScreen.kt`, `results/ResultScreen.kt`, `play/PlayScreen.kt` for approved navigation and scoped play. Retain S2 application registration and staging build changes in `src/android/app/src/main/AndroidManifest.xml` and both Android `build.gradle.kts` files. |
| F3 | `scripts/android/measurement.mjs`, `docs/plans/star-sling-s2-device-validation.md`, `src/android/app/version.properties`. Extend historical measurement and advance the direct-release version. Retain main's existing `anu.commands.json` staging definition. |

## Sequence

**Two implementation slices and one release gate.** Integrate S2d once into the post-v0.1.10 tree. Do not replay its constituent branches or restore its older version, Settings and audio files.

| Order | Slice | Files | Real-data acceptance | Fast gate | Parallelism |
|---|---|---|---|---|---|
| 1 | F1 **essential** — Worker and cutover controls | F1 above | Reviewed phone and wall retain shared history. A joining member exercises every power after creator departure. Unjoined writes fail. | Worker/root gate | Parallel with F2 after agreeing the wire contract |
| 1 | F2 **essential** — Android membership, safety and approved screens | F2 above | Fresh, upgraded and replacement devices complete real turns. Device and Family histories remain separate. Hidden names have zero displays after restart. | ANU `fastCheck`, `androidDebug`, `androidStaging` | Parallel with F1. Bug fix awaits its challenge |
| 2 | F3 **essential** — Independent rehearsal, cutover and direct APK | F3 above | All historical client checks, complete inventory, moderation, timing and rollback pass. Owner confirms actual family preservation. | Both gates, independent validation, review and sign-off | Harness preparation alongside F1/F2. Cutover strictly serial |

### F1 — Worker and migration

1. Separate **maintenance**, **sharing off**, **family only** and staging-only unrestricted admission. Maintenance must deploy against 0005, stop registration, reads, mutations and expiry before database access, and return retryable failures. Sharing off blocks invitations, redemption, creation and score/picture publication while preserving membership, pending work and safety controls. Family mode permits board-0 member invitations and redemption. Public creation remains disabled.
2. Apply pinned 0006 unchanged. Make 0007 reconcile its overbroad seed against reviewed installations, remove unapproved memberships and record bounded legacy eligibility. Rotate membership generation on admission and invalidate it on departure. Repeat reconciliation without granting later registrations access.
3. Replace `owner_device` authorization throughout Worker, responses and moderation tooling. Leave the nullable historical column inert. Any current member with applicable terms can issue a code, moderate or leave. Keep eight-character digest-only codes, one use, 900-second expiry, rotation, throttling and atomic redemption. Add a non-consuming code check for the approved two-step join. Reveal no roster before acceptance.
4. Preserve one board per device, canonical shared names, 32 active keys, maximum upserts and independent picture writes. Enforce membership and generation inside mutations. Extend the member response with picture-only entries and authoritative removal information. Preserve historical spellings where recorded. Never manufacture a zero score.
5. Apply the approved new-name filter to Family too. Preserve reviewed historical exceptions. Keep operator reports independent of member removal. Remove score and picture atomically with a durable replay barrier. Retain 410 for removed keys. Distinguish temporary closure, terms renewal and confirmed loss of membership.

**Legacy bridge.** Reviewed board-0 tokens only, for a bounded upgrade window. Preserve existing-name reads and improvements, including pictures, with recorded applicable acceptance. Require the new client to introduce shared names or join. Fresh legacy registration confers no membership.

| Published client | Preserve |
|---|---|
| v0.1.1–3 | Unversioned, timing 3 and timing 4 respectively. Cap both GET and POST acknowledgement at 30. |
| v0.1.4 | Timing 5 and `totals=1`. |
| v0.1.5–10 | Timing 6 with `startLevel`, exact field counts and totals through 9,999. Separate picture PUT from v0.1.6 onward. |

### F2 — Android

1. Preserve v0.1.10 global Settings, How to play, pause, music, low-latency audio, `SlingTiming` and phone updater. Retain S2d's event-driven synchronization and application-scoped session. Eliminate owner flags, conditional management and creator-departure warnings.
2. Verify provisional legacy membership before exposing shared history. Keep verified legacy `scores.db`, independent `local.db` and separate membership caches. Preserve valid pending maxima, durations, starting levels, pictures, recent order and above-ceiling saves. Never replay v0.1.0 totals. Bind runs, edits, retries and responses to their originating scope. Warn before losing pending work. Confirm online departure before clearing the private cache.
3. Offer immediate Device play. Collect the approved age band on entering online options, stored per device. Allow skipping into local play. Keep the parent switch independent of the selected standings tab. Off stops requests immediately. A temporary Worker closure must preserve pending work.
4. Use one visibility and membership rule for typing, Done, recents, Edit, pictures, Play as, levels, replay, retries and management. A non-member can play the spelling locally without acquiring board data. Joining unlocks every active shared player. Do not merge local players on join.
5. For `dk-963d16f1`, retain persisted hiding and provide a name-free unhide control. Exclude hidden keys from every rendered and accessibility surface, including management, dialogs and restored selections. Reconcile picture-only names from the complete roster. Never interpret absence from score-only standings as deletion.

**Screen contract.** Match `docs/mockups/accounts-{start,scores,join,privacy}.html`, the member panel of `accounts-devices.html`, the leave panel of `accounts-delete.html`, the sharing entry in `accounts-recovery.html` and all four `accounts-wall-*.html` sheets. Compare 412×915 phone and 960×540 landscape captures. Preserve keyboard usability, immediate Family HQ return and three-minute idle exit. Omit unreleased account and World actions.

**Drop from A1/A3:** hand-approved installation/player pairs, per-player grants, identity mappings for authorization, grant refusal screens, owner-phone approval and designated board ownership. Installation review remains essential because 0006 seeds open registrations. Retain schema 7 unless persistent membership isolation requires an additive upgrade. The tradeoff is intentional shared control of scores and pictures within a board.

**Defer:** personal immutable profiles, Google or recovery-key accounts, protected saves, recovery and account deletion workflows to release 2. World, competitive verification and word-builder follow in release 3. Play distribution and public admission remain release 4 gates. No standalone identity redesign.

### F3 — Live cutover

1. Finish v0.1.10 first. The handoff is stale here. `work/dk-e0deeb76/s1` already includes audio at `bd8b732`, code 11. Use the actual released main SHA and advance beyond 11.
2. Obtain independent rehearsal, review and sign-off, including outstanding S2 reviews. Confirm Skippy authorization and FCC broker support. The broker already pins 0006 and lists board-0 members, contrary to S2d's README. It still needs approved 0007 handling, service-mode controls, full picture inventory, reconciliation and report inspection. Coordinate with the FCC lead.
3. Confirm live 0005. Deploy the 0005-compatible maintenance state, drain traffic, verify closure and obtain a recovery bookmark. Privately review installations including Lorelei, the owner phone and wall. Exclude unknown devices. Capture the complete score/picture union before migration.
4. Through the approved FCC broker, apply **0006 then 0007 under continuous closure**. Verify the applied versions and repeat reconciliation. Compare exact membership, canonical keys, recorded spellings, maxima, picture IDs and picture-only rows. Stop on any unexplained discrepancy.
5. Deploy the restricted Worker, verify authorized and denied paths, then reopen family mode. Distribute the compatible signed direct APK only after those checks. Keep external creation closed.
6. On failure return to maintenance, preserve migrated data and restore the last compatible restricted Worker. Never reopen the unrestricted main Worker over migrated data.

## Tests

- **First, hidden-name regression:** add `A`-mirrored JVM `scores/BoardNamesTest.kt` under `src/android/app/src/test/kotlin/com/dirtyredz/starsling/`. Persist hide, recreate state, inspect every presentation list, explicitly unhide and verify recovery. Require the independent cold-restart device reproduction too.
- `tests/worker/{fixture,contract.test,boards.test}.ts`, new `family.test.ts`: migrations through 0007, exact reconciliation, reviewed legacy matrix, modes, terms, concurrent redemption, equal powers, creator departure, stale generation, picture-only inventory and durable removal.
- Mirrored JVM `sharing/BoardTest.kt`, `scores/{ScoreRepositoryTest,ScoreSchemaTest}.kt`, `players/SharedNamePolicyTest.kt`, new `session/SharingSessionTest.kt`: provisional upgrades, cache isolation, age persistence, pending work, lifecycle races, consent and access transitions.
- `tests/{android/measurement,cloudflare/staging}.test.mjs`: extend the historical allowlist beyond v0.1.8 through v0.1.10, retain `a4c7ba1`, verify staging-only origins and switch modes. Add a same-package `.debug` candidate path for genuine in-place upgrade testing. `.staging` cannot upgrade `.debug`.

## Verification

Run the documented Windows root gate in order with Node 22.22.1:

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

Plain `npm run deploy` is dry-run only. Never use its combined `--live` path for cutover.

**No local Gradle or emulator.** Through `anu_sync` / `anu_run`, run `fastCheck`, `androidDebug` and `androidStaging` on ANU with JDK 21 and SDK 36. Verify direct-release origin, signing provenance, forward version, Settings/audio preservation and both screen sizes.

## Validation

- **Claim:** Family history survives migration, members share equal control, unrelated installations remain isolated and private play stays local.
- **Metric:** Join seconds, inventory mismatches, failed historical synchronizations, unauthorized operations, scoring requests, visible hidden names, missing reports and resurrected entries.
- **Method:** Independent `validator` under `agents/validator.md`. Follow the updated `docs/plans/star-sling-s2-device-validation.md` on serial headless ANU API 36 AVDs. Use isolated staging with synthetic identities and genuinely completed turns. Never copy production data to staging. The lead supplies restricted server observations.
  1. Compare `cb821ba` and candidate joining from initial tap through first painted shared standings, including checks, code and terms. Exercise spent and expired codes, unchanged expiry membership, equal powers and creator departure.
  2. Run `node scripts/android/measurement.mjs build <ref>` for `a4c7ba1` and every v0.1.1–10 tag. Improve existing earned family entries and verify each on a second client. Exercise totals above 30 and legacy projections. Rehearse same-package upgrades.
  3. Compare complete inventories before intentional writes. Resolve the `nolo` picture 7 versus displayed fallback 8 discrepancy independently. Verify actual family inventory privately at authorized cutover.
  4. Report an earned name and inspect the operator queue. Hide, force-stop, relaunch offline, reconnect and inspect all screens. Queue an offline improvement and picture change, remove from another member, reconnect twice and verify stale legacy 410.
  5. Measure clean local and parent-off traffic. Exercise Worker-off closure and restoration with a still-valid unused code, retained membership and pending writes. Rehearse rollback.
- **Runs:** Three per SHA for joining. One per SHA for each deterministic condition and historical client.
- **Target:** Median join ≤30 seconds. Zero inventory discrepancies, unauthorized operations, failed legitimate legacy synchronizations, unintended local requests, hidden-name displays, resurrections or unrelated losses. Every report reaches the queue.
- **Baseline:** pending. Previous `cb821ba` evidence was **INCONCLUSIVE**, with 25.755-second median joining and one confirmed hidden-name display. Missing observations remain inconclusive until independently measured.

### Amendment, 2026-12-26: F2 validation sized to the change (Skippy; after the validation-bar check)

Replaces the Method and Runs above for F2. Claim and Target are unchanged except as noted. Headless ANU emulator, isolated staging, synthetic data, **one run per condition**; join time is one candidate run against the absolute target of 30 s or less (three if over 25 s); the `cb821ba` comparison is cut, the claim being about membership, not speed.

- **Upgrade and legacy sync:** in place from the versions known on family devices, v0.1.12 (`705beca`, baseline) and v0.1.11 (`c0c052f`), on phone size and portrait board size 1080x1920. Scores, pictures and levels none lost or lowered. Other installed versions are confirmed read-only before cutover and added only if found. The v0.1.1-10 matrix is cut.
- **Admission and isolation:** fresh and unadmitted installations are denied same-name history, score and picture writes; external board creation refused; checking a valid code leaves it redeemable exactly once; equal powers and creator departure.
- **Privacy:** hidden name has zero displays after restart (dk-963d16f1); the parent switch off stops requests; adding a player and restarting keeps the device age band; under-13 stays offline while the gate is off. Worker `off` blocks codes while existing sync continues (no write blocking expected).
- **Offline and removal:** queued improvement survives removal by another member without resurrecting or losing data.
- **Moved to F3 (live cutover):** approved-member and inventory comparison including `nolo`, and the rollback rehearsal with a higher best written after the snapshot.
- **Under-13 (Skippy, 2026-12-26):** the question is with the owner (Needs You, star-sling-under13-typed-names). Validate with the path off. If unanswered at release, release 1 ships with it off (under-13 devices cannot join yet); a follow-up enables the owner's choice.
- **Staging deploy:** approved for the validator, staging Worker only, after verifying its D1/KV/R2 binding ids differ from production and logging them.

## Docs

- `docs/ARCHITECTURE.md`, `STRUCTURE.md`: membership authority, scoped caches, complete roster, service modes and extracted modules.
- `docs/DECISIONS.md`, `docs/FEATURES.md`: equal powers, device age, shared-name semantics and release boundaries.
- `docs/GOTCHAS.md`, `README.md`: corrected broker capabilities, ordered migration, restricted rollback and legacy bridge.
- `docs/mockups/README.md`: mark the account sheets approved and identify the release-1 subset.
- `docs/plans/star-sling-s2-device-validation.md`: update historical matrix, switch expectations and actual inventory gates.

## Open questions / assumptions

| Outstanding decision | Planning assumption |
|---|---|
| Under-13 private typed-name consent | Obtain the privacy determination before enabling that path. Arithmetic remains an accidental-tap guard only. |
| Equal-power removal abuse | Owner to decide whether to add the proposed visible removal log and 30-day undo. Preserve operator reports regardless. The approved deletion target does not settle undo. |
| Last member lost | Retain the board inaccessible without a current member. No automatic admission or recovery by spelling. |
| Legacy retirement | Owner sets the compatibility-window end and approves the operational acceptance procedure for existing devices. |

The 2026-12-25 rulings on joined-name access, equal powers, device age bands, mockups, Google or recovery key and deletion timing are settled.

Plan only. No builds, tests, migration or deployment performed. Docket read commands returned `DOCKET_NOT_A_REPO`, so the four item bodies were inspected directly without changing them.
