# 0.1.29 release validation

Release content: only the update-cancel fix (dk-a0a16f7a). Closing Settings in a second window no longer cancels an update started in the first.
Baseline is the 0.1.28 bump, `0676597`.

Owner asks: none. This is a sign-off finding (dk-a0a16f7a, "each phone Settings window can cancel the process-wide update when it closes"), not an owner request. Skippy ordered it to ship alone as 0.1.29.

## Validation

- Metric: whether an update started in one Settings window keeps transferring after Settings in a second window is closed.
- Method: debug builds of `0676597` and the candidate on a Folkvangr emulator (`-gpu host`, phone), a local test update feed with a slow transfer (debug builds disable the updater, so an identical uncommitted seam on both SHAs may lift that guard and point at the local feed), two app windows, the same driver on both SHAs. One run per SHA, screenshots and the transfer state.
- Target: cancelled on the baseline, keeps going on the candidate; closing the originating window still behaves as before.
- Baseline: measured by the validator in compare mode.

## Evidence

- The `UpdateFlowTest` case for the second window failed before the fix (`0497f30`, ANU `j-my7mgtzj1f633db5`) and passed with it (`bfe87b0`, ANU `j-my7moo2z34ada4ff`).
- The instrumented tests, including the changed `UpdatePanelTest`, are compiled only and were not run. ANU `j-my7qrf647360a6de` (`androidInstrumented` on `3b6e929`) built the test APK through `packageDebugAndroidTest`, then failed with "No connected devices".

## Unmeasured before release

- The two-window case has not been tried on a device.
- A release build.
