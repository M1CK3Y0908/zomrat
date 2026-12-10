package dev.m1ckey.zombies.event;

/**
 * Handle returned by {@link EventBus} registration.
 *
 * <p>Closing a subscription removes its listener(s) from the bus. Closing twice is a no-op, and
 * closing during dispatch is safe: the running dispatch continues on its snapshot and the next
 * dispatch no longer sees the listener.</p>
 */
public final class Subscription implements AutoCloseable {

    private final EventBus bus;
    private final EventBus.ListenerHandle single;
    private final Object group;
    private volatile boolean active = true;

    private Subscription(EventBus bus, EventBus.ListenerHandle single, Object group) {
        this.bus = bus;
        this.single = single;
        this.group = group;
    }

    static Subscription single(EventBus bus, EventBus.ListenerHandle handle) {
        return new Subscription(bus, handle, null);
    }

    static Subscription group(EventBus bus, Object owner) {
        return new Subscription(bus, null, owner);
    }

    public boolean isActive() {
        return this.active;
    }

    /** Number of listeners this subscription currently represents (0 once closed). */
    public int size() {
        if (!this.active) {
            return 0;
        }
        return this.single != null ? 1 : this.bus.listenerCountFor(this.group);
    }

    @Override
    public void close() {
        if (!this.active) {
            return;
        }
        this.active = false;
        if (this.single != null) {
            this.bus.remove(this.single);
        } else {
            this.bus.unsubscribeAll(this.group);
        }
    }
}
