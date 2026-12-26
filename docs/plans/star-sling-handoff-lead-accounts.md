# Star Sling lead handoff (accounts release 1, store, Cloudflare login, 2026-12-26)

`W` = `C:\Users\dirty\projects\.worktrees\star-sling`. Report to Skippy only. Never run Gradle or an emulator on Valhalla. No score loss, ever. Replaces `star-sling-handoff-lead-backgrounds.md`.

Skippy closes this lead and starts a fresh one when the owner answers. No developer, validator or watcher of this lead's is still running.

## Done

- v0.1.12 (13) released, signed and verified. Owner: background moves with the arrow and scores unchanged (`dk-e291afa5` done).
- `dk-df3b3882` (moon): unconfirmed, ask again at the next install.
- `dk-f8ab900f` (chooser): folded into the store build, which removes the Settings chooser. Closes on the installed check of that build.
- Store and player hub mockups approved (`dk-66784681`).

## Open owner questions

| Needs You key | Question | Until answered |
|---|---|---|
| `star-sling-staging-approve` | Approve the two staging commands below | F2 cannot be validated. Do not retry until Skippy says the owner is ready |
| `star-sling-under13-typed-names` | Under-13 typed names: picked names only (recommended), typed with parent consent, or names stay on the device | `UNDER_13_ONLINE = false` (`sharing/BoardStore.kt`); release 1 ships with it off if unanswered |
| Cloudflare D1 scope (key not given to this lead; ask Skippy) | Accept account-wide D1 for a Star Sling token, which also reaches Family HQ's databases (recommended: accept, the script pins the Star Sling database), or keep the FCC path and its prompts | Do not build `dk-da56e5fe` |

## Staging commands

From `C:\Users\dirty\projects\family-command-center`, staging only, in order:

```
npm run secrets -- cloudflare-run -- star-sling staging migrate --ref 7702f68
npm run secrets -- cloudflare-run -- star-sling staging deploy --ref 7702f68 --sharing family
```

If staging D1 is "not found", run `... staging create` first. The migrate was held once (request `40e02590-244a-4a16-b126-69b0d10f933b`, not run). Check the bindings differ first: prod D1 `042df20f-2b0c-4933-87b4-bfa70fa54495`, staging `5d659e2e-718d-4c25-85e0-139f8e42f0dd` (from config and docs, not checked live), no KV or R2. The validator switches to `--sharing off` for the closure check.

## Open branches

| Branch (worktree) | SHA | State |
|---|---|---|
| `work/dk-7fed9e04/sf2` (`W\boards-f2`) | `7702f68` | Accounts release 1 F2 (includes F1, version 0.1.13/14). ANU fastCheck, androidDebug and androidStaging pass on `9b652f3` (later commits are plan docs). Not validated or signed off. Report `.tmp\report.md` |
| `work/dk-7fed9e04/sf1` (`W\boards-f1`) | `41315cb` | Contained in sf2; delete once sf2 merges |
| `work/dk-66784681/s2` (`W\store-s2`) | `effc574` | Store hub and Store (slices 2 and 3) on top of sf2 and s1. ANU fastCheck and androidDebug pass. Not run: connected tests, androidTest compile, phone and board captures, v0.1.12 upgrade. Cannot ship ahead of F2 |
| `work/dk-66784681/s1` (`W\store-s1`) | `75e1ce2` | Store art, ANU fastCheck passed; contained in s2 |
| `work/dk-66784681/smockups` (`W\store-mockups`) | `dd130b0` | Approved mockups and `docs/plans/star-sling-store.md` (Chosen scope); contained in s1 and s2 |
| `work/dk-da56e5fe/s1` (`W\cf-login`) | `8da443b` | `docs/plans/star-sling-cloudflare-login.md`, Chosen scope on top. Plan only |
| `work/dk-14706238/s2a` | `964c801` | Filed under `dk-14706238`, unmerged, superseded by F2 |
| `work/dk-14706238/s2b` | `4cd20c6` | Same |
| `work/dk-14706238/s2c` | `e8dc164` | Same |
| `work/dk-14706238/s2d` | `cb821ba` | Same; this is what F2 integrated |
| `work/dk-14706238/smockups` | `7590c7c` | Same |
| `work/dk-14706238/sstaging` | `01d367f` | Same |

All other `work/*` branches have nothing ahead of main; the daily sweep removes their worktrees. `validate-perfect` and `validate-s2` are detached leftovers.

`main` is ahead of `origin/main` by local docs and Docket commits only (not pushed).

## Step 0 finding (`dk-da56e5fe`, public docs only, no login)

- D1 permissions cannot be limited to one database (cloudflare-docs PR 35981, unmerged; Cloudflare's blog says per-database is still planned). Export needs D1 Write.
- Per-Worker scoping is documented; issuance untested.
- Token minting needs Cloudflare's `cf` CLI OAuth scope `account_api_tokens:create` and an account role; only a login confirms the role.

## Emulator queue

Order set by Skippy: Math Hyperdrive's v0.1.9 validator (from about 4:39 AM CT, 100 min budget), then a short Math Hyperdrive v0.1.8 re-check, then Star Sling F2. Skippy says when it is free. Report when released, and say up front if a run will exceed about 90 min. Store emulator checks queue behind F2.

## Next for F2

1. Staging (above).
2. Independent validator against `docs/plans/star-sling-family-boards.md` (on sf2), Validation and its 2026-12-26 amendments. The validation-bar check is done (`W\boards-f2\.tmp\bar2.md`). APKs are built: `G:\star-sling-ci\f2-58449a8-n1e2wp\apks` (report `.tmp\verdict-p1.md`).
3. Sign-off, then F3: rehearsal and live cutover (D1 bookmark and export first, inventory and rollback checks, owner-approved member list, Skippy's go). `dk-6fa0865c` (FCC live config accepting BOARD_SHARING) must have landed first.

Check the portrait wall screens at 1080x1920.

## Other

Older follow-ups (`dk-ba3d6bdc` board gfxinfo, never during family use) are in the previous handoff.
