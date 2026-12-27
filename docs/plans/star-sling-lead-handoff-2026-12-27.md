# Star Sling lead handoff, 2026-12-27 (lead closing at 300k context)

You are the project lead for Star Sling. Report to Skippy, not the owner. The next work starts when the owner answers the world-play mockups.

## Shipped tonight

- **v0.1.17** (tag on `1e3444b`, run `52080666570`): the level picker and results return to the player hub, the picker shows once per player per app process, "Play again" starts directly, and the hub has "Change level".
- **v0.1.18** (tag on `24bfe5c`, run `52084664492`): every hub button fits at 720x1600. Includes 0.1.17. **Published** with `star-sling.apk` and `SHA256SUMS`.
- Both had a validator PASS and a review sign-off PASS.
- Earlier in the session: `dk-66784681` (store) and `dk-f8ab900f` (background choice) closed on the owner's phone check.

## Waiting on the owner

- Phone check of `dk-b0c0a289` ("Back to {name}" lands on the hub; "Play again" goes straight into the game) and `dk-30571a84` ("Switch player" not clipped). Both are `wip` until then. The push prune marks merged items `done` by itself; set them back to `wip` if it does.
- Wall board hub and Store check: `dk-867f4728`. No input while the board is in use.
- World-play mockup approval: Needs You key `star-sling-world-play-approve-1227`, pack at https://dirtyredz.com/review/star-sling/20261227T092710832Z-star-sling-world-play/

## World play (`dk-991b0719`)

- Plan with Chosen scope and the game-services answers: [star-sling-world-play.md](star-sling-world-play.md).
- S0 baseline notes: [star-sling-world-play-baseline.md](star-sling-world-play-baseline.md).
- Mockups: `docs/mockups/world-play/index.html`.
- **Build nothing until the owner approves.** Then: agree the plan, get a game-services lead, run the independent pre-change validation, then dispatch.
- Deferred: `dk-8fac9a1a` (move Family boards onto the shared library).

### Answers given to game-services

1. Publish: no. The app makes no `AccountSession.publish` call and none is planned, so account or profile deletion leaves that player's Family roster entries; member removal or support removes them, and the privacy copy must say so.
2. Separate module: yes. `InstallationStorage.credential` (currently `internal`) must be public.

## Unpushed local commits on `main` (`origin/main` is `b3f979b`)

| SHA       | Content                                                |
| --------- | ------------------------------------------------------ |
| `78212a9` | Draft world-play plan                                  |
| `dd09dfa` | Chosen scope                                           |
| `3d68146` | World-play mockups                                     |
| `65b2bae` | S0 baseline notes                                      |
| `a984ede` | CLAUDE.md: live backend reads go through game-services |
| `a6cb178` | Game-services answers in the plan                      |

This handoff is one more commit on top.

**The push is held on purpose.** The pre-push gate flags `docs/mockups/world-play/pack.js` and `sheets.js` (~198 lines) as unreviewed code. Skippy agreed to leave them unpushed: the first build slice's review covers them, or that slice deletes them (the PNG sheets stand alone). Do not use `gate-cli discard`.

## Branches and worktrees

Only `main`, in `C:\Users\dirty\projects\star-sling`. No other local or remote branches, no other worktrees, no stashes.

## Running

Nothing: no subagents, background jobs or emulator runs from this lead.

## Notes

- Nothing from Gradle on Valhalla. Builds, emulators and validators ran on Folkvangr (`ssh folkvangr`, own folder under `C:\ci\validator\star-sling\`).
- Emulators: use `-gpu host`, not SwiftShader or off, until anu-mcp's fix (`perfect-tests.ps1` passes SwiftShader, so say so in briefs).
- Never use the FCC broker (`cloudflare-run`) for Star Sling. The old "Star Sling Cloudflare" token is being deleted; live reads go through game-services.
- Validation goes to the Astra launcher `decide diagnosis` returns, not the Agent tool.
- `astra-implementer.md` has no `---` divider, so stripping up to one empties it; prepend the whole file.
- The full structural review was skipped for now on Skippy's instruction.
