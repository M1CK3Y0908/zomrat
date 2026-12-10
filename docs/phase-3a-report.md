# Phase 3a — Game data pipeline: pure core and fixtures (report)

Date: 2026-12-11 · Project: `F:\Projects\zomrat`

Phase 3 is split in two increments so every step is verifiable on its own:

- **3a (this report)** — the pure, testable core: rule corpus as data, scoreboard grammar,
  map/room rules, last-mob cache, immutable snapshot. Nothing is wired into the live client yet.
- **3b (next)** — wire it: tick-cadence state service, parity observation against the legacy
  detectors, then removal of the per-frame parses/scans.

## 1. Delivered

| File | Purpose |
|---|---|
| `game/zombies/ZombiesMap`, `ThreatLevel`, `EnemyClassification` | enums mirrored from the legacy values (priorities 100/90/85/70/50/30/10, max rounds 30/30/105/30/40) |
| `game/zombies/rule/BossRules` | 15 boss ids, every EN/CN literal, legacy evaluation order, mini-boss table |
| `game/zombies/rule/SpecialEnemyRules` | **71 ordered rules** (the legacy chain is ~51 branches; compound branches were split into adjacent rows, e.g. name-or-signature, map-gated variants) |
| `game/zombies/rule/Rule`, `ThreatRule`, `RuleContext`, `EntitySignature` | data-driven matching; a reusable context means classification allocates nothing per entity |
| `game/zombies/rule/MapRules` | block signature at (0,72,12), round fallback, **pre-lowered room matcher** (removes the ~105 `toLowerCase()` allocations per frame the audit measured, once wired) |
| `game/zombies/GameInfo` + `ScoreboardParser` | the sidebar grammar (4 field families, EN/CN, `Time: 3:46 Kills: 37`) as a pure function |
| `game/zombies/LastMobCache` | **fixes B-01** (empty list no longer throws) and **F-10** (`isLastMob` is a field comparison; the list is scanned once per tick) |
| `game/zombies/ZombiesSnapshot` | immutable state object rendering will read instead of parsing/scanning |
| `test/ZombiesRulesTest` | 125 fixture assertions over the corpus, maps, parser and last-mob boundaries |

## 2. Evidence

```
java dev.m1ckey.zombies.test.ZombiesRulesTest
  ... 125 assertions ...
  zombies rules: passed 125, failed 0
  special rules in corpus: 71
exit code 0
```

Coverage: every boss id (EN + CN, including the exclusion rules for `Li'l Bombie`,
`Wither Skeleton`, `Herobrine's Minion`, `Angry Prisoner Minion`), signature-based boss ids,
mini-boss exactness (`Lily` vs `Lilyx`), 40+ special-enemy rules across all three tiers and the
Prison-only block, map block signatures, round fallback, room matcher semantics
(`equals` **or** `contains`, case-insensitive), EN/CN scoreboard lines, and the last-mob matrix
**0/1/2 hostiles × `zombiesLeft` 0/1/2** required by spec §03-I.

## 3. Legacy quirks preserved (deliberately)

| Quirk | Behaviour | Why preserved |
|---|---|---|
| `corrupeted pigman` typo | recognised as a boss by the is-boss check, but id resolution has no typo branch → `UNKNOWN_BOSS` | It is the shipped behaviour; "fixing" it would silently change detection output. Recorded as a candidate fix for the owner. |
| `inferno` precedence | any name containing "inferno" is a boss (`INFERNO`), so the `INFERNO_PIGMAN` special rule is unreachable | Documented in the audit (Z-3); rule kept so the corpus stays complete. |
| Big slime | `EntitySlime` size ≥ 8 counts as a boss but has no id → `UNKNOWN_BOSS` | Same reason. |
| Invisible enemies | id depends on map: `SHADY_SKELETON` (Prison), `SENTINEL` (Alien Zomrat), `INVISIBLE_ZOMBIE` otherwise; the rule also marks the entity as not visible | Detection output must not change. |

## 4. Design decisions

1. **Rules are data, not an `if` chain.** Each row declares keywords, map, round gate, entity
   signature and boolean hints; the first match wins. The corpus is reviewable as a table, testable
   without Minecraft, and Phase 5 can move it to a resource file without touching call sites.
2. **Room aliases are injected, not duplicated.** The legacy databases hold 105 aliases; copying them
   into the rule package now would create a second source of truth. `MapRules.RoomMatcher` takes the
   table pre-lowered; Phase 5 ports the tables, Phase 7 owns them.
3. **`RuleContext` is a reusable scratch object.** One instance per tracker, refilled per entity:
   classification performs no allocation in steady state (the audit's F-07 allocation churn).
4. **`LastMobCache` computes on demand per tick.** `update(tick, …)` is a no-op for a repeated tick,
   so callers cannot accidentally reintroduce the O(k·n) scan.
5. **`ZombiesSnapshot` is immutable** and will be published by the 3b service; nothing in the render
   path will parse text or scan entities.

## 5. What is explicitly *not* done yet

- **Nothing is wired into the running client.** The legacy engine still parses the scoreboard four
  times per frame (F-06) and rebuilds boss state every frame (F-07). **No performance claim is made
  for Phase 3a.**
- Player/gold lines are not parsed yet (the HUD card consuming them moves in Phase 6).
- Scoreboard *collection* (reading the sidebar into lines) is not implemented in the new tree yet; it
  belongs to the 3b live adapter together with the change-detection cache.
- Boss/threat *instances* with persistent per-entity state (B-02, Z-1) are designed but not built:
  they need the live adapter and the snapshot publication from 3b.

## 6. Checkpoints

| Checkpoint | Status |
|---|---|
| P3-1 classification fixture parity (all boss ids + the corpus) | **pass** — 125 assertions, exit 0 |
| P3-3 `LastMobTracker` unit tests (0/1/2 hostiles) | **pass** — including the crash case |
| P3-2 zero scoreboard parses in render | **not yet** (wiring is 3b) |
| P3-4 `activeTicks` monotonic across frames | **not yet** (needs persistent boss state, 3b) |
| P3-5 full-scan count per frame ≤ 1 | **not yet** (wiring is 3b) |
| P3-6 concurrency test for snapshot publication | **not yet** (3b) |

## 7. Next (Phase 3b)

1. `ScoreboardCache` live adapter: collect sidebar lines, poll on a tick budget, re-parse only when
   the text actually changed (`GameInfo.equals` is the change detector), publish counts.
2. `ZombiesStateService` on the new bus: build a `ZombiesSnapshot` per tick from
   `EntityTracker` + `ScoreboardCache` + `MapRules` + `LastMobCache`.
3. **Observation mode first**: log a parity line comparing the new snapshot with the legacy
   `ZombiesHudData` every 600 ticks; only after parity is green, switch `MapAndRoundDetector`/HUD to
   the snapshot and delete the per-frame calls.
4. Boss/threat instances with persistent per-entity state (fixes B-02: the World Ender window).
