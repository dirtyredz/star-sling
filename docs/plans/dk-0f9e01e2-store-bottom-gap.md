# Plan: phone Store bottom gap (dk-0f9e01e2, 0.1.34)

Light change. Goal: the phone Store has no empty strip below its content.

## Owner asks (verbatim)

| Owner's words | Check |
| --- | --- |
| "there is still a footer of black space at the bottom of the store page" (Mailbox answer, installed 0.1.32), clarified in one word: "Blank" | Validation below, on the four Store states |

Out of scope: other screens, redesign.

## Validation

- Claim: the phone Store has no empty strip between its content and the bottom system inset.
- Metric: height in px of the empty strip below the last visible Store content at 720x1600 320dpi: Backgrounds mid-list, Backgrounds end, Launchers, Balloons.
- Method: screenshots and UI dumps before and after on the same data; nothing clipped, overlapped or unreachable; StoreFlowTest passes on the after build.
- Runs: 1 per SHA per state.
- Target: 0 px beyond the system inset.
- Baseline: d3c082f (0.1.32 code): 40, 72, 272 and 272 px (.tmp/store-footer/val-report.md).

Amended by the lead, 2026-12-28: a fifth state, "saved-player status shown", is dropped from this validation. It needs an active player-account session, and accounts are off in staging and production (/recovery-help returns 404), so the shipped app cannot show that line. It was a method line of the lead's plan, not an owner ask. Approved by Skippy, 2026-12-28 about 9:35 PM CT (answer to 47d41da1-0d92-4473-a6cc-9734d5854109). The measurement is filed as a Docket item for when accounts are turned on.
