package arcadium.clientother.zombies.data;

import java.util.UUID;

public class IndicatorTarget implements Comparable<IndicatorTarget> {
    public String id;
    public String displayName;
    public UUID uuid;
    public int entityId;

    public double x;
    public double y;
    public double z;

    public double distance;
    public double horizontalAngle; // -180 to 180 degrees relative to player camera (negative = left, positive = right)
    public double verticalAngle;   // pitch angle difference

    public IndicatorType type;
    public ThreatLevel threat;

    public float health;
    public float maxHealth;
    public float confidence;

    public IndicatorTarget() {}

    public IndicatorTarget(String id, String displayName, int entityId, UUID uuid,
                           double x, double y, double z, double distance,
                           double horizontalAngle, double verticalAngle,
                           IndicatorType type, ThreatLevel threat,
                           float health, float maxHealth, float confidence) {
        this.id = id != null ? id : "UNKNOWN";
        this.displayName = displayName;
        this.entityId = entityId;
        this.uuid = uuid;
        this.x = x;
        this.y = y;
        this.z = z;
        this.distance = distance;
        this.horizontalAngle = horizontalAngle;
        this.verticalAngle = verticalAngle;
        this.type = type;
        this.threat = threat != null ? threat : ThreatLevel.LOW;
        this.health = health;
        this.maxHealth = maxHealth;
        this.confidence = confidence;
    }

    public boolean isLeft() {
        return horizontalAngle < -15.0;
    }

    public boolean isRight() {
        return horizontalAngle > 15.0;
    }

    public boolean isCenter() {
        return Math.abs(horizontalAngle) <= 15.0;
    }

    /**
     * 计算目标的综合威胁权重分值 (用于多目标竞争时的绝对排序)
     */
    public int getSpecificTargetWeight() {
        String upper = id.toUpperCase();

        // 1. SSS 团灭级 (World Ender)
        if (upper.contains("WORLD_ENDER")) return 10000;

        // 2. SS 级 (生存级 Boss / 极危 Boss)
        if (upper.contains("OLD_ONE")) return 9000;
        if (upper.contains("RAINBOW_GIANT")) return 8900;
        if (upper.contains("WARDEN")) return 8800;
        if (upper.contains("HEROBRINE") && !upper.contains("MINION")) return 8700;

        // 3. S 级 (致命核心非 Boss 小怪，威胁超越常规 Boss)
        if (upper.contains("ENDER_ZOMBIE")) return 8200; // 最危险普通怪，免击退
        if (upper.contains("GUARDIAN")) return 8100;     // 第二危险怪，穿透高伤激光
        if (upper.contains("DROWNED_WOLF")) return 8000; // Prison R21+ 核心死因水鬼狼
        if (upper.contains("KNIGHT_DROWNED")) return 7900; // 钻石剑高伤
        if (upper.contains("TANK_ZOMBIE")) return 7800;  // 免击退超肉坦克
        if (upper.contains("HEROBRINE_MINION")) return 7700; // 瞬移贴脸
        if (upper.contains("WITHER_SKELETON")) return 7600; // 铁盔挡爆头
        if (upper.contains("NURSE_ZOMBIE")) return 7500;  // 全场群体回血
        if (upper.contains("CHARGED_CREEPER")) return 7400; // 高压自爆
        if (upper.contains("INVISIBLE_ZOMBIE") || upper.contains("SENTINEL")) return 7300; // 潜行隐身
        if (upper.contains("SHADY_SKELETON")) return 7200; // 隐形骷髅

        // 4. 关卡级常规 Boss
        if (upper.contains("ANGRY_PRISONER")) return 6800;
        if (upper.contains("CORRUPTED_PIGMAN")) return 6700;
        if (upper.contains("BROODMOTHER")) return 6600;
        if (upper.contains("INFERNO")) return 6500;
        if (upper.contains("KING_SLIME")) return 6400;
        if (upper.contains("WITHER") && !upper.contains("SKELETON") && !upper.contains("ZOMBIE")) return 6300;
        if (upper.contains("BOMBIE")) return 6200;
        if (upper.contains("FIRE_LORD")) return 6100;
        if (upper.contains("MOLTEN")) return 6050;
        if (upper.contains("GIANT")) return 6000;
        if (upper.contains("CLOWN")) return 5900;

        // 5. A 级高威胁目标
        if (upper.contains("BLAZE")) return 5000;
        if (upper.contains("SKELEFISH")) return 4900;
        if (upper.contains("DA_BOMB")) return 4800;
        if (upper.contains("WITCH")) return 4700;
        if (upper.contains("BOMB") && !upper.contains("BOMBIE")) return 4600;
        if (upper.contains("INFERNO_PIGMAN")) return 4500;
        if (upper.contains("MURDER_PIGMAN")) return 4400;
        if (upper.contains("KING_DROWNED")) return 4300;
        if (upper.contains("ENDERMITE")) return 4550;
        if (upper.contains("SILVERFISH")) return 4350;
        if (upper.contains("BABY_ZOMBIE")) return 4250;
        if (upper.contains("FROST_ZOMBIE")) return 4200;
        if (upper.contains("WOLF")) return 4100;
        if (upper.contains("WEREWOLF")) return 4000;
        if (upper.contains("WITHER_ZOMBIE")) return 3900;
        if (upper.contains("FIRE_ZOMBIE")) return 3800;
        if (upper.contains("BABY_PRISONER_PIGMAN")) return 3700;
        if (upper.contains("SPACE_BLASTER")) return 3600;
        if (upper.contains("DROWNED")) return 3500;
        if (upper.contains("PRISONER_SKELETON")) return 3400;

        // 基础默认权重
        return this.threat.getPriority() * 10;
    }

    @Override
    public int compareTo(IndicatorTarget o) {
        if (o == null) return -1;

        // 1. 核心目标绝对分值优先级
        int weightCompare = Integer.compare(o.getSpecificTargetWeight(), this.getSpecificTargetWeight());
        if (weightCompare != 0) return weightCompare;

        // 2. 威胁等级分值
        int threatCompare = Integer.compare(o.threat.getPriority(), this.threat.getPriority());
        if (threatCompare != 0) return threatCompare;

        // 3. 距离越近优先级越高
        int distCompare = Double.compare(this.distance, o.distance);
        if (distCompare != 0) return distCompare;

        // 4. 置信度
        return Float.compare(o.confidence, this.confidence);
    }
}
