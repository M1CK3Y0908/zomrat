package arcadium.clientmisc.aiassistant;

import arcadium.clientmisc.event.EventTarget;
import arcadium.clientmisc.event.impl.PacketEvent;
import arcadium.clientmisc.event.types.EventType;
import arcadium.clientother.util.ZombiesInfoHelper;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.Entity;
import net.minecraft.entity.monster.*;
import net.minecraft.entity.boss.EntityWither;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.network.play.server.S02PacketChat;
import net.minecraft.util.StringUtils;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class AiGameTracker {
    private static final Minecraft mc = Minecraft.getMinecraft();
    private static final List<String> recentEvents = Collections.synchronizedList(new ArrayList<>());
    private static final int MAX_EVENTS = 6;

    public static void addEvent(String eventText) {
        synchronized (recentEvents) {
            recentEvents.add(eventText);
            while (recentEvents.size() > MAX_EVENTS) {
                recentEvents.remove(0);
            }
        }
    }

    public static List<String> getRecentEvents() {
        synchronized (recentEvents) {
            return new ArrayList<>(recentEvents);
        }
    }

    @EventTarget
    public void onPacket(PacketEvent event) {
        if (event.getType() == EventType.RECEIVE && event.getPacket() instanceof S02PacketChat) {
            S02PacketChat packet = (S02PacketChat) event.getPacket();
            if (packet.getChatComponent() != null) {
                String raw = packet.getChatComponent().getUnformattedText();
                String clean = StringUtils.stripControlCodes(raw).trim();
                if (clean.isEmpty()) return;

                // Match Hypixel Zombies specific game alerts and dynamics
                if (clean.contains("The Power has been turned on") || clean.contains("电力已开启")) {
                    addEvent("⚡ 电力已开启 (Power ON)");
                } else if (clean.contains("The Lucky Chest has moved to") || clean.contains("幸运箱已移动")) {
                    addEvent("🎁 " + clean);
                } else if (clean.contains("was knocked down!") || clean.contains("倒地了")) {
                    addEvent("🚨 " + clean);
                } else if (clean.contains("was revived by") || clean.contains("已被复活")) {
                    addEvent("💖 " + clean);
                } else if (clean.contains("INSTANT KILL") || clean.contains("瞬杀")) {
                    addEvent("⚡ 触发道具: 秒杀 (Instant Kill)");
                } else if (clean.contains("MAX AMMO") || clean.contains("满弹药")) {
                    addEvent("📦 触发道具: 满弹药 (Max Ammo)");
                } else if (clean.contains("DOUBLE GOLD") || clean.contains("双倍金币")) {
                    addEvent("💰 触发道具: 双倍金币 (Double Gold)");
                } else if (clean.contains("CARPENTER") || clean.contains("木匠")) {
                    addEvent("🔨 触发道具: 自动修复全图窗口 (Carpenter)");
                } else if (clean.contains("FIRE SALE")) {
                    addEvent("🔥 触发道具: 幸运箱降价大甩卖 (Fire Sale)");
                } else if (clean.contains("BONUS GOLD")) {
                    addEvent("💎 触发道具: 额外奖励金币 (Bonus Gold)");
                } else if (clean.startsWith("Round ") || clean.contains("Round ") && clean.contains("starting in")) {
                    addEvent("🔔 回合变动: " + clean);
                } else if (clean.contains("Game Over") || clean.contains("Defeat") || clean.contains("Victory") || clean.contains("All players died")) {
                    addEvent("🏁 对局结算: " + clean);
                }
            }
        }
    }

    public static String getThreatSummary() {
        if (mc.thePlayer == null || mc.theWorld == null) {
            return "无（未在对局中）";
        }

        int nearbyZombies = 0;
        int babyZombies = 0;
        int pigZombies = 0;
        int slimes = 0;
        int guardians = 0;
        int bosses = 0;
        double closestDist = Double.MAX_VALUE;

        for (Entity entity : mc.theWorld.loadedEntityList) {
            if (entity == null || entity == mc.thePlayer) continue;
            double dist = mc.thePlayer.getDistanceToEntity(entity);

            if (dist <= 25.0) {
                if (entity instanceof EntityZombie) {
                    nearbyZombies++;
                    if (((EntityZombie) entity).isChild()) {
                        babyZombies++;
                    }
                    if (dist < closestDist) closestDist = dist;
                } else if (entity instanceof EntityPigZombie) {
                    nearbyZombies++;
                    pigZombies++;
                    if (dist < closestDist) closestDist = dist;
                } else if (entity instanceof EntitySlime || entity instanceof EntityMagmaCube) {
                    slimes++;
                    if (dist < closestDist) closestDist = dist;
                } else if (entity instanceof EntityGuardian) {
                    guardians++;
                    if (dist < closestDist) closestDist = dist;
                } else if (entity instanceof EntityGiantZombie || entity instanceof EntityWither) {
                    bosses++;
                    if (dist < closestDist) closestDist = dist;
                }
            }
        }

        StringBuilder sb = new StringBuilder();
        arcadium.clientother.zombies.data.IndicatorTarget primary = arcadium.clientother.zombies.engine.ZombiesDetectionEngine.getInstance().getPrimaryTarget();
        if (primary != null) {
            sb.append(String.format("🎯【首要高危锁定】%s [%s] - 距离: %.1f格, 血量: %.0f/%.0f | ",
                    primary.displayName, primary.threat.getDisplayName(), primary.distance, primary.health, primary.maxHealth));
        }

        sb.append(String.format("25格内僵尸数量: %d只", nearbyZombies));
        if (closestDist < 999.0) {
            sb.append(String.format(", 最近威胁距离: %.1f格", closestDist));
        }
        if (babyZombies > 0) sb.append(String.format(", ⚠️小僵尸(极速): %d只", babyZombies));
        if (bosses > 0) sb.append(String.format(", ☠️Boss/巨型实体: %d只", bosses));
        if (pigZombies > 0) sb.append(String.format(", 猪人: %d只", pigZombies));
        if (slimes > 0) sb.append(String.format(", 岩浆怪/史莱姆: %d只", slimes));
        if (guardians > 0) sb.append(String.format(", 守卫者: %d只", guardians));

        return sb.toString();
    }

    public static String getTeammatesSummary() {
        if (mc.thePlayer == null || mc.theWorld == null) {
            return "无队友数据";
        }

        StringBuilder sb = new StringBuilder();
        int count = 0;
        for (EntityPlayer player : mc.theWorld.playerEntities) {
            if (player == null || player == mc.thePlayer) continue;
            double dist = mc.thePlayer.getDistanceToEntity(player);
            float hp = player.getHealth();
            boolean isDowned = hp <= 0.0f || player.isSneaking(); // downed indicator in zombies

            sb.append(String.format("- 队友 %s: 距离=%.1f格, 血量=%.1f/%.1f%s\n",
                    player.getName(), dist, hp, player.getMaxHealth(), isDowned ? " (🚨可能倒地/急需救援)" : " (正常)"));
            count++;
        }

        if (count == 0) {
            return "当前周围无同队玩家 (可能单人对局或队友距离较远)";
        }
        return sb.toString();
    }
}
