package arcadium.clientother.zombies.database;

import arcadium.clientother.zombies.data.*;
import java.util.Arrays;
import java.util.List;

public class PrisonDatabase {
    public static final ZombiesMap MAP = ZombiesMap.PRISON;
    public static final int MAX_ROUNDS = 30;

    // The Deep Hazard Area
    public static final HazardZone THE_DEEP_HAZARD = new HazardZone("THE_DEEP", ZombiesMap.PRISON, "The Deep Hazard Zone - Instant Elimination Water", ThreatLevel.INSTANT_FAIL);

    // 13 Room aliases (bilingual support for detection)
    public static final List<String> ROOMS = Arrays.asList(
            "Cell Block", "Yard", "Cafeteria", "Showers", "Corridor", "Boiler Room", "Infirmary",
            "Warden's Office", "Armory", "Library", "Execution Chamber", "Roof", "Escape Route",
            "牢房区", "牢房", "监牢区", "牢房区块", "放风场", "操场", "庭院", "餐厅", "食堂", "淋浴室", "澡堂",
            "走廊", "过道", "锅炉房", "锅炉室", "医务室", "医务所", "医疗室", "典狱长办公室", "狱长室", "军械库", "武器库",
            "图书馆", "行刑室", "死刑室", "屋顶", "天台", "逃生路线", "撤离通道"
    );

    // Boss Definitions (3 Map Bosses & Summon Chains)
    public static final List<DeadEndDatabase.BossDef> BOSSES = Arrays.asList(
            new DeadEndDatabase.BossDef("ANGRY_PRISONER", "Angry Prisoner Zombie", 10, ThreatLevel.BOSS, EntityClassification.BOSS,
                    "Summon Chain: Spawns 3x Angry Prisoner Zombie Minions, which continuously produce Followers and Guard Zombies"),
            new DeadEndDatabase.BossDef("CORRUPTED_PIGMAN", "Corrupted Pigman", 20, ThreatLevel.BOSS, EntityClassification.BOSS,
                    "Summon Chain: Summons 3x Headless Pigmen charging units"),
            new DeadEndDatabase.BossDef("THE_WARDEN", "The Warden", 30, ThreatLevel.FINAL_BOSS, EntityClassification.FINAL_BOSS,
                    "Final Boss Abilities:",
                    "1. Summon Minions (Summons 6 Guard Zombies + 6 Drowned Wolves)",
                    "2. Fireball Mania (Rapid explosive fireball barrage)",
                    "3. Lightning Armageddon (Wide-area lightning strikes)",
                    "Also appears as final blockade boss during the last 60s of Escape mode")
    );

