## Owner asks (verbatim)

| # | Owner's words (verbatim, with source) | Slice | Real-data acceptance check | Status |
|---|---|---|---|---|
| 1 | "Lets do that then and get to work" (owner, 2026-12-26), where "that" is the supervisor's recommendation: "from the parent's own account, the parent types each child's name once (first name or nickname) when setting up the family, and the whole family sees it. The child's device never sends a typed name; su13 stays as built." | C1–C3 | An adult adds two names. A joined child phone and wall board show both before either plays. Inspect child requests through play, restart and reconnect. | kept |
| 2 | Guard asked by the supervisor: first name or nickname only (no full-name hint text, a sensible length cap). | C1, C3 | Inspect the actual setup form. Submit a nickname, two words and an overlength name. Only the nickname appears on another member's device. | kept |
| 3 | “I intend to reuse the same Account & Recovery setup planned for Star Sling in other apps too, including Math Hyperdrive.” — owner, Skippy relay, 2026-12-26 | Extraction after build (dk-4f25f349) | A second app can adopt parent-entered names through a shared module. | kept |
| 4 | “That ask also applies to 13+ and kids names though.” — same source, extending the ask above | Extraction after build (dk-4f25f349) | A second app can adopt parent-entered names through a shared module. | kept |
| 5 | “Essentially our own plugin becuase math hyperdrive will have family boards and world leader board aswell” — owner, Skippy relay, 2026-12-26 | Plugin extraction (dk-4f25f349) | Parent-entered names are part of the shared plugin. | kept |

## Goal

Let an admitted adult device add family players before their first turn. Release 1 has installation membership and device age, with no sign-in or parent role. Reuse that model and preserve su13.

**Size: large by file count, small in product scope.** Both the Worker and Android currently discover players through earned scores only. Supporting setup without gameplay requires a small roster extension across both.

Diagnosis: none (new feature, `dk-a81c9954`).

## Placement

`W` = `src/worker/`. `A` = `src/android/app/src/main/kotlin/com/dirtyredz/starsling/`.

| File | Responsibility |
|---|---|
| `db/migrations/0007_family_names.sql` **new** | Add a board-scoped roster keyed by board and canonical name, retaining display spelling. Leave scores and pictures untouched. |
| `W/roster.ts` **new**, `W/index.ts`, `W/scores.ts` | Own setup writes and extract the standings read from `scores.ts` into the roster module for one consistent member snapshot. Route through existing authentication. |
| `W/names.ts`, `W/moderation.ts`, `scripts/cloudflare/moderate.mjs` | Include roster keys in capacity, reporting, inventory and removal. Reuse existing validation and tombstones. |
| `A/scores/{ScoreApi,ScoreRepository,BoardNames}.kt` | Decode unscored players separately, confirm their keys and preserve visibility and upload rules. |
| `A/sharing/{BoardApi,BoardScreen}.kt`, `A/session/SharingSession.kt` | Member request, adult eligibility, scoped action and refresh. |
| `A/sharing/FamilyPlayers.kt` **new** | Extract Manage names from `BoardScreen`. Own the adult entry form and reusable unscored-player presentation. |
| `A/players/{SharedNamePolicy,NameScreen}.kt`, `A/scores/LeaderboardScreen.kt` | Reuse strict nickname validation and expose unscored players on wall and phone pickers. |

## Sequence

1. **C1 — essential. Store and publish setup names.** Add `POST /v2/board/name` accepting only a name. Require current membership and accepted terms, including board 0. Apply the existing strict 2–12 Latin-letter nickname filter on both board types, NFC normalization and lowercase keys. Reuse atomic publication checks, the 32-name union and removal barrier. Duplicate submissions succeed without changing existing spelling, scores or pictures. Include explicitly added, unscored names and any existing picture in an opt-in `roster` array on `GET /v2/scores?totals=1&roster=1`. Read both collections consistently. Preserve existing response shapes for other clients. Remove roster records alongside scores and pictures.

2. **C2 — essential. Make roster names playable.** Extend `Standing` to carry a player and optional earned score. In both `ScoreRepository.refresh` absence checks and final confirmation, use the union of scored and unscored keys. Merge pictures through the existing repository. Only real scores enter `Best`, rankings and recents, including genuine zeroes. Keep unscored display names in the active session, filtered by visibility and deduplicated against local scores. Clear on scope transition. Reuse `canPlay` unchanged. Show unscored players with Play on Family scores and the wall picker, and existing moderation controls in Manage names.

3. **C3 — essential. Add the adult setup action.** Inside the existing grown-up check, show **Add family player** only for an active, accepted `DeviceAge.Adult` membership. Recheck eligibility in `SharingSession` before sending. Label the field **First name or nickname**, explain the 2–12 letter limit and preserve wall idle handling. Extract the strict validator without changing existing `allowedOn` behavior. Save online through `BoardApi`, refresh, clear successful input and allow another addition. Give actionable invalid, full, removed and offline feedback. Never enqueue setup text or start a run. Update conflicting nickname-only rules copy.

**Parallelism.** C1 Worker source and migration can proceed independently. F2 overlaps `moderate.mjs`, `contract.test.ts` and all changed existing Android production files. su13 overlaps `NameScreen.kt`, `SharedNamePolicy.kt`, `SharingSession.kt`, `BoardScreen.kt` and living docs. Build C2–C3 against the integrated F2/su13 tree. Ship after release 1, migration first, Worker second, APK last.

