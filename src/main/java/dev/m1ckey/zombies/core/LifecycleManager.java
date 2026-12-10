package dev.m1ckey.zombies.core;

/**
 * Tracks and validates the client's lifecycle state.
 *
 * <p>Transitions are monotonic. A transition that would move backwards is rejected, which makes
 * double-install and install-after-stop harmless - the bootstrap can be called defensively from a
 * mixin without risking a half-initialised client.</p>
 */
public final class LifecycleManager {

    /** Ordered client states. */
    public enum State {
        NEW,
        INSTALLING,
        READY,
        STOPPED
    }

    private volatile State state = State.NEW;
    private final String logPrefix;

    public LifecycleManager() {
        this("[lifecycle]");
    }

    public LifecycleManager(String logPrefix) {
        this.logPrefix = logPrefix;
    }

    public State state() {
        return this.state;
    }

    public boolean isReady() {
        return this.state == State.READY;
    }

    public boolean isStopped() {
        return this.state == State.STOPPED;
    }

    public boolean isAtLeast(State other) {
        return this.state.ordinal() >= other.ordinal();
    }

    /**
     * Moves to {@code next} if it is a forward transition.
     *
     * @return true when the state changed
     */
    public synchronized boolean transitionTo(State next) {
        if (next == null || next.ordinal() <= this.state.ordinal()) {
            return false;
        }
        State previous = this.state;
        this.state = next;
        System.out.println(this.logPrefix + " " + previous + " -> " + next);
        return true;
    }

    /** Runs {@code action} only when the given state has been reached. */
    public boolean requireAtLeast(State required, Runnable action) {
        if (!this.isAtLeast(required)) {
            return false;
        }
        action.run();
        return true;
    }
}
