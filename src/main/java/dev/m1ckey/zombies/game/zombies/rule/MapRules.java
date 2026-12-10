package dev.m1ckey.zombies.game.zombies.rule;

import dev.m1ckey.zombies.game.zombies.ZombiesMap;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Map recognition rules: the deterministic block signature at {@code (0, 72, 12)}, the room-name
 * fallback, and the round-based last resort.
 *
 * <p>Room aliases are injected as data instead of being duplicated here. The legacy databases hold
 * 105 aliases across four maps; Phase 5 ports those tables into the new tree, and this matcher then
 * receives them without changing behaviour.</p>
 */
public final class MapRules {

    private MapRules() {
    }

    /** Legacy block-signature map detection. Unknown blocks yield {@link ZombiesMap#UNKNOWN}. */
    public static ZombiesMap fromBlockName(String unlocalizedName) {
        if (unlocalizedName == null) {
            return ZombiesMap.UNKNOWN;
        }
        switch (unlocalizedName) {
            case "tile.woolCarpet":
                return ZombiesMap.ALIEN_ZOMRAT;
            case "tile.stonebricksmooth":
                return ZombiesMap.BAD_BLOOD;
            case "tile.cloth":
                return ZombiesMap.DEAD_END;
            case "tile.clayHardenedStained":
                return ZombiesMap.PRISON;
            case "tile.air":
                return ZombiesMap.THE_LAB;
            default:
                return ZombiesMap.UNKNOWN;
        }
    }

    /** Legacy fallback: an unknown map with a round above 30 is Alien Zomrat. */
    public static ZombiesMap fromRound(int round, ZombiesMap current) {
        if (current == ZombiesMap.UNKNOWN && round > 30) {
            return ZombiesMap.ALIEN_ZOMRAT;
        }
        return current;
    }

    /**
     * Pre-lowered room alias table.
     *
     * <p>Building it once removes the per-frame {@code toLowerCase()} storm the audit measured
     * (~105 allocations per frame): matching now only lowercases the incoming room name.</p>
     */
    public static final class RoomMatcher {

        private final ZombiesMap[] maps;
        private final String[][] aliases;

        private RoomMatcher(ZombiesMap[] maps, String[][] aliases) {
            this.maps = maps;
            this.aliases = aliases;
        }

        /** @param order the map order the legacy code used (Dead End, Bad Blood, Alien, Prison) */
        public static RoomMatcher of(Map<ZombiesMap, List<String>> aliasesByMap, ZombiesMap... order) {
            ZombiesMap[] maps = order.clone();
            String[][] aliases = new String[maps.length][];
            for (int i = 0; i < maps.length; i++) {
                List<String> source = aliasesByMap.get(maps[i]);
                List<String> lowered = new ArrayList<String>(source == null ? 0 : source.size());
                if (source != null) {
                    for (int j = 0; j < source.size(); j++) {
                        lowered.add(source.get(j).toLowerCase(Locale.ROOT));
                    }
                }
                aliases[i] = lowered.toArray(new String[lowered.size()]);
            }
            return new RoomMatcher(maps, aliases);
        }

        /**
         * Legacy semantics: alias equals the room, or the room contains the alias.
         *
         * @return the first matching map, or null
         */
        public ZombiesMap match(String room) {
            if (room == null || room.isEmpty()) {
                return null;
            }
            String lower = room.toLowerCase(Locale.ROOT);
            for (int i = 0; i < this.maps.length; i++) {
                String[] candidates = this.aliases[i];
                for (int j = 0; j < candidates.length; j++) {
                    if (lower.equals(candidates[j]) || lower.contains(candidates[j])) {
                        return this.maps[i];
                    }
                }
            }
            return null;
        }

        public int aliasCount() {
            int total = 0;
            for (String[] bucket : this.aliases) {
                total += bucket.length;
            }
            return total;
        }
    }
}
