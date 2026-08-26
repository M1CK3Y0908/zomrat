package arcadium.clientother.zombies.detector;

import arcadium.clientother.zombies.data.DetectionConfidence;
import arcadium.clientother.zombies.data.LuckyChestState;
import arcadium.clientother.zombies.data.ZombiesHudData;
import arcadium.clientother.zombies.data.ZombiesMap;
import arcadium.clientother.zombies.database.AlienArcadiumDatabase;
import arcadium.clientother.zombies.database.DeadEndDatabase;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.Entity;
import net.minecraft.entity.item.EntityArmorStand;
import net.minecraft.util.StringUtils;
import net.minecraft.util.Vec3;

import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;

public class LuckyChestDetector {
    private static final Minecraft mc = Minecraft.getMinecraft();

    // Map Room Coordinates Lookup Table
    private static final Map<String, Vec3> ROOM_COORDS = new HashMap<>();

    static {
        // Dead End
        ROOM_COORDS.put("Gallery", new Vec3(-14.5, 69.0, -15.5));
        ROOM_COORDS.put("画廊", new Vec3(-14.5, 69.0, -15.5));
        ROOM_COORDS.put("Office", new Vec3(-13.5, 70.0, -47.5));
        ROOM_COORDS.put("办公室", new Vec3(-13.5, 70.0, -47.5));
        ROOM_COORDS.put("Hotel", new Vec3(-51.5, 70.0, -64.5));
        ROOM_COORDS.put("旅馆", new Vec3(-51.5, 70.0, -64.5));
        ROOM_COORDS.put("酒店", new Vec3(-51.5, 70.0, -64.5));
        ROOM_COORDS.put("Apartments", new Vec3(-48.5, 70.0, -19.5));
        ROOM_COORDS.put("公寓", new Vec3(-48.5, 70.0, -19.5));
        ROOM_COORDS.put("Power Station", new Vec3(-2.5, 65.0, -31.5));
        ROOM_COORDS.put("发电站", new Vec3(-2.5, 65.0, -31.5));
        ROOM_COORDS.put("电力站", new Vec3(-2.5, 65.0, -31.5));

        // Bad Blood
        ROOM_COORDS.put("Mansion", new Vec3(18.5, 69.0, -22.5));
        ROOM_COORDS.put("豪宅", new Vec3(18.5, 69.0, -22.5));
        ROOM_COORDS.put("Dungeon", new Vec3(5.5, 63.0, -32.5));
        ROOM_COORDS.put("地牢", new Vec3(5.5, 63.0, -32.5));
        ROOM_COORDS.put("Crypt", new Vec3(45.5, 63.0, -12.5));
        ROOM_COORDS.put("地穴", new Vec3(45.5, 63.0, -12.5));
        ROOM_COORDS.put("Balcony", new Vec3(42.5, 76.0, -45.5));
        ROOM_COORDS.put("阳台", new Vec3(42.5, 76.0, -45.5));
        ROOM_COORDS.put("Great Hall", new Vec3(55.5, 69.0, -55.5));
        ROOM_COORDS.put("大厅", new Vec3(55.5, 69.0, -55.5));
        ROOM_COORDS.put("Graveyard", new Vec3(35.5, 69.0, -85.5));
        ROOM_COORDS.put("墓地", new Vec3(35.5, 69.0, -85.5));

        // Alien Arcadium
        ROOM_COORDS.put("Roller Coaster", new Vec3(17.5, 68.0, -28.5));
        ROOM_COORDS.put("过山车", new Vec3(17.5, 68.0, -28.5));
    }

    public static void onChatMessage(String cleanText, ZombiesHudData data) {
        String lower = cleanText.toLowerCase();
        if (lower.contains("lucky chest has moved to") || cleanText.contains("幸运箱已移动") || cleanText.contains("幸运箱移动到") || cleanText.contains("幸运宝箱已移动") || cleanText.contains("神秘箱已移动")) {
            String room = extractRoomFromMessage(cleanText);
            if (!room.isEmpty() && !room.equalsIgnoreCase("Unknown")) {
                data.luckyChest.currentRoom = room;
                data.luckyChest.active = true;
                data.luckyChest.confidence = DetectionConfidence.CONFIRMED;

                Vec3 preset = findPresetCoord(room);
                if (preset != null) {
                    data.luckyChest.position = preset;
                }
            }
        }
    }

