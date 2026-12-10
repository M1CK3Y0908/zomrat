"""Regenerate 13-findings.csv with a guaranteed 12-column structure."""
import csv

HDR = ["id", "severity", "kind", "subsystem", "file", "location", "summary", "evidence",
       "expected_benefit", "risk", "recommendation", "verification"]

R = []


def add(id_, sev, kind, sub, file, loc, summary, ev, benefit, risk, rec, verify):
    R.append([id_, sev, kind, sub, file, loc, summary, ev, benefit, risk, rec, verify])


# ---------------- confirmed performance ----------------
add("F-01", "S2", "perf", "zombies/render", "ESP.java", "101, 184",
    "Entity list streamed twice per frame (Render2D + Render3D); frustum test duplicated per entity",
    "ESP.java:101-104 and :184-187; frustum test at :63 and again at :188",
    "Removes 1 full scan/frame and 1 test/entity; enables shared classification",
    "Low: identical output if the same predicate is reused",
    "Both handlers consume EntityTracker; drop the second frustum test",
    "Scan counter per frame: 2 -> 1")
add("F-02", "S2", "perf", "render", "ESP.java", "149-152",
    "callSetupCameraTransform + setupOverlayRendering run inside the per-entity 2D loop",
    "ESP.java:150 and :152 inside the for-loop at :149",
    "Eliminates a full camera/projection rebuild per entity per frame",
    "Low: matrices identical when hoisted once per pass",
    "Capture matrices once per pass in ProjectionManager",
    "Camera-setup counter per frame: 2N -> 1")
add("F-03", "S2", "perf", "render", "RenderUtil.java", "466-492",
    "projectToScreen performs 24 GL state queries and 11-20 allocations per entity",
    "3 queries x 8 corners; 2 AABB + Vector3d[8] + 8-16 Vector3d + Vector4d",
    "24N -> 0 GL queries and 0 allocations per entity",
    "Medium: clipping and rounding must stay bit-identical",
    "Capture matrices once per pass; project with primitives and scratch arrays",
    "GL query counter 24N -> 0; screenshot parity")
add("F-04", "S2", "perf", "render", "RenderUtil.java", "494-497",
    "isInViewFrustum allocates an expanded AABB per call; ESP calls it twice per entity per frame",
    "AxisAlignedBB.expand at :496; callers ESP:63,188, DownedESP:30, NameTags:228",
    "Removes one AABB and the duplicate plane test per entity",
    "Low: same plane math",
    "ProjectionManager exposes isVisible(min/max) and caches per entity per pass",
    "Frustum counter per entity: 2 -> 1")
add("F-05", "S2", "arch", "zombies", "ZombiesDetectionEngine.java", "37-46",
    "Full game-state analysis (map, boss, chest, hazards) runs in the Render3D callback",
    "onRender3D calls four detectors every frame",
    "Analysis moves to tick cadence; render reads immutable snapshots",
    "Medium: state freshness changes; keep <=1 tick latency",
    "Rebuild scheduling per spec 03-D (tick/packet/render split)",
    "Profiler zombies.* shows zero render work; detectors counted per tick")
add("F-06", "S2", "perf", "zombies/HUD", "ZombiesInfoHelper.java", "37 (callers)",
    "Scoreboard parsed 4x per frame (engine + three HUD layout passes)",
    "MapAndRoundDetector:35; HUD:1605,1755,1779",
    "4 -> 0 parses per frame; HUD reads a cache",
    "Medium: HUD must refresh on change only",
    "ScoreboardCache with parse-on-change at tick cadence",
    "parse() counter per frame: 4 -> 0")
add("F-07", "S2", "perf", "zombies", "BossAndThreatTracker.java", "28-172",
    "Per-frame clear+rebuild; per entity 2-3 toLowerCase, stripControlCodes, 1-2 Matcher, float[2], angle math",
    "clear at :29-31; per-entity work :55-67; allocations :71-104; parseHealth :174-194",
    "Cached classification and persistent state; near-zero steady-state allocation",
    "Medium: boss taxonomy must not change",
    "BossTracker keyed by entityId with cached name classification",
    "Created-per-frame counters (BossState/Threat/Indicator) -> 0")
add("F-08", "S2", "perf", "zombies", "MapAndRoundDetector.java", "78-90",
    "Room matching streams aliases and lowercases inside the predicate (~105 aliases)",
    "24+28+11+42 room aliases lowercased per frame",
    "Eliminates ~105 String allocations per frame",
    "Low: semantics preserved with pre-lowered tables",
    "Pre-lower alias tables once; match only on change",
    "Allocation counter in map detection")
