package arcadium.clientother.zombies.detector;

import arcadium.clientother.util.ZombiesInfoHelper;
import arcadium.clientother.zombies.data.ZombiesHudData;
import arcadium.clientother.zombies.data.ZombiesMap;
import arcadium.clientother.zombies.database.AlienArcadiumDatabase;
import arcadium.clientother.zombies.database.BadBloodDatabase;
import arcadium.clientother.zombies.database.DeadEndDatabase;
import arcadium.clientother.zombies.database.PrisonDatabase;
import arcadium.clientother.zombies.util.LanguageUtils;
import net.minecraft.client.Minecraft;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class MapAndRoundDetector {
    private static final Minecraft mc = Minecraft.getMinecraft();
    private static final Pattern NUM_PATTERN = Pattern.compile("\\d+");

    public static void detect(ZombiesHudData data) {
        if (mc.theWorld == null || mc.thePlayer == null) {
            data.inZombiesGame = false;
            data.map = ZombiesMap.UNKNOWN;
            return;
        }

        // 1. 最高优先级：(0, 72, 12) 方块特征判定 (ShowSpawnTime 确定性算法)
        ZombiesMap blockMap = LanguageUtils.getMap();
        if (blockMap != ZombiesMap.UNKNOWN) {
            data.map = blockMap;
            data.maxRounds = blockMap.getMaxRounds();
            data.inZombiesGame = true;
        }

        ZombiesInfoHelper.GameInfo info = ZombiesInfoHelper.parse();
        if (info == null) {
            if (blockMap == ZombiesMap.UNKNOWN) {
                data.inZombiesGame = false;
            }
            return;
        }

        data.inZombiesGame = true;
        data.difficulty = info.difficulty.isEmpty() ? "Normal" : info.difficulty;
        data.gameTime = info.time;
        data.currentRoom = info.area;

        // 2. 解析 Round 编号 (正则提取数字，完美兼容 "Round 7", "回合: 7", "第 7 波" 等)
        if (!info.round.isEmpty()) {
            Matcher m = NUM_PATTERN.matcher(info.round);
            if (m.find()) {
                try {
                    data.currentRound = Integer.parseInt(m.group());
                    arcadium.clientother.zombies.spawntimes.SpawnTimesTracker.getInstance().onRoundUpdate(data.currentRound);
                    arcadium.clientother.zombies.features.AlienSpawnOrderTracker.getInstance().onRoundUpdate(data.currentRound);
                    arcadium.clientother.zombies.speedrun.SpeedrunTimerTracker.getInstance().onRoundUpdate(data.currentRound);
                } catch (Exception ignored) {
                    data.currentRound = 0;
                }
            }
        }

        // 2. 解析剩余僵尸数量 (正则提取数字)
        if (!info.zombiesLeft.isEmpty()) {
            Matcher m = NUM_PATTERN.matcher(info.zombiesLeft);
            if (m.find()) {
                try {
                    data.zombiesLeft = Integer.parseInt(m.group());
                } catch (Exception ignored) {
                    data.zombiesLeft = 0;
                }
            }
        }

        // 3. 基于当前房间 / 区域名精准识别地图 (中英文双语房间比对)
        String room = info.area.trim();
        if (!room.isEmpty()) {
            if (DeadEndDatabase.ROOMS.stream().anyMatch(r -> r.equalsIgnoreCase(room) || room.toLowerCase().contains(r.toLowerCase()))) {
                data.map = ZombiesMap.DEAD_END;
                data.maxRounds = DeadEndDatabase.MAX_ROUNDS;
            } else if (BadBloodDatabase.ROOMS.stream().anyMatch(r -> r.equalsIgnoreCase(room) || room.toLowerCase().contains(r.toLowerCase()))) {
                data.map = ZombiesMap.BAD_BLOOD;
                data.maxRounds = BadBloodDatabase.MAX_ROUNDS;
            } else if (AlienArcadiumDatabase.ROOMS.stream().anyMatch(r -> r.equalsIgnoreCase(room) || room.toLowerCase().contains(r.toLowerCase()))) {
                data.map = ZombiesMap.ALIEN_ARCADIUM;
                data.maxRounds = AlienArcadiumDatabase.MAX_ROUNDS;
            } else if (PrisonDatabase.ROOMS.stream().anyMatch(r -> r.equalsIgnoreCase(room) || room.toLowerCase().contains(r.toLowerCase()))) {
                data.map = ZombiesMap.PRISON;
                data.maxRounds = PrisonDatabase.MAX_ROUNDS;
            }
        }

        // 4. Fallback: 如果通过房间未能匹配，根据当前 Round 判断
        if (data.map == ZombiesMap.UNKNOWN) {
            if (data.currentRound > 30) {
                data.map = ZombiesMap.ALIEN_ARCADIUM;
                data.maxRounds = AlienArcadiumDatabase.MAX_ROUNDS;
            }
        }
    }
}
