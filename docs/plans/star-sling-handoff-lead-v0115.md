# Star Sling lead handoff: 0.1.15 held at sign-off (2026-12-26)

Ask Skippy only. No Gradle or emulator on Valhalla. No score loss, ever.

## State

- **v0.1.15 is not tagged. There is no run id. Do not sign anything.**
- Pushed `origin/main` is `6accbdc`: the permanent write freeze (`dk-43ef71a7`, done). game-services owns backend deploys, migrations and writes.
- Local `main` is ahead of origin and not pushed: both owner-approved screens (`dk-35a6a3d0` wall-board rows, `dk-3a609342` phone one-player home), version 0.1.15 (16), and docs. App code is that of `2624924`; ANU `fastCheck` passed there.
- The review gate still has this change claimed. Do not push until a sign-off passes.

## Why it is held

Push sign-off round 2 returned FAIL (`.tmp/review-ui/signoff2.out.md`). It accepts the installed-app compare but says the plan also requires checks on an **existing joined Family phone**, which were not run: adult and Under-13 entry, roster selection, hide and restore of the primary, Device/Family switching, offline reopen. No code defect is open. A third round needs Skippy (escalation rule).

Two ways forward, Skippy's call:

1. Run those joined-phone checks on an ANU emulator against staging membership (never the live board; staging writes belong to game-services, so agree that first), then one more sign-off.
2. Amend the plan to drop or defer that line with a stated reason, tell Skippy, then one more sign-off.

After a PASS: `gate-cli.js clear` (alone), `git push` (alone), tag `v0.1.15`, wait for CI green, give Skippy tag and run id. Skippy signs, which publishes.

## Emulator evidence

`C:\Users\dirty\projects\star-sling\.tmp\validate-screens\` (`report.md`, `index.png`, 69 screenshots); verdict in `.tmp/review-ui/validator.out.md`. PASS for upgrade from 0.1.14, all phone checks with adult synthetic data, and 10 full wall-board rows (was 2). Release builds, throwaway signer, offline.

**Unexplained:** the emulator exited twice during gameplay. Both runs were recovered on the same AVD and the outcomes captured. The validator attributed it to the fixture or harness; the cause is undetermined. The contact sheet also shows "System UI isn't responding" dialogs under load.

## Next

1. Release 0.1.15 (above), then close `dk-35a6a3d0` and `dk-3a609342` once installed.
2. Store s2, `dk-66784681` (it touches the same screens, so after 0.1.15).
3. Review follow-ups: `dk-b1aa4d20`, `dk-95af7f2d`, `dk-f4a61182`, `dk-9595f8c7`, `dk-ac444e4f`.
4. Skippy is having game-services track the FCC broker, which can still write to the backend. The script freeze also does not stop hand-run Wrangler or the old Cloudflare token.

## Open branches and worktrees

`W` = `C:\Users\dirty\projects\.worktrees\star-sling`.

| Branch or folder | State |
|---|---|
| `main` (local) | In flight: held at sign-off, owner is the next lead |
| `work/dk-35a6a3d0/smockup`, `W\board-list-mockup` | Mockups also on `main`; delete after the release |
| `work/dk-3a609342/smockup`, `W\phone-one-player-mockup` | The only copy of the approved phone mockup; keep until the release ships |
| `work/dk-66784681/{s1,s2,smockups}` | Filed: `dk-66784681` |
| `work/dk-98c37afe/v016` | Not merged; its item `dk-98c37afe` is done. Check it holds nothing needed, then delete |
| `W\child-names-build` | Leftover folder, another process holds it open. Delete later |
| `.structure-review-signoff` (untracked, repo root) | Gate state; leave it |

No agents, ANU jobs or background commands of this lead are running.
