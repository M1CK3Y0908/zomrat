# 00 — Executive summary (Phase 0)

Audit of the existing Zomrat client at `F:\Projects\OpenArcadium`, performed read-only.
No source file was modified. Every claim below is either verified against the file/bytecode
cited, or explicitly marked as a hypothesis requiring runtime evidence.

## 0.1 Verdict

The source is a **working, buildable Forge 1.8.9 client**: 314 Java files, 30,921 code lines,
62 packages, 39 modules, 39 mixins/accessors, 65 event-handler methods, 264 settings, and a 58 MB
remapped artifact (`build/libs/Zomrat-073026.jar`). It builds offline with the cached toolchain (§03).

It is also **structurally unhealthy in five specific ways**, all confirmed:

1. **Game-state analysis runs inside the render callback.** `ZombiesDetectionEngine.onRender3D`
   calls four detectors on every frame (`ZombiesDetectionEngine.java:37-46`), and the HUD calls
   `ZombiesInfoHelper.parse()` three more times per frame just to measure one panel
   (`HUD.java:1605`, `:1755`, `:1779`). Scoreboard text is therefore parsed **4× per frame**.
2. **Entity enumeration is duplicated per subsystem, per frame.** The engine scans the world twice
   per frame (`BossAndThreatTracker.java:39`, `LuckyChestDetector.java:112`); ESP scans it twice
   (`ESP.java:101`, `:184`); `BabyZombieWarning`, `DroppedPowerUpESP`, `NameTags`/`Radar` (via
   `TeamUtil`) each scan again. Default-on modules alone produce 4 full scans per frame.
3. **Projection is pathologically expensive.** `RenderUtil.projectToScreen` issues **24 OpenGL
   state queries per entity** (3 per corner × 8 corners) and allocates ~20 objects
   (`RenderUtil.java:474-489`). ESP's 2D path additionally calls
   `callSetupCameraTransform` + `setupOverlayRendering` **inside the per-entity loop**
   (`ESP.java:150-152`), not once per pass.
4. **The packet boundary is real and violated.** `PacketEvent` is dispatched synchronously on the
   Netty thread; 10 listeners mutate shared game state there, and `DelayManager` can invoke
   `packet.processPacket(...)` (vanilla join/respawn handling) off the client thread
   (`DelayManager.java:47,67`).
5. **Module subscription lifecycle does not exist.** All 39 modules are registered with the event
   bus at startup regardless of enabled state (`Zomrat.java:217-251`); `Module.setEnabled()` never
   touches the bus (`Module.java:54-63`). Every one of the 65 handlers is invoked on every event.

The brief's diagnosis is therefore **substantially correct** — but not entirely: three of its
premises are wrong, and there are two serious defects it does not mention. See §0.4 and §0.5.

## 0.2 The twelve findings that matter

Severity: **S1** = wrong behaviour or crash path, **S2** = measurable per-frame cost,
**S3** = architectural/lifecycle debt. "Est." = static estimate, not measured.

| ID | Sev | Finding | Evidence |
|---|---|---|---|
| F-05/F-06 | S2 | Full Zombies analysis + 4 scoreboard parses per frame, all on the render thread | `ZombiesDetectionEngine.java:37-46`; `HUD.java:1605,1755,1779` |
| F-03 | S2 | 24 GL queries + ~20 allocations **per entity** in `projectToScreen` | `RenderUtil.java:474-489` |
| F-02 | S2 | Camera/overlay transform re-run per entity in ESP 2D | `ESP.java:150-152` |
| F-01/F-04 | S2 | Duplicate entity scans and duplicate frustum tests in ESP | `ESP.java:63,101,184,188` |
| F-07 | S2 | Boss tracker rebuilds state every frame; per entity: 2–3 `toLowerCase`, `stripControlCodes`, `trim`, 1–2 `Matcher`, `float[2]` | `BossAndThreatTracker.java:58-67,174-194` |
| F-10/B-01 | S1+S2 | `isLastMob` re-scans the world **per candidate** (O(k·n) per tick); empty list + `zombiesLeft==1` throws `IndexOutOfBoundsException` | `LastMobTracker.java:24-51`; `Rage.java:467-468` |
| F-14 | S2 | **Disk I/O every main-menu frame** (`AccountManager.load()`) | `MixinGuiMainMenu.java:79,90` |
| F-18/T-03 | S1 | Vanilla packet handling executed on the Netty thread | `DelayManager.java:47,67` via `MixinNetworkManager.java:31` |
| T-01/T-02 | S1 | Cross-thread mutation of `ZombiesHudData` (unsynchronized `ArrayList`s, `luckyChest`, `mapSpecial`) | `ZombiesDetectionEngine.java:48-72` |
| F-15/F-16 | S3 | `Method.invoke` per listener; all modules permanently subscribed; O(n²) registration re-sort | `EventManager.java:162-173,213-245`; `Zomrat.java:249` |
| B-02 | S1 | World Ender 5 s kill window always reports ≈5 s because state is rebuilt per frame | `BossAndThreatTracker.java:29` + `BossState.java:41-48` |
| B-03 | S1 | 4 injector handlers have signatures that cannot match their targets → those injections cannot apply | `MixinEntity.java:149`, `MixinMinecraft.java:281`, `MixinPlayerControllerMP.java:103`, `MixinVisGraph.java:27` |

