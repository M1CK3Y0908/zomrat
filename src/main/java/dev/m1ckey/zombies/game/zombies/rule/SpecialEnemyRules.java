package dev.m1ckey.zombies.game.zombies.rule;

import dev.m1ckey.zombies.game.EntitySignature;

import dev.m1ckey.zombies.game.zombies.EnemyClassification;
import dev.m1ckey.zombies.game.zombies.ThreatLevel;
import dev.m1ckey.zombies.game.zombies.ZombiesMap;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Special-enemy corpus: the ordered rule table from the legacy {@code classifySpecialEnemy} chain.
 *
 * <p>Every English and Chinese literal, every map/round gate, every classification and the original
 * evaluation order are preserved. Two documented legacy quirks are kept on purpose:</p>
 * <ul>
 *   <li>{@code INFERNO_PIGMAN} is unreachable because {@link BossRules} claims any name containing
 *       "inferno" first; the rules remain so the corpus is complete.</li>
 *   <li>Invisible enemies are reported with a map-dependent id (Prison / Alien Zomrat / default).</li>
 * </ul>
 *
 * <p>Pure code: no Minecraft types. The live adapter fills a reusable {@link RuleContext}.</p>
 */
public final class SpecialEnemyRules {

    private static final List<Rule> RULES = build();

    private SpecialEnemyRules() {
    }

    /**
     * Classifies a cleaned entity name.
     *
     * @return the matching rule, or null when nothing matches (legacy returns null)
     */
    public static ThreatRule classify(String cleanName, RuleContext context) {
        String lower = Rule.lower(cleanName);
        for (int i = 0; i < RULES.size(); i++) {
            Rule rule = RULES.get(i);
            if (rule.matches(lower, context)) {
                return rule.build(lower);
            }
        }
        return null;
    }

    /** Number of rules in the corpus, for coverage tests. */
    public static int ruleCount() {
        return RULES.size();
    }

    /** Diagnostic view: rule ids in evaluation order. */
    public static List<String> ruleIds() {
        List<String> ids = new ArrayList<String>(RULES.size());
        for (int i = 0; i < RULES.size(); i++) {
            ids.add(RULES.get(i).build("").id());
        }
        return Collections.unmodifiableList(ids);
    }

