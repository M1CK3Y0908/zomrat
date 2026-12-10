# Handover — verification and remaining work

Date: 2026-12-11 · Target: `F:\Projects\zomrat` · Baseline: `F:\Projects\OpenArcadium` (untouched)

This document exists for one reason: several migration checkpoints can only pass in a running client, and
this environment has no client. Everything that could be verified headlessly has been; what follows is
exactly what to run, what to look for, and what a failure means.

## 1. Build and package (verified in this environment)

```powershell
$env:JAVA_HOME = 'C:\Program Files\Java\jdk-17'   # Gradle daemon only; the toolchain targets Java 8
cd F:\Projects\zomrat
.\gradlew.bat build --offline --console=plain
```

Verified result: `BUILD SUCCESSFUL`, output `build/libs/Zomrat-073026.jar` (58 MB),
`mixins.zomrat.refmap.json` present (29 KB). Offline works from the Gradle cache.

## 2. Headless verification (no client needed)

18 suites, **612 assertions**, all exit 0. The exact command is in [`README.md`](README.md#verification).

| Suite | Covers |
|---|---|
| `SelfTest` | core, service/lifecycle, event bus, settings, module framework |
| `LegacyLifecycleTest` | old bus + new bus coexistence, registration parity |
| `PacketQueueTest` | client-thread hand-off, ordering, drain |
| `ZombiesRulesTest` | 125 rule fixtures (maps, bosses, specials) |
| `ZombiesStateTest` / `ZombieTrackerTest` | state parsing, threat persistence |
| `ZombiesPipelineTest` | end-to-end pipeline over a scripted timeline |
| `ConfigStoreTest` / `ConfigMigrationTest` | config compatibility contract (C-06) |
| `ModuleCatalogTest` / `ModuleCatalogContractTest` | UI abstraction over legacy modules, plus one contract run against both catalogue implementations |
| `BlurQualityTest` | blur pass counts, default unchanged |
| `ProfilerDumpTest` | profiler CSV artifact |
| `DiagnosticsTest` | start-up diagnostics block (both config states, shape) |
| `RenderMathTest` / `RenderStateTest` / `EspProjectionParityTest` | projection math, state guard, ESP parity (22 fixtures) |
| `SourceHygieneTest` | source-level guards against silent regressions |

## 3. In-game checklist

**Read this first.** At start-up the client prints one block; everything else below is confirmation:

```
[m1ckey] diagnostics - M1CK3Y Zombies <version>
  services    : 2 started
  modules     : new=0 legacy=39
  config      : config/zomrat/default.json: 39 blocks
  - new registry is empty: the legacy modules still drive the UI and rendering
```

| Line | Normal on this build | If it differs |
|---|---|---|
| `services` | `2 started` | 0 means the framework did not start (see checkpoint 1) |
| `modules` | `new=0 legacy=39` | `legacy=unknown` means start-up order changed; a lower `legacy=` means modules failed to register |
| `config` | `…: N blocks` | `missing` on a first launch is expected; **on a later launch it is not**; `unreadable` means the file will be ignored and defaults used |

| # | Checkpoint | How to run | Pass looks like | Failure means |
|---|---|---|---|---|
| 1 | **P1-4 boot** | launch the jar, reach the main menu | log has `[m1ckey] bootstrap finished in … us` and `[m1ckey] dual-publish bridge installed (2D/3D/tick/packet)`; no `[m1ckey] framework bootstrap failed` | bootstrap threw; the client continues on legacy paths, so it can look fine while the new framework is dead |
| 2 | **P1-5 / P3 parity** | join a Zombies game, play ≥ 2 minutes (600 ticks) | every 600 ticks: `[zombies] state: … parity=N/0` and the tracker's `pipeline: ticks=…`; **no** `[zombies] PARITY MISMATCH` | a rule or parser difference — send the mismatch line verbatim; do not switch the HUD over |
| 3 | **P2-11 dual publish** | same session | `[m1ckey] dual-publish: r2d=… r3d=… tick=… packet=…` counters grow with activity | a hook is not firing; the new modules would silently never update |
| 4 | **P4-4 ESP parity** | stand still, screenshot with ESP 2D and then OUTLINE; compare with the same build of the baseline | boxes land on the same pixels | projection regression. Note: the new frustum uses the interpolated camera, so only entities within ~0.1 block of a frustum plane may differ |
| 5 | **P4-5/P4-6 outline state** | with entity shadows ON, enable OUTLINE, then disable it while mobs are on screen | shadows return; no lingering glow; no dark screen | a `FlagGuard`/FBO path leaked state |
| 6 | **P6-A main menu** | sit on the main menu ~30 s, watch for hitches | no periodic spikes (the per-frame account file read is gone) | something still reads the disk per frame |
| 7 | **P6-B blur quality** | set `blurQuality=0` in `config/Zomrat/nl_hud.txt`, restart, open the menu | blur still present, softer/cheaper; `blurQuality=2` looks exactly as before | the level-aware pyramid is wrong |
| 8 | **P8 profiling** | launch with `-Dm1ckey.profile=true`, play, quit | `logs/m1ckey-profile-<timestamp>.csv` exists with the header `section,count,avg_ns,…` | the shutdown hook did not run |

No FPS numbers are claimed anywhere in this migration. Run scenarios 1–9 of
`audit/11-performance-baseline.md` with profiling on if you want comparable numbers; each run leaves its own
CSV.

## 4. Known preserved quirks (not regressions)

These are deliberate: the migration preserves legacy behaviour, defects included, until the owner decides
otherwise. Do not "fix" them silently.

- `inferno` precedence in `BossRules` makes `INFERNO_PIGMAN` unreachable.
- A big slime is classified `UNKNOWN_BOSS`.
- Invisible enemies get map-dependent ids in the legacy tracker.
- ESP 2D uses `scaleFactor / scaleFactor²` (kept for pixel parity).
- `Module.toggle()` keeps the misapplied validation-token check (auth gate is never bypassed).
- Default-enabled modules still skip `onEnabled` (finding M-12; decided in Phase 5).
- `NativeGuard.class` (foreign binary in the baseline) was deliberately **not** copied; the Java facade is
  kept and the auth flow is unchanged.

## 5. Packaging findings — owner decision required

| Finding | Evidence | Why it was not changed |
|---|---|---|
| The 58 MB jar is dominated by 20 MiSans TTFs (~81 MB raw, ~55 MB compressed) | `assets/zomrat/fonts/misans*` | **All 10 weights are selectable** in the theme setting (`ClientTheme` font list), so none is unused. Loading them on demand would be a design change with visual risk |
| 94 `org/spongepowered/tools/**` annotation-processor classes are bundled, plus a `META-INF/services` mixin registration | jar entry listing | Pre-existing (also true of the baseline); excluding them needs a launch test to prove nothing depends on the bundled service registration |

## 6. Remaining work, in order

1. **6b — switch the UI onto `ModuleCatalog`** and add the blur-quality row. This is visual; it is the
   last blocker before module replacement. The catalog and its adapter are done and covered by 39 fixtures.
2. **5 — module replacement, group by group.** For each group: create the new class (identical display and
   setting names), repoint the mixins and UI list entries that reference it, delete the legacy class, then
   check the group with `ConfigMigration` against a real config file (see `phase-5b-report.md` §6).
3. **7 — delete the legacy framework** (`EventManager`, `Property`, legacy `Module`, legacy `Config`, the
   `core/bridge` publisher), then **8 — benchmarks** on the final build.

## 7. Rollback

Every phase is its own commit; the audit copy is commit `315127c`. To inspect:

```powershell
git -C F:\Projects\zomrat log --oneline
git -C F:\Projects\zomrat revert <commit>
```

The audited source at `F:\Projects\OpenArcadium` was never modified and remains the permanent baseline.
