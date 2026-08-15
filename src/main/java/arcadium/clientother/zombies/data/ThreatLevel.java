package arcadium.clientother.zombies.data;

import arcadium.clientother.util.text.I18n;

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

    public int getPriority() {
        return priority;
    }

    public String getDescription() {
        return I18n.get(this.name() + "_DESC");
    }

    public String getDisplayName() {
        return I18n.get(this.name());
    }

    public boolean isTopIndicatorEligible() {
        return this.priority >= HIGH.priority;
    }
}