## Tests

- `tests/worker/fixture.ts`, `boards.test.ts`, `contract.test.ts` — load 0007, exercise both board types, membership, terms, filters, duplicate and last-slot races, unscored discovery, first genuine score, extended pictures, legacy responses and durable removal through both moderation paths.
- Under `src/android/app/src/test/kotlin/com/dirtyredz/starsling/`, extend `scores/{ScoreRepositoryTest,BoardNamesTest}.kt`, `players/SharedNamePolicyTest.kt` and `sharing/Under13Test.kt`. Cover roster-only confirmation through both refreshes, first upload, pending pictures, hidden and missing players, duplicate suppression, adult-only setup and unchanged child rejection.
- Preserve the `ScoreApi.standings()` list signature so `androidTest/.../scores/ScoreUploadTest.kt` remains compatible.

## Verification

Run the documented root gate in order with Node 22.22.1.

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

Through `anu_sync` / `anu_run` only, run `fastCheck`, `androidDebug` and `androidStaging`. **No local Gradle.** Confirm phone and portrait wall layouts, keyboard dismissal, repeated additions and the first earned ranking. Before live migration, bookmark and privately export D1, compare all bests and picture IDs, and roll back on discrepancies.

## Validation

- Claim: Adult-entered names become selectable across the family before gameplay, with child-entered names remaining local and existing history preserved.
- Metric: Shared selectable names, fabricated scores, child requests containing a Device-only sentinel, lost or lowered bests and changed existing pictures.
- Method: Independent validator on headless ANU API 36 using isolated staging and the device-validation runbook. Build each checked-out SHA with `node scripts/android/measurement.mjs build HEAD`. Preserve same-signer debug installations with genuinely earned bests and chosen pictures. Add two names on the adult phone, refresh the child phone and wall, play one name, restart and reconnect. Inspect request bodies with a successful picked-name upload as positive control. Compare actual inventories before and after.
- Runs: 1 per SHA.
- Target: Both names selectable before play, exactly one earned entry afterward, zero fabricated scores, sentinel transmissions or unintended data changes.
- Baseline (measured): `46d68c9` (v0.1.13) has no adult add, 0 of 2 names selectable; `be6a814` 2 of 2 on both devices.

### Recovery

- Claim: A family name added after the bookmark survives `recover --bookmark` and runbook D3, and family service resumes.
- Metric: Names, bests and pictures lost or lowered; service status.
- Method: Staging. Take a bookmark; add names with `POST /v2/board/name` and a member token; snapshot authenticated standings; `staging recover --bookmark`; runbook D3, ending in `staging deploy --sharing family --ref`; then authenticated standings and a score `POST`.
- Target: Zero lost or lowered, and 200 responses.
- Baseline (measured on staging 2026-12-26): `46d68c9` recovery (same script as main `26a816b`) lost both post-bookmark names on all three devices (29 → 27), 7/7 HTTP 200. Candidate `cd70d92`: 0 lost (27 → 27), no changed bests or pictures, 7/7 HTTP 200. Validator report: `.tmp/recovery-compare.md` in the `validate-child-names` worktree.

## Docs

- `docs/FEATURES.md` — Explain adult setup and picking an existing family player.
- `docs/ARCHITECTURE.md` — Replace the scored-only confirmation description with the roster contract and refresh behavior.
- `docs/DECISIONS.md` — Record adult-device setup, shared canonical identity and unchanged child restrictions.
- `docs/GOTCHAS.md` — Document migration order, preservation checks and the prohibition on synthetic scores.
- `STRUCTURE.md` — Map roster and family-player presentation ownership.

## Open questions / assumptions

- Adult eligibility is enforced by the app. The Worker knows membership and terms only. No sign-in, verified parent identity, new age transmission or creator privilege.
- The existing strict nickname filter supplies the cap. Established names retain their current eligibility.
- To avoid another Android schema migration, unplayed names require a successful refresh after a cold restart. Earned scores, pictures and pending work retain existing persistence.
- The accounts draft's grant model is superseded by the owner’s equal-member ruling. The family-board plan deferred general picture-only discovery, which remains outside this change.
- `dk show` returned `DOCKET_NOT_A_REPO`. The ticket body was verified at `main:docs/items/dk-a81c9954.md` (`4c5e63b`). No writes, builds or tests performed.
## Chosen scope

Approved by Skippy 2026-12-26: names are added by any admitted family device that answered as adult ("from the parent's own account" was Skippy's wording; the owner's words are "Lets do that then and get to work"). Parent accounts take over once they exist (follow-up filed). Build after release 1 lands; run the plan trimmer first.

Amended 2026-12-26 (Skippy: owner has spare capacity, build now on the release-1 candidate `ac668d1`; it still ships after release 1). Trimmer run; C1–C3 all kept, no Owner asks row changed.

- Keep the `roster=1` flag (old clients see the exact same response).
- Cut: moving the existing standings read into `roster.ts` (it holds only new code), moving Manage names into `FamilyPlayers.kt` (only the new form and unscored row go there), extracting a strict validator (call `name.allowedOn(1L, existing = false)`).
- Live migration: `scripts/cloudflare/data.mjs` holds 0006, so 0007 can reach live only after release 1 applies 0006.
