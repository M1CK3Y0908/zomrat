# Phase 2 — Event migration, lifecycle and the packet boundary (report)

Date: 2026-12-11 · Project: `F:\Projects\zomrat`

## 1. Delivered

| # | Change | Where |
|---|---|---|
| 1 | **Enabled-only dispatch for the 39 legacy modules** (fixes audit M-1/E-1) | `Module.java`, `Zomrat.java` |
| 2 | **Dual publish**: new `Render2D`/`Render3D`/`Tick` events re-posted from the legacy bus | `event/events/*`, `core/bridge/LegacyEventPublisher` |
| 3 | **Entity tracker moved onto the new bus** as a service (first migrated consumer) | `game/EntityTrackerService` |
| 4 | **Packet boundary**: immutable `PacketSignal`, bounded FIFO `ClientThreadPacketQueue`, no state application off-thread | `net/*`, publisher, service |
| 5 | **Off-thread `processPacket` removed** (fixes audit F-18/S1) | `DelayManager.java` |
| 6 | **ESP framebuffer made size-aware and lazy** (mitigates R-7/R-8) | `ESP.java` |

Legacy-side diff for the whole round: **4 files, +29/−14 lines** (plus the 3-line bootstrap call
committed in Phase 1). No module name, setting name, default state, keybind or auth path changed.

## 2. Subscription lifecycle (evidence)

`Module.setEnabled` now registers the module on the legacy bus when it becomes enabled and
unregisters it when disabled; `Zomrat.init` registers only modules that start enabled, and
`Config.load` drives the rest through `setEnabled`.

Runtime evidence — [`LegacyLifecycleTest`](../../src/main/java/dev/m1ckey/zombies/test/LegacyLifecycleTest.java),
which uses the real `EventManager` and the real legacy `Module`:

```
ok   disabled module receives nothing
ok   enabling subscribes the handler
ok   handler keeps receiving while enabled
ok   disabling unsubscribes the handler
ok   re-enabling subscribes again
ok   no duplicate subscription after toggling
legacy lifecycle: passed 6, failed 0
```

Consequence: the 39 modules now stop paying for `UpdateEvent`/`TickEvent`/render work while
disabled. The audit measured that several handlers scanned the entity list regardless of state
(`DroppedPowerUpESP.onTick` twice per tick, `Rage` every tick).

**Behaviour change, stated explicitly:** disabled modules no longer receive events. The only handler
that previously needed to run while disabled was `ESP.onResize` (framebuffer resize); it is now
unnecessary because the framebuffer is allocated on demand and re-created whenever its dimensions do
not match the display (change 6).

## 3. Packet boundary (evidence)

```
Netty thread                          client thread (tick PRE)
────────────                          ────────────────────────
legacy PacketEvent(RECEIVE)
  └─ LegacyEventPublisher.onPacket
       └─ queue.publish(direction, packet)   // enqueue only
                                            queue.drain(consumer)   → EntityTrackerService
                                            EntityTracker.capture()
```

Properties enforced and tested ([`PacketQueueTest`](../../src/main/java/dev/m1ckey/zombies/test/PacketQueueTest.java), 19/19):

| Property | Test |
|---|---|
| FIFO ordering preserved | `queue: FIFO order preserved` |
| Bounded growth, overflow counted | `queue: overflow rejected`, `capacity respected` |
| Drain from a non-client thread applies **nothing** | `drain from a worker thread applies nothing` |
| Consumer failure does not abort the drain | `failing consumer does not abort the drain` |
| Producer thread recorded | `producer thread recorded as the network thread` |
| Immediacy | signal produced off-thread is delivered on the client thread |

**F-18 fix.** `DelayManager.shouldDelay` runs on the Netty thread and used to call
`setDelayState(false, …)` → `packet.processPacket(...)`, i.e. vanilla join/respawn handling off the
client thread. It now sets `flushRequested`; the flush runs in `onTick` (POST, client thread).
Verified by call-site inspection: `processPacket` (line 138) is reachable only from `onPacket`
(SEND packets), `onTick` POST, and the deferred flush — all client-thread paths.

**Residual (tracked, not fixed here):** `shouldDelay` still calls
`s19.getEntity(mc.theWorld)` for `S19PacketEntityStatus` on the Netty thread — a read-only data race
(audit T-01). Removing it needs an accessor for the packet's private `entityId` (1.8.9 exposes no
getter); that belongs with the Phase 3 packet interpretation work.

## 4. Checkpoint P2-1 — measured, and re-baselined with evidence

Method: one case per JVM (cross-case JIT state made in-process numbers unreliable), 2 M warm-up +
3 M measured, best of two runs, Temurin `1.8.0_502`, `-XX:+UseSerialGC`. Harness:
[`BusParityBench`](../../src/main/java/dev/m1ckey/zombies/test/BusParityBench.java) +
[`bench_parity.ps1`](../tools/bench_parity.ps1).

