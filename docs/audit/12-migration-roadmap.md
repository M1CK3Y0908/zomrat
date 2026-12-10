# 12 — Phased migration roadmap

Ordered by the dependency graph (§02.5), not by convenience. Each phase is independently compilable
and revertable (spec §16, §17.17–20). "Exit" means the checkpoint evidence exists, not "the code
looks done".

## 12.1 Ground rules

1. The legacy tree stays at `dev/`+`zomrat/` package paths with the **original names** until Phase 7;
   new code lands under `dev.m1ckey.zombies.*`. Both compile together in the same source set.
2. Every phase ends with: `gradlew compileJava` green, checkpoint tests green, `CHANGELOG.md` entry,
   and a single revertable commit (or a small series).
3. No phase renames a **module display name** or a **setting name** (they are config keys, §05.4).
4. No phase changes a **module default** (spec §17.12).
5. No optimisation is kept without the §11.5 counter proving it.

## 12.2 Phase overview

| Phase | Scope | Depends on | Size | Primary risk |
|---|---|---|---|---|
| 0 | Audit + roadmap (**this document set**) | — | done | — |
| 1 | `core/`, `event/`, `setting/`, `module/` skeleton; `EntityTracker` read-only; profiler | 0 | done | touching bootstrap wiring |
| 2 | Event bus migration + **module subscription lifecycle** + netty queue | 1 | done | event order/cancellation parity |
| 3 | Game-data pipeline: tick-driven zombies analysis, snapshot publication, LastMobCache, scoreboard cache | 1,2 | done (observation) | rule/corpus parity |
| 4 | Rendering: `ProjectionManager`, `FrustumPlanes`, `RenderStateManager`, ESP migration | 3 | done | visual equivalence |
| 5 | Module migration in groups (39 modules) | 2,3,4 **and 6b** | blocked | settings/config compatibility |
| 6 | UI/HUD decoupling + blur quality + per-frame I/O fixes + mixin repairs | 4,5 | 6a done | visual identity |
| 7 | Final decoupling: delete legacy adapters, remove dead code, package rename of integrations | 5,6 | 7a done | hidden dependencies |
| 8 | Final optimisation + benchmark report | 7 | S | none (measurement only) |

