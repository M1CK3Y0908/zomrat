package dev.m1ckey.zombies.game.zombies;

/**
 * Enemy classification used by the HUD and the indicator filter. Names match the legacy enum.
 */
public enum EnemyClassification {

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

    EnemyClassification(String description) {
        this.description = description;
    }

    public String description() {
        return this.description;
    }
}
