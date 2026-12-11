/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.google.common.collect.Sets
 *  org.apache.logging.log4j.LogManager
 *  org.apache.logging.log4j.Logger
 */
package net.minecraft.entity;

import com.google.common.collect.Sets;
import java.util.Collection;
import java.util.List;
import java.util.Set;
import net.minecraft.block.Block;
import net.minecraft.entity.DataWatcher;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLeashKnot;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.ai.attributes.IAttributeInstance;
import net.minecraft.entity.ai.attributes.ServersideAttributeMap;
import net.minecraft.entity.item.EntityArmorStand;
import net.minecraft.entity.item.EntityBoat;
import net.minecraft.entity.item.EntityEnderCrystal;
import net.minecraft.entity.item.EntityEnderEye;
import net.minecraft.entity.item.EntityEnderPearl;
import net.minecraft.entity.item.EntityExpBottle;
import net.minecraft.entity.item.EntityFallingBlock;
import net.minecraft.entity.item.EntityFireworkRocket;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.item.EntityItemFrame;
import net.minecraft.entity.item.EntityMinecart;
import net.minecraft.entity.item.EntityPainting;
import net.minecraft.entity.item.EntityTNTPrimed;
import net.minecraft.entity.item.EntityXPOrb;
import net.minecraft.entity.passive.IAnimals;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.entity.projectile.EntityArrow;
import net.minecraft.entity.projectile.EntityEgg;
import net.minecraft.entity.projectile.EntityFireball;
import net.minecraft.entity.projectile.EntityFishHook;
import net.minecraft.entity.projectile.EntityPotion;
import net.minecraft.entity.projectile.EntitySmallFireball;
import net.minecraft.entity.projectile.EntitySnowball;
import net.minecraft.entity.projectile.EntityWitherSkull;
import net.minecraft.init.Items;
import net.minecraft.item.ItemMap;
import net.minecraft.item.ItemStack;
import net.minecraft.network.Packet;
import net.minecraft.network.play.INetHandlerPlayClient;
import net.minecraft.network.play.server.S04PacketEntityEquipment;
import net.minecraft.network.play.server.S0APacketUseBed;
import net.minecraft.network.play.server.S0CPacketSpawnPlayer;
import net.minecraft.network.play.server.S0EPacketSpawnObject;
import net.minecraft.network.play.server.S0FPacketSpawnMob;
import net.minecraft.network.play.server.S10PacketSpawnPainting;
import net.minecraft.network.play.server.S11PacketSpawnExperienceOrb;
import net.minecraft.network.play.server.S12PacketEntityVelocity;
import net.minecraft.network.play.server.S14PacketEntity;
import net.minecraft.network.play.server.S18PacketEntityTeleport;
import net.minecraft.network.play.server.S19PacketEntityHeadLook;
import net.minecraft.network.play.server.S1BPacketEntityAttach;
import net.minecraft.network.play.server.S1CPacketEntityMetadata;
import net.minecraft.network.play.server.S1DPacketEntityEffect;
import net.minecraft.network.play.server.S20PacketEntityProperties;
import net.minecraft.network.play.server.S49PacketUpdateEntityNBT;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.BlockPos;
import net.minecraft.util.MathHelper;
import net.minecraft.world.storage.MapData;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class EntityTrackerEntry {
    private static final Logger logger = LogManager.getLogger();
    public Entity trackedEntity;
    public int trackingDistanceThreshold;
    public int updateFrequency;
    public int encodedPosX;
    public int encodedPosY;
    public int encodedPosZ;
    public int encodedRotationYaw;
    public int encodedRotationPitch;
    public int lastHeadMotion;
    public double lastTrackedEntityMotionX;
    public double lastTrackedEntityMotionY;
    public double motionZ;
    public int updateCounter;
    private double lastTrackedEntityPosX;
    private double lastTrackedEntityPosY;
    private double lastTrackedEntityPosZ;
    private boolean firstUpdateDone;
    private boolean sendVelocityUpdates;
    private int ticksSinceLastForcedTeleport;
    private Entity field_85178_v;
    private boolean ridingEntity;
    private boolean onGround;
    public boolean playerEntitiesUpdated;
    public Set<EntityPlayerMP> trackingPlayers = Sets.newHashSet();

    public EntityTrackerEntry(Entity entity, int n, int n2, boolean bl) {
        this.trackedEntity = entity;
        this.trackingDistanceThreshold = n;
        this.updateFrequency = n2;
        this.sendVelocityUpdates = bl;
        this.encodedPosX = MathHelper.floor_double(entity.posX * 32.0);
        this.encodedPosY = MathHelper.floor_double(entity.posY * 32.0);
        this.encodedPosZ = MathHelper.floor_double(entity.posZ * 32.0);
        this.encodedRotationYaw = MathHelper.floor_float(entity.rotationYaw * 256.0f / 360.0f);
        this.encodedRotationPitch = MathHelper.floor_float(entity.rotationPitch * 256.0f / 360.0f);
        this.lastHeadMotion = MathHelper.floor_float(entity.getRotationYawHead() * 256.0f / 360.0f);
        this.onGround = entity.onGround;
    }

    public boolean equals(Object object) {
        if (object instanceof EntityTrackerEntry) {
            return ((EntityTrackerEntry)object).trackedEntity.getEntityId() == this.trackedEntity.getEntityId();
        }
        return false;
    }

    public int hashCode() {
        return this.trackedEntity.getEntityId();
    }

    public void updatePlayerList(List<EntityPlayer> list) {
        this.playerEntitiesUpdated = false;
        if (!this.firstUpdateDone || this.trackedEntity.getDistanceSq(this.lastTrackedEntityPosX, this.lastTrackedEntityPosY, this.lastTrackedEntityPosZ) > 16.0) {
            this.lastTrackedEntityPosX = this.trackedEntity.posX;
            this.lastTrackedEntityPosY = this.trackedEntity.posY;
            this.lastTrackedEntityPosZ = this.trackedEntity.posZ;
            this.firstUpdateDone = true;
            this.playerEntitiesUpdated = true;
            this.updatePlayerEntities(list);
        }
        if (this.field_85178_v != this.trackedEntity.ridingEntity || this.trackedEntity.ridingEntity != null && this.updateCounter % 60 == 0) {
            this.field_85178_v = this.trackedEntity.ridingEntity;
            this.sendPacketToTrackedPlayers(new S1BPacketEntityAttach(0, this.trackedEntity, this.trackedEntity.ridingEntity));
        }
        if (this.trackedEntity instanceof EntityItemFrame && this.updateCounter % 10 == 0) {
            EntityItemFrame entityItemFrame = (EntityItemFrame)this.trackedEntity;
            ItemStack \u26032 = entityItemFrame.getDisplayedItem();
            if (\u26032 != null && \u26032.getItem() instanceof ItemMap) {
                MapData mapData = Items.filled_map.getMapData(\u26032, this.trackedEntity.worldObj);
                for (EntityPlayer entityPlayer : list) {
                    EntityPlayerMP entityPlayerMP = (EntityPlayerMP)entityPlayer;
                    mapData.updateVisiblePlayers(entityPlayerMP, \u26032);
                    Packet \u26033 = Items.filled_map.createMapDataPacket(\u26032, this.trackedEntity.worldObj, entityPlayerMP);
                    if (\u26033 == null) continue;
                    entityPlayerMP.playerNetServerHandler.sendPacket(\u26033);
                }
            }
            this.sendMetadataToAllAssociatedPlayers();
        }
        if (this.updateCounter % this.updateFrequency == 0 || this.trackedEntity.isAirBorne || this.trackedEntity.getDataWatcher().hasObjectChanged()) {
            if (this.trackedEntity.ridingEntity == null) {
                ++this.ticksSinceLastForcedTeleport;
                int n = MathHelper.floor_double(this.trackedEntity.posX * 32.0);
                \u2603 = MathHelper.floor_double(this.trackedEntity.posY * 32.0);
                \u2603 = MathHelper.floor_double(this.trackedEntity.posZ * 32.0);
                \u2603 = MathHelper.floor_float(this.trackedEntity.rotationYaw * 256.0f / 360.0f);
                \u2603 = MathHelper.floor_float(this.trackedEntity.rotationPitch * 256.0f / 360.0f);
                \u2603 = n - this.encodedPosX;
                \u2603 = \u2603 - this.encodedPosY;
                \u2603 = \u2603 - this.encodedPosZ;
                Packet<INetHandlerPlayClient> \u26034 = null;
                boolean \u26035 = Math.abs(\u2603) >= 4 || Math.abs(\u2603) >= 4 || Math.abs(\u2603) >= 4 || this.updateCounter % 60 == 0;
                boolean bl = \u2603 = Math.abs(\u2603 - this.encodedRotationYaw) >= 4 || Math.abs(\u2603 - this.encodedRotationPitch) >= 4;
                if (this.updateCounter > 0 || this.trackedEntity instanceof EntityArrow) {
                    if (\u2603 < -128 || \u2603 >= 128 || \u2603 < -128 || \u2603 >= 128 || \u2603 < -128 || \u2603 >= 128 || this.ticksSinceLastForcedTeleport > 400 || this.ridingEntity || this.onGround != this.trackedEntity.onGround) {
                        this.onGround = this.trackedEntity.onGround;
                        this.ticksSinceLastForcedTeleport = 0;
                        \u26034 = new S18PacketEntityTeleport(this.trackedEntity.getEntityId(), n, \u2603, \u2603, (byte)\u2603, (byte)\u2603, this.trackedEntity.onGround);
                    } else if (\u26035 && \u2603 || this.trackedEntity instanceof EntityArrow) {
                        \u26034 = new S14PacketEntity.S17PacketEntityLookMove(this.trackedEntity.getEntityId(), (byte)\u2603, (byte)\u2603, (byte)\u2603, (byte)\u2603, (byte)\u2603, this.trackedEntity.onGround);
                    } else if (\u26035) {
                        \u26034 = new S14PacketEntity.S15PacketEntityRelMove(this.trackedEntity.getEntityId(), (byte)\u2603, (byte)\u2603, (byte)\u2603, this.trackedEntity.onGround);
                    } else if (\u2603) {
                        \u26034 = new S14PacketEntity.S16PacketEntityLook(this.trackedEntity.getEntityId(), (byte)\u2603, (byte)\u2603, this.trackedEntity.onGround);
                    }
                }
                if (this.sendVelocityUpdates && ((\u2603 = (\u2603 = this.trackedEntity.motionX - this.lastTrackedEntityMotionX) * \u2603 + (\u2603 = this.trackedEntity.motionY - this.lastTrackedEntityMotionY) * \u2603 + (\u2603 = this.trackedEntity.motionZ - this.motionZ) * \u2603) > (\u2603 = 0.02) * \u2603 || \u2603 > 0.0 && this.trackedEntity.motionX == 0.0 && this.trackedEntity.motionY == 0.0 && this.trackedEntity.motionZ == 0.0)) {
                    this.lastTrackedEntityMotionX = this.trackedEntity.motionX;
                    this.lastTrackedEntityMotionY = this.trackedEntity.motionY;
                    this.motionZ = this.trackedEntity.motionZ;
                    this.sendPacketToTrackedPlayers(new S12PacketEntityVelocity(this.trackedEntity.getEntityId(), this.lastTrackedEntityMotionX, this.lastTrackedEntityMotionY, this.motionZ));
                }
                if (\u26034 != null) {
                    this.sendPacketToTrackedPlayers(\u26034);
                }
                this.sendMetadataToAllAssociatedPlayers();
                if (\u26035) {
                    this.encodedPosX = n;
                    this.encodedPosY = \u2603;
                    this.encodedPosZ = \u2603;
                }
                if (\u2603) {
                    this.encodedRotationYaw = \u2603;
                    this.encodedRotationPitch = \u2603;
                }
                this.ridingEntity = false;
            } else {
                n = MathHelper.floor_float(this.trackedEntity.rotationYaw * 256.0f / 360.0f);
                \u2603 = MathHelper.floor_float(this.trackedEntity.rotationPitch * 256.0f / 360.0f);
                boolean bl = \u2603 = Math.abs(n - this.encodedRotationYaw) >= 4 || Math.abs(\u2603 - this.encodedRotationPitch) >= 4;
                if (\u2603) {
                    this.sendPacketToTrackedPlayers(new S14PacketEntity.S16PacketEntityLook(this.trackedEntity.getEntityId(), (byte)n, (byte)\u2603, this.trackedEntity.onGround));
                    this.encodedRotationYaw = n;
                    this.encodedRotationPitch = \u2603;
                }
                this.encodedPosX = MathHelper.floor_double(this.trackedEntity.posX * 32.0);
                this.encodedPosY = MathHelper.floor_double(this.trackedEntity.posY * 32.0);
                this.encodedPosZ = MathHelper.floor_double(this.trackedEntity.posZ * 32.0);
                this.sendMetadataToAllAssociatedPlayers();
                this.ridingEntity = true;
            }
            n = MathHelper.floor_float(this.trackedEntity.getRotationYawHead() * 256.0f / 360.0f);
            if (Math.abs(n - this.lastHeadMotion) >= 4) {
                this.sendPacketToTrackedPlayers(new S19PacketEntityHeadLook(this.trackedEntity, (byte)n));
                this.lastHeadMotion = n;
            }
            this.trackedEntity.isAirBorne = false;
        }
        ++this.updateCounter;
        if (this.trackedEntity.velocityChanged) {
            this.func_151261_b(new S12PacketEntityVelocity(this.trackedEntity));
            this.trackedEntity.velocityChanged = false;
        }
    }

    private void sendMetadataToAllAssociatedPlayers() {
        DataWatcher dataWatcher = this.trackedEntity.getDataWatcher();
        if (dataWatcher.hasObjectChanged()) {
            this.func_151261_b(new S1CPacketEntityMetadata(this.trackedEntity.getEntityId(), dataWatcher, false));
        }
        if (this.trackedEntity instanceof EntityLivingBase) {
            ServersideAttributeMap serversideAttributeMap = (ServersideAttributeMap)((EntityLivingBase)this.trackedEntity).getAttributeMap();
            Set<IAttributeInstance> \u26032 = serversideAttributeMap.getAttributeInstanceSet();
            if (!\u26032.isEmpty()) {
                this.func_151261_b(new S20PacketEntityProperties(this.trackedEntity.getEntityId(), \u26032));
            }
            \u26032.clear();
        }
    }

    public void sendPacketToTrackedPlayers(Packet packet) {
        for (EntityPlayerMP entityPlayerMP : this.trackingPlayers) {
            entityPlayerMP.playerNetServerHandler.sendPacket(packet);
        }
    }

    public void func_151261_b(Packet packet) {
        this.sendPacketToTrackedPlayers(packet);
        if (this.trackedEntity instanceof EntityPlayerMP) {
            ((EntityPlayerMP)this.trackedEntity).playerNetServerHandler.sendPacket(packet);
        }
    }

    public void sendDestroyEntityPacketToTrackedPlayers() {
        for (EntityPlayerMP entityPlayerMP : this.trackingPlayers) {
            entityPlayerMP.removeEntity(this.trackedEntity);
        }
    }

    public void removeFromTrackedPlayers(EntityPlayerMP entityPlayerMP) {
        if (this.trackingPlayers.contains(entityPlayerMP)) {
            entityPlayerMP.removeEntity(this.trackedEntity);
            this.trackingPlayers.remove(entityPlayerMP);
        }
    }

    public void updatePlayerEntity(EntityPlayerMP entityPlayerMP2) {
        EntityPlayerMP entityPlayerMP2;
        if (entityPlayerMP2 == this.trackedEntity) {
            return;
        }
        if (this.func_180233_c(entityPlayerMP2)) {
            if (!this.trackingPlayers.contains(entityPlayerMP2) && (this.isPlayerWatchingThisChunk(entityPlayerMP2) || this.trackedEntity.forceSpawn)) {
                Object object;
                this.trackingPlayers.add(entityPlayerMP2);
                Packet packet = this.createSpawnPacket();
                entityPlayerMP2.playerNetServerHandler.sendPacket(packet);
                if (!this.trackedEntity.getDataWatcher().getIsBlank()) {
                    entityPlayerMP2.playerNetServerHandler.sendPacket(new S1CPacketEntityMetadata(this.trackedEntity.getEntityId(), this.trackedEntity.getDataWatcher(), true));
                }
                if ((\u2603 = this.trackedEntity.getNBTTagCompound()) != null) {
                    entityPlayerMP2.playerNetServerHandler.sendPacket(new S49PacketUpdateEntityNBT(this.trackedEntity.getEntityId(), \u2603));
                }
                if (this.trackedEntity instanceof EntityLivingBase && !(object2 = ((ServersideAttributeMap)(object = (ServersideAttributeMap)((EntityLivingBase)this.trackedEntity).getAttributeMap())).getWatchedAttributes()).isEmpty()) {
                    entityPlayerMP2.playerNetServerHandler.sendPacket(new S20PacketEntityProperties(this.trackedEntity.getEntityId(), (Collection<IAttributeInstance>)object2));
                }
                this.lastTrackedEntityMotionX = this.trackedEntity.motionX;
                this.lastTrackedEntityMotionY = this.trackedEntity.motionY;
                this.motionZ = this.trackedEntity.motionZ;
                if (this.sendVelocityUpdates && !(packet instanceof S0FPacketSpawnMob)) {
                    entityPlayerMP2.playerNetServerHandler.sendPacket(new S12PacketEntityVelocity(this.trackedEntity.getEntityId(), this.trackedEntity.motionX, this.trackedEntity.motionY, this.trackedEntity.motionZ));
                }
                if (this.trackedEntity.ridingEntity != null) {
                    entityPlayerMP2.playerNetServerHandler.sendPacket(new S1BPacketEntityAttach(0, this.trackedEntity, this.trackedEntity.ridingEntity));
                }
                if (this.trackedEntity instanceof EntityLiving && ((EntityLiving)this.trackedEntity).getLeashedToEntity() != null) {
                    entityPlayerMP2.playerNetServerHandler.sendPacket(new S1BPacketEntityAttach(1, this.trackedEntity, ((EntityLiving)this.trackedEntity).getLeashedToEntity()));
                }
                if (this.trackedEntity instanceof EntityLivingBase) {
                    for (int i = 0; i < 5; ++i) {
                        Object object2 = ((EntityLivingBase)this.trackedEntity).getEquipmentInSlot(i);
                        if (object2 == null) continue;
                        entityPlayerMP2.playerNetServerHandler.sendPacket(new S04PacketEntityEquipment(this.trackedEntity.getEntityId(), i, (ItemStack)object2));
                    }
                }
                if (this.trackedEntity instanceof EntityPlayer && ((EntityPlayer)(object = (EntityPlayer)this.trackedEntity)).isPlayerSleeping()) {
                    entityPlayerMP2.playerNetServerHandler.sendPacket(new S0APacketUseBed((EntityPlayer)object, new BlockPos(this.trackedEntity)));
                }
                if (this.trackedEntity instanceof EntityLivingBase) {
                    object = (EntityLivingBase)this.trackedEntity;
                    for (PotionEffect potionEffect : ((EntityLivingBase)object).getActivePotionEffects()) {
                        entityPlayerMP2.playerNetServerHandler.sendPacket(new S1DPacketEntityEffect(this.trackedEntity.getEntityId(), potionEffect));
                    }
                }
            }
        } else if (this.trackingPlayers.contains(entityPlayerMP2)) {
            this.trackingPlayers.remove(entityPlayerMP2);
            entityPlayerMP2.removeEntity(this.trackedEntity);
        }
    }

    public boolean func_180233_c(EntityPlayerMP entityPlayerMP) {
        double d = entityPlayerMP.posX - (double)(this.encodedPosX / 32);
        \u2603 = entityPlayerMP.posZ - (double)(this.encodedPosZ / 32);
        return d >= (double)(-this.trackingDistanceThreshold) && d <= (double)this.trackingDistanceThreshold && \u2603 >= (double)(-this.trackingDistanceThreshold) && \u2603 <= (double)this.trackingDistanceThreshold && this.trackedEntity.isSpectatedByPlayer(entityPlayerMP);
    }

    private boolean isPlayerWatchingThisChunk(EntityPlayerMP entityPlayerMP) {
        return entityPlayerMP.getServerForPlayer().getPlayerManager().isPlayerWatchingChunk(entityPlayerMP, this.trackedEntity.chunkCoordX, this.trackedEntity.chunkCoordZ);
    }

    public void updatePlayerEntities(List<EntityPlayer> list) {
        for (int i = 0; i < list.size(); ++i) {
            this.updatePlayerEntity((EntityPlayerMP)list.get(i));
        }
    }

    private Packet createSpawnPacket() {
        if (this.trackedEntity.isDead) {
            logger.warn("Fetching addPacket for removed entity");
        }
        if (this.trackedEntity instanceof EntityItem) {
            return new S0EPacketSpawnObject(this.trackedEntity, 2, 1);
        }
        if (this.trackedEntity instanceof EntityPlayerMP) {
            return new S0CPacketSpawnPlayer((EntityPlayer)this.trackedEntity);
        }
        if (this.trackedEntity instanceof EntityMinecart) {
            EntityMinecart entityMinecart = (EntityMinecart)this.trackedEntity;
            return new S0EPacketSpawnObject(this.trackedEntity, 10, entityMinecart.getMinecartType().getNetworkID());
        }
        if (this.trackedEntity instanceof EntityBoat) {
            return new S0EPacketSpawnObject(this.trackedEntity, 1);
        }
        if (this.trackedEntity instanceof IAnimals) {
            this.lastHeadMotion = MathHelper.floor_float(this.trackedEntity.getRotationYawHead() * 256.0f / 360.0f);
            return new S0FPacketSpawnMob((EntityLivingBase)this.trackedEntity);
        }
        if (this.trackedEntity instanceof EntityFishHook) {
            EntityPlayer entityPlayer = ((EntityFishHook)this.trackedEntity).angler;
            return new S0EPacketSpawnObject(this.trackedEntity, 90, entityPlayer != null ? entityPlayer.getEntityId() : this.trackedEntity.getEntityId());
        }
        if (this.trackedEntity instanceof EntityArrow) {
            Entity entity = ((EntityArrow)this.trackedEntity).shootingEntity;
            return new S0EPacketSpawnObject(this.trackedEntity, 60, entity != null ? entity.getEntityId() : this.trackedEntity.getEntityId());
        }
        if (this.trackedEntity instanceof EntitySnowball) {
            return new S0EPacketSpawnObject(this.trackedEntity, 61);
        }
        if (this.trackedEntity instanceof EntityPotion) {
            return new S0EPacketSpawnObject(this.trackedEntity, 73, ((EntityPotion)this.trackedEntity).getPotionDamage());
        }
        if (this.trackedEntity instanceof EntityExpBottle) {
            return new S0EPacketSpawnObject(this.trackedEntity, 75);
        }
        if (this.trackedEntity instanceof EntityEnderPearl) {
            return new S0EPacketSpawnObject(this.trackedEntity, 65);
        }
        if (this.trackedEntity instanceof EntityEnderEye) {
            return new S0EPacketSpawnObject(this.trackedEntity, 72);
        }
        if (this.trackedEntity instanceof EntityFireworkRocket) {
            return new S0EPacketSpawnObject(this.trackedEntity, 76);
        }
        if (this.trackedEntity instanceof EntityFireball) {
            EntityFireball entityFireball = (EntityFireball)this.trackedEntity;
            S0EPacketSpawnObject \u26032 = null;
            int \u26033 = 63;
            if (this.trackedEntity instanceof EntitySmallFireball) {
                \u26033 = 64;
            } else if (this.trackedEntity instanceof EntityWitherSkull) {
                \u26033 = 66;
            }
            \u26032 = entityFireball.shootingEntity != null ? new S0EPacketSpawnObject(this.trackedEntity, \u26033, ((EntityFireball)this.trackedEntity).shootingEntity.getEntityId()) : new S0EPacketSpawnObject(this.trackedEntity, \u26033, 0);
            \u26032.setSpeedX((int)(entityFireball.accelerationX * 8000.0));
            \u26032.setSpeedY((int)(entityFireball.accelerationY * 8000.0));
            \u26032.setSpeedZ((int)(entityFireball.accelerationZ * 8000.0));
            return \u26032;
        }
        if (this.trackedEntity instanceof EntityEgg) {
            return new S0EPacketSpawnObject(this.trackedEntity, 62);
        }
        if (this.trackedEntity instanceof EntityTNTPrimed) {
            return new S0EPacketSpawnObject(this.trackedEntity, 50);
        }
        if (this.trackedEntity instanceof EntityEnderCrystal) {
            return new S0EPacketSpawnObject(this.trackedEntity, 51);
        }
        if (this.trackedEntity instanceof EntityFallingBlock) {
            EntityFallingBlock \u26034 = (EntityFallingBlock)this.trackedEntity;
            return new S0EPacketSpawnObject(this.trackedEntity, 70, Block.getStateId(\u26034.getBlock()));
        }
        if (this.trackedEntity instanceof EntityArmorStand) {
            return new S0EPacketSpawnObject(this.trackedEntity, 78);
        }
        if (this.trackedEntity instanceof EntityPainting) {
            return new S10PacketSpawnPainting((EntityPainting)this.trackedEntity);
        }
        if (this.trackedEntity instanceof EntityItemFrame) {
            EntityItemFrame \u26035 = (EntityItemFrame)this.trackedEntity;
            S0EPacketSpawnObject \u26036 = new S0EPacketSpawnObject(this.trackedEntity, 71, \u26035.facingDirection.getHorizontalIndex());
            BlockPos \u26037 = \u26035.getHangingPosition();
            \u26036.setX(MathHelper.floor_float(\u26037.getX() * 32));
            \u26036.setY(MathHelper.floor_float(\u26037.getY() * 32));
            \u26036.setZ(MathHelper.floor_float(\u26037.getZ() * 32));
            return \u26036;
        }
        if (this.trackedEntity instanceof EntityLeashKnot) {
            EntityLeashKnot \u26038 = (EntityLeashKnot)this.trackedEntity;
            S0EPacketSpawnObject \u26039 = new S0EPacketSpawnObject(this.trackedEntity, 77);
            BlockPos \u260310 = \u26038.getHangingPosition();
            \u26039.setX(MathHelper.floor_float(\u260310.getX() * 32));
            \u26039.setY(MathHelper.floor_float(\u260310.getY() * 32));
            \u26039.setZ(MathHelper.floor_float(\u260310.getZ() * 32));
            return \u26039;
        }
        if (this.trackedEntity instanceof EntityXPOrb) {
            return new S11PacketSpawnExperienceOrb((EntityXPOrb)this.trackedEntity);
        }
        throw new IllegalArgumentException("Don't know how to add " + this.trackedEntity.getClass() + "!");
    }

    public void removeTrackedPlayerSymmetric(EntityPlayerMP entityPlayerMP) {
        if (this.trackingPlayers.contains(entityPlayerMP)) {
            this.trackingPlayers.remove(entityPlayerMP);
            entityPlayerMP.removeEntity(this.trackedEntity);
        }
    }
}

