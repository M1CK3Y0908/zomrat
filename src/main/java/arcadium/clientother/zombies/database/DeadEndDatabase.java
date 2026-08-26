package arcadium.clientother.zombies.database;

import arcadium.clientother.zombies.data.*;
import java.util.Arrays;
import java.util.List;

public class DeadEndDatabase {
    public static final ZombiesMap MAP = ZombiesMap.DEAD_END;
    public static final int MAX_ROUNDS = 30;

    // Room aliases (bilingual support for detection)
    public static final List<String> ROOMS = Arrays.asList(
            "Spawn", "Office", "Hotel", "Gallery", "Apartments",
            "Power Station", "Garden", "Rooftop",
            "出生点", "复活点", "办公室", "旅馆", "酒店", "画廊", "美术馆",
            "公寓", "居民楼", "发电站", "电力站", "变电站", "花园", "庭院", "天台", "屋顶"
    );

    // Lucky Chest Candidate Rooms
    public static final List<String> LUCKY_CHEST_ROOMS = Arrays.asList(
            "Office", "Gallery", "Power Station", "Apartments", "Hotel",
            "办公室", "画廊", "美术馆", "发电站", "电力站", "公寓", "旅馆", "酒店"
    );

    // Boss Definitions
    public static class BossDef {
        public String id;
        public String name;
        public int round;
        public ThreatLevel threat;
        public EntityClassification classification;
        public List<String> abilities;

        public BossDef(String id, String name, int round, ThreatLevel threat, EntityClassification classification, String... abilities) {
            this.id = id;
            this.name = name;
            this.round = round;
            this.threat = threat;
            this.classification = classification;
            this.abilities = Arrays.asList(abilities);
        }
    }

    public static final List<BossDef> BOSSES = Arrays.asList(
            new BossDef("BOMBIE", "Bombie", 10, ThreatLevel.BOSS, EntityClassification.BOSS,
                    "Periodic explosions", "Spawns Li'l Bombies", "Knockback immunity"),
            new BossDef("INFERNO", "Inferno", 20, ThreatLevel.BOSS, EntityClassification.BOSS,
                    "Melee ignition", "Fireball barrage", "Fire trails", "Knockback immunity"),
            new BossDef("BROODMOTHER", "Broodmother", 30, ThreatLevel.FINAL_BOSS, EntityClassification.FINAL_BOSS,
                    "Full-map multi-laser sweep", "Final boss", "Rapid minion summons")
    );

    // Enemy Definitions
    public static class EnemyDef {
        public String id;
        public String name;
        public ThreatLevel threat;
        public EntityClassification classification;
        public EnemyFamily family;
        public String feature;

        public EnemyDef(String id, String name, ThreatLevel threat, EntityClassification classification, EnemyFamily family, String feature) {
            this.id = id;
            this.name = name;
            this.threat = threat;
            this.classification = classification;
            this.family = family;
            this.feature = feature;
        }
    }

