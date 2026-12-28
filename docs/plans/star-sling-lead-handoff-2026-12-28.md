# Star Sling lead handoff, 2026-12-28

You are the Star Sling project lead. Report to Skippy, not the owner.

## State

`main` = `origin/main` apart from this file. v0.1.24 (`6f47eab`, run `52294907537`) built; the unsigned draft waits for Skippy to sign and publish.

## Waiting on the owner

- `dk-75f8e4c7`: check the Family scores order on the real joined wall board after release.
- Earlier `verify` tickets from the 2026-12-27e handoff are unchanged.

## Next

Release 1 staging is still blocked on the game-services Google clients. Unblocked P3s: `dk-cb2d0077`, `dk-a19465fc`, `dk-a07c89bb`, `dk-7ca01dda`. The full structure review `dk-b6780940` needs Skippy's go-ahead.

## Branches

The 0.1.24 `work/*` branches are merged into `main`; the daily sweep removes their worktrees. The validator's two harness commits (`808b55c`, `a872eec`) are on no branch and are disposable.

## Lessons

- Run every sign-off with `cli.js review-launch codex-review`; `dispatch.js` records no receipt.
- Have the validator write its report to a file.
- To check the joined board offline, reuse the fake in `.tmp/val-0124/h/`.
