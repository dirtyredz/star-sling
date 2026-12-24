# Architecture
## Android

One activity hosts Compose. GameViewModel retains the player and engine over rotation. PlayScreen feeds resumed frame timestamps to RunEngine and captures the last drawn angle on pointer-down. PlayfieldGeometry scales the entire lane around the sling pivot. Flight and column advance consume elapsed time while preserving the sweep.

ScoreStore writes one atomic JSON file in private storage, ordered by most recent completed turn. Saving gates results and retry. Storage failure offers another attempt. No network or board session runs in the prototype.

## Scores API

Both methods on https://starsling.dirtyredz.com/v1/scores require an application bearer key and return uncached JSON. POST accepts `{"name":"Ava","score":17}` within 1024 bytes and returns the stored name and best score. A score is the total balloons popped in a run, 0 to 999. A single D1 upsert keeps the maximum. GET returns `{"scores":[{"name":"Ava","score":17,"rank":1}]}`, ordered by descending score and canonical name. Ties share rank. D1 uses the default primary reads.

S4 owns reconciliation between the two stores. FCC owns launcher and kiosk policy.
