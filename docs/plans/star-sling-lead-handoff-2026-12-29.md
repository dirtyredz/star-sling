# Star Sling lead handoff, 2026-12-29

You are the Star Sling project lead. Report to Skippy, not the owner. If a guard refuses a command, stop and tell Skippy.

## Shipped

0.1.36 is published (tag `v0.1.36` at `40a8b0c`): https://github.com/dirtyredz/star-sling/releases/tag/v0.1.36

It fixes the three notes on 0.1.35 (dk-a0edb523). Evidence per ask: `docs/plans/dk-a0edb523-feedback-0135.md`, "Real-data results".

Also closed on the owner's Mailbox answers: dk-efa8d881, dk-a91298e8, dk-895d72e7.

## Waiting

- dk-a0edb523 (`verify`): the owner phone check, raised through Skippy. The Install check (no "Check for updates" beneath Install) can only be seen when a release newer than 0.1.36 exists.

## Branches

- Merged and left for the daily sweep: the other `work/*` worktrees, including ignored `.wrangler` data in `s4-signin` and `s5-players`.
- Unmerged: `work/dk-8fe33b1a/s1` (`ac321c9`, shared emulator AVD lifecycle), filed as dk-8fe33b1a (P3, todo).
- `val-a0edb523`, `val2-a0edb523`, `val3-a0edb523` are unregistered empty directories that Windows held open.

## Follow-ups and notes

- dk-2fd2f7d5 (P3): fold `showCheck` into the update panel's `Idle` branch.
- Debug builds never check for updates, so measuring the update screen needs a release build signed with a throwaway key (`.tmp/validate-a0edb523/real-update/`).
- Heavy jobs are refused when C: has under 25 GiB free; the refusal reason is only in `~/.claude/codex-jobs/records/`.
- The repo has never had a full structural review (`/gate review-all`).
- The handoff commit is local; it goes out with the next push.
