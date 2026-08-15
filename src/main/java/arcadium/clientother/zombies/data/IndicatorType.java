package arcadium.clientother.zombies.data;

import arcadium.clientother.util.text.I18n;

public enum IndicatorType {
    FINAL_BOSS("Final Boss"),
    BOSS("Boss Entity"),
    MINI_BOSS("Mini-Boss"),
    CRITICAL_ENEMY("Critical Special Enemy"),
    HIGH_THREAT("High Threat Enemy"),
    SPECIAL_ENEMY("Special Enemy"),
    LUCKY_CHEST("Lucky Chest"),
    POWER_UP("Power-Up Drop"),
    HAZARD_ZONE("Hazard Zone"),
    TEAMMATE_DOWNED("Teammate Downed"),
    ESCAPE_POINT("Escape Point");

    private final String description;

    IndicatorType(String description) {
        this.description = description;
    }

    public String getDescription() {
        return I18n.get(this.name() + "_DESC");
    }

    public String getDisplayName() {
        return I18n.get(this.name());
    }
}
