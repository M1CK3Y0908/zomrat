package dev.m1ckey.zombies.game.zombies.rule;

import dev.m1ckey.zombies.game.EntitySignature;

/**
 * Boss recognition corpus, preserving every English and Chinese literal and the original evaluation
 * order (the order decides two documented quirks: {@code inferno} wins over
 * {@code inferno pigman}, and a big slime has no specific id and resolves to {@code UNKNOWN_BOSS}).
 */
public final class BossRules {

    public static final String UNKNOWN_BOSS = "UNKNOWN_BOSS";

    private BossRules() {
    }

    /** @return the boss id, or null when the entity is not a boss */
    public static String detect(String cleanName, RuleContext context) {
        String lower = Rule.lower(cleanName);
        if (!isBoss(lower, context)) {
            return null;
        }
        return resolveId(lower, context);
    }

    static boolean isBoss(String lower, RuleContext context) {
        if (lower.contains("world ender") || lower.contains("终焉灭世者")) {
            return true;
        }
        if ((lower.contains("bombie") || lower.contains("自爆僵尸王"))
                && !lower.contains("li'l") && !lower.contains("lil") && !lower.contains("迷你")) {
            return true;
        }
        if (lower.contains("inferno") || lower.contains("炼狱")) {
            return true;
        }
        if (lower.contains("broodmother") || lower.contains("母巢守护者")) {
            return true;
        }
        if (lower.contains("king slime") || lower.contains("史莱姆王")) {
            return true;
        }
        if ((lower.contains("wither") || lower.contains("凋灵"))
                && !lower.contains("skeleton") && !lower.contains("zombie")
                && !lower.contains("骷髅") && !lower.contains("僵尸")) {
            return true;
        }
        if ((lower.contains("herobrine") || lower.contains("恶灵领主"))
                && !lower.contains("minion") && !lower.contains("随从")) {
            return true;
        }
        if (lower.contains("warden") || lower.contains("典狱长")) {
            return true;
        }
        if (lower.contains("corrupted pigman") || lower.contains("corrupeted pigman")
                || lower.contains("堕落腐化猪人") || lower.contains("堕落猪人")) {
            return true;
        }
        if ((lower.contains("angry prisoner") || lower.contains("暴怒囚犯"))
                && !lower.contains("minion") && !lower.contains("follower")
                && !lower.contains("随从") && !lower.contains("信徒")) {
            return true;
        }
        if (lower.contains("the old one") || lower.contains("古老者")) {
            return true;
        }
        if (lower.contains("rainbow giant") || lower.contains("彩虹巨人")) {
            return true;
        }
        if (context.signature == EntitySignature.GIANT_ZOMBIE || context.signature == EntitySignature.WITHER) {
            return true;
        }
        return context.signature == EntitySignature.SLIME && context.bigSlime;
    }

    static String resolveId(String lower, RuleContext context) {
        if (lower.contains("world ender") || lower.contains("终焉灭世者")) {
            return "WORLD_ENDER";
        }
        if (lower.contains("broodmother") || lower.contains("母巢守护者")) {
            return "BROODMOTHER";
        }
        if (lower.contains("inferno") || lower.contains("炼狱")) {
            return "INFERNO";
        }
        if (lower.contains("bombie") || lower.contains("自爆僵尸王")) {
            return "BOMBIE";
        }
        if (lower.contains("herobrine") || lower.contains("恶灵领主")) {
            return "HEROBRINE";
        }
        if (lower.contains("wither") || lower.contains("凋灵")) {
            return "WITHER";
        }
        if (lower.contains("king slime") || lower.contains("史莱姆王")) {
            return "KING_SLIME";
        }
        if (lower.contains("warden") || lower.contains("典狱长")) {
            return "THE_WARDEN";
        }
        if (lower.contains("corrupted pigman") || lower.contains("堕落腐化猪人") || lower.contains("堕落猪人")) {
            return "CORRUPTED_PIGMAN";
        }
        if (lower.contains("angry prisoner") || lower.contains("暴怒囚犯")) {
            return "ANGRY_PRISONER";
        }
        if (lower.contains("rainbow giant") || lower.contains("彩虹巨人")) {
            return "RAINBOW_GIANT";
        }
        if (lower.contains("the old one") || lower.contains("古老者")) {
            return "THE_OLD_ONE";
        }
        if (context.signature == EntitySignature.GIANT_ZOMBIE) {
            return "GIANT_BOSS";
        }
        if (context.signature == EntitySignature.WITHER) {
            return "WITHER_BOSS";
        }
        return UNKNOWN_BOSS;
    }

    /** Threat level for a resolved boss id, preserving the legacy tiering. */
    public static dev.m1ckey.zombies.game.zombies.ThreatLevel levelOf(String id) {
        if ("WORLD_ENDER".equalsIgnoreCase(id)) {
            return dev.m1ckey.zombies.game.zombies.ThreatLevel.INSTANT_FAIL;
        }
        if ("BROODMOTHER".equalsIgnoreCase(id) || "HEROBRINE".equalsIgnoreCase(id)
                || "THE_WARDEN".equalsIgnoreCase(id)) {
            return dev.m1ckey.zombies.game.zombies.ThreatLevel.FINAL_BOSS;
        }
        return dev.m1ckey.zombies.game.zombies.ThreatLevel.BOSS;
    }

    /** Mini-boss names are exact matches (trimmed, case-insensitive), unlike the boss {@code contains}. */
    public static boolean isMiniBoss(String cleanName) {
        String lower = Rule.lower(cleanName).trim();
        return lower.equals("lily") || lower.equals("莉莉")
                || lower.equals("ellie") || lower.equals("艾莉")
                || lower.equals("clarence") || lower.equals("克莱伦斯")
                || lower.equals("adam") || lower.equals("亚当")
                || lower.equals("steve") || lower.equals("史蒂夫")
                || lower.equals("gertrude") || lower.equals("格特鲁德");
    }

    /** Gertrude is CRITICAL, the other mini-bosses are HIGH. */
    public static dev.m1ckey.zombies.game.zombies.ThreatLevel miniBossLevel(String cleanName) {
        String lower = Rule.lower(cleanName).trim();
        return "gertrude".equals(lower) || "格特鲁德".equals(lower)
                ? dev.m1ckey.zombies.game.zombies.ThreatLevel.CRITICAL
                : dev.m1ckey.zombies.game.zombies.ThreatLevel.HIGH;
    }
}
