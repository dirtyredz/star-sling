# Decisions

- First names use Unicode NFC and lowercase keys. Keep the display spelling. Sharing a name intentionally shares a best.
- A maximum upsert tolerates delayed or repeated posts. Store only canonical name, display name and best. Keep abuse controls separate from player data.
- Open registration avoids device setup. A token identifies an installation. Anyone can register, and clearing app data creates a new identity. Duration checks reject implausible claims but cannot prove a run happened.
- Use Android's built-in SQLite for transactional cache and pending maxima without a new runtime dependency. Local-only runs remain eligible for sharing after a configured update. Remote-only players stay out of the recent picker.

- 2026-12-24: Balloon theme kept; art, name, sounds, text and layout are original (Skippy steer).
- 2026-12-24: Scores and leaderboard live server-side in one shared store (owner).
- 2026-12-24: Owner chose one native Android app for phone and board ("why not an android app that both can install"); web-first dropped.
- 2026-12-24: Mockups approved (relayed by Skippy), including the slingshot instead of a cannon.
- 2026-12-24: Board mode is opt-in through an explicit launch extra set by FCC. Star Sling owns the fixed three-minute idle timeout; FCC does not pass or configure it. See the [board launch contract](ARCHITECTURE.md#board-launch-contract).
