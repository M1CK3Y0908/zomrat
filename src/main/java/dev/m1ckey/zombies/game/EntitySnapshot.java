package dev.m1ckey.zombies.game;

import java.util.UUID;

/**
 * Immutable per-tick view of one entity, including the combat hints the rule corpus needs.
 *
 * <p>This is the boundary between game state and everything that analyses or renders it: consumers
 * never receive a live {@code Entity}. Collecting the hints here - once per tick - is what lets the
 * rules run without Minecraft types and removes the per-frame {@code instanceof} chains and name
 * sanitisation the audit measured.</p>
 */
public final class EntitySnapshot {

    private final int entityId;
    private final UUID uuid;
    private final EntityKind kind;
    private final EntitySignature signature;
    private final String name;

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
    private final boolean baby;
    private final boolean chargedCreeper;
    private final boolean diamondSword;
    private final boolean ironOrChainArmor;
    private final boolean bigSlime;

    public EntitySnapshot(int entityId, UUID uuid, EntityKind kind,
                          double posX, double posY, double posZ,
                          double lastPosX, double lastPosY, double lastPosZ,
                          float width, float height,
                          float health, float maxHealth,
                          boolean invisible, boolean dead) {
        this(entityId, uuid, kind, EntitySignature.OTHER, "", posX, posY, posZ,
                lastPosX, lastPosY, lastPosZ, width, height, health, maxHealth,
                invisible, dead, false, false, false, false, false);
    }

    public EntitySnapshot(int entityId, UUID uuid, EntityKind kind, EntitySignature signature, String name,
                          double posX, double posY, double posZ,
                          double lastPosX, double lastPosY, double lastPosZ,
                          float width, float height,
                          float health, float maxHealth,
                          boolean invisible, boolean dead,
                          boolean baby, boolean chargedCreeper, boolean diamondSword,
                          boolean ironOrChainArmor, boolean bigSlime) {
        this.entityId = entityId;
        this.uuid = uuid;
        this.kind = kind;
        this.signature = signature == null ? EntitySignature.OTHER : signature;
        this.name = name == null ? "" : name;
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
        this.baby = baby;
        this.chargedCreeper = chargedCreeper;
        this.diamondSword = diamondSword;
        this.ironOrChainArmor = ironOrChainArmor;
        this.bigSlime = bigSlime;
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

    public EntitySignature signature() {
        return this.signature;
    }

    /** Raw display name (custom name tag when present, otherwise the entity's name). */
    public String name() {
        return this.name;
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

    public boolean isBaby() {
        return this.baby;
    }

    public boolean isChargedCreeper() {
        return this.chargedCreeper;
    }

    public boolean hasDiamondSword() {
        return this.diamondSword;
    }

    public boolean hasIronOrChainArmor() {
        return this.ironOrChainArmor;
    }

    public boolean isBigSlime() {
        return this.bigSlime;
    }

    public double distanceSqTo(double x, double y, double z) {
        double dx = this.posX - x;
        double dy = this.posY - y;
        double dz = this.posZ - z;
        return dx * dx + dy * dy + dz * dz;
    }

    @Override
    public String toString() {
        return this.kind + "/" + this.signature + "#" + this.entityId
                + (this.name.isEmpty() ? "" : " '" + this.name + "'")
                + "@" + String.format("%.1f/%.1f/%.1f", this.posX, this.posY, this.posZ);
    }
}