    public static void update(ZombiesHudData data) {
        if (!data.inZombiesGame || mc.theWorld == null || mc.thePlayer == null) return;

        LuckyChestState chest = data.luckyChest;
        chest.map = data.map;

        // 1. 初始化默认房间与状态
        if (!chest.active || chest.currentRoom.isEmpty() || chest.currentRoom.equals("未知")) {
            switch (data.map) {
                case DEAD_END:
                    chest.currentRoom = "Gallery"; // 默认初始画廊
                    chest.candidateRooms = DeadEndDatabase.LUCKY_CHEST_ROOMS;
                    chest.active = true;
                    chest.position = ROOM_COORDS.get("Gallery");
                    break;
                case BAD_BLOOD:
                    chest.currentRoom = "Mansion"; // 默认初始豪宅
                    chest.candidateRooms = Arrays.asList("Mansion", "Dungeon", "Crypt", "Balcony", "Great Hall", "Graveyard");
                    chest.active = true;
                    chest.position = ROOM_COORDS.get("Mansion");
                    break;
                case ALIEN_ARCADIUM:
                    chest.currentRoom = "Roller Coaster"; // 固定过山车
                    chest.candidateRooms = Arrays.asList("Roller Coaster");
                    chest.availableWeaponPool = AlienArcadiumDatabase.LUCKY_CHEST_WEAPONS;
                    chest.active = true;
                    chest.position = ROOM_COORDS.get("Roller Coaster");
                    break;
                default:
                    chest.active = true;
                    break;
            }
        }

        // 2. 世界实体实时扫描 (ArmorStand 悬浮字精准捕获)
        boolean foundWorldEntity = false;
        for (Entity entity : mc.theWorld.loadedEntityList) {
            if (entity instanceof EntityArmorStand) {
                String customName = entity.getCustomNameTag();
                if (customName != null && !customName.trim().isEmpty()) {
                    String clean = StringUtils.stripControlCodes(customName).toLowerCase().trim();
                    if (clean.contains("lucky chest") || clean.contains("mystery box")
                            || clean.contains("500 gold") || clean.contains("1000 gold")
                            || clean.contains("open chest") || clean.contains("幸运箱")
                            || clean.contains("幸运宝箱") || clean.contains("神秘箱")) {
                        chest.position = new Vec3(entity.posX, entity.posY, entity.posZ);
                        chest.active = true;
                        chest.confidence = DetectionConfidence.CONFIRMED;
                        foundWorldEntity = true;

                        // 根据坐标反查匹配最接近的房间
                        String matchedRoom = findNearestRoom(entity.posX, entity.posZ, data.map);
                        if (matchedRoom != null) {
                            chest.currentRoom = matchedRoom;
                        }
                        break;
                    }
                }
            }
        }

        // 3. 如果实体暂未扫描到，但已有 currentRoom，同步预设坐标
        if (!foundWorldEntity && chest.position == null && !chest.currentRoom.isEmpty()) {
            Vec3 preset = findPresetCoord(chest.currentRoom);
            if (preset != null) {
                chest.position = preset;
            }
        }

        // 4. 实时计算到玩家的距离与相对偏角
        if (chest.position != null) {
            double pX = mc.thePlayer.posX;
            double pZ = mc.thePlayer.posZ;
            chest.distance = mc.thePlayer.getDistance(chest.position.xCoord, chest.position.yCoord, chest.position.zCoord);
            chest.horizontalAngle = AngleUtil.getHorizontalAngle(mc.thePlayer, chest.position.xCoord, chest.position.zCoord);
        } else {
            chest.distance = -1.0;
            chest.horizontalAngle = 0.0;
        }
    }

    private static Vec3 findPresetCoord(String room) {
        if (room == null) return null;
        for (Map.Entry<String, Vec3> entry : ROOM_COORDS.entrySet()) {
            if (entry.getKey().equalsIgnoreCase(room) || room.toLowerCase().contains(entry.getKey().toLowerCase())) {
                return entry.getValue();
            }
        }
        return null;
    }

    private static String findNearestRoom(double x, double z, ZombiesMap map) {
        String bestRoom = null;
        double minDistanceSq = Double.MAX_VALUE;

        for (Map.Entry<String, Vec3> entry : ROOM_COORDS.entrySet()) {
            Vec3 vec = entry.getValue();
            double dx = vec.xCoord - x;
            double dz = vec.zCoord - z;
            double distSq = dx * dx + dz * dz;
            if (distSq < minDistanceSq && distSq < 900.0) { // 30格内
                minDistanceSq = distSq;
                bestRoom = entry.getKey();
            }
        }
        return bestRoom;
    }

    private static String extractRoomFromMessage(String msg) {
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
