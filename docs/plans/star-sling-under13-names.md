## Chosen scope

Lead decision after the plan trimmer, 2026-12-26. It overrides everything below. No Owner asks row is cut or narrowed. Release 1.

1. `sharing/BoardStore.kt`: an Under-13 device never opens `scores.db` or `local.db` for Family (board 0 included; it gets `board-0.db`).
2. The 18 picture names are the picked names. In Under-13 Family, `players/NameScreen.kt` shows the picture grid instead of name entry; existing roster players stay selectable.
3. One guard beside `players/SharedNamePolicy.kt`, applied in `canPlay`: an Under-13 joined device accepts only a catalogue name or a board-returned name, board 0 included.
4. Remove `UNDER_13_ONLINE` and the unavailable branch; child wording says the name is picked.
5. One JVM test file covering 1 to 3 (a typed sentinel is rejected on boards 0 and N), replacing the offline-only expectation.
6. `docs/DECISIONS.md`, `docs/FEATURES.md`, one line in `docs/GOTCHAS.md`.

Cut: new child databases, 72 aliases and their picker, outbound authority layer, picture invitation entry (a code is not a name), connected storage test, request observer. Deferred to Docket: viewing an Under-13 upgrader's earlier local games (files stay untouched).

### Validation (replaces the section below)

- **Claim:** an Under-13 device joins and plays a family board without sending a typed name or losing earlier scores and pictures.
- **Metric:** requests from the Under-13 device containing a typed sentinel name not on the board; lost or lowered scores; changed pictures.
- **Method:** independent validator, headless ANU emulator, staging: one fresh install and one in-place upgrade from v0.1.12 (best and picture set first); join, play a picked and an existing player, edit the picture, restart, reconnect. Capture requests with a positive control.
- **Target:** zero sentinel occurrences, zero losses, join completes.
- **Baseline:** v0.1.12 `705beca` has no Under-13 Family path (0 joins possible).

## Owner asks (verbatim)

| # | Owner's words (verbatim, with source) | Slice | Real-data acceptance check | Status |
|---|---|---|---|---|
| 1 | “Typed names stay on the device” — owner, Mailbox 2026-12-26, “Under-13 names on family boards” | U1–U4 | Earn a best and change a picture before choosing Under 13. Join, restart and reconnect. Inspect every outbound request and the second member’s standings. The typed name never leaves the device. | kept |
| 2 | “typed names stay on the child's device; others on the board see a picked name or picture.” — chosen Mailbox option, same source | U2–U4 | Play under a picked name and picture. Another member sees that combination and the earned best. Device play retains the original typed player. | kept |
| 3 | “Age restrictions apply to the device. Player names have no age classification. Adding a child's name on an adult's device leaves the device's status unchanged.” — `docs/plans/star-sling-accounts.md`, row 7 | U1, U4 | Add players on both age bands, restart and confirm each device retains its access and entry controls. | kept |
| 4 | “A device identified as under 13 may join private family boards, but is excluded from the worldwide leaderboard, even when signed in.” — same plan, row 8 | U1–U4 | Join an occupied private board, improve an existing player’s best and confirm no World entry or request exists. Repeat signed-in exclusion when World ships. | kept |

## Goal

Enable Under 13 on private Family boards in release 1. Keep every typed player name and pre-age queue local, preserve existing games and pictures, and allow children to play existing shared players or choose a new family identity.

Diagnosis: none (new feature implementing the 2026-12-26 owner ruling).

## Placement

`A` = `src/android/app/src/main/kotlin/com/dirtyredz/starsling/`. All changes are Android-side. Retain Worker contracts, D1, SQLite schema 8 and existing artwork.

| File under `A` | Responsibility |
|---|---|
| `sharing/BoardStore.kt` | Extract `DeviceAge` and installation access/storage selection into `sharing/Installation.kt`. Keep preference persistence and scope lifetime in the existing file. |
| `players/FamilyAlias.kt` **new** | Fixed picked names, stable spelling and picture associations. Pure Kotlin. |
| `sharing/FamilyNames.kt` **new** | Scope-bound authority for outbound names. Resolve picked aliases and actual board-returned names independently of local display spelling. |
| `session/SharingSession.kt` | Construct the appropriate store and name authority, guard selections and writes, preserve legacy access and reset authority on scope changes. |
| `scores/ScoreRepository.kt`, `scores/ScoreApi.kt`, `sharing/BoardApi.kt` | Apply the authority to score, picture and moderation requests. Keep queue acknowledgement and rejection against the original saved rows. |
| `players/FamilyAliasPicker.kt` **new**, `players/NameScreen.kt`, `players/PicturePicker.kt` | Child Family entry and alias preview. Extract the existing `PictureGrid` into `players/PictureGrid.kt` for reuse. |
| `sharing/InvitationPicker.kt` **new**, `sharing/BoardScreen.kt` | Fixed-choice invitation entry and matching invitation display. Replace the unavailable panel and explain what is shared. |
| `settings/SharingControls.kt`, `scores/LeaderboardScreen.kt` | Accurate privacy copy and access to earlier local games on verified upgrades. |

