## Chosen scope

Lead decision after the plan trimmer, 2026-12-26. It overrides the sections below. No Owner asks row is cut or narrowed.

0. **Feasibility first:** confirm an OAuth login can get account_api_tokens:create, and that a token can be limited to the two Workers and the Star Sling D1. If not, ask the owner before writing code (account-wide D1 would also reach Family HQ data).
1. **One owner command** `login.mjs` (dry-run default, `--live`): OAuth, create staging D1 if missing, mint the scoped token, verify its policy, create-only write to Agents, revoke on failure. No MCP inside the script.
2. **One guarded runner** `run.mjs` plus data and moderate modules: fixed verbs and IDs, clean environment, WRANGLER_WRITE_LOGS=false, export output suppressed and path-guarded, additive migration scan with 0006 held on live, deploy requires clean origin/main and a REQUIRED --sharing flag, staging create/migrate/deploy with --ref.
3. Ordinary run_with_secrets; no broker change.
4. Validator, inventory comparison, focused tests, then FCC retires its Star Sling commands.

Cut: broker strict flag, TOML grammar checker, mutation records, nine-file split, full failure matrices, D1 create right on the runtime token.

**Amendment, 2026-12-26 (owner answer in Mailbox):** "Account-wide key, guarded to Star Sling (Recommended)". The feasibility stop in item 0 is resolved for D1 only:
- D1 access is account-wide by Cloudflare's design; the guard is the containment. The runner accepts only live D1 `042df20f-2b0c-4933-87b4-bfa70fa54495` and staging D1 `5d659e2e-718d-4c25-85e0-139f8e42f0dd` (from config and docs, not yet checked live) and Star Sling's own Worker scripts, and refuses anything else. This replaces the account-wide D1 fail-closed rule in S2 step 5 and owner ask 2's "D1 ... for the star-sling resources only".
- Workers rights stay limited to Star Sling's own scripts. No Workers Admin or other broader grant; if per-Worker grants cannot be issued, stop and report.
- The login command prints the sign-in URL and never opens a browser itself (Skippy).

**Amendment 2, 2026-12-26 (owner, Mailbox "How do we get the key?"):** "A: I make it in the dashboard, then one command stores it (Recommended)", note: "but use computer use to vet as far as you can to make it easy for me". This replaces the OAuth enrollment in S2 (cloudflare/cf issue 607) and owner ask 4's "login/token command" wording.
- The owner creates one account API token in the dashboard from exact settings (a pre-filled link if Cloudflare supports one).
- `node scripts/cloudflare/login.mjs --live` asks for the pasted token with hidden input, checks it, and creates the concealed vault item (create-only). Preview by default. The `cf` CLI enrollment and its dependencies are removed.
- The checks are behavior probes with the token itself (both pinned D1 IDs reachable, both Star Sling Workers reachable, another Worker script refused); the command states plainly anything it could not check.

## Owner asks (verbatim)

**Needs owner OK only if Cloudflare cannot enforce the requested resource scope.** Account-wide D1 access would be a broader grant. Do not silently substitute it or introduce recurring approvals.

| # | Owner's words (verbatim, with source) | Slice | Real-data acceptance check | Status |
|---|---|---|---|---|
| 1 | “Yes please” — owner, 12-25, `dk-da56e5fe`, replying to “If you'd rather Star Sling have its own Cloudflare login and script, so it doesn't depend on the FCC repo, I can file that as a ticket.” | S1–S5 | Operate the existing Star Sling Worker and D1 with the FCC checkout unavailable. | kept |
| 2 | “Star Sling gets its own scoped Cloudflare API token in the vault (D1 + Workers for the star-sling resources only)” — `dk-da56e5fe` | S1–S2 | Inspect the actual issued token's permission groups and resource selectors against the real account and resource IDs. | kept |
| 3 | “covering migrate, deploy, moderate, bookmark, inventory and export, run via run_with_secrets.” — `dk-da56e5fe` | S3–S4 | Exercise the commands against the real staging resources and existing live database, with destructive checks confined to staging. | kept |
| 4 | “no owner step except ONE scripted login/token command (dry-run default)” — dispatch brief | S1–S2 | One attended invocation provisions the credential. Subsequent sessions use it without another login. | kept |
| 5 | “no authorization steps for agents; safety from guards against mistakes” — owner ruling, dispatch brief | S1–S5 | Real Command Deck agent sessions complete brokered reads and staging writes with zero authorization requests or desktop prompts. | kept |
| 6 | “deploy (incl. BOARD_SHARING off\|family\|on for staging and live), moderate, bookmark, inventory, export, staging create” — dispatch brief | S3–S4 | Verify all three modes against the deployed F2 staging Worker and inspect live deployment configuration without changing family admission. | kept |
| 7 | “Keep the WRANGLER_WRITE_LOGS=false fix from FCC aff71d70 so signed export URLs never reach disk logs.” — `dk-da56e5fe` | S3–S4 | Complete a private live export and inspect the actual log locations for new Wrangler logs or signed URLs. | kept |
| 8 | “Keep FCC's commands working until the switch is verified, then retire the star-sling commands from FCC.” — `dk-da56e5fe` | S5 | Verify the independent path first. Subsequently confirm FCC rejects the retired forms and its own commands still work. | kept |

