# v0.1.5: choose a start level (dk-e7133847)

Owner asks: "only if a person has passed a level should there be a second screen that will let you choose to start at that level." (2026-12-24, relayed by Skippy)

Amended owner ask (2026-12-24, 10:38 PM CT): "correction to my level design, you have to complete the level to start at that level, so if i hit level 3 but only got 0-29 i would start at level 2".

Status: owner approved both recommendations (Mailbox, 2026-12-24 10:34 PM CT). Building.

Build detail: a pending upload must keep its start level (SQLite schema 5, one column, existing rows 1), since a carried run is shorter than timing 5 allows. Version 6 accepts startLevel 1..334 with score >= 30 x (startLevel - 1) and durationMs >= floor((score - 30 x (startLevel - 1)) / 30) x 2500.

Plan (light):
- Goal: a player can start only at a level they have completed. One who has completed level 2 or more gets a level picker (1 to the highest completed) after choosing their name; everyone else goes straight into level 1.
- (a) Recommended: unlock is per player name, derived from that name's best on the shared leaderboard: highest start = max(1, floor(best / 30)). No new storage, syncs phone and board already. Best 0 to 59 means level 1 and no picker; an existing best of 60 unlocks level 2. Offline, it uses the locally known best.
- (b) Recommended: starting at level N begins the total at 30 x (N - 1), so level 2 plus 10 pops is 40. It cannot lift a best without real new pops, since the player already holds at least that total. No leaderboard level column.
- Area: Android RunEngine (start level), the start flow (picker screen), ScoreApi; Worker src/worker/scores.ts: new timing version 6 with a startLevel field, minimum duration counts only levels actually played. Versions 0.1.1 to 0.1.4 stay accepted. No D1 migration.
- Anti-cheat note: a claimed start level lowers the time floor, so a forged post gets easier. Accepted risk for a family game; scores keep the 9,999 cap and device rate limits.
- Acceptance: no picker when the highest start is 1 (best under 60); picker offers 1..highest, shown only when highest > 1; chosen level sets the swing speed (60 + 10 x (N - 1)) and starting total; a start at level 2 plus 10 pops records 40.
- Out of scope: leaderboard level display, per-device settings, checkpoint resume, sounds.
- Fast gate: npm gate with dry runs, ANU fastCheck (no local Gradle), dk check.
- Validation: independent validator runs the Worker compatibility driver on the pre-change and built SHAs (old versions still accepted, version 6 boundaries); picker and totals are the owner's phone check.
- Release: version 0.1.5 (code 6), Worker deploy before signing.
- Baseline: `56c7f59` (v0.1.4), from source: every game starts at level 1 with total 0, there is no picker, and the Worker accepts timing versions unversioned/3/4/5 and rejects 6. The validator measures its driver on this SHA.
