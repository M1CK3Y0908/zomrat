package zomrat.clientother.zombies.api;

import zomrat.clientother.zombies.data.ZombiesMap;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Consumer;

/** Local cache only. Remote Hypixel statistics are disabled in offline builds. */
public class HypixelZombiesApiHelper {
    private static final HypixelZombiesApiHelper INSTANCE = new HypixelZombiesApiHelper();
    private final Map<String, ZombiesPlayerStats> statsCache = new ConcurrentHashMap<>();
    private String apiKey = "";
    public static HypixelZombiesApiHelper getInstance() { return INSTANCE; }
    public void setApiKey(String key) { apiKey = ""; }
    public String getApiKey() { return apiKey; }
    public void fetchPlayerZombiesStatsAsync(String playerName, Consumer<ZombiesPlayerStats> callback) {
        if (callback != null) callback.accept(null);
    }
    public ZombiesPlayerStats getCachedStats(String playerName) {
        return playerName == null ? null : statsCache.get(playerName.trim().toLowerCase());
    }
    public static class ZombiesPlayerStats {
        public String username;
        public int wins, bestRound, revives, deaths, doorsOpened, windowsRepaired, zombieKills;
        public int bulletsHit, bulletsShot, headshots, hitAccuracyPercent, headshotPercent;
        public final MapDetailStats alienStats = new MapDetailStats();
        public final MapDetailStats deadEndStats = new MapDetailStats();
        public final MapDetailStats badBloodStats = new MapDetailStats();
        public final MapDetailStats prisonStats = new MapDetailStats();
        public MapDetailStats getStatsForMap(ZombiesMap map) {
            if (map == ZombiesMap.ALIEN_ZOMRAT) return alienStats;
            if (map == ZombiesMap.BAD_BLOOD) return badBloodStats;
            if (map == ZombiesMap.PRISON) return prisonStats;
            return deadEndStats;
        }
    }
    public static class MapDetailStats {
        public int wins, bestRound, fastestR10Sec, fastestR20Sec, fastestR30Sec;
        public String getTierBadge() { return ""; }
    }
}
