# Star Sling staging signer (dk-ca7e77d3)

Owner asks: none (internal preparation for the approved Release 1 staging; requested by Skippy).

## Scope

An isolated signing key for the `.staging` Android build, a signed staging APK built on ANU with a Google web client ID supplied as configuration, a key backup and restore script, and the Release 1 acceptance checklist. Out of scope: staging acceptance, Google clients, production signing.

## Fast gate

ANU `fastCheck` and `androidStaging`.

## Validation

- Claim: ANU builds the staging APK with the isolated signer or fails, and a restore never writes credentials into a folder with broader permissions.
- Method:
  - S1: the certificate SHA-1 of the ANU `androidStaging` APK equals `68:57:7E:52:8F:A2:B2:FE:B8:55:11:5D:6E:9A:86:E0:5F:68:32:56`.
  - S2: with the signing file absent on ANU (point the build at a missing path, never delete or move the real key), the staging build fails.
  - S3: a supplied Google web client ID (a dummy value) appears in the staging APK.
  - S4: restore into a new scratch folder verifies, and restore into an existing scratch folder with broader permissions writes no credential file there. Scratch folders only; remove them afterwards; never print key or password contents.
- Runs: 1 per SHA.
- Target: S1 to S4 pass on the after SHA.
- Baseline: the validator measures `71b5a34`, where no isolated signer exists (S1, S2, S3 expected to fail). S4 has no baseline: the restore script is new, so it is judged on the after SHA only.
