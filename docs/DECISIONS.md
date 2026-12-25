# Decisions

- One launch determines the whole score. Measuring the arrow tip against the drawn circles keeps timing independent of screen size. Hit timing and the Worker minimum do not depend on the viewport. The recorded duration includes the visible exit flight, which does. Aim within about +/-0.554 degrees for 30, +/-0.957 for at least 20 or +/-2.014 for at least 10.
- Old totals and single shots are incomparable. Start fresh locally and on D1, retaining recent names for shared devices. Keep v0.1.0 isolated until both devices upgrade, then retire its route and key before going public.

- First names use Unicode NFC and lowercase keys. Keep the display spelling. Sharing a name intentionally shares a best.
- A maximum upsert tolerates delayed or repeated posts. Store only canonical name, display name and best. Keep abuse controls separate from player data.
- Open registration avoids device setup. A token identifies an installation. Anyone can register, and clearing app data creates a new identity. Duration checks reject implausible claims but cannot prove a run happened.
- Use Android's built-in SQLite for transactional cache and pending maxima without a new runtime dependency. Local-only runs remain eligible for sharing after a configured update. Remote-only players stay out of the recent picker.

- 2026-12-24: Balloon theme kept; art, name, sounds, text and layout are original (Skippy steer).
- 2026-12-24: Scores and leaderboard live server-side in one shared store (owner).
- 2026-12-24: Owner chose one native Android app for phone and board ("why not an android app that both can install"); web-first dropped.
- 2026-12-24: Mockups approved (relayed by Skippy), including the slingshot instead of a cannon.
- 2026-12-24: Board mode is opt-in through an explicit launch extra set by FCC. Star Sling owns the fixed three-minute idle timeout; FCC does not pass or configure it. See the [board launch contract](ARCHITECTURE.md#board-launch-contract).
- 2026-12-24: Releases stay on the self-hosted ANU runner after the repo goes public. The signing broker needs a successful CI run id, which building outside Actions would not give.
- 2026-12-24: The only workflow runs on `v*` tags. Right after the flip, set fork-PR approval to `all_external_contributors`, read it back and never approve a fork run. A fork PR can add a workflow that targets the runner, and that setting is the only guard.
- 2026-12-24: Phone updates read public GitHub releases without a token, so no device holds a credential. The app verifies the download against the pinned signer before handing it to Android.
