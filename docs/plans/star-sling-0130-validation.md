# 0.1.30 release validation

Owner asks: "Combine these screens. A name and emoji are not necessary to play the game on single player, once you've entered the public domain or a family board then you pick a name and emoji."

## Validation

- See the [combined home build plan](star-sling-combined-home-build.md#validation) for the metric and target.
- Baseline: 0676597: 1 name, 1 picture confirmation, 1 intermediate menu; best 30, level 2, 7 owned, 3 equipped.
- Validator PASS at `7e025fb` (`.tmp/val-combine/report3.md`). Solo Play required no identity input or intermediate menu. The validator reran the level picker four times and carried forward the other five passing cases.
- Unmeasured for 0.1.30: staging Family join, account saves, legacy board-zero conversion, release build and the full instrumented suite on the final SHA.
