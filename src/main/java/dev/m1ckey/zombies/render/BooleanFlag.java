package dev.m1ckey.zombies.render;

/**
 * A mutable boolean that the renderer temporarily flips (entity shadows, entity visibility, ...).
 *
 * <p>Abstracting it keeps {@link FlagGuard} testable without Minecraft and makes the "restore what you
 * changed" rule mechanical instead of a comment.</p>
 */
public interface BooleanFlag {

    boolean get();

    void set(boolean value);
}
