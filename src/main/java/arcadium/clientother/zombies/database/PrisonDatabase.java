package arcadium.clientother.zombies.database;

import arcadium.clientother.zombies.data.*;
import java.util.Arrays;
import java.util.List;

public class PrisonDatabase {
    public static final ZombiesMap MAP = ZombiesMap.PRISON;
    public static final int MAX_ROUNDS = 30;

    // 13 大专属房间 (支持中英文双语)
    public static final List<String> ROOMS = Arrays.asList(
            "Cell Block", "牢房区", "监房",
            "Corridors", "走廊", "过道",
            "Cafeteria", "餐厅", "食堂",
            "Kitchen", "厨房",
            "Yard", "庭院", "操场", "活动场",
            "Basement Corridors", "地下走廊", "地下过道",
            "The Deep", "深渊", "深水区", "深处",
            "Boiler Room", "锅炉房", "动力室",
            "Offices", "办公室", "办公区",
            "Manager's Office", "经理办公室", "主管办公室",
            "The Courts", "法庭", "球场",
            "Alleyway", "小巷", "后巷",
            "Head Manager's Office", "总管办公室", "典狱长办公室"
    );

    // 四色 Key Pass 定义
    public static final List<KeyPassState> KEY_PASSES = Arrays.asList(
            new KeyPassState("GREEN", "绿色门禁卡 (Green Key Pass)"),
            new KeyPassState("YELLOW", "黄色门禁卡 (Yellow Key Pass)"),
            new KeyPassState("RED", "红色门禁卡 (Red Key Pass)"),
            new KeyPassState("BLACK", "黑色高级门禁卡 (Black Key Pass)")
    );

    // 核心 Boss
    public static final DeadEndDatabase.BossDef THE_WARDEN = new DeadEndDatabase.BossDef(
            "THE_WARDEN", "典狱长 (The Warden - Round 30 Boss)", 30, ThreatLevel.FINAL_BOSS, EntityClassification.FINAL_BOSS,
            "监狱专属最终 Boss", "高爆发重击", "召唤防暴警备僵尸潮"
    );

    // 专属武器
    public static class WeaponDef {
        public String id;
        public String name;
        public String feature;

        public WeaponDef(String id, String name, String feature) {
            this.id = id;
            this.name = name;
            this.feature = feature;
        }
    }

    public static final List<WeaponDef> WEAPONS = Arrays.asList(
            new WeaponDef("NAIL_GUN", "射钉枪 (Nail Gun)", "近程多重弹射、刷取金币极佳"),
            new WeaponDef("RAIL_GUN", "电磁轨道炮 (Rail Gun)", "高爆发线型贯穿高伤、紧急清场利器"),
            new WeaponDef("DOUBLE_BARREL", "双管猎枪 (Double Barrel Shotgun)", "近战超高单体爆发伤害"),
            new WeaponDef("THE_BALLER", "保龄重球 (The Baller)", "特殊近战强力控场武器"),
            new WeaponDef("BLACKHOLE_GUN", "黑洞引力枪 (Blackhole Gun - 秘密武器)", "释放黑洞引力场大范围聚怪牵引与湮灭")
    );

    // 危险即死区域 (Hazard Zone)
    public static final HazardZone THE_DEEP_HAZARD = new HazardZone(
            "THE_DEEP_ELECTRIFIED", ZombiesMap.PRISON, "深水区通电即死危险带 (Electrified Water in The Deep)", ThreatLevel.INSTANT_FAIL
    );

    // Prison 回合绑定特殊事件
    public static final List<SpecialEvent> SPECIAL_EVENTS = Arrays.asList(
            new SpecialEvent("PRISON_R30_WARDEN", "Round 30: The Warden 典狱长 Boss", ZombiesMap.PRISON, 30, "BOSS_SPAWN", "监狱终极 Boss 典狱长登场")
    );
}
