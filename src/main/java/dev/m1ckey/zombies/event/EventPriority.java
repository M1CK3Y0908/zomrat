package dev.m1ckey.zombies.event;

/**
 * Listener ordering. Lower numeric values run first.
 *
 * <p>The numeric values are deliberately identical to the legacy {@code Priority} class so that
 * migrating a handler does not change its position relative to other handlers.</p>
 */
public final class EventPriority {

    public static final byte HIGHEST = 0;
    public static final byte HIGH = 1;
    public static final byte MEDIUM = 2;
    public static final byte LOW = 3;
    public static final byte LOWEST = 4;

    private EventPriority() {
    }

    public static String nameOf(byte priority) {
        switch (priority) {
            case HIGHEST:
                return "HIGHEST";
            case HIGH:
                return "HIGH";
            case MEDIUM:
                return "MEDIUM";
            case LOW:
                return "LOW";
            case LOWEST:
                return "LOWEST";
            default:
                return "UNKNOWN(" + priority + ")";
        }
    }
}
