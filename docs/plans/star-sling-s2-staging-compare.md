validator on Sonnet 5.6 (effort 1.5) · mode compare

**VERDICT: INCONCLUSIVE** overall. Every access and preservation check measured over HTTP met its target; rendered join timing and all app/device checks did not run.

Plan: .worktrees/star-sling/boards-staging/docs/plans/star-sling-private-boards.md "## Validation"
Before a4c7ba1, After 4cd20c6 (0006 applied, BOARD_SHARING on). Report times 2026-12-25 ~11:02 AM CT.

| Measure (HTTP) | a4c7ba1 | 4cd20c6 | Target |
|---|---|---|---|
| Family rows visible to an unrelated install | 4 | 0 | 0 |
| Unrelated writes to family data accepted | 2/2 | 0/2 | 0 |
| Used code redeemed again (third install) | unavailable | refused (400), 0/1 | 0 |
| Revoked device join / read / write | - / 403 / 403 | 403 / 403 / 403 | refused |
| Same spelling on third install's own board | unavailable | Zibby 5, picture 3; sees only own row; family Zibby stays 41/0 | isolated |
| Shared-name play on joined board | unavailable | Pimlo 9 -> 10, seen by friend, phone, wallboard | works |
| Family reads (phone, wallboard), scores and pictures | 4 rows | identical | unchanged |
| Legacy payload shapes and picture PUT, family devices | 12/12 200 | 12/12 200 | 0 failures |
| Join to standings, HTTP only (NOT the rendered metric) | unavailable | 334, 375, 337 ms (median 337, spread 41) | 30 s rendered |

Lead's database reads (not mine): before migrate and after migrate (before candidate writes) scores and pictures identical, including picture-only nolo:7; devices 1:0,2:0,3:1; board_members 1:0,2:0 (revoked device not admitted).

Setup differences: lead removed the 2 baseline probe devices and set phone (id 1) as family owner; I accepted terms from phone (POST /v2/terms) before inviting (invite was 403 before that, as the code requires). Baseline and candidate ran in sequence on one staging deployment, not interleaved.
Intentional data changes after the preservation reads: Pimlo 9 -> 10; new boards 1 and 2; board 2 rows.

