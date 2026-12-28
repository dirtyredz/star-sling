# Star Sling lead handoff, 2026-12-27 (second)

You are the Star Sling project lead. Report to Skippy, not the owner.

## Shipped

- **v0.1.19** (tag on `7ce0a79`, run `52130063093`): the player hub's bottom button reads "Main Menu" (`dk-f95dcb5f`). Validator PASS, sign-off PASS. Check the run result and that Skippy signed it. `dk-f95dcb5f` stays `verify` until the owner's phone check.
- **v0.1.20** (tag on `28f0475`, run `52143654880`): compact phone Scores screen (`dk-df8e5657`), validator PASS (1 to 5 full rows), sign-off PASS. Stays `verify` until the owner's phone check; the owner is waiting on it to give feedback.
- `dk-90a633b9` (Android 9/10 signer read) closed on a validator PASS. The fix had shipped since v0.1.13. The check now runs on Folkvangr.
- `dk-b0c0a289` and `dk-30571a84` closed on the owner's phone check.

## Next, in order

1. **Owner feedback on v0.1.20**, if any.
2. **World play build** (`dk-991b0719`), approved by the owner: [star-sling-world-play.md](star-sling-world-play.md), "Owner approval". Release 1 first. Take the independent pre-change baseline before any developer dispatch.
   - Game-services Release 1 is pushed (Skippy, 2026-12-27): **build against `db1ae6a`**. Wire fields are in game-services `docs/API.md`. Accounts are off.

## World play notes

- Owner ask 17: the server score check must be invisible. Review every Results and offline sharing message against it before building S7/S8; the approved sheets `ranked.png` and `turns.png` still show sharing messages.
- Owner answered 2026-12-27: no "another random name" button (Mailbox `starsling-another-name-control-1227`). There is no parent rename, automatic or typed. A family-board name changes only by removing and re-adding, which loses history. Under-13 devices share only picked names on family boards, never typed ones (owner, 2026-12-28). Build no such button.
- Skippy briefs the game-services lead from the plan section "Release 1 service slices and API contract". Game-services defines the wire field names in its `docs/API.md`.
- The mockup page is static because the review host blocks scripts. `index.html` is hand-kept; `pack.js` and `sheets.*` only regenerate the PNGs. Published: https://dirtyredz.com/review/star-sling/20261227T151910639Z-world-play/

## Still waiting on the owner

- Wall board hub and Store check: `dk-867f4728`. No input while the board is in use.
- Phone check of v0.1.19 and v0.1.20.

## Branches and worktrees

Only `main`, in `C:\Users\dirty\projects\star-sling`. No other local or remote branches, worktrees or stashes. This handoff is the last commit on `main`.

## Running

Only the watch on release run `52143654880`, if it has not finished.

## Notes

- Never run Gradle on Valhalla. Fast gate on ANU; emulators on Folkvangr with `-gpu host` (runbook: anu-mcp `docs/runbooks/folkvangr.md`). Validator folders are under `C:\ci\validator\star-sling\`; `cache\gradle` there is warm.
- Validation goes to the launcher `decide diagnosis` returns; prepend `~/.claude/agents/validator.md`.
- Run a sign-off with `node ~/.claude/hooks/usage/cli.js review-launch codex-review`. A direct `dispatch.js` run records no receipt and the push gate stays shut.
- Managed dispatches need a `Plan:` line in the brief. `visual` work is redirected to Astra.
- `.worktrees\star-sling\val-menu` is an empty directory a process still held.
