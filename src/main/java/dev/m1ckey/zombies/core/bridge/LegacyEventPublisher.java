package dev.m1ckey.zombies.core.bridge;

import dev.m1ckey.zombies.core.ClientContext;
import dev.m1ckey.zombies.event.events.Render2DEvent;
import dev.m1ckey.zombies.event.events.Render3DEvent;
import dev.m1ckey.zombies.event.events.TickEvent;
import dev.m1ckey.zombies.net.PacketDirection;
import zomrat.clientmisc.event.EventManager;
import zomrat.clientmisc.event.EventTarget;
import zomrat.clientmisc.event.types.EventType;

/**
 * Publishes the legacy client's events onto the new bus (Phase 2 "dual publish").
 *
 * <p>Why a bridge instead of editing every mixin: the dispatch sites stay untouched, so no
 * behavioural change and no risk of breaking injection order. Each legacy event is re-posted as the
 * equivalent new event, and packet events are additionally turned into immutable
 * {@link dev.m1ckey.zombies.net.PacketSignal}s for the client-thread queue.</p>
 *
 * <p>Hot-path rules: the publisher never reads the world, never allocates per event beyond the event
 * object itself, and on the network thread it only enqueues (see
 * {@link dev.m1ckey.zombies.net.ClientThreadPacketQueue}).</p>
 *
 * <p>Temporary: deleted in Phase 7 together with the legacy bus.</p>
 */
public final class LegacyEventPublisher {

    private static final int REPORT_INTERVAL_TICKS = 600;

    private final ClientContext context;
    private int ticks;
    private long publishedRender2D;
    private long publishedRender3D;
    private long publishedTicks;
    private long publishedPackets;
    private long receivePackets;
    private long offThreadReceives;

    private LegacyEventPublisher(ClientContext context) {
        this.context = context;
    }

    /** Registers the publisher on the legacy bus. Never throws. */
    public static boolean install(ClientContext context) {
        if (context == null) {
            return false;
        }
        try {
            EventManager.register(new LegacyEventPublisher(context));
            System.out.println("[m1ckey] dual-publish bridge installed (2D/3D/tick/packet)");
            return true;
        } catch (Throwable problem) {
            System.err.println("[m1ckey] could not install the dual-publish bridge: " + problem);
            return false;
        }
    }

    @EventTarget
    public void onRender2D(zomrat.clientmisc.event.impl.Render2DEvent event) {
        this.publishedRender2D++;
        this.context.eventBus().post(new Render2DEvent(event.getPartialTicks()));
    }

    @EventTarget
    public void onRender3D(zomrat.clientmisc.event.impl.Render3DEvent event) {
        this.publishedRender3D++;
        this.context.eventBus().post(new Render3DEvent(event.getPartialTicks()));
    }

    @EventTarget
    public void onTick(zomrat.clientmisc.event.impl.TickEvent event) {
        this.publishedTicks++;
        boolean pre = event.getType() == EventType.PRE;
        if (pre) {
            this.context.packetQueue().markClientThreadIfNeeded();
        }
        this.context.eventBus().post(new TickEvent(pre ? TickEvent.Phase.PRE : TickEvent.Phase.POST));
        this.ticks++;
        if (this.ticks % REPORT_INTERVAL_TICKS == 0) {
            this.report();
        }
    }

    @EventTarget
    public void onPacket(zomrat.clientmisc.event.impl.PacketEvent event) {
        PacketDirection direction = event.getType() == EventType.RECEIVE
                ? PacketDirection.RECEIVE
                : PacketDirection.SEND;
        if (direction == PacketDirection.RECEIVE) {
            this.receivePackets++;
            if (!this.context.packetQueue().isClientThread()) {
                this.offThreadReceives++;
            }
        }
        this.publishedPackets++;
        // Network thread: enqueue only. Interpretation happens on the client thread.
        this.context.packetQueue().publish(direction, event.getPacket());
    }

    private void report() {
        try {
            System.out.println("[m1ckey] dual-publish: r2d=" + this.publishedRender2D
                    + " r3d=" + this.publishedRender3D
                    + " ticks=" + this.publishedTicks
                    + " packets=" + this.publishedPackets
                    + " (receive=" + this.receivePackets + ", offThread=" + this.offThreadReceives + ")"
                    + " queue=" + this.context.packetQueue().size()
                    + " drained=" + this.context.packetQueue().drained()
                    + " dropped=" + this.context.packetQueue().dropped()
                    + " listeners=" + this.context.eventBus().totalListenerCount());
        } catch (Throwable ignored) {
            // Diagnostics must never break dispatch.
        }
    }
}
