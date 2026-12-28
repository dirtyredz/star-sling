# Star Sling lead handoff, 2026-12-27 (fifth)

You are the Star Sling project lead. Report to Skippy, not the owner.

## State

`main` = `origin/main`. Nothing is in flight and no review is pending. Latest release is **v0.1.23** (run `52202436097`, signed and published by Skippy).

## Waiting on the owner's phone check (`verify`)

- v0.1.23: `dk-a93350ed`, `dk-e0deeb76` (Settings on Store; the player chip there now shows only the picture), `dk-9c56eea0`, `dk-7e030ed0`. The wall board itself was not checked.
- v0.1.22: `dk-4718ee96`, `dk-0fb3fc28`, `dk-e8490113`.
- Older: `dk-8a29a3f4`, `dk-df8e5657`.

## Next: Release 1 staging (blocked)

Waits on the game-services Google clients (Needs You `star-sling-google-clients`) and accounts enabled on staging. The signer is ready. Checklist: `docs/plans/star-sling-release1-staging-acceptance.md`. `dk-2bdced69`, `dk-8c8e06c8` and `dk-ca7e77d3` stay `verify` until then. Turning World on needs the game-services library at `24b460e` or later (`docs/plans/star-sling-world-play.md`).

## Unblocked work, all internal cleanup (nothing the owner would see)

From the 2026-12-27 age check of every open item:

- P2: `dk-33e0b7f1` (updater flow, install safety, large), `dk-47af3427` (one storage owner per board scope), `dk-a8d2cf77` (move music and update-flow code; last-pop cut needs a listen), `dk-ad255168`, `dk-ab3a5d8e`, `dk-7d4aa9a9`, `dk-863528a1`, `dk-d26d284a` with `dk-5e680e78` (package regrouping).
- P3 follow-ups from 0.1.23: `dk-8a70711f` (Back handling in two places), `dk-75f8e4c7` (wall-board Scores lists unplayed names above the podium; user visible).

The five Worker-side items moved to game-services.

## Branches

No unmerged branches. The remaining worktrees under `.worktrees\star-sling\` are landed and left to the daily sweep. `*-evidence-*` folders are evidence; keep them.

## Notes

- Never run Gradle on Valhalla. Emulators run on Folkvangr over `ssh folkvangr`; ANU emulators crash.
- Validators: `usage/accounts/dispatch.js` in a background Bash call that waits for the output file.
- The push gate cannot inspect a tag that is created in the same command; create the tag first, then push it.