Full register with recommendations and verification method: [`13-findings.csv`](13-findings.csv).

## 0.3 What is genuinely good and must be preserved

Not everything is debt. These parts are sound and are treated as assets:

- **The detection rule corpus.** ~90 bilingual enemy rules, 6 maps, 105 room aliases,
  74 spawn-time rows, 26 lucky-chest coordinates, 7 threat tiers. This is the product's real
  value. It is preserved verbatim (see §08 for the complete tables).
- **`BackdropBlur`.** Programs compiled once, targets resized only on dimension change,
  `try/finally` state restore, graceful capability fallback (`BackdropBlur.java:35-70,133-150,187-222`).
  The menu's cost is not the pyramid; it is the per-panel full-resolution clear (§07).
- **`AngleUtil`, `ThreatLevel`, `ZombiesMap`, `LuckyChestDetector.extractRoomFromMessage`** —
  pure, testable, worth unit-testing as-is (§08.9).
- **The Neverlose-style UI identity** — 1,685-line `NeverloseMenu`, `Draw`, `FontAtlas`,
  theming, HUD editor. Explicitly preserved (spec §09).

## 0.4 Three premises in the brief that are wrong

Stated plainly because they change the plan:

1. **"The source does not include the complete Gradle root configuration."**
   It does. `build.gradle.kts`, `settings.gradle.kts`, `gradle.properties`, the wrapper and the
   Loom cache are all present and working. The build is **not ForgeGradle** — it is
   `gg.essential.loom 0.10.0.5` + `architectury-pack200 0.1.3` on Gradle 7.6.4 (Kotlin DSL).
   Section §14's audit checklist is therefore already answered, not blocked.
2. **"Mixin/Accessor classes are declared in the mixin config."**
   They are not. `mixins.zomrat.json` has **no `mixins` array at all**; `FMLLoadingPlugin`
   (an `IMixinConfigPlugin`) discovers every class in `zomrat.clientmain.mixin` by classpath scan
   (`FMLLoadingPlugin.java:77-121`). Moving that package silently changes which mixins exist, and
   a scan failure yields **zero mixins with no error**.
3. **"`isInViewFrustum()` repeatedly updates the camera frustum position"** — the cost is not
   there. `Frustum.setPosition` is three field writes (verified by bytecode, §07.3). The real cost
   is one `AxisAlignedBB` allocation per call and running the same test twice per entity.

## 0.5 Two findings the brief does not mention

- **F-02**: ESP's 2D loop calls `callSetupCameraTransform` and `setupOverlayRendering` **per
  entity** (`ESP.java:150,152`). That is a full camera-matrix rebuild per entity per frame — on
  the order of the projection cost itself, and it is why the 2D path degrades so sharply with
  entity count.
- **F-14**: the main menu performs **disk I/O every frame** (`AccountManager.load()` in
  `drawScreen` RETURN, `MixinGuiMainMenu.java:79-90`). This is a main-menu stutter source that no
  amount of in-game optimisation will fix.

## 0.6 Honest limits of this audit

- **No runtime measurement was performed.** This environment has the sources, the build and the
  libraries, but no running Minecraft client with a Zombies session, and the spec forbids
  unsupported performance claims. Therefore: **no FPS, frame-time or allocation-rate numbers are
  reported anywhere in these documents.** Every "cost" statement is a static count of operations
  derived from code, and is labelled as such.
- `11-performance-baseline.md` defines the instrumentation and the nine required benchmark
  scenarios so the baseline can be captured on a real client before any optimisation is merged.
  Phase 8 cannot be signed off without that data.
- Two questions need runtime evidence and are marked *undetermined*: the exact Mixin failure mode
  for the invalid injectors (log-vs-crash, B-03), and whether `MixinEntityPlayerSP`'s three-level
  mixin inheritance double-dispatches events (B-11).

## 0.7 What happens next

Phase 1 starts with the parts that carry **zero rendering risk and zero behaviour change**:
`ClientContext`/`ServiceManager`/`Bootstrap`, the new `EventBus`, and `EntityTracker` in
read-only mode that co-exists with the legacy path. The order is chosen so that every stage
compiles and can be reverted independently (spec §16). Details and checkpoints:
[`12-migration-roadmap.md`](12-migration-roadmap.md).
