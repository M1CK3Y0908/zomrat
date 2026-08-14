package arcadium.clientother.zombies.detector;

import arcadium.clientother.zombies.data.ZombiesHudData;
import arcadium.clientother.zombies.data.ZombiesMap;
import arcadium.clientother.zombies.database.PrisonDatabase;
import net.minecraft.client.Minecraft;

public class MechanicAndHazardTracker {
    private static final Minecraft mc = Minecraft.getMinecraft();

    public static void onChatMessage(String cleanText, ZombiesHudData data) {
        if (cleanText.contains("The Power has been turned on") || cleanText.contains("电力已开启")) {
            data.mapSpecial.powerActive = true;
        } else if (cleanText.contains("The Helicopter is arriving") || cleanText.contains("直升机")) {
            data.mapSpecial.escapeStarted = true;
            data.mapSpecial.escapeTimerSeconds = 60;
        }
    }

    public static void update(ZombiesHudData data) {
        if (!data.inZombiesGame) return;

        // 1. Bad Blood 暴雨天气检测
        if (data.map == ZombiesMap.BAD_BLOOD && mc.theWorld != null) {
            data.mapSpecial.isRaining = mc.theWorld.isRaining();
        }

        // 2. Prison 危险区域 (Hazard Zone)
        if (data.map == ZombiesMap.PRISON) {
            if (!data.mapSpecial.hazardZones.contains(PrisonDatabase.THE_DEEP_HAZARD)) {
                data.mapSpecial.hazardZones.add(PrisonDatabase.THE_DEEP_HAZARD);
            }
        }
    }
}