## Goal

Give Star Sling one attended Cloudflare enrollment and a small, guarded operational CLI using its own vault credential. Agents must be able to operate staging and live without FCC, further authorization requests, credential handling or accidental cross-project changes.

Diagnosis: none (new credential provisioning and operational tooling under `dk-da56e5fe`).

## Placement

| File | Responsibility |
|---|---|
| `scripts/cloudflare/login.mjs` | Owner-only enrollment entry point, dry-run default, one attended invocation and bounded cleanup. |
| `scripts/cloudflare/token.mjs` | Cloudflare permission selection, token creation, verification and rollback. Keep provisioning separate from ordinary operations. |
| `scripts/cloudflare/run.mjs` | Sole remote operations entry point. Parse the closed command grammar and dispatch validated operations. |
| `scripts/cloudflare/targets.mjs` | Fixed live and staging identities, config validation, staging commit snapshots and generated configuration. |
| `scripts/cloudflare/wrangler.mjs` | Extract the existing process launcher from `deploy.mjs`. Own sanitized child environments, captured output, failure reporting and safe mutation records. |
| `scripts/cloudflare/migrations.mjs` | Pending migration inspection, additive checks and Star Sling-specific hash pins. |
| `scripts/cloudflare/backups.mjs` | Bookmark, comparable inventory and private export. Port the relevant FCC `starSlingData.mjs` behavior. |
| `scripts/cloudflare/moderate.mjs` | Refactor the existing CLI into validated moderation operations consumed by `run.mjs`. Keep one SQL implementation. |
| `scripts/cloudflare/deploy.mjs` | Retain the existing offline bundle check and extract Worker upload and smoke verification. Remove combined remote migration and first-deployment provisioning. |
| `package.json`, `package-lock.json`, `knip.json` | Register CLI entry points, tests and checks. Pin any enrollment-only dependencies. Preserve the existing offline gate. |
| `tests/cloudflare/{login,commands,targets,migrations,backups,moderate}.test.mjs` | Headless contract and guard tests, alongside the existing worker and publisher suites. |
| `README.md`, `CLAUDE.md`, `STRUCTURE.md`, `docs/{DECISIONS,GOTCHAS}.md` | Operational instructions, authorization boundary, layout and recovery constraints. |

**Small broker prerequisite, separately owned:** `C:\Users\dirty\projects\mcp-servers\onepassword-vault-mcp\server.mjs`, `service-only.test.mjs`, `README.md`. Expose the existing strict service-only client through an optional `run_with_secrets` argument. The underlying client and operation-time broker enforcement already exist. Keep existing callers unchanged.

FCC is read-only throughout this change. Its eventual retirement belongs to its own lead. No Android, gameplay, Worker implementation or migration changes belong here.

## Sequence

### S1 — essential — Establish the unattended credential boundary

1. Confirm the existing release prerequisite from `docs/plans/star-sling-handoff-lead-v011-release.md`. v0.1.11 shipped, and the accounts handoff records v0.1.12.
2. Use the exact `mcp__onepassword-vault__run_with_secrets` tool, following `dirtyredz.com/docs/REVIEW.md` and `kids-pcs/scripts/controller/set-tv-block.ps1`. Set `cwd` to the Star Sling checkout. The command runs the checked-in Node entry point directly. Map `STAR_SLING_CF_TOKEN` to `op://Agents/Star Sling Cloudflare/credential`. Pin the public Cloudflare account ID in `targets.mjs`.
3. Make the broker's existing `createVaultClient({ requireServiceOnly: true })` available to that tool through an opt-in argument. Both field and document resolution must use the strict client when requested. Require the updated tool schema before invoking it. An unavailable, legacy, disabled or incompatible broker fails without desktop authentication or fallback.
4. Verify tool availability in the actual agent session. Command Deck's `src/agent/session/mcp/grants/lead-defaults.js` presently omits `star-sling`. Use the already equipped Skippy session for execution if the Star Sling lead lacks the tool. Do not require the owner to configure an MCP grant. Do not modify authorization policy.