add("F-09", "S2", "perf", "zombies", "LuckyChestDetector.java", "112-135, 157-165",
    "Per-frame ArmorStand scan; findPresetCoord lowercases 26 keys per call",
    "scan loop at :112; lowercase lookups at :160-161",
    "Armor-stand view from EntityTracker; pre-lowered coord keys",
    "Low: same detection rules",
    "LuckyChestTracker consumes EntityTracker armor stands",
    "Entity scan counter: 1/frame -> 0")
add("F-10", "S1", "perf+bug", "zombies", "LastMobTracker.java", "24-51",
    "getLastLivingMob rescanned inside isLastMob; Rage calls it per candidate (O(k*n))",
    ":49 calls getLastLivingMob; Rage:467-468 removeIf",
    "(1+k) scans/tick -> 1; also fixes crash path B-01",
    "Low: same predicate",
    "Cache last mob once per update cycle; isLastMob by entityId",
    "Scan counter per tick 1+k -> 1; unit tests 0/1/2 hostiles")
add("F-11", "S2", "perf", "util", "TeamUtil.java", "26-38",
    "getLoadedEntitiesSorted sorts the world; UUID.toString per comparison",
    "stream().sorted at :27-36",
    "Removes O(n log n) with per-comparison String allocation from the render path",
    "Low: ordering preserved with a stable comparator",
    "EntityTracker provides a sorted view or comparator on entityId",
    "Profiler section; allocation counter")
add("F-12", "S2", "perf", "util", "TeamUtil.java", "44-46",
    "stripName compiles two Patterns per call via String.replaceAll",
    "two replaceAll calls per entity per frame",
    "Two Pattern compiles -> 0",
    "Low: identical output",
    "Static precompiled Patterns or manual strip",
    "Pattern compile counter")
add("F-13", "S2", "perf", "ui", "BackdropBlur.java", "73-115",
    "Each glass surface clears the full-resolution MASK and pushes GL attrib",
    "glClear at :85; State + glPushAttrib per surface at :76,196",
    "One full-screen clear per frame instead of one per surface",
    "Medium: visual identity must remain identical",
    "Scissor the clear or accumulate masks; reuse a single State",
    "Draw/clear counter while the menu is open")
add("F-14", "S2", "perf", "ui/accounts", "MixinGuiMainMenu.java", "79-90",
    "Disk I/O (AccountManager.load) on every main-menu frame",
    "drawScreen RETURN injection calls AccountManager.load()",
    "Removes a main-menu stutter source",
    "Low: refresh on screen open instead",
    "Cache with a dirty flag; load on screen init",
    "File-read counter per frame: 1 -> 0")
add("F-15", "S3", "arch", "event", "EventManager.java", "162-173, 213-245",
    "Method.invoke per listener, COW list iteration, O(n^2) registration re-sort",
    "sortListValue rebuilds the list per registration; invoke at :241",
    "Cleaner bus without regression (measured: MethodHandle is slower)",
    "Low: parity test required",
    "EventBus with array snapshots and a typed fast path (not MethodHandle)",
    "P2-1 microbenchmark + P2-2 parity")
add("F-16", "S3", "arch", "modules", "Zomrat.java", "217-251",
    "All 39 modules registered regardless of enabled state; setEnabled never touches the bus",
    ":249 register(module); Module.java:54-63",
    "Disabled modules stop doing work (several scan the world)",
    "Medium: lifecycle ordering during config load",
    "Subscription handle in setEnabled; load state before subscribing",
    "P2-3 lifecycle test")
add("F-17", "S2", "perf", "mixin", "MixinEntityRenderer.java", "177-203",
    "Empty handler captures 13 locals per frame (21 injection sites in this mixin)",
    "LocalCapture.CAPTURE_FAILSOFT with an empty body",
    "Per-frame overhead removed",
    "Low: dead code",
    "Delete after confirming nothing depends on it",
    "Injection inventory review")
add("F-18", "S1", "thread", "network", "DelayManager.java", "47, 67",
    "Vanilla packet processing (S01 join / S07 respawn) executed on the Netty thread",
    "setDelayState -> packet.processPacket reached from MixinNetworkManager:31",
    "Correctness fix; removes off-thread world mutation",
    "Medium: delay semantics must be preserved",
    "Queue replay to the client thread",
    "P3-7 replay test")
