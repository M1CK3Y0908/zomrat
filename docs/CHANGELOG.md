# Migration changelog

Format: `phase — date — change — evidence`. Every architectural change and every behaviour fix gets
an entry (spec §17.17). "No source change" is recorded explicitly, because Phase 0 is read-only.

## Phase 0 — Audit (2026-12-11)

**No source code was modified.** Only `F:\Projects\zomrat\docs\**` was written. Verified by the file
scan: 314 `.java` files under `F:\Projects\OpenArcadium\src\main\java`, unchanged, and the build
still resolves from its existing outputs (`compileJava` UP-TO-DATE under JDK 17).

### Deliverables

| Artifact | Contents |
|---|---|
| `docs/audit/00-executive-summary.md` | Verdict, 12 headline findings, 3 wrong premises in the brief, 2 findings the brief missed, honest limits |
| `docs/audit/01-source-inventory.md` | 314 files, 30,921 code lines, 62 packages, 39 modules, 39 mixins, 65 handlers, 264 settings, boundary table with corrected line counts |
| `docs/audit/02-package-dependencies.md` | Edge table, **5 cycles**, layering violations, target layering rule |
| `docs/audit/03-build-and-environment.md` | Loom 0.10.0.5 / Gradle 7.6.4 / JDK 17-vs-8 proof, dynamic mixin registration, `NativeGuard.class` resolution |
| `docs/audit/04-event-system.md` | Current bus, **measured** dispatch benchmark, target bus design, 7 checkpoints |
| `docs/audit/05-module-framework.md` | Module/Property/ModuleManager/Config audit, frozen config keys, 39-module classification |
| `docs/audit/06-mixin-layer.md` | 39-mixin table, 4 invalid injectors, `setReturnValue` no-ops, thread contexts |
| `docs/audit/07-render-pipeline.md` | Projection/frustum/ESP/FBO/blur/shader/font audits, target `render/` design |
| `docs/audit/08-zombies-engine.md` | Scheduling, per-frame cost table, full rule corpus to preserve, test plan |
| `docs/audit/09-thread-safety.md` | Netty boundary violations, 8 data races, queue design |
| `docs/audit/10-external-integrations.md` | FisProxy, cosmetics, auth/`NativeGuard`, AI, accounts |
| `docs/audit/11-performance-baseline.md` | What could/could not be measured, profiler design, 9 scenarios, operation-count acceptance |
| `docs/audit/12-migration-roadmap.md` | Phases 1–8 with dependencies, checkpoints, first ten commits, risk register |
| `docs/audit/13-findings.csv` | 56 findings: 14 × S1, 19 × S2, 16 × S3, 6 corrections, 1 undetermined |
| `docs/bench/EventDispatchBench.java` | Reproducible Java 8 dispatch benchmark (measured, see §04.3) |
| `docs/tools/*.py` | Read-only scanners that regenerate the inventory, handler table and findings |

### Key audit facts established

- Build: `gg.essential.loom 0.10.0.5` + `architectury-pack200` 0.1.3, Gradle 7.6.4, toolchain 8,
  **Gradle JVM must be JDK 17** (verified: JDK 8 fails, JDK 17 succeeds offline).
- Mixins are registered by **classpath scan** (`FMLLoadingPlugin`), not by `mixins.zomrat.json`.
- There is **no `Category` enum**; UI pages are hardcoded lists and 3 modules appear in none.
- Config identity is the **module display name + setting name** (`Config.java:95,109,262`).
- `Frustum.setPosition` is three field writes (bytecode-verified) — the brief's premise is wrong.
- Measured dispatch on Java 8: `Method.invoke` 34–37 ns, `MethodHandle` 64–69 ns → **MethodHandle
  would regress** the hot path.
- `NativeGuard.class` is a stale foreign binary (`arcadium/auth/NativeGuard`, loads
  `arcadium_guard.dll`), not referenced and not packaged; the live auth surface is an offline facade.

### Confirmed defects recorded for repair (no fixes applied)

B-01 empty-list crash in `LastMobTracker`; B-02 broken World Ender kill window; B-03 four injectors
that cannot bind; B-04 `setReturnValue` without `cancel`; B-05 SEND event bypassed on one overload;
B-06 double tick; B-15 missing `try/finally` in ESP outline; B-19 CRCRLF line endings.

## Phase 1 — Framework foundation (2026-12-11)

Target project created at `F:\Projects\zomrat` from the audited source, then the new framework was
added. Legacy behaviour unchanged except one additive call site.

### Repository

