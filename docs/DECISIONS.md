# Decisions

- 2026-12-26 — Owner approvals af988084 and 64c9fa31 pair the Store with a player hub before play. A single tap unlocks and equips a free item. The Store replaces the Settings background chooser and keeps the existing preference. Collections stay local per player and board until personal accounts can link them across installations.

- The owner chose one launch per level. A perfect 30 earns another shot at 10 degrees per second more, starting at 60. A partial stack ends the game and counts toward the total. Measuring the arrow tip against the drawn circles keeps timing independent of screen size. Hit timing and the Worker minimum do not depend on the viewport. The recorded duration includes the visible exit flight, which does. Aim within about +/-0.554 degrees for 30, +/-0.957 for at least 20 or +/-2.014 for at least 10.
- 2026-12-25 — Owner answer fc35aa4b replaces the level cycle from dk-b1803cba. Players keep one background on this device, starting with Sunset Clouds. The five alternatives are free for now. Purchases are deferred.
- The owner kept public single-shot bests on the same board as level totals. Both count balloons popped. Legacy clients reject any score over 30, so only clients requesting totals receive larger values. The earlier v0.1.0 totals used incompatible rules, so that board and shared key remain retired. Its D1 table stays and local upgrades retain recent names only.

- First names use Unicode NFC and lowercase keys. Keep the display spelling. Sharing a name intentionally shares a best and picture.
- A maximum upsert tolerates delayed or repeated posts. Store canonical name, display name and best in the score row. Keep abuse controls separate from player data.
- The owner approved the redrawn flat pictures in docs/mockups/avatar-*.html. Permanent IDs 0–11 are Fox, Orbit, DJ, Shark, Arcade, Hawk, Rocket, Ninja, Prism, Viper, Racer and Storm. IDs 12–17 append Heart, Bunny, Bloom, Kitten, Berry and Bee from visual-picker.html. Unchosen names keep the canonical name hash modulo twelve so adding art never changes their pictures. A separate last-write-wins PUT lets players change a picture without beating a score and keeps published score formats intact.
- Open registration avoids device setup. A token identifies an installation. Anyone can register, and clearing app data creates a new identity. Duration checks reject implausible claims but cannot prove a run happened.
- Use Android's built-in SQLite for transactional cache and pending maxima without a new runtime dependency. Local-only runs remain eligible for sharing after a configured update. Remote-only players stay out of the recent picker.

- 2026-12-25: Sound effects are synthesized by a checked-in script and committed as WAV files, with no third-party audio and no music (dk-3afeab5c).
- v0.1.9 adds independently switchable original gameplay music in a separate pool to preserve effect voices. Rendering effects at 48 kHz is a precaution. Pop latency remains unmeasured, especially at rising playback rates.
- v0.1.10 requests low latency on one warm AudioTrack after the owner still heard lag. Precomputing the pitch steps keeps the output rate fixed. Log output timing in release builds and leave the visual timing unchanged. The owner wants music on every screen.
- 2026-12-24: Balloon theme kept; art, name, sounds, text and layout are original (Skippy steer).
- 2026-12-24: Scores and leaderboard live server-side in one shared store (owner).
- 2026-12-24: Owner chose one native Android app for phone and board ("why not an android app that both can install"); web-first dropped.
- 2026-12-24: Mockups approved (relayed by Skippy), including the slingshot instead of a cannon.
- 2026-12-24: Board mode is opt-in through an explicit launch extra set by FCC. Star Sling owns the fixed three-minute idle timeout; FCC does not pass or configure it. See the [board launch contract](ARCHITECTURE.md#board-launch-contract).
- 2026-12-24: Releases stay on the self-hosted ANU runner after the repo goes public. The signing broker needs a successful CI run id, which building outside Actions would not give.
- 2026-12-24: The only workflow runs on `v*` tags. Right after the flip, set fork-PR approval to `all_external_contributors`, read it back and never approve a fork run. A fork PR can add a workflow that targets the runner, and that setting is the only guard.
- 2026-12-24: Phone updates read public GitHub releases without a token, so no device holds a credential. The app verifies the download against the pinned signer before handing it to Android.
- The owner lets a player start at any level they have reached (2026-12-25, replacing completed levels only; highest start = floor(best / 30) + 1, so the picker appears from a best of 30). The unlock is the higher of that and the level the name opened on this device. The latter is kept in its own `levels` preferences the moment a level opens, so quitting mid-run keeps it, scores.db is untouched and there is no D1 migration. The total starts at 30 x (N - 1), so resuming an unsaved run can record the levels already cleared as a best. The Worker trusts the claimed start level, which lowers the time floor for a forged post. Accepted for a family game.
- 2026-12-25: Owner chose Level and progress at the side so balloons reach the top of the screen.
- 2026-12-25: The owner chose a Settings button on menus and a Settings action inside Pause. This keeps launch taps and the playfield unchanged.
- 2026-12-25 ? Family boards belong to all members so shared history survives the creator?s departure. Registration identifies an installation. Membership determines access. Board 0 keeps its original scores and pictures for published clients.

- Family release 1 uses one membership per installation. Any member can play every shared name and manage the board. Leaving preserves other members’ access. Local play is immediate and separate. The age band belongs to the device. Under-13 online access remains disabled pending privacy review. Account recovery and World are deferred.
