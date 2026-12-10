package dev.m1ckey.zombies.game.zombies;

import dev.m1ckey.zombies.game.EntitySignature;

/**
 * Immutable published view of a tracked boss or threat.
 *
 * <p>Unlike the legacy {@code BossState}/{@code TrackedThreat}, which were reallocated and cleared
 * every frame, these instances are updated in place by {@link ZombieTracker} and only copied out on
 * publication, so temporal state survives:</p>
 * <ul>
 *   <li>{@link #activeTicks()} grows monotonically while the same entity stays tracked - this is what
 *       makes the World Ender 5 s kill window meaningful (audit B-02);</li>
 *   <li>{@link #healthPercent()} is actually computed (audit Z-1).</li>
 * </ul>
 */
public final class ThreatInstance {

    private final int entityId;
    private final String ruleId;
    private final String displayName;
    private final ThreatLevel threat;
    private final EnemyClassification classification;
    private final boolean visible;
    private final boolean boss;
    private final EntitySignature signature;

    private final long firstSeenTick;
    private final long lastSeenTick;
    private final long activeTicks;
    private final float health;
    private final float maxHealth;
    private final double posX;
    private final double posY;
    private final double posZ;
    private final double distanceSq;

    ThreatInstance(int entityId, String ruleId, String displayName, ThreatLevel threat,
                   EnemyClassification classification, boolean visible, boolean boss,
                   EntitySignature signature, long firstSeenTick, long lastSeenTick, long activeTicks,
                   float health, float maxHealth, double posX, double posY, double posZ,
                   double distanceSq) {
        this.entityId = entityId;
        this.ruleId = ruleId;
        this.displayName = displayName;
        this.threat = threat;
        this.classification = classification;
        this.visible = visible;
        this.boss = boss;
        this.signature = signature;
        this.firstSeenTick = firstSeenTick;
        this.lastSeenTick = lastSeenTick;
        this.activeTicks = activeTicks;
        this.health = health;
        this.maxHealth = maxHealth;
        this.posX = posX;
        this.posY = posY;
        this.posZ = posZ;
        this.distanceSq = distanceSq;
    }

    public int entityId() {
        return this.entityId;
    }

    public String ruleId() {
        return this.ruleId;
    }

    public String displayName() {
        return this.displayName;
    }

    public ThreatLevel threat() {
        return this.threat;
    }

    public EnemyClassification classification() {
        return this.classification;
    }

    public boolean isVisible() {
        return this.visible;
    }

    public boolean isBoss() {
        return this.boss;
    }

    public boolean isFinalBoss() {
        return this.threat == ThreatLevel.FINAL_BOSS || this.threat == ThreatLevel.INSTANT_FAIL;
    }

    public EntitySignature signature() {
        return this.signature;
    }

    public long firstSeenTick() {
        return this.firstSeenTick;
    }

    public long lastSeenTick() {
        return this.lastSeenTick;
    }

    public long activeTicks() {
        return this.activeTicks;
    }

    /** Legacy World Ender rule: 100 ticks (5 s) from first sighting. */
    public long remainingKillWindowTicks() {
        return Math.max(0L, 100L - this.activeTicks);
    }

    public float health() {
        return this.health;
    }

    public float maxHealth() {
        return this.maxHealth;
    }

    /** 0-100; 0 when the maximum is unknown. */
    public float healthPercent() {
        return this.maxHealth <= 0.0F ? 0.0F : (this.health / this.maxHealth) * 100.0F;
    }

    public double posX() {
        return this.posX;
    }

    public double posY() {
        return this.posY;
    }

    public double posZ() {
        return this.posZ;
    }

    public double distanceSq() {
        return this.distanceSq;
    }

    public double distance() {
        return Math.sqrt(this.distanceSq);
    }

    @Override
    public String toString() {
        return this.ruleId + "(#" + this.entityId + ", " + this.threat
                + ", " + String.format("%.0f", this.healthPercent()) + "%, "
                + String.format("%.1f", this.distance()) + "m)";
    }
}
