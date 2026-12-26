# Star Sling lead handoff (release 1, own Cloudflare login; 2026-12-26, 11:33 AM CT)

`W` = `C:\Users\dirty\projects\.worktrees\star-sling`. Ask Skippy only, never the owner. No Gradle or emulator on Valhalla. No score loss, ever. Replaces `star-sling-handoff-lead-accounts.md`.

## Running jobs

| Job | State | What the next lead does |
|---|---|---|
| F2 validator (Astra, diagnosis lane, launched 10:58 AM CT, budget 180 min, ANU emulator) | v0.1.12 phone upgrade PASS; fresh/unadmitted isolation PASS. Wall12 emulator crashed under ANU load (QEMU 0xc0000005); waiting to resume the same AVD | Watch `W\validate-f2\.tmp\`: `progress.md`, `lead-requests.md`, `verdict.md` (created empty at start; wait for content). Answer by rewriting `lead-reply.md` (it holds FINAL-1 and FINAL-2). It waits up to 30 min per request. Tell Skippy when it writes RELEASED |
| Recorded sign-off round 2 for `dk-da56e5fe` (`review-launch codex-review`) | Running; output `.tmp\signoff-out.md` in the main checkout | On PASS: `gate-cli.js clear`, then `git push origin main` as its own command. Round 3 needs Skippy's OK |
| su13 builder (developer-light subagent) | Committed `9c77e1f`; final report not received, so its ANU `fastCheck`/`androidDebug` result is unknown | Check the ANU job results for that SHA; re-run after the validator releases if unknown |

Emulator slot is Star Sling's until RELEASED; Math Hyperdrive's timing diagnosis queues behind. Start no more Star Sling ANU builds until then.

**Closure step:** the validator's last step needs staging redeployed with sharing off. Send Skippy a heads-up about 10 min before. If the runner is not enrolled, run from `family-command-center` (owner at the PC approves): `npm run secrets -- cloudflare-run -- star-sling staging deploy --ref 7702f68 --sharing off`. Afterwards leave staging in `family`.

Staging today: Worker version `5843e909-8443-4137-9477-d5e281025870` from `7702f68`, D1 `5d659e2e-718d-4c25-85e0-139f8e42f0dd`, `family`, synthetic members seeded.

## Own Cloudflare login (`dk-da56e5fe`)

- Built, lenses run, fixes merged locally (`c90868c`), 45/45. **Not pushed** until the sign-off passes. The `login.mjs` command and every live runner command need a clean `main` equal to `origin/main` (local docs commits count).
- Owner picked A: they create the token in the dashboard, then one command stores it. Note: "but use computer use to vet as far as you can to make it easy for me". `desk-control` is granted and loads at the next lead's start: walk the form, stop on the summary, never read or copy the token, stop on login or 2FA, release control at once (the owner retaking the mouse means stop).
- Form: open `https://dash.cloudflare.com/?to=/:account/api-tokens&permissionGroupKeys=%5B%7B%22key%22%3A%22d1%22%2C%22type%22%3A%22edit%22%7D%5D&name=Star%20Sling` (menu fallback: Manage account > API Tokens). It should pre-fill name "Star Sling" and D1 Edit. Add policy > scope Specified Workers > only `star-sling` and `star-sling-staging` > Editor. Expiration: none. Nothing else. Review token and stop. The owner clicks Create and copies it.
- Storing command (owner, after the push): `node C:\Users\dirty\projects\star-sling\scripts\cloudflare\login.mjs --live` (approve 1Password, paste at the hidden prompt). Send it to Skippy with the form report for one Needs You entry.
- After enrollment: independent validator on the plan's `## Validation`, then FCC retires its Star Sling commands (FCC's lead). Only a real run proves the `family-hq` refusal probe and the per-Worker reads.

## Release 1 order

F2 validator, sign-off, then su13 (delta validation in `star-sling-under13-names.md`, on `work/dk-7fed9e04/su13`) and the updater fix ride release 1, then F3 (rehearsal and live cutover: bookmark and export first, owner-approved member list, Skippy's go). `dk-6fa0865c` must have landed. Store s2 ships after F2. Skippy said no capture is needed for su13.

## After release 1

- `dk-a81c9954` parent-entered family names: plan and approved scope on `work/child-names/plan`. Any admitted adult device; large path, plan trimmer first. Follow-up `dk-b60a849c`.
- `dk-92dcda1b` earlier local games for an under-13 upgrader. `dk-0f4fc256` (Play Age Signals) dropped: approvals only where law requires, and Play distribution needed.

## Branches

| Branch (worktree) | SHA | State |
|---|---|---|
| `work/dk-7fed9e04/sf2` (`W\boards-f2`) | `7702f68` | In validation. Contains sf1 (`41315cb`) |
| `work/dk-7fed9e04/su13` (`W\boards-u13`) | `9c77e1f` | Under-13 slice on sf2; build result unconfirmed, not validated |
| `work/updater-signer/s1` (`W\updater-signer`) | `579b6dc` | `dk-90a633b9` fix and test on su13; **not compiled**: run ANU `fastCheck` |
| `work/child-names/plan` (`W\child-names`) | `6ab5d4d` | Plan only, on su13 |
| `work/dk-66784681/s2` (`W\store-s2`) | `effc574` | Store slices on sf2 and s1; contains s1 and smockups |
| `work/dk-da56e5fe/s1`, `s2fix` (`W\cf-login`, `W\cf-fix`) | `8ce25d3`, `e8d7c04` | Landed in local `main`; delete after the push |
| `work/dk-14706238/{s2a,s2b,s2c,s2d,smockups,sstaging}` | as in the accounts handoff | Filed under `dk-14706238`, superseded by F2 |

`W\validate-f2` is the validator's detached worktree; remove after its verdict.
