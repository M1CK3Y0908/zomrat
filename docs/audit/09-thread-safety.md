# 09 — Thread safety and the packet boundary

This is the highest-risk area in the tree. Spec §05 asks for care here, and the source needs it.

## 9.1 Threads in play

| Thread | Runs | Touches client state? |
|---|---|---|
| **Client main thread** | `Minecraft.runTick`, `EntityRenderer` (render and tick share it in 1.8.9), input, GUI | yes, by design |
| **Netty IO thread** | `NetworkManager.channelRead0` → `MixinNetworkManager.channelRead0` | **yes — improperly** (§9.2) |
| **Chunk-render workers** | `RenderChunk` rebuild → `VisGraph` → `MixinVisGraph` | reads module flags (§9.5) |
| **FisProxy / HTTP** | `HttpURLConnection` on the calling thread | must stay off render/tick (§10.1) |
| Threads created by the client | shutdown hook (`Zomrat.java:271-277`), AI client, account avatar fetch | config save on exit; no game state |

`Render2D`/`Render3D`/`Tick`/`Update` all run on the client main thread — so **tick↔render races do
not exist**, but both can race with Netty.

## 9.2 The Netty boundary — confirmed violation

`MixinNetworkManager.java:24-41` injects at the HEAD of `NetworkManager.channelRead0` (the Netty
inbound handler) and does client work there:

```java
@Inject(method = {"channelRead0*"}, at = @At("HEAD"), cancellable = true)
private void channelRead0(ChannelHandlerContext ctx, Packet<?> packet, CallbackInfo ci) {
    if (!packet.getClass().getName().startsWith("net.minecraft.network.play.client")) {
        if (Zomrat.delayManager != null && Zomrat.delayManager.shouldDelay((Packet<INetHandlerPlayClient>) packet)) {
            ci.cancel();                                       // (a)
        } else {
            PacketEvent event = new PacketEvent(EventType.RECEIVE, packet);
            EventManager.call(event);                          // (b) synchronous, on Netty thread
            if (event.isCancelled()) ci.cancel();
        }
    }
}
```

**(a) Vanilla packet handling can execute on the Netty thread.** `DelayManager.shouldDelay` does:

```java
Entity entity = s19.getEntity(mc.theWorld);      // DelayManager.java:39  — reads client world off-thread
this.delayedPacket.offer(packet);                 // :44 (ConcurrentLinkedDeque, safe)
this.setDelayState(false, this.delayModule);      // :47
    → while (...) { packet.processPacket(Minecraft.getMinecraft().getNetHandler()); }  // :62-67
```

`processPacket` on `S01PacketJoinGame` / `S07PacketRespawn` runs the **vanilla join/respawn
pipeline** (world creation, player setup) on the Netty thread. That is a genuine correctness bug, not
just a performance issue. It is reachable whenever the delay feature is armed and a join/respawn
packet arrives.

**(b) Ten `PacketEvent` listeners execute on the Netty thread** and mutate shared, mostly
unsynchronized state:

| Listener | Mutates on the Netty thread | Guarded? |
|---|---|---|
| `ZombiesDetectionEngine.onPacket` | `hudData.luckyChest`, `activePowerUps`, `mapSpecial`, `SpeedrunTimerTracker` | partly (`synchronized(activePowerUps)` in a few spots) |
| `HUD.onPacket` | chat-derived HUD counters / DPS state | no |
| `NameTags.onPacket` | `PowerupPatternEngine` (synchronized), `trackedMobIds` | partly |
| `DroppedPowerUpESP.onPacket` | `activeDrops` (`ConcurrentHashMap`) | container safe, **rendered/iterated on the render thread** (`:159`) while mutated here |
| `AiGameTracker.onPacket` | `recentEvents` (`Collections.synchronizedList`) | yes |
| `Ambience.onPacket` | only `event.setCancelled(true)` (drops S03/S2B) | n/a |
| `DelayManager.onPacket` | drains the delayed queue → `processPacket` | no |
| `BlinkManager` / `LagManager` / `HologramFixer` | SEND-only; **not reached** from `channelRead0` | n/a |

Also: the RECEIVE branch never feeds `playerStateManager`, and the packet filter is a
**class-name prefix test** (`packet.getClass().getName().startsWith(...)`, `:30`, `:49`), not
`instanceof`.

## 9.3 Confirmed data races

