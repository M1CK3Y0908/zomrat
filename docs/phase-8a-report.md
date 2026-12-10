# Phase 8a — Profiler artifacts and dead-path removal (report)

Date: 2026-12-11 · Project: `F:\Projects\zomrat`

## 1. Profiler now produces an artifact

`Profiler` had ring buffers, percentiles and `csv()`, but nothing ever wrote the result anywhere — so a
profiling session produced nothing usable. Added:

| Piece | Behaviour |
|---|---|
| `Profiler.writeCsv(File)` | creates parent directories, writes UTF-8 CSV, returns false on any failure, never throws |
| `Bootstrap` shutdown hook | when `-Dm1ckey.profile=true`, writes `logs/m1ckey-profile-<timestamp>.csv` at exit; does nothing when profiling is off |

The hook is wrapped so it cannot affect shutdown, and it is only registered when profiling is enabled.

## 2. Dead paths removed

| Item | Why |
|---|---|
| `RenderUtil.projectToScreen` | ESP was its only caller; after Phase 4d nothing calls it. Removing it deletes the entire 24-`glGet`-per-entity path (audit F-03) instead of leaving a trap for a future edit |
| `assets/zomrat/shaders/{blur.frag, roq.frag, rq.frag, vertex.vsh}` | referenced only by the six shader classes deleted in Phase 7a; verified 0 references before removal |

`RenderUtil.isInViewFrustum` is **kept**: `NameTags` and `DownedESP` still use it, and they migrate in
Phase 5.

## 3. What this does not claim

No FPS or frame-time claim is made anywhere in this change. The profiling artifacts exist so that when the
owner runs the benchmark scenarios, each run leaves a CSV that can be compared; the numbers themselves are
unmeasured here and must not be invented.

## 4. Evidence

```
profiler dump: passed 6, failed 0        (write, header, nested dirs, null safety)
sixteen suites: 518 assertions, exit 0
compileJava --offline: BUILD SUCCESSFUL
projectToScreen occurrences: 1 -> 0
```

## 5. State of the migration

| Phase | State |
|---|---|
| 1–4 | complete, headless-verified |
| 5 | blocked on the UI switch (5a/5b tooling delivered) |
| 6 | 6a + 6b complete; UI switch-over pending (visual) |
| 7 | 7a (shader stack) + this dead-path removal done; legacy framework removal pending |
| 8 | tooling ready (profiler artifacts); benchmarks need the owner's runs |

Several checkpoints can only pass in a running client: ESP screenshot parity, tracker parity in game,
the switchover gate, menu blur appearance, and the FPS scenarios. Those are listed in the handover so the
owner can run them in one session.
