# Star Sling lead handoff (release 1; written 2026-12-26, 2:55 PM CT)

`W` = `C:\Users\dirty\projects\.worktrees\star-sling`. Ask Skippy only, never the owner. No Gradle or emulator on Valhalla. No score loss, ever. Skippy rotates the lead once the history-fix build lands; start nothing new before that.

## Running agents

See the latest report to Skippy. History fix, F3 tooling, updater kit and lens fixes are merged into local `main`. Both validators PASSED (`W\validate-r1\.tmp\verdict.md`); no emulator or AVD is held.

## Owner decisions today

1. Under-13 (`star-sling-u13-old-history`): "Ship now, restore the view later" (`dk-92dcda1b`). Recorded in `star-sling-under13-names.md` (`b2cdd87`). Note: "the device that has the kids scores is the board and doesnt even have a google acct signed in atm".
2. All devices (`star-sling-0113-history-hidden`): "Fix it first: keep old scores visible, make traps recoverable". A not-yet-verified legacy device (wall board included) keeps showing its old scores; an "Under 13" mis-tap is changeable behind the grown-ups check; a not-a-member or 401/403 check leaves `scores.db` attached and retryable. Reverses `star-sling-family-boards.md` line ~96 (owner-authorized; the developer records it).

## Queue

1. DONE: push gate passed (round 5 sign-off).
2. DONE: `main` and tag `v0.1.13` pushed at `46d68c9`; unsigned draft from run `52024254840`. **Skippy signs = publishes** (`publish.mjs` ends with `gh release edit --draft=false --latest`); **only after F3 is verified**.
3. F3 per `docs/plans/star-sling-f3-runbook.md`: live commands need clean `main` = `origin/main`. Report to Skippy before the live migration (inventory result, rollback rehearsal result, exact commands) and wait for confirmation. Quiet moment. Staging runs `7702f68`; rehearsal step B deploys HEAD and is the first real test of `recover` and Worker `rollback`.
4. Verify live, then Skippy signs, which publishes. Wall board install: runbook section "Family devices after publish".

## Done today

- F2 validator PASS, sign-off, pushed: `origin/main` = `b95d72e`. Not tagged.
- su13 validator PASS on `3f0bb53` (`W\validate-su13\.tmp\verdict-su13b.md`). The earlier INCONCLUSIVE was the brief forbidding the synthetic token. Its Codex transcript holds one synthetic staging token.
- Local `main` = `b2cdd87` + this handoff, unpushed. Gate: 15 files claimed, last verdict FAIL.

## Branches

| Branch (worktree) | SHA | State |
|---|---|---|
| `work/release1/history-fix` (`W\history-fix`) | `a36bfc4` | Validator PASS, merged into local `main`; delete after push |
| `work/release1/f3` (`W\f3`) | `fe309f2` | F3 runbook + tooling; lenses run on `7b18a05`, fixes in `1362006` (73/73), runbook addition `fe309f2`. Merged into local `main`, validator PASS; needs sign-off with the push |
| `work/updater-signer/kit` (`W\updater-kit`) | `553bedc` | Test kit, from `3f0bb53`. Merged into local `main`; delete after push |
| `work/release1/u13` (`W\release1-u13`) | `3f0bb53` | Landed in local `main`; delete after push. Contains su13 (`9c77e1f`) and `work/updater-signer/s1` (`579b6dc`) |
| `work/release1/f2` (`W\release1`) | `b95d72e` | Pushed; delete |
| `work/dk-7fed9e04/{sf1,sf2,su13}` (`W\boards-f1`, `boards-f2`, `boards-u13`) | `41315cb`, `7702f68`, `9c77e1f` | Landed; delete |
| `work/dk-da56e5fe/{s1,s2fix}` | `8ce25d3`, `e8d7c04` | Landed and pushed; delete |
| `W\validate-su13`, `W\validate-f2` | detached | Validator worktrees; remove (keep `.tmp` reports first) |
| `work/child-names/plan` (`W\child-names`) | `6ab5d4d` | Plan only, after release 1 (`dk-a81c9954`) |
| `work/dk-66784681/s2` (`W\store-s2`) | `effc574` | Store slices, after release 1 |
| `work/dk-14706238/{s2a,s2b,s2c,s2d,smockups,sstaging}` | as in the accounts handoff | Superseded by F2 |

Other older worktrees are from shipped releases; the daily sweep handles them.

## After release 1

`dk-a81c9954` child names (approved; large path), `dk-650cfd0b` key-runner validation and FCC command retirement, store s2, `dk-92dcda1b`. Lens P2s filed today: `dk-47af3427`, `dk-a93350ed`, `dk-021bf960`, `dk-ab3a5d8e`, `dk-863528a1`, `dk-d26d284a`.
