package arcadium.clientother.zombies.database;

import arcadium.clientother.zombies.data.*;
import java.util.Arrays;
import java.util.List;

public class BadBloodDatabase {
    public static final ZombiesMap MAP = ZombiesMap.BAD_BLOOD;
    public static final int MAX_ROUNDS = 30;

    // 房间列表 (支持中英文双语)
    public static final List<String> ROOMS = Arrays.asList(
            "Courtyard", "庭院", "院子", "前院",
            "Mansion", "豪宅", "大厦", "主宅",
            "Crypt", "地穴", "地下墓穴", "地窖",
            "Dungeon", "地牢", "地下监牢",
            "Library", "图书馆", "书房",
            "Balcony", "阳台", "露台",
            "Great Hall", "大厅", "大礼堂", "礼堂",
            "Graveyard", "墓地", "坟场"
    );

    // Mini-Boss 独立追踪定义
    public static class MiniBossDef {
        public String id;
        public String name;
        public String triggerLocation;
        public String feature;
        public ThreatLevel threat = ThreatLevel.HIGH;

        public MiniBossDef(String id, String name, String triggerLocation, String feature) {
            this.id = id;
            this.name = name;
            this.triggerLocation = triggerLocation;
            this.feature = feature;
        }
    }

    public static final List<MiniBossDef> MINI_BOSSES = Arrays.asList(
            new MiniBossDef("LILY", "Lily (莉莉)", "Mansion", "与 Ellie 双生协同作战"),
            new MiniBossDef("ELLIE", "Ellie (艾莉 - 幼狼)", "Mansion", "掉落高危爆炸可可豆"),
            new MiniBossDef("CLARENCE", "Clarence (克莱伦斯 - 雷电剑士)", "Balcony / Power", "黄色锁甲、石剑、通电触发、雷电特效"),
            new MiniBossDef("ADAM", "Adam (亚当 - 图书馆双生)", "Library", "图书馆一号 Mini-Boss"),
            new MiniBossDef("STEVE", "Steve (史蒂夫 - 图书馆双生)", "Library", "图书馆二号 Mini-Boss"),
            new MiniBossDef("GERTRUDE", "Gertrude (格特鲁德 - 墓地巨兽)", "Graveyard", "墓地超高血量 Mini-Boss")
    );

    // Boss 定义
    public static final List<DeadEndDatabase.BossDef> BOSSES = Arrays.asList(
            new DeadEndDatabase.BossDef("KING_SLIME", "King Slime (巨型史莱姆王)", 10, ThreatLevel.BOSS, EntityClassification.BOSS,
                    "巨型跳跃重击", "分裂召唤史莱姆潮"),
            new DeadEndDatabase.BossDef("WITHER", "Wither (大厅凋灵领主)", 20, ThreatLevel.BOSS, EntityClassification.BOSS,
                    "大厅 (Great Hall) 专属 Boss", "凋灵之首高伤投掷", "护甲防御状态"),
            new DeadEndDatabase.BossDef("HEROBRINE", "Herobrine (最终 Boss - 恶灵实体)", 30, ThreatLevel.FINAL_BOSS, EntityClassification.FINAL_BOSS,
                    "全图瞬移", "雷电轰顶", "召唤隐形僵尸 (Invisible Zombie)", "召唤 Herobrine 随从")
    );

    // 特殊小怪定义
    public static final List<DeadEndDatabase.EnemyDef> ENEMIES = Arrays.asList(
            new DeadEndDatabase.EnemyDef("SLIME_ZOMBIE", "粘液僵尸 (Slime Zombie)", ThreatLevel.MEDIUM, EntityClassification.SPECIAL_ENEMY, "附带强击退效果"),
            new DeadEndDatabase.EnemyDef("WITCH", "女巫 (Witch)", ThreatLevel.HIGH, EntityClassification.RANGED_ENEMY, "投掷剧毒/瞬间伤害药水、自身高频回血"),
            new DeadEndDatabase.EnemyDef("WEREWOLF", "狼人 (Werewolf)", ThreatLevel.HIGH, EntityClassification.SPECIAL_ENEMY, "高血量、近战超高单发伤害"),
            new DeadEndDatabase.EnemyDef("WITHER_ZOMBIE", "凋灵僵尸 (Wither Zombie)", ThreatLevel.CRITICAL, EntityClassification.CRITICAL_ENEMY, "高爆发近战攻击、附带凋灵减益"),
            new DeadEndDatabase.EnemyDef("WITHER_SKELETON", "重装凋灵骷髅 (Wither Skeleton)", ThreatLevel.CRITICAL, EntityClassification.CRITICAL_ENEMY, "铁盔装甲、爆头减伤防御"),
            new DeadEndDatabase.EnemyDef("CREEPER", "苦力怕 (Creeper)", ThreatLevel.HIGH, EntityClassification.EXPLOSIVE_ENEMY, "潜行无声接近自爆"),
            new DeadEndDatabase.EnemyDef("CHARGED_CREEPER", "高压闪电苦力怕 (Charged Creeper)", ThreatLevel.CRITICAL, EntityClassification.EXPLOSIVE_ENEMY, "受攻击/雷击引发毁伤级超大范围爆炸"),
            new DeadEndDatabase.EnemyDef("INVISIBLE_ZOMBIE", "隐形僵尸 (Invisible Zombie)", ThreatLevel.CRITICAL, EntityClassification.SPECIAL_ENEMY, "完全透明潜行、必须依靠物理实体坐标探测"),
            new DeadEndDatabase.EnemyDef("HEROBRINE_MINION", "Herobrine 随从 (Minion)", ThreatLevel.CRITICAL, EntityClassification.SUMMONED_ENEMY, "瞬移贴脸突袭"),
            new DeadEndDatabase.EnemyDef("CAVE_SPIDER", "洞穴蜘蛛 (Cave Spider)", ThreatLevel.MEDIUM, EntityClassification.SPECIAL_ENEMY, "狭窄地牢高速爬行穿墙")
    );

    // Bad Blood 回合绑定特殊事件
    public static final List<SpecialEvent> SPECIAL_EVENTS = Arrays.asList(
            new SpecialEvent("BB_R10_KING_SLIME", "Round 10: King Slime Boss 登场", ZombiesMap.BAD_BLOOD, 10, "BOSS_SPAWN", "巨型史莱姆王 King Slime 生成"),
            new SpecialEvent("BB_R20_WITHER", "Round 20: Wither 大厅凋灵领主", ZombiesMap.BAD_BLOOD, 20, "BOSS_SPAWN", "大厅开放，凋灵 Boss 登场"),
            new SpecialEvent("BB_R30_HEROBRINE", "Round 30: Herobrine 最终 Boss", ZombiesMap.BAD_BLOOD, 30, "BOSS_SPAWN", "Herobrine 终极决战降临")
    );
}
