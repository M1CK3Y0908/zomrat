package dev.m1ckey.zombies.event.events;

import dev.m1ckey.zombies.event.Event;

/**
 * Client tick boundary. Fired twice per tick (PRE before the world update, POST after it), matching
 * the legacy event so migrating a handler cannot change how often it runs.
 */
public final class TickEvent implements Event {

    public enum Phase {
        PRE,
        POST
    }

    private final Phase phase;

    public TickEvent(Phase phase) {
        this.phase = phase;
    }

    public Phase phase() {
        return this.phase;
    }

    public boolean isPre() {
        return this.phase == Phase.PRE;
    }
}
