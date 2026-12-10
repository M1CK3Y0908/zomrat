# Phase 1 — Framework foundation (report)

Date: 2026-12-11 · Project: `F:\Projects\zomrat` · Commit: see `git log` after this report.

## 1. What was done

The target project was created from the audited source and the framework foundation was added. The
legacy client is untouched except for **one additive call site**.

| Step | Result | Evidence |
|---|---|---|
| Copy audited source into `F:\Projects\zomrat` | 314 Java files, 58 resources | file counts |
| Exclude the foreign binary and the archive | `NativeGuard.class`, `src/main.7z` absent | path checks |
| `git init` + baseline commit | rollback point | `315127c` |
| Normalise line endings | 300 files (168 had `CRCRLF`), 0 remaining `\r` | `0d6f23e` |
| Pin Java sources to LF | `.gitattributes` (`*.java text eol=lf`) | diff |
| Offline build of the copied tree | `BUILD SUCCESSFUL`, refmap generated | §3 |
| Framework code (17 new files) | compiles | §3 |
| Self-tests | 68/68 pass; 71/71 with profiler enabled | §4 |

## 2. What was built

```
src/main/java/dev/m1ckey/zombies/
├── core/
│   ├── Bootstrap.java            single entry point, idempotent, exception-safe
│   ├── ClientContext.java        owns services, bus, modules, tracker; start/stop
│   ├── ClientInfo.java           name/id/version/mc version (display name unchanged)
│   ├── LifecycleManager.java     NEW -> INSTALLING -> READY -> STOPPED, forward-only
│   ├── Service.java              order()/init()/start()/stop() contract
│   ├── ServiceManager.java       ordered start, reverse stop, per-service failure isolation
│   ├── profile/Profiler.java     named sections, rolling percentiles, CSV, off by default
│   └── bridge/LegacyTickBridge.java  temporary: drives EntityTracker from the legacy tick
├── event/
│   ├── Event.java                marker (exact-class dispatch)
│   ├── Cancellable.java          isCancelled/setCancelled
│   ├── Stoppable.java            stop()/isStopped()
│   ├── EventPriority.java        values identical to the legacy Priority
│   ├── Subscribe.java            replaces @EventTarget 1:1, same default (MEDIUM)
│   ├── Listener.java             precomputed dispatch target
│   ├── Subscription.java         closeable handle (single or per-owner group)
│   └── EventBus.java             registration-time adapters, immutable snapshots
├── setting/
│   ├── SettingOwner.java         breaks the Property -> Module cycle (C1)
│   ├── Setting.java              frozen names + Bool/Int/Float/Percent/Mode/Color/Text
│   └── SettingScanner.java       one reflection pass per owner at startup
├── module/
│   ├── Category.java             NEW (the legacy client had no category type)
│   ├── Module.java               lifecycle-driven subscription, config compatible
│   └── ModuleManager.java        registry, stable-name lookup, categories, keybinds
├── game/
│   ├── EntityKind.java           coarse classification (documented as Phase-3 replaceable)
│   ├── EntitySnapshot.java       immutable per-tick entity view with interpolation endpoints
│   └── EntityTracker.java        once-per-tick capture, hostiles/armor-stand views, parity counters
└── test/SelfTest.java            dependency-free suite, non-zero exit on failure
```

### Design decisions and why (all traced to the audit)

1. **Reflective listener adapters, not `MethodHandle`.** The Phase 0 benchmark measured
   `Method.invoke` at 34–37 ns/dispatch and `MethodHandle.invoke` at 64–69 ns on the target
   Java 8 runtime. The bus adapts once at registration and dispatches through a plain
   `Listener[]` snapshot.
2. **Priority numbers preserved** (`HIGHEST=0 … LOWEST=4`, default `MEDIUM`) so migrating a handler
   cannot reorder it relative to others (checkpoint P2-2 will assert this).
3. **Exact-class dispatch preserved**, including the documented consequence that a superclass
   listener does not receive subclass events.
4. **Exceptions do not abort dispatch** (legacy behaviour), but they are now counted and throttled
   instead of printing a stack trace per failure forever.
5. **Setting names and module display names are frozen**: they are the on-disk config keys
   (`Config.java:95,109,262`). The test suite asserts known legacy names (`Animations`,
   `Rage Indicator`, `Rage Swap`, `Rage SilentAim`).
6. **Mode settings round-trip as strings and colours as `%06X`**, matching the legacy encodings, so
   existing configs load unchanged.
