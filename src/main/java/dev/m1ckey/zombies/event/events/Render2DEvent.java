package dev.m1ckey.zombies.event.events;

import dev.m1ckey.zombies.event.Event;

/**
 * Two-dimensional (HUD) render pass. Dispatched once per frame on the client thread.
 */
public final class Render2DEvent implements Event {

    private final float partialTicks;

    public Render2DEvent(float partialTicks) {
        this.partialTicks = partialTicks;
    }

    public float partialTicks() {
        return this.partialTicks;
    }
}
