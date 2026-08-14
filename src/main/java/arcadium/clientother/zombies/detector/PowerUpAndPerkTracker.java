package arcadium.clientother.zombies.detector;

import arcadium.clientother.zombies.data.PowerUpState;
import arcadium.clientother.zombies.data.ZombiesHudData;

import java.util.Iterator;

public class PowerUpAndPerkTracker {

    public static void onChatMessage(String cleanText, ZombiesHudData data) {
        String upper = cleanText.toUpperCase();
        if (upper.contains("INSTANT KILL") || upper.contains("INSTA-KILL") || cleanText.contains("瞬杀") || cleanText.contains("瞬时击杀") || cleanText.contains("秒杀")) {
            addPowerUp(data, "INSTANT_KILL", "瞬杀 (Instant Kill)", 10);
        } else if (upper.contains("MAX AMMO") || cleanText.contains("满弹药") || cleanText.contains("弹药补满") || cleanText.contains("最大弹药")) {
            addPowerUp(data, "MAX_AMMO", "满弹药 (Max Ammo)", 3);
        } else if (upper.contains("DOUBLE GOLD") || cleanText.contains("双倍金币") || cleanText.contains("双倍金钱")) {
            addPowerUp(data, "DOUBLE_GOLD", "双倍金币 (Double Gold)", 30);
        } else if (upper.contains("SHOPPING SPREE") || cleanText.contains("大减价") || cleanText.contains("大甩卖") || cleanText.contains("疯狂购物")) {
            addPowerUp(data, "SHOPPING_SPREE", "大减价甩卖 (Shopping Spree)", 20);
        } else if (upper.contains("CARPENTER") || cleanText.contains("木匠") || cleanText.contains("修窗") || cleanText.contains("全图修窗")) {
            addPowerUp(data, "CARPENTER", "全图修窗 (Carpenter)", 3);
        } else if (upper.contains("BONUS GOLD") || cleanText.contains("奖励金币") || cleanText.contains("额外金币") || cleanText.contains("全队金币")) {
            addPowerUp(data, "BONUS_GOLD", "全队奖励金币 (Bonus Gold)", 3);
        }
    }

    private static void addPowerUp(ZombiesHudData data, String type, String name, int durationSec) {
        synchronized (data.activePowerUps) {
            // Remove existing of same type to refresh
            data.activePowerUps.removeIf(p -> p.type.equalsIgnoreCase(type));
            PowerUpState p = new PowerUpState(type, name, durationSec);
            p.active = true;
            data.activePowerUps.add(p);
        }
    }

    public static void updateTick(ZombiesHudData data) {
        synchronized (data.activePowerUps) {
            Iterator<PowerUpState> it = data.activePowerUps.iterator();
            while (it.hasNext()) {
                PowerUpState p = it.next();
                if (p.totalDurationSeconds > 0) {
                    p.remainingSeconds--;
                    if (p.remainingSeconds <= 0) {
                        it.remove();
                    }
                }
            }
        }
    }
}
