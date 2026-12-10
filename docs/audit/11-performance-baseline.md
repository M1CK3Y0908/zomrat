# 11 — Performance baseline and measurement protocol

## 11.1 What could and could not be measured here — stated plainly

Spec §13 makes profiling mandatory and §17.6 forbids optimisation without evidence. This audit ran
in an environment with the sources, the build toolchain and the Java runtimes, but **without a
running Minecraft client or a Zombies session**. Therefore:

- **No FPS, frame-time, allocation-rate or GC numbers are reported anywhere in these documents.**
  Any such number here would be fabricated, and the spec explicitly forbids unsupported claims.
- What *was* measured is stated with its exact conditions: the **event-dispatch microbenchmark**
  (§11.2), which uses only Minecraft-free classes and therefore runs on the target JVM.
- Everything else in this audit is a **static count** of operations derived from code, labelled as
  such, together with the operation that must be counted at runtime to confirm it.
- The **baseline must still be captured on a real client before Phase 1 merges**, using the
  instrumentation in §11.3 and the scenarios in §11.4. Phase 8 cannot be signed off without it.

This is the honest position: the audit identifies *where* cost is produced and proves it by code
inspection; it does not claim *how much* frame time it costs.

## 11.2 Measured: event dispatch (target Java 8 runtime)

Harness: [`docs/bench/EventDispatchBench.java`](../bench/EventDispatchBench.java).
Runtime: Temurin `1.8.0_502`, `-Xmx512m -XX:+UseSerialGC`, 8 listeners, 2 M warmup + 5 M measured,
two passes in opposite order, allocations from `com.sun.management.ThreadMXBean`.

| Strategy | ns/dispatch (pass 1) | ns/dispatch (pass 2) | B/dispatch |
|---|---|---|---|
| `Method.invoke` + COW list (**current**) | 34.2 | 37.1 | ~0–1.2 |
| `MethodHandle.invoke` + array | 64.2 | 69.3 | 0 |
| typed listener + MethodHandle | 69.0 | 70.6 | 0 |
| direct virtual call (upper bound) | 19.1 | 15.4 | 0 |

Conclusions used by the plan: (1) **MethodHandle regresses** — do not adopt it; (2) dispatch is not a
frame-time bottleneck (~65 ns per `Render3D` frame with 15 listeners); (3) the win in Phase 2 is
lifecycle filtering and avoiding the *work inside* handlers, not nanoseconds.

Reproduce:

```powershell
$jdk8='C:\Program Files\Eclipse Adoptium\jdk-8.0.502.7-hotspot'
& "$jdk8\bin\javac.exe" -d docs\bench docs\bench\EventDispatchBench.java
& "$jdk8\bin\java.exe" -Xmx512m -XX:+UseSerialGC -cp docs\bench EventDispatchBench
```

## 11.3 Internal profiler design (Phase 1 deliverable)

```
dev.m1ckey.zombies.core.profile
├── Profiler.java        named sections, nanoTime start/stop, rolling window (256 samples)
├── Section.java         name, count, totalNs, min, max, p50, p95, p99
└── ProfileReport.java   on-demand dump to logs/profile-<timestamp>.csv
```

Requirements:

- **Compiled-in but disabled by default**: a `static final boolean ENABLED` read from the config
  (JIT removes the branches when false). Zero per-frame console logging (spec §13).
- `nanoTime()` only, two calls per section, no allocation in `stop()` (ring buffer of `long`).
- Percentiles computed only when a report is requested, never per frame.
- Sections required by the spec: `frame`, `event.dispatch`, `entity.track`, `zombies.boss`,
  `zombies.map`, `render.project`, `render.esp`, `render.hud`, `render.shader`, `render.blur`,
  `gc.alloc` (via `ThreadMXBean.getCurrentThreadAllocatedBytes` deltas per frame).