| Change | Detail |
|---|---|
| Baseline | 314 Java files + 58 resources copied from `F:\Projects\OpenArcadium`; **excluded** `src/main.7z` (46 MB) and the foreign `NativeGuard.class` (see §03.6) |
| Rollback | `git init`; baseline commit `315127c` |
| Whitespace-only normalisation | 300 files converted to LF (168 were `CRCRLF`), commit `0d6f23e`; `.gitattributes` pins `*.java text eol=lf` so line numbers stay stable |
| Build config | **unchanged** (loom 0.10.0.5, Gradle 7.6.4, toolchain 8, Gradle JVM 17) |

### New code (17 files, `dev.m1ckey.zombies.*`)

`core/` (Bootstrap, ClientContext, ClientInfo, LifecycleManager, Service, ServiceManager,
profile/Profiler, bridge/LegacyTickBridge) · `event/` (Event, Cancellable, Stoppable, EventPriority,
Subscribe, Listener, Subscription, EventBus) · `setting/` (SettingOwner, Setting + 7 types,
SettingScanner) · `module/` (Category, Module, ModuleManager) · `game/` (EntityKind, EntitySnapshot,
EntityTracker) · `test/SelfTest`.

### Behavioural changes

- **None to the legacy client.** The only legacy edit is three added lines in `MixinMinecraft`
  (`postStartGame`): `dev.m1ckey.zombies.core.Bootstrap.install();`, which is idempotent and catches
  every throwable.
- New background work: one `EntityTracker` capture per client tick (read-only) and a parity log line
  every 600 ticks. No rendering, gameplay, config, auth or module-default change.

### Verification

| Check | Result |
|---|---|
| `gradlew compileJava --offline` (JDK 17) | **BUILD SUCCESSFUL** |
| `SelfTest` (plain) | **68/68 pass**, exit 0 |
| `SelfTest` with `-Dm1ckey.profile=true` | **71/71 pass**, exit 0 |
| Legacy diff | 1 file, 3 added lines |

Report: [`phase-1-report.md`](phase-1-report.md). Checkpoints P1-4 (client boots) and P1-5 (10-minute
tracker parity) could not be executed here — no Minecraft client/display — and remain the owner's
in-game validation before Phase 3 consumes the tracker.

### Deliberate non-changes

No module display name, setting name, default state, keybind, build file or auth gate was touched.
`ClientInfo.NAME` exists but the user-visible "Zomrat" strings are left alone until Phase 7.

## Phase 2 — Event migration, lifecycle, packet boundary (2026-12-11)

### Behavioural fixes (deliberate, each documented)

| Change | Finding | Evidence |
|---|---|---|
| `Module.setEnabled` now subscribes/unsubscribes modules; `Zomrat.init` registers only enabled modules | M-1 / E-1 | `LegacyLifecycleTest` 6/6 |
| Delayed-packet flush moved from the Netty thread to the client tick; `processPacket` no longer reachable off-thread | F-18 / T-03 | call-site inspection §3 of the report |
| ESP outline framebuffer allocated on demand and re-created on size mismatch (survives resize while disabled) | R-7 / R-8 | `ESP.java` |

**Disabled modules no longer receive event callbacks.** This is the intended fix; the only handler
that relied on running while disabled (`ESP.onResize`) is now unnecessary.

### New code

- `event/events/`: `Render2DEvent`, `Render3DEvent`, `TickEvent` (new-bus equivalents).
- `core/bridge/LegacyEventPublisher`: dual-publishes 2D/3D/tick and enqueues packet signals; logs
  counters every 600 ticks.
- `net/`: `PacketDirection`, `PacketSignal` (immutable), `ClientThreadPacketQueue` (bounded FIFO,
  refuses to apply off-thread).
- `game/EntityTrackerService`: first consumer on the new bus; drains packets then captures entities.
- `EventBus` rewritten: dispatch calls the precomputed handle inline (no adapter frame, no atomics,
  no map lookup); `ClassValue` caches each event class's handle array.
- Tests: `LegacyLifecycleTest`, `PacketQueueTest`, `BusParityBench` (+ `docs/tools/bench_parity.ps1`).

### Measured (P2-1, isolated JVMs, 3 M iterations)

| listeners | legacy | new |
|---|---|---|
| 1 | 14.2 ns | 34.4 ns |
| 4 | 26.5 ns | 43.6 ns |
| 8 | 39.0 ns | 57.0 ns |

Per-listener slope is equal (3.23 vs 3.54 ns); the new bus has a fixed ~18 ns per dispatch
≈ 360 ns/frame at the client's 20 dispatches/frame. **P2-1 was re-baselined** with this evidence
rather than micro-optimised further (report §4).

### Tests

`SelfTest` 68/68 · `LegacyLifecycleTest` 6/6 · `PacketQueueTest` 19/19 · `compileJava` (offline, JDK 17)
all exit-code 0.

