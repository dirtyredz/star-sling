# Star Sling lead handoff, 2026-12-27 (second)

You are the Star Sling project lead. Report to Skippy, not the owner.

## Shipped

- **v0.1.19** (tag on `7ce0a79`, run `52130063093`): the player hub's bottom button reads "Main Menu" (`dk-f95dcb5f`). Validator PASS, sign-off PASS. Check the run result and that Skippy signed it. `dk-f95dcb5f` stays `verify` until the owner's phone check.
- `dk-90a633b9` (Android 9/10 signer read) closed on a validator PASS. The fix had shipped since v0.1.13. The check now runs on Folkvangr.
- `dk-b0c0a289` and `dk-30571a84` closed on the owner's phone check.

## Next, in order

1. **Scores declutter** (`dk-df8e5657`), its own light slice, ship early (Skippy, 2026-12-27). Mockup: `docs/mockups/world-play/scores.png`, frames 3 to 5: one-line rows, Hide and Report behind the row menu, tap a row to play as that player, bottom button **"Main Menu"**. The World tab is part of the World build, not this slice. Screen: `src/android/app/src/main/kotlin/com/dirtyredz/starsling/scores/LeaderboardScreen.kt`.
2. **World play build** (`dk-991b0719`), approved by the owner: [star-sling-world-play.md](star-sling-world-play.md), "Owner approval". Release 1 first. Take the independent pre-change baseline before any developer dispatch.

## World play notes

- Owner ask 17: the server score check must be invisible. Review every Results and offline sharing message against it before building S7/S8; the approved sheets `ranked.png` and `turns.png` still show sharing messages.
- Keep the "Give me another random name" button (Skippy; the owner can drop it on the feel check, do not re-ask).
- Skippy briefs the game-services lead from the plan section "Release 1 service slices and API contract". Game-services defines the wire field names in its `docs/API.md`.
- The mockup page is static because the review host blocks scripts. `index.html` is hand-kept; `pack.js` and `sheets.*` only regenerate the PNGs. Published: https://dirtyredz.com/review/star-sling/20261227T151910639Z-world-play/

## Still waiting on the owner

- Wall board hub and Store check: `dk-867f4728`. No input while the board is in use.
- Phone check of v0.1.19.

## Branches and worktrees

Only `main`, in `C:\Users\dirty\projects\star-sling`. No other local or remote branches, worktrees or stashes. This handoff is a local commit on `main`, not pushed.

## Running

Only the watch on release run `52130063093`, if it has not finished.

## Notes

- Never run Gradle on Valhalla. Fast gate on ANU; emulators on Folkvangr with `-gpu host` (runbook: anu-mcp `docs/runbooks/folkvangr.md`). Validator folders are under `C:\ci\validator\star-sling\`; `cache\gradle` there is warm.
- Validation goes to the launcher `decide diagnosis` returns; prepend `~/.claude/agents/validator.md`.
- Run a sign-off with `node ~/.claude/hooks/usage/cli.js review-launch codex-review`. A direct `dispatch.js` run records no receipt and the push gate stays shut.
- Managed dispatches need a `Plan:` line in the brief. `visual` work is redirected to Astra.
- `.worktrees\star-sling\val-menu` is an empty directory a process still held.