add("F-19", "S2", "perf", "font", "FontManager.java", "75-99",
    "getFont returns a new String[2] per call; called per outlined string",
    "RenderUtil:82 calls getFont(18) per string",
    "Zero allocation per text draw",
    "Low",
    "Cache the path array or return two fields",
    "Allocation counter")

# ---------------- confirmed bugs ----------------
add("B-01", "S1", "bug", "zombies", "LastMobTracker.java", "40",
    "Empty hostile list with zombiesLeft==1 throws IndexOutOfBoundsException",
    "condition `size()==1 || (zombiesLeft==1 && size()<=2)` then get(0)",
    "Crash path removed",
    "Low: boundary fix only",
    "Return null when the list is empty",
    "Unit test: 0 hostiles with zombiesLeft=1")
add("B-02", "S1", "bug", "zombies", "BossState.java", "41-48",
    "World Ender kill window always reports ~5s because activeTicks resets every frame",
    "clear() in BossAndThreatTracker:29; activeTicks incremented in TickEvent",
    "Feature becomes correct",
    "Low: requires persistent state",
    "Persistent boss registry keyed by id",
    "activeTicks monotonic across frames (P3-4)")
add("B-03", "S1", "bug", "mixin", "MixinEntity.java; MixinMinecraft.java; MixinPlayerControllerMP.java; MixinVisGraph.java",
    ":149, :281, :103, :27",
    "Four injector handlers omit the target's parameters, so the injection cannot bind",
    "handler signatures compared with refmap descriptors",
    "Dead features are either fixed or explicitly removed",
    "Medium: fixing may enable previously dead behaviour",
    "Fix signatures or delete the handlers; confirm from a game log",
    "Game log shows successful injection; feature check")
add("B-04", "S1", "bug", "mixin", "MixinItemStack.java (+12 reported)", ":25",
    "setReturnValue called without cancel(), so the return value is ignored",
    "cancellable=true but no cancel() call (spot-verified)",
    "Dead features identified and either fixed or removed",
    "Low per handler",
    "Audit each handler; add cancel() or delete",
    "Per-handler feature test")
add("B-05", "S2", "bug", "network", "MixinNetworkManager.java", "76-98",
    "sendPacket overload dispatches no PacketEvent(SEND), so 10 SEND listeners are bypassed",
    "sendPacket2 body contains no EventManager.call",
    "Consistent packet visibility",
    "Low: restore the dispatch",
    "Dispatch the event or document the omission deliberately",
    "Packet counter parity")
add("B-06", "S2", "bug", "zombies", "ZombiesDetectionEngine.java", "74-86",
    "onTick has no EventType filter while TickEvent fires twice per tick",
    "TickEvent PRE+POST from MixinMinecraft:80,90",
    "Timers advance at the intended rate",
    "Low: guard on PRE",
    "Filter EventType.PRE",
    "Timing test")
add("B-07", "S3", "bug", "zombies", "BossState.java", "23",
    "healthPercent, spawnRound, spawnTick and the evidence lists are never written",
    "grep: declarations only",
    "Correct HUD/AI summary values",
    "Low",
    "Populate them in the persistent tracker",
    "Fixture test")
add("B-08", "S3", "bug", "zombies", "IndicatorTarget.java", "65-127",
    "Two weights are unreachable and one classification branch is unreachable",
    "INFERNO before INFERNO_PIGMAN; WOLF before WEREWOLF; isBossEntity catches inferno first",
    "Correct prioritisation",
    "Low",
    "Document or reorder deliberately",
    "compareTo fixture")
add("B-09", "S3", "bug", "zombies", "LuckyChestDetector.java", "167-182",
    "findNearestRoom ignores its map parameter",
    "parameter is never read",
    "Avoids cross-map room assignment",
    "Low",
    "Scope the table by map",
    "Unit test with foreign coordinates")
add("B-10", "S3", "dead", "zombies", "LanguageUtils.java", "16-23",
    "25-language keyword list is never used",
    "grep: definition only",
    "Decide: wire into the parser or delete",
    "Low",
    "Use it or remove it with a changelog entry",
    "Grep / feature check")
add("B-11", "undetermined", "arch", "mixin", "MixinEntityPlayerSP.java", "27",
    "Three-level mixin inheritance may double-dispatch events",
    "MixinEntityPlayerSP extends MixinEntityLivingBase extends MixinEntity",
    "Prevents double event dispatch",
    "High if confirmed",
    "Verify with a runtime event counter before changing anything",
    "Event counter per tick")