    private static List<Rule> build() {
        List<Rule> rules = new ArrayList<Rule>(80);

        // ---------------- Tier 3: critical ----------------
        rules.add(Rule.of("ENDER_ZOMBIE", ThreatLevel.CRITICAL, EnemyClassification.CRITICAL_ENEMY,
                "Dead End #1 Threat: knockback immune, enrages on hit, spawns endermite")
                .any("ender zombie", "末影僵尸"));
        rules.add(Rule.of("ENDER_ZOMBIE", ThreatLevel.CRITICAL, EnemyClassification.CRITICAL_ENEMY,
                "Dead End #1 Threat: knockback immune, enrages on hit, spawns endermite")
                .map(ZombiesMap.DEAD_END).any("ender"));
        rules.add(Rule.of("GUARDIAN_ZOMBIE", ThreatLevel.CRITICAL, EnemyClassification.RANGED_ENEMY,
                "Piercing high damage laser beam").signature(EntitySignature.GUARDIAN));
        rules.add(Rule.of("GUARDIAN_ZOMBIE", ThreatLevel.CRITICAL, EnemyClassification.RANGED_ENEMY,
                "Piercing high damage laser beam").any("guardian", "守卫者"));
        rules.add(Rule.of("DROWNED_WOLF", ThreatLevel.CRITICAL, EnemyClassification.FAST_ENEMY,
                "Prison R21+ major death cause! Ultra-fast swarm").any("drowned wolf", "水鬼狼"));
        rules.add(Rule.of("DROWNED_WOLF", ThreatLevel.CRITICAL, EnemyClassification.FAST_ENEMY,
                "Prison R21+ major death cause! Ultra-fast swarm")
                .signature(EntitySignature.WOLF).map(ZombiesMap.PRISON).minRound(21));
        rules.add(Rule.of("KNIGHT_DROWNED", ThreatLevel.CRITICAL, EnemyClassification.CRITICAL_ENEMY,
                "Wields diamond sword, high burst damage").any("knight drowned", "水鬼骑士"));
        rules.add(Rule.of("KNIGHT_DROWNED", ThreatLevel.CRITICAL, EnemyClassification.CRITICAL_ENEMY,
                "Wields diamond sword, high burst damage").map(ZombiesMap.PRISON).diamondSword());
        rules.add(Rule.of("TANK_ZOMBIE", ThreatLevel.CRITICAL, EnemyClassification.CRITICAL_ENEMY,
                "Knockback immune, heavy armor and HP").any("tank zombie", "装甲坦克"));
        rules.add(Rule.of("TANK_ZOMBIE", ThreatLevel.CRITICAL, EnemyClassification.CRITICAL_ENEMY,
                "Knockback immune, heavy armor and HP")
                .map(ZombiesMap.PRISON).armor().minMaxHealth(40.0F));
        rules.add(Rule.of("HEROBRINE_MINION", ThreatLevel.CRITICAL, EnemyClassification.SUMMONED_ENEMY,
                "Random teleport ambush").display("Herobrine's Minion")
                .any("herobrine's minion", "herobrine minion"));
        rules.add(Rule.of("HEROBRINE_MINION", ThreatLevel.CRITICAL, EnemyClassification.SUMMONED_ENEMY,
                "Random teleport ambush").display("Herobrine's Minion")
                .map(ZombiesMap.BAD_BLOOD).any("minion"));
        rules.add(Rule.of("WITHER_SKELETON", ThreatLevel.CRITICAL, EnemyClassification.CRITICAL_ENEMY,
                "Helmet blocks one headshot").signature(EntitySignature.WITHER_SKELETON));
        rules.add(Rule.of("NURSE_ZOMBIE", ThreatLevel.CRITICAL, EnemyClassification.SPECIAL_ENEMY,
                "Continuously heals all surrounding zombies").any("nurse", "护士"));
        rules.add(Rule.of("CHARGED_CREEPER", ThreatLevel.CRITICAL, EnemyClassification.EXPLOSIVE_ENEMY,
                "Devastating explosion upon being hit")
                .signature(EntitySignature.CREEPER).charged());
        rules.add(Rule.of("SHADY_SKELETON", ThreatLevel.CRITICAL, EnemyClassification.SPECIAL_ENEMY,
                "Invisible body, tracked via coordinates").hidden()
                .map(ZombiesMap.PRISON).invisibleOrName().any("invisible", "sentinel", "shady"));
        rules.add(Rule.of("SENTINEL", ThreatLevel.CRITICAL, EnemyClassification.SPECIAL_ENEMY,
                "Invisible body, tracked via coordinates").hidden()
                .map(ZombiesMap.ALIEN_ZOMRAT).invisibleOrName().any("invisible", "sentinel", "shady"));
        rules.add(Rule.of("INVISIBLE_ZOMBIE", ThreatLevel.CRITICAL, EnemyClassification.SPECIAL_ENEMY,
                "Invisible body, tracked via coordinates").hidden()
                .invisibleOrName().any("invisible", "sentinel", "shady"));
        rules.add(Rule.of("FIRE_LORD", ThreatLevel.CRITICAL, EnemyClassification.SPECIAL_ENEMY,
                "High burn damage, spawns Magma Cubes").any("fire lord", "firelord", "烈焰领主"));
        rules.add(Rule.of("MOLTEN_ZOMBIE", ThreatLevel.CRITICAL, EnemyClassification.SPECIAL_ENEMY,
                "Continuous lethal lava burn damage").any("molten", "熔岩"));
        rules.add(Rule.of("INFERNO_PIGMAN", ThreatLevel.CRITICAL, EnemyClassification.SPECIAL_ENEMY, "")
                .any("inferno pigman"));
        rules.add(Rule.of("INFERNO_PIGMAN", ThreatLevel.CRITICAL, EnemyClassification.SPECIAL_ENEMY,
                "").map(ZombiesMap.PRISON).any("inferno"));
        rules.add(Rule.of("HEADLESS_PIGMAN", ThreatLevel.CRITICAL, EnemyClassification.SUMMONED_ENEMY, "")
                .any("headless", "无头"));
        rules.add(Rule.of("TANK_DROWNED", ThreatLevel.CRITICAL, EnemyClassification.CRITICAL_ENEMY, "")
                .any("tank drowned"));

        // ---------------- Tier 2: high + the baby block ----------------
        rules.add(Rule.of("LIL_BOMBIE", ThreatLevel.HIGH, EnemyClassification.EXPLOSIVE_ENEMY,
                "High speed agile gap closer").display("Li'l Bombie").baby().any("bomb", "炸弹"));
        rules.add(Rule.of("BABY_SPACE_BLASTER", ThreatLevel.HIGH, EnemyClassification.RANGED_ENEMY,
                "High speed agile gap closer").baby().any("blaster", "射击"));
        rules.add(Rule.of("BABY_PRISONER_PIGMAN", ThreatLevel.HIGH, EnemyClassification.FAST_ENEMY,
                "High speed agile gap closer").baby().any("pigman", "猪人"));
        rules.add(Rule.of("BABY_ZOMBIE", ThreatLevel.HIGH, EnemyClassification.FAST_ENEMY,
                "High speed agile gap closer").baby());
        rules.add(Rule.of("ENDERMITE", ThreatLevel.HIGH, EnemyClassification.FAST_ENEMY,
                "Small hitbox, fast swarm attacker").signature(EntitySignature.ENDERMITE));
        rules.add(Rule.of("ENDERMITE", ThreatLevel.HIGH, EnemyClassification.FAST_ENEMY,
                "Small hitbox, fast swarm attacker").any("endermite", "末影螨"));
        rules.add(Rule.of("SILVERFISH", ThreatLevel.MEDIUM, EnemyClassification.FAST_ENEMY,
                "Spawned by Skelefish, fast agile swarm").signature(EntitySignature.SILVERFISH));
        rules.add(Rule.of("SILVERFISH", ThreatLevel.MEDIUM, EnemyClassification.FAST_ENEMY,
                "Spawned by Skelefish, fast agile swarm").any("silverfish", "蠹虫"));
        rules.add(Rule.of("DA_BOMB", ThreatLevel.HIGH, EnemyClassification.EXPLOSIVE_ENEMY, "")
                .any("da bomb"));
        rules.add(Rule.of("BOMB_ZOMBIE", ThreatLevel.HIGH, EnemyClassification.EXPLOSIVE_ENEMY, "")
                .any("bomb", "炸弹"));
        rules.add(Rule.of("CREEPER", ThreatLevel.HIGH, EnemyClassification.EXPLOSIVE_ENEMY, "")
                .signature(EntitySignature.CREEPER));
        rules.add(Rule.of("BLAZE", ThreatLevel.HIGH, EnemyClassification.RANGED_ENEMY, "")
                .signature(EntitySignature.BLAZE));
        rules.add(Rule.of("BLAZE", ThreatLevel.HIGH, EnemyClassification.RANGED_ENEMY, "")
                .any("blaze", "烈焰人"));
        rules.add(Rule.of("WITCH", ThreatLevel.HIGH, EnemyClassification.RANGED_ENEMY, "")
                .signature(EntitySignature.WITCH));
        rules.add(Rule.of("WITCH", ThreatLevel.HIGH, EnemyClassification.RANGED_ENEMY, "")
                .any("witch", "女巫"));
        rules.add(Rule.of("SKELEFISH", ThreatLevel.HIGH, EnemyClassification.RANGED_ENEMY, "")
                .map(ZombiesMap.DEAD_END).signature(EntitySignature.SKELETON));
        rules.add(Rule.of("WEREWOLF", ThreatLevel.HIGH, EnemyClassification.SPECIAL_ENEMY,
                "High HP and single hit melee damage").any("werewolf", "狼人"));
        rules.add(Rule.of("ZOMBIE_WOLF", ThreatLevel.HIGH, EnemyClassification.FAST_ENEMY, "")
                .signature(EntitySignature.WOLF));
        rules.add(Rule.of("ZOMBIE_WOLF", ThreatLevel.HIGH, EnemyClassification.FAST_ENEMY, "")
                .any("wolf", "狼"));
        rules.add(Rule.of("FIRE_ZOMBIE", ThreatLevel.HIGH, EnemyClassification.SPECIAL_ENEMY, "")
                .any("fire zombie", "烈焰僵尸"));
        rules.add(Rule.of("WITHER_ZOMBIE", ThreatLevel.HIGH, EnemyClassification.CRITICAL_ENEMY, "")
                .any("wither zombie", "凋灵僵尸"));
        rules.add(Rule.of("GHAST", ThreatLevel.HIGH, EnemyClassification.RANGED_ENEMY, "")
                .signature(EntitySignature.GHAST));
        rules.add(Rule.of("GHAST", ThreatLevel.HIGH, EnemyClassification.RANGED_ENEMY, "")
                .any("ghast", "恶魂"));
        rules.add(Rule.of("IRON_GOLEM", ThreatLevel.HIGH, EnemyClassification.SPECIAL_ENEMY, "")
                .signature(EntitySignature.IRON_GOLEM));
        rules.add(Rule.of("IRON_GOLEM", ThreatLevel.HIGH, EnemyClassification.SPECIAL_ENEMY, "")
                .any("golem", "铁傀儡"));
        rules.add(Rule.of("CLOWN", ThreatLevel.HIGH, EnemyClassification.EXPLOSIVE_ENEMY, "")
                .any("clown", "小丑"));
        rules.add(Rule.of("GIANT", ThreatLevel.HIGH, EnemyClassification.BOSS, "")
                .any("giant", "巨人"));
        rules.add(Rule.of("SPACE_BLASTER", ThreatLevel.HIGH, EnemyClassification.RANGED_ENEMY, "")
                .any("space blaster", "blaster", "射击兵"));

        // ---------------- Prison-only block ----------------
        rules.add(Rule.of("FROST_ZOMBIE", ThreatLevel.HIGH, EnemyClassification.SPECIAL_ENEMY, "")
                .map(ZombiesMap.PRISON).any("frost", "寒霜", "冰冻"));
        rules.add(Rule.of("KING_DROWNED", ThreatLevel.HIGH, EnemyClassification.RANGED_ENEMY, "")
                .map(ZombiesMap.PRISON).any("king drowned", "水鬼王"));
        rules.add(Rule.of("HUMAN_ZOMBIE", ThreatLevel.HIGH, EnemyClassification.SPECIAL_ENEMY, "")
                .map(ZombiesMap.PRISON).any("human", "人类僵尸"));
        rules.add(Rule.of("MURDER", ThreatLevel.HIGH, EnemyClassification.FAST_ENEMY, "")
                .map(ZombiesMap.PRISON).any("murder", "谋杀").pigmanVariant());
        rules.add(Rule.of("FLY", ThreatLevel.HIGH, EnemyClassification.RANGED_ENEMY, "")
                .map(ZombiesMap.PRISON).any("fly", "飞行").pigmanVariant());
        rules.add(Rule.of("DROWNED_PRISON", ThreatLevel.HIGH, EnemyClassification.RANGED_ENEMY, "")
                .display("Prison Drowned").map(ZombiesMap.PRISON).any("drowned", "水鬼", "溺尸"));

        // ---------------- Tier 1: medium ----------------
        rules.add(Rule.of("EMPOWERED_ZOMBIE", ThreatLevel.MEDIUM, EnemyClassification.SPECIAL_ENEMY, "")
                .any("empowered", "强化僵尸"));
        rules.add(Rule.of("SLIME", ThreatLevel.MEDIUM, EnemyClassification.SPECIAL_ENEMY, "")
                .signature(EntitySignature.SLIME));
        rules.add(Rule.of("MAGMA_CUBE", ThreatLevel.MEDIUM, EnemyClassification.SPECIAL_ENEMY, "")
                .signature(EntitySignature.MAGMA_CUBE));
        rules.add(Rule.of("CAVE_SPIDER", ThreatLevel.MEDIUM, EnemyClassification.SPECIAL_ENEMY, "")
                .signature(EntitySignature.CAVE_SPIDER));
        rules.add(Rule.of("SPACE_GRUNT", ThreatLevel.MEDIUM, EnemyClassification.NORMAL_ENEMY, "")
                .any("space grunt", "grunt"));
        rules.add(Rule.of("WORM_ZOMBIE", ThreatLevel.MEDIUM, EnemyClassification.SPECIAL_ENEMY, "")
                .any("worm", "蠕虫"));
        rules.add(Rule.of("CHAGLUGLU", ThreatLevel.MEDIUM, EnemyClassification.SPECIAL_ENEMY, "")
                .any("chagluglu"));
        rules.add(Rule.of("EYE_HUNTER", ThreatLevel.MEDIUM, EnemyClassification.RANGED_ENEMY, "")
                .any("eye hunter", "猎眼者"));
        rules.add(Rule.of("GUARD_ZOMBIE", ThreatLevel.MEDIUM, EnemyClassification.SPECIAL_ENEMY, "")
                .any("guard", "警卫"));
        rules.add(Rule.of("SCUBA_ZOMBIE", ThreatLevel.MEDIUM, EnemyClassification.FAST_ENEMY, "")
                .any("scuba", "潜水"));
        rules.add(Rule.of("BASKETBALL_ZOMBIE", ThreatLevel.MEDIUM, EnemyClassification.SPECIAL_ENEMY, "")
                .any("basketball", "篮球"));
        rules.add(Rule.of("PRISONER_SKELETON", ThreatLevel.MEDIUM, EnemyClassification.RANGED_ENEMY, "")
                .map(ZombiesMap.PRISON).signature(EntitySignature.SKELETON));
        rules.add(Rule.of("FOLLOWER", ThreatLevel.MEDIUM, EnemyClassification.SUMMONED_ENEMY, "")
                .any("follower", "信徒", "随从"));

        return Collections.unmodifiableList(rules);
    }
}
