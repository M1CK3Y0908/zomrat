package dev.m1ckey.zombies.game.zombies;

import dev.m1ckey.zombies.game.EntitySnapshot;
import dev.m1ckey.zombies.game.zombies.rule.MapRules;

import java.util.List;

/**
 * Pure state machine that turns per-tick inputs into an immutable {@link ZombiesSnapshot}.
 *
 * <p>Reproduces the legacy {@code MapAndRoundDetector} decision order exactly:</p>
 * <ol>
 *   <li>the block signature at {@code (0, 72, 12)} is the first source of truth;</li>
 *   <li>parsed sidebar info marks the session as a Zombies game;</li>
 *   <li>a room-name match <b>overrides</b> the block signature (legacy behaviour);</li>
 *   <li>an unknown map with a round above 30 falls back to Alien Zomrat;</li>
 *   <li>a round/left value that could not be parsed keeps the previous value (legacy behaviour).</li>
 * </ol>
 *
 * <p>No Minecraft types: this is the class the regression suite drives.</p>
 */
public final class ZombiesStateTracker {

    private final MapRules.RoomMatcher roomMatcher;
    private final LastMobCache lastMobCache = new LastMobCache();
    private ZombiesSnapshot current = ZombiesSnapshot.NOT_IN_GAME;
    private int lastRound;
    private int lastZombiesLeft;

    public ZombiesStateTracker(MapRules.RoomMatcher roomMatcher) {
        this.roomMatcher = roomMatcher;
    }

    /**
     * Computes the next snapshot.
     *
     * @param tick     monotonically increasing client tick
     * @param blockMap block-signature map (UNKNOWN when not detectable)
     * @param info     parsed sidebar info (never null; use {@link GameInfo#EMPTY})
     * @param hostiles alive hostile snapshots from the entity tracker
     */
    public ZombiesSnapshot update(long tick, ZombiesMap blockMap, GameInfo info, List<EntitySnapshot> hostiles) {
        ZombiesMap map = blockMap == null ? ZombiesMap.UNKNOWN : blockMap;
        boolean inGame = map != ZombiesMap.UNKNOWN;

        boolean hasInfo = info != null && !info.isEmpty();
        if (hasInfo) {
            inGame = true;
        }
        String difficulty = hasInfo && !info.difficulty().isEmpty() ? info.difficulty() : "Normal";
        String time = hasInfo ? info.time() : "";
        String area = hasInfo ? info.area() : "";

        int round = hasInfo ? ScoreboardParser.firstNumber(info.round()) : -1;
        if (round < 0) {
            round = this.lastRound; // legacy keeps the stale round when the text is missing
        }
        int zombiesLeft = hasInfo ? ScoreboardParser.firstNumber(info.zombiesLeft()) : -1;
        if (zombiesLeft < 0) {
            zombiesLeft = this.lastZombiesLeft;
        }

        if (this.roomMatcher != null && hasInfo && !info.area().isEmpty()) {
            ZombiesMap byRoom = this.roomMatcher.match(info.area().trim());
            if (byRoom != null) {
                map = byRoom;
            }
        }
        map = MapRules.fromRound(round, map);

        this.lastRound = round;
        this.lastZombiesLeft = zombiesLeft;

        EntitySnapshot lastMob = this.lastMobCache.update(tick, hostiles, zombiesLeft);
        ZombiesSnapshot snapshot = new ZombiesSnapshot(tick, inGame, map, round, map.maxRounds(),
                zombiesLeft, difficulty, time, area, lastMob == null ? LastMobCache.NONE : lastMob.entityId());
        this.current = snapshot;
        return snapshot;
    }

    public ZombiesSnapshot current() {
        return this.current;
    }

    public LastMobCache lastMobCache() {
        return this.lastMobCache;
    }

    /** Test seam: resets the latched round/left values (e.g. on world change). */
    public void reset() {
        this.current = ZombiesSnapshot.NOT_IN_GAME;
        this.lastRound = 0;
        this.lastZombiesLeft = 0;
        this.lastMobCache.update(Long.MIN_VALUE, null, 0);
    }
}