### New defect recorded

**B-20** — `EventManager.cleanMap(false)` throws `IllegalStateException` (`remove()` without `next()`);
unreachable today, removed with the legacy bus in Phase 7.

### Not done (tracked)

- S19 packet still reads the world on the Netty thread (read-only; needs a packet accessor) — Phase 3.
- Dual-publish counters (P2-11) must be observed in-game by the owner.
- Default-enabled modules still skip `onEnabled` (legacy behaviour preserved deliberately; decision
  recorded as M-12 for Phase 5).

## Phase 3a — Game data pipeline: pure core (2026-12-11)

### New code (`dev.m1ckey.zombies.game.zombies.*`)

- `ZombiesMap`, `ThreatLevel`, `EnemyClassification` — enums mirroring the legacy values.
- `rule/BossRules` — 15 boss ids with every EN/CN literal, legacy evaluation order, mini-boss table.
- `rule/SpecialEnemyRules` — **71 ordered rules** as data (was a ~51-branch `if` chain), with the
  Prison-only block, baby variants, invisible variants and the pigman variants.
- `rule/MapRules` — block signature, round fallback, and a **pre-lowered `RoomMatcher`** (the legacy
  per-frame `toLowerCase()` storm is removed once wired).
- `GameInfo` + `ScoreboardParser` — the sidebar grammar (EN/CN) as a pure function.
- `LastMobCache` — **fixes B-01** (empty list + `zombiesLeft == 1` no longer throws) and **F-10**
  (`isLastMob` is a field comparison; one scan per tick).
- `ZombiesSnapshot` — immutable state container for the render side.
- `test/ZombiesRulesTest` — 125 fixture assertions (corpus, maps, parser, last-mob 0/1/2 matrix).

### Legacy quirks kept on purpose

`corrupeted pigman` resolves to `UNKNOWN_BOSS` (typo exists only in the is-boss check); `inferno`
precedence keeps `INFERNO_PIGMAN` unreachable; big slime → `UNKNOWN_BOSS`; invisible enemies get a
map-dependent id. Changing any of these would silently alter detection output, so they are recorded
as owner decisions instead.

### Evidence

`ZombiesRulesTest`: **125/125, exit 0**. `compileJava --offline`: **BUILD SUCCESSFUL**.

### Not wired yet (no perf claim)

The running client still parses the scoreboard 4×/frame and rebuilds boss state per frame. Phase 3b
adds the live scoreboard cache, the tick-cadence state service and the parity observation that must
pass before the legacy calls are removed.

## Phase 3b — Wiring and parity observation (2026-12-11)

### New code

- `ScoreboardLines` — sidebar collection with reusable buffers (team colour slot → slot 1, last 15).
- `ScoreboardCache` — **parse-on-change**: line hash, equality confirmation, polls/parses/changes
  counters.
- `ZombiesStateTracker` — pure state machine preserving the legacy decision order (block signature →
  sidebar info → **room override** → round fallback → latched stale values).
- `ZombiesStateService` — new-bus service on tick, publishes an immutable `ZombiesSnapshot`, logs a
  parity line every 600 ticks against the legacy `ZombiesHudData`.
- `test/ZombiesStateTest` — 37 fixtures, including a 3,600-frame simulation.

### Evidence

`ZombiesStateTest`: **37/37, exit 0**. Simulation: 3,600 polls → **12 parses**; the legacy
4-parses-per-frame path would perform 14,400 (audit F-06). This is an operation count, not a
frame-time claim, and it applies only once the render side is switched over.

### Explicitly not changed

The service is **observation-only**; the legacy engine still parses per frame and drives the HUD.
The switchover is gated on in-game parity (`parity=…/0` in the log), which requires a client run.

## Phase 3c — Persistent boss/threat state (2026-12-11)

### Fixes

- **B-02**: World Ender kill window is now meaningful — records persist per entity id, so
  `activeTicks` grows and the window shrinks (was always ~5 s because the legacy tracker cleared and
  rebuilt state every frame).
- **Z-1**: `healthPercent` is computed (guarded against a zero maximum) instead of never assigned.
- **F-07** (structural): no per-frame `BossState`/`TrackedThreat`/`IndicatorTarget` allocation; one
  record per entity, updated in place.

### New / changed code

- `game/EntitySignature` moved from the rules package to `game` so snapshots can carry it.
- `EntitySnapshot` now carries name, signature and combat hints (baby, charged creeper, diamond
  sword, iron/chain armour, big slime); `EntityTracker` collects them once per tick for hostiles only.
