# M1CK3Y Zombies

Independent Minecraft Forge 1.8.9 client for Hypixel Zombies, derived from the existing
Zomrat source tree (`F:\Projects\OpenArcadium`).

## Status

**Where this stands.** Phases 1–4 are complete and verified headlessly; 5–8 are partially done by
construction, because the remaining work needs a running client to confirm (the migration never trades a
verified property for an unverified guess). Everything that could be verified offline is: 18 suites / 612
assertions, an offline `build` producing a jar with a mixin refmap, every audit finding accounted for, and
zero textually-unreferenced classes.

**The one blocked dependency:** module replacement (Phase 5) needs the UI on `ModuleCatalog` first, and that
switch is visual. Its two halves are done and tested (`ModuleCatalog` + `ModuleManagerCatalog` satisfy one
shared contract), so the remaining UI edit is mechanical for whoever can see the screen.

| Phase | State | Deliverable |
|---|---|---|
| 0 — Audit | **complete** | `docs/audit/` (13 documents + machine-generated data) |
| 1 — Framework foundation | **complete (in-game check pending)** | `docs/phase-1-report.md` |
| 2 — Event system | **complete (in-game check pending)** | `docs/phase-2-report.md` |
| 3 — Game data pipeline | **3a/3b/3c complete (observation); switchover gated on in-game parity** | `docs/phase-3a-report.md`, `docs/phase-3b-report.md`, `docs/phase-3c-report.md` |
| 4 — Rendering engine | **4a/4b/4c/4d complete (matrices, ESP projection, outline state, frustum filtering)** | `docs/phase-4a-report.md` … `docs/phase-4d-report.md` |
| 5 — Module migration | **5a config layer + 5b analyzer done; replacement blocked on 6b (UI/config source)** | `docs/phase-5a-report.md`, `docs/phase-5b-report.md` |
| 6 — UI / HUD | **6a complete; 6b parts 1–3 complete (catalog, contract test, blur quality)** | `docs/phase-6a-report.md`, `docs/phase-6b-report.md` |
| 7 — Final decoupling | **7a/7b complete (dead shader stack, dead projection path, 3 verified dead classes); legacy framework removal pending** | `docs/phase-7a-report.md`, `docs/phase-7b-report.md` |
| 8 — Final optimisation | **8a/8b complete (profiler artifacts, start-up diagnostics); benchmarks need in-game runs** | `docs/phase-8a-report.md`, `docs/phase-8b-report.md` |

Phase 0 was read-only. Phase 1 created the target project here and added
`dev.m1ckey.zombies.**` — 73 framework files plus 17 headless suites — without changing legacy behaviour;
the audited source remains untouched at `F:\Projects\OpenArcadium` as the permanent rollback baseline.

## Verification

Headless, after `gradlew compileJava --offline` (JDK 17 daemon, Java 8 toolchain):

```powershell
# 18 suites, 612 assertions, all exit 0 (run from the project root; gson comes from the gradle cache)
$java = 'C:\Program Files\Eclipse Adoptium\jdk-8.0.502.7-hotspot\bin\java.exe'
$gson = (Get-ChildItem "$env:USERPROFILE\.gradle\caches" -Recurse -Filter 'gson-*.jar' |
         Where-Object { $_.Name -notmatch 'sources|javadoc' } | Select-Object -First 1).FullName
foreach ($t in 'SelfTest','LegacyLifecycleTest','PacketQueueTest','ZombiesRulesTest','ZombiesStateTest',
               'ZombieTrackerTest','ZombiesPipelineTest','ConfigStoreTest','ConfigMigrationTest',
               'ModuleCatalogTest','ModuleCatalogContractTest','BlurQualityTest','ProfilerDumpTest',
               'DiagnosticsTest','RenderMathTest','RenderStateTest',
               'EspProjectionParityTest','SourceHygieneTest') {
    & $java -cp "build\classes\java\main;$gson" "dev.m1ckey.zombies.test.$t"
}
```

What still needs a running client is listed in [`HANDOVER.md`](HANDOVER.md).

## Read in this order

1. [`MIGRATION-REPORT.md`](MIGRATION-REPORT.md) — what was delivered, measured, and what is not done.
2. [`HANDOVER.md`](HANDOVER.md) — what to verify in game, step by step.
3. [`audit/00-executive-summary.md`](audit/00-executive-summary.md) — verdict, top findings, what in the brief is wrong.
4. [`audit/12-migration-roadmap.md`](audit/12-migration-roadmap.md) — phases, dependencies, checkpoints.
5. [`audit/13-findings.csv`](audit/13-findings.csv) + [`findings-status.md`](findings-status.md) — every finding and its status.
6. Then the subsystem deep-dives (`01`…`11`) as needed.

## Documents

| File | Contents |
|---|---|
| `audit/00-executive-summary.md` | Verdict, 12 headline findings, corrections to the brief, risk register |
| `audit/01-source-inventory.md` | File/package/LOC inventory, module and mixin census |
| `audit/02-package-dependencies.md` | Dependency edges, 5 cycles, layering violations, target layering |
| `audit/03-build-and-environment.md` | Loom/Gradle/JDK facts, offline build proof, mixin plugin, NativeGuard anomaly |
| `audit/04-event-system.md` | EventManager audit, dispatch cost model, new EventBus design, benchmark protocol |
| `audit/05-module-framework.md` | Module/Property/ModuleManager/Config audit, 39-module inventory, migration classification |
| `audit/06-mixin-layer.md` | 39-mixin table, invalid injectors, thread contexts, config mismatch |
| `audit/07-render-pipeline.md` | Projection, frustum, ESP, framebuffers, blur, shaders |
| `audit/08-zombies-engine.md` | Scheduling, detectors, preserved rule tables, confirmed defects |
| `audit/09-thread-safety.md` | Netty boundary, data races, queue design, invariants |
| `audit/10-external-integrations.md` | FisProxy, cosmetics, accounts, NativeGuard / auth |
| `audit/11-performance-baseline.md` | Instrumentation design, benchmark scenarios, what could and could not be measured |
| `audit/12-migration-roadmap.md` | Phased plan with dependencies and validation checkpoints |
| `audit/13-findings.csv` | Structured findings register |
| `findings-status.md` | Every finding with its status; `fixed` rows are machine-verified |
| `MCP-WORKSPACE.md` | The decompiled MCP 1.8.9 sources in `minecraft-src/` and how to use them |
| `dead-code-inventory.md` | Generated Phase 7 input: classes with no textual reference |
| `MIGRATION-REPORT.md` | Single-document summary: delivered, measured, remaining |
| `HANDOVER.md` | What to verify in game, and what remains |
| `CHANGELOG.md` | Migration changelog (spec §17.17) |
| `audit/data/` | Raw scan output: package/boundary rollups, dependency edges, handler tables |

## Reproducing the audit data

```powershell
$py = 'C:\Users\bilim\.dsh\dsh-runtimes\dsh-primary-runtime\dependencies\python\python.exe'
& $py docs\tools\audit_scan.py      # inventory, package graph, external imports
& $py docs\tools\event_scan.py      # 65 event handlers -> class/method/event/priority
& $py docs\tools\module_scan.py     # 39 modules -> settings, handlers, scan sites
```

The scanners are read-only and resolve the source root as a constant at the top of each file.
