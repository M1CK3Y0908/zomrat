package arcadium.clientother.zombies.engine;

import arcadium.clientmisc.event.EventTarget;
import arcadium.clientmisc.event.impl.PacketEvent;
import arcadium.clientmisc.event.impl.Render3DEvent;
import arcadium.clientmisc.event.impl.TickEvent;
import arcadium.clientmisc.event.types.EventType;
import arcadium.clientother.zombies.data.BossState;
import arcadium.clientother.zombies.data.IndicatorTarget;
import arcadium.clientother.zombies.data.TrackedThreat;
import arcadium.clientother.zombies.data.ZombiesHudData;
import arcadium.clientother.zombies.detector.*;
import net.minecraft.network.play.server.S02PacketChat;
import net.minecraft.util.StringUtils;

public class ZombiesDetectionEngine {
    private static final ZombiesDetectionEngine INSTANCE = new ZombiesDetectionEngine();
    private final ZombiesHudData hudData = new ZombiesHudData();
    private int tickCounter = 0;

    public static ZombiesDetectionEngine getInstance() {
        return INSTANCE;
    }

    public ZombiesHudData getHudData() {
        return hudData;
    }

    public IndicatorTarget getPrimaryTarget() {
        return hudData.primaryTarget;
    }

    public BossState getPrimaryBoss() {
        return hudData.activeBosses.isEmpty() ? null : hudData.activeBosses.get(0);
    }

    @EventTarget
    public void onRender3D(Render3DEvent event) {
        // 实时追踪地图、Boss、特殊怪物与威胁偏角
        MapAndRoundDetector.detect(hudData);
        if (!hudData.inZombiesGame) return;

        BossAndThreatTracker.track(hudData);
        LuckyChestDetector.update(hudData);
        MechanicAndHazardTracker.update(hudData);
    }

    @EventTarget
    public void onPacket(PacketEvent event) {
        if (event.getType() == EventType.RECEIVE) {
            if (event.getPacket() instanceof S02PacketChat) {
                S02PacketChat packet = (S02PacketChat) event.getPacket();
                if (packet.getChatComponent() != null) {
                    String raw = packet.getChatComponent().getUnformattedText();
                    String clean = StringUtils.stripControlCodes(raw).trim();
                    if (clean.isEmpty()) return;

                    LuckyChestDetector.onChatMessage(clean, hudData);
                    PowerUpAndPerkTracker.onChatMessage(clean, hudData);
                    MechanicAndHazardTracker.onChatMessage(clean, hudData);

                    // 监测通关胜利聊天信息
                    if (clean.contains("You Win") || clean.contains("游戏胜利") || clean.contains("通关") || clean.contains("击败了最终") || clean.contains("SURVIVED 30 ROUNDS")) {
                        arcadium.clientother.zombies.speedrun.SpeedrunTimerTracker.getInstance().triggerVictory();
                    }
                }
            } else if (event.getPacket() instanceof net.minecraft.network.play.server.S29PacketSoundEffect) {
                net.minecraft.network.play.server.S29PacketSoundEffect soundPacket = (net.minecraft.network.play.server.S29PacketSoundEffect) event.getPacket();
                arcadium.clientother.zombies.speedrun.SpeedrunTimerTracker.getInstance().onSoundEffect(soundPacket.getSoundName());
            }
        }
    }

    @EventTarget
    public void onTick(TickEvent event) {
        tickCounter++;
        // 约每秒 (20 ticks) 更新一次倒计时
        if (tickCounter % 20 == 0) {
            PowerUpAndPerkTracker.updateTick(hudData);
        }

        // 更新激活 Boss 的存活 tick 计数
        for (BossState boss : hudData.activeBosses) {
            boss.activeTicks++;
        }
    }

    public String getFormattedSummaryForAi() {
        if (!hudData.inZombiesGame) {
            return "当前未处于 Hypixel Zombies 对局中";
        }

        StringBuilder sb = new StringBuilder();
        sb.append(String.format("地图: %s | 当前回合: Round %d (总共%d波) | 难度: %s | 剩余怪: %d只\n",
                hudData.map.getDisplayName(), hudData.currentRound, hudData.maxRounds, hudData.difficulty, hudData.zombiesLeft));
        sb.append(String.format("所在区域: %s | 游戏进行时间: %s\n",
                hudData.currentRoom.isEmpty() ? "未知" : hudData.currentRoom, hudData.gameTime));

        // 1. Boss 状态
        if (!hudData.activeBosses.isEmpty()) {
            sb.append("🚨 【当前场上活跃 Boss 列表】:\n");
            for (BossState b : hudData.activeBosses) {
                sb.append(String.format("  - %s [置信度:%s]: 距离=%.1f格, 血量=%.1f/%.1f (%.0f%%), 偏角=%.1f°%s\n",
                        b.displayName, b.confidence.name(), b.distance, b.health, b.maxHealth, b.healthPercent, b.horizontalAngle,
                        b.isWorldEnder() ? String.format(" [⚠️5秒瞬灭窗口剩余: %.1fs]", b.getRemainingKillWindowTicks() / 20.0f) : ""));
            }
        }

        // 2. 特殊高危小怪
        if (!hudData.activeThreats.isEmpty()) {
            sb.append("⚠️ 【重点高危敌人探测】:\n");
            int count = 0;
            for (TrackedThreat t : hudData.activeThreats) {
                if (t.threat.getPriority() >= 50) { // HIGH or CRITICAL
                    sb.append(String.format("  * %s (威胁:%s): 距离=%.1f格, 血量=%.1f%s\n",
                            t.displayName, t.threat.name(), t.distance, t.health,
                            t.specialNote.isEmpty() ? "" : " [" + t.specialNote + "]"));
                    count++;
                    if (count >= 8) break;
                }
            }
            if (count == 0) {
                sb.append("  * 暂无高危特殊怪，均为普通小怪\n");
            }
        }

        // 3. 幸运箱
        if (hudData.luckyChest.active) {
            sb.append(String.format("🎁 幸运箱当前位置: %s\n", hudData.luckyChest.currentRoom));
        }

        // 4. 活跃 Power-Up 倒计时
        synchronized (hudData.activePowerUps) {
            if (!hudData.activePowerUps.isEmpty()) {
                sb.append("⚡ 【活跃 Power-Up】:\n");
                for (arcadium.clientother.zombies.data.PowerUpState pu : hudData.activePowerUps) {
                    sb.append(String.format("  - %s: 剩余 %d 秒\n", pu.displayName, pu.remainingSeconds));
                }
            }
        }

        // 5. 地图机制状态
        if (hudData.mapSpecial.powerActive) {
            sb.append("🔌 电力已开启\n");
        }
        if (hudData.mapSpecial.escapeStarted) {
            sb.append(String.format("🚁 直升机逃脱序列已启动！剩余 %d 秒\n", hudData.mapSpecial.escapeTimerSeconds));
        }
        if (hudData.mapSpecial.isRaining) {
            sb.append("🌧️ 当前正在下暴雨 (Bad Blood 开门后天气)\n");
        }

        // 6. 未知实体日志 (提示词 §59 诊断用)
        if (!hudData.unrecordedEntities.isEmpty()) {
            sb.append("❓ 【未收录实体日志(未猜测为Boss)】:\n");
            for (String entry : hudData.unrecordedEntities) {
                sb.append("  ").append(entry).append("\n");
            }
        }

        return sb.toString();
    }
}