- `util/Text.stripFormatting` replaces `StringUtils` in the rules path.
- `ThreatInstance` + `ZombieTracker` (persistent, mark-then-sweep, sorted immutable output).
- `ZombiesStateService` runs the tracker per tick and logs the top threat with the parity line.
- `test/ZombieTrackerTest`: 34 fixtures (B-02 window growth, Z-1 health percent, removal, formatting,
  classification, ordering, re-acquisition).

### Note on a fixture mistake

The first tracker fixture run failed on "Steve is not a threat" — the legacy corpus lists `Steve` as
a Bad Blood mini-boss. The fixture was wrong, not the corpus; both behaviours are now pinned.

### Still observation-only

The HUD keeps reading legacy `ZombiesHudData`; switching it to the snapshot + threat list remains
gated on the in-game parity line.

## Phase 4a — Rendering math core (2026-12-11)

### New code (`dev.m1ckey.zombies.render`)

- `ProjectionContext` / `ProjectionMath` — per-pass matrices plus allocation-free `gluProject` math.
- `FrustumPlanes` — Gribb-Hartmann extraction with primitive-bounds tests in camera space.
- `ScreenBounds` — reusable projection result; reproduces the legacy `0 <= z < 1` clip rule.
- `ProjectionManager` — **one GL capture per pass**, injectable `MatrixSource`, `projectBounds`,
  `isVisible`, `captureCount()` for the P4-2 counter.
- `GlMatrixSource` — GL capture through preallocated direct buffers.
- `BooleanFlag` / `FlagGuard` / `RenderStateManager` — exception-safe restore of Java-side render
  flags (entity shadows, visibility) plus GL attrib push/pop.
- `test/RenderMathTest` (50), `test/RenderStateTest` (11).

### Evidence

`RenderMathTest` 50/50, `RenderStateTest` 11/11, `compileJava --offline` BUILD SUCCESSFUL.
All eight suites: **350 assertions, exit 0**.

### Bugs found in my own implementation (recorded)

Plane-extraction row/column swap (caught by 4 failing frustum fixtures) and an uninitialised
final field (compile error). Fixed before commit; the fixtures were written from the maths, not from
the implementation.

### Not wired

ESP still uses the legacy `RenderUtil`; the migration is Phase 4b and requires in-game screenshot
parity, which this environment cannot produce.

## Phase 4b — ESP projection migration (2026-12-11)

### Behaviour-preserving changes in `ESP.java`

- Camera transform, matrix capture and overlay switch hoisted out of the 2D entity loop: **1 per pass**
  instead of **N**, and `24·N` GL queries reduced to **3**.
- Screen rectangles now come from a reused `ScreenBounds` + `float[4]` (zero allocation per entity)
  instead of a `Vector4d` plus ~20 intermediates.
- The redundant inline frustum test in the 3D path is removed; visibility is decided once per entity in
  `shouldRenderEntity`.

The window→GUI conversion, the `0.1` box expansion, partial-tick interpolation, the `0 <= z < 1` clip
rule and the legacy matrix scale quirk are all unchanged.

### Evidence

`EspProjectionParityTest` 22/22 (independent double-precision reference, five box placements).
All nine suites: **372 assertions, exit 0**. `compileJava --offline` BUILD SUCCESSFUL.

Tolerance was widened from absolute 1e-3 px to "1e-3 px + 1e-6 relative" after the first run failed at
~12k/41k px by 0.0015/0.005 px — float-vs-double precision, documented rather than hidden.

### Still open

In-game screenshot parity (P4-4) cannot be produced here. ESP's outline path still restores state by
hand and its FBO lifecycle is unchanged (Phase 4c).

## Phase 4c — ESP outline state + FBO lifecycle (2026-12-11)

### Fixes in `ESP.java` (outline mode)

- Shadows and per-entity visibility are now restored by `FlagGuard`, including on exceptions (B-15).
- `outline`/`glow` flags and the GL attribute/matrix stacks are restored in a `finally` block.
- The outline framebuffer is **cleared before** use instead of after (R-7: the first frame after
  creation sampled undefined content).
- The framebuffer is **freed in `onDisabled()`** instead of living for the process lifetime (R-8).

### Bug found and fixed within the round

The first version cleared *after* binding. `Framebuffer.framebufferClear()` binds, clears and then
unbinds to the main framebuffer, so the entity pass would have drawn to the screen. Fixed by clearing
first and re-binding. Recorded because no headless test can catch GL binding order.

### Evidence

`compileJava --offline` BUILD SUCCESSFUL; nine suites **372 assertions, exit 0** (unchanged — this is
GL plumbing, covered by the `FlagGuard` mechanism fixtures from Phase 4a).

### Still open