7. **Module → subscription lifecycle**: `setEnabled` subscribes/unsubscribes; a disabled module has
   zero listeners (tested). This is the fix for audit finding M-1/E-1.
8. **EntityTracker publishes immutable snapshots**; no consumer gets a live `Entity`, which is what
   removes the stale-reference and cross-thread hazards in later phases.
9. **Profiler is compiled in but disabled by default** (`static final boolean` + `-Dm1ckey.profile`),
   so the JIT removes the call sites and there is no per-frame logging.

## 3. Build verification

```powershell
$env:JAVA_HOME='C:\Program Files\Java\jdk-17'
cd F:\Projects\zomrat
.\gradlew.bat compileJava --offline --console=plain
# BUILD SUCCESSFUL in 8s  (refmap written to build/classes/java/main/mixins.zomrat.refmap.json)
```

The Gradle JVM is JDK 17; the toolchain still compiles to Java 8, exactly as audited (§03.2).

## 4. Test evidence

```
$ java -cp "build\classes\java\main;<gson.jar>" dev.m1ckey.zombies.test.SelfTest
  ... 68 assertions ...
  passed: 68, failed: 0        exit code 0

$ java "-Dm1ckey.profile=true" -cp "..." dev.m1ckey.zombies.test.SelfTest
  ok   profiler: sample count = 100
  ok   profiler: p50 <= p99
  ok   profiler: average positive
  ok   profiler: csv has header
  passed: 71, failed: 0        exit code 0
```

Coverage: priority ordering, duplicate rejection, `Stoppable` halting, cancellation visibility,
exact-class dispatch, exception isolation, group unsubscribe idempotency, all seven setting types
(serialise + parse + validation + frozen names), module enable/disable subscription counting,
module config round-trip, registry/duplicate/category/keybind/hold behaviour, profiler statistics.

## 5. Behaviour-preservation audit

`git diff --stat -- src/main/java/zomrat` → **one file, three added lines**:

```java
new zomrat.Zomrat();

// New framework (Phase 1): additive, exception-safe, does not alter legacy behaviour.
dev.m1ckey.zombies.core.Bootstrap.install();
```

Not changed: build files, `mixins.zomrat.json`, any module name or setting name, any default state,
the auth gate, any rendering or gameplay path.

## 6. Checkpoint status

| Checkpoint | Status |
|---|---|
| P1-1 offline compile of the full project | **pass** |
| P1-2 framework self-tests green, exit code 0 | **pass (68, and 71 profiled)** |
| P1-3 legacy tree unchanged except the additive bootstrap call | **pass (3 lines)** |
| P1-4 client boots and reaches the main menu | **not run** — no Minecraft client/display in this environment |
| P1-5 EntityTracker parity over ~10 minutes of play | **not run** — requires P1-4; the bridge logs `tracker parity: entities=N world=N parity=1.000` every 600 ticks, ready for that run |

P1-4/P1-5 must be executed by the owner (or on a machine with a display) before Phase 3 consumes the
tracker. Phase 2 does not depend on them: it dual-publishes events and ports handlers, which is
verified by the parity test P2-2 in-process.

## 7. Notes, deviations, known limits

- `LifecycleManager` is a class holding a `State` enum rather than a bare enum: the first draft used
  an enum with mutable state, which is wrong (each constant would own its own field) and was
  corrected before the first compile.
- `Setting.Float` is named to avoid clashing with `java.lang.Float`; the value type is
  `java.lang.Float`.
- 1.8.9 has **no `IMob` interface** (verified against the Forge merged jar). Hostile classification
  uses `EntityMob`, the slime family and the iron golem, and is explicitly marked as coarse; Phase 3
  replaces it with the Hypnosis rules layer.
- `LegacyTickBridge` imports `zomrat.*`. That dependency direction (new → legacy) is the only
  acceptable one during migration and the class is deleted in Phase 7.
- No Gradle task was added for the tests: the suite is plain `java`, so the build configuration stays
  untouched (spec §17.8/§14).

## 8. Next (Phase 2)

1. Dual-publish `Render2D`/`Render3D`/`Tick`/`Update`/`Packet` on both buses and port handlers in
   three groups (services → render modules → rest), with P2-2 order/cancellation parity.
2. Replace "register every module" with lifecycle subscriptions in the legacy `ModuleManager`
   (fixing M-1 for the existing 39 modules without renaming anything).
3. Implement the packet queue: synchronous cancel decisions on Netty, immutable signals, FIFO drain
   on the client thread (fixes F-18/T-01…T-03).
