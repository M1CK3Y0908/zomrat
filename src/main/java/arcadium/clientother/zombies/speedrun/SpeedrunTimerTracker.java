package arcadium.clientother.zombies.speedrun;

import arcadium.clientmisc.backend.WebClient;
import arcadium.clientother.util.text.ChatUtil;
import arcadium.clientother.zombies.data.ZombiesHudData;
import arcadium.clientother.zombies.data.ZombiesMap;
import arcadium.clientother.zombies.engine.ZombiesDetectionEngine;
import arcadium.clientother.zombies.util.LanguageUtils;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.minecraft.client.Minecraft;

import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;

public class SpeedrunTimerTracker {
    private static final SpeedrunTimerTracker INSTANCE = new SpeedrunTimerTracker();
    private static final Minecraft mc = Minecraft.getMinecraft();

    private long startTimeMs = 0L;
    private long clearTimeMs = 0L;
    private boolean isRunning = false;
    private boolean isFinished = false;
    private int lastTrackedRound = 0;
    private String currentPbDeltaText = "";

    public static SpeedrunTimerTracker getInstance() {
        return INSTANCE;
    }

    public void onRoundUpdate(int newRound) {
        if (newRound == 1 && lastTrackedRound == 0) {
            startTimer();
        } else if (newRound == 0) {
            reset();
        } else if (newRound > lastTrackedRound && isRunning) {
            checkPbDeltaOnRound(newRound);
        }
        this.lastTrackedRound = newRound;
    }

    public void startTimer() {
        this.startTimeMs = System.currentTimeMillis();
        this.clearTimeMs = 0L;
        this.isRunning = true;
        this.isFinished = false;
        this.currentPbDeltaText = "";

        // 预加载当前玩家的 Hypixel 官方 PB 数据
        if (mc.getSession() != null) {
            arcadium.clientother.zombies.api.HypixelZombiesApiHelper.getInstance().fetchPlayerZombiesStatsAsync(mc.getSession().getUsername(), null);
        }
    }

    public void reset() {
        this.startTimeMs = 0L;
        this.clearTimeMs = 0L;
        this.isRunning = false;
        this.isFinished = false;
        this.lastTrackedRound = 0;
        this.currentPbDeltaText = "";
    }

    private void checkPbDeltaOnRound(int round) {
        if (mc.getSession() == null) return;
        arcadium.clientother.zombies.api.HypixelZombiesApiHelper.ZombiesPlayerStats stats =
                arcadium.clientother.zombies.api.HypixelZombiesApiHelper.getInstance().getCachedStats(mc.getSession().getUsername());
        if (stats == null) return;

        ZombiesHudData data = ZombiesDetectionEngine.getInstance().getHudData();
        ZombiesMap map = data.map != null && data.map != ZombiesMap.UNKNOWN ? data.map : LanguageUtils.getMap();
        arcadium.clientother.zombies.api.HypixelZombiesApiHelper.MapDetailStats mapStats = stats.getStatsForMap(map);
        if (mapStats == null) return;

        int targetPbSec = 0;
        if (round == 11) { // 刚完成 R10
            targetPbSec = mapStats.fastestR10Sec;
        } else if (round == 21) { // 刚完成 R20
            targetPbSec = mapStats.fastestR20Sec;
        } else if (round == 31) { // 刚完成 R30
            targetPbSec = mapStats.fastestR30Sec;
        }

        if (targetPbSec > 0) {
            double currentElapsedSec = (System.currentTimeMillis() - this.startTimeMs) / 1000.0;
            double delta = currentElapsedSec - targetPbSec;
            if (delta <= 0) {
                this.currentPbDeltaText = String.format("§a[%.1fs]", delta);
            } else {
                this.currentPbDeltaText = String.format("§c[+%.1fs]", delta);
            }
        }
    }

    public String getCurrentPbDeltaText() {
        return currentPbDeltaText;
    }

