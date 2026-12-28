# Star Sling lead handoff, 2026-12-28 (c)

You are the Star Sling project lead. Report to Skippy, not the owner. If a guard refuses a command, stop and tell Skippy.

## In progress: release 0.1.27

`main` is not pushed. Candidate with the version bump: `008e3a7` (0.1.27, code 28); later commits are docs only.

Steps left, per Skippy's ruling of 2026-12-28:

1. Scoped sign-off (`.tmp/signoff/report3.md`, brief `brief3.md`): quote the VERDICT to Skippy.
2. Release checks on `3f8b31f`: upgrade from v0.1.26 PASS; API 29 signer check running (`.tmp/release-0127/`). Instrumented 6/6 PASS. `release-drift` passed at `07a1bd9`; re-run it on the SHA you tag.
3. On PASS: push, tag `v0.1.27`, send Skippy the CI run ID for signing (profile star-sling).

Release evidence and unmeasured items: `docs/plans/star-sling-0127-validation.md`.

## What 0.1.27 ships

dk-4e34780e, dk-813a354c, dk-c1888559, dk-d5d0e7ad, dk-93e039fb, dk-c8a10148, dk-f5b06ef0 (all `verify`), dk-c6c504f9 (done, narrow).

## After the tag

- Merge the podium `work/dk-4f603f76/s3` (`c56245f`), owner said "Build it". ANU fastCheck passed (`j-my7gkur18af77ca4`); androidDebug and Folkvangr validation not run. Spec: the portrait mockup `docs/mockups/board-players-podium.png`; validate in board mode: top 3 in Family scores order, tapping a spot opens that player, all 8 fit. It predates the updater fix on main, so merge main first. Its builder had no guard-stop line and no ANU access.
- Skippy asks the owner to run dk-feef2d58 on the real wall board.

## Follow-ups filed

dk-feef2d58, dk-eb7b6f8b, dk-a0a16f7a.

## Branches

- In flight: `work/dk-4f603f76/s3` at `c56245f` (podium, unmerged, worktree `.worktrees/star-sling/podium-3`).
- Everything else is merged into `main`; the daily sweep removes worktrees. `val-0127` is a detached validator checkout and can be removed.

## Also waiting

- Release 1 staging is blocked on the game-services Google clients. dk-b6780940 needs Skippy's go-ahead.
- The repo has never had a full structural review (`/gate review-all`).
