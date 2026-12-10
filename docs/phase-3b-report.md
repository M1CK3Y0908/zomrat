# Phase 3b — Wiring and parity observation (report)

Date: 2026-12-11 · Project: `F:\Projects\zomrat`

## 1. Delivered

| File | Purpose |
|---|---|
| `game/zombies/ScoreboardLines` | sidebar collection (team colour slot → slot 1, last 15 lines, colour-stripped), reusable buffers |
| `game/zombies/ScoreboardCache` | **parse on change only**: hash the lines, re-parse when they differ, confirm with equality; counts polls/parses/changes |
| `game/zombies/ZombiesStateTracker` | pure state machine reproducing the legacy decision order and latching |
| `game/zombies/ZombiesStateService` | new-bus service (order 60): block signature → sidebar poll → snapshot publication → **parity log** |
| `core/Bootstrap` | registers the service before context start |
| `test/ZombiesStateTest` | 37 fixtures incl. a 3,600-frame simulation |

The service runs **in observation mode**: it reads the same inputs as the legacy engine, builds the
snapshot, and logs a parity line every 600 ticks comparing itself with `ZombiesHudData`
(`[zombies] state: … polls=… parses=… parity=checks/mismatches` and `PARITY MISMATCH new{…} legacy{…}`).
It does not touch legacy state and does not change what the HUD renders.

## 2. Evidence

```
java dev.m1ckey.zombies.test.ZombiesStateTest
  ok   cache: same text is not reparsed
  ok   state: room overrides block signature
  ok   state: round > 30 falls back to alien
  ok   state: unparsable round keeps the previous one
  ok   state: no last mob when the list is empty (B-01)
  ok   sim: frames simulated = 3600
  ok   sim: parses equal to the number of changes = 12
  sim: vastly fewer parses than the legacy 4-per-frame path
  zombies state: passed 37, failed 0
exit code 0
```

**Simulation (design-level, not a client measurement).** 3,600 frames at 60 FPS with a sidebar that
changes every 5 seconds: the cache performed **12 parses**. The legacy path parses four times per
frame (audit F-06), which is **14,400 parses** for the same 3,600 frames — a 1,200× reduction in
parse count *once the render side is switched over*. This is a count of operations, not a frame-time
claim.

## 3. Preserved decision order (pinned by tests)

1. Block signature at `(0,72,12)` is the first source of truth.
2. Parsed sidebar info marks the session as a Zombies game.
3. A room match **overrides** the block signature (legacy behaviour — verified by
   `state: room overrides block signature`).
4. Unknown map with round > 30 → Alien Zomrat.
5. Missing round/left text keeps the previous value (latching).
6. `maxRounds` always follows the resolved map (30 / 30 / 105 / 30 / 40).

## 4. Why the switchover is not in this commit

Checkpoint P3-2 ("zero scoreboard parses in render") requires the legacy per-frame calls to be
removed, and that is only safe **after parity is observed green in-game** (P3-2 depends on P3-11
below). This environment has no Minecraft client, so the sequence is:

1. owner runs the client once in a Zombies game (or at least a lobby → game transition);
2. checks the log for `parity=…/0` (or investigates any `PARITY MISMATCH` lines);
3. then the render side switches to `ZombiesStateService.snapshot()` and the four per-frame parses
   (plus the per-frame boss rebuild) are deleted.

Removing them now would be an unverified behavioural change to map/round detection — exactly what
spec §17 forbids.

## 5. Cost profile of the observation path (static)

| Per tick (20/s) | Work |
|---|---|
| 1 | `getBlockState(0,72,12)` |
| ≤ 15 | line formatting + colour strip (only inside {@code ScoreboardLines}) |
| 0–1 | sidebar parse (only on change) |
| 1 | hostile-list pass for the last-mob cache (already part of the tracker snapshot) |
| 1 | `ZombiesSnapshot` allocation |

For comparison, the legacy path per **frame** does 1 sidebar parse in the engine plus 3 in the HUD
layout, and a full boss/threat rebuild. No frame-time claim is made for the observation path, since
it currently runs *in addition to* the legacy path.

## 6. Checkpoint status

| Checkpoint | Status |
|---|---|
| P3-1 classification fixtures | **pass** (Phase 3a: 125) |
| P3-3 last-mob unit tests | **pass** |
| P3-6 snapshot publication is immutable | **by construction** (final fields, volatile publish); concurrency test still pending |
| P3-2 zero parses in render | **blocked on in-game parity** (§4) |
| P3-4 `activeTicks` monotonic | not yet — needs persistent boss instances (next) |
| P3-5 scan count ≤ 1/frame | not yet — same reason as P3-2 |
| P3-11 in-game parity | **not run** — needs a client; log line ready |

## 7. Next

1. **Boss/threat instances with persistent per-entity state** (pure, testable): fixes B-02 (World
   Ender window always ~5 s) and Z-1 (`healthPercent` never set), and produces the indicator list
   from a snapshot instead of rebuilding per frame.
2. Then Phase 4 rendering (`ProjectionManager`/`FrustumManager`), which does not depend on in-game
   parity and removes the 24 GL queries per entity.