> **Amendment (2026-12-11, Phase 5b).** Phase 5 was originally ordered before Phase 6. Measured
> dependencies show module replacement needs the UI *and* the config source migrated first (19 module
> classes referenced by mixins, 34 hardcoded UI entries, and the legacy `Config` would drop a new-style
> module's settings). **6b therefore precedes 5.** Details: `phase-5b-report.md`.

## 12.3 Phase detail

### Phase 0 — Audit (complete)

Deliverables present in `docs/audit/`: inventory, dependency graph with 5 cycles, build report,
event audit, module audit, mixin audit, render audit, zombies audit, thread-safety audit,
integration audit, baseline protocol, this roadmap, findings register, changelog.

**Exit checklist (spec §18):** all 12 required audit artifacts exist ✔; prioritised roadmap exists ✔;
**no source file modified** ✔ (verified: only `docs/` and `F:\Projects\zomrat` were written).

### Phase 1 — Framework foundation (temporary legacy compatibility)

Build, under `dev.m1ckey.zombies`:

| Component | Contents | Legacy interaction |
|---|---|---|
| `core/Bootstrap` | one entry point called from `MixinMinecraft` after `new Zomrat()` | calls legacy init first, then own services |
| `core/ClientContext` | replaces static `Zomrat.*` fields **by delegation**, not by rewriting | legacy code keeps working |
| `core/ServiceManager` | ordered service lifecycle (`init/start/stop`) | new services only |
| `core/LifecycleManager` | phase ordering, shutdown hooks | adds to the existing hook |
| `event/*` | new bus (§04.6) **without** removing `EventManager` | dual-publish during the phase |
| `setting/*` | `Setting` + 7 types + serializer with **frozen names** | old `Property` untouched |
| `module/{Module,ModuleManager,Category}` | new base API, category enum | legacy modules still in the old registry |
| `game/EntityTracker` (read-only) | scans once per tick, publishes `EntitySnapshot[]`, classifies enemy types | **does not feed anything yet**; counters prove parity with legacy scans |
| `core/profile/Profiler` | §11.3 | always available |

**Exit:** `compileJava` green; client boots; `EntityTracker` counter reports the same entity counts as
a legacy scan on the same tick for 10 minutes; profiler CSV produced; **no behavioural change**.

### Phase 2 — Event system + lifecycle + packet boundary

1. Port 65 handlers to the new bus in **three groups** (services → render modules → the rest),
   keeping the legacy bus alive for the not-yet-ported half.
2. Introduce `Subscription` and wire `Module.setEnabled` → subscribe/unsubscribe. Fix
   `onEnabled` not being called for default-enabled modules (`Module.java:45`).
3. Fix the packet path: synchronous cancel decisions, immutable `PacketSignal`, FIFO drain on the
   client thread (§09.5); move `DelayManager` replay to the client thread.
4. Keep `TickEvent` double-fire semantics until every handler filters `EventType` — then decide,
   with the owner, whether to merge PRE/POST (behaviour change).

**Exit:** P2-1…P2-10 pass; dispatch microbenchmark re-run shows no regression vs §11.2; disabled
modules provably receive 0 events.

### Phase 3 — Game data pipeline (the core of the brief, §03-D…I)

1. `GameState` + `ZombiesSnapshot` (immutable) published once per tick; render reads only snapshots.
2. Move `MapAndRoundDetector.detect` → `MapDetector`/`RoundTracker` at **tick cadence with change
   detection**; `ScoreboardCache` with parse-on-change (removes 4 parses/frame).
3. `BossTracker`/`ThreatTracker` with persistent per-entity state (fixes B-02, Z-1), rule tables as
   immutable data (51 special rules + 15 boss IDs + mini-boss list).
4. `LuckyChestTracker` consuming `EntityTracker`'s armor-stand view; preserve 26 coords + defaults.
5. `LastMobCache` (fixes B-01, O(k·n)).
6. Rewire `BabyZombieWarning`, `DroppedPowerUpESP`, `NameTags`, `Radar`, `Rage`, `HUD` to the tracker
   (this is where F-01/F-10/F-12 die).
7. Classification fixture suite (§08.9) green.

**Exit:** P3-1…P3-7; per-frame entity scans ≤1; zero scoreboard parses in render; `activeTicks`
monotonic.

### Phase 4 — Rendering engine

1. `RenderContext`/`ProjectionManager`/`FrustumManager`/`RenderStateManager` per §07.11.
2. Migrate ESP 2D/3D to shared projected bounds; hoist camera setup; remove duplicate frustum test.
3. ESP OUTLINE: FBO lifecycle (enable-gated, cleared before use, freed on disable), `try/finally`
   around all temporary state, document the second render pass as intentional.
4. `ShaderManager`: validate links, cache uniforms, fail-safe when `programId == -1`; delete the four
   dead shader classes (no call sites) or move them to `wip/` — decision recorded.
5. Batch-compatible ESP draws where the Tessellator allows it (per-entity boxes → one buffer per
   mode) **only if** the visual diff stays pixel-identical.

**Exit:** P4-1…P4-7; GL query counter 0/entity; screenshot parity per mode.

### Phase 5 — Module migration (39 modules, small groups)

Groups: (a) 19 `KEEP` modules, (b) render modules, (c) player/world modules, (d) the 3
`REIMPLEMENT` ones (ESP already done in Phase 4, HUD split, Rage pipeline).

Per group: new `Module` subclass, settings re-declared with **identical names**, config keys verified,
legacy class deleted only after the UI no longer references it.

**Exit:** P5-1…P5-6; golden config test byte-identical.

### Phase 6 — UI / HUD preservation and optimisation

1. Decouple the menu from `Zomrat.moduleManager` (use `ModuleManager` query API) and from hardcoded
   module lists → categories (fixes "3 modules invisible in GUI").
2. Blur quality settings + scissored MASK clear + single `State` per frame (§07.7).
3. Fix per-frame disk I/O (F-14), HUD double persistence (`gui.arc` vs config), font `getFont`
   allocation (F-19), glyph-atlas leak.
4. Repair mixins B-03/B-04/B-05 (each with a log line proving the feature now runs), keep the
   `Render2D` dispatch point unchanged.

**Exit:** visual identity preserved (screenshot set), menu cost measured in scenarios 8–9, no
gameplay frame affected by menu code (verified by disabling it).

### Phase 7 — Final decoupling

Delete legacy `EventManager`, `Property`, old `Module`, `Zomrat` static wiring once zero references
remain; move FisProxy/Cosmetics/Account to `integration/`; remove `NativeGuard.class` (already out of
the build) and dead shader/AI-path code **with the owner's sign-off**; add an architecture test that
forbids the layering violations in §02.4.

**Exit:** dependency graph is acyclic and matches §02.4; the client still boots and plays.

### Phase 8 — Final optimisation and report

Re-run all nine scenarios, compare with the Phase 0 baseline, publish
`docs/perf/report.md` with the §11.6 evidence. Only then are any performance claims made.

## 12.4 First ten commits (Phase 1, concrete)

1. `chore: normalise line endings in copied sources` (whitespace-only; makes citations stable).
2. `feat(core): ClientContext + ServiceManager + LifecycleManager skeletons` (unused).
3. `feat(core): Bootstrap entry point wired after legacy init` (no behaviour change).
4. `feat(event): EventBus with registration-time adapters + tests`.
5. `feat(event): dual-publish Render2D/Render3D/Tick/Update/Packet alongside legacy bus`.
6. `feat(setting): Setting types + serializer with frozen-name tests`.
7. `feat(module): Module/ModuleManager/Category skeleton + registry tests`.
8. `feat(game): EntityTracker read-only scan + snapshot type + counters`.
9. `feat(core): Profiler with named sections + CSV dump`.
10. `docs: changelog + phase-1 validation report`.

## 12.5 Risk register

| Risk | Likelihood | Impact | Mitigation |
|---|---|---|---|
| Event ordering change breaks combat/visual behaviour | medium | high | dual-publish + P2-2 parity test before switching |
| Config key drift loses user settings | medium | high | golden-config test (P5-1) in CI, frozen names |
| Mixin parity change crashes at startup | low | high | keep mixin package/config untouched in Phases 1–5; compile + launch check each phase |
| Zombies rule drift changes detection | medium | high | fixture suite over all 51+15 rules (P3-1) |
| Rendering visual drift | medium | medium | screenshot parity gate (P4-4) |
| Netty queue reorders packets | low | high | P2-10 ordering test + FIFO design |
| Scope creep into "improve gameplay" | medium | medium | spec §17.15; changes limited to architecture + documented bug fixes |

## 12.6 Definition of done

The project is done when: all 314 legacy files are either migrated or deliberately deleted with a
recorded reason; the dependency graph is acyclic; the config golden test passes against a legacy save;
all nine scenarios are measured before/after; the classification fixture and ESP screenshot parity
tests are green; and `CHANGELOG.md` explains every architectural change and every behaviour fix.
