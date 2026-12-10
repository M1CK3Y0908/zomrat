# Migration changelog

Format: `phase — date — change — evidence`. Every architectural change and every behaviour fix gets
an entry (spec §17.17). "No source change" is recorded explicitly, because Phase 0 is read-only.

## Phase 0 — Audit (2026-12-11)

**No source code was modified.** Only `F:\Projects\zomrat\docs\**` was written. Verified by the file
scan: 314 `.java` files under `F:\Projects\OpenArcadium\src\main\java`, unchanged, and the build
still resolves from its existing outputs (`compileJava` UP-TO-DATE under JDK 17).

### Deliverables

| Artifact | Contents |
|---|---|
| `docs/audit/00-executive-summary.md` | Verdict, 12 headline findings, 3 wrong premises in the brief, 2 findings the brief missed, honest limits |
| `docs/audit/01-source-inventory.md` | 314 files, 30,921 code lines, 62 packages, 39 modules, 39 mixins, 65 handlers, 264 settings, boundary table with corrected line counts |
| `docs/audit/02-package-dependencies.md` | Edge table, **5 cycles**, layering violations, target layering rule |
| `docs/audit/03-build-and-environment.md` | Loom 0.10.0.5 / Gradle 7.6.4 / JDK 17-vs-8 proof, dynamic mixin registration, `NativeGuard.class` resolution |
| `docs/audit/04-event-system.md` | Current bus, **measured** dispatch benchmark, target bus design, 7 checkpoints |
| `docs/audit/05-module-framework.md` | Module/Property/ModuleManager/Config audit, frozen config keys, 39-module classification |
| `docs/audit/06-mixin-layer.md` | 39-mixin table, 4 invalid injectors, `setReturnValue` no-ops, thread contexts |
| `docs/audit/07-render-pipeline.md` | Projection/frustum/ESP/FBO/blur/shader/font audits, target `render/` design |
| `docs/audit/08-zombies-engine.md` | Scheduling, per-frame cost table, full rule corpus to preserve, test plan |
| `docs/audit/09-thread-safety.md` | Netty boundary violations, 8 data races, queue design |
| `docs/audit/10-external-integrations.md` | FisProxy, cosmetics, auth/`NativeGuard`, AI, accounts |
| `docs/audit/11-performance-baseline.md` | What could/could not be measured, profiler design, 9 scenarios, operation-count acceptance |
| `docs/audit/12-migration-roadmap.md` | Phases 1–8 with dependencies, checkpoints, first ten commits, risk register |
| `docs/audit/13-findings.csv` | 56 findings: 14 × S1, 19 × S2, 16 × S3, 6 corrections, 1 undetermined |
| `docs/bench/EventDispatchBench.java` | Reproducible Java 8 dispatch benchmark (measured, see §04.3) |
| `docs/tools/*.py` | Read-only scanners that regenerate the inventory, handler table and findings |

### Key audit facts established

- Build: `gg.essential.loom 0.10.0.5` + `architectury-pack200` 0.1.3, Gradle 7.6.4, toolchain 8,
  **Gradle JVM must be JDK 17** (verified: JDK 8 fails, JDK 17 succeeds offline).
- Mixins are registered by **classpath scan** (`FMLLoadingPlugin`), not by `mixins.zomrat.json`.
- There is **no `Category` enum**; UI pages are hardcoded lists and 3 modules appear in none.
- Config identity is the **module display name + setting name** (`Config.java:95,109,262`).
- `Frustum.setPosition` is three field writes (bytecode-verified) — the brief's premise is wrong.
- Measured dispatch on Java 8: `Method.invoke` 34–37 ns, `MethodHandle` 64–69 ns → **MethodHandle
  would regress** the hot path.
- `NativeGuard.class` is a stale foreign binary (`arcadium/auth/NativeGuard`, loads
  `arcadium_guard.dll`), not referenced and not packaged; the live auth surface is an offline facade.

### Confirmed defects recorded for repair (no fixes applied)

B-01 empty-list crash in `LastMobTracker`; B-02 broken World Ender kill window; B-03 four injectors
that cannot bind; B-04 `setReturnValue` without `cancel`; B-05 SEND event bypassed on one overload;
B-06 double tick; B-15 missing `try/finally` in ESP outline; B-19 CRCRLF line endings.

## Phase 1 — Framework foundation (2026-12-11)

Target project created at `F:\Projects\zomrat` from the audited source, then the new framework was
added. Legacy behaviour unchanged except one additive call site.

### Repository

| Change | Detail |
|---|---|
| Baseline | 314 Java files + 58 resources copied from `F:\Projects\OpenArcadium`; **excluded** `src/main.7z` (46 MB) and the foreign `NativeGuard.class` (see §03.6) |
| Rollback | `git init`; baseline commit `315127c` |
| Whitespace-only normalisation | 300 files converted to LF (168 were `CRCRLF`), commit `0d6f23e`; `.gitattributes` pins `*.java text eol=lf` so line numbers stay stable |
| Build config | **unchanged** (loom 0.10.0.5, Gradle 7.6.4, toolchain 8, Gradle JVM 17) |

### New code (17 files, `dev.m1ckey.zombies.*`)

`core/` (Bootstrap, ClientContext, ClientInfo, LifecycleManager, Service, ServiceManager,
profile/Profiler, bridge/LegacyTickBridge) · `event/` (Event, Cancellable, Stoppable, EventPriority,
Subscribe, Listener, Subscription, EventBus) · `setting/` (SettingOwner, Setting + 7 types,
SettingScanner) · `module/` (Category, Module, ModuleManager) · `game/` (EntityKind, EntitySnapshot,
EntityTracker) · `test/SelfTest`.

### Behavioural changes

- **None to the legacy client.** The only legacy edit is three added lines in `MixinMinecraft`
  (`postStartGame`): `dev.m1ckey.zombies.core.Bootstrap.install();`, which is idempotent and catches
  every throwable.
- New background work: one `EntityTracker` capture per client tick (read-only) and a parity log line
  every 600 ticks. No rendering, gameplay, config, auth or module-default change.

### Verification

| Check | Result |
|---|---|
| `gradlew compileJava --offline` (JDK 17) | **BUILD SUCCESSFUL** |
| `SelfTest` (plain) | **68/68 pass**, exit 0 |
| `SelfTest` with `-Dm1ckey.profile=true` | **71/71 pass**, exit 0 |
| Legacy diff | 1 file, 3 added lines |

Report: [`phase-1-report.md`](phase-1-report.md). Checkpoints P1-4 (client boots) and P1-5 (10-minute
tracker parity) could not be executed here — no Minecraft client/display — and remain the owner's
in-game validation before Phase 3 consumes the tracker.

### Deliberate non-changes

No module display name, setting name, default state, keybind, build file or auth gate was touched.
`ClientInfo.NAME` exists but the user-visible "Zomrat" strings are left alone until Phase 7.

## Phase 2 — Event migration, lifecycle and packet boundary (next)

Dual-publish the five hot events, port handlers in three groups with an order/cancellation parity
test, replace "register all 39 modules" with lifecycle subscriptions, and move packet-derived state
off the Netty thread.
