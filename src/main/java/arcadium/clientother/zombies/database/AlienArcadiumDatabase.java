package arcadium.clientother.zombies.database;

import arcadium.clientother.zombies.data.*;
import java.util.Arrays;
import java.util.List;

public class AlienArcadiumDatabase {
    public static final ZombiesMap MAP = ZombiesMap.ALIEN_ARCADIUM;
    public static final int MAX_ROUNDS = 105;

    // 房间列表 (支持中英文双语)
    public static final List<String> ROOMS = Arrays.asList(
            "Park Entrance", "公园入口", "游乐园入口", "正门入口",
            "Bumper Cars", "碰碰车", "碰碰车场",
            "Ferris Wheel", "摩天轮",
            "Roller Coaster", "过山车"
    );

    // 专属终极瞬灭 Boss (Round 101 - 5 秒倒计时窗口)
    public static final DeadEndDatabase.BossDef WORLD_ENDER = new DeadEndDatabase.BossDef(
            "WORLD_ENDER", "World Ender (终焉灭世者 - 5秒必杀窗口)", 101, ThreatLevel.INSTANT_FAIL, EntityClassification.FINAL_BOSS,
            "⚠️ 必须在 5 秒倒计时窗口内全员集火秒杀，超时立即灭队全员死亡！"
    );

    // 高危与特殊怪数据库 (覆盖 105 波全流程)
    public static final List<DeadEndDatabase.EnemyDef> ENEMIES = Arrays.asList(
            new DeadEndDatabase.EnemyDef("ALIEN", "外星僵尸 (Alien)", ThreatLevel.LOW, EntityClassification.NORMAL_ENEMY, "外星基础敌人"),
            new DeadEndDatabase.EnemyDef("EYE_HUNTER", "猎眼者 (Eye Hunter)", ThreatLevel.MEDIUM, EntityClassification.RANGED_ENEMY, "远程单发高频射线"),
            new DeadEndDatabase.EnemyDef("WORM_ZOMBIE", "蠕虫僵尸 (Worm Zombie)", ThreatLevel.MEDIUM, EntityClassification.SPECIAL_ENEMY, "被击杀后持续分裂出多只小型蠕虫变体"),
            new DeadEndDatabase.EnemyDef("SPACE_BLASTER", "太空射击兵 (Space Blaster)", ThreatLevel.HIGH, EntityClassification.RANGED_ENEMY, "密集远程弹幕、后期出现高危微型变体"),
            new DeadEndDatabase.EnemyDef("CHAGLUGLU", "漂浮水母怪 (Chagluglu)", ThreatLevel.MEDIUM, EntityClassification.SPECIAL_ENEMY, "空中悬浮漂浮、近战干扰"),
            new DeadEndDatabase.EnemyDef("GHAST", "恶魂 (Ghast)", ThreatLevel.HIGH, EntityClassification.RANGED_ENEMY, "全图高空飞行、大范围高爆火球轰炸"),
            new DeadEndDatabase.EnemyDef("ZOMBIE_WOLF_AA", "AA狂暴狼 (Zombie Wolf)", ThreatLevel.CRITICAL, EntityClassification.FAST_ENEMY, "超高速度破窗与围攻"),
            new DeadEndDatabase.EnemyDef("DA_BOMB", "大爆弹僵尸 (Da Bomb)", ThreatLevel.CRITICAL, EntityClassification.EXPLOSIVE_ENEMY, "高血量巨型自爆怪"),
            new DeadEndDatabase.EnemyDef("BLAZE_AA", "强化烈焰人 (AA Blaze)", ThreatLevel.CRITICAL, EntityClassification.RANGED_ENEMY, "强化型高频火球齐射"),
            new DeadEndDatabase.EnemyDef("FIRE_LORD", "烈焰领主 (Fire Lord)", ThreatLevel.CRITICAL, EntityClassification.SPECIAL_ENEMY, "超高伤害近战、持续生成高阶岩浆怪"),
            new DeadEndDatabase.EnemyDef("MOLTEN_ZOMBIE", "熔岩僵尸 (Molten Zombie)", ThreatLevel.CRITICAL, EntityClassification.SPECIAL_ENEMY, "附带极端灼烧与持续伤害"),
            new DeadEndDatabase.EnemyDef("GUARDIAN_ZOMBIE_AA", "高阶守卫者 (AA Guardian)", ThreatLevel.CRITICAL, EntityClassification.RANGED_ENEMY, "超长距离高伤穿透激光"),
            new DeadEndDatabase.EnemyDef("CHARGED_CREEPER_AA", "AA高压苦力怕", ThreatLevel.CRITICAL, EntityClassification.EXPLOSIVE_ENEMY, "中枪即刻诱发超大范围自爆"),
            new DeadEndDatabase.EnemyDef("RAINBOW_GIANT", "彩虹巨人 (Rainbow Giant)", ThreatLevel.CRITICAL, EntityClassification.BOSS, "极高血量巨型实体、高威胁近战踩踏"),
            new DeadEndDatabase.EnemyDef("THE_OLD_ONE", "古老者 (The Old One)", ThreatLevel.CRITICAL, EntityClassification.BOSS, "AA 第二危险等级核心精英Boss")
    );

    // AA 专属 Lucky Chest 武器与技能池 (固定在 Roller Coaster)
    public static final List<String> LUCKY_CHEST_WEAPONS = Arrays.asList(
            "火焰发射器 (Flamethrower)",
            "双管霰弹枪 (Double Barrel Shotgun)",
            "彩虹步枪 (Rainbow Rifle)",
            "强力拳套 (The Puncher)",
            "电磁电击枪 (Zombie Zapper)",
            "掘金者 (Gold Digger)",
            "雷霆引力杖 (Lightning Rod - 特殊技能)",
            "团队群体治疗 (Heal Skill - 特殊技能)"
    );

    // AA 专属 Power-Up
    public static final List<PowerUpState> SPECIAL_POWERUPS = Arrays.asList(
            new PowerUpState("SHOPPING_SPREE", "大减价甩卖 (Shopping Spree)", 20),
            new PowerUpState("CARPENTER", "全图木匠修窗 (Carpenter)", 0),
            new PowerUpState("BONUS_GOLD", "全队额外奖励金币 (Bonus Gold +500)", 0)
    );

    // AA 回合绑定特殊事件
    public static final List<SpecialEvent> SPECIAL_EVENTS = Arrays.asList(
            new SpecialEvent("AA_R101_WORLD_ENDER", "Round 101: World Ender 终焉灭世者", ZombiesMap.ALIEN_ARCADIUM, 101, "BOSS_SPAWN", "5 秒即死倒计时终极 Boss 降临！")
    );
}
