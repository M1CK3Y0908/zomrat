package arcadium.clientother.zombies.powerups;

import arcadium.clientother.util.text.ChatUtil;
import arcadium.clientother.zombies.data.ZombiesMap;
import arcadium.clientother.zombies.util.LanguageUtils;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

public class PowerupPatternEngine {
    private static final PowerupPatternEngine INSTANCE = new PowerupPatternEngine();

    public static PowerupPatternEngine getInstance() {
        return INSTANCE;
    }

    // ========================================================
    // Power-Up Wave Matrices (来自 ShowSpawnTime & ZombiesExplorer)
    // ========================================================

    // Max Ammo (全满弹药)
    public static final Integer[] R2_MAX_DE = {2, 8, 12, 16, 21, 26};
    public static final Integer[] R2_MAX_BB = {2, 5, 8, 12, 16, 21, 26};
    public static final Integer[] R3_MAX_DE_BB = {3, 6, 9, 13, 17, 22, 27};
    public static final Integer[] R2_MAX_TL = {2, 8, 12, 16, 21, 26, 31, 36};
    public static final Integer[] R3_MAX_TL = {3, 6, 9, 13, 17, 22, 27, 32, 37};
    public static final Integer[] R2_MAX_PR = {2, 5, 8, 12, 16, 21, 26};
    public static final Integer[] R3_MAX_PR = {3, 6, 9, 13, 17, 22, 27};
    public static final Integer[] R2_MAX_AA = {2, 5, 8, 12, 16, 21, 26, 31, 36, 41, 46, 51, 61, 66, 71, 76, 81, 86, 91, 96};
    public static final Integer[] R3_MAX_AA = {3, 6, 9, 13, 17, 22, 27, 32, 37, 42, 47, 52, 62, 67, 72, 77, 82, 87, 92, 97};

    // Instant Kill (瞬杀)
    public static final Integer[] R2_INS_DE = {2, 8, 11, 14, 17, 23};
    public static final Integer[] R2_INS_BB = {2, 5, 8, 11, 14, 17, 23};
    public static final Integer[] R3_INS_DE_BB = {3, 6, 9, 12, 18, 21, 24};
    public static final Integer[] R2_INS_AA = {2, 5, 8, 11, 14, 17, 20, 23};
    public static final Integer[] R3_INS_AA = {3, 6, 9, 12, 15, 18, 21};
    public static final Integer[] R2_INS_TL = {2, 8, 11, 14, 17, 23};
    public static final Integer[] R3_INS_TL = {3, 6, 9, 12, 18, 21, 24};
    public static final Integer[] R2_INS_PR = {2, 5, 8, 11, 14, 17, 23};
    public static final Integer[] R3_INS_PR = {3, 6, 9, 12, 15, 18, 21, 24};

    // Shopping Spree (大甩卖 - 外星专属)
    public static final Integer[] R5_SS_AA = {5, 15, 45, 55, 65, 75, 85, 95, 105};
    public static final Integer[] R6_SS_AA = {6, 16, 26, 36, 46, 66, 76, 86, 96};
    public static final Integer[] R7_SS_AA = {7, 17, 27, 37, 47, 67, 77, 87, 97};

    private final List<Integer> maxAmmoRounds = new ArrayList<>();
    private final List<Integer> instantKillRounds = new ArrayList<>();
    private final List<Integer> shoppingSpreeRounds = new ArrayList<>();

    public void reset() {
        maxAmmoRounds.clear();
        instantKillRounds.clear();
        shoppingSpreeRounds.clear();
    }

    public synchronized void onPowerupActivated(String powerupName, int round, ZombiesMap map) {
        if (map == null || map == ZombiesMap.UNKNOWN) {
            map = LanguageUtils.getMap();
        }

        String lower = powerupName.toLowerCase();
        if (lower.contains("max") || lower.contains("弹药") || lower.contains("全满")) {
            if (maxAmmoRounds.isEmpty() && (round == 2 || round == 3)) {
                setMaxPattern(round, map);
            }
        } else if (lower.contains("instant") || lower.contains("kill") || lower.contains("瞬杀") || lower.contains("秒杀")) {
            if (instantKillRounds.isEmpty() && (round == 2 || round == 3)) {
                setInsPattern(round, map);
            }
        } else if (lower.contains("shopping") || lower.contains("spree") || lower.contains("甩卖")) {
            if (shoppingSpreeRounds.isEmpty() && (round == 5 || round == 6 || round == 7)) {
                setSSPattern(round);
            }
        }
    }

