package arcadium.clientother.zombies.data;

public enum EntityClassification {
    FINAL_BOSS("最终Boss"),
    BOSS("关卡Boss"),
    MINI_BOSS("精英小Boss"),
    CRITICAL_ENEMY("极高危敌人"),
    SPECIAL_ENEMY("特殊功能敌人"),
    FAST_ENEMY("高速突进敌人"),
    RANGED_ENEMY("远程射击敌人"),
    EXPLOSIVE_ENEMY("自爆爆炸敌人"),
    NORMAL_ENEMY("普通敌人"),
    SUMMONED_ENEMY("召唤随从");

    private final String description;

    EntityClassification(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }
}