- CSV rows: `frameIndex,section,count,totalNs,maxNs,p50,p95,p99,allocBytes`.

Frame-time sampling: wrap the client's frame boundary (the `Render3D` event is already inside the
world pass; the profiler also samples `updateCameraAndRender` HEAD→RETURN) and store frame deltas in
a ring buffer for FPS/1 %-low/percentile reporting. `1 % low` = P99 of *inverse* frame time, computed
from the same ring buffer.

## 11.4 Benchmark scenarios (spec §13, verbatim list)

Each scenario must be run with identical resolution, render distance, graphics settings, FPS cap,
VSync and scene. Record for each: average FPS, 1 % low, P50/P95/P99 frame time, main-thread CPU,
per-section times, allocation rate, GC count/pauses.

| # | Scenario | Purpose |
|---|---|---|
| 1 | All custom modules disabled | framework floor |
| 2 | Basic HUD only | HUD/widget cost |
| 3 | Zombie ESP only (`mode=2`) | entity scan + 3D boxes |
| 4 | Multiple ESP features (ESP 2D+3D, NameTags, Radar, Chams) | combined render path |
| 5 | Boss + threat detection (engine on, no ESP) | analysis cost |
| 6 | Normal Zombies gameplay (default modules) | realistic |
| 7 | High entity density (late rounds, Alien Zomrat) | worst case |
| 8 | ClickGUI open, blur **on** | menu cost |
| 9 | ClickGUI open, blur **off** | menu cost split |

Capture protocol: 60 s per scenario after a 15 s warm-up, three repetitions, median reported; the
same map/round/position for gameplay scenarios (record seed/round in the report). Store raw CSVs in
`docs/perf/<phase>/<scenario>/`.

## 11.5 Operation counts to verify per finding (measurable without FPS)

These are the acceptance criteria that can be checked deterministically; they are what the migration
must prove, independent of machine noise:

| Finding | Counter | Baseline (read from code) | Target |
|---|---|---|---|
| F-03 projection GL queries | increment in `ProjectionManager` | 24 × N per frame | **0** per entity |
| F-02 camera setup | count `setupCameraTransform` calls per frame | 2 × N | 1 |
| F-01/F-04 duplicate scans/frustum tests | `EntityTracker` scan counter + frustum counter | 4 scans/frame, 2 tests/entity | **1 scan per tick**, 1 test/entity |
| F-05/F-06 analysis in render | counter in engine | 4 scoreboard parses/frame | **0**/frame; 1 per N ticks |
| F-07 boss allocations | counter of `BossState`/`Threat`/`Indicator` creations | per entity per frame | 0 steady-state (state cached by id) |
| F-10 last-mob scans | counter | 1 + k per tick | 1 per tick |
| F-15 dispatch | profiler `event.dispatch` | 65 handlers always | only enabled modules |
| F-13 blur surfaces | counter | 1 full-res clear per surface | 1 per frame |
| F-14 main-menu I/O | file-read counter | per frame | 0 per frame |
| F-19 font `getFont` | allocation counter | 1 × `String[2]` per call | 0 |

## 11.6 What "success" means for Phase 8

The spec forbids claiming improvements without evidence, so success is defined as:

1. **Operation counts**: every row in §11.5 reaches its target, shown by the profiler counters.
2. **Frame time**: in the same scenario, P95 and P99 frame time do not regress, and at least one
   scenario improves by a margin above run-to-run noise (report the noise band from the three
   repetitions).
3. **Allocation rate** per frame decreases in ESP/analysis scenarios (measured via
   `getCurrentThreadAllocatedBytes` deltas).
4. **Visual equivalence**: screenshot diffs per ESP mode and per HUD widget are pixel-identical
   except for documented fixes.
5. **No behavioural regressions**: the classification fixture and config-parity tests pass.

If (2) cannot be shown, the report says so and keeps only the operation-count wins. That is a
legitimate outcome; inventing an FPS claim is not.