add("B-12", "S3", "dead", "mixin", "MixinGuiIngameForge.java", "33-50",
    "Two pass-through Redirects return the same value they replace",
    "renderExperience redirects",
    "Dead injection removed",
    "Low",
    "Delete",
    "Diff / injection inventory")
add("B-13", "S3", "security", "backend", "NativeGuard.class (binary)", "-",
    "Stray foreign class (arcadium/auth/NativeGuard) loads arcadium_guard.dll; not referenced, not packaged",
    "constant-pool strings; the jar entry is the remapped facade",
    "Supply-chain risk removed",
    "Low: nothing uses it",
    "Do not copy it into the new tree; record in the changelog",
    "Jar content check")
add("B-14", "S1", "security", "module", "Module.java", "66-69",
    "toggle() intentionally throws NPE when the validation token is 0",
    "Object o = null; o.toString();",
    "Crash path made explicit rather than accidental",
    "Product decision required",
    "Keep behind AuthService; do not silently remove",
    "Code review with the owner")
add("B-15", "S1", "bug", "render", "ESP.java", "107-141",
    "entityShadows, entity visibility, outline and glow are restored without try/finally",
    "lines 115-131",
    "No persistent visual corruption on exception",
    "Low",
    "Use try/finally via RenderStateManager",
    "P4-5 state-leak test")
add("B-16", "S2", "arch", "mixin", "MixinLayerCape.java; MixinRenderEntityItem.java", ":32, :40",
    "Two @Overwrite methods replace vanilla wholesale; one swallows all Throwables",
    "catch (Throwable ignored) at MixinLayerCape:48",
    "Compatibility and debuggability",
    "Medium: rendering must stay identical",
    "Convert to Inject/Redirect where possible",
    "Screenshot parity")
add("B-17", "S3", "dead", "mixin", "MixinEntityRenderer.java", "177-203",
    "Empty handler captures 13 locals per frame",
    "CAPTURE_FAILSOFT with an empty body",
    "Removes per-frame capture overhead",
    "Low",
    "Delete",
    "Injection inventory")
add("B-18", "S1", "bug", "mixin", "MixinGuiIngame.java; MixinRenderEntityItem.java; MixinRenderPlayer.java",
    ":17, :42, :49",
    "moduleManager dereferenced without the null guard used elsewhere",
    "startup ordering: moduleManager is created at Minecraft.startGame RETURN",
    "Removes a startup crash path",
    "Low",
    "Add the guard",
    "Startup smoke test")
add("B-19", "S3", "hygiene", "source tree", "168 files", "-",
    "CRCRLF line endings make tooling line numbers up to 2x inconsistent",
    "Rage.java: 965 editor lines vs 1,905 reported by byte-splitting tools",
    "Stable citations and diffs",
    "None",
    "Normalise endings as a whitespace-only commit before migration",
    "Line-count check")

# ---------------- thread safety ----------------
add("T-01", "S1", "thread", "zombies/network", "ZombiesDetectionEngine.java", "48-72",
    "Packet listeners mutate shared game state on the Netty thread",
    "ten PacketEvent listeners; no thread hop",
    "Data-race elimination",
    "Medium: ordering and cancellation must be preserved",
    "Immutable PacketSignal + FIFO drain on the client thread",
    "P2-8 thread assertion")
add("T-02", "S1", "thread", "zombies", "ZombiesHudData.java", "18-34",
    "Unsynchronized mutable lists shared between packet and render threads",
    "activeBosses/activeThreats/indicatorTargets/activePowerUps/luckyChest/mapSpecial",
    "Race-free snapshot publication",
    "Medium",
    "Publish an immutable snapshot per tick",
    "P3-6 concurrency test")
add("T-03", "S1", "thread", "network", "DelayManager.java", "67",
    "processPacket executed off the client thread",
    "called from shouldDelay on the Netty path",
    "Correctness",
    "Medium",
    "Move replay to the client thread",
    "P3-7")
add("T-04", "S3", "thread", "mixin", "MixinVisGraph.java", "22-54",
    "Chunk workers read module flags without synchronization",
    "reads Zomrat.moduleManager",
    "Documented benign staleness or removal",
    "Low",
    "Pass an immutable flag snapshot to workers",
    "Design review")
add("T-05", "S3", "thread", "event", "EventManager.java", "23",
    "Plain HashMap read from the Netty thread after startup publication",
    "no happens-before edge",
    "Safe publication",
    "Low",
    "Publish an immutable snapshot after registration",
    "Design review")

