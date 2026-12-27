# Star Sling lead handoff: F3 live cutover (written 2026-12-26)

`W` = `C:\Users\dirty\projects\.worktrees\star-sling`. Ask Skippy only, never the owner. No Gradle or emulator on this PC. No score loss, ever.

## Start here

- Read the runbook on **this branch** (`W\publish-note\docs\plans\star-sling-f3-runbook.md`); `main`'s copy is older.
- Live commands run from the main checkout, which must be clean with `HEAD` = `origin/main` = `46d68c9`. Do not commit on `main` before the cutover is done.
- Skippy's "go" comes before runbook section C. Nothing live has been changed.
- Vault: only `mcp__onepassword-vault__run_with_secrets`, env `STAR_SLING_CF_TOKEN=op://Agents/Star Sling Cloudflare/credential`.

## Release state

- `main` and tag `v0.1.13` are pushed at `46d68c9`. Release sign-off passed on round 5.
- Tag workflow run `52024254840` is green; the draft has `star-sling-unsigned.apk` and `unsigned.json`.
- **The draft stays unsigned until F3 is live and verified. Skippy signs, and signing publishes** (`publish.mjs` ends with `gh release edit --draft=false --latest`). Re-run the workflow if the run expires.

## F3 rehearsal (staging, at `46d68c9`): passed

- `deploy`, `recover --reapply`, `recover --bookmark` (maintenance Worker 503, confirmed at 100%), `rollback` and redeploy all OK against real Cloudflare. Inventory digests and names matched before and after; no block triggers left.
- Limits: the restore did not cross the 0006 schema change; matching data alone cannot show the rewind (the evidence is the returned undo bookmark); the live `rollback` refusal is production-only.
- `staging migrate` was skipped (apply-order refusal, see `docs/GOTCHAS.md`).
- Staging is left on the `46d68c9` family Worker with synthetic Zed and Zibby 999 rows; `star-sling-s2-staging-compare.md` expects Zibby 41. Staging device row 41 is left revoked (validator test).

## Production inventory (read only, about 5:28 PM CT)

| Item | Value |
|---|---|
| Rows | `scores` 1, `shot_scores` 8, `player_pictures` 5, `board_scores` absent |
| Digest prefixes | `scores` `d879d959`, `shot_scores` `cc48a7d1`, `player_pictures` `3d8774e1` |
| Board 0 | 8 names, all with a score, 5 with a picture |
| `OLD_VERSION` | `178f9a04-ac97-4089-b574-84ab1e07a9b7` |
| Bookmark | `00000227-00000000-0000514d-73d8e292db76fa96a43fe7ba0c4005f3` (take a new `MARK` at C1) |
| Devices | 4, none revoked. Last seen CT: 1 Dec 26 11:50 AM, 2 Dec 26 3:46 PM, 3 Dec 26 1:16 PM, 4 Dec 25 7:11 PM |
| Offline 0006 on the export | digests unchanged, `board_scores` 0 rows, 4 members seeded; only 0006 pending |

Private exports and outputs: `C:\private\star-sling\f3\` (never commit).

**A5 default (Skippy, 2026-12-26):** all 4 unrevoked devices stay approved; the owner can remove any later. A family device not among them needs a join code.

**`nolo`:** not on the server; the runbook now compares every name's picture instead.

## Exact live commands

Each is `node scripts/cloudflare/run.mjs <args>` through `run_with_secrets`.

1. C1 (reads): `inventory --live`; `moderate names 0 --live`; `moderate devices --live`; `bookmark --live` (record `MARK` and the time); `export --output C:\private\star-sling\f3\cutover-before.sql --live`
2. C2 (changes production): `migrate --release-0006 --live`
3. C3: `inventory --live`; `moderate names 0 --live`
4. C4: `moderate members 0 --live` (ask Skippy "ready" first)
5. C5 (changes production, only if C4 differs): `moderate unadmit <id> --live` or `moderate admit <id> --live`, then repeat C4
6. C6 (changes production): `deploy --sharing family --live`
7. C7: the runbook's PowerShell denied-path block (adds one non-member device row)
8. C8: `moderate devices --live`
9. C9: `inventory --live`; `moderate names 0 --live`

Rollback is runbook section D. Then tell Skippy, who signs (publishes). Wall board install: runbook "Family devices after publish" (owner decision: answer 13+). Pick a quiet window.

## Branches

| Branch (worktree) | SHA | State |
|---|---|---|
| `work/release1/publish-note` (`W\publish-note`) | this file's commit | **In flight, next lead:** docs only (runbook amendments, GOTCHAS, this handoff). Merge and push after the cutover |
| `work/dk-a81c9954/s1` (`W\child-names-build`) | `465c554` | **In flight, next lead, after release 1:** child names built; ANU `fastCheck` and `androidDebug` pass; not validated, reviewed or merged. Migration 0007 goes live only after 0006 |
| `work/child-names/plan` (`W\child-names`) | `6ab5d4d` | Superseded by the plan on `work/dk-a81c9954/s1`; delete |
| `work/dk-66784681/{s1,s2,smockups}` (`W\store-s2` and others) | `75e1ce2`, `effc574`, `dd130b0` | Filed: store work `dk-66784681`, after release 1 |
| `work/dk-14706238/{s2a,s2b,s2c,s2d,smockups,sstaging}` | see accounts handoff | Superseded by F2; delete |
| `work/release1/{history-fix,f3,f2,u13,lensfix,signoff-fix}`, `work/updater-signer/*`, `work/dk-7fed9e04/*` | | Landed in `main`; delete |
| `W\validate-*`, `W\review-r1` | detached | Reports are in their `.tmp`; keep until F3 closes, then remove |

## Running agents

None. No emulator or AVD is held (last released 5:04 PM CT).

## After release 1

Child names (above); `dk-4f25f349` shared game-services plugin (accounts, age gate, names, family boards, world leaderboard; Astra plan before release 2 starts); `dk-650cfd0b`; store work; `dk-92dcda1b`; `dk-8fe33b1a` and `dk-e7932d81` (lens follow-ups). Close `dk-90a633b9` once 0.1.13 is installed.
