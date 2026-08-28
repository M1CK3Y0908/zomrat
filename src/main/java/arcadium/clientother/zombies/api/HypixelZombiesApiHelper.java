package arcadium.clientother.zombies.api;

import arcadium.clientother.zombies.data.ZombiesMap;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.function.Consumer;

public class HypixelZombiesApiHelper {
    private static final HypixelZombiesApiHelper INSTANCE = new HypixelZombiesApiHelper();
    private static final ExecutorService THREAD_POOL = Executors.newFixedThreadPool(3);

    // 本地 LRU 缓存 (15分钟有效)
    private final Map<String, CacheEntry> statsCache = new ConcurrentHashMap<>();
    private String apiKey = "";

    public static HypixelZombiesApiHelper getInstance() {
        return INSTANCE;
    }

    public void setApiKey(String key) {
        if (key != null) {
            this.apiKey = key.trim();
        }
    }

    public String getApiKey() {
        return apiKey;
    }

    /**
     * 异步拉取玩家的 Hypixel Zombies 官方数据
     */
    public void fetchPlayerZombiesStatsAsync(String playerName, Consumer<ZombiesPlayerStats> callback) {
        if (playerName == null || playerName.trim().isEmpty()) {
            if (callback != null) callback.accept(null);
            return;
        }

        String lowerName = playerName.trim().toLowerCase();
        CacheEntry entry = statsCache.get(lowerName);
        long now = System.currentTimeMillis();

        if (entry != null && (now - entry.timestamp) < 15 * 60 * 1000L) {
            if (callback != null) callback.accept(entry.stats);
            return;
        }

        THREAD_POOL.submit(() -> {
            try {
                ZombiesPlayerStats stats = queryHypixelApi(lowerName);
                if (stats != null) {
                    statsCache.put(lowerName, new CacheEntry(stats, System.currentTimeMillis()));
                }
                if (callback != null) {
                    callback.accept(stats);
                }
            } catch (Exception e) {
                if (callback != null) callback.accept(null);
            }
        });
    }

    /**
     * 获取缓存中的玩家末日数据 (非阻塞)
     */
    public ZombiesPlayerStats getCachedStats(String playerName) {
        if (playerName == null) return null;
        CacheEntry entry = statsCache.get(playerName.trim().toLowerCase());
        return entry != null ? entry.stats : null;
    }

    private ZombiesPlayerStats queryHypixelApi(String playerName) {
        try {
            // 优先使用 Slothpixel / 公共代理（无需 API Key 即可免密解析玩家 Arcade 数据）
            String urlStr = "https://api.slothpixel.me/api/players/" + playerName;
            URL url = new URL(urlStr);
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("GET");
            conn.setRequestProperty("User-Agent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64) OpenArcadium/1.0");
            conn.setConnectTimeout(6000);
            conn.setReadTimeout(6000);

            int code = conn.getResponseCode();
            if (code == 200) {
                JsonObject root = new JsonParser().parse(new InputStreamReader(conn.getInputStream(), StandardCharsets.UTF_8)).getAsJsonObject();
                if (root.has("stats") && root.getAsJsonObject("stats").has("Arcade")) {
                    JsonObject arcade = root.getAsJsonObject("stats").getAsJsonObject("Arcade");
                    return parseZombiesStatsFromArcade(playerName, arcade);
                }
            }

            // 备选方案: 若配置了 apiKey 则直连 Hypixel 官方 API
            if (apiKey != null && !apiKey.isEmpty()) {
                String hypixelUrlStr = "https://api.hypixel.net/player?name=" + playerName;
                URL hypixelUrl = new URL(hypixelUrlStr);
                HttpURLConnection hConn = (HttpURLConnection) hypixelUrl.openConnection();
                hConn.setRequestMethod("GET");
                hConn.setRequestProperty("API-Key", apiKey);
                hConn.setRequestProperty("User-Agent", "OpenArcadium/1.0");
                hConn.setConnectTimeout(6000);
                hConn.setReadTimeout(6000);

                if (hConn.getResponseCode() == 200) {
                    JsonObject hRoot = new JsonParser().parse(new InputStreamReader(hConn.getInputStream(), StandardCharsets.UTF_8)).getAsJsonObject();
                    if (hRoot.has("player") && !hRoot.get("player").isJsonNull()) {
                        JsonObject pObj = hRoot.getAsJsonObject("player");
                        if (pObj.has("stats") && pObj.getAsJsonObject("stats").has("Arcade")) {
                            JsonObject arcade = pObj.getAsJsonObject("stats").getAsJsonObject("Arcade");
                            return parseZombiesStatsFromArcade(playerName, arcade);
                        }
                    }
                }
            }
        } catch (Exception ignored) {
        }
        return null;
    }

