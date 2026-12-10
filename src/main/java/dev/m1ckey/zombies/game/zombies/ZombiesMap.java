package dev.m1ckey.zombies.game.zombies;

/**
 * Hypixel Zombies map identity.
 *
 * <p>Values, display names and round counts are copied from the legacy client so nothing user-visible
 * changes. The legacy {@code UNKNOWN} display name is mojibake in the source tree; the correct text
 * is used here (the legacy enum is untouched until Phase 5).</p>
 */
public enum ZombiesMap {

    UNKNOWN("未知地图", 0),
    DEAD_END("Dead End", 30),
    BAD_BLOOD("Bad Blood", 30),
    ALIEN_ZOMRAT("Alien Zomrat", 105),
    PRISON("Prison", 30),
    THE_LAB("The Lab", 40);

    private final String displayName;
    private final int maxRounds;

    ZombiesMap(String displayName, int maxRounds) {
        this.displayName = displayName;
        this.maxRounds = maxRounds;
    }

    public String displayName() {
        return this.displayName;
    }

    public int maxRounds() {
        return this.maxRounds;
    }
}
