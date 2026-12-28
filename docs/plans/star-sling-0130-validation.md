# 0.1.30 release validation

Owner asks: "Combine these screens. A name and emoji are not necessary to play the game on single player, once you've entered the public domain or a family board then you pick a name and emoji."

## Validation

- See the [combined home build plan](star-sling-combined-home-build.md#validation) for the metric and target.
- Baseline: 0676597: 1 name, 1 picture confirmation, 1 intermediate menu; best 30, level 2, 7 owned, 3 equipped.
- Validator PASS at `7e025fb` (`.tmp/val-combine/report3.md`). Solo Play required no identity input or intermediate menu. The validator reran the level picker four times and carried forward the other five passing cases.
- Unmeasured for 0.1.30: staging Family join, account saves, legacy board-zero conversion and release build. The full instrumented suite passed 6/6 on `d9770bf` (`.tmp/val-combine/report4.md`).
- Family join evidence (amendment, Skippy 2026-12-28): the validator joined a Family board through the normal flow against this repo's Worker under local Wrangler. That stands in for the "real staging Family board" acceptance in the build plan, whose Chosen scope says "if available": staging writes from this repo are frozen (game-services owns the backend). Real staging stays unmeasured; Skippy asks the owner for a wall-board join check on 0.1.30 after release.