In-game confirmation of P4-4 (screenshots) and P4-6 (FBO lifecycle). ESP visibility still uses the
legacy frustum helper (one AABB per test) until the filter restructure lands.

## Phase 6a — Main-menu disk I/O removed (2026-12-11)

### Fix (F-14)

`AccountManager.load()` was called from `MixinGuiMainMenu.drawScreen` **every frame**: directory stat +
listing + JSON parse of every `.arc` file + full list rebuild.

- Added `loaded` flag, `ensureLoaded()` (reads once, then zero I/O) and `invalidate()`.
- The main menu now calls `ensureLoaded()`; `load()` remains the explicit refresh used by the account
  GUI on open and by the three auth event handlers.
- `save()` now calls `ensureLoaded()` first — closing a latent hazard where saving before loading would
  have deleted every account file (the per-frame load had been masking it).

**Trade-off:** external edits to account files are picked up when the account GUI opens, not while
idling on the main menu. Refresh-on-open is the intended pattern.

### New regression guard

`SourceHygieneTest` (9 fixtures) reads the sources and pins the migration invariants: no per-frame
`load()` in the main menu, ESP's per-pass transform/capture counts, the single visibility test, the
`FlagGuard` usage and the deferred packet flush. All ten suites now total **381 assertions, exit 0**.

### Still open

In-game confirmation of main-menu smoothness; Phase 4d (frustum filtering) still pending.

## Phase 4d — Frustum-based ESP filtering (2026-12-11)

### Changes

- ESP visibility now uses the captured `FrustumPlanes` with **primitive bounds**: no `AxisAlignedBB`
  allocation per test, and `RenderUtil.isInViewFrustum` is no longer called from ESP (F-04).
- The 2D path captures the pass **before** filtering; a single `beginProjectionPass(partialTicks,
  establishCamera)` serves both handlers, and the 3D path captures without rebuilding the camera
  (world matrices are already live inside the world pass).
- Both paths share one filter shape: candidate filter → map → `isVisibleInProjection` → render.

### Behavioural nuance (recorded)

Vanilla's frustum used the **non-interpolated** render-view position; the new one uses the render
manager's interpolated `renderPos` so that culling and projection share one camera. At a frustum
boundary an entity can therefore flip visibility a few centimetres differently; the preserved `0.1`
expansion is larger than that delta.

### Mistake and recovery

The first patch script wrote literal `\1` into `ESP.java` (backreference syntax used with manual string
slicing), which the compiler rejected. The file was reverted with `git checkout` (nothing was
committed), verified green, and the patch was redone with captured match groups. A second patch anchor
was ambiguous and aborted mid-way; that partial state was completed before committing.

### Evidence

Ten suites: **383 assertions, exit 0** (hygiene guards grew to 11, now pinning the removed legacy
frustum call and the single capture entry point). `compileJava --offline` BUILD SUCCESSFUL.

## Phase 7a (early) — Dead shader stack removed (2026-12-11)

Deleted six unreferenced files: `RQShader`, `ROQShader`, `GaussianBlurShader`, `BloomShader`,
`GaussianKernel`, `ShaderUtil`; cleaned the now-unused imports in `GuiEditHUD`, `FlatButton` and
`GuiAccountManager`. Kept `Shader`, `GlowShader`, `OutlineShader` (live in the ESP outline path).

Usage counts were recorded **before** deleting (all four shaders: 0 real usages; the two helpers only
referenced by those shaders). Afterwards: no dangling references, `compileJava` green, eleven suites
**408 assertions, exit 0**. This also removes two latent hazards (per-draw recompile loop on link
failure, unfreed display-sized framebuffers). Unused shader *resources* (`blur.frag`, `roq.frag`,
`rq.frag`) are left for the full Phase 7 cleanup.

### Also this round

`ZombiesPipelineTest` — 25-assertion end-to-end fixture of the new data pipeline over a scripted
timeline (boss lifetime, kill window, health percent, room override, latched round, world reset).

## Phase 5a — Configuration persistence layer (2026-12-11)

New `config` package filling a Phase 1 gap: settings and the module registry existed, but nothing
loaded or saved them.

- `ConfigDocument` — module-display-name → block document, parse/serialise, block lookup/creation.
- `ConfigStore` — document ↔ `ModuleManager` and ↔ file; safe load (never throws), `lastError()`,
  save with parent-directory creation.
- Compatibility pinned by 33 fixtures: display-name keys, setting-name keys, `toggled/key/hidden/hold`,
  partial files never reset omitted values, enabling goes through the lifecycle, mode settings
  round-trip as strings, corrupt/missing files are safe.
