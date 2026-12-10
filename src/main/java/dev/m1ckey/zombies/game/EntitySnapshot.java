package dev.m1ckey.zombies.game;

import java.util.UUID;

/**
 * Immutable per-tick view of one entity.
 *
 * <p>Snapshots are the boundary between game state and everything that renders or analyses it: no
 * consumer receives a live {@code Entity} reference, which is what removes the stale-reference and
 * cross-thread hazards the audit found in the legacy detectors (and makes later phases testable
 * without a running client).</p>
 */
public final class EntitySnapshot {

    private final int entityId;
    private final UUID uuid;
    private final EntityKind kind;
    private final double posX;
    private final double posY;
    private final double posZ;
    private final double lastPosX;
    private final double lastPosY;
    private final double lastPosZ;
    private final float width;
    private final float height;
    private final float health;
    private final float maxHealth;
    private final boolean invisible;
    private final boolean dead;

    public EntitySnapshot(int entityId, UUID uuid, EntityKind kind,
                          double posX, double posY, double posZ,
                          double lastPosX, double lastPosY, double lastPosZ,
                          float width, float height,
                          float health, float maxHealth,
                          boolean invisible, boolean dead) {
        this.entityId = entityId;
        this.uuid = uuid;
        this.kind = kind;
        this.posX = posX;
        this.posY = posY;
        this.posZ = posZ;
        this.lastPosX = lastPosX;
        this.lastPosY = lastPosY;
        this.lastPosZ = lastPosZ;
        this.width = width;
        this.height = height;
        this.health = health;
        this.maxHealth = maxHealth;
        this.invisible = invisible;
        this.dead = dead;
    }

    public int entityId() {
        return this.entityId;
    }

    public UUID uuid() {
        return this.uuid;
    }

    public EntityKind kind() {
        return this.kind;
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

    /** Partial-tick interpolation is preserved by exposing both endpoints. */
    public double interpolatedX(float partialTicks) {
        return this.lastPosX + (this.posX - this.lastPosX) * partialTicks;
    }

    public double interpolatedY(float partialTicks) {
        return this.lastPosY + (this.posY - this.lastPosY) * partialTicks;
    }

    public double interpolatedZ(float partialTicks) {
        return this.lastPosZ + (this.posZ - this.lastPosZ) * partialTicks;
    }

    public float width() {
        return this.width;
    }

    public float height() {
        return this.height;
    }

    public float health() {
        return this.health;
    }

    public float maxHealth() {
        return this.maxHealth;
    }

    public boolean isInvisible() {
        return this.invisible;
    }

    public boolean isDead() {
        return this.dead;
    }

    public double distanceSqTo(double x, double y, double z) {
        double dx = this.posX - x;
        double dy = this.posY - y;
        double dz = this.posZ - z;
        return dx * dx + dy * dy + dz * dz;
    }

    @Override
    public String toString() {
        return this.kind + "#" + this.entityId + "@" + String.format("%.1f/%.1f/%.1f", this.posX, this.posY, this.posZ);
    }
}
