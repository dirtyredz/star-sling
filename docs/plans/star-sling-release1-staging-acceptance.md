# Release 1 staging acceptance

Release 1 is accounts and recovery with public scores off. This comes from the Validation section of [star-sling-world-play.md](star-sling-world-play.md) (`dk-ca7e77d3`). Release 2 items (public names, standings, report, block, moderation) are not tested here.

## Before the run

| Prerequisite | Who |
| --- | --- |
| Google project with consent screen and test users. An Android OAuth client for package `com.dirtyredz.starsling.staging` with SHA-1 `68:57:7E:52:8F:A2:B2:FE:B8:55:11:5D:6E:9A:86:E0:5F:68:32:56` | Owner |
| A staging web OAuth client. Its public ID goes to both of the next two rows | Owner |
| `stagingGoogleWebClientId` set in `src/android/gradle.properties` and committed | Star Sling lead |
| Staging service at an agreed SHA with `ACCOUNTS=star-sling`, `WORLD=off`, `GOOGLE_STAR_SLING` set to the web client ID and Family sharing unchanged | Game-services, authorized by Skippy |
| `androidStaging` passed on ANU for the recorded app SHA. The APK from its reports has the SHA-1 above | Star Sling lead |
| Pre-change app SHA, candidate app SHA and service version recorded | Skippy |
| Test phones or Google APIs emulators: two or more, plus a test Google account. A staging install signed with the old debug key must be uninstalled first | Owner, validator |

## Signing key backup

A copy of `staging.p12` and `staging.properties` is in `C:/Users/dirty/.local-state/star-sling/staging-signer/`, DPAPI-encrypted for the owner's Windows user on Valhalla and readable only by that user. It is lost if that Windows profile is lost. If ANU loses the key, run from the repo root (the first is a dry run). It writes only missing files and never overwrites a different one.

```powershell
powershell -NoProfile -ExecutionPolicy Bypass -File .\scripts\android\staging-signer-backup.ps1 -Restore
powershell -NoProfile -ExecutionPolicy Bypass -File .\scripts\android\staging-signer-backup.ps1 -Restore -Apply
```

Run it with `-Verify` to compare the backup with ANU, open it with its password and check the SHA-1.

## Checks

The independent `validator` runs these with real play and synthetic players. No inserted scores, fabricated responses or producer screenshots.

| # | Check | Pass |
| --- | --- | --- |
| 1 | On one phone, earn different best scores, levels, pictures, owned items and equipment for 3 profiles. Save them with Google and confirm the recovery key | Every profile shows as saved |
| 2 | Google recovery on a clean phone, timed from starting recovery to all 3 profiles usable. 3 runs | Median 60 s or less, all acknowledged values restored |
| 3 | Recovery-key recovery, same timing. 3 runs | Median 60 s or less, all acknowledged values restored |
| 4 | Same spelling. The app reopens an existing player for a repeated spelling, so make same-name profiles on two devices and save both to one account. Recover on a clean phone | Both stay separate with their own values |
| 5 | Join Family from a fresh device using an existing player's spelling, then use a real invitation | Spelling alone gives no history or account. The invitation gives Family play without personal ownership |
| 6 | Make a change offline, restart, reconnect, then recover | The change is restored once, nothing else is overwritten |
| 7 | Lost device: from a second device remove the first, then use the first | The removed device cannot save, recover or manage without signing in again. Its local play still works |
| 8 | Delete one protected player. Then delete a separate account. Reconnect a stale device after each | Removed data does not come back. Other players, the other account and independently added Family names remain |
| 9 | Submit one request on `/delete-account` and have it reviewed. Open `/recovery-help` | The reference grants no access. Active-system erasure is reviewed and due within 30 days |
| 10 | Family preservation. Inventory a preserved installation privately, upgrade it with the same package and signer without clearing data, and compare. `.staging` cannot upgrade `.debug` or release, so follow [device validation](star-sling-s2-device-validation.md) | Zero missing or changed historical values and zero unauthorized attachments |

Baseline for checks 2 and 3 is `28f0475`: 0 of 3 players and 0 of 50 fields restored on a clean install.

## Evidence

The validator writes `report.md` under `C:/Users/dirty/projects/.worktrees/star-sling/world-evidence-<candidate SHA>/` with the recorded SHAs, service version, APK signer, per-run times and medians, a PASS or FAIL per check and redacted screenshots. No credentials, recovery keys or real names of family members. A check that could not run is FAIL or INCONCLUSIVE, never skipped. Release 1 needs PASS on every check.
