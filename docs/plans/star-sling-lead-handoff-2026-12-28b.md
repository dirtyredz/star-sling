# Star Sling lead handoff, 2026-12-28 (b)

You are the Star Sling project lead. Report to Skippy, not the owner.

## State

`main` = `origin/main`. v0.1.25 and v0.1.26 are signed and published (Skippy; 0.1.26 is run `52316779103`, tag `66532c1`, published 8:45 AM CT). Commits after the tag are docs only.

Shipped today: tidy, refactor, tooling and docs tickets only. No user-visible change.

## Waiting on the owner

- `dk-75f8e4c7`: check the Family scores order on the real joined wall board (Needs You `starsling-0124-wallboard-check`).
- Earlier `verify` tickets from the 2026-12-27e handoff are unchanged.

## Decided

`starsling-parent-rename-meaning-1228`: nothing to build (see `docs/DECISIONS.md`). `dk-b60a849c` stays open.

## Next

- `dk-4e34780e` (ignored `commit()` failure in `ReachedLevels`): a bug fix, so it needs a diagnosis and its own validation.
- `dk-c6c504f9`: extend the upgrade fixture. Today's checks did not cover `local.db` or `board-N.db`, sharing, add-player outcomes, account and save-status screens, the shared leaderboard or a physical phone.
- Unblocked P3s: `dk list --status todo`. Verify items older than a week first.
- Release 1 staging is still blocked on the game-services Google clients. `dk-b6780940` needs Skippy's go-ahead.

## Branches

Nothing is unmerged or in flight. All local `work/*` branches are landed in `main`, including today's `dk-cb2d0077/s1`, `dk-9ee280d2/s1` and `dk-98a42ac9/s1`. The daily sweep removes their worktrees.

`C:\Tools\star-sling-validate` on Folkvangr and `G:\star-sling-ci\measure-*` on ANU are leftover scratch and can be deleted.

## How releases ran

1. Fast gate on Folkvangr (`fastCheck`, `androidDebug`). The `folkvangr` MCP server must be added to the conversation with `control_session` action `mcp`; it loads on the next incoming message. Never run `androidInstrumented` on ANU.
2. `review-launch codex-review` on main's checkout. Skippy reads the report and approves the gate clear.
3. Folkvangr release checks: the five instrumented cases, in-place upgrade from the last tag with earned data, API 29 signer check. Reports and drivers are in `.tmp/val-0125/` and `.tmp/val-0126/`.
4. Bump `src/android/app/version.properties`, push, tag, send Skippy the tag and run ID.
