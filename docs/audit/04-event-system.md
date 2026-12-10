# 04 — Event system audit

File: `zomrat/clientmisc/event/EventManager.java` (298 lines, DarkMagician6 EventAPI 0.7-beta).
Supporting types: `Event`, `EventStoppable`, `Cancellable`, `Typed`, `EventCancellable`,
`EventTyped`, `EventTarget`, `Priority`, `EventType`, and 24 event classes under `event/impl/`.

## 4.1 What it actually does

| Stage | Implementation | Cost characteristics |
|---|---|---|
| Registration | `getDeclaredMethods()` → `isMethodBad` (needs exactly 1 param + `@EventTarget`) → `register(Method)` | Reflection, **once per listener at startup** — acceptable |
| Ordering | `sortListValue()` rebuilds a **new** `CopyOnWriteArrayList` and re-adds every entry in priority order | **O(n²)** over all listeners of one event; allocates a new list *per registration* (`:162-173`) |
| Storage | `HashMap<Class<? extends Event>, List<MethodData>>`, lists are `CopyOnWriteArrayList` | Unbounded, plain `HashMap`, not thread-safe (§09.5) |
| Dispatch | `REGISTRY_MAP.get(event.getClass())`, then `invoke(...)` per entry | One `HashMap` lookup + COW iterator + reflection |
| Invocation | `data.getTarget().invoke(data.getSource(), argument)` | Reflective call per listener per event (`:239-245`) |
| Stop/cancel | `instanceof EventStoppable` checked per dispatch; loop breaks on `isStopped()` | `Cancellable` is *not* consulted by the bus — each mixin checks `event.isCancelled()` itself |
| Duplicate prevention | `List.contains(data)`; `MethodData` has no `equals`/`hashCode` | Identity comparison only; a re-registered identical method with a new `MethodData` instance is **not** detected as duplicate |
| Error handling | catches `IllegalAccessException | IllegalArgumentException | InvocationTargetException`, calls `printStackTrace()` | Per-failure allocation + console spam; does not propagate |

Semantics that must be preserved exactly:

- **Exact-class dispatch.** `call()` looks up `event.getClass()`. A listener for a superclass never
  receives a subclass event. (Do not "improve" this during migration — it would change behaviour.)
- **Priority order**: `HIGHEST=0, HIGH=1, MEDIUM=2, LOW=3, LOWEST=4` (`Priority.java:13-33`);
  `@EventTarget` default is `MEDIUM` (`EventTarget.java:19`). Only 4 distinct values are used in the
  whole tree, so the effective order is nearly registration order.
- **`EventStoppable.stop()`** halts dispatch; **`Cancellable`** is a data interface only.
- **`getDeclaredMethods()` only** — inherited handlers are *not* registered. (Relevant because
  `Module` subclasses do not inherit handlers today, but a future base-class handler would be
  silently ignored.)

## 4.2 Dispatch inventory (65 handlers)

| Event | Listeners | Dispatch frequency | Listeners that do per-frame world work |
|---|---|---|---|
| `Render3DEvent` | 15 | every frame | engine (4 detectors), ESP, BabyZombieWarning, DroppedPowerUpESP, LastMobWarning, DownedESP, NameTags, TargetMarker, HighLight, JumpCircles, BreadCrumbs, BulletTrails, Ambience, FreeCam, RotationManager |
| `Render2DEvent` | 5 | every frame | ESP, HUD, Radar, Crosshair, WatermarkRenderer |
| `UpdateEvent` | 12 | every tick | Rage (world scan), KillEffect, BreadCrumbs, JumpCircles, BulletTrails, FreeCam, VisualAntiAim, MotionCamera, FlameTrail, PerspectiveFollowing, AutoRevive, … |
| `TickEvent` | 9 | **twice** per tick (PRE + POST) | DroppedPowerUpESP (world scan), FullBright, engine `onTick` (no type filter — see B-06) |
| `PacketEvent` | 10 | per packet | **on the Netty thread** (§09.2) |

## 4.3 Measured dispatch cost (real measurement, this machine)