    // 2026 30+ Dedicated Enemy Types
    public static final List<DeadEndDatabase.EnemyDef> ENEMIES = Arrays.asList(
            // ==================== Tier 3: Critical Threat ====================
            new DeadEndDatabase.EnemyDef("DROWNED_WOLF", "Drowned Wolf", ThreatLevel.CRITICAL, EntityClassification.FAST_ENEMY, EnemyFamily.ZOMBIE_WOLF,
                    "Round 21+ major death cause! Ultra-fast speed swarm ambush"),
            new DeadEndDatabase.EnemyDef("KNIGHT_DROWNED", "Knight Drowned", ThreatLevel.CRITICAL, EntityClassification.CRITICAL_ENEMY, EnemyFamily.DROWNED,
                    "Major death cause! Wields Diamond Sword, huge single-hit burst damage"),
            new DeadEndDatabase.EnemyDef("TANK_ZOMBIE", "Tank Zombie", ThreatLevel.CRITICAL, EntityClassification.CRITICAL_ENEMY, EnemyFamily.ZOMBIE_BASE,
                    "Iron and chainmail armor, high defense, KNOCKBACK IMMUNE, primary wipeout cause"),
            new DeadEndDatabase.EnemyDef("NURSE_ZOMBIE", "Nurse Zombie", ThreatLevel.CRITICAL, EntityClassification.SPECIAL_ENEMY, EnemyFamily.ZOMBIE_BASE,
                    "Continuously heals all surrounding zombies in wide radius, top priority target"),
            new DeadEndDatabase.EnemyDef("SHADY_SKELETON", "Shady Skeleton", ThreatLevel.CRITICAL, EntityClassification.SPECIAL_ENEMY, EnemyFamily.SKELETON,
                    "Transparent body (only head visible), no hitbox outline, stealth archery"),
            new DeadEndDatabase.EnemyDef("INFERNO_PIGMAN", "Inferno Pigman", ThreatLevel.CRITICAL, EntityClassification.SPECIAL_ENEMY, EnemyFamily.PIGMAN,
                    "Continuous fire damage melee strikes"),
            new DeadEndDatabase.EnemyDef("TANK_DROWNED", "Tank Drowned", ThreatLevel.CRITICAL, EntityClassification.CRITICAL_ENEMY, EnemyFamily.DROWNED,
                    "Drowned armored tank unit"),
            new DeadEndDatabase.EnemyDef("HEADLESS_PIGMAN", "Headless Pigman", ThreatLevel.CRITICAL, EntityClassification.SUMMONED_ENEMY, EnemyFamily.PIGMAN,
                    "R20 Boss summoned charging headless pigman"),

            // ==================== Tier 2: High Threat ====================
            new DeadEndDatabase.EnemyDef("BABY_PRISONER_PIGMAN", "Baby Prisoner Pigman", ThreatLevel.HIGH, EntityClassification.FAST_ENEMY, EnemyFamily.PIGMAN,
                    "Small hitbox, fits into 1-block tunnels, high speed and attack"),
            new DeadEndDatabase.EnemyDef("BOMB_ZOMBIE", "Bomb Zombie", ThreatLevel.HIGH, EntityClassification.EXPLOSIVE_ENEMY, EnemyFamily.ZOMBIE_BASE,
                    "Throws bombs at range, secondary explosion upon death"),
            new DeadEndDatabase.EnemyDef("HUMAN_ZOMBIE", "Human Zombie", ThreatLevel.HIGH, EntityClassification.SPECIAL_ENEMY, EnemyFamily.ZOMBIE_BASE,
                    "Mid-range rapid 3-hit combo strikes"),
            new DeadEndDatabase.EnemyDef("FROST_ZOMBIE", "Frost Zombie", ThreatLevel.HIGH, EntityClassification.SPECIAL_ENEMY, EnemyFamily.ZOMBIE_BASE,
                    "Applies Slowness III upon hitting players"),
            new DeadEndDatabase.EnemyDef("KING_DROWNED", "King Drowned", ThreatLevel.HIGH, EntityClassification.RANGED_ENEMY, EnemyFamily.DROWNED,
                    "Throws piercing Prismarine Shards at range"),
            new DeadEndDatabase.EnemyDef("MURDER_ZOMBIE", "Murder Zombie", ThreatLevel.HIGH, EntityClassification.FAST_ENEMY, EnemyFamily.ZOMBIE_BASE,
                    "Round 15 large murder swarm"),
            new DeadEndDatabase.EnemyDef("MURDER_PIGMAN", "Murder Pigman", ThreatLevel.HIGH, EntityClassification.FAST_ENEMY, EnemyFamily.PIGMAN,
                    "Advanced aggressive pigman killer"),
            new DeadEndDatabase.EnemyDef("FLY_ZOMBIE", "Fly Zombie", ThreatLevel.HIGH, EntityClassification.RANGED_ENEMY, EnemyFamily.ZOMBIE_BASE,
                    "Airborne flight with fire attacks"),
            new DeadEndDatabase.EnemyDef("FLY_PIGMAN", "Fly Pigman", ThreatLevel.HIGH, EntityClassification.RANGED_ENEMY, EnemyFamily.PIGMAN,
                    "Airborne pigman with fire strikes"),
            new DeadEndDatabase.EnemyDef("ZOMBIE_WOLF_PRISON", "Prison Zombie Wolf", ThreatLevel.HIGH, EntityClassification.FAST_ENEMY, EnemyFamily.ZOMBIE_WOLF,
                    "Early fast wolf"),
            new DeadEndDatabase.EnemyDef("DROWNED_PRISON", "Prison Drowned", ThreatLevel.HIGH, EntityClassification.RANGED_ENEMY, EnemyFamily.DROWNED,
                    "Throws Prismarine Shards"),
            new DeadEndDatabase.EnemyDef("BLAZE_PRISON", "Boiler Blaze", ThreatLevel.HIGH, EntityClassification.RANGED_ENEMY, EnemyFamily.BLAZE,
                    "Boiler Room 9 blazes ambush"),
            new DeadEndDatabase.EnemyDef("ANGRY_MINION", "Angry Prisoner Minion", ThreatLevel.HIGH, EntityClassification.SUMMONED_ENEMY, EnemyFamily.ZOMBIE_BASE,
                    "Round 10 Boss first tier minion"),

            // ==================== Tier 1: Special Mechanism ====================
            new DeadEndDatabase.EnemyDef("GUARD_ZOMBIE", "Guard Zombie", ThreatLevel.MEDIUM, EntityClassification.SPECIAL_ENEMY, EnemyFamily.ZOMBIE_BASE, "Higher HP, summoned by Boss"),
            new DeadEndDatabase.EnemyDef("SCUBA_ZOMBIE", "Scuba Zombie", ThreatLevel.MEDIUM, EntityClassification.FAST_ENEMY, EnemyFamily.DROWNED, "High melee attack frequency"),
            new DeadEndDatabase.EnemyDef("BASKETBALL_ZOMBIE", "Basketball Zombie", ThreatLevel.MEDIUM, EntityClassification.SPECIAL_ENEMY, EnemyFamily.ZOMBIE_BASE, "Special throw/slam animation"),
            new DeadEndDatabase.EnemyDef("PRISONER_SKELETON", "Prisoner Skeleton", ThreatLevel.MEDIUM, EntityClassification.RANGED_ENEMY, EnemyFamily.SKELETON, "Ranged archery with high knockback"),
            new DeadEndDatabase.EnemyDef("CELLED_PIGMAN_FOLLOWER", "Celled Pigman Follower", ThreatLevel.MEDIUM, EntityClassification.SUMMONED_ENEMY, EnemyFamily.PIGMAN, "Round 6 mob"),
            new DeadEndDatabase.EnemyDef("ANGRY_FOLLOWER", "Angry Prisoner Follower", ThreatLevel.MEDIUM, EntityClassification.SUMMONED_ENEMY, EnemyFamily.ZOMBIE_BASE, "Spawned by Minions"),

            // ==================== Tier 0: Common Enemy ====================
            new DeadEndDatabase.EnemyDef("PRISONER_ZOMBIE", "Prisoner Zombie", ThreatLevel.LOW, EntityClassification.NORMAL_ENEMY, EnemyFamily.ZOMBIE_BASE, "Base prisoner melee zombie"),
            new DeadEndDatabase.EnemyDef("CELLED_PRISONER_ZOMBIE", "Celled Prisoner Zombie", ThreatLevel.LOW, EntityClassification.NORMAL_ENEMY, EnemyFamily.ZOMBIE_BASE, "Cell block variant"),
            new DeadEndDatabase.EnemyDef("PRISONER_PIGMAN", "Prisoner Pigman", ThreatLevel.LOW, EntityClassification.NORMAL_ENEMY, EnemyFamily.PIGMAN, "Base prisoner pigman"),
            new DeadEndDatabase.EnemyDef("CELLED_PRISONER_PIGMAN", "Celled Prisoner Pigman", ThreatLevel.LOW, EntityClassification.NORMAL_ENEMY, EnemyFamily.PIGMAN, "Cell block pigman variant")
    );

