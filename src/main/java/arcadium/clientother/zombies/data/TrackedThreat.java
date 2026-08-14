package arcadium.clientother.zombies.data;

import java.util.UUID;

public class TrackedThreat implements Comparable<TrackedThreat> {
    public String id;
    public String displayName;
    public int entityId;
    public UUID uuid;

    public double x;
    public double y;
    public double z;

    public double distance;
    public double horizontalAngle;
    public double verticalAngle;

    public float health;
    public float maxHealth;

    public ThreatLevel threat = ThreatLevel.MEDIUM;
    public EntityClassification classification = EntityClassification.SPECIAL_ENEMY;
    public DetectionConfidence confidence = DetectionConfidence.CONFIRMED;

    public boolean visible = true;
    public boolean alive = true;
    public String specialNote = "";

    @Override
    public int compareTo(TrackedThreat o) {
        if (o == null) return -1;
        int threatCmp = Integer.compare(o.threat.getPriority(), this.threat.getPriority());
        if (threatCmp != 0) return threatCmp;
        return Double.compare(this.distance, o.distance);
    }
}
