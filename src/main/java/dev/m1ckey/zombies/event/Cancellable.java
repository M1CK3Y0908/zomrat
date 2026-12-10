package dev.m1ckey.zombies.event;

/**
 * An event that carries a cancellation flag.
 *
 * <p>The bus itself does not stop dispatching on cancellation; the producer decides what
 * cancellation means (for example a packet mixin suppressing the packet). Dispatch stops early only
 * when an event also implements {@link Stoppable}.</p>
 */
public interface Cancellable {

    boolean isCancelled();

    void setCancelled(boolean cancelled);
}