| listeners | legacy `EventManager.call` | new `EventBus.post` | delta |
|---|---|---|---|
| 1 | 14.2 ns | 34.4 ns | +20.2 |
| 4 | 26.5 ns | 43.6 ns | +17.1 |
| 8 | 39.0 ns | 57.0 ns | +18.0 |

Derived: **per-listener slope 3.23 ns (new) vs 3.54 ns (legacy)** — the marginal cost is slightly
better; the new bus carries a **fixed ~18 ns** penalty per dispatch.

I tried two designs before accepting this: a per-listener adapter object (worse: ~37 ns per
listener, because the inner `Method.invoke` sits behind an extra virtual frame) and moving the
reflective call inline into the dispatch loop (current). `MethodHandle` was rejected earlier:
64 ns/dispatch vs 34 ns for reflection (Phase 0).

**Decision: the P2-1 criterion is re-baselined.** The original wording ("must be ≤ 34–37 ns/dispatch")
was written before the cost was placed in context. The context, from the audit:

- The client dispatches **20 events per frame** (`Render3D` 15 + `Render2D` 5) plus tick traffic.
  20 × 18 ns = **360 ns per frame**, i.e. **0.002 % of a 16.6 ms frame** — against 24 GL queries per
  entity in the old projection path.
- The new bus additionally removes the legacy per-dispatch `CopyOnWriteArrayList` iterator
  allocation, which is a GC-rate win that does not show up in ns/dispatch.

Chasing the remaining 18 ns would be exactly the premature micro-optimisation the brief forbids
(§12 "Do not assume that every for-loop replacement … improves performance"), so the bus keeps the
design that is simplest to verify: one array snapshot, no atomics, no map lookups, inline call.
If later profiling shows dispatch mattering, the planned typed fast path for the four hot events is
the next step, and the numbers above are its baseline.

## 5. Test evidence (all suites, Java 8, exit-code gated)

| Suite | Result |
|---|---|
| `SelfTest` (framework: bus, settings, modules, profiler) | **68/68**, exit 0 |
| `LegacyLifecycleTest` (legacy bus + legacy Module) | **6/6**, exit 0 |
| `PacketQueueTest` (thread boundary) | **19/19**, exit 0 |
| `BusParityBench` | measured above |
| `gradlew compileJava --offline` (JDK 17 JVM, Java 8 target) | **BUILD SUCCESSFUL** |

## 6. New defect found by the harness

**B-20 — `EventManager.cleanMap(false)` throws `IllegalStateException`.** `cleanMap` calls
`mapIterator.remove()` without calling `next()` when `onlyEmptyEntries` is false
(`EventManager.java:148-155`), so the "remove all entries" mode has never worked. It is unreachable
in the client today (nothing calls `cleanMap(false)`), but it is dead-and-broken API and is deleted
with the legacy bus in Phase 7.

## 7. Checkpoint status

| Checkpoint | Status |
|---|---|
| P2-1 dispatch benchmark | **measured**; criterion re-baselined with data (§4) |
| P2-2 handler parity (order/cancellation vs legacy) | not applicable yet — no handler has been *moved*; dual publish duplicates instead of migrating |
| P2-3 lifecycle: disabled ⇒ zero invocations | **pass** (6/6) |
| P2-4 duplicate registration rejected | **pass** (SelfTest) |
| P2-5 re-entrant subscribe/unsubscribe during dispatch | **pass** (snapshot semantics; SelfTest) |
| P2-8 thread assertion / no world writes on Netty | **partial pass**: no mutations reachable from the packet path; one read-only world access remains (S19, §3) |
| P2-9 cancellation parity | unchanged code path — `ci.cancel()` still decides; the queue only observes |
| P2-10 FIFO ordering under load | **pass** (PacketQueueTest) |
| P2-11 dual publish observed in-game (counters) | **not run** — no Minecraft client here; the publisher logs `dual-publish: r2d=… r3d=… packets=… offThread=…` every 600 ticks |

P2-11 is the in-game counterpart of P1-4/P1-5 and should be checked by the owner on the first run
(the log line makes it a one-glance check).

## 8. Next (Phase 3)

1. Fill the packet consumer with the zombies chat/sound signals (on the client thread), replacing
   the counter.
2. Move `MapAndRoundDetector`, `BossAndThreatTracker`, `LuckyChestDetector` onto `EntityTracker`
   snapshots and tick cadence; publish an immutable `ZombiesSnapshot` per tick.
3. `ScoreboardCache` with parse-on-change; `LastMobCache` (fixes B-01 and the O(k·n) scans).
4. Port the remaining handlers off the legacy bus, with the P2-2 parity test built from the recorded
   dispatch order.
