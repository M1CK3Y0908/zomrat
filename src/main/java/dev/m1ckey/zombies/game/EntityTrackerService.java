package dev.m1ckey.zombies.game;

import dev.m1ckey.zombies.core.Service;
import dev.m1ckey.zombies.core.profile.Profiler;
import dev.m1ckey.zombies.event.EventBus;
import dev.m1ckey.zombies.event.EventPriority;
import dev.m1ckey.zombies.event.Subscription;
import dev.m1ckey.zombies.event.events.Render3DEvent;
import dev.m1ckey.zombies.event.events.TickEvent;
import dev.m1ckey.zombies.net.ClientThreadPacketQueue;
import dev.m1ckey.zombies.net.PacketDirection;
import dev.m1ckey.zombies.net.PacketSignal;
import net.minecraft.client.Minecraft;

/**
 * Runs the per-tick game-data pipeline on the <b>new</b> bus.
 *
 * <p>Phase 2 scope: drain the packet queue, capture the entity snapshot, count what happened. This is
 * the first consumer migrated off the legacy bus and it exercises the whole path end to end
 * (legacy dispatch -> publisher -> new bus -> client thread -> snapshot). Phase 3 replaces the
 * packet consumer with the zombies state updates.</p>
 *
 * <p>Ordering within a tick: packets are drained <i>before</i> the capture, so the snapshot reflects
 * the world as the packets left it. All of this runs on the client thread because the tick event is
 * dispatched from the client thread.</p>
 */
public final class EntityTrackerService implements Service {

    private static final int REPORT_INTERVAL_TICKS = 600;

    private final EventBus bus;
    private final EntityTracker tracker;
    private final ClientThreadPacketQueue queue;
    private final String logPrefix;

    private Subscription tickSubscription;
    private Subscription frameSubscription;
    private int ticks;
    private long receivedPackets;
    private long sentPackets;

    public EntityTrackerService(EventBus bus, EntityTracker tracker, ClientThreadPacketQueue queue) {
        this(bus, tracker, queue, "[game]");
    }

    public EntityTrackerService(EventBus bus, EntityTracker tracker, ClientThreadPacketQueue queue, String logPrefix) {
        if (bus == null || tracker == null || queue == null) {
            throw new IllegalArgumentException("bus, tracker and queue are required");
        }
        this.bus = bus;
        this.tracker = tracker;
        this.queue = queue;
        this.logPrefix = logPrefix;
    }

    @Override
    public String name() {
        return "entity-tracker";
    }

    @Override
    public byte order() {
        return 50;
    }

    @Override
    public void start() {
        this.tickSubscription = this.bus.subscribe(TickEvent.class, EventPriority.HIGHEST,
                event -> this.onTick((TickEvent) event));
        // Frame boundary marker for the profiler; HIGHEST so it is measured around other listeners.
        this.frameSubscription = this.bus.subscribe(Render3DEvent.class, EventPriority.HIGHEST,
                event -> Profiler.frame());
        System.out.println(this.logPrefix + " entity tracker service started");
    }

    @Override
    public void stop() {
        if (this.tickSubscription != null) {
            this.tickSubscription.close();
            this.tickSubscription = null;
        }
        if (this.frameSubscription != null) {
            this.frameSubscription.close();
            this.frameSubscription = null;
        }
    }

    private void onTick(TickEvent event) {
        if (!event.isPre()) {
            return;
        }
        this.queue.drain(this::consume);
        long start = Profiler.begin();
        try {
            this.tracker.capture(Minecraft.getMinecraft());
        } catch (Throwable problem) {
            // A failed capture must not break the tick loop; report once per service lifetime.
            if (this.ticks == 0) {
                System.err.println(this.logPrefix + " entity capture failed: " + problem);
            }
        } finally {
            Profiler.end("entity.track", start);
        }
        this.ticks++;
        if (this.ticks % REPORT_INTERVAL_TICKS == 0) {
            this.report();
        }
    }

    /**
     * Applies a packet-derived signal. Phase 2 only counts; Phase 3 routes chat/sound signals into
     * the zombies trackers from here (client thread).
     */
    private void consume(PacketSignal signal) {
        if (signal.direction() == PacketDirection.RECEIVE) {
            this.receivedPackets++;
        } else {
            this.sentPackets++;
        }
    }

    private void report() {
        try {
            System.out.println(this.logPrefix + " pipeline: ticks=" + this.ticks
                    + " entities=" + this.tracker.size()
                    + " world=" + this.tracker.lastWorldSize()
                    + " parity=" + String.format("%.3f", this.tracker.parityRatio())
                    + " rx=" + this.receivedPackets
                    + " tx=" + this.sentPackets
                    + " queueDropped=" + this.queue.dropped()
                    + " busListeners=" + this.bus.totalListenerCount());
        } catch (Throwable ignored) {
            // Diagnostics must never break the tick loop.
        }
    }

    public EntityTracker tracker() {
        return this.tracker;
    }

    public int ticks() {
        return this.ticks;
    }

    public long receivedPackets() {
        return this.receivedPackets;
    }

    public long sentPackets() {
        return this.sentPackets;
    }
}