    public synchronized void setMaxPattern(int startRound, ZombiesMap map) {
        maxAmmoRounds.clear();
        if (map == null) map = LanguageUtils.getMap();
        if (startRound == 2) {
            switch (map) {
                case DEAD_END: Collections.addAll(maxAmmoRounds, R2_MAX_DE); break;
                case BAD_BLOOD: Collections.addAll(maxAmmoRounds, R2_MAX_BB); break;
                case THE_LAB: Collections.addAll(maxAmmoRounds, R2_MAX_TL); break;
                case PRISON: Collections.addAll(maxAmmoRounds, R2_MAX_PR); break;
                case ALIEN_ARCADIUM: Collections.addAll(maxAmmoRounds, R2_MAX_AA); break;
                default: Collections.addAll(maxAmmoRounds, R2_MAX_DE); break;
            }
        } else if (startRound == 3) {
            switch (map) {
                case DEAD_END:
                case BAD_BLOOD: Collections.addAll(maxAmmoRounds, R3_MAX_DE_BB); break;
                case THE_LAB: Collections.addAll(maxAmmoRounds, R3_MAX_TL); break;
                case PRISON: Collections.addAll(maxAmmoRounds, R3_MAX_PR); break;
                case ALIEN_ARCADIUM: Collections.addAll(maxAmmoRounds, R3_MAX_AA); break;
                default: Collections.addAll(maxAmmoRounds, R3_MAX_DE_BB); break;
            }
        }
    }

    public synchronized void setInsPattern(int startRound, ZombiesMap map) {
        instantKillRounds.clear();
        if (map == null) map = LanguageUtils.getMap();
        if (startRound == 2) {
            switch (map) {
                case DEAD_END: Collections.addAll(instantKillRounds, R2_INS_DE); break;
                case BAD_BLOOD: Collections.addAll(instantKillRounds, R2_INS_BB); break;
                case THE_LAB: Collections.addAll(instantKillRounds, R2_INS_TL); break;
                case PRISON: Collections.addAll(instantKillRounds, R2_INS_PR); break;
                case ALIEN_ARCADIUM: Collections.addAll(instantKillRounds, R2_INS_AA); break;
                default: Collections.addAll(instantKillRounds, R2_INS_DE); break;
            }
        } else if (startRound == 3) {
            switch (map) {
                case DEAD_END:
                case BAD_BLOOD: Collections.addAll(instantKillRounds, R3_INS_DE_BB); break;
                case THE_LAB: Collections.addAll(instantKillRounds, R3_INS_TL); break;
                case PRISON: Collections.addAll(instantKillRounds, R3_INS_PR); break;
                case ALIEN_ARCADIUM: Collections.addAll(instantKillRounds, R3_INS_AA); break;
                default: Collections.addAll(instantKillRounds, R3_INS_DE_BB); break;
            }
        }
    }

    public synchronized void setSSPattern(int startRound) {
        shoppingSpreeRounds.clear();
        if (startRound == 5) Collections.addAll(shoppingSpreeRounds, R5_SS_AA);
        else if (startRound == 6) Collections.addAll(shoppingSpreeRounds, R6_SS_AA);
        else if (startRound == 7) Collections.addAll(shoppingSpreeRounds, R7_SS_AA);
    }

    public synchronized int getIncomingPowerups(int currentRound) {
        if (currentRound <= 0) return 0;
        int count = 0;
        if (maxAmmoRounds.contains(currentRound)) count++;
        if (instantKillRounds.contains(currentRound)) count++;
        if (shoppingSpreeRounds.contains(currentRound)) count++;
        return count;
    }

    public synchronized boolean isPatternEmpty() {
        return maxAmmoRounds.isEmpty() && instantKillRounds.isEmpty() && shoppingSpreeRounds.isEmpty();
    }

    public boolean handleCommand(String[] args) {
        if (args.length == 0) {
            ChatUtil.sendFormatted("&7[&aPowerupEngine&7] &f用法: &e.ze &7<ins/max/ss/reset> <2/3/5/6/7>");
            return true;
        }

        String sub = args[0].toLowerCase();
        if (sub.equals("reset")) {
            reset();
            ChatUtil.sendFormatted("&7[&aPowerupEngine&7] &a已重置所有加成预测规律。");
            return true;
        }

        if (args.length < 2) {
            ChatUtil.sendFormatted("&7[&aPowerupEngine&7] &c缺少轮次参数！例如: &e.ze ins 2 &f或 &e.ze max 3");
            return true;
        }

        try {
            int round = Integer.parseInt(args[1]);
            ZombiesMap map = LanguageUtils.getMap();
            switch (sub) {
                case "ins":
                case "instant":
                    setInsPattern(round, map);
                    ChatUtil.sendFormatted("&7[&aPowerupEngine&7] &a已手动设置瞬杀规律为 R" + round + " 起始。");
                    break;
                case "max":
                case "ammo":
                    setMaxPattern(round, map);
                    ChatUtil.sendFormatted("&7[&aPowerupEngine&7] &a已手动设置全满弹药规律为 R" + round + " 起始。");
                    break;
                case "ss":
                case "shopping":
                    setSSPattern(round);
                    ChatUtil.sendFormatted("&7[&aPowerupEngine&7] &a已手动设置大甩卖规律为 R" + round + " 起始。");
                    break;
                default:
                    ChatUtil.sendFormatted("&7[&aPowerupEngine&7] &c未知参数: " + sub);
                    break;
            }
        } catch (NumberFormatException e) {
            ChatUtil.sendFormatted("&7[&aPowerupEngine&7] &c无效的数字: " + args[1]);
        }

        return true;
    }
}
