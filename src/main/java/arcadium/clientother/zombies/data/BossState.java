package arcadium.clientother.zombies.data;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class BossState {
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
    public float healthPercent;

    public int spawnRound;
    public long spawnTick;
    public long activeTicks;
    public boolean isFinalBoss = false;

    public ThreatLevel threat = ThreatLevel.BOSS;
    public EntityClassification classification = EntityClassification.BOSS;
    public DetectionConfidence confidence = DetectionConfidence.CONFIRMED;

    public List<String> specialAbilities = new ArrayList<>();
    public List<String> detectionEvidence = new ArrayList<>();

    public boolean isWorldEnder() {
        return "WORLD_ENDER".equalsIgnoreCase(id);
    }

    public long getRemainingKillWindowTicks() {
        // World Ender 5s (100 ticks) kill window
        if (isWorldEnder()) {
            long remaining = 100 - activeTicks;
            return Math.max(0, remaining);
        }
        return -1;
    }
}
