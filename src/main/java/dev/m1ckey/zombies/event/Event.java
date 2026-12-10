package dev.m1ckey.zombies.event;

/**
 * Root marker for every event dispatched on the {@link EventBus}.
 *
 * <p>Semantics are intentionally identical to the legacy event type the client used before
 * migration: dispatch is keyed on the <em>exact</em> runtime class, so a listener registered for a
 * superclass never receives a subclass event. Do not "improve" this - existing handlers depend on
 * it.</p>
 */
public interface Event {
}
