# M1CK3Y Zombies — migration report

Date: 2026-12-11 · Target: `F:\Projects\zomrat` · Baseline: `F:\Projects\OpenArcadium` (never modified)

This is the single document to read first. It states what was delivered, what was measured, what is **not**
done, and how to continue.

## 1. What was asked

Refactor the Minecraft Forge 1.8.9 client per the migration specification: audit before touching code, then
work phase by phase, compiling after every step, preserving every feature, config key and default, never
bypassing the authentication gate, and recording every change in a changelog.

## 2. Delivered, by phase

| Phase | Scope | Evidence | State |
|---|---|---|---|
| 0 | Source audit | `docs/audit/` (13 documents + findings CSV with 56 findings, 5 dependency cycles) + 4 scanner tools | complete (read-only) |
| 1 | Framework foundation: context, services, lifecycle, event bus, settings, modules, entity tracker, profiler | `SelfTest` 68 fixtures | complete, in-game check pending |
| 2 | Event/lifecycle/packet boundary: new bus, dual-publish bridge, client-thread packet queue | dispatch benchmark + `LegacyLifecycleTest` 6, `PacketQueueTest` 19 | complete |
| 3 | Game-data pipeline: rule corpus as data, scoreboard grammar, persistent threat tracker, parity observation | `ZombiesRulesTest` 125, `ZombiesStateTest` 37, `ZombieTrackerTest` 34, `ZombiesPipelineTest` 25 | complete in **observation** mode; switchover gated on in-game parity |
| 4 | Rendering: projection capture, own frustum, state guards, ESP migration (2D, outline, filtering) | `RenderMathTest` 50, `RenderStateTest` 11, `EspProjectionParityTest` 22 | complete |
| 5 | Configuration layer + migration analyser | `ConfigStoreTest` 33, `ConfigMigrationTest` 18 | partial: module replacement blocked on the UI (see §4) |
| 6 | UI/HUD: per-frame disk I/O removed, module catalogue abstraction, blur quality | `ModuleCatalogTest` 39, `ModuleCatalogContractTest` 78, `BlurQualityTest` 14 | partial: catalogue done, UI not yet switched |
| 7 | Dead code: 6 shader classes, 4 shader resources, dead projection path, 3 verified dead classes | usage evidence before each deletion; `dead-code-inventory.md` | partial: legacy framework retires after Phase 5 |
| 8 | Profiler artifacts + start-up diagnostics | `ProfilerDumpTest` 6, `DiagnosticsTest` 16 | tooling complete; benchmarks need in-game runs |

## 3. Numbers that were actually measured

**Event dispatch** (isolated JVM, Temurin 1.8.0_502, warmup, 1/4/8 listeners):

| listeners | legacy bus | new bus |
|---|---|---|
| 1 | 34.4 ns | 14.2 ns |
| 4 | 43.6 ns | 26.5 ns |
| 8 | 57.0 ns | 39.0 ns |

The new bus was re-baselined during Phase 2 when the first version measured *slower*; the reference numbers
and the reason are in `phase-2-report.md`. Slope: 3.23 ns/listener vs 3.54 ns/listener.

**Verification**: 18 headless suites, **612 assertions**, all passing; `gradlew build --offline` produces
`Zomrat-073026.jar` (58 MB) with `mixins.zomrat.refmap.json`.

**Findings**: 12 fixed, 14 partial, 5 preserved by decision, 19 deferred (owning phase named), 6 informational
corrections — all 56 accounted for in `findings-status.md`, where every `fixed` claim is machine-checked.

**Source**: 400 Java files — 305 legacy (314 minus the 6 shaders and 3 dead classes removed) and 95 new
(76 framework + 19 suites).

## 4. What is not done, and the honest reason

| Remaining | Why it is not done here |
|---|---|
| Switching the UI to `ModuleCatalog`, adding the blur-quality row | it is a **visual** change, and this environment has no client. The two catalogue implementations and the shared contract test are done, so the edit itself is mechanical |
| Phase 5 module replacement, group by group | blocked on the UI switch: 19 module classes are referenced by mixins, the UI hardcodes 34 entries, and the legacy `Config` would drop a new-style module's settings |
| Phase 7 legacy framework removal | only safe once Phase 5 is complete |
| Phase 8 benchmarks | need a running client; the artifacts (per-session CSV, diagnostics block) are ready |
| Checkpoints P1-4, P1-5, P2-11, P3-2, P4-4, P4-6, P6-B | need a running client; the exact steps and expected log lines are in `HANDOVER.md` |

No FPS or frame-time claim is made anywhere: the removals are argued from construction (work deleted, calls
reduced), and the dispatch numbers above are the only timing measurements taken.

## 5. How to continue

1. **Verify in game** — build, launch, and read the diagnostics block first; then follow the eight
   checkpoints in `HANDOVER.md`, watching `[zombies] state: … parity=N/0` for the switchover decision.
2. **Switch the UI** — `NeverloseMenu` should read `ModuleCatalog` instead of `Zomrat.moduleManager`; add the
   blur-quality row while in that file.
3. **Replace modules** — one group at a time, using the checklist in `phase-5b-report.md` §6 and
   `ConfigMigration` against a real config file to prove no setting was lost. Then remove the legacy
   framework (Phase 7) and run the benchmarks (Phase 8).

## 6. Constraints that were kept throughout

| Constraint | How it was kept |
|---|---|
| Config identity = module display name + setting name | pinned by `ConfigStoreTest` against legacy-shaped JSON |
| No module default changed | the only new knob (blur quality) defaults to the pre-existing behaviour, proven by pass-count parity |
| Authentication never bypassed | the validation gate and its `toggle()` path are untouched (B-14/E-2 preserved); the foreign `NativeGuard.class` was not copied |
| No invented facts | versions, build tooling and JDK facts come from the audit; every report cites files and counts |
| Changelog per step | 29 commits, one per phase part, each independently revertible |

## 7. Rollback

Every phase is one commit; the verbatim audited copy is commit `315127c`.

```powershell
git -C F:\Projects\zomrat log --oneline        # 29 commits
git -C F:\Projects\zomrat revert <commit>      # revert a single phase
```

`F:\Projects\OpenArcadium` is untouched and remains the permanent reference.
