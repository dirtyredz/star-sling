# Architecture
## Android

One activity hosts Compose. GameViewModel retains the player and engine over rotation. PlayScreen feeds resumed frame timestamps to RunEngine and captures the last drawn angle on pointer-down. RunEngine locks that angle and computes the first intersection of the ray with each circle. Tip distance determines score and pop effects, including hits between frames. At the last finite intersection (the launch point on a miss) the camera holds and the arrow accelerates; the run finishes once the whole arrow is past the top or a side of the screen. The canvas reports its size and offset in the window so the engine can tell. PlayfieldGeometry follows the tip up to that hold. Artwork and collisions use the same centers and radii from Difficulty.

ScoreStore schema 3 starts shot_bests empty. Only recent names from the old bests table or names from bests.json enter remembered. The picker combines new local players and remembered names by canonical key. One transaction records the maximum, active duration, pending flag and recent-player order. Results and retry wait for that commit, and it completes even if the activity finishes first. ScoreRepository posts pending rows then reads standings on completion, foreground, leaderboard entry or manual refresh. HTTP runs outside storage transactions. Each reply merges against the latest saved rows and clears only covered maxima. The ViewModel coalesces overlapping refresh requests. Score sync is event-driven, with no timer or background worker. The only timer is the board idle exit, scheduled by MainActivity (see the board launch contract).

## Scores API

POST /v1/devices on https://starsling.dirtyredz.com accepts an empty body and returns a fresh token (201). Android keeps it in app-private preferences with backup disabled. Both /v2/scores methods require this bearer token. A 401 triggers one registration and retry. A 403 stops sync. Responses use no-store.

POST accepts {"name":"Ava","score":17,"durationMs":30000,"timingVersion":4} within 1024 bytes. The engine counts resumed frame time, including the exit flight. Scores are integers from 0 to 30. For timingVersions 3 (v0.1.2, 70 degrees per second) and 4 (v0.1.3, 80) the Worker adds the earliest swing to the tangent and the shortest travel to the last circle; a zero needs 250 ms under 3 and nothing under 4. The exit flight only lengthens a run, so it is not part of the lower bound. Unversioned v0.1.1 posts retain the old swing, spacing and full flight minimum. Older pending rows also clear the new lower bound. A D1 upsert keeps the maximum. GET uses primary reads and returns {"scores":[{"name":"Ava","score":17}]} ordered by descending score then canonical name. Android computes tied ranks.

Migration 0003 adds shot_scores. Only the temporary private /v1/scores route uses the old scores table and shared key via legacy.ts. Migration 0002 supplies the device and rate tables. D1 counts up to 120 requests per IP per minute including up to five registrations, and 40 requests per device per minute. IP hashes change each minute. A five-minute cron purges expired counters and devices inactive for 90 days. Revocations persist. Registration stops at 10,000 rows.

FCC owns launcher and kiosk policy.

## Board launch contract

FCC starts `com.dirtyredz.starsling/.MainActivity` explicitly (debug builds use the application ID `com.dirtyredz.starsling.debug`) from its own activity, without `FLAG_ACTIVITY_NEW_TASK`, with the boolean extra `com.dirtyredz.starsling.extra.BOARD_MODE` set to true. Board mode shows "Back to Family HQ" on every screen, keeps the screen on while visible, and finishes the activity on that button, Android Back, or three minutes without touch, key or text input. An unfinished run is discarded and saved scores stay. Without the extra, the app behaves as a normal phone launch. Star Sling never starts or stops lock task.

## Android releases

ANU builds unsigned APKs from main tags with only the public API origin. CI records the run, attempt, source SHA, version and digest alongside the APK in both a run artifact and draft. The vault broker checks out that commit and matches the public certificate pin. Its publisher compares both copies, checks package and forward version, signs locally and verifies the draft download before publication. Both devices receive the same APK.

Phone Settings reads the public GitHub latest release on demand. The app checks install permission before downloading, then verifies star-sling.apk against SHA256SUMS, the installed package, a strictly higher version code and the release certificate pinned in releases/signing-certificate.json. Android receives a read grant for the verified file, prompts the user and installs it. Board updates stay manual.
