package arcadium.clientother.zombies.detector;

import arcadium.clientother.zombies.data.DetectionConfidence;
import arcadium.clientother.zombies.data.LuckyChestState;
import arcadium.clientother.zombies.data.ZombiesHudData;
import arcadium.clientother.zombies.database.AlienArcadiumDatabase;
import arcadium.clientother.zombies.database.DeadEndDatabase;

public class LuckyChestDetector {

    public static void onChatMessage(String cleanText, ZombiesHudData data) {
        String lower = cleanText.toLowerCase();
        if (lower.contains("lucky chest has moved to") || cleanText.contains("幸运箱已移动") || cleanText.contains("幸运箱移动到") || cleanText.contains("幸运宝箱")) {
            String room = extractRoomFromMessage(cleanText);
            data.luckyChest.currentRoom = room;
            data.luckyChest.active = true;
            data.luckyChest.confidence = DetectionConfidence.CONFIRMED;
        }
    }

    public static void update(ZombiesHudData data) {
        if (!data.inZombiesGame) return;

        LuckyChestState chest = data.luckyChest;
        chest.map = data.map;

        switch (data.map) {
            case DEAD_END:
                chest.candidateRooms = DeadEndDatabase.LUCKY_CHEST_ROOMS;
                break;
            case ALIEN_ARCADIUM:
                chest.currentRoom = "Roller Coaster"; // AA 固定在过山车
                chest.availableWeaponPool = AlienArcadiumDatabase.LUCKY_CHEST_WEAPONS;
                break;
            default:
                break;
        }
    }

    private static String extractRoomFromMessage(String msg) {
        // e.g. "The Lucky Chest has moved to the Gallery!"
        if (msg.contains("moved to the ")) {
            String sub = msg.substring(msg.indexOf("moved to the ") + 13);
            return sub.replace("!", "").trim();
        } else if (msg.contains("moved to ")) {
            String sub = msg.substring(msg.indexOf("moved to ") + 9);
            return sub.replace("!", "").trim();
        } else if (msg.contains("移动到")) {
            String sub = msg.substring(msg.indexOf("移动到") + 3);
            return sub.replace("！", "").replace("!", "").trim();
        } else if (msg.contains("移动至")) {
            String sub = msg.substring(msg.indexOf("移动至") + 3);
            return sub.replace("！", "").replace("!", "").trim();
        }
        return "Unknown";
    }
}