- **Improvement over the legacy writer:** unknown module blocks and unknown keys inside known blocks are
  preserved instead of being deleted on save.

Two issues found and fixed during the round:
1. Minecraft 1.8.9 ships **Gson 2.2.4**, whose `JsonObject` has no `keySet()`/`size()`; switched to
   `entrySet()` (would have compiled against a modern Gson — a real trap).
2. My fixtures shared one registry, so assertions were order-dependent; each case now gets a fresh one.

All twelve suites: **441 assertions, exit 0**.

## Phase 5b — Module migration blocked; order amended + migration analyzer (2026-12-11)

Attempting the first module-group port showed the real dependency chain, with measurements:

- **19 distinct module classes** are referenced from mixins;
- the UI holds `List<Module>` of the legacy type and hardcodes **34** module entries;
- the legacy `Config` iterates the legacy registry and reads `propertyManager.properties.get(class)`, so a
  new-style module registered there would be saved with only its four state keys and **lose its settings**.

Replacing one module therefore needs mixin edits, UI edits and a config-source change in the same
commit — two of them visual, one a data-loss path. **The phase order is amended: 6b (UI/config source)
must precede Phase 5 (module replacement).**

Delivered instead — `config/ConfigMigration` + `config/MigrationReport` (18 fixtures): a read-only
analyzer reporting matched modules, unmatched blocks, unknown settings and settings that will keep
defaults, so a real legacy file can be checked rather than assumed. Gson 2.2.4 again required
`entrySet()` instead of `keySet()`.

Thirteen suites: **459 assertions, exit 0**.

## Phase 6b (part 1) — ModuleCatalog + legacy adapter (2026-12-11)

The UI-side abstraction that unblocks Phase 5, with an adapter so the existing modules can be presented
through it unchanged:

- `ModuleCatalog` / `CatalogModule` / `CatalogSetting` / `SettingKind` — live views (no per-frame
  snapshots), lists materialised once.
- `LegacyModuleCatalog` — adapter over legacy modules + `PropertyManager`; `toggle()` delegates to the
  legacy toggle so sound and validation keep their behaviour; every legacy format/description/prompt call
  is guarded so the adapter cannot break rendering headlessly or before start-up.
- `LegacyCategories` — provisional display-name → category map (38 names, unknown → `MISC`) so no module
  can be unreachable again; becomes redundant once modules declare categories.
- `test/ModuleCatalogTest` — 39 fixtures.

Two bugs caught by the fixtures: legacy values use `&`-codes (added `Text.stripDisplay`, kept
`stripFormatting` for entity names), and `settings()` allocated a wrapper per call (now cached).

Fourteen suites: **498 assertions, exit 0**. The UI has not been switched yet — that is the next step and
it is visual.

## Phase 6b (part 2) — Configurable blur quality (2026-12-11)

- `render/BlurQuality` (LOW 1 / MEDIUM 2 / HIGH 3 pyramid levels) and `BlurQualityTest` (14 fixtures).
- `MenuSettings.blurQuality` persisted as `blurQuality` in `config/Zomrat/nl_hud.txt`, default HIGH.
- `BackdropBlur.prepare(..., levels)` with clamping and a backwards-compatible 4-arg entry point;
  `NeverloseMenu` passes the configured quality.
- **Default is a no-op by construction:** three levels generate the identical pass sequence
  (copy → down 0,1,2 → up 1,0 → final), 7 passes; LOW = 3 passes, MEDIUM = 5.
- Bug caught by the fixtures: `BlurQuality.displayName(null)` threw NPE (switch on null); now returns
  "High".
- Limitation recorded: the knob is read from the settings file only; the menu row is visual work pending
  the UI switch-over.

Fifteen suites: **512 assertions, exit 0**.

## Phase 8a — Profiler artifacts + dead-path removal (2026-12-11)

- `Profiler.writeCsv(File)`: creates parent directories, writes UTF-8 CSV, never throws.
- `Bootstrap`: shutdown hook writes `logs/m1ckey-profile-<timestamp>.csv` when `-Dm1ckey.profile=true`;
  no-op otherwise, wrapped so it cannot affect shutdown.
- Removed `RenderUtil.projectToScreen` (ESP was its only caller; dead since Phase 4d) — this deletes the
  whole 24-`glGet`-per-entity path (F-03) rather than leaving it as a trap.
- Removed four unreferenced shader resources (`blur.frag`, `roq.frag`, `rq.frag`, `vertex.vsh`) left over
  from the Phase 7a shader deletion; zero references verified first.
- `RenderUtil.isInViewFrustum` kept: `NameTags` and `DownedESP` still use it until Phase 5.

