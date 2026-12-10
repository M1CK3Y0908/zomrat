package dev.m1ckey.zombies.game.zombies;

/**
 * Immutable view of the Zombies game state, published once per tick.
 *
 * <p>This is what rendering and analysis read. Nothing downstream parses the scoreboard, scans the
 * world or allocates detector objects: the tick pipeline builds a snapshot and swaps it atomically.
 * That removes the four scoreboard parses per frame and the per-frame boss-state rebuild the audit
 * measured (F-05, F-06, F-07).</p>
 */
public final class ZombiesSnapshot {

    public static final ZombiesSnapshot NOT_IN_GAME =
            new ZombiesSnapshot(0L, false, ZombiesMap.UNKNOWN, 0, 1, 0, "Normal", "", "", LastMobCache.NONE);

    private final long tick;
    private final boolean inGame;
    private final ZombiesMap map;
    private final int round;
    private final int maxRounds;
    private final int zombiesLeft;
    private final String difficulty;
    private final String time;
    private final String area;
    private final int lastMobEntityId;

    public ZombiesSnapshot(long tick, boolean inGame, ZombiesMap map, int round, int maxRounds,
                           int zombiesLeft, String difficulty, String time, String area,
                           int lastMobEntityId) {
        this.tick = tick;
        this.inGame = inGame;
        this.map = map == null ? ZombiesMap.UNKNOWN : map;
        this.round = round;
        this.maxRounds = maxRounds;
        this.zombiesLeft = zombiesLeft;
        this.difficulty = difficulty == null ? "" : difficulty;
        this.time = time == null ? "" : time;
        this.area = area == null ? "" : area;
        this.lastMobEntityId = lastMobEntityId;
    }

    public long tick() {
        return this.tick;
    }

    public boolean inGame() {
        return this.inGame;
    }

    public ZombiesMap map() {
        return this.map;
    }

    public int round() {
        return this.round;
    }

    public int maxRounds() {
        return this.maxRounds;
    }

    public int zombiesLeft() {
        return this.zombiesLeft;
    }

    public String difficulty() {
        return this.difficulty;
    }

    public String time() {
        return this.time;
    }

    public String area() {
        return this.area;
    }

    public int lastMobEntityId() {
        return this.lastMobEntityId;
    }

    public boolean hasLastMob() {
        return this.lastMobEntityId != LastMobCache.NONE;
    }

    @Override
    public String toString() {
        return "ZombiesSnapshot{tick=" + this.tick + ", inGame=" + this.inGame + ", map=" + this.map
                + ", round=" + this.round + '/' + this.maxRounds + ", left=" + this.zombiesLeft
                + ", area=" + this.area + '}';
    }
}
