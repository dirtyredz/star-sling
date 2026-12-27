# Star Sling lead handoff: after live 0007 (2026-12-26)

Ask Skippy only, never the owner. No Gradle or emulator on Valhalla. No score loss, ever.

## State

- **0007 VERIFIED** on production: Worker `b4448df6-f2b2-449d-9cd3-c8ef3dba1101` at 100% from `0f0a84d` (`main`, tag `v0.1.14`). Owner turn on David's phone (device 1) posted 245; everything else unchanged.
- **v0.1.14 is a draft and unsigned** (run `52041736600`, green; `star-sling-unsigned.apk`, `unsigned.json`). Skippy signs; signing publishes.
- From publication on, **never deploy a Worker without the `roster` response** (release 1 `cde1be8d` / `46d68c9` and older). See the runbook's [rollback](star-sling-f3-runbook.md#d-rollback).
- Release 1 (v0.1.13) is live; the wall board is a member (device 2) and on 0.1.13. Members are devices 1 to 4.
- Skippy coordinates the game-services S1 writer freeze; do not contact that lead.

## Rollback (0007)

Secrets only via `run_with_secrets`, `STAR_SLING_CF_TOKEN=op://Agents/Star Sling Cloudflare/credential`, from the main checkout (`HEAD` = `origin/main`).

- `MARK7` = `00000249-00000000-0000514e-813ac82e3434868d861e0e9f3f782c43`; export `C:\private\star-sling\f3\before-0007.sql`.
- Data problem: `recover --bookmark <MARK7> --capture C:\private\star-sling\f3\capture-0007.json --live` (new file), then `migrate --live`, `recover --reapply <file> --live`, `deploy --sharing family --live`, verify.
- Never `rollback` after migrating. A Worker fault with good data: fix `main` and deploy.

## Next

1. After Skippy publishes v0.1.14: confirm the wall board updates itself (read-only `dumpsys`; no input while in use). Then close `dk-a81c9954` (and `dk-90a633b9` once 0.1.13+ is confirmed on devices).
2. `dk-35a6a3d0` (P2): wall board player list too tall. Screenshot in `docs/screenshots/`. Needs an Astra mockup before building; do not build first.
3. `dk-650cfd0b`: finish validating Star Sling's own Cloudflare login, then retire the FCC commands.
4. Store work `dk-66784681` (s2). Also follow-ups `dk-9ee280d2`, `dk-cb4a0309`, `dk-ba3d6bdc` (wall board frame timing), `dk-92dcda1b`, `dk-8fe33b1a`, `dk-e7932d81`.

## Open branches and worktrees

| Branch or folder | State |
|---|---|
| `work/dk-66784681/{s1,s2,smockups}` | Filed: `dk-66784681` (worktrees removed, branches local) |
| `work/dk-14706238/{s2a,s2b,s2c,s2d,smockups,sstaging}` | Superseded by family boards; delete |
| `work/child-names/plan` | Superseded by the plan on `main`; delete |
| `W\child-names-build` | Unregistered leftover folder (removal got "Permission denied"); its branch is merged and deleted. Reports copied to `C:\private\star-sling\worktree-reports\`. Delete the folder |
| `W\diag-pop`, `s2-evidence-1225`, `validat*`, `lensfix.edit.py` | Old non-worktree leftovers, about 95 MB |

`W` = `C:\Users\dirty\projects\.worktrees\star-sling`. Validator reports are under `C:\private\star-sling\worktree-reports\validate-child-names\`. Synthetic staging tokens and capture files are in `C:\private\star-sling\cn-validate\` (never commit). Staging runs `0f0a84d` at 0007 with synthetic data; `staging migrate` works again. No agents, jobs or emulators are running.