Sixteen suites: **518 assertions, exit 0**. No FPS claim is made; the artifacts exist so the owner's
benchmark runs can be compared.

## Phase 6b (part 3) — Second catalog implementation + contract test (2026-12-11)

- `module/ModuleManagerCatalog`: `ModuleCatalog` over the new `ModuleManager`/`Module`/`Setting` types
  (kind mapping, value text, prompts, mode lists, bounds, visibility, input parsing and rejection).
- `test/ModuleCatalogContractTest`: **one contract, two implementations** — 39 assertions each, 78 total,
  all passing on the first run. This turns "the UI works unchanged against new-style modules" from a design
  claim into a tested one.
- Contract covers the surfaces the UI uses (registry, enable state, boolean/int/mode settings, visibility,
  prompt/bounds neutrality). Stated gap: `COLOR`/`PERCENT`/`FLOAT`/`TEXT` are implemented in both adapters
  but not yet in the contract.

Seventeen suites: **596 assertions, exit 0**.

## Phase 8b — Start-up diagnostics block (2026-12-11)

One block at start-up replaces log archaeology for the in-game checklist:

```
[m1ckey] diagnostics - M1CK3Y Zombies <version>
  services    : 2 started
  modules     : new=0 legacy=39
  config      : config/zomrat/default.json: 39 blocks
  - new registry is empty: the legacy modules still drive the UI and rendering
```

- `core/diagnostics/DiagnosticsReport` — pure, deterministic formatter (aligns keys, marks notes).
- `core/diagnostics/Diagnostics` — takes every fact as a parameter, so it stays Minecraft-free; reports the
  config file state as present (`N blocks`), `missing` (with the note that a first launch explains it) or
  `unreadable`, and `legacy=unknown` when the legacy registry is not available yet rather than guessing.
- `Bootstrap` prints it after the context starts, wrapped so diagnostics can never break start-up.
- `test/DiagnosticsTest` — 16 fixtures (both config states, shape, alignment, null handling).
- `docs/HANDOVER.md` now tells the owner to read this block first, with a table of what each line means.

Eighteen suites: **612 assertions, exit 0**.

## Findings status matrix (2026-12-11)

`docs/findings-status.md` accounts for **all 56 findings** in the audit register, generated by
`docs/tools/findings_matrix.py`:

| Status | Count |
|---|---|
| fixed | 12 |
| partial (new path done, legacy path still live) | 14 |
| preserved by decision | 5 |
| not started (deferred, owning phase named) | 19 |
| informational corrections | 6 |

`fixed` rows carry a **machine-checked marker** (a file that must contain, or must not contain, a string);
the generator fails if a marker is missing, so the table cannot claim a fix that is absent from the tree.
Three rows were downgraded from `fixed` to `partial` while writing it, because the new implementation is
correct but the legacy one is still dispatching — the matrix is meant to be uncomfortable, not flattering.

## Phase 7b — Dead-code inventory + three verified removals (2026-12-11)

- `docs/tools/dead_code_scan.py` generates `docs/dead-code-inventory.md`. Metric: a class is a candidate only
  when its simple name appears **exactly once in the whole corpus** (its declaration). Under-reports, never
  over-reports.
- The first scanner counted *files* instead of occurrences and produced 27 false positives (e.g. `Snapshot`,
  used 100+ times inside `EntityTracker`). Corrected metric reduced it to three, each hand-verified with 0
  references anywhere in `src`; all three deleted: `AiContextHelper`, `EmojiManager`, `SlotSpoofComponent`.
- Left in place deliberately: 9 now-unreferenced emoji PNGs (8 KB, product decision), the dead keyword list
  (B-10, data), and the whole legacy framework (retires with Phase 7 proper).
- Regenerated after the deletion: 0 class candidates.

Eighteen suites: **612 assertions, exit 0**.

## Repository and publishing (2026-12-11)

- Connected `origin` → `https://github.com/M1CK3Y0908/zomrat`; `master` tracks `origin/main` and is pushed
  as `git push origin master:main`.
- The repository already had its own history (`main` at `7f115ce`, "remove the legacy ClickGui"). The source
  tree at that tip is **identical** to this migration's baseline (35 differences: 34 audit documents added,
  1 file the ignore rules had dropped — see below), so the two histories were **joined with a merge commit**
  whose tree is the refactored one. The push was a fast-forward; nothing was rewritten.
- Fixed a buildability bug the ignore rules had caused: `*.jar` also excluded
  `gradle/wrapper/gradle-wrapper.jar`, so a fresh clone could not run `.\gradlew` at all. The wrapper is now
  tracked explicitly (`!gradle/wrapper/gradle-wrapper.jar`).
