package arcadium.clientother.zombies.data;

/**
 * 回合绑定特殊事件记录 (提示词 §11 / §17 / §23 / §38)
 * 记录各地图特定回合触发的 Boss 出现、特殊怪潮、机制变化等关键事件
 */
public class SpecialEvent {
    public String id;
    public String displayName;
    public ZombiesMap map;
    public int triggerRound;         // 触发回合
    public String eventType;         // "BOSS_SPAWN", "ENEMY_WAVE", "MECHANIC_CHANGE", "ITEM_SPAWN", "SPLIT_ON_DEATH"
    public String description;
    public boolean triggered = false;
    public long triggeredTick = 0;

    public SpecialEvent(String id, String displayName, ZombiesMap map, int triggerRound, String eventType, String description) {
        this.id = id;
        this.displayName = displayName;
        this.map = map;
        this.triggerRound = triggerRound;
        this.eventType = eventType;
        this.description = description;
    }
}
