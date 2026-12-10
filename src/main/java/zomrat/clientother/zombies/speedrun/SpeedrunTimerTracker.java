package zomrat.clientother.zombies.speedrun;

import zomrat.clientmisc.backend.WebClient;
import zomrat.clientother.util.text.ChatUtil;
import zomrat.clientother.zombies.data.ZombiesHudData;
import zomrat.clientother.zombies.data.ZombiesMap;
import zomrat.clientother.zombies.engine.ZombiesDetectionEngine;
import zomrat.clientother.zombies.util.LanguageUtils;
import net.minecraft.client.Minecraft;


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
            zomrat.clientother.zombies.api.HypixelZombiesApiHelper.getInstance().fetchPlayerZombiesStatsAsync(mc.getSession().getUsername(), null);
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
        zomrat.clientother.zombies.api.HypixelZombiesApiHelper.ZombiesPlayerStats stats =
                zomrat.clientother.zombies.api.HypixelZombiesApiHelper.getInstance().getCachedStats(mc.getSession().getUsername());
        if (stats == null) return;

        ZombiesHudData data = ZombiesDetectionEngine.getInstance().getHudData();
        ZombiesMap map = data.map != null && data.map != ZombiesMap.UNKNOWN ? data.map : LanguageUtils.getMap();
        zomrat.clientother.zombies.api.HypixelZombiesApiHelper.MapDetailStats mapStats = stats.getStatsForMap(map);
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

        String mapNameStr = map != null ? map.getDisplayName() : "Alien Zomrat";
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
        ChatUtil.sendFormatted("&7[&aSpeedrun&7] &e离线模式：成绩仅保存在本地，不会上传。");
    }

}
