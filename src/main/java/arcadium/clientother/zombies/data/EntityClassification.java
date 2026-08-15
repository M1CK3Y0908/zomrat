package arcadium.clientother.zombies.data;

import arcadium.clientother.util.text.I18n;

public enum EntityClassification {
    FINAL_BOSS("Final Boss"),
    BOSS("Map Boss"),
    MINI_BOSS("Mini-Boss"),
    CRITICAL_ENEMY("Critical Enemy"),
    SPECIAL_ENEMY("Special Enemy"),
    FAST_ENEMY("Fast Rush Enemy"),
    RANGED_ENEMY("Ranged Enemy"),
    EXPLOSIVE_ENEMY("Explosive Enemy"),
    NORMAL_ENEMY("Normal Enemy"),
    SUMMONED_ENEMY("Summoned Minion");

    private final String description;

    EntityClassification(String description) {
        this.description = description;
    }

    public String getDescription() {
        return I18n.get(this.name() + "_CLASS");
    }

    public String getDisplayName() {
        return I18n.get(this.name());
    }
}
