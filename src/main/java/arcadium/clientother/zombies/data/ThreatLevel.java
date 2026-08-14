package arcadium.clientother.zombies.data;

import arcadium.clientother.util.text.I18n;

public enum ThreatLevel {
    INSTANT_FAIL(100, "瞬灭级 (5秒必杀)"),
    FINAL_BOSS(90, "最终Boss"),
    BOSS(80, "主要Boss"),
    CRITICAL(70, "极度危险"),
    HIGH(50, "高危威胁"),
    MEDIUM(30, "中等威胁"),
    LOW(10, "普通威胁");

    private final int priority;
    private final String description;

    ThreatLevel(int priority, String description) {
        this.priority = priority;
        this.description = description;
    }

    public int getPriority() {
        return priority;
    }

    public String getDescription() {
        return description;
    }

    public String getDisplayName() {
        return I18n.get(this.name());
    }
}
