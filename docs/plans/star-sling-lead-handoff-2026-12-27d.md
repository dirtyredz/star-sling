# Star Sling lead handoff, 2026-12-27 (fourth)

You are the Star Sling project lead. Report to Skippy, not the owner.

## 1. Top priority: 0.1.22 (owner said "Ship now")

State: merged in local `main` (merge `4067035`, code at `0771fd6`, version 0.1.22 code 23). **Not pushed, not tagged, no release run.**

Done:

- Asks and checks: `docs/plans/star-sling-feedback-0122.md` (`dk-4718ee96`, `dk-0fb3fc28`, `dk-e8490113`).
- Validator PASS V1 to V7 (`71b5a34` to `0771fd6`): `.tmp\val-0122.md`; screenshots in `.worktrees\star-sling\feedback-evidence-0771fd6\gallery.html`.
- ANU `fastCheck` `j-my6hd1hn370c71fd` and `googleDebug` `j-my6hd21lc4a0ecfd` at `0771fd6`; `androidDebug` at `d68a77f`.

**Sign-off FAIL** (`.tmp\j-signoff.md`, the one Skippy approved):

1. P0: V2 used scores inserted into SQLite, seeded membership and fake standings. Repeat V2 independently with scores earned by playing and membership made through the normal join flow against a test service (no production): off-board phone keeps its earned scores; a phone that had chosen Device, upgraded in place while joined, shows Family only.
2. P2: `docs/ARCHITECTURE.md` (about line 12) still describes the Device tab and tab switching.

Then: ask Skippy for a second sign-off round (`gate-cli.js take`, `usage/cli.js review-launch codex-review`; reuse `.tmp\j-signoff.prompt.md`), push, tag `v0.1.22`, send Skippy the run ID to sign (profile `star-sling`; artifact `unsigned-v0.1.22-<runId>-<attempt>`). No need to wait for publish.

## 2. Released

- **v0.1.21** published (run `52182130765`, signed by Skippy). `dk-8a29a3f4` is `verify` for the owner's phone check.
- When 0.1.22 ships, set its three tickets to `verify` for the owner's phone check.

## 3. Staging signer (`dk-ca7e77d3`): landed

Pushed at `400f587`. Validator PASS (`.tmp\val-signer2.md`), sign-off round 2 PASS. ANU evidence fixtures remain under `G:\star-sling-ci\vs27-71a6\`.

## 4. Follow-ups filed

- `dk-895d72e7` merge device scores into the family board on join (owner: separate item).
- `dk-c542389e` saved account players unreachable from a joined phone (settle before accounts turn on).
- `dk-ec5b00d7` (check ID with `dk list`): `LevelPickerTest` fails after system Back; sign-off found no code dead end; likely the test not waiting for idle.
- `dk-9c56eea0` unscored names above ranked rows.

## 5. Release 1 staging next

Waits on the game-services Google clients (Needs You `star-sling-google-clients`) and accounts enabled on staging. Signer is ready. Checklist: `docs/plans/star-sling-release1-staging-acceptance.md`. `dk-2bdced69` and `dk-8c8e06c8` stay `verify` until then. The owner is reviewing the app live, so expect more feedback.

## Branches and worktrees

`origin/main` is `400f587`; local `main` is ahead with 0.1.22 (unreviewed, do not push before sign-off). `.structure-review-signoff` is untracked gate state; leave it.

| Worktree (`.worktrees\star-sling\`) | Branch | State |
| --- | --- | --- |
| `manage-button` | `work/dk-4718ee96/s1` `d68a77f` | merged into local `main`, not pushed |
| `scores-feedback` | `work/dk-8a29a3f4/s1` | landed, daily sweep |
| `staging-signer` | `work/dk-ca7e77d3/s1` | landed, daily sweep |
| `val-0122`, `val-signer` | detached | validator scratch, remove |
| `s3-library` | `work/dk-f5789d7b/s3` | landed; untracked empty `.tmp`, remove by hand |
| `s4-signin`, `s5-players`, `s6-manage`, `review-fix`, `delete-crash` | landed | daily sweep |
| none | `tmp/dk-ca7e77d3-missing-signer` | unmerged throwaway, **delete**, never merge |

`feedback-evidence-*` and `world-evidence-*` folders are evidence; keep them.

## Notes

- Never run Gradle on Valhalla. Emulators on Folkvangr over `ssh folkvangr`; ANU emulators crash.
- Validators: `usage/accounts/dispatch.js` returns at once; wait in the background for the output file or `exitCode` in `<output>.job.json`.
- ANU job waits over 30 s must run in a background subagent.