INCONCLUSIVE: rendered join time (median <= 30 s), real completed runs on published clients, rendered standings, pre-enable and disabled-sharing traffic, Play updater components.
Not measured: hide/report/remove moderation behavior and stale uploads after removal (the probe's report call returned 400 and is not evidence); code expiry; BOARD_SHARING off.
Ignored input: none. Drift: none.

## Pending read-back (lead)
    SELECT (SELECT group_concat(name||':'||score) FROM shot_scores) AS scores, (SELECT group_concat(board||':'||canonical||':'||picture_id) FROM player_pictures) AS pictures, (SELECT group_concat(board||':'||canonical||':'||score) FROM board_scores) AS board_scores, (SELECT group_concat(id||':'||revoked) FROM devices) AS devices, (SELECT group_concat(device_id||':'||board) FROM board_members) AS members
Expect: scores Zibby 41, Quorra 120, Pimlo 10, Tavi 999; board 0 pictures zibby 0, quorra 5, tavi 11, nolo 7, plus 2:zibby:3; board_scores 2:zibby:5; devices 1:0,2:0,3:1 plus 4 new non-revoked; members on board 0 = devices 1, 2 and the friend only.

## Commands
    node C:/Users/dirty/projects/star-sling/.tmp/staging-probe.mjs candidate-4cd20c6
    cd C:/Users/dirty/projects/star-sling/.tmp; node staging-access.mjs

## Raw output
```
run candidate-4cd20c6 2026-12-25T17:01:41.322Z
phone GET /v2/scores?totals=1  -> 200 {"scores":[{"name":"Tavi","score":999,"pictureId":11},{"name":"Quorra","score":120,"pictureId":5},{"name":"Zibby","score":41,"pictureId":0},{"name":"Pimlo","score":9}]}
phone GET /v2/scores  -> 200 {"scores":[{"name":"Tavi","score":30,"pictureId":11},{"name":"Quorra","score":30,"pictureId":5},{"name":"Zibby","score":30,"pictureId":0},{"name":"Pimlo","score":9}]}
wallboard GET /v2/scores?totals=1  -> 200 {"scores":[{"name":"Tavi","score":999,"pictureId":11},{"name":"Quorra","score":120,"pictureId":5},{"name":"Zibby","score":41,"pictureId":0},{"name":"Pimlo","score":9}]}
wallboard GET /v2/scores  -> 200 {"scores":[{"name":"Tavi","score":30,"pictureId":11},{"name":"Quorra","score":30,"pictureId":5},{"name":"Zibby","score":30,"pictureId":0},{"name":"Pimlo","score":9}]}
stranger GET /v2/scores?totals=1  -> 403 {"error":403}
stranger GET /v2/scores  -> 403 {"error":403}
anonymous GET /v2/scores?totals=1  -> 401 {"error":401}
phone POST /v2/scores?totals=1 {"name":"Zibby","score":1,"durationMs":5000} -> 200 {"name":"Zibby","score":41}
phone POST /v2/scores?totals=1 {"name":"Zibby","score":1,"durationMs":5000,"timingVersion":3} -> 200 {"name":"Zibby","score":41}
phone POST /v2/scores?totals=1 {"name":"Zibby","score":1,"durationMs":5000,"timingVersion":4} -> 200 {"name":"Zibby","score":41}
phone POST /v2/scores?totals=1 {"name":"Zibby","score":1,"durationMs":5000,"timingVersion":5} -> 200 {"name":"Zibby","score":41}
phone POST /v2/scores?totals=1 {"name":"Zibby","score":1,"durationMs":5000,"timingVersion":6,"startLevel":1} -> 200 {"name":"Zibby","score":41}
phone PUT /v2/picture {"name":"Zibby","pictureId":0} -> 200 {"name":"Zibby","pictureId":0}
wallboard POST /v2/scores?totals=1 {"name":"Zibby","score":1,"durationMs":5000} -> 200 {"name":"Zibby","score":41}
wallboard POST /v2/scores?totals=1 {"name":"Zibby","score":1,"durationMs":5000,"timingVersion":3} -> 200 {"name":"Zibby","score":41}
wallboard POST /v2/scores?totals=1 {"name":"Zibby","score":1,"durationMs":5000,"timingVersion":4} -> 200 {"name":"Zibby","score":41}
wallboard POST /v2/scores?totals=1 {"name":"Zibby","score":1,"durationMs":5000,"timingVersion":5} -> 200 {"name":"Zibby","score":41}
wallboard POST /v2/scores?totals=1 {"name":"Zibby","score":1,"durationMs":5000,"timingVersion":6,"startLevel":1} -> 200 {"name":"Zibby","score":41}
wallboard PUT /v2/picture {"name":"Zibby","pictureId":0} -> 200 {"name":"Zibby","pictureId":0}
stranger POST /v2/scores?totals=1 {"name":"Zibby","score":1,"durationMs":5000,"timingVersion":5} -> 403 {"error":403}
joiner POST /v1/devices  -> 201 {"token":"<redacted>"}
unrelated POST /v1/devices  -> 201 {"token":"<redacted>"}
unrelated GET /v2/scores?totals=1  -> 403 {"error":403}
unrelated GET /v2/scores  -> 403 {"error":403}
unrelated POST /v2/scores?totals=1 {"name":"Zibby","score":1,"durationMs":5000,"timingVersion":5} -> 403 {"error":403}
unrelated PUT /v2/picture {"name":"Zibby","pictureId":0} -> 403 {"error":403}
phone GET /v2/board  -> 200 {"board":0,"owner":true,"termsVersion":0,"requiredTermsVersion":1,"sharingEnabled":true}
unrelated GET /v2/board  -> 200 {"board":null,"owner":false,"termsVersion":0,"requiredTermsVersion":1,"sharingEnabled":true}
phone POST /v2/board/invite  -> 403 {"error":403}
joiner POST /v2/board/join {"code":"<redacted>","termsVersion":1} -> 400 {"error":400}
joiner GET /v2/scores?totals=1  -> 403 {"error":403}
joiner GET /v2/scores  -> 403 {"error":403}
unrelated POST /v2/board/join {"code":"<redacted>","termsVersion":1} -> 400 {"error":400}
unrelated POST /v2/board {"termsVersion":1} -> 200 {"board":1,"owner":true,"termsVersion":1}
unrelated GET /v2/scores?totals=1  -> 200 {"scores":[]}
unrelated GET /v2/scores  -> 200 {"scores":[]}
phone POST /v2/board/report {"name":"Zibby"} -> 400 {"error":400}
phone GET /v2/scores?totals=1  -> 200 {"scores":[{"name":"Tavi","score":999,"pictureId":11},{"name":"Quorra","score":120,"pictureId":5},{"name":"Zibby","score":41,"pictureId":0},{"name":"Pimlo","score":9}]}
phone GET /v2/scores  -> 200 {"scores":[{"name":"Tavi","score":30,"pictureId":11},{"name":"Quorra","score":30,"pictureId":5},{"name":"Zibby","score":30,"pictureId":0},{"name":"Pimlo","score":9}]}
run access 2026-12-25T17:02:01.843Z
phone POST /v2/terms {"termsVersion":1} -> 200 {"termsVersion":1}
friend POST /v1/devices  -> 201 {"token":"<redacted>"}
third POST /v1/devices  -> 201 {"token":"<redacted>"}
phone POST /v2/board/invite  -> 200 {"code":"<redacted>","expires":1798219026}
friend POST /v2/board/join {"code":"<redacted>","termsVersion":1} -> 200 {"board":0,"owner":false,"termsVersion":1}
friend GET /v2/scores?totals=1  -> 200 {"scores":[{"name":"Tavi","score":999,"pictureId":11},{"name":"Quorra","score":120,"pictureId":5},{"name":"Zibby","score":41,"pictureId":0},{"name":"Pimlo","score":9}]}
HTTP join-to-standings run 1: 334 ms
friend DELETE /v2/board  -> 200 {"board":null}
friend GET /v2/scores?totals=1  -> 403 {"error":403}
phone POST /v2/board/invite  -> 200 {"code":"<redacted>","expires":1798219027}
friend POST /v2/board/join {"code":"<redacted>","termsVersion":1} -> 200 {"board":0,"owner":false,"termsVersion":1}
friend GET /v2/scores?totals=1  -> 200 {"scores":[{"name":"Tavi","score":999,"pictureId":11},{"name":"Quorra","score":120,"pictureId":5},{"name":"Zibby","score":41,"pictureId":0},{"name":"Pimlo","score":9}]}
HTTP join-to-standings run 2: 375 ms
friend DELETE /v2/board  -> 200 {"board":null}
friend GET /v2/scores?totals=1  -> 403 {"error":403}
phone POST /v2/board/invite  -> 200 {"code":"<redacted>","expires":1798219028}
friend POST /v2/board/join {"code":"<redacted>","termsVersion":1} -> 200 {"board":0,"owner":false,"termsVersion":1}
friend GET /v2/scores?totals=1  -> 200 {"scores":[{"name":"Tavi","score":999,"pictureId":11},{"name":"Quorra","score":120,"pictureId":5},{"name":"Zibby","score":41,"pictureId":0},{"name":"Pimlo","score":9}]}
HTTP join-to-standings run 3: 337 ms
third POST /v2/board/join {"code":"<redacted>","termsVersion":1} -> 400 {"error":400}
stranger POST /v2/board/join {"code":"<redacted>","termsVersion":1} -> 403 {"error":403}
third GET /v2/scores?totals=1  -> 403 {"error":403}
third POST /v2/board {"termsVersion":1} -> 200 {"board":2,"owner":true,"termsVersion":1}
third POST /v2/scores?totals=1 {"name":"Zibby","score":5,"durationMs":5000,"timingVersion":5} -> 200 {"name":"Zibby","score":5}
third PUT /v2/picture {"name":"Zibby","pictureId":3} -> 200 {"name":"Zibby","pictureId":3}
third GET /v2/scores?totals=1  -> 200 {"scores":[{"name":"Zibby","score":5,"pictureId":3}]}
third GET /v2/scores?totals=1&board=0  -> 403 {"error":403}
third POST /v2/board/remove {"name":"Tavi"} -> 403 {"error":403}
friend POST /v2/board/invite  -> 403 {"error":403}
phone GET /v2/scores?totals=1  -> 200 {"scores":[{"name":"Tavi","score":999,"pictureId":11},{"name":"Quorra","score":120,"pictureId":5},{"name":"Zibby","score":41,"pictureId":0},{"name":"Pimlo","score":9}]}
friend POST /v2/scores?totals=1 {"name":"Pimlo","score":10,"durationMs":5000,"timingVersion":5} -> 200 {"name":"Pimlo","score":10}
friend GET /v2/scores?totals=1  -> 200 {"scores":[{"name":"Tavi","score":999,"pictureId":11},{"name":"Quorra","score":120,"pictureId":5},{"name":"Zibby","score":41,"pictureId":0},{"name":"Pimlo","score":10}]}
phone GET /v2/scores?totals=1  -> 200 {"scores":[{"name":"Tavi","score":999,"pictureId":11},{"name":"Quorra","score":120,"pictureId":5},{"name":"Zibby","score":41,"pictureId":0},{"name":"Pimlo","score":10}]}
wallboard GET /v2/scores?totals=1  -> 200 {"scores":[{"name":"Tavi","score":999,"pictureId":11},{"name":"Quorra","score":120,"pictureId":5},{"name":"Zibby","score":41,"pictureId":0},{"name":"Pimlo","score":10}]}
third GET /v2/scores?totals=1  -> 200 {"scores":[{"name":"Zibby","score":5,"pictureId":3}]}
```
