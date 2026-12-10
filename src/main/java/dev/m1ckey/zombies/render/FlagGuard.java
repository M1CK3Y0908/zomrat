package dev.m1ckey.zombies.render;

/**
 * Restores a {@link BooleanFlag} to its value at construction.
 *
 * <p>Use with try-with-resources, which is what the audit demanded (spec §17.14): the legacy ESP
 * outline path set {@code entity.setInvisible(false)} and {@code gameSettings.entityShadows = false}
 * and restored them only on the normal path, so an exception left entities forced visible and shadows
 * globally off.</p>
 *
 * <p>Nesting is supported: each guard remembers its own entry value, so guards may overlap and close
 * out of order without corrupting the flag (closing restores the value captured when it opened).</p>
 */
public final class FlagGuard implements AutoCloseable {

    private final BooleanFlag flag;
    private final boolean original;
    private volatile boolean closed;

    private FlagGuard(BooleanFlag flag) {
        this.flag = flag;
        this.original = flag.get();
    }

    /** Captures the current value; the caller then sets whatever temporary value it needs. */
    public static FlagGuard open(BooleanFlag flag) {
        if (flag == null) {
            throw new IllegalArgumentException("flag == null");
        }
        return new FlagGuard(flag);
    }

    /** Captures the current value and immediately applies {@code temporary}. */
    public static FlagGuard open(BooleanFlag flag, boolean temporary) {
        FlagGuard guard = open(flag);
        guard.flag.set(temporary);
        return guard;
    }

    public boolean original() {
        return this.original;
    }

    public boolean isClosed() {
        return this.closed;
    }

    @Override
    public void close() {
        if (this.closed) {
            return; // idempotent
        }
        this.closed = true;
        this.flag.set(this.original);
    }
}
