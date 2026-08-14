package arcadium.clientother.zombies.database;

import arcadium.clientother.zombies.data.*;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class DeadEndDatabase {
    public static final ZombiesMap MAP = ZombiesMap.DEAD_END;
    public static final int MAX_ROUNDS = 30;

    // 房间列表 (支持中英文双语)
    public static final List<String> ROOMS = Arrays.asList(
            "Spawn", "出生点", "复活点",
            "Office", "办公室",
            "Hotel", "旅馆", "酒店",
            "Gallery", "画廊", "美术馆",
            "Apartments", "公寓", "居民楼",
            "Power Station", "发电站", "电力站", "变电站",
            "Garden", "花园", "庭院",
            "Rooftop", "天台", "屋顶"
    );

    // Lucky Chest 候选房间 (支持中英文双语)
    public static final List<String> LUCKY_CHEST_ROOMS = Arrays.asList(
            "Office", "办公室",
            "Gallery", "画廊", "美术馆",
            "Power Station", "发电站", "电力站",
            "Apartments", "公寓",
            "Hotel", "旅馆", "酒店"
    );

    // Boss 定义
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
            new BossDef("BOMBIE", "Bombie (自爆僵尸王)", 10, ThreatLevel.BOSS, EntityClassification.BOSS,
                    "定时自爆", "召唤迷你自爆怪 (Li'l Bombie)", "免击退"),
            new BossDef("INFERNO", "Inferno (炼狱烈焰王)", 20, ThreatLevel.BOSS, EntityClassification.BOSS,
                    "烈焰攻击", "火球投掷", "火焰路径", "免击退"),
            new BossDef("BROODMOTHER", "Broodmother (母巢守护者)", 30, ThreatLevel.FINAL_BOSS, EntityClassification.FINAL_BOSS,
                    "全图激光扫射", "高危终极Boss", "召唤高频随从")
    );

    // 特殊小怪定义
    public static class EnemyDef {
        public String id;
        public String name;
        public ThreatLevel threat;
        public EntityClassification classification;
        public String feature;

        public EnemyDef(String id, String name, ThreatLevel threat, EntityClassification classification, String feature) {
            this.id = id;
            this.name = name;
            this.threat = threat;
            this.classification = classification;
            this.feature = feature;
        }
    }

    public static final List<EnemyDef> ENEMIES = Arrays.asList(
            new EnemyDef("NORMAL_ZOMBIE", "普通僵尸 (Normal Zombie)", ThreatLevel.LOW, EntityClassification.NORMAL_ENEMY, "基础近战"),
            new EnemyDef("EMPOWERED_ZOMBIE", "强化僵尸 (Empowered Zombie)", ThreatLevel.MEDIUM, EntityClassification.SPECIAL_ENEMY, "移速更快、攻击力更高"),
            new EnemyDef("PIG_ZOMBIE", "猪人僵尸 (Pig Zombie)", ThreatLevel.MEDIUM, EntityClassification.SPECIAL_ENEMY, "火焰与燃烧免疫"),
            new EnemyDef("MAGMA_ZOMBIE", "岩浆僵尸 (Magma Zombie)", ThreatLevel.MEDIUM, EntityClassification.SPECIAL_ENEMY, "死后分裂为 3 个岩浆怪"),
            new EnemyDef("LIL_BOMBIE", "迷你炸药怪 (Li'l Bombie)", ThreatLevel.HIGH, EntityClassification.EXPLOSIVE_ENEMY, "接近或死亡时发生高危爆炸"),
            new EnemyDef("FIRE_ZOMBIE", "烈焰僵尸 (Fire Zombie)", ThreatLevel.HIGH, EntityClassification.SPECIAL_ENEMY, "使被击中玩家持续着火"),
            new EnemyDef("ZOMBIE_WOLF", "狂暴僵尸狼 (Zombie Wolf)", ThreatLevel.HIGH, EntityClassification.FAST_ENEMY, "极速移动并能快速破窗"),
            new EnemyDef("BLAZE", "烈焰人 (Blaze)", ThreatLevel.HIGH, EntityClassification.RANGED_ENEMY, "空中漂浮远程三连发火球"),
            new EnemyDef("SKELEFISH", "骷髅射手 (Skeleton / Skelefish)", ThreatLevel.HIGH, EntityClassification.RANGED_ENEMY, "远程高频射击"),
            new EnemyDef("GUARDIAN_ZOMBIE", "守卫者僵尸 (Guardian Zombie)", ThreatLevel.CRITICAL, EntityClassification.RANGED_ENEMY, "锁定型高伤激光射线攻击"),
            new EnemyDef("ENDER_ZOMBIE", "末影僵尸 (Ender Zombie)", ThreatLevel.CRITICAL, EntityClassification.CRITICAL_ENEMY, "高速移动、免击退、死后生成末影螨")
    );

    // 机器与 Perk 列表
    public static final List<MachineState> MACHINES = Arrays.asList(
            new MachineState("ULTIMATE_MACHINE", "终极强化机 (Ultimate Machine)", "Garden", 1500),
            new MachineState("FLAME_BULLETS", "火焰弹药机 (Flame Bullets)", "Hotel", 500),
            new MachineState("FROZEN_BULLETS", "冰冻弹药机 (Frozen Bullets)", "Hotel", 500),
            new MachineState("SPEED_PERK", "加速机 (Speed Perk)", "Gallery", 500),
            new MachineState("FAST_REVIVE", "快速救援机 (Fast Revive)", "Spawn", 500),
            new MachineState("FAST_FIRE", "快速射击机 (Quick Fire / Fast-Fire)", "Apartments", 500),
            new MachineState("EXTRA_HEALTH", "额外生命机 (Extra Health)", "Rooftop", 1000),
            new MachineState("EXTRA_WEAPON", "额外武器栏位 (Extra Weapon)", "Rooftop", 2000),
            new MachineState("TEAM_MACHINE", "团队支援机 (Team Machine)", "Rooftop", 2000),
            new MachineState("POWER_SWITCH", "电力总开关 (Power Switch)", "Power Station", 0)
    );

    // 提示词 §11: Dead End 回合绑定特殊事件
    public static final List<SpecialEvent> SPECIAL_EVENTS = Arrays.asList(
            new SpecialEvent("DE_R10_BOMBIE", "Round 10: Bombie Boss 登场", ZombiesMap.DEAD_END, 10, "BOSS_SPAWN", "自爆僵尸王 Bombie 生成"),
            new SpecialEvent("DE_R15_BLAZES", "Round 15: 烈焰人大军来袭", ZombiesMap.DEAD_END, 15, "ENEMY_WAVE", "大量远程烈焰人 (Blaze) 出现"),
            new SpecialEvent("DE_R20_INFERNO", "Round 20: Inferno Boss 登场", ZombiesMap.DEAD_END, 20, "BOSS_SPAWN", "炼狱烈焰王 Inferno 生成"),
            new SpecialEvent("DE_R22_GUARDIANS", "Round 22+: Guardian 高危远程怪", ZombiesMap.DEAD_END, 22, "ENEMY_WAVE", "守卫者僵尸 (Guardian Zombie) 开始出现"),
            new SpecialEvent("DE_R23_ENDER", "Round 23+: Ender Zombie 极速免击退", ZombiesMap.DEAD_END, 23, "ENEMY_WAVE", "末影僵尸 (Ender Zombie) 开始出现"),
            new SpecialEvent("DE_R30_BROODMOTHER", "Round 30: Broodmother Final Boss", ZombiesMap.DEAD_END, 30, "BOSS_SPAWN", "母巢守护者 Broodmother 最终 Boss 登场"),
            new SpecialEvent("DE_LIL_BOMBIE_SPAWN", "Li'l Bombie 召唤", ZombiesMap.DEAD_END, 0, "SPLIT_ON_DEATH", "Boss Bombie 会持续召唤迷你自爆怪"),
            new SpecialEvent("DE_MAGMA_SPLIT", "Magma Cube 分裂", ZombiesMap.DEAD_END, 0, "SPLIT_ON_DEATH", "岩浆僵尸 (Magma Zombie) 死后分裂为 3 个岩浆怪"),
            new SpecialEvent("DE_ENDERMITE_SPAWN", "Endermite 死后生成", ZombiesMap.DEAD_END, 0, "SPLIT_ON_DEATH", "末影僵尸 (Ender Zombie) 死后产生末影螨"),
            new SpecialEvent("DE_GUARDIAN_LASER", "Guardian Laser 攻击", ZombiesMap.DEAD_END, 0, "MECHANIC_CHANGE", "守卫者僵尸使用高伤锁定激光射线")
    );
}
