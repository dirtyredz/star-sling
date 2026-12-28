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

## Update after publish

v0.1.24 is signed and published (Skippy). The owner's wall-board check is in Needs You as `starsling-0124-wallboard-check`; Skippy relays the answer, and a good answer closes `dk-75f8e4c7`.

Every local `work/*` branch is merged into `main` (landed): `dk-2bdced69/delete-crash` (`6f05877`), `dk-2bdced69/review-fix` (`24a6f2f`), `dk-2bdced69/s5` (`7ec6f22`), `dk-33e0b7f1/s1` (`3f2058e`), `dk-863528a1/s1` (`525e27a`), `dk-8a29a3f4/s1` (`7e2cee3`), `dk-8c8e06c8/s6` (`cda1038`), `dk-ca7e77d3/s1` (`5fc653a`), `dk-d26d284a/s1` (`0d3b0ee`), `dk-d9ec1f20/s4` (`b38e461`). Nothing is in flight.

Unblocked backlog for the next batch: P3 todos (`dk list --status todo`), including the four from the 0.1.24 review. Verify items older than a week first.

`C:\Tools\star-sling-validate` on Folkvangr and `G:\star-sling-ci\measure-*` on ANU are leftover scratch and can be deleted.
