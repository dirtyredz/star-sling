# Decisions

- 2026-12-29 (dk-2b0b8bf8). Owner: the Store cards showed only four items, and the home still had a picture link. The phone Store uses three compact columns (two with large text) with one status pill per card. The home shows the picture and name with no link, so pictures are chosen in Store Pictures. This replaces the link from dk-efa8d881. The wall board cards are unchanged.

- 2026-12-29 (dk-fbfb6991). The owner approved [Pictures cards](mockups/store-pictures/index.html) in place of the phone Store picture row. Pictures unlock free per player. Family progress shares gear only, and the chosen picture syncs separately. Purchasing is deferred.

- 2026-12-28 (dk-895d72e7). The owner approved the [phone review](mockups/family-merge/index.html) and chose cross-phone Family sync for unlocked Store items and reached levels. Review precedes copying Device players. Family shares the maximum reached level and combined ownership while each phone chooses its equipment. This supersedes the installation-only collection rule in dk-66784681.

- 2026-12-28 (dk-efa8d881). The owner asked for a spot on the main menu to change the picture. The phone home shows the picture and name with **Change picture**, replacing the no-portrait part of dk-a91298e8. Setup still asks for neither, and the Store header no longer shows the picture.

- 2026-12-28 (dk-a91298e8). The owner approved [one phone home](mockups/combined-home/index.html). Solo play skips identity setup and the portrait editor. Game complete changes only its solo return label to **Main menu**. Family stays join-only and uses its existing player picker. Future Public names stay automatic. The wall board keeps its player hub.

- 2026-12-28 (dk-4f603f76). The owner approved the [portrait podium](mockups/board-players-podium.png) for the joined wall board’s player picker. It shares the Scores podium and keeps rows below it. Separate pencils let players edit their pictures without opening the hub.

- 2026-12-26 (dk-66784681). The owner approved the Store and player hub, then chose option A so every player can review gear before Play. Play again skips the hub. The Store replaces the Settings chooser. One tap unlocks and equips an item for free during testing. Collections follow the player within the current score history on this installation. Cross-device recovery waits for accounts.

- 2026-12-26 (dk-35a6a3d0). The joined wall board lists one player per row so many fit on screen; the owner picked rows over a grid. Tapping the row opens the player hub, editing the picture is a separate action on rows with a score, and the footer stays fixed below the scrolling list.

- 2026-12-26 (dk-3a609342). Phones remember Show more players across launches, initially off. Each score database keeps its own primary so guests can take turns without changing the default. On upgrade use the first eligible local recent, then remembered order. With no history the first completed turn counts, including zero. A hidden or unavailable primary keeps its place when restored unless someone explicitly chooses another.

- 2026-12-28 (dk-813a354c, dk-c1888559). Owner: phones assume one player, so the phone home drops Show more players, Add a player and Change primary player; the family board still plays as other people. This replaces the switch and chooser in dk-3a609342. Stored players, scores and the old switch value stay untouched. The player hub drops the three equipped-item rows because the Store shows them.

- 2026-12-26 (dk-43ef71a7): the cutover to game-services is complete. It is the permanent production operator and alone migrates, deploys and writes to the Worker and D1. Star Sling's script command lines refuse writes with no override. Reads stay.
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

- Family release 1 uses one membership per installation. Any member can play every shared name and manage the board. Leaving preserves other members’ access. Local play is immediate and separate. The age band belongs to the device. Under-13 devices join family boards with picked names only (owner ruling 2026-12-26, typed names stay on the device): the 18 picture names, or a player the board already lists. Their family cache is always a board file, never the device databases. World remains deferred.

- 2026-12-27 (dk-8c8e06c8). A lost response can leave a signed-out phone even if deletion failed. Keep local records until confirmed and require recovery before retrying. Reconfirm sensitive changes after fresh login so no previous choice carries over to another account.

- 2026-12-27 (dk-2bdced69). Personal attachment copies a selected Device player so existing Device and Family history remain independent. Matching spelling grants no ownership. A confirmed combination keeps the higher personal progress, both collections and the selected player's picture and equipment. Typed labels stay local.

- 2026-12-27 (dk-d9ec1f20). Phone account access reuses the device age and grown-up check. A saved key provides a route independent of Google. Creation and recovery are separate choices so a mistaken login cannot silently replace an account. Enrollment copy stays specific to Star Sling.
- 2026-12-26 (dk-7fed9e04). Owner: "Fix it first: keep old scores visible, make traps recoverable". An upgraded device shows its old scores before membership is verified, reversing the family boards plan. A refused check keeps them and can be retried, and an Under 13 answer can be changed behind the grown-ups check. A confirmed departure still hides the old history.

- 2026-12-26 (dk-da56e5fe). Star Sling owns a dedicated Agents credential injected through ordinary `run_with_secrets`. The owner accepted account-wide D1 Write for exports and migration. The runner limits operations to the two pinned ID/name pairs. Workers require Individual Workers Editor on exactly two existing script tags. Never substitute product Admin. Separate migrations from uploads so deploying a version cannot apply held schema changes. Keep FCC available pending independent validation.

- 2026-12-26 (dk-a81c9954). Any admitted adult device with current terms can set up players because family boards have equal members and no parent accounts. Android checks the device age locally behind the grown-up check. The Worker verifies membership and terms. Setup shares the existing canonical identity, best and picture. Under-13 devices still pick picture names or board players and keep typed names local.

- 2026-12-27 (dk-b0c0a289). Owner: level selection happens "the first time you go from player screen to playing"; afterwards Play again. The picked level is remembered per player until the process ends, and Change level on the hub reopens the picker.

- 2026-12-27 (dk-4718ee96). Owner: "Device tab: Remove it; Family only". Scores has no Device/Family toggle. A device on a family board always uses Family, including one that had chosen Device; a device that is not on a board keeps its own scores.

- 2026-12-28 (relayed by Skippy, question `starsling-parent-rename-meaning-1228`). Owner chose option A, nothing to build: "Kids names are just random generated names for the public, their names are only visible to family boards".