    private ZombiesPlayerStats parseZombiesStatsFromArcade(String playerName, JsonObject arcade) {
        ZombiesPlayerStats stats = new ZombiesPlayerStats();
        stats.username = playerName;

        // 全局基础数据
        stats.wins = getInt(arcade, "wins_zombies");
        stats.bestRound = getInt(arcade, "best_round_zombies");
        stats.revives = getInt(arcade, "players_revived_zombies");
        stats.deaths = getInt(arcade, "deaths_zombies");
        stats.doorsOpened = getInt(arcade, "doors_opened_zombies");
        stats.windowsRepaired = getInt(arcade, "windows_repaired_zombies");
        stats.zombieKills = getInt(arcade, "zombie_kills_zombies");

        int bulletsHit = getInt(arcade, "bullets_hit_zombies");
        int bulletsShot = getInt(arcade, "bullets_shot_zombies");
        int headshots = getInt(arcade, "headshots_zombies");
        stats.bulletsHit = bulletsHit;
        stats.bulletsShot = bulletsShot;
        stats.headshots = headshots;

        if (bulletsShot > 0) {
            stats.hitAccuracyPercent = Math.round((double) bulletsHit / (double) bulletsShot * 100.0);
            stats.headshotPercent = Math.round((double) headshots / (double) bulletsShot * 100.0);
        }

        // 地图专属数据
        parseMapStats(arcade, "alienarcadium", stats.alienStats);
        parseMapStats(arcade, "deadend", stats.deadEndStats);
        parseMapStats(arcade, "badblood", stats.badBloodStats);
        parseMapStats(arcade, "prison", stats.prisonStats);

        return stats;
    }

    private void parseMapStats(JsonObject arcade, String mapKey, MapDetailStats target) {
        target.wins = getInt(arcade, "wins_zombies_" + mapKey);
        target.bestRound = getInt(arcade, "best_round_zombies_" + mapKey);
        target.fastestR10Sec = getInt(arcade, "fastest_time_10_zombies_" + mapKey + "_normal");
        target.fastestR20Sec = getInt(arcade, "fastest_time_20_zombies_" + mapKey + "_normal");
        target.fastestR30Sec = getInt(arcade, "fastest_time_30_zombies_" + mapKey + "_normal");
    }

    private int getInt(JsonObject obj, String key) {
        if (obj.has(key) && !obj.get(key).isJsonNull()) {
            try {
                return obj.get(key).getAsInt();
            } catch (Exception ignored) {
            }
        }
        return 0;
    }

    // ==========================================
    // 数据模型类
    // ==========================================

    private static class CacheEntry {
        final ZombiesPlayerStats stats;
        final long timestamp;

        CacheEntry(ZombiesPlayerStats stats, long timestamp) {
            this.stats = stats;
            this.timestamp = timestamp;
        }
    }

    public static class MapDetailStats {
        public int wins = 0;
        public int bestRound = 0;
        public int fastestR10Sec = 0;
        public int fastestR20Sec = 0;
        public int fastestR30Sec = 0;
    }

    public static class ZombiesPlayerStats {
        public String username = "";
        public int wins = 0;
        public int bestRound = 0;
        public int revives = 0;
        public int deaths = 0;
        public int doorsOpened = 0;
        public int windowsRepaired = 0;
        public int zombieKills = 0;

        public int bulletsHit = 0;
        public int bulletsShot = 0;
        public int headshots = 0;
        public double hitAccuracyPercent = 0.0;
        public double headshotPercent = 0.0;

        public final MapDetailStats alienStats = new MapDetailStats();
        public final MapDetailStats deadEndStats = new MapDetailStats();
        public final MapDetailStats badBloodStats = new MapDetailStats();
        public final MapDetailStats prisonStats = new MapDetailStats();

        public MapDetailStats getStatsForMap(ZombiesMap map) {
            if (map == null) return alienStats;
            switch (map) {
                case ALIEN_ARCADIUM: return alienStats;
                case DEAD_END: return deadEndStats;
                case BAD_BLOOD: return badBloodStats;
                case PRISON: return prisonStats;
                default: return alienStats;
            }
        }

        public String getTierBadge() {
            if (wins >= 100 || bestRound >= 100) return "§6[宗师]";
            if (wins >= 30 || bestRound >= 30) return "§b[老兵]";
            if (wins >= 5 || bestRound >= 20) return "§a[熟手]";
            return "§7[萌新]";
        }
    }
}
