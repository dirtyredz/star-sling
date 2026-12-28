# 0.1.29 release validation

Release content: only the update-cancel fix (dk-a0a16f7a). Closing Settings in a second window no longer cancels an update started in the first.
Baseline is the 0.1.28 bump, `0676597`.

Validation: none (ownership bug covered by a headless unit test).

## Evidence

- The `UpdateFlowTest` case for the second window failed before the fix (`0497f30`, ANU `j-my7mgtzj1f633db5`) and passed with it (`bfe87b0`, ANU `j-my7moo2z34ada4ff`).
- The instrumented tests, including the changed `UpdatePanelTest`, are compiled only and were not run. ANU `j-my7qrf647360a6de` (`androidInstrumented` on `3b6e929`) built the test APK through `packageDebugAndroidTest`, then failed with "No connected devices".

## Unmeasured before release

- The two-window case has not been tried on a device.
- A release build.
