# World play S0 baseline notes (dk-991b0719)

Collected 2026-12-27 by the star-sling lead, read-only, from repository files and GitHub. Nothing was read from the live service. Re-check every value before developer dispatch.

| Fact              | Value                                                                                                                                                            | Source                                                         |
| ----------------- | ---------------------------------------------------------------------------------------------------------------------------------------------------------------- | -------------------------------------------------------------- |
| App release       | `v0.1.18`, tag on `24bfe5c`; includes `dk-b0c0a289` and the small-phone hub fix `dk-30571a84`                                                                    | GitHub releases                                                |
| App repo          | `origin/main` `b3f979b`; local `main` `3d68146` (plan and mockups, unpushed)                                                                                     | git                                                            |
| Small-phone hub   | All buttons fit at 720x1600, 320 dpi on `9e9db5b`                                                                                                                | `.tmp/validate-3057/report.md`                                 |
| Service repo      | game-services `main` `34ee2f2`                                                                                                                                   | git                                                            |
| Production Worker | version `9d45afd1-452b-4982-b531-b6ce9eaef3d7` from `7cd7ad4`                                                                                                    | game-services handoff and S1 outcome (recorded, not read live) |
| Production D1     | `042df20f-2b0c-4933-87b4-bfa70fa54495`, ledger through `0009`                                                                                                    | same                                                           |
| Production flags  | `BOARD_SHARING=family`, `WORLD=off`, `TEST_ACCOUNTS` not bound, so `/v3` and the support pages return 404                                                        | same; `src/worker/index.ts`, `scripts/cloudflare/deploy.mjs`   |
| Staging           | D1 `bb9717e2-ac5e-4953-ba15-1fa996a92941`, all ten migrations; Worker version `5d1f4a91-6b53-437c-a7d6-a69526496556` from `a30a349`; `WORLD=off`; synthetic data | game-services handoff                                          |

## Not done

- No independent pre-change validation; it runs before the first developer dispatch.
- No live inventory of the Worker or D1.
- Game-services has no open lead. It also lists "before real players: privacy, consent and SDK review, World word-catalogue review, deletion-request ownership check, backup retention". These gate switching World on.
- The game-services chosen scope expects Star Sling to adopt the Family library; this plan defers that (`dk-8fac9a1a`).
