package arcadium.clientother.zombies.util;

import arcadium.clientother.zombies.data.ZombiesMap;
import net.minecraft.block.Block;
import net.minecraft.block.state.IBlockState;
import net.minecraft.client.Minecraft;
import net.minecraft.util.BlockPos;
import net.minecraft.util.StringUtils;
import net.minecraft.world.World;

import java.util.Arrays;
import java.util.List;

public class LanguageUtils {

    public static final List<String> ZOMBIES_LEFT_KEYWORDS = Arrays.asList(
            "Zombies Left", "剩余僵尸", "剩下殭屍數", "Zbývající zombie", "Zombier tilbage",
            "Zombies over", "Zombeja jäljellä", "Zombies restants", "Zombies übrig",
            "Ζόμπι που Απομένουν", "Hátralévő Zombik", "Zombi Rimanenti", "残りゾンビ",
            "남은 좀比", "남은 좀비", "Zombier igjen", "Pozostałe zombi", "Zombies restantes",
            "Zumbis restantes", "Zombi Rămași", "Осталось зомби", "Zombies Restantes",
            "Zombier kvar", "Kalan Zombi", "Залишилося зомбі"
    );

    public static final List<String> ROUND_KEYWORDS = Arrays.asList(
            "Round", "回合", "波次", "第", "kolo", "Runde", "Ronde", "Kierros", "Manche",
            "Γύρος", "Kör", "ラウンド", "라운드", "Runda", "Horda", "Rodada", "Раунд", "Ronda", "Tur"
    );

    /**
     * Hypixel Zombies 100% 确定性特征方块识别算法 (来源于 ShowSpawnTime)
     * 通过直接读取世界坐标 (0, 72, 12) 处的方块材质确定当前对局地图，瞬时且无视语言
     */
    public static ZombiesMap getMap() {
        Minecraft mc = Minecraft.getMinecraft();
        if (mc == null || mc.theWorld == null) {
            return ZombiesMap.UNKNOWN;
        }

        try {
            BlockPos blockPos = new BlockPos(0, 72, 12);
            World world = mc.theWorld;
            IBlockState blockState = world.getBlockState(blockPos);
            if (blockState == null || blockState.getBlock() == null) {
                return ZombiesMap.UNKNOWN;
            }
            Block block = blockState.getBlock();
            String blockName = block.getUnlocalizedName();
            if (blockName == null) return ZombiesMap.UNKNOWN;

            switch (blockName) {
                case "tile.woolCarpet":
                    return ZombiesMap.ALIEN_ARCADIUM;
                case "tile.stonebricksmooth":
                    return ZombiesMap.BAD_BLOOD;
                case "tile.cloth":
                    return ZombiesMap.DEAD_END;
                case "tile.clayHardenedStained":
                    return ZombiesMap.PRISON;
                case "tile.air":
                    return ZombiesMap.THE_LAB;
            }
        } catch (Exception ignored) {}

        return ZombiesMap.UNKNOWN;
    }

    public static boolean isZombiesTitle(String string) {
        if (string == null) return false;
        String clean = StringUtils.stripControlCodes(string).trim().toUpperCase();
        return clean.contains("ZOMBIES") || clean.contains("僵尸") || clean.contains("殭屍") || clean.contains("末日");
    }

    public static boolean isZombiesLeft(String string) {
        if (string == null) return false;
        String clean = StringUtils.stripControlCodes(string).trim();
        if (clean.contains(":")) {
            clean = clean.split(":")[0];
        } else if (clean.contains("：")) {
            clean = clean.split("：")[0];
        }
        String target = clean.trim();
        return ZOMBIES_LEFT_KEYWORDS.stream().anyMatch(k -> k.equalsIgnoreCase(target) || target.toLowerCase().contains(k.toLowerCase()));
    }
}