**Why this removes approvals.** Command Deck's `src/agent/session/authorization/shell/secrets-invocation.js` classifies FCC's `npm run secrets` as owner-tier `secrets.access`, including Star Sling reads. `fcc-deploy-invocation.js` and `src/agent-host/authorization/trust/fcc-deploy-scope.js` recognize only narrow FCC-owned exceptions. Live Star Sling commands are excluded. The staging exception requires the FCC project, verified checkout and pinned runner, and its grammar excludes `--sharing`. Even a matching staging command is Skippy-tier.

The exact vault MCP tool is explicitly `tool.ordinary` in `src/api/contracts/authorization/policy.js`, with nested ordinary work classified as `work.assigned` in `tool-policy.js`. The service account can already read `Agents`. Strict resolution removes the separate Windows Hello fallback. These are existing sanctioned paths. No renamed secrets command, shell exemption or standing approval is needed.

### S2 — essential — One owner enrollment

Provide `node scripts/cloudflare/login.mjs` for preview and **`node scripts/cloudflare/login.mjs --live`** as the sole owner command. Preview must touch neither Cloudflare nor the vault.

1. Use a fixed local MCP client invocation of `run_with_secrets` for the attended provisioning child. Keep enrollment inaccessible from `run.mjs`. The child may use the vault project's existing attended SDK client for the **create-only** write, following `agent-eye/src/android/signing/vault/vault.mjs`. The general service account stays read-only. No secret reads outside `run_with_secrets`.
2. Use Cloudflare's supported browser OAuth enrollment with a pinned Cloudflare CLI and an isolated temporary profile. Request token provisioning and the minimum rights required for this enrollment. Capture all CLI output privately. The browser login and attended vault write occur within this invocation. Cloudflare documents OAuth account-token creation through `account_api_tokens:create` in its [token provisioning announcement](https://developers.cloudflare.com/changelog/post/2026-10-01-account-api-token-provisioning/) and [account token API](https://developers.cloudflare.com/api/accounts/tokens/methods/create/).
3. Before minting, check the exact account, discover permission groups, resolve the two known resource names and inspect available resource selectors. Use the attended session to ensure staging exists where resource-level grants require existing resources. Never recreate live resources.
4. Create a dedicated, non-expiring account token with Editor rights on the two existing Workers and minimum D1 rights. Exclude token administration, unrelated products and unrelated resources. Preserve the existing custom domain without changing routes. Verify actual permission IDs and resource selectors before accepting the result. Cloudflare now documents [individual Worker grants](https://developers.cloudflare.com/workers/authorization/workers/), superseding FCC ADR-125's blanket Worker-scope assumption. Its [general permissions documentation](https://developers.cloudflare.com/workers/authorization/) makes resource-level availability product-dependent.
5. **Fail closed on missing D1 scope or creation rights.** Establish whether this account can grant the exact D1 resources and support the required staging creation contract. Do not automatically grant account-wide D1 or Workers Admin. Record the precise unsupported capability if encountered.
6. Create one concealed field in the dedicated `Agents` item. Refuse duplicate or ambiguous items. Verify using the normal strict broker path, returning only success and nonsecret resource identity. On failure revoke the newly minted token, clean up only newly created vault state and discard the temporary OAuth profile. Report sanitized recovery status if cleanup fails. Never overwrite existing credentials.

FCC's `scripts/secrets/cloudflare/create-scoped-token.mjs` supplies the permission-building precedent. Its manually supplied bootstrap token, subsequent dashboard revocation and FCC vault slot do not meet this brief. `dirtyredz.com/scripts/review/mint-tokens.ps1` supplies the rollback precedent. Do not copy its `op` calls or Star Sling's signing provisioner.

### S3 — essential — Guarded execution and backups

Use `node scripts/cloudflare/run.mjs <verb> [arguments] [--live]`. All commands default to a credential-free preview. `--live` means execute remotely, including for commands explicitly prefixed `staging`. It never changes the selected target.

- Port the relevant protections from FCC's `agent-credentials/{starSling,deployGuards,cloudflare-run}.mjs`. Validate the complete argument list, reject duplicates and unknown options, and never forward arbitrary Wrangler arguments.
- Pin account `56ef4f4b38de350ea7be124222d200cc`, live Worker and D1 `star-sling`, D1 UUID `042df20f-2b0c-4933-87b4-bfa70fa54495`, binding `DB`, existing entry point, migrations directory, hostname and five-minute cron. Require clean `HEAD == origin/main` for every live operation, including reads. Reject unexpected TOML keys, duplicate settings, additional bindings, build commands and alternate environments.
- Resolve the repository from the script location. Invoke only the lockfile-installed Wrangler through Node with explicit config and null-device `--env-file`. Strip inherited Cloudflare, Wrangler and vault credential variables, including redirect overrides. Supply only the project token and pinned account to the Wrangler child. No OAuth fallback, shell interpolation, credential-bearing argv or inherited child output.
- Set `CI=true`, `WRANGLER_SEND_METRICS=false` and **`WRANGLER_WRITE_LOGS=false`** for every child. Capture both streams. Emit only operation-specific results and sanitized failures. Discard raw provider errors, signed URLs and response bodies. Record mutation time, target, verb, commit, sharing mode and outcome under ignored `.tmp/`, without SQL, credentials or personal data.
- The MCP resolves credentials before launching the real child. Keep local previews available before injection and repeat all guards in the execution process before Cloudflare access.

Implement the following operations.

| Command | Contract |
|---|---|
| `bookmark` | Validate the Time Travel response and return its bookmark only. |
| `inventory` | Match FCC's sorted-row SHA-256 calculation for `scores`, `shot_scores`, `board_scores` and `player_pictures`. Use `extra_id ?? picture_id` and board zero for older picture rows. Print counts, hashes and absent tables only. |
| `export --output <absolute-file>` | Require a fresh private destination outside every Git checkout and worktree. Resolve existing ancestors, reject links into repositories, alternate streams and existing files. Prevent overwrite and remove incomplete output on failure. Never echo export URLs or contents. |
| `moderate names\|devices\|members` | Fixed projections only. Return the requested moderation fields, never device token hashes. `members` requires the board schema. |
| `moderate delete <hex-id>` | Preserve Star Sling's existing score **and picture** deletion. Validate even-length uppercase hex. |
| `moderate revoke <device-id>` | Require a positive safe integer and revoke precisely that device. |

Preserve F2's board-aware moderation operations when branches integrate. Do not replace its removal tombstones with the older deletion semantics. Keep the SQL builder shared and reject unsupported schema operations.

### S4 — essential — Separate migration, deployment and staging

| Command | Behavior |
|---|---|
| `migrate` | Read remote `d1_migrations`, inspect pending files only, then apply them in order. |
| `deploy --sharing off\|family\|on` | Upload the Worker only. Preserve the existing route and verify unauthenticated `/v2/scores` returns 401. |
| `staging create` | Ensure the fixed staging database exists, safely recognize an existing one and verify its identity. No live creation or deletion. |
| `staging migrate [--ref <commit>]` | Apply only the selected staging source's migrations to staging. |
| `staging deploy [--ref <commit>] --sharing off\|family\|on` | Upload the selected Worker with the requested mode, isolated from the live hostname and D1. |

1. Port FCC's pending-only additive scan and Star Sling's approved `0004_level_scores.sql` byte hash. Keep `0006_private_boards.sql` explicitly held on live, even though FCC already carries its hash. Do not change either `0005` filename or order. Refuse unreadable migration history and edited pins. Deployment must never apply migrations.
2. Build staging configuration in a unique temporary directory with `star-sling-staging`, `workers_dev=true`, no custom route, the existing cron and the uniquely resolved staging UUID. Refuse missing, malformed, duplicate or live IDs. Never pass caller-supplied account, config, name, database or SQL.
3. Resolve `--ref` as a verified 7–40 character hexadecimal commit. Materialize only `src/worker` and `db/migrations` from that commit. Run the trusted checkout's tooling. Remove temporary directories in `finally`. Preserve the staging handoff's ability to deploy `7702f68`.
4. Use a shared validator for the three sharing modes. Default closed when omitted. Generate an explicit per-run setting without rewriting tracked TOML. Verify the deployed setting. Avoid enabling sharing on live during acceptance.
5. Keep `npm run deploy` as the existing offline bundle check. Remove direct credential-consuming `--live --create` and combined migration/deploy behavior, with a clear replacement instruction. Route moderation through the same guarded runner. When F2 lands, reconcile its `staging.mjs`, tests and Knip entries into this implementation.

The current checkout has neither the F2 Worker nor `0006`. F2 owns those changes. The open Docket note about FCC hardcoding `on` is stale against FCC's present `starSlingStaging.mjs`, which already accepts all three modes, and `dk-6fa0865c` is done. The remaining authorization grammar and FCC dependency still justify this work.

### S5 — essential — Verify independence and retire FCC

1. Leave FCC operational throughout enrollment and acceptance. Use the existing private backup location and independently compare real score and picture inventories before and after the switch.
2. Exercise the new path from a fresh agent session with FCC unavailable. Verify successful repeat execution without authorization prompts. Reconcile any partial remote operation before retrying.
3. After independent acceptance, hand the removal to FCC's lead. Retire its Star Sling parser, staging/data helpers, dispatch branches and broker declarations, with their dedicated tests and ADR-130/runbook references. Preserve FCC's own Cloudflare credential and commands. Coordinate removal of the obsolete Command Deck staging exception separately.
4. Do not mark the retirement complete until the FCC lead verifies it. Never revoke or repurpose FCC's token from Star Sling.

## Tests

- `login.test.mjs` — preview has no side effects, exact account and scoped permission selection, missing capabilities, existing item refusal, rollback after mint/write/readback failures, sanitized output and no bootstrap retention.
- Broker `service-only.test.mjs` — opt-in strict injection for both fields and documents, legacy and incompatible broker refusals, no desktop fallback, existing default callers unchanged.
- `commands.test.mjs` — complete grammar, dry-run defaults, command separation, rejected extra arguments, missing project credentials, malicious inherited settings, safe child argv and environment, suppressed signed URLs on success and failure.
- `targets.test.mjs` — actual committed TOML, live identity and clean-tree checks, unexpected settings, staging UUID isolation, commit snapshot restrictions, all six target/mode combinations and concurrent temporary directories.
- `migrations.test.mjs` — actual committed SQL files, both `0005` migrations, applied-history skipping, edited `0004`, destructive pending SQL, held live `0006`, staging-only branch migrations and malformed remote history.
- `backups.test.mjs` — FCC-compatible digest vectors, order independence, widened pictures, missing tables, malformed bookmark, Windows paths, existing files, worktrees, junctions, alternate streams and failed exports.
- `moderate.test.mjs` — fixed queries, invalid identifiers, picture cleanup, revocation and board-schema guards. Exercise SQL against local D1 without touching family data.

Use injected transports and temporary directories for failure tests. Real-data acceptance belongs to Validation.

## Verification

The implementer runs the documented Windows gate with Node 22.22.1 and a populated npm cache, in order.

```powershell
npm ci --offline --ignore-scripts --no-audit --no-fund
npm run typecheck
npm run lint
npm run format:check
npm run check:unused
npm test
npm run migrate:local
npx --offline wrangler deploy --dry-run
npm run deploy
dk check
```

Run `npm test` in the broker checkout for its separately scoped change. Confirm every Star Sling preview works with no credentials and creates no remote resources. Check that unsupported old live invocations fail with the replacement instructions.

No local Gradle, emulator or windowed tests. No Android release, live board migration or family membership change is required.

## Validation

- **Claim:** After one owner enrollment, agents can independently back up and operate Star Sling through its own credential with zero recurring authorization requests and no loss of existing scores or pictures.
- **Metric:** Owner commands, subsequent authorization requests, desktop prompts, successful operations, matching inventory counts/hashes, effective sharing modes and new credential-bearing log files.
- **Method:** Independent `validator` agent under `agents/validator.md` on Valhalla. Before developer dispatch, record the pre-change SHA, actual Command Deck classification and existing held-request evidence from the accounts handoff. Do not retry a held FCC request. On the candidate, observe the one enrollment, inspect the real token policy, and use fresh agent sessions with FCC unavailable. Invoke the exact broker tool with the project reference and strict service-only flag. Run live `bookmark`, `inventory`, `moderate devices` and private `export`. Independently inspect the private export in a restricted local SQLite database and compare counts and canonical row digests without publishing rows. Run staging `create`, `migrate --ref 7702f68` and deployments at `off`, `on`, then `family`. Against the deployed F2 Worker, authenticated `GET /v2/board` must return `(sharingEnabled, createEnabled)` of `(false,false)`, `(true,true)` and `(true,false)` respectively. Exercise moderation mutations only on disposable staging records. Verify live migration has no unexpected pending files, deploy the unchanged approved live Worker with sharing closed, confirm the binding, hostname and 401 probe, and repeat inventory during a quiet interval. Inspect actual authorization history and Wrangler log locations. Leave staging in `family`.
- **Runs:** 1 deterministic acceptance sequence per SHA where applicable, with a second fresh agent session on the candidate to establish credential reuse.
- **Target:** One attended command, zero subsequent authorization requests or desktop prompts, all required operations successful, all three staging modes correct, no unauthorized scope, no live `0006`, identical live score and picture counts/hashes, zero leaked credentials or signed URLs. Any failure keeps FCC available.
- **Baseline:** main `0a0e656`, 2026-12-26. `scripts/cloudflare/` holds only `deploy.mjs` and `moderate.mjs` and there is no Star Sling token, so no approval-free independent path exists. The FCC staging migrate (request `40e02590-244a-4a16-b126-69b0d10f933b`) was held for approval, not run, and is not to be retried.

### Amendment, 2026-12-26: after the validation-bar check (Skippy authorized the check)

Overrides the Method above where they differ.

- No strict service-only flag: both fresh sessions use ordinary `run_with_secrets` and must show zero authorization requests and desktop prompts.
- Expected token policy: account-wide D1 plus grants limited to the Workers `star-sling` and `star-sling-staging`. Confirm both pinned D1 IDs against the real account. Focused tests show the runner refuses any other target before contacting Cloudflare.
- `staging create` must recognize the existing staging database and confirm its pinned ID. Leave the real database in place; cover the missing case with a focused test.
- After FCC retirement (S5): confirm FCC rejects the retired Star Sling commands and an FCC-owned command still works.
- The validator confirms the recorded baseline classification and request history without replaying the request.

## Docs

- `README.md` — Replace obsolete credential injection, live creation and combined deployment instructions with the single enrollment command, broker invocation contract, verb examples and backup sequence.
- `CLAUDE.md` — Document unattended guarded Cloudflare operations separately from Android signing and release coordination. Preserve the dry-run gate.
- `STRUCTURE.md` — Expand `scripts/cloudflare/` responsibilities and add `tests/cloudflare/` under Layout.
- `docs/DECISIONS.md` — Record dedicated token ownership, actual provider scopes, strict service-account injection, fixed targets and separation of migration from deployment.
- `docs/GOTCHAS.md` — Replace the FCC-only migration warning. Document live export availability impact, quiet-period inventory comparisons, log suppression, held `0006`, staging isolation and recovery after partial operations.
- `docs/FEATURES.md` — No change. Gameplay and user-facing features remain unchanged.

## Open questions / assumptions

- **Resource scope is the material feasibility question.** Cloudflare documents individual existing Worker grants. Exact D1 resource-level writes and creation of a missing database under such a grant remain unverified. Plan under the strict requested scope. If unavailable, report the provider limitation before issuance. Broader account rights require a recorded owner ruling.
- **Enrollment assumption.** The single owner command includes browser consent and the attended SDK vault write within its broker-launched child. The existing general `run_with_secrets` implementation cannot itself create vault items or accept interactive stdin. The provisioning design must demonstrate this complete flow before cutover. Never introduce manual dashboard token preparation, an `op` command or a second owner command.
- **Broker dependency.** The current MCP schema lacks the underlying client's strict-service switch. Exposing it is a small external dependency justified by the absolute no-prompt requirement. A service-mode preflight alone cannot guarantee operation-time enforcement.
- **Scope tradeoff.** Port the small, proven FCC guards into Star Sling instead of introducing a shared deployment package. This duplicates some validation logic deliberately and removes the runtime dependency. Arbitrary staging SQL, seeding, teardown, live resource creation and secret deletion are outside the requested command set.
- **Evidence limits.** This is a read-only plan. No build, credential provisioning or remote validation was performed. `dk show` reported that this sandbox checkout was not recognized as a Git worktree, so the checked-in item body was read directly. No Docket state was changed.