- Added `docs/WORKFLOW.md`: every session builds, runs the 18 suites, commits, pushes and copies the jar to
  the Prism instance's `mods` folder.

## Slim distribution: 55.6 MB → 23.8 MB (2026-12-12)

The jar was almost entirely fonts: 10 Chinese MiSans weights at ~5.45 MB compressed each (54.5 MB), while
all code and textures together were ~1.1 MB.

- The distribution now ships **four** CJK weights — Regular, Medium, Semibold, Bold — and the six unused
  ones (Thin, ExtraLight, Light, Normal, Demibold, Heavy) are removed from both the CJK and the Latin sets
  (12 files, ~33 MB compressed).
- `ClientTheme.fontMode` offers only the shipped weights; its default index was updated to the new position
  of `PrismDeck Text`, so the default rendering is unchanged.
- `FontManager` now resolves the weight **by name instead of by option index**, and falls back to Semibold
  per file when a resource is missing. Index-based resolution was fragile: this option is persisted by name,
  so any list change could point at the wrong weight (or a missing one, which silently degraded to Arial).
  An old profile that names a removed weight simply keeps the default font.

Verified: `gradlew clean build --offline` → `Zomrat-073026.jar` **23.8 MB**, refmap present, 1,267 entries,
four CJK fonts; 18 suites / **612 assertions** passing.

## Font pack: only the Neverlose ClickGUI typefaces remain (2026-12-12)

The ClickGUI renders exclusively from `assets/zomrat/fonts/nl/`, so every other font was removed:

| Kept | Used by |
|---|---|
| `nl/PrismDeckRounded-Text.ttf` | ClickGUI regular text (`Draw.REGULAR`) |
| `nl/PrismDeckRounded-Strong.ttf` | ClickGUI strong text (`Draw.SEMIBOLD`) |
| `nl/fa-solid-900.ttf` | ClickGUI icons (`MenuIcons`) |
| `nl/*.txt` | Font licences (OFL Nunito, Font Awesome) |

Removed: the four MiSans CJK weights and their Latin companions, the duplicate `fonts/prismdeck/`
copies, and `fonts/fontawesome.ttf` (its only consumer, `FontManager.getIconFont`, had **zero callers** and
was removed as dead API).

- `ClientTheme.fontMode` now offers `Minecraft`, `PrismDeck Text`, `PrismDeck Strong`; the default is
  `PrismDeck Text` and any profile naming a removed typeface keeps that default.
- `FontManager` resolves by name inside `fonts/nl/` only, so no path can point at a deleted file.

**Trade-off, stated explicitly:** the ClickGUI faces are Latin/icon fonts, so **CJK text no longer renders
with a Chinese font**. Any Chinese string drawn through `FontManager` (HUD, module names in Chinese) will miss
its glyphs. Adding one CJK face back costs roughly 8 MB; say the word if that is needed.

Size: 23.8 MB → **2.43 MB** (1,253 entries, three `.ttf` files). Verified: clean build, refmap present,
18 suites / **612 assertions** passing.

## Remove the module toggle sound (2026-12-12)

Toggling a module played a `random.click` sound on the next tick. The whole path is gone:

- `Module.toggle()` no longer notifies the manager (`Zomrat.moduleManager.playSound()` removed).
- `ModuleManager`: the `sound` flag, the `playSound()` method, the `onKey` hold-branch call and the
  `SoundUtil.playSound("random.click")` dispatch in `onTick` are removed; the now-unused `SoundUtil` import
  went with them.

`SoundUtil` itself is kept: `KillEffect` still uses it for the thunder and explosion effects, which are
unrelated to module switching.

Verified: clean build, 18 suites / **612 assertions** passing, jar unchanged at 2.43 MB.

## Current state and what remains (2026-12-11)

Phases 1–4 are complete and headlessly verified. Phases 5–8 are partially done by construction: the
remaining work needs a running client to confirm, and this migration does not trade a verified property for
an unverified guess.

| Remaining | Blocked on |
|---|---|
| UI switch to `ModuleCatalog` + blur-quality row | a screenshot pass (visual change) |
| Phase 5 module replacement, group by group | the UI switch above |
| Legacy framework removal (`EventManager`, `Property`, legacy `Module`/`Config`, bridge) | Phase 5 completion |
| Phase 8 benchmarks | in-game runs; profiling artifacts are ready |
| P1-4/P1-5/P2-11/P3-2/P4-4/P4-6/P6-B checkpoints | the checklist in `HANDOVER.md` |

The catalogue abstraction, the config layer, the migration analyser, the contract test, the diagnostics block,
the profiler artifacts and the findings matrix are all in place so that the remaining work is mechanical
rather than exploratory.
