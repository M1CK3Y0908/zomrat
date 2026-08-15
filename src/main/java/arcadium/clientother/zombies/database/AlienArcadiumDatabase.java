package arcadium.clientother.zombies.database;

import arcadium.clientother.zombies.data.*;
import java.util.Arrays;
import java.util.List;

public class AlienArcadiumDatabase {
    public static final ZombiesMap MAP = ZombiesMap.ALIEN_ARCADIUM;
    public static final int MAX_ROUNDS = 105;

    // Room aliases (bilingual support for detection)
    public static final List<String> ROOMS = Arrays.asList(
            "Park Entrance", "Bumper Cars", "Ferris Wheel", "Roller Coaster",
            "公园入口", "游乐园入口", "正门入口", "碰碰车", "碰碰车场", "摩天轮", "过山车"
    );

    // Final Instant Fail Boss (Round 101 - 5s Kill Window)
    public static final DeadEndDatabase.BossDef WORLD_ENDER = new DeadEndDatabase.BossDef(
            "WORLD_ENDER", "World Ender", 101, ThreatLevel.INSTANT_FAIL, EntityClassification.FINAL_BOSS,
            "Must be eliminated within 5 seconds window, or triggers instant wipeout!"
    );

    // 105 Rounds Full Enemy Database
    public static final List<DeadEndDatabase.EnemyDef> ENEMIES = Arrays.asList(
            // Tier 3: Critical Threat
            new DeadEndDatabase.EnemyDef("THE_OLD_ONE", "The Old One", ThreatLevel.CRITICAL, EntityClassification.BOSS, EnemyFamily.ZOMBIE_BASE,
                    "AA #2 threat: massive HP, extreme damage, and high mobility"),
            new DeadEndDatabase.EnemyDef("RAINBOW_GIANT", "Rainbow Giant", ThreatLevel.CRITICAL, EntityClassification.BOSS, EnemyFamily.GIANT,
                    "Existential threat: colossal health pool and heavy ground stomps"),
            new DeadEndDatabase.EnemyDef("GUARDIAN_ZOMBIE_AA", "AA Guardian Zombie", ThreatLevel.CRITICAL, EntityClassification.RANGED_ENEMY, EnemyFamily.GUARDIAN,
                    "AA enhanced: long range piercing high damage laser beam"),
            new DeadEndDatabase.EnemyDef("CHARGED_CREEPER_AA", "AA Charged Creeper", ThreatLevel.CRITICAL, EntityClassification.EXPLOSIVE_ENEMY, EnemyFamily.CREEPER,
                    "Devastating explosion triggered upon being attacked"),
            new DeadEndDatabase.EnemyDef("FIRE_LORD", "Fire Lord", ThreatLevel.CRITICAL, EntityClassification.SPECIAL_ENEMY, EnemyFamily.ZOMBIE_BASE,
                    "High melee burn damage, continuously spawns high-tier Magma Cubes"),
            new DeadEndDatabase.EnemyDef("MOLTEN_ZOMBIE", "Molten Zombie", ThreatLevel.CRITICAL, EntityClassification.SPECIAL_ENEMY, EnemyFamily.ZOMBIE_BASE,
                    "Fatal continuous lava burn damage"),

            // Tier 2: High Threat
            new DeadEndDatabase.EnemyDef("CLOWN", "Clown", ThreatLevel.HIGH, EntityClassification.EXPLOSIVE_ENEMY, EnemyFamily.ZOMBIE_BASE,
                    "Ranged explosive attacks, frequent cause of team wipes"),
            new DeadEndDatabase.EnemyDef("GIANT", "Giant", ThreatLevel.HIGH, EntityClassification.BOSS, EnemyFamily.GIANT,
                    "Fast sprint speed, knocks down players rapidly"),
            new DeadEndDatabase.EnemyDef("DA_BOMB", "Da Bomb", ThreatLevel.HIGH, EntityClassification.EXPLOSIVE_ENEMY, EnemyFamily.ZOMBIE_BASE,
                    "High health giant explosive enemy"),
            new DeadEndDatabase.EnemyDef("SENTINEL", "Sentinel", ThreatLevel.HIGH, EntityClassification.SPECIAL_ENEMY, EnemyFamily.ZOMBIE_BASE,
                    "Stealth + Swarm invisible ambushes"),
            new DeadEndDatabase.EnemyDef("SPACE_BLASTER", "Space Blaster", ThreatLevel.HIGH, EntityClassification.RANGED_ENEMY, EnemyFamily.ZOMBIE_BASE,
                    "Dense ranged projectiles, R60+ features 250HP Baby variant"),
            new DeadEndDatabase.EnemyDef("BLAZE_AA", "AA Blaze", ThreatLevel.HIGH, EntityClassification.RANGED_ENEMY, EnemyFamily.BLAZE,
                    "AA enhanced floating triple fireballs"),
            new DeadEndDatabase.EnemyDef("ZOMBIE_WOLF_AA", "AA Zombie Wolf", ThreatLevel.HIGH, EntityClassification.FAST_ENEMY, EnemyFamily.ZOMBIE_WOLF,
                    "AA enhanced fast window break and swarm tactics"),
            new DeadEndDatabase.EnemyDef("GHAST", "Ghast", ThreatLevel.HIGH, EntityClassification.RANGED_ENEMY, EnemyFamily.ZOMBIE_BASE,
                    "High altitude floating bombardments"),
            new DeadEndDatabase.EnemyDef("IRON_GOLEM", "Iron Golem", ThreatLevel.HIGH, EntityClassification.SPECIAL_ENEMY, EnemyFamily.ZOMBIE_BASE,
                    "Armored high health frontline unit"),

            // Tier 1: Special Mechanism
            new DeadEndDatabase.EnemyDef("CHAGLUGLU", "Chagluglu", ThreatLevel.MEDIUM, EntityClassification.SPECIAL_ENEMY, EnemyFamily.ZOMBIE_BASE, "Floating airborne disruption"),
            new DeadEndDatabase.EnemyDef("EYE_HUNTER", "Eye Hunter", ThreatLevel.MEDIUM, EntityClassification.RANGED_ENEMY, EnemyFamily.ZOMBIE_BASE, "Ranged single beam attack"),
            new DeadEndDatabase.EnemyDef("WORM_ZOMBIE", "Worm Zombie", ThreatLevel.MEDIUM, EntityClassification.SPECIAL_ENEMY, EnemyFamily.ZOMBIE_BASE, "Splits into small worms on death"),
            new DeadEndDatabase.EnemyDef("SPACE_GRUNT", "Space Grunt", ThreatLevel.MEDIUM, EntityClassification.NORMAL_ENEMY, EnemyFamily.ZOMBIE_BASE, "Alien enhanced infantry"),
            new DeadEndDatabase.EnemyDef("BLOB", "Blob", ThreatLevel.MEDIUM, EntityClassification.SPECIAL_ENEMY, EnemyFamily.SLIME, "Split and grow"),
            new DeadEndDatabase.EnemyDef("RAINBOW_ZOMBIE", "Rainbow Zombie", ThreatLevel.MEDIUM, EntityClassification.SPECIAL_ENEMY, EnemyFamily.ZOMBIE_BASE, "Ranged swarm"),

            // Tier 0: Common Enemy
            new DeadEndDatabase.EnemyDef("ALIEN", "Alien", ThreatLevel.LOW, EntityClassification.NORMAL_ENEMY, EnemyFamily.ZOMBIE_BASE, "Base alien enemy"),
            new DeadEndDatabase.EnemyDef("PIG_ZOMBIE", "Pig Zombie", ThreatLevel.LOW, EntityClassification.NORMAL_ENEMY, EnemyFamily.PIGMAN, "Base pigman")
    );

