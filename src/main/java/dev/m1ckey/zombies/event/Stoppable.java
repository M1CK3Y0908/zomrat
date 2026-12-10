package dev.m1ckey.zombies.event;

/**
 * An event whose dispatch can be halted by a listener.
 *
 * <p>Equivalent to the legacy {@code EventStoppable}: once a listener calls {@link #stop()}, the bus
 * runs no further listener for that event instance.</p>
 */
public interface Stoppable {

    void stop();

    boolean isStopped();
}
