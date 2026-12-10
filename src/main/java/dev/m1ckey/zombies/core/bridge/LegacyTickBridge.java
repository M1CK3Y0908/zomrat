package dev.m1ckey.zombies.core.bridge;

import dev.m1ckey.zombies.core.ClientContext;
import dev.m1ckey.zombies.core.profile.Profiler;
import net.minecraft.client.Minecraft;
import zomrat.clientmisc.event.EventManager;
import zomrat.clientmisc.event.EventTarget;
import zomrat.clientmisc.event.impl.TickEvent;
import zomrat.clientmisc.event.types.EventType;

/**
 * Temporary bridge between the legacy event bus and the new framework.
 *
 * <p>Phase 1 only: it runs the {@code EntityTracker} capture once per client tick and logs parity
 * statistics, so the tracker can be proven against the legacy scan before anything depends on it.
 * It performs no writes to game state and changes no behaviour.</p>
 *
 * <p>This class is deleted in Phase 7 together with the legacy event bus. The direction of the
 * dependency (new package -> legacy package) is the only acceptable one during migration.</p>
 */
public final class LegacyTickBridge {

    private static final int REPORT_INTERVAL_TICKS = 600;

    private final ClientContext context;
    private int ticks;
    private boolean warned;

    private LegacyTickBridge(ClientContext context) {
        this.context = context;
    }

    /** Registers the bridge on the legacy bus. Never throws. */
    public static boolean install(ClientContext context) {
        if (context == null) {
            return false;
        }
        try {
            EventManager.register(new LegacyTickBridge(context));
            System.out.println("[m1ckey] entity tracker probe installed (read-only, tick cadence)");
            return true;
        } catch (Throwable problem) {
            System.err.println("[m1ckey] could not install the entity tracker probe: " + problem);
            return false;
        }
    }

    @EventTarget
    public void onTick(TickEvent event) {
        if (event.getType() != EventType.PRE) {
            return;
        }
        long start = Profiler.begin();
        try {
            this.context.entityTracker().capture(Minecraft.getMinecraft());
        } catch (Throwable problem) {
            if (!this.warned) {
                this.warned = true;
                System.err.println("[m1ckey] entity tracker capture failed (reporting once): " + problem);
                problem.printStackTrace();
            }
        } finally {
            Profiler.end("entity.track", start);
        }

        this.ticks++;
        if (this.ticks % REPORT_INTERVAL_TICKS == 0) {
            this.report();
        }
    }

    private void report() {
        try {
            int entities = this.context.entityTracker().size();
            int worldSize = this.context.entityTracker().lastWorldSize();
            double parity = this.context.entityTracker().parityRatio();
            System.out.println("[m1ckey] tracker parity: entities=" + entities
                    + " world=" + worldSize
                    + " captures=" + this.context.entityTracker().captures()
                    + " parity=" + String.format("%.3f", parity)
                    + " busListeners=" + this.context.eventBus().totalListenerCount());
        } catch (Throwable ignored) {
            // Diagnostics must never break the tick loop.
        }
    }
}
