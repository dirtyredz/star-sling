# Architecture
## Android

One activity hosts Compose. GameViewModel retains the player and engine over rotation. PlayScreen feeds resumed frame timestamps to RunEngine and captures the last drawn angle on pointer-down. PlayfieldGeometry scales the entire lane around the sling pivot. Flight and column advance consume elapsed time while preserving the sweep.

ScoreStore imports bests.json at SQLite database creation and deletes it once that commits. One transaction records the maximum, pending flag and recent-player order. Results and retry wait for that commit, and it completes even if the activity finishes first. ScoreRepository posts pending rows then reads standings on completion, foreground, leaderboard entry or manual refresh. HTTP runs outside storage transactions. Each reply merges against the latest saved rows and clears only covered maxima. The ViewModel coalesces overlapping refresh requests. Score sync is event-driven, with no timer or background worker. The only timer is the board idle exit, scheduled by MainActivity (see the board launch contract).

## Scores API

Both methods on https://starsling.dirtyredz.com/v1/scores require an application bearer key and return uncached JSON. POST accepts `{"name":"Ava","score":17}` within 1024 bytes and returns the stored name and best score. A score is the total balloons popped in a run, 0 to 999. The app's run total is uncapped and shown as-is on the results screen; GameViewModel caps it at 999 before saving and sharing. A single D1 upsert keeps the maximum. GET returns `{"scores":[{"name":"Ava","score":17,"rank":1}]}`, ordered by descending score and canonical name. Ties share rank. D1 uses the default primary reads.

FCC owns launcher and kiosk policy.

## Board launch contract

FCC starts `com.dirtyredz.starsling/.MainActivity` explicitly (debug builds use the application ID `com.dirtyredz.starsling.debug`) from its own activity, without `FLAG_ACTIVITY_NEW_TASK`, with the boolean extra `com.dirtyredz.starsling.extra.BOARD_MODE` set to true. Board mode shows "Back to Family HQ" on every screen, keeps the screen on while visible, and finishes the activity on that button, Android Back, or three minutes without touch, key or text input. An unfinished run is discarded and saved scores stay. Without the extra, the app behaves as a normal phone launch. Star Sling never starts or stops lock task.

## Private Android releases

ANU builds unsigned APKs from main tags with only the leaderboard credentials. CI records the run, attempt, source SHA, version and digest alongside the APK in both a run artifact and private draft. The vault broker checks out that commit and matches the public certificate pin. Its publisher compares both copies, checks package and forward version, signs locally and verifies the draft download before publication. Both devices receive the same APK.
