# Updater: Download, progress, then Install (dk-f5b06ef0)

## Owner asks (verbatim)

| Ask                                                                                                                                                                                                                                           | Check               |
| --------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- | ------------------- |
| "when downloading an update the \"install button\" doesnt do anything and leads the user to thinking its broken, after hitting download replace with a downloading progress bar, then after downloaded switch to install button" (2026-12-28) | Folkvangr run below |

Diagnosis: `.tmp/updater/report.md` (challenge UPHELD, source level only). Its "Fix spec" is the detail reference; the scope below overrides it.

## Chosen scope

Kept:

- Phases in one observable state: offered (Download), downloading (progress bar), verifying, ready (Install), failed (retry). No Install control before the file is verified. Duplicate taps ignored.
- Real progress from bytes written, indeterminate when the length is unknown.
- One Install tap opens the installer exactly once, including after the unknown-sources permission round trip (resume/result callback). Completion never opens it by itself.
- State survives rotation and leaving for the permission screen (activity-scoped ViewModel, no Activity reference held).
- Failure messages: transfer failure offers retry; rejected file offers check again.
- Existing verification (sums, package, version code, signer) unchanged.
- Update the signer regression kit (`scripts/android/updater-signer-kit.mjs`, `updater-signer-check.ps1`) so it taps Download, then Install, and still runs on historical sources.

Cut:

- Restoring state after process death (saved state, revalidation on cold start): not asked; a killed app just offers Check again.
- Separate copy per exception type: two messages are enough.

## Acceptance and validation

Validation (before release, local test feed, Folkvangr headless `-gpu host`): Download shows a progress bar and no Install; Install appears only after verification; one tap launches the system installer (also with permission initially off). Baseline on v0.1.26: Install shown before download, disabled with no bar during transfer.

A run against a real published release needs the installed app to already contain the fix, so it happens at the release after this one; record it on dk-f5b06ef0.

Fast gate: `fastCheck` and `androidDebug` on ANU, unit tests for the phase transitions, `dk check`.