## Sequence

1. **U1 — essential. Isolate storage before enabling access.** Keep the gate off during implementation. Give Under-13 Family a fresh `child-board-<id>.db` and corresponding preference suffix, including verified board 0. Never open `scores.db`, `local.db` or an existing ordinary board cache with a child upload client. Keep current Device storage unchanged. On a verified original legacy installation, expose **Earlier games on this device** from Device scores as a local-only selection of the original `scores.db` and its existing preferences. Never attach a server, upload its queues, merge same-spelling players or clear its pending bits. Preserve the existing provisional verification and departure restrictions. Use the current transition, drain and reset machinery for all selections. Adult and teen routing stays unchanged.

2. **U2 — essential. Establish the outbound boundary.** Use the 18 permanent picture names with the four existing mockup prefixes Sunny, Lunar, Amber and Neon, giving 72 fixed choices such as `SunnyFox`. There is no production word list. Freeze the spellings independently of future enum renames. All choices must pass both existing name policies, including nonzero boards.

   In a child Family scope, authorize only explicit picks from this catalogue and players obtained from that board’s standings. Keep picked identities durable in the isolated child cache and rebuild unconfirmed choices from its exact catalogue entries on reopen. Populate the remote-name lookup from successful standings reads. Use the returned display spelling when resolving an existing player, including report and removal. Require a successful roster read before retrying existing-player writes after reopening. Never accept arbitrary caller spelling, legacy confirmation flags, name hashes or a permissive board-0 filter as authority.

   Apply this rule before score POST, picture PUT, report and remove. Skip unauthorized queued work without clearing it or blocking other uploads. Preserve server acknowledgements, visibility, removal, terms and scope checks. Keep Device and older-device behavior intact.

3. **U3 — essential. Provide a completely fixed-choice Family path.** For both phone and wall, replace child Family nickname entry with the existing roster and a picture grid plus prefix selection. Preview the exact shared alias. Selecting an occupied alias explicitly offers that existing player, following the owner’s shared-name rule. Save the chosen picture through the existing picture pipeline. Later picture edits keep the original alias and best. Respect hidden, unavailable and removed keys. Retain keyboard entry on Device and on older age bands. Reset saved entry/edit state across scope changes.

   The current invitation field also sends typed text. For Under 13, present the eight invitation positions as picture choices using the existing 32-character alphabet mapped bijectively to 16 permanent pictures in two distinguishable frames. Show the corresponding sequence alongside the generated code on inviting devices. Provide accessible labels, undo and clear. Construct the existing code solely from selected symbols, retaining check, consent, redemption, expiry and limits. No child text field, paste or arbitrary-string submission. This preserves the Worker contract at the cost of a second invitation presentation.

4. **U4 — essential. Enable and explain.** Remove `UNDER_13_ONLINE` and the unavailable branch. Require known device age, configuration and the existing parent switch for Family. Keep the grown-up check, provisional verification, explicit terms and equal member powers. Make the rule Family-specific so it cannot grant future World eligibility. Explain before joining that typed players stay here and Family uses a picked name. Check foreground refresh, restart, switching tabs and both application launch modes.

## Tests

Mirror production packages under `src/android/app/src/test/kotlin/com/dirtyredz/starsling/`.

- `sharing/BoardTest.kt` — replace the offline-only expectation. Cover unknown age, disabled sharing, fresh and provisional under-13 installations, verified board 0, earlier games, departure/rejoin, preference isolation and unchanged older-device routing.
- `players/FamilyAliasTest.kt` **new** — exact catalogue, canonical uniqueness, both name policies, duplicate picture choices and stable identity after edits.
- `sharing/FamilyNamesTest.kt` **new**, `scores/ScoreRepositoryTest.kt` — reject arbitrary names, including a pre-age name matching an alias or existing key. Exercise both queues, roster spelling changes, picture-only work, offline reopen, withheld terms, hiding, removal, retries and moderation. Assert no unauthorized transport invocation or destructive acknowledgement.
- `sharing/InvitationPickerTest.kt` **new** — round-trip all 32 symbols, repeated symbols, incomplete selections, reset and expiry.
- `src/android/app/src/androidTest/kotlin/com/dirtyredz/starsling/scores/ChildBoardStorageTest.kt` **new** — reopen actual SQLite files with pending scores and pictures, verify isolation and unchanged maxima, durations, start levels, recents, pictures and preferences. Run separately from the existing fixed three-case perfect-shot harness.