    // Prison Key Round Events
    public static final List<SpecialEvent> SPECIAL_EVENTS = Arrays.asList(
            new SpecialEvent("PRISON_R6_FOLLOWER", "Round 6: Celled Pigman Follower", ZombiesMap.PRISON, 6, "ENEMY_WAVE", "Celled Pigman Followers spawn"),
            new SpecialEvent("PRISON_R10_ANGRY", "Round 10: Angry Prisoner Zombie Boss", ZombiesMap.PRISON, 10, "BOSS_SPAWN", "Angry Prisoner Zombie and 3-tier minion waves!"),
            new SpecialEvent("PRISON_R11_TANK", "Round 11+: Tank Zombie (Knockback Immune)", ZombiesMap.PRISON, 11, "ENEMY_WAVE", "Tank Zombies begin appearing"),
            new SpecialEvent("PRISON_R15_MURDER", "Round 15: Murder Zombie / Pigman Wave", ZombiesMap.PRISON, 15, "ENEMY_WAVE", "Murder Zombie swarm arrives"),
            new SpecialEvent("PRISON_R20_CORRUPTED", "Round 20: Corrupted Pigman Boss", ZombiesMap.PRISON, 20, "BOSS_SPAWN", "Corrupted Pigman and Headless charging units!"),
            new SpecialEvent("PRISON_R21_DROWNED_WOLF", "Round 21+: Drowned Wolf Wave", ZombiesMap.PRISON, 21, "ENEMY_WAVE", "Deadly high speed Drowned Wolves spawn in swarms"),
            new SpecialEvent("PRISON_R27_KNIGHT", "Round 27-29: Knight Drowned Climax Wave", ZombiesMap.PRISON, 27, "ENEMY_WAVE", "Diamond sword Knight Drowned and Nurse Zombies!"),
            new SpecialEvent("PRISON_R30_WARDEN", "Round 30: The Warden Final Boss", ZombiesMap.PRISON, 30, "BOSS_SPAWN", "The Warden boss: minions, fireballs, and lightning armageddon!")
    );
}
