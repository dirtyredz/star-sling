## Chosen scope

Lead decision after the plan trimmer, 2026-12-26. No Owner asks row is cut or narrowed. Release 1.

1. `sharing/BoardStore.kt`: an Under-13 device never opens `scores.db` or `local.db` for Family (board 0 included; it gets `board-0.db`).
2. The 18 picture names are the picked names. In Under-13 Family, `players/NameScreen.kt` shows the picture grid instead of name entry; existing roster players stay selectable.
3. One guard beside `players/SharedNamePolicy.kt`, applied in `canPlay`: an Under-13 joined device accepts only a catalogue name or a board-returned name, board 0 included.
4. Remove `UNDER_13_ONLINE` and the unavailable branch; child wording says the name is picked.
5. One JVM test file covering 1 to 3 (a typed sentinel is rejected on boards 0 and N), replacing the offline-only expectation.
6. `docs/DECISIONS.md`, `docs/FEATURES.md`, one line in `docs/GOTCHAS.md`.

Cut: new child databases, 72 aliases and their picker, outbound authority layer, picture invitation entry (a code is not a name), connected storage test, request observer. Deferred to Docket: viewing an Under-13 upgrader's earlier local games (files stay untouched).

### Validation (replaces the section below)

- **Claim:** an Under-13 device joins and plays a family board without sending a typed name or losing earlier scores and pictures.
- **Metric:** requests from the Under-13 device containing a typed sentinel name not on the board; lost or lowered scores; changed pictures.
- **Method:** independent validator, headless ANU emulator, staging: one fresh install and one in-place upgrade from v0.1.12 (best and picture set first); join, play a picked and an existing player, edit the picture, restart, reconnect. Capture requests with a positive control.
- **Target:** zero sentinel occurrences, zero losses, join completes.
- **Baseline:** v0.1.12 `705beca` has no Under-13 Family path (0 joins possible).

## Owner asks (verbatim)

| # | Owner's words (verbatim, with source) | Slice | Real-data acceptance check | Status |
|---|---|---|---|---|
| 1 | “Typed names stay on the device” — owner, Mailbox 2026-12-26, “Under-13 names on family boards” | U1–U4 | Earn a best and change a picture before choosing Under 13. Join, restart and reconnect. Inspect every outbound request and the second member’s standings. The typed name never leaves the device. | kept |
| 2 | “typed names stay on the child's device; others on the board see a picked name or picture.” — chosen Mailbox option, same source | U2–U4 | Play under a picked name and picture. Another member sees that combination and the earned best. Device play retains the original typed player. | kept; one check deferred with owner OK (below) |
| 3 | “Age restrictions apply to the device. Player names have no age classification. Adding a child's name on an adult's device leaves the device's status unchanged.” — `docs/plans/star-sling-accounts.md`, row 7 | U1, U4 | Add players on both age bands, restart and confirm each device retains its access and entry controls. | kept |
| 4 | “A device identified as under 13 may join private family boards, but is excluded from the worldwide leaderboard, even when signed in.” — same plan, row 8 | U1–U4 | Join an occupied private board, improve an existing player’s best and confirm no World entry or request exists. Repeat signed-in exclusion when World ships. | kept |
| 5 | “I intend to reuse the same Account & Recovery setup planned for Star Sling in other apps too, including Math Hyperdrive.” — owner, Skippy relay, 2026-12-26 | After release 1 (dk-4f25f349) | A second app can adopt the age gate and picked names through a shared module. No release 1 change. | kept |
| 6 | “That ask also applies to 13+ and kids names though.” — same source, extending the ask above | After release 1 (dk-4f25f349) | A second app can adopt the age gate and picked names through a shared module. No release 1 change. | kept |
| 7 | “Essentially our own plugin becuase math hyperdrive will have family boards and world leader board aswell” — owner, Skippy relay, 2026-12-26 | After release 1 (dk-4f25f349) | The age gate and picked names move into the shared plugin. No release 1 change. | kept |

**Owner approval, 2026-12-26 (Mailbox `star-sling-u13-old-history`, answer 76873a04):** "Ship now, restore the view later". Row 2's "Device play retains the original typed player" is deferred to `dk-92dcda1b` for a device used before the age question and then set to Under 13: its old local history stays on the device, unshown, in 0.1.13. Owner note: "the device that has the kids scores is the board and doesnt even have a google acct signed in atm".
