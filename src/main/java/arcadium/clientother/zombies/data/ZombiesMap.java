package arcadium.clientother.zombies.data;

public enum ZombiesMap {
    UNKNOWN("未知地图", 0),
    DEAD_END("Dead End", 30),
    BAD_BLOOD("Bad Blood", 30),
    ALIEN_ARCADIUM("Alien Arcadium", 105),
    PRISON("Prison", 30),
    THE_LAB("The Lab", 40);

    private final String displayName;
    private final int maxRounds;

    ZombiesMap(String displayName, int maxRounds) {
        this.displayName = displayName;
        this.maxRounds = maxRounds;
    }

    public String getDisplayName() {
        return displayName;
    }

    public int getMaxRounds() {
        return maxRounds;
    }
}
