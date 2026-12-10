package dev.m1ckey.zombies.core;

import dev.m1ckey.zombies.core.profile.Profiler;
import dev.m1ckey.zombies.event.EventBus;
import dev.m1ckey.zombies.game.EntityTracker;
import dev.m1ckey.zombies.module.ModuleManager;
import dev.m1ckey.zombies.net.ClientThreadPacketQueue;

/**
 * Owns the client's services and exposes them explicitly.
 *
 * <p>Replaces the legacy pattern of a dozen mutable statics on {@code Zomrat}: dependencies are
 * passed, not reached for, which is what makes the framework testable and removes the
 * {@code Zomrat <-> Config} cycle (Phase 0, cycle C5). During migration the legacy statics still
 * exist; this context is additive and does not modify them.</p>
 */
public final class ClientContext {

    private static volatile ClientContext instance;

    private final LifecycleManager lifecycle = new LifecycleManager();
    private final EventBus eventBus = new EventBus();
    private final ServiceManager services = new ServiceManager();
    private final ModuleManager modules = new ModuleManager(this.eventBus);
    private final EntityTracker entityTracker = new EntityTracker();
    private final ClientThreadPacketQueue packetQueue = new ClientThreadPacketQueue();

    private ClientContext() {
    }

    /** Creates the context once; later calls return the same instance. */
    public static ClientContext create() {
        ClientContext existing = instance;
        if (existing != null) {
            return existing;
        }
        synchronized (ClientContext.class) {
            if (instance == null) {
                instance = new ClientContext();
            }
            return instance;
        }
    }

    /** @return the context, or null when the bootstrap has not run */
    public static ClientContext get() {
        return instance;
    }

    /** Brings the framework up. Idempotent; never throws. */
    public void start() {
        if (!this.lifecycle.transitionTo(LifecycleManager.State.INSTALLING)) {
            return;
        }
        try {
            this.services.startAll(this);
        } finally {
            this.lifecycle.transitionTo(LifecycleManager.State.READY);
            System.out.println("[m1ckey] " + ClientInfo.NAME + " " + ClientInfo.VERSION
                    + " framework ready (services=" + this.services.services().size()
                    + ", modules=" + this.modules.size()
                    + ", profiler=" + (Profiler.ENABLED ? "on" : "off") + ")");
        }
    }

    /** Shuts the framework down. Idempotent; never throws. */
    public void stop() {
        if (this.lifecycle.isStopped()) {
            return;
        }
        try {
            this.modules.disableAll();
            this.services.stopAll();
        } catch (Throwable problem) {
            System.err.println("[m1ckey] shutdown problem: " + problem);
        } finally {
            this.lifecycle.transitionTo(LifecycleManager.State.STOPPED);
        }
    }

    public LifecycleManager lifecycle() {
        return this.lifecycle;
    }

    public EventBus eventBus() {
        return this.eventBus;
    }

    public ServiceManager services() {
        return this.services;
    }

    public ModuleManager modules() {
        return this.modules;
    }

    public EntityTracker entityTracker() {
        return this.entityTracker;
    }

    /** Network-thread boundary: producers enqueue, the client thread drains once per tick. */
    public ClientThreadPacketQueue packetQueue() {
        return this.packetQueue;
    }
}
