package dev.m1ckey.zombies.event;

/**
 * A precomputed dispatch target.
 *
 * <p>Implementations are created once at registration time. The bus only ever calls
 * {@link #invoke(Event)} during dispatch, which keeps the hot loop free of reflection lookups,
 * boxing and allocation. This is deliberately a plain interface (not a {@code MethodHandle}): the
 * Phase 0 benchmark measured reflective invocation at ~34 ns/dispatch and
 * {@code MethodHandle.invoke} at ~64 ns/dispatch on the target Java 8 runtime.</p>
 */
@FunctionalInterface
public interface Listener {

    void invoke(Event event);
}
