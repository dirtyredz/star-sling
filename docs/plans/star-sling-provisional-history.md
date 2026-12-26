# Keep old scores visible through the upgrade, and make the traps recoverable

Ticket `dk-7fed9e04`, release 1 (0.1.13). Paths are under `src/android/app/src/main/kotlin/com/dirtyredz/starsling/`, line numbers at `b2cdd87`.

## Owner asks (verbatim)

| Owner's words | Acceptance |
|---|---|
| "the device that has the kids scores is the board and doesnt even have a google acct signed in atm" (Mailbox `star-sling-u13-old-history`) | The board keeps the kids' scores with no account. |
| "Fix it first: keep old scores visible, make traps recoverable" (Mailbox `star-sling-0113-history-hidden`, 2026-12-26) | After the update, before any answer, board mode and phone show old names, bests, pictures and unlocked levels. An Under 13 mis-tap and a not-a-member/401/403 check are both recoverable with old history intact. |

## Problem

A legacy install (had a token before 0.1.13) starts provisional. `sharing/BoardStore.kt:27` gives it an empty `local.db` until "Check membership" succeeds. Two answers are permanent: "Under 13" (`session/SharingSession.kt:222` refuses a second answer), and a not-a-member or 401/403 result, which saves `originalFamily=false` (`BoardStore.kt:22`), so `scores.db` is never opened again.

This reverses `star-sling-family-boards.md` "verify provisional legacy membership before exposing shared history", by owner choice.

## Design

`held = originalFamily && (provisional || membership.board != 0)`: the device has not yet been confirmed on, then left, the original family.

| State | Change | Result |
|---|---|---|
| Provisional, any age or none | `database` with no active board: `local.db` only when `legacy && !held` (`BoardStore.kt:27`) | Old names, bests, pictures, levels, backgrounds from `scores.db` |
| Not a member, or 401/403, while provisional | `withoutAccess` keeps `provisional` and `originalFamily` (`BoardStore.kt:22`) | `scores.db` stays shown, "Check membership" can be retried |
| Same, wanting to join with a code | `sharing/BoardScreen.kt:167` shows the code form under the check when `membership.board == null` | Board 0 code reattaches `scores.db` and its queue |
| Under 13 mis-tap | "Change age group" in `settings/SharingControls.kt`, behind the grown-ups check, only for Under 13; `SharingSession.clearAge` returns to the age question | `originalFamily` survives verification, so a later 13+ answer reopens `scores.db` |
| Confirmed member of the original family who leaves or loses access | Unchanged | `local.db`, history not reshown |

## What an unadmitted or departed device can see and send

- Unadmitted (never verified): sees the cached `scores.db` it already had, including other family names, scores and pictures as of its last sync. Nothing new is fetched. It can play those names locally. No score or picture is sent: `SharingSession.openDatabase` builds no server client unless joined. It sends only its token (the membership check) and, if a grown-up enters one, a code.
- After a code for board 0, its queued bests and pictures upload, after terms acceptance. That is the intended recovery and needs a member's code. A code for another board opens that board's cache; `scores.db` does not upload there.
- Departed after confirmation: unchanged.

## Under-13 privacy

- Under-13 Family still opens only `board-N.db` (`BoardStore.kt:28`). Rule 1 of `star-sling-under13-names.md` holds: before verification the device is not in Family.
- A queue from before the age answer lives in `scores.db`, which an under-13 device never uploads.
- Rules 2 and 3 (picked names, `canPlay` guard) apply once joined and do not change.
- New: an under-13 device that is still provisional stores typed names in `scores.db`, not `local.db`. They stay on the device unless a grown-up changes the age group to 13+, which states the device was never under 13. The arithmetic check guards accidents only.
- Unchanged: after an under-13 device verifies, its old history is hidden (`dk-92dcda1b`). "Change age group" now gets it back.

## Tests

JVM, `sharing/BoardTest.kt`: provisional shows `scores.db` at every age; a refusal keeps it and stays retryable; rejoining reattaches it; confirmed departure still hides it; an Under 13 answer corrected after verification reopens it. `sharing/Under13Test.kt` keeps "Family never opens the device databases". The button and code form are Compose screens with no JVM harness.

## Validation

- **Claim:** updating from v0.1.12 never hides old history before a confirmed departure, and both traps are recoverable without typed names leaving an under-13 device.
- **Metric:** names, bests, pictures and unlocked levels missing or lowered; requests carrying a typed sentinel name while the device is Under 13.
- **Method:** independent validator, headless ANU emulator, isolated staging, synthetic data, one run in board mode (1080x1920) and one at phone size. Earn bests, pictures and levels on v0.1.12, update in place, inspect before answering; answer Under 13, check membership, change age group, answer Adult, verify; separately, a refused check, retry, then a code.
- **Target:** zero missing or lowered, zero sentinel occurrences, both recoveries succeed.
- **Baseline:** pending, v0.1.12 (`705beca`) and pre-change `b2cdd87`.

## Limits and estimate

- Bests earned in `board-0.db` while wrongly marked Under 13 and not yet synced stay in that file and are not shown after the correction.
- A revoked device (403) keeps its history but recovers only if the server side is restored.
- A confirmed member with sharing switched off still sees `local.db`, as designed before this change.
- Estimate: build and ANU gates about 30 minutes; emulator validation about 1 to 2 hours once the emulator is free.
