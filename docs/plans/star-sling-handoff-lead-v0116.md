# Star Sling lead handoff: 0.1.16 published, lead stood down (2026-12-27)

Ask Skippy only. No Gradle or emulator on Valhalla. No score loss, ever.

## State

- **v0.1.16 (store and player hub) is published** (tag `v0.1.16`, `8e494a1`, CI run `52067620163`). Skippy is putting the owner device check in Needs You.
- Evidence and the debug-build gap: the Validation section of `star-sling-store-integration.md`. Reports are under `.tmp\validate-store`, `-store2`, `-store3`.
- The four structure lenses ran after release on `v0.1.15..v0.1.16`: P2 findings only, no code changed. Reports are in `.tmp\review-store-lens`.
- v0.1.15: the owner confirmed the phone screen. The wall board was not yet updated.

## Next

1. After the owner checks the installed build, close `dk-66784681` and, if a previous background survived and can be changed and reselected, `dk-f8ab900f` (settle its two open notes first).
2. Close `dk-35a6a3d0` once the wall board runs 0.1.15 or later.
3. Review follow-ups: `dk-b1aa4d20`, `dk-95af7f2d`, `dk-f4a61182`, `dk-9595f8c7`, `dk-ac444e4f`. Store lenses: `dk-378bfab7`, `dk-32f0a17d`, `dk-790b405f`, `dk-ef61660b`, `dk-67ad5f08`, `dk-de81aae1`, `dk-ff7ad15e`.
4. Skippy is having game-services track the FCC broker, which can still write to the backend.

## Test machines

- ANU's emulator has been crashing; validators use Folkvangr (`anu-mcp` `docs/runbooks/folkvangr.md`). One QEMU access violation there too under SwiftShader; `-gpu host` passed.
- Skippy relayed an owner ruling that Folkvangr can run several heavy jobs. The runbook still says one emulator per machine.

## Open branches and worktrees

| Branch or folder | State |
|---|---|
| `main` | Landed and pushed |
| `work/dk-35a6a3d0/smockup` | Mockups also on `main`; delete once `dk-35a6a3d0` closes |
| `work/dk-98c37afe/v016` | Not merged; its item is done. Check it holds nothing needed, then delete |
| `work/dk-3a609342/smockup`, `.worktrees\star-sling\phone-one-player-mockup` | Approved phone mockup; its item is done, so it can go once confirmed not needed |
| `.worktrees\star-sling\child-names-build` | Leftover folder held open by another process; delete later |

No agents, jobs or background commands of this lead are running.