| # | Shared state | Writers | Readers | Consequence |
|---|---|---|---|---|
| T-1 | `ZombiesHudData.activeBosses/activeThreats/indicatorTargets` | client thread (`Render3D`) | client thread | no cross-thread race, but **lost state across frames** (rebuilt each frame → B-02) |
| T-2 | `ZombiesHudData.luckyChest` fields + `candidateRooms` | **Netty** (`onChatMessage`) | client (`Render3D`, HUD) | torn reads / `ArrayList` reassignment mid-read; `Vec3` swap visible half-applied |
| T-3 | `ZombiesHudData.mapSpecial` (6 lists + `HashMap`) | **Netty** + client | client | concurrent `ArrayList`/`HashMap` mutation → possible corruption/`ConcurrentModificationException` |
| T-4 | `activePowerUps` | **Netty** + client tick | client | partly synchronized; iteration outside a lock can still throw |
| T-5 | `DroppedPowerUpESP.activeDrops` | **Netty** | client render | `ConcurrentHashMap` prevents corruption, not logical inconsistency (a drop can appear/vanish mid-frame) |
| T-6 | `EventManager.REGISTRY_MAP` (plain `HashMap`) | client thread, startup | **Netty** during packet dispatch | **unsafe publication** — no happens-before edge; works today only because registration precedes network start |
| T-7 | `moduleManager.modules` + module `enabled` flags | client | **chunk workers** (`MixinVisGraph`) | stale reads of `boolean` (no corruption); a toggle may take effect late on worker threads |
| T-8 | `hudData.primaryTarget` / `nearestThreat` | client (under `synchronized`) | client | fine |

The one thing the code does right: `AiGameTracker.recentEvents`, `PowerupPatternEngine`, and
`DPSCounter` use synchronization or concurrent collections.

## 9.4 What must be preserved (spec §05)

1. **Synchronous cancellation.** `PacketEvent` must still be able to cancel a packet *before* vanilla
   queues it. Deferring dispatch to the client thread would silently break `Ambience` (drops S03/S2B
   weather packets), `HologramFixer`, `BlinkManager`, `LagManager` and `DelayManager`.
2. **Packet order.** Netty delivers packets in order; any queue introduced must be FIFO and drained
   before the next tick's world update.
3. **Cancellation semantics.** A cancelled packet is dropped entirely (no replay) — except the
   `DelayManager`/`BlinkManager`/`LagManager` cases where the client owns the replay.

## 9.5 Target design (Phase 2/3, spec §05)

```
MixinNetworkManager (Netty thread)
  ├─ synchronous: decision-only listeners (cancel? delay?) — no world access, no allocation-heavy work
  └─ else: enqueue immutable PacketSignal(type, packetRef, receiveTick) → ClientThreadQueue
                                  │
Client main thread (start of runTick, before world update)
  └─ drain queue in FIFO order → dispatch GameEvent(PacketSignal) → zombies/HUD/NameTags update state
```

Rules:

- **Netty thread may only**: read the packet, decide cancel, enqueue an immutable signal, and
  (optionally) update atomics. It may **not** touch `mc.theWorld`, `loadedEntityList`, scoreboard, or
  any `ArrayList` that the render thread reads.
- **Delay/Bink/Lag replay** moves to the client thread (queue + drain), because `processPacket`
  mutates the world.
- **Bounded queue** (e.g. 4,096) with a drop-and-log policy on overflow, so a packet flood cannot
  exhaust memory.
- **Immutable signals**: carry primitive/enum data extracted on the Netty thread where cheap (e.g.
  chat text string, sound name), never a live mutable game object.
- **Ordering**: a single FIFO drained at the start of `runTick` preserves Netty order and guarantees
  listeners observe all packets of a tick before the world updates.
- **EventBus thread affinity**: `post(...)` asserts client thread; `postFromNetty(...)` enqueues.
- **Zombies state publication**: analysis publishes an **immutable `ZombiesSnapshot`** per tick; the
  render path reads only the snapshot (no mutable list sharing), which removes T-2/T-3/T-4 by
  construction rather than with locks.

## 9.6 Validation checkpoints

| Checkpoint | Test | Pass criteria |
|---|---|---|
| P2-8 | Instrumented assertion in every `PacketEvent` listener: `Thread.currentThread() == clientThread` | Zero violations under normal play and packet floods |
| P2-9 | Cancellation parity: with the queue in place, cancel paths still suppress the same packets (count vanilla `receivedPackets` additions) | Identical counts |
| P2-10 | Ordering test: 10,000 synthetic signals enqueued/drained | FIFO preserved, no loss |
| P3-6 | Concurrent snapshot read test: analysis thread + render thread hammering a snapshot for 60 s | No `ConcurrentModificationException`, no torn reads |
| P3-7 | Replay test: arm delay/blink, trigger join/respawn | `processPacket` observed only on the client thread |
| P7-3 | Static analysis: no `net.minecraft.world`/`entity` access reachable from a `PacketEvent` handler | Enforced by an architecture test |