## Verification

No local Gradle or emulator. Through `anu_sync` / `anu_run` on ANU, run `fastCheck`, `androidDebug` and `androidStaging` with JDK 21 and SDK 36. Run the new connected storage test on a disposable headless API 36 AVD.

Run the documented Windows root gate in order with Node 22.22.1.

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

Plain `npm run deploy` is dry-run only. Keep live migration, deployment and APK release held. Confirm phone and portrait wall usability, invitation readability, keyboard exclusion on child Family, Device keyboard operation and Family HQ return.

## Validation

**F2 delta.** Supersede its Under-13-offline assertion. Recheck the changed child upgrade/storage route, invitation entry and timing, age persistence, parent-off traffic, hiding, existing-player writes and offline retry/removal. Retain F2 evidence for unchanged adult/teen paths, Worker admission and isolation, creator departure, Worker-off behavior and legacy protocol compatibility. F3 inventory and rollback remain separate.

- **Claim:** An under-13 device joins and plays privately without transmitting typed text or losing earlier scores and pictures.
- **Metric:** Unauthorized outbound text occurrences, lost or lowered saved values, picture mismatches, incorrect shared identities, hidden-name displays, unintended requests, resurrected entries and join seconds.
- **Method:** Independent `validator` under `agents/validator.md`, using `docs/plans/star-sling-s2-device-validation.md`, serial headless ANU API 36 AVDs, isolated staging, phone and portrait 1080×1920 wall. Use genuinely completed turns and chosen pictures with distinctive synthetic names.
  1. Establish a fresh Device player before age selection. Separately upgrade in place from `v0.1.11` and `v0.1.12` with a real offline improvement and picture edit outstanding. Use `node scripts/android/measurement.mjs build <ref>` and the same `.debug` package and signer throughout each upgrade.
  2. Observe all candidate scoring-service requests before launch through restart and retries using an independent, restricted staging request observer. Inspect decoded bodies, paths, query parameters and headers before Worker validation. Record only counts and violation classifications. Never retain codes, tokens or raw payloads. Establish a positive control with an older-band typed submission. `SlingScores` alone cannot establish payload privacy.
  3. Select Under 13, verify legacy membership or join through a fresh invitation, and time the fresh join through first painted standings. Play a picked identity and an existing shared player. Edit a picture, report a played entry, hide and restart, toggle sharing off, reconnect and exercise an offline improvement removed by another member. Inspect the second member’s standings and compare the original local inventory before and after.
- **Runs:** One per deterministic condition per SHA. Follow the F2 amendment for candidate join timing, one run and three if the first exceeds 25 seconds.
- **Target:** Successful private participation, correct picked identity and picture, zero unauthorized text transmissions, unintended requests, hidden displays, resurrections or preservation discrepancies. Join within 30 seconds, using the median if repeated. Missing payload observations are inconclusive.
- **Baseline:** pending

## Docs

- `STRUCTURE.md` — document installation routing, picked identities, outbound authority and invitation presentation.
- `docs/DECISIONS.md`, `docs/FEATURES.md` — replace the offline-only rule with the owner’s ruling and explain separate Device and Family identities.
- `docs/ARCHITECTURE.md`, `docs/GOTCHAS.md` — document child cache isolation, legacy preservation, all four name-bearing requests and fixed-choice invitations. Remove the stale gate instruction.
- `docs/plans/star-sling-family-boards.md`, `docs/plans/star-sling-s2-device-validation.md` — supersede the disabled-path check with this delta and retain the amended installed-version matrix.

## Open questions / assumptions

**Recommended owner-visible choice:** A child called Mia on Device sees Mia there and `SunnyFox` on Family. Other members see `SunnyFox` and the chosen picture. No automatic link, score transfer or private-name overlay. This preserves separate histories and avoids maintaining a second identity mapping. Existing shared players remain selectable by their published names.

Treat “nothing typed” literally, including invitation entry. The picture-sequence approach adds an invitation UI requirement while keeping the existing server protocol and randomness. Confirm its usability in the timed join check.

The worktree is at `9f9d227`, which adds only the owner ruling to F2 `7702f68`. Docket read commands returned `DOCKET_NOT_A_REPO`, so the ticket body was inspected directly. No files or work items were changed, and no builds or tests were run.