    public void onSoundEffect(String soundName) {
        if ("mob.wither.spawn".equals(soundName)) {
            if (!isRunning && !isFinished) {
                startTimer();
            }
        } else if ("mob.enderdragon.end".equals(soundName)) {
            // 通关胜利
            if (isRunning && !isFinished) {
                triggerVictory();
            }
        }
    }

    public void triggerVictory() {
        if (!isRunning || isFinished) return;

        this.clearTimeMs = System.currentTimeMillis() - this.startTimeMs;
        this.isRunning = false;
        this.isFinished = true;

        ZombiesHudData data = ZombiesDetectionEngine.getInstance().getHudData();
        ZombiesMap map = data.map != null && data.map != ZombiesMap.UNKNOWN ? data.map : LanguageUtils.getMap();

        String mapNameStr = map != null ? map.getDisplayName() : "Alien Arcadium";
        String timeFormatted = getFormattedTime(this.clearTimeMs);

        ChatUtil.sendFormatted("&7[&aSpeedrun&7] &6★ 通关胜利！★ &f地图: &e" + mapNameStr + " &f耗时: &a" + timeFormatted);

        // 异步上传至服务端
        uploadRecordAsync(mapNameStr, this.clearTimeMs);
    }

    public long getElapsedMillis() {
        if (isFinished) return clearTimeMs;
        if (isRunning && startTimeMs > 0) return System.currentTimeMillis() - startTimeMs;
        return 0L;
    }

    public String getFormattedCurrentTime() {
        return getFormattedTime(getElapsedMillis());
    }

    public static String getFormattedTime(long millis) {
        long minutes = millis / 60000;
        long seconds = (millis % 60000) / 1000;
        long tenths = (millis % 1000) / 100;
        return String.format("%02d:%02d.%d", minutes, seconds, tenths);
    }

    private void uploadRecordAsync(String mapName, long timeMs) {
        new Thread(() -> {
            try {
                if (!WebClient.isLoggedIn || WebClient.currentToken == null) {
                    ChatUtil.sendFormatted("&7[&aSpeedrun&7] &c未登录 Arcadium 账号，成绩未同步至全服天梯榜。");
                    return;
                }

                URL url = new URL(WebClient.API_BASE + "/client/leaderboard/speedrun/upload");
                HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                conn.setRequestMethod("POST");
                conn.setRequestProperty("Content-Type", "application/json");
                conn.setRequestProperty("Authorization", "Bearer " + WebClient.currentToken);
                conn.setDoOutput(true);
                conn.setConnectTimeout(8000);
                conn.setReadTimeout(8000);

                JsonObject json = new JsonObject();
                json.addProperty("mapName", mapName);
                json.addProperty("clearTimeMs", timeMs);

                try (OutputStream os = conn.getOutputStream()) {
                    os.write(json.toString().getBytes(StandardCharsets.UTF_8));
                }

                int code = conn.getResponseCode();
                if (code == 200) {
                    JsonObject resp = new JsonParser().parse(new InputStreamReader(conn.getInputStream(), StandardCharsets.UTF_8)).getAsJsonObject();
                    if (resp.has("success") && resp.get("success").getAsBoolean()) {
                        long earnedXp = resp.get("earnedXp").getAsLong();
                        int level = resp.get("level").getAsInt();
                        boolean leveledUp = resp.has("leveledUp") && resp.get("leveledUp").getAsBoolean();

                        ChatUtil.sendFormatted("&7[&aSpeedrun&7] &a战绩已同步全服天梯榜！获得经验: &e+" + earnedXp + " XP &a(当前等级: &bLv." + level + "&a)");
                        if (leveledUp) {
                            ChatUtil.sendFormatted("&7[&6★ Level Up! ★&7] &e恭喜等级提升至 &bLv." + level + " &e！可在网页端查看全服排名。");
                        }
                    }
                } else {
                    ChatUtil.sendFormatted("&7[&aSpeedrun&7] &c上传战绩失败 (HTTP " + code + ")");
                }
            } catch (Exception e) {
                ChatUtil.sendFormatted("&7[&aSpeedrun&7] &c上传战绩网络异常: " + e.getMessage());
            }
        }).start();
    }
}
