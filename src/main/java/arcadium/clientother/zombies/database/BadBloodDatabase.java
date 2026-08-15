package arcadium.clientother.zombies.database;

import arcadium.clientother.zombies.data.*;
import java.util.Arrays;
import java.util.List;

public class BadBloodDatabase {
    public static final ZombiesMap MAP = ZombiesMap.BAD_BLOOD;
    public static final int MAX_ROUNDS = 30;

    // Room aliases (bilingual support for detection)
    public static final List<String> ROOMS = Arrays.asList(
            "Courtyard", "Mansion", "Crypt", "Dungeon", "Library", "Balcony", "Great Hall", "Graveyard",
            "庭院", "院子", "前院", "豪宅", "大厦", "主宅", "地穴", "地下墓穴", "地窖",
            "地牢", "地下监牢", "图书馆", "书房", "阳台", "露台", "大厅", "大礼堂", "礼堂", "墓地", "坟场"
    );

    // Mini-Boss Definitions
    public static class MiniBossDef {
        public String id;
        public String name;
        public String triggerLocation;
        public String feature;
        public ThreatLevel threat;

        public MiniBossDef(String id, String name, String triggerLocation, String feature, ThreatLevel threat) {
            this.id = id;
            this.name = name;
            this.triggerLocation = triggerLocation;
            this.feature = feature;
            this.threat = threat;
        }
    }

    public static final List<MiniBossDef> MINI_BOSSES = Arrays.asList(
            new MiniBossDef("LILY", "Lily", "Mansion", "Chainmail armor + stone sword, Round 5 mini-boss, pairs with Ellie", ThreatLevel.HIGH),
            new MiniBossDef("ELLIE", "Ellie", "Mansion", "Angry small wolf, drops exploding cocoa beans", ThreatLevel.HIGH),
            new MiniBossDef("CLARENCE", "Clarence", "Balcony / Power", "Triggered by power switch, yellow armor, stone sword, lightning aura", ThreatLevel.HIGH),
            new MiniBossDef("ADAM", "Adam", "Library", "Library unlock mini-boss, pairs with Steve", ThreatLevel.HIGH),
            new MiniBossDef("STEVE", "Steve", "Library", "Library unlock mini-boss, pairs with Adam", ThreatLevel.HIGH),
            new MiniBossDef("GERTRUDE", "Gertrude", "Graveyard", "Graveyard high HP mini-boss, vulnerable to Insta-Kill", ThreatLevel.CRITICAL)
    );

    // Boss Definitions
    public static final List<DeadEndDatabase.BossDef> BOSSES = Arrays.asList(
            new DeadEndDatabase.BossDef("KING_SLIME", "King Slime", 10, ThreatLevel.BOSS, EntityClassification.BOSS,
                    "Giant jump smash", "Splits into massive slime swarms"),
            new DeadEndDatabase.BossDef("WITHER", "Wither", 20, ThreatLevel.BOSS, EntityClassification.BOSS,
                    "Great Hall boss", "Wither skull projectile barrage", "Armored shield state"),
            new DeadEndDatabase.BossDef("HEROBRINE", "Herobrine", 30, ThreatLevel.FINAL_BOSS, EntityClassification.FINAL_BOSS,
                    "Full-map teleportation", "Wide-area lightning strikes", "Invisible zombie swarms", "Herobrine's Minions")
    );

