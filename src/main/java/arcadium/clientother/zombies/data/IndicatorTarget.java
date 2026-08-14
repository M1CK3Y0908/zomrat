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
        this.id = id;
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
        this.threat = threat;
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

    @Override
    public int compareTo(IndicatorTarget o) {
        if (o == null) return -1;
        // 1. Threat priority (higher first)
        int threatCompare = Integer.compare(o.threat.getPriority(), this.threat.getPriority());
        if (threatCompare != 0) return threatCompare;

        // 2. Closer distance first
        int distCompare = Double.compare(this.distance, o.distance);
        if (distCompare != 0) return distCompare;

        // 3. Higher confidence first
        return Float.compare(o.confidence, this.confidence);
    }
}
