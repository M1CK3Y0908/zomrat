package dev.m1ckey.zombies.core;

/**
 * A client service with an explicit lifecycle.
 *
 * <p>Services are started in ascending {@link #order()} and stopped in reverse. The contract is that
 * {@code init} only wires dependencies and performs no gameplay work, while {@code start} may
 * subscribe to events. Any exception thrown by a service is caught by {@link ServiceManager} so a
 * broken service cannot stop the client from booting (the legacy bootstrap had no such guard).</p>
 */
public interface Service {

    /** Stable, human-readable name used in logs and diagnostics. */
    String name();

    /** Start order; lower starts earlier. Use steps of 100 to leave room between services. */
    default byte order() {
        return 0;
    }

    /** Called once, before {@link #start()}. Dependencies may be resolved here. */
    default void init(ClientContext context) {
    }

    /** Called once, after every service has been initialised. */
    default void start() {
    }

    /** Called on shutdown, in reverse start order. Must be idempotent. */
    default void stop() {
    }
}