    // Enemy Definitions
    public static final List<DeadEndDatabase.EnemyDef> ENEMIES = Arrays.asList(
            // Tier 3: Critical Threat
            new DeadEndDatabase.EnemyDef("HEROBRINE_MINION", "Herobrine's Minion", ThreatLevel.CRITICAL, EntityClassification.SUMMONED_ENEMY, EnemyFamily.ZOMBIE_BASE,
                    "Bad Blood #1 threat: random teleporting ambush"),
            new DeadEndDatabase.EnemyDef("WITHER_SKELETON", "Wither Skeleton", ThreatLevel.CRITICAL, EntityClassification.CRITICAL_ENEMY, EnemyFamily.SKELETON,
                    "Bad Blood #2 threat: helmet blocks one headshot, high melee damage"),
            new DeadEndDatabase.EnemyDef("INVISIBLE_ZOMBIE", "Invisible Zombie", ThreatLevel.CRITICAL, EntityClassification.SPECIAL_ENEMY, EnemyFamily.ZOMBIE_BASE,
                    "Completely invisible body, high damage ambush"),
            new DeadEndDatabase.EnemyDef("CHARGED_CREEPER", "Charged Creeper", ThreatLevel.CRITICAL, EntityClassification.EXPLOSIVE_ENEMY, EnemyFamily.CREEPER,
                    "Explodes when hit, massive AOE devastation"),

            // Tier 2: High Threat
            new DeadEndDatabase.EnemyDef("WITCH", "Witch", ThreatLevel.HIGH, EntityClassification.RANGED_ENEMY, EnemyFamily.ZOMBIE_BASE,
                    "Throws poison and harming potions, drinks speed/heal, aggressive gap closer"),
            new DeadEndDatabase.EnemyDef("WEREWOLF", "Werewolf", ThreatLevel.HIGH, EntityClassification.SPECIAL_ENEMY, EnemyFamily.ZOMBIE_WOLF,
                    "High HP, extremely high single-hit melee damage"),
            new DeadEndDatabase.EnemyDef("WITHER_ZOMBIE", "Wither Zombie", ThreatLevel.HIGH, EntityClassification.CRITICAL_ENEMY, EnemyFamily.ZOMBIE_BASE,
                    "High attack power, inflicts wither effect"),
            new DeadEndDatabase.EnemyDef("CREEPER", "Creeper", ThreatLevel.HIGH, EntityClassification.EXPLOSIVE_ENEMY, EnemyFamily.CREEPER,
                    "Silent approach and self-destruction"),
            new DeadEndDatabase.EnemyDef("ZOMBIE_WOLF", "Zombie Wolf", ThreatLevel.HIGH, EntityClassification.FAST_ENEMY, EnemyFamily.ZOMBIE_WOLF,
                    "Fast movement speed and rapid window breaking"),

            // Tier 1: Special Mechanism
            new DeadEndDatabase.EnemyDef("SLIME_ZOMBIE", "Slime Zombie", ThreatLevel.MEDIUM, EntityClassification.SPECIAL_ENEMY, EnemyFamily.ZOMBIE_BASE,
                    "Inflicts heavy knockback on attack"),
            new DeadEndDatabase.EnemyDef("CAVE_SPIDER", "Cave Spider", ThreatLevel.MEDIUM, EntityClassification.SPECIAL_ENEMY, EnemyFamily.ZOMBIE_BASE,
                    "Fast crawling and agile maneuvers"),

            // Tier 0: Common Enemy
            new DeadEndDatabase.EnemyDef("SLIME", "Slime", ThreatLevel.LOW, EntityClassification.NORMAL_ENEMY, EnemyFamily.SLIME, "Slime split mob"),
            new DeadEndDatabase.EnemyDef("PIG_ZOMBIE", "Pig Zombie", ThreatLevel.LOW, EntityClassification.NORMAL_ENEMY, EnemyFamily.PIGMAN, "Immune to fire"),
            new DeadEndDatabase.EnemyDef("NORMAL_ZOMBIE", "Normal Zombie", ThreatLevel.LOW, EntityClassification.NORMAL_ENEMY, EnemyFamily.ZOMBIE_BASE, "Basic melee")
    );

    // Bad Blood Special Events
    public static final List<SpecialEvent> SPECIAL_EVENTS = Arrays.asList(
            new SpecialEvent("BB_R5_LILY_ELLIE", "Round 5: Lily & Ellie Mini-Boss", ZombiesMap.BAD_BLOOD, 5, "BOSS_SPAWN", "Lily and Ellie spawn"),
            new SpecialEvent("BB_R10_KING_SLIME", "Round 10: King Slime Boss", ZombiesMap.BAD_BLOOD, 10, "BOSS_SPAWN", "Giant King Slime spawns"),
            new SpecialEvent("BB_R20_WITHER", "Round 20: Wither Great Hall Boss", ZombiesMap.BAD_BLOOD, 20, "BOSS_SPAWN", "Great Hall opens, Wither boss spawns"),
            new SpecialEvent("BB_R30_HEROBRINE", "Round 30: Herobrine Final Boss", ZombiesMap.BAD_BLOOD, 30, "BOSS_SPAWN", "Herobrine final battle!")
    );
}
