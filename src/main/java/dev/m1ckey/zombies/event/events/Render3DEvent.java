package dev.m1ckey.zombies.event.events;

import dev.m1ckey.zombies.event.Event;

/**
 * Three-dimensional (world) render pass. Dispatched once per frame on the client thread, inside the
 * world render pass, so GL state at entry is world-render state.
 */
public final class Render3DEvent implements Event {

    private final float partialTicks;

    public Render3DEvent(float partialTicks) {
        this.partialTicks = partialTicks;
    }

    public float partialTicks() {
        return this.partialTicks;
    }
}