The event base types are Minecraft-free, so the dispatch shapes were benchmarked **on the target
runtime** before designing the replacement (spec §04: *"Benchmark the available invocation
strategies on the target Java 8 runtime rather than assuming MethodHandle, reflection, or lambdas
are automatically faster."*).

Harness: [`docs/bench/EventDispatchBench.java`](../bench/EventDispatchBench.java) — JDK
`1.8.0_502` (Temurin), `-Xmx512m -XX:+UseSerialGC`, 8 listeners, 2 M warmup + 5 M measured
dispatches, allocation read from `com.sun.management.ThreadMXBean`. Two passes in opposite order;
the numbers below are both passes.

| Strategy | ns / dispatch (pass 1) | ns / dispatch (pass 2) | B / dispatch |
|---|---|---|---|
| `Method.invoke` + `CopyOnWriteArrayList` (**current**) | **34.2** | **37.1** | ~0–1.2 |
| `MethodHandle.invoke` + array | 64.2 | 69.3 | 0 |
| typed listener (virtual call + `MethodHandle`) | 69.0 | 70.6 | 0 |
| direct virtual call (upper bound) | 19.1 | 15.4 | 0 |

**Conclusions — these change the Phase 2 plan:**

1. **Replacing `Method.invoke` with `MethodHandle` would make dispatch ~2× slower on this JVM.**
   HotSpot 8 intrinsifies reflective calls with 1 argument (no `Object[]` allocation survives; the
   measured 0–1.2 B/dispatch confirms it). The spec's warning was correct, and the "obvious"
   optimisation is a regression.
2. **Dispatch overhead is not a meaningful share of frame time.** 15 `Render3D` listeners ×
   ~4.3 ns = ~65 ns per frame, i.e. ~0.00007 ms at 60 FPS. Even a 4× improvement here is
   unmeasurable against a single `glGetFloat` round trip, let alone 24 of them per entity.
3. The only strategy that actually wins is **direct typed invocation** (~2 ns/listener, 2–3× faster
   than reflection) and even that only matters if the listener count per event stays high.
4. **Therefore Phase 2's value is lifecycle correctness and avoided work, not nanoseconds.**
   The reason to stop registering disabled modules is that their handlers *scan the world*
   (`DroppedPowerUpESP` on `TickEvent`, `Rage` on `UpdateEvent`), not that dispatch is expensive.
   `Rage`, for example, streams the entire entity list every tick even when the module is off —
   that is the cost, and it is orders of magnitude larger than the dispatch that triggers it.

## 4.4 Cost model per dispatch (derived from §4.3)

```
dispatch(event) ≈ hash lookup (~5 ns) + N × (array read + null check + invoke)
                  where invoke ≈ 4.3 ns reflective | ≈ 2 ns direct virtual
```

Per-frame total for all events at 60 FPS, all modules enabled:
`(15 + 5) × ~4.3 ns × 60 ≈ 5 µs/s` — negligible. Per-packet: 10 listeners × 4.3 ns ≈ 43 ns per
packet — negligible compared with parsing the packet. **The event bus is not a bottleneck.**
It is a *correctness and lifecycle* problem (§09.5, §4.5).

## 4.5 The real problems in the current design

| # | Problem | Evidence | Impact |
|---|---|---|---|
| E-1 | **No subscription lifecycle**: every module registered forever, regardless of `enabled` | `Zomrat.java:217-251`; `Module.setEnabled` (`Module.java:54-63`) never touches the bus | Disabled modules still run handlers that scan entities — pure waste and a source of state bugs |
| E-2 | `Module.toggle()` can NPE deliberately when the auth token is 0 | `Module.java:66-69` | Crash path coupled to licensing (§10.3) |
| E-3 | Registration is O(n²) and reallocates the list per registration | `EventManager.java:162-173` | Startup only; harmless but pointless (39 modules × 5 events) |
| E-4 | Duplicate registration not detected | `MethodData` has no `equals` | A module registered twice would run twice |
| E-5 | `unregister` iterates while removing from a COW list and calls `cleanMap(true)` | `:64-73` | O(n²); works by accident |
| E-6 | Failures print a stack trace and are swallowed | `:239-245` | A throwing listener hides real bugs and spams the log |
| E-7 | `HashMap` mutated at startup, read from the Netty thread | `:23` vs `MixinNetworkManager.java:35` | Unsafe publication (§09.5) — works today only by luck of class-init ordering |
| E-8 | `Cancellable` semantics live in every consumer, not in the bus | `MixinNetworkManager.java:36`, others | Easy to forget; inconsistent |
| E-9 | No event hierarchy dispatch | `:214` | Preserved intentionally; document it |

## 4.6 Target design (Phase 2)

Constraints: Java 8, no new runtime dependencies (`bcel` is `compileOnly`, so **no bytecode
generation**), must preserve exact-class/priority/stop semantics, must be safe across the Netty
boundary, and must be measurably no slower than today.

```
dev.m1ckey.zombies.event
├── Event.java              marker (interface, unchanged semantics)
├── Cancellable.java        isCancelled/setCancelled
├── Stoppable.java          stop()/isStopped()
├── EventPriority.java      byte constants, identical values to today
├── Subscribe.java          annotation (compat; replaces @EventTarget 1:1)
├── EventBus.java           registration + immutable dispatch snapshots
└── Listener.java           precomputed adapter: void invoke(Event e)
```

Design decisions, each justified by §4.3:

1. **Registration builds a `Listener` adapter once**, stored in a plain `Listener[]` snapshot per
   event class (copy-on-write on mutation). Dispatch = one array read + indexed loop.
   *Chosen over `MethodHandle` because MH measured 2× slower.*
2. **Default adapter = `Method.invoke` wrapped in one small class**, i.e. exactly today's cost but
   with no COW iterator and no `HashMap` lookup per listener. This is the "no regression" baseline.
3. **Typed fast path for the four hot events** (`Render2DEvent`, `Render3DEvent`, `UpdateEvent`,
   `TickEvent`): `EventBus.postRender3D(Render3DEvent)` calls a `Render3DListener[]` and invokes
   `void onRender3D(Render3DEvent)` directly, reaching the ~2 ns/listener number. Cold events keep
   the annotation adapter. Both paths are fed by the same registration call.
4. **Immutable snapshots**: mutation swaps the array reference; dispatch reads it once into a local.
   Guarantees a stable iteration if a listener subscribes/unsubscribes during dispatch, and gives
   the JIT a monomorphic array loop.
5. **Duplicates rejected by identity of `(source, method)`**, recorded at registration with a
   `HashMap<Class<?>, List<Entry>>` that is only touched during registration.
6. **`Cancellable` handled by the bus**: the dispatcher checks `cancelled` after each invocation and
   stops for events declared "cancel-stops-dispatch". Existing behaviour is preserved explicitly
   rather than by convention.
7. **Thread affinity declared per event**: `EventBus.post(...)` asserts client-thread affinity
   (a boolean, not a check per call) and offers `postFromNetty(...)` which enqueues (§09.6).
8. **Subscription handle**: `Subscription unsubscribe = bus.subscribe(this)` returns an object, so
   `Module.setEnabled` becomes:
   `onEnable() → subscriptions.addAll(bus.subscribe(this))`, `onDisable() → subscriptions.forEach(Subscription::close)`.
   Config load populates `enabled` **before** subscription so no handler fires against half-loaded
   state (`Config.load` ordering, §05.4).

## 4.7 Validation for Phase 2

| Checkpoint | Test | Pass criteria |
|---|---|---|
| P2-1 | Re-run `EventDispatchBench` with the new `Listener` adapter | ≤ today's 34–37 ns/dispatch for the reflective path; typed path ≤ 20 ns |
| P2-2 | Parity test: register 65 handlers, fire every event type, assert identical invocation order and cancellation results vs the legacy `EventManager` | Byte-identical order |
| P2-3 | Lifecycle test: disable a module, assert zero invocations by counting | 0 invocations while disabled; 1 per event when enabled |
| P2-4 | Duplicate test: register the same object twice | Second registration is a no-op |
| P2-5 | Reentrancy test: listener unsubscribes during dispatch | No `ConcurrentModificationException`; snapshot semantics documented |
| P2-6 | Netty test: post a packet event from a non-client thread | Listener never touches world state; queued work runs on the client thread |
| P2-7 | Frame budget | `Render3D` dispatch cost measured in-game with the profiler (`11-performance-baseline.md`); must not exceed the pre-migration value by >5 % |
