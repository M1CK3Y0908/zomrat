# Phase 8b — Start-up diagnostics (report)

Date: 2026-12-11 · Project: `F:\Projects\zomrat`

## 1. The problem this solves

The in-game checklist in [`HANDOVER.md`](HANDOVER.md) originally asked the owner to search several log lines
across start-up, world join and gameplay, and to know what "normal" looks like. That is a poor use of a
person's attention, and it makes a silent failure (framework not started, config not parsed) look the same as
a healthy run.

## 2. What the client prints now

```
[m1ckey] diagnostics - M1CK3Y Zombies <version>
  services    : 2 started
  modules     : new=0 legacy=39
  config      : config/zomrat/default.json: 39 blocks
  - new registry is empty: the legacy modules still drive the UI and rendering
```

| Line | Why it is there |
|---|---|
| `services` | 0 means the framework did not start — otherwise indistinguishable from success |
| `modules` | `new=0 legacy=39` is correct for this build; `legacy=unknown` means start-up order changed, a lower number means registration failed |
| `config` | `N blocks` / `missing` / `unreadable` are three different situations: first launch, normal, and "your settings will be ignored" |
| note | states explicitly that the legacy modules still own the UI, so nobody concludes the migration is finished |

## 3. Design

- `DiagnosticsReport` is a pure formatter (aligned keys, notes, deterministic `render()`), so its format is
  unit-tested and cannot silently drift.
- `Diagnostics.collect(...)` takes **every fact as a parameter**; the composition root reads the live
  registries. That keeps the class Minecraft-free and testable.
- The legacy module count is read defensively: start-up order can leave the legacy registry unavailable, and
  reporting `unknown` is honest where a default would be a lie.
- The whole call is wrapped: a diagnostics failure must never break start-up.

## 4. Evidence

```
diagnostics: passed 16, failed 0
eighteen suites: 612 assertions, exit 0
compileJava --offline: BUILD SUCCESSFUL
```

Fixtures cover: a real config with three blocks, a missing file (with the first-launch note), an unreadable
file (with no false block count), unavailable legacy registry, and the shape of the report itself (marker
line, indentation, alignment, note marker, null value).

## 5. What it does not do

It does not measure performance and does not assert correctness — it reports state. The parity counters that
matter for the switchover (`parity=N/0`, `PARITY MISMATCH`) are still printed by `ZombiesStateService`, and
they are the numbers to watch in checkpoint 2 of the handover.