    // AA Lucky Chest Weapon Pool (Located at Roller Coaster)
    public static final List<String> LUCKY_CHEST_WEAPONS = Arrays.asList(
            "Flamethrower",
            "Double Barrel Shotgun",
            "Rainbow Rifle",
            "The Puncher",
            "Zombie Zapper",
            "Gold Digger",
            "Lightning Rod",
            "Heal Skill"
    );

    // AA Special Power-Ups
    public static final List<PowerUpState> SPECIAL_POWERUPS = Arrays.asList(
            new PowerUpState("SHOPPING_SPREE", "Shopping Spree", 20),
            new PowerUpState("CARPENTER", "Carpenter", 0),
            new PowerUpState("BONUS_GOLD", "Bonus Gold", 0)
    );

    // AA Key Round Events
    public static final List<SpecialEvent> SPECIAL_EVENTS = Arrays.asList(
            new SpecialEvent("AA_R40_OLD_ONE", "Round 40: The Old One First Spawn", ZombiesMap.ALIEN_ARCADIUM, 40, "BOSS_SPAWN", "The Old One boss spawns"),
            new SpecialEvent("AA_R45_DOUBLE_OLD_ONE", "Round 45: 2x The Old One", ZombiesMap.ALIEN_ARCADIUM, 45, "BOSS_SPAWN", "Double The Old One boss wave"),
            new SpecialEvent("AA_R54_RAINBOW_OLD_ONE", "Round 54: Rainbow Giant + The Old One", ZombiesMap.ALIEN_ARCADIUM, 54, "BOSS_SPAWN", "Colossal boss swarm arrives"),
            new SpecialEvent("AA_R60_BABY_BLASTER", "Round 60: Baby Space Blaster + Boss", ZombiesMap.ALIEN_ARCADIUM, 60, "ENEMY_WAVE", "Baby Space Blaster wave"),
            new SpecialEvent("AA_R61_WOLVES", "Round 61: Enhanced Zombie Wolves", ZombiesMap.ALIEN_ARCADIUM, 61, "ENEMY_WAVE", "Fast window breaking wolf wave"),
            new SpecialEvent("AA_R65_FIRE_LORD", "Round 65: Molten Zombie + Fire Lord", ZombiesMap.ALIEN_ARCADIUM, 65, "BOSS_SPAWN", "Fire Lord wave"),
            new SpecialEvent("AA_R66_DA_BOMB", "Round 66: Da Bomb Wave", ZombiesMap.ALIEN_ARCADIUM, 66, "ENEMY_WAVE", "Giant explosive zombie wave"),
            new SpecialEvent("AA_R89_GUARDIANS", "Round 89: AA Guardian Wave", ZombiesMap.ALIEN_ARCADIUM, 89, "ENEMY_WAVE", "High damage laser beam wave"),
            new SpecialEvent("AA_R101_WORLD_ENDER", "Round 101: World Ender (5s Kill Window)", ZombiesMap.ALIEN_ARCADIUM, 101, "BOSS_SPAWN", "5 seconds countdown final boss!")
    );
}
