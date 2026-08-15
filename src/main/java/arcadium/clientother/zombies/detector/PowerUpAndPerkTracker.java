package arcadium.clientother.zombies.detector;

import arcadium.clientother.zombies.data.PowerUpState;
import arcadium.clientother.zombies.data.ZombiesHudData;
import net.minecraft.entity.boss.BossStatus;
import net.minecraft.util.StringUtils;

import java.util.Iterator;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class PowerUpAndPerkTracker {
    private static final Pattern TIME_PATTERN = Pattern.compile("(?i)(?:0:)?(\\d+)");

    public static void onChatMessage(String cleanText, ZombiesHudData data) {
        String upper = cleanText.toUpperCase();
        if (upper.contains("INSTANT KILL") || upper.contains("INSTA-KILL") || cleanText.contains("瞬杀") || cleanText.contains("瞬时击杀") || cleanText.contains("秒杀")) {
            addPowerUp(data, "INSTANT_KILL", "Instant Kill", 10);
        } else if (upper.contains("MAX AMMO") || cleanText.contains("满弹药") || cleanText.contains("弹药补满") || cleanText.contains("最大弹药")) {
            addPowerUp(data, "MAX_AMMO", "Max Ammo", 3);
        } else if (upper.contains("DOUBLE GOLD") || cleanText.contains("双倍金币") || cleanText.contains("双倍金钱")) {
            addPowerUp(data, "DOUBLE_GOLD", "Double Gold", 30);
        } else if (upper.contains("SHOPPING SPREE") || cleanText.contains("大减价") || cleanText.contains("大甩卖") || cleanText.contains("疯狂购物")) {
            addPowerUp(data, "SHOPPING_SPREE", "Shopping Spree", 20);
        } else if (upper.contains("CARPENTER") || cleanText.contains("木匠") || cleanText.contains("修窗") || cleanText.contains("全图修窗")) {
            addPowerUp(data, "CARPENTER", "Carpenter", 3);
        } else if (upper.contains("BONUS GOLD") || cleanText.contains("奖励金币") || cleanText.contains("额外金币") || cleanText.contains("全队金币")) {
            addPowerUp(data, "BONUS_GOLD", "Bonus Gold", 3);
        }
    }

    public static void addPowerUp(ZombiesHudData data, String type, String name, int durationSec) {
        synchronized (data.activePowerUps) {
            // Remove existing of same type to refresh
            data.activePowerUps.removeIf(p -> p.type.equalsIgnoreCase(type));
            PowerUpState p = new PowerUpState(type, name, durationSec);
            data.activePowerUps.add(p);
        }
    }

    public static void update(ZombiesHudData data) {
        // 1. 同步 Hypixel BossStatus 栏中的 Power-Up (若首次出现则记录时间戳)
        if (BossStatus.bossName != null && BossStatus.statusBarTime > 0) {
            String unformatted = StringUtils.stripControlCodes(BossStatus.bossName).trim();
            String upper = unformatted.toUpperCase();

            if (upper.contains("INSTA-KILL") || upper.contains("INSTANT KILL") || upper.contains("DOUBLE GOLD")
                    || upper.contains("SHOPPING SPREE") || upper.contains("MAX AMMO") || upper.contains("CARPENTER")
                    || upper.contains("BONUS GOLD") || upper.contains("瞬杀") || upper.contains("双倍")
                    || upper.contains("满弹药") || upper.contains("大甩卖") || upper.contains("木匠")) {

                String type = resolvePowerUpType(upper);
                String name = resolvePowerUpName(type);
                int parsedSec = parseSeconds(unformatted, getDefaultDuration(type));

                synchronized (data.activePowerUps) {
                    boolean found = false;
                    for (PowerUpState p : data.activePowerUps) {
                        if (p.type.equalsIgnoreCase(type)) {
                            found = true;
                            // 如果服务器给出了新时间且相差较大，进行微调
                            long currentRemSec = (int) Math.ceil(p.getRemainingMs() / 1000.0);
                            if (Math.abs(currentRemSec - parsedSec) > 2 && parsedSec > 0) {
                                p.refreshTimer(parsedSec);
                            }
                            break;
                        }
                    }
                    if (!found && parsedSec > 0) {
                        PowerUpState p = new PowerUpState(type, name, parsedSec);
                        data.activePowerUps.add(p);
                    }
                }
            }
        }

        // 2. 清理所有过期道具
        synchronized (data.activePowerUps) {
            Iterator<PowerUpState> it = data.activePowerUps.iterator();
            while (it.hasNext()) {
                PowerUpState p = it.next();
                if (p.isExpired()) {
                    it.remove();
                }
            }
        }
    }

    public static void updateTick(ZombiesHudData data) {
        update(data);
    }

    private static String resolvePowerUpType(String text) {
        if (text.contains("INSTA") || text.contains("瞬杀") || text.contains("秒杀")) return "INSTANT_KILL";
        if (text.contains("DOUBLE") || text.contains("双倍")) return "DOUBLE_GOLD";
        if (text.contains("SHOPPING") || text.contains("SPREE") || text.contains("甩卖") || text.contains("减价")) return "SHOPPING_SPREE";
        if (text.contains("AMMO") || text.contains("弹药")) return "MAX_AMMO";
        if (text.contains("CARPENTER") || text.contains("木匠") || text.contains("修窗")) return "CARPENTER";
        if (text.contains("BONUS") || text.contains("奖励")) return "BONUS_GOLD";
        return "POWER_UP";
    }

    private static String resolvePowerUpName(String type) {
        switch (type) {
            case "INSTANT_KILL": return "Instant Kill";
            case "DOUBLE_GOLD": return "Double Gold";
            case "SHOPPING_SPREE": return "Shopping Spree";
            case "MAX_AMMO": return "Max Ammo";
            case "CARPENTER": return "Carpenter";
            case "BONUS_GOLD": return "Bonus Gold";
            default: return "Power-Up";
        }
    }

    private static int getDefaultDuration(String type) {
        switch (type) {
            case "INSTANT_KILL": return 10;
            case "DOUBLE_GOLD": return 30;
            case "SHOPPING_SPREE": return 20;
            case "MAX_AMMO":
            case "CARPENTER":
            case "BONUS_GOLD": return 3;
            default: return 10;
        }
    }

    private static int parseSeconds(String text, int fallback) {
        if (text.contains(":")) {
            String[] parts = text.split(":");
            if (parts.length >= 2) {
                try {
                    String secPart = parts[parts.length - 1].replaceAll("[^0-9]", "").trim();
                    if (!secPart.isEmpty()) {
                        return Integer.parseInt(secPart);
                    }
                } catch (Exception ignored) {}
            }
        }
        Matcher m = TIME_PATTERN.matcher(text);
        if (m.find()) {
            try {
                return Integer.parseInt(m.group(1));
            } catch (Exception ignored) {}
        }
        return fallback;
    }
}
