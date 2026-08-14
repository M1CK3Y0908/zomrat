package arcadium.clientother.zombies.data;

import arcadium.clientother.util.text.I18n;

public enum IndicatorType {
    BOSS("Boss 实体"),
    MINI_BOSS("精英 Mini-Boss"),
    SPECIAL_ENEMY("高危特殊怪"),
    LUCKY_CHEST("幸运箱"),
    POWER_UP("局内掉落道具"),
    HAZARD_ZONE("危险即死区域"),
    TEAMMATE_DOWNED("倒地队友待救援"),
    ESCAPE_POINT("逃脱撤离点");

    private final String description;

    IndicatorType(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }

    public String getDisplayName() {
        return I18n.get(this.name());
    }
}
