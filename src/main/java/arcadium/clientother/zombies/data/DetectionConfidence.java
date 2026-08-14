package arcadium.clientother.zombies.data;

public enum DetectionConfidence {
    CONFIRMED("已确认(官方/权威)"),
    VERIFIED("已实测验证"),
    PROBABLE("高度可信"),
    UNVERIFIED("未验证/推测"),
    UNKNOWN("未知/未收录");

    private final String description;

    DetectionConfidence(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }
}
