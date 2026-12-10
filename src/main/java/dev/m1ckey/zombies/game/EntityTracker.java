package dev.m1ckey.zombies.game;

import net.minecraft.client.Minecraft;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.boss.EntityWither;
import net.minecraft.entity.item.EntityArmorStand;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.monster.EntityBlaze;
import net.minecraft.entity.monster.EntityCaveSpider;
import net.minecraft.entity.monster.EntityCreeper;
import net.minecraft.entity.monster.EntityEndermite;
import net.minecraft.entity.monster.EntityGhast;
import net.minecraft.entity.monster.EntityGiantZombie;
import net.minecraft.entity.monster.EntityGuardian;
import net.minecraft.entity.monster.EntityIronGolem;
import net.minecraft.entity.monster.EntityMagmaCube;
import net.minecraft.entity.monster.EntityMob;
import net.minecraft.entity.monster.EntityPigZombie;
import net.minecraft.entity.monster.EntitySilverfish;
import net.minecraft.entity.monster.EntitySkeleton;
import net.minecraft.entity.monster.EntitySlime;
import net.minecraft.entity.monster.EntitySpider;
import net.minecraft.entity.monster.EntityWitch;
import net.minecraft.entity.monster.EntityZombie;
import net.minecraft.entity.passive.EntityWolf;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.projectile.EntityArrow;
import net.minecraft.entity.projectile.EntityFireball;
import net.minecraft.entity.projectile.EntityThrowable;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemSword;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Central, once-per-tick entity snapshot.
 *
 * <p>Why it exists: the audit found the entity list enumerated by seven independent subsystems, four
 * of them every frame by default. Everything now reads these snapshots instead.</p>
 *
 * <p>The combat hints (signature, name, baby/charged/armour/slime flags) are collected here, once per
 * tick, for hostile entities only. That is what allows the rule corpus to run without Minecraft
 * types and removes the per-frame {@code instanceof} chains and name sanitisation from the render
 * path.</p>
 *
 * <p>Thread contract: {@link #capture(Minecraft)} must run on the client thread. The published
 * snapshot is immutable and swapped atomically.</p>
 */
public final class EntityTracker {

    /** Immutable snapshot published once per tick. */
    public static final class Snapshot {

        private static final EntitySnapshot[] NONE = new EntitySnapshot[0];

        public static final Snapshot EMPTY = new Snapshot(0L, NONE, NONE, NONE, 0);

        private final long tick;
        private final EntitySnapshot[] all;
        private final EntitySnapshot[] hostiles;
        private final EntitySnapshot[] armorStands;
        private final int worldSize;

        Snapshot(long tick, EntitySnapshot[] all, EntitySnapshot[] hostiles,
                 EntitySnapshot[] armorStands, int worldSize) {
            this.tick = tick;
            this.all = all;
            this.hostiles = hostiles;
            this.armorStands = armorStands;
            this.worldSize = worldSize;
        }

        public long tick() {
            return this.tick;
        }

        public int size() {
            return this.all.length;
        }

        /** Size of the world list at capture time, for parity checks. */
        public int worldSize() {
            return this.worldSize;
        }

        public List<EntitySnapshot> all() {
            return Arrays.asList(this.all);
        }

        public List<EntitySnapshot> hostiles() {
            return Arrays.asList(this.hostiles);
        }

        public List<EntitySnapshot> armorStands() {
            return Arrays.asList(this.armorStands);
        }

        public EntitySnapshot[] allArray() {
            return this.all;
        }

        public EntitySnapshot[] hostileArray() {
            return this.hostiles;
        }
    }

    private final List<EntitySnapshot> buffer = new ArrayList<EntitySnapshot>(256);
    private final List<EntitySnapshot> hostileBuffer = new ArrayList<EntitySnapshot>(64);
    private final List<EntitySnapshot> armorStandBuffer = new ArrayList<EntitySnapshot>(16);

    private volatile Snapshot snapshot = Snapshot.EMPTY;
    private long ticks;
    private long captures;
    private long parityMismatches;
    private int lastWorldSize;

    /**
     * Rebuilds the snapshot from the world. Client thread only.
     *
     * @return the published snapshot
     */
    public Snapshot capture(Minecraft mc) {
        if (mc == null || mc.theWorld == null) {
            this.snapshot = Snapshot.EMPTY;
            return this.snapshot;
        }
        List<Entity> loaded = mc.theWorld.loadedEntityList;
        int worldSize = loaded.size();

        this.buffer.clear();
        this.hostileBuffer.clear();
        this.armorStandBuffer.clear();

        for (int i = 0; i < worldSize; i++) {
            Entity entity = loaded.get(i);
            if (entity == null) {
                continue;
            }
            EntitySnapshot snapshot = captureOne(entity);
            this.buffer.add(snapshot);
            if (snapshot.kind() == EntityKind.HOSTILE) {
                this.hostileBuffer.add(snapshot);
            } else if (snapshot.kind() == EntityKind.ARMOR_STAND) {
                this.armorStandBuffer.add(snapshot);
            }
        }

        EntitySnapshot[] all = this.buffer.toArray(new EntitySnapshot[this.buffer.size()]);
        EntitySnapshot[] hostiles = this.hostileBuffer.toArray(new EntitySnapshot[this.hostileBuffer.size()]);
        EntitySnapshot[] stands = this.armorStandBuffer.toArray(new EntitySnapshot[this.armorStandBuffer.size()]);

        this.captures++;
        this.lastWorldSize = worldSize;
        if (all.length != worldSize) {
            // A null entry in the world list is the only way to differ; count it for the parity check.
            this.parityMismatches++;
        }
        this.ticks++;
        this.snapshot = new Snapshot(this.ticks, all, hostiles, stands, worldSize);
        return this.snapshot;
    }

    private static EntitySnapshot captureOne(Entity entity) {
        EntityKind kind = classify(entity);
        float health = 0.0F;
        float maxHealth = 0.0F;
        boolean dead = entity.isDead;
        boolean invisible = entity.isInvisible();
        if (entity instanceof EntityLivingBase) {
            EntityLivingBase living = (EntityLivingBase) entity;
            health = living.getHealth();
            maxHealth = living.getMaxHealth();
            dead = dead || living.getHealth() <= 0.0F;
        }

        // Hints are only meaningful for hostiles; skip the extra work for everything else.
        if (kind != EntityKind.HOSTILE) {
            return new EntitySnapshot(entity.getEntityId(), entity.getUniqueID(), kind,
                    EntitySignature.OTHER, "",
                    entity.posX, entity.posY, entity.posZ,
                    entity.lastTickPosX, entity.lastTickPosY, entity.lastTickPosZ,
                    entity.width, entity.height, health, maxHealth, invisible, dead,
                    false, false, false, false, false);
        }

        String name = entity.getCustomNameTag();
        if (name == null || name.trim().isEmpty()) {
            name = entity.getName();
        }
        EntitySignature signature = signatureOf(entity);
        boolean baby = isBaby(entity, name);
        boolean charged = entity instanceof EntityCreeper && ((EntityCreeper) entity).getPowered();
        boolean diamond = hasDiamondSword(entity);
        boolean armor = hasIronOrChainArmor(entity);
        boolean bigSlime = entity instanceof EntitySlime && ((EntitySlime) entity).getSlimeSize() >= 8;

        return new EntitySnapshot(entity.getEntityId(), entity.getUniqueID(), kind, signature, name,
                entity.posX, entity.posY, entity.posZ,
                entity.lastTickPosX, entity.lastTickPosY, entity.lastTickPosZ,
                entity.width, entity.height, health, maxHealth, invisible, dead,
                baby, charged, diamond, armor, bigSlime);
    }

    private static boolean isBaby(Entity entity, String name) {
        if (entity instanceof EntityZombie && ((EntityZombie) entity).isChild()) {
            return true; // EntityPigZombie extends EntityZombie
        }
        String lower = name == null ? "" : name.toLowerCase(java.util.Locale.ROOT);
        return lower.contains("baby") || lower.contains("li'l") || lower.contains("lil")
                || lower.contains("小僵尸") || lower.contains("幼年");
    }

    private static boolean hasDiamondSword(Entity entity) {
        if (!(entity instanceof EntityLivingBase)) {
            return false;
        }
        ItemStack held = ((EntityLivingBase) entity).getHeldItem();
        if (held == null || !(held.getItem() instanceof ItemSword)) {
            return false;
        }
        String display = held.getDisplayName();
        return (display != null && display.toLowerCase(java.util.Locale.ROOT).contains("diamond"))
                || held.getItem().getUnlocalizedName().toLowerCase(java.util.Locale.ROOT).contains("diamond");
    }

    private static boolean hasIronOrChainArmor(Entity entity) {
        if (!(entity instanceof EntityLivingBase)) {
            return false;
        }
        EntityLivingBase living = (EntityLivingBase) entity;
        for (int slot = 1; slot <= 4; slot++) {
            ItemStack armor = living.getEquipmentInSlot(slot);
            if (armor != null) {
                String unlocalized = armor.getItem().getUnlocalizedName().toLowerCase(java.util.Locale.ROOT);
                if (unlocalized.contains("iron") || unlocalized.contains("chain")) {
                    return true;
                }
            }
        }
        return false;
    }

    /** Fine-grained signature used by the rule corpus. Computed once per entity per tick. */
    public static EntitySignature signatureOf(Entity entity) {
        if (entity instanceof EntityPigZombie) {
            return EntitySignature.PIG_ZOMBIE;
        }
        if (entity instanceof EntityZombie) {
            return EntitySignature.ZOMBIE;
        }
        if (entity instanceof EntitySkeleton) {
            return ((EntitySkeleton) entity).getSkeletonType() == 1
                    ? EntitySignature.WITHER_SKELETON
                    : EntitySignature.SKELETON;
        }
        if (entity instanceof EntityGuardian) {
            return EntitySignature.GUARDIAN;
        }
        if (entity instanceof EntityWolf) {
            return EntitySignature.WOLF;
        }
        if (entity instanceof EntityMagmaCube) {
            return EntitySignature.MAGMA_CUBE;
        }
        if (entity instanceof EntitySlime) {
            return EntitySignature.SLIME;
        }
        if (entity instanceof EntityCaveSpider) {
            return EntitySignature.CAVE_SPIDER;
        }
        if (entity instanceof EntitySpider) {
            return EntitySignature.SPIDER;
        }
        if (entity instanceof EntityCreeper) {
            return EntitySignature.CREEPER;
        }
        if (entity instanceof EntityWitch) {
            return EntitySignature.WITCH;
        }
        if (entity instanceof EntityBlaze) {
            return EntitySignature.BLAZE;
        }
        if (entity instanceof EntityGhast) {
            return EntitySignature.GHAST;
        }
        if (entity instanceof EntityIronGolem) {
            return EntitySignature.IRON_GOLEM;
        }
        if (entity instanceof EntityEndermite) {
            return EntitySignature.ENDERMITE;
        }
        if (entity instanceof EntitySilverfish) {
            return EntitySignature.SILVERFISH;
        }
        if (entity instanceof EntityGiantZombie) {
            return EntitySignature.GIANT_ZOMBIE;
        }
        if (entity instanceof EntityWither) {
            return EntitySignature.WITHER;
        }
        return EntitySignature.OTHER;
    }

    /** Coarse classification, computed once per entity per tick. */
    public static EntityKind classify(Entity entity) {
        if (entity instanceof EntityPlayer) {
            return EntityKind.PLAYER;
        }
        if (entity instanceof EntityArmorStand) {
            return EntityKind.ARMOR_STAND;
        }
        // 1.8.9 has no IMob interface; the hostile surface is EntityMob plus the slime family
        // (EntityMagmaCube extends EntitySlime) and the golem, which the legacy HUD treated as a
        // threat. Phase 3 replaces this with the Hypixel rules layer.
        if (entity instanceof EntityMob || entity instanceof EntitySlime || entity instanceof EntityIronGolem) {
            return EntityKind.HOSTILE;
        }
        if (entity instanceof EntityLivingBase) {
            return EntityKind.PASSIVE;
        }
        if (entity instanceof EntityItem) {
            return EntityKind.ITEM;
        }
        if (entity instanceof EntityArrow || entity instanceof EntityThrowable || entity instanceof EntityFireball) {
            return EntityKind.PROJECTILE;
        }
        return EntityKind.OTHER;
    }

    public Snapshot snapshot() {
        return this.snapshot;
    }

    public int size() {
        return this.snapshot.size();
    }

    public long captures() {
        return this.captures;
    }

    public long parityMismatches() {
        return this.parityMismatches;
    }

    public int lastWorldSize() {
        return this.lastWorldSize;
    }

    /** Fraction of captures whose entity count matched the world list; 1.0 is expected. */
    public double parityRatio() {
        return this.captures == 0L ? 1.0 : 1.0 - (this.parityMismatches / (double) this.captures);
    }
}
