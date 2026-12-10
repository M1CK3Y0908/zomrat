package dev.m1ckey.zombies.game.zombies;

/**
 * Threat tiers, with the exact priorities the legacy client used.
 *
 * <p>These numbers are persisted in nothing and shown nowhere directly, but they drive sorting and
 * the {@code >= HIGH} indicator filter, so they must not drift.</p>
 */
public enum ThreatLevel {

    INSTANT_FAIL(100, "Tier 5: Instant Fail (5s Kill Window)"),
    FINAL_BOSS(90, "Tier 4: Final Boss"),
    BOSS(85, "Tier 4: Map Boss"),
    CRITICAL(70, "Tier 3: Critical Threat"),
    HIGH(50, "Tier 2: High Threat"),
    MEDIUM(30, "Tier 1: Special Mechanism"),
    LOW(10, "Tier 0: Common Enemy");

    private final int priority;
    private final String description;

    ThreatLevel(int priority, String description) {
        this.priority = priority;
        this.description = description;
    }

    public int priority() {
        return this.priority;
    }

    public String description() {
        return this.description;
    }

    /** Legacy rule: only HIGH and above produce top-level indicators. */
    public boolean isTopIndicatorEligible() {
        return this.priority >= HIGH.priority;
    }
}
