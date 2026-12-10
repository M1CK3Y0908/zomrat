# Phase 3c — Persistent boss/threat state (report)

Date: 2026-12-11 · Project: `F:\Projects\zomrat`

## 1. What was built

| File | Purpose |
|---|---|
| `game/EntitySignature` | moved out of the rules package so snapshots can carry it without game→rules coupling |
| `game/EntitySnapshot` (extended) | now carries the raw name, signature and combat hints (baby, charged creeper, diamond sword, iron/chain armour, big slime) |
| `game/EntityTracker` (extended) | collects those hints **once per tick and only for hostiles**; adds a fine-grained `signatureOf` classifier |
| `util/Text` | pure `stripFormatting` (replaces `StringUtils.stripControlCodes` in the rules path) |
| `game/zombies/ThreatInstance` | immutable published view with **real** lifetime and health percent |
| `game/zombies/ZombieTracker` | persistent records keyed by entity id; mark-then-sweep removal; sorted immutable output |
| `game/zombies/ZombiesStateService` | runs the tracker each tick and exposes `threats()`; logs the top threat with the parity line |
| `test/ZombieTrackerTest` | 34 fixtures |

## 2. Audit findings closed

**B-02 — World Ender kill window was always ~5 s.** Cause: the legacy tracker called
`activeBosses.clear()` every frame and rebuilt `BossState`, so `activeTicks` never accumulated.
`ZombieTracker` keeps a record per entity id with `firstSeenTick`; `activeTicks` is
`lastSeenTick − firstSeenTick`. Pinned by the fixture:

```
ok   boss: active ticks grow across ticks (B-02) = 50
ok   boss: kill window shrinks (B-02) = 50
ok   boss: kill window never negative = 0
ok   boss: first seen is stable = 100
```

**Z-1 — `healthPercent` was never assigned.** It is now computed (`health / maxHealth * 100`, guarded
against a zero maximum). Pinned by `health: percent computed (Z-1) = 50.0`.

## 3. Other behaviour pinned by the fixtures

| Area | Fixture |
|---|---|
| Removal | entity disappears → record swept; dead entity never tracked |
| Re-acquisition | leaving and returning starts a **new** lifetime (full 100-tick window) |
| Name formatting | `§cWorld Ender§r` matches `WORLD_ENDER`, display name cleaned |
| Classification | Lily → MINI_BOSS/HIGH, Gertrude → CRITICAL, Nurse → SPECIAL_ENEMY |
| Ordering | INSTANT_FAIL → FINAL_BOSS → HIGH, distance as tiebreak |
| Filtering | unknown names ignored; **`Steve` is deliberately a known mini-boss** (the first run of the fixture failed because I assumed otherwise — the corpus is right, the fixture was wrong) |
| Zero max health | no division by zero |

## 4. Cost characteristics

- Records are allocated once per entity **when first matched**, then updated in place: no per-frame
  `BossState`/`TrackedThreat`/`IndicatorTarget` churn (audit F-07).
- Classification runs against a reusable `RuleContext`; matching is `String.contains` on the
  lower-cased name, no regex, no `toLowerCase` per rule (the name is sanitised once).
- The published `List<ThreatInstance>` is immutable and rebuilt per tick from the live records; the
  backing records do not change identity, which is what preserves lifetime.

## 5. Evidence

```
SelfTest            68/68      ZombiesRulesTest   125/125
LegacyLifecycleTest  6/6       ZombiesStateTest    37/37
PacketQueueTest     19/19      ZombieTrackerTest   34/34
compileJava --offline          BUILD SUCCESSFUL
```

Total: **289 assertions**, all exit code 0.

## 6. Not done / still gated

- The new tracker is **still observation-only** for rendering: the HUD continues to read the legacy
  `ZombiesHudData`. Switching the HUD to `ZombiesStateService.snapshot()` + `threats()` is gated on
  the in-game parity line (`parity=…/0`), as documented in the Phase 3b report.
- Indicator construction (`IndicatorTarget` equivalents) and the AI summary still come from the
  legacy path.
- `ZombiesSnapshot` does not yet contain the threat list; it is exposed alongside it on the service
  so the legacy snapshot API stays untouched until the switchover.

## 7. Next

Phase 4 — rendering engine (`ProjectionManager`, `FrustumManager`, `RenderStateManager`), which is
independent of in-game parity and removes the 24 GL queries + per-entity camera setup (F-02/F-03/F-04).