    public static final List<EnemyDef> ENEMIES = Arrays.asList(
            // Tier 3: Critical Threat
            new EnemyDef("ENDER_ZOMBIE", "Ender Zombie", ThreatLevel.CRITICAL, EntityClassification.CRITICAL_ENEMY, EnemyFamily.ZOMBIE_BASE,
                    "Dead End #1 threat: high speed, knockback immunity, enrages on hit, spawns endermite"),
            new EnemyDef("GUARDIAN_ZOMBIE", "Guardian Zombie", ThreatLevel.CRITICAL, EntityClassification.RANGED_ENEMY, EnemyFamily.GUARDIAN,
                    "Dead End #2 threat: targeted piercing high damage laser beam"),

            // Tier 2: High Threat
            new EnemyDef("ENDERMITE", "Endermite", ThreatLevel.HIGH, EntityClassification.FAST_ENEMY, EnemyFamily.ZOMBIE_BASE,
                    "Spawned by Ender Zombies: small hitbox, fast movement speed and melee swarm"),
            new EnemyDef("BABY_ZOMBIE", "Baby Zombie", ThreatLevel.HIGH, EntityClassification.FAST_ENEMY, EnemyFamily.ZOMBIE_BASE,
                    "High movement speed and agile gap closer"),
            new EnemyDef("LIL_BOMBIE", "Li'l Bombie", ThreatLevel.HIGH, EntityClassification.EXPLOSIVE_ENEMY, EnemyFamily.ZOMBIE_BASE,
                    "High explosion damage on contact or death"),
            new EnemyDef("SKELEFISH", "Skelefish", ThreatLevel.HIGH, EntityClassification.RANGED_ENEMY, EnemyFamily.SKELETON,
                    "Ranged archery, arrows spawn silverfish"),
            new EnemyDef("BLAZE", "Blaze", ThreatLevel.HIGH, EntityClassification.RANGED_ENEMY, EnemyFamily.BLAZE,
                    "High health ranged floating triple fireballs"),
            new EnemyDef("ZOMBIE_WOLF", "Zombie Wolf", ThreatLevel.HIGH, EntityClassification.FAST_ENEMY, EnemyFamily.ZOMBIE_WOLF,
                    "Fast movement speed and rapid window breaking"),
            new EnemyDef("FIRE_ZOMBIE", "Fire Zombie", ThreatLevel.HIGH, EntityClassification.SPECIAL_ENEMY, EnemyFamily.ZOMBIE_BASE,
                    "Ignites player on melee hit"),

            // Tier 1: Special Mechanism
            new EnemyDef("MAGMA_ZOMBIE", "Magma Zombie", ThreatLevel.MEDIUM, EntityClassification.SPECIAL_ENEMY, EnemyFamily.ZOMBIE_BASE,
                    "Splits into 3 Magma Cubes on death"),
            new EnemyDef("EMPOWERED_ZOMBIE", "Empowered Zombie", ThreatLevel.MEDIUM, EntityClassification.SPECIAL_ENEMY, EnemyFamily.ZOMBIE_BASE,
                    "Higher speed and damage than regular zombies"),

            // Tier 0: Common Enemy
            new EnemyDef("PIG_ZOMBIE", "Pig Zombie", ThreatLevel.LOW, EntityClassification.NORMAL_ENEMY, EnemyFamily.PIGMAN,
                    "Immune to fire and burning"),
            new EnemyDef("NORMAL_ZOMBIE", "Normal Zombie", ThreatLevel.LOW, EntityClassification.NORMAL_ENEMY, EnemyFamily.ZOMBIE_BASE,
                    "Basic melee zombie")
    );

    // Machines & Perks
    public static final List<MachineState> MACHINES = Arrays.asList(
            new MachineState("ULTIMATE_MACHINE", "Ultimate Machine", "Garden", 1500),
            new MachineState("FLAME_BULLETS", "Flame Bullets", "Hotel", 500),
            new MachineState("FROZEN_BULLETS", "Frozen Bullets", "Hotel", 500),
            new MachineState("SPEED_PERK", "Speed Perk", "Gallery", 500),
            new MachineState("FAST_REVIVE", "Fast Revive", "Spawn", 500),
            new MachineState("FAST_FIRE", "Quick Fire", "Apartments", 500),
            new MachineState("EXTRA_HEALTH", "Extra Health", "Rooftop", 1000),
            new MachineState("EXTRA_WEAPON", "Extra Weapon", "Rooftop", 2000),
            new MachineState("TEAM_MACHINE", "Team Machine", "Rooftop", 2000),
            new MachineState("POWER_SWITCH", "Power Switch", "Power Station", 0)
    );

    // Special Events
    public static final List<SpecialEvent> SPECIAL_EVENTS = Arrays.asList(
            new SpecialEvent("DE_R10_BOMBIE", "Round 10: Bombie Boss Spawn", ZombiesMap.DEAD_END, 10, "BOSS_SPAWN", "Bombie boss spawns"),
            new SpecialEvent("DE_R15_BLAZES", "Round 15: Blaze Swarm", ZombiesMap.DEAD_END, 15, "ENEMY_WAVE", "Ranged blaze swarm spawns"),
            new SpecialEvent("DE_R20_INFERNO", "Round 20: Inferno Boss Spawn", ZombiesMap.DEAD_END, 20, "BOSS_SPAWN", "Inferno boss spawns"),
            new SpecialEvent("DE_R22_GUARDIANS", "Round 22+: Guardian Zombie", ZombiesMap.DEAD_END, 22, "ENEMY_WAVE", "Guardian Zombies begin spawning"),
            new SpecialEvent("DE_R23_ENDER", "Round 23+: Ender Zombie", ZombiesMap.DEAD_END, 23, "ENEMY_WAVE", "Ender Zombies begin spawning"),
            new SpecialEvent("DE_R30_BROODMOTHER", "Round 30: Broodmother Final Boss", ZombiesMap.DEAD_END, 30, "BOSS_SPAWN", "Broodmother final boss spawns")
    );
}