# ---------------- architecture / lifecycle ----------------
add("E-1", "S3", "arch", "event", "EventManager.java", "36-125",
    "No subscription lifecycle; unregister has zero call sites",
    "only register() is used",
    "Disabled modules stop receiving events",
    "Medium",
    "Subscription handles",
    "P2-3")
add("E-2", "S1", "security", "event", "Module.java", "66-69",
    "Auth gate lives inside toggle()",
    "validationToken check before every toggle",
    "Explicit licensing behaviour",
    "Product decision",
    "Move behind AuthService",
    "Review with owner")
add("E-4", "S3", "arch", "event", "EventManager.java", "102-125",
    "No duplicate-registration detection (MethodData has no equals)",
    "contains() uses identity",
    "Prevents double dispatch",
    "Low",
    "Key by (source, method) identity",
    "P2-4")
add("E-6", "S3", "arch", "event", "EventManager.java", "239-245",
    "Listener exceptions are swallowed and printed per failure",
    "printStackTrace in invoke()",
    "Visible failures",
    "Low",
    "Report once with context",
    "Design review")
add("M-1", "S1", "arch", "module", "Module.java", "54-63",
    "setEnabled does not manage event subscriptions",
    "no bus interaction in the setter",
    "Enabled-only callbacks",
    "Medium",
    "Subscription handle in setEnabled",
    "P2-3")
add("M-3", "S3", "arch", "config", "Config.java", "189-195",
    "Config.load reaches into HUD by type",
    "clampAllToSafetyZone call",
    "Decoupled config",
    "Low",
    "Move clamping to a post-load hook",
    "Code review")
add("M-7", "S2", "ux", "ui", "NeverloseMenu.java", "105, 133-167",
    "No Category type; pages are hardcoded lists; three modules appear in no page",
    "DownedESP, DroppedPowerUpESP, LastMobWarning absent from both lists",
    "All modules reachable in the GUI",
    "Low",
    "Add Category and query the registry",
    "UI smoke test")

# ---------------- corrections to the brief ----------------
add("C-01", "info", "correction", "build", "build.gradle.kts", "-",
    "Build is gg.essential.loom 0.10.0.5 + architectury-pack200, not ForgeGradle; the full Gradle config is present",
    "build.gradle.kts, settings.gradle.kts, gradle.properties, wrapper",
    "Section 14's checklist is answered, not blocked",
    "None",
    "Keep the build configuration untouched until Phase 7",
    "n/a")
add("C-02", "info", "correction", "mixin", "mixins.zomrat.json", "-",
    "No mixin list: FMLLoadingPlugin discovers mixins by classpath scan",
    "FMLLoadingPlugin.getMixins():77-121",
    "Prevents silent mixin loss on package rename",
    "None",
    "Do not move or rename the mixin package casually",
    "n/a")
add("C-03", "info", "correction", "ui", "-", "-",
    "No Category enum exists in the source",
    "case-sensitive search: one comment hit only",
    "Category must be introduced, not migrated",
    "None",
    "Add it in Phase 1",
    "n/a")
add("C-04", "info", "correction", "auth", "NativeGuard.java", "-",
    "Authentication is already an offline facade over a local WebClient",
    "NativeGuard.java:3-28; WebClient.java:17-48",
    "Preserve semantics behind AuthService",
    "None",
    "Preserve, do not bypass",
    "n/a")
add("C-05", "info", "correction", "render", "RenderUtil.java", "494-497",
    "Frustum.setPosition is three field writes; 1.8.9 has no updateFrustum",
    "bytecode of net.minecraft.client.renderer.culling.Frustum",
    "Optimise allocation and duplicate tests instead",
    "None",
    "n/a",
    "n/a")
add("C-06", "info", "correction", "module", "Config.java", "95, 109, 262",
    "Module state is persisted by module display name and setting name, not by class",
    "jsonObject.get(module.getName()); object.has(property.getName())",
    "Freeze names; add a golden-config test",
    "None",
    "n/a",
    "P5-1")

with open(r"F:\Projects\zomrat\docs\audit\13-findings.csv", "w", newline="", encoding="utf-8") as fh:
    w = csv.writer(fh, quoting=csv.QUOTE_MINIMAL)
    w.writerow(HDR)
    w.writerows(R)

bad = [r for r in R if len(r) != len(HDR)]
print("rows:", len(R), "malformed:", len(bad))
print("severity counts:", {s: sum(1 for r in R if r[1] == s) for s in sorted({r[1] for r in R})})
