# Architecture
## Android

One activity hosts Compose. GameViewModel retains the player and engine over rotation. PlayScreen feeds resumed frame timestamps to RunEngine and captures the last drawn angle on pointer-down. PlayfieldGeometry scales the entire lane around the sling pivot. Flight and column advance consume elapsed time while preserving the sweep.

ScoreStore imports bests.json at SQLite database creation and deletes it once that commits. One transaction records the maximum, active duration, pending flag and recent-player order. Results and retry wait for that commit, and it completes even if the activity finishes first. ScoreRepository posts pending rows then reads standings on completion, foreground, leaderboard entry or manual refresh. HTTP runs outside storage transactions. Each reply merges against the latest saved rows and clears only covered maxima. The ViewModel coalesces overlapping refresh requests. Score sync is event-driven, with no timer or background worker. The only timer is the board idle exit, scheduled by MainActivity (see the board launch contract).

## Scores API

POST /v1/devices on https://starsling.dirtyredz.com accepts an empty body and returns a fresh token (201). Android keeps it in app-private preferences with backup disabled. Both /v1/scores methods require this bearer token. A 401 triggers one registration and retry. A 403 stops sync. Responses use no-store.

POST accepts {"name":"Ava","score":17,"durationMs":30000} within 1024 bytes. The engine counts resumed frame time. Android caps saved scores at 999. The Worker checks a lower bound from the initial swing, successive hit windows, level speeds, flight, advance and final miss. A D1 upsert keeps the maximum. GET uses primary reads and returns {"scores":[{"name":"Ava","score":17}]} ordered by descending score then canonical name. Android computes tied ranks.

Migration 0002 leaves scores untouched. D1 counts up to 120 requests per IP per minute including up to five registrations, and 40 requests per device per minute. IP hashes change each minute. A five-minute cron purges expired counters and devices inactive for 90 days. Revocations persist. Registration stops at 10,000 rows.

FCC owns launcher and kiosk policy.

## Board launch contract

FCC starts `com.dirtyredz.starsling/.MainActivity` explicitly (debug builds use the application ID `com.dirtyredz.starsling.debug`) from its own activity, without `FLAG_ACTIVITY_NEW_TASK`, with the boolean extra `com.dirtyredz.starsling.extra.BOARD_MODE` set to true. Board mode shows "Back to Family HQ" on every screen, keeps the screen on while visible, and finishes the activity on that button, Android Back, or three minutes without touch, key or text input. An unfinished run is discarded and saved scores stay. Without the extra, the app behaves as a normal phone launch. Star Sling never starts or stops lock task.

## Android releases

ANU builds unsigned APKs from main tags with only the public API origin. CI records the run, attempt, source SHA, version and digest alongside the APK in both a run artifact and draft. The vault broker checks out that commit and matches the public certificate pin. Its publisher compares both copies, checks package and forward version, signs locally and verifies the draft download before publication. Both devices receive the same APK.
