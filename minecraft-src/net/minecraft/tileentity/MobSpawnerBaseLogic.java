/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.google.common.collect.Lists
 */
package net.minecraft.tileentity;

import com.google.common.collect.Lists;
import java.util.List;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityList;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.item.EntityMinecart;
import net.minecraft.nbt.NBTBase;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.BlockPos;
import net.minecraft.util.EnumParticleTypes;
import net.minecraft.util.StringUtils;
import net.minecraft.util.WeightedRandom;
import net.minecraft.world.World;

public abstract class MobSpawnerBaseLogic {
    private int spawnDelay = 20;
    private String mobID = "Pig";
    private final List<WeightedRandomMinecart> minecartToSpawn = Lists.newArrayList();
    private WeightedRandomMinecart randomEntity;
    private double mobRotation;
    private double prevMobRotation;
    private int minSpawnDelay = 200;
    private int maxSpawnDelay = 800;
    private int spawnCount = 4;
    private Entity cachedEntity;
    private int maxNearbyEntities = 6;
    private int activatingRangeFromPlayer = 16;
    private int spawnRange = 4;

    private String getEntityNameToSpawn() {
        if (this.getRandomEntity() == null) {
            if (this.mobID != null && this.mobID.equals("Minecart")) {
                this.mobID = "MinecartRideable";
            }
            return this.mobID;
        }
        return this.getRandomEntity().entityType;
    }

    public void setEntityName(String string) {
        this.mobID = string;
    }

    private boolean isActivated() {
        BlockPos blockPos = this.getSpawnerPosition();
        return this.getSpawnerWorld().isAnyPlayerWithinRangeAt((double)blockPos.getX() + 0.5, (double)blockPos.getY() + 0.5, (double)blockPos.getZ() + 0.5, this.activatingRangeFromPlayer);
    }

    public void updateSpawner() {
        if (!this.isActivated()) {
            return;
        }
        BlockPos blockPos = this.getSpawnerPosition();
        if (this.getSpawnerWorld().isRemote) {
            double d = (float)blockPos.getX() + this.getSpawnerWorld().rand.nextFloat();
            \u2603 = (float)blockPos.getY() + this.getSpawnerWorld().rand.nextFloat();
            \u2603 = (float)blockPos.getZ() + this.getSpawnerWorld().rand.nextFloat();
            this.getSpawnerWorld().spawnParticle(EnumParticleTypes.SMOKE_NORMAL, d, \u2603, \u2603, 0.0, 0.0, 0.0, new int[0]);
            this.getSpawnerWorld().spawnParticle(EnumParticleTypes.FLAME, d, \u2603, \u2603, 0.0, 0.0, 0.0, new int[0]);
            if (this.spawnDelay > 0) {
                --this.spawnDelay;
            }
            this.prevMobRotation = this.mobRotation;
            this.mobRotation = (this.mobRotation + (double)(1000.0f / ((float)this.spawnDelay + 200.0f))) % 360.0;
        } else {
            if (this.spawnDelay == -1) {
                this.resetTimer();
            }
            if (this.spawnDelay > 0) {
                --this.spawnDelay;
                return;
            }
            boolean \u26037 = false;
            for (int i = 0; i < this.spawnCount; ++i) {
                Entity entity = EntityList.createEntityByName(this.getEntityNameToSpawn(), this.getSpawnerWorld());
                if (entity == null) {
                    return;
                }
                int \u26032 = this.getSpawnerWorld().getEntitiesWithinAABB(entity.getClass(), new AxisAlignedBB(blockPos.getX(), blockPos.getY(), blockPos.getZ(), blockPos.getX() + 1, blockPos.getY() + 1, blockPos.getZ() + 1).expand(this.spawnRange, this.spawnRange, this.spawnRange)).size();
                if (\u26032 >= this.maxNearbyEntities) {
                    this.resetTimer();
                    return;
                }
                double \u26033 = (double)blockPos.getX() + (this.getSpawnerWorld().rand.nextDouble() - this.getSpawnerWorld().rand.nextDouble()) * (double)this.spawnRange + 0.5;
                double \u26034 = blockPos.getY() + this.getSpawnerWorld().rand.nextInt(3) - 1;
                double \u26035 = (double)blockPos.getZ() + (this.getSpawnerWorld().rand.nextDouble() - this.getSpawnerWorld().rand.nextDouble()) * (double)this.spawnRange + 0.5;
                EntityLiving \u26036 = entity instanceof EntityLiving ? (EntityLiving)entity : null;
                entity.setLocationAndAngles(\u26033, \u26034, \u26035, this.getSpawnerWorld().rand.nextFloat() * 360.0f, 0.0f);
                if (\u26036 != null && (!\u26036.getCanSpawnHere() || !\u26036.isNotColliding())) continue;
                this.spawnNewEntity(entity, true);
                this.getSpawnerWorld().playAuxSFX(2004, blockPos, 0);
                if (\u26036 != null) {
                    \u26036.spawnExplosionParticle();
                }
                \u26037 = true;
            }
            if (\u26037) {
                this.resetTimer();
            }
        }
    }

    private Entity spawnNewEntity(Entity entity2, boolean bl) {
        if (this.getRandomEntity() != null) {
            NBTTagCompound object = new NBTTagCompound();
            entity2.writeToNBTOptional(object);
            for (String string : this.getRandomEntity().nbtData.getKeySet()) {
                NBTBase object3 = this.getRandomEntity().nbtData.getTag(string);
                object.setTag(string, object3.copy());
            }
            entity2.readFromNBT(object);
            if (entity2.worldObj != null && bl) {
                entity2.worldObj.spawnEntityInWorld(entity2);
            }
            Object \u26032 = entity2;
            while (object.hasKey("Riding", 10)) {
                NBTTagCompound nBTTagCompound = object.getCompoundTag("Riding");
                Entity entity = EntityList.createEntityByName(nBTTagCompound.getString("id"), entity2.worldObj);
                if (entity != null) {
                    NBTTagCompound nBTTagCompound2 = new NBTTagCompound();
                    entity.writeToNBTOptional(nBTTagCompound2);
                    for (String string : nBTTagCompound.getKeySet()) {
                        NBTBase nBTBase = nBTTagCompound.getTag(string);
                        nBTTagCompound2.setTag(string, nBTBase.copy());
                    }
                    entity.readFromNBT(nBTTagCompound2);
                    entity.setLocationAndAngles(((Entity)\u26032).posX, ((Entity)\u26032).posY, ((Entity)\u26032).posZ, ((Entity)\u26032).rotationYaw, ((Entity)\u26032).rotationPitch);
                    if (entity2.worldObj != null && bl) {
                        entity2.worldObj.spawnEntityInWorld(entity);
                    }
                    ((Entity)\u26032).mountEntity(entity);
                }
                \u26032 = entity;
                object = nBTTagCompound;
            }
        } else if (entity2 instanceof EntityLivingBase && entity2.worldObj != null && bl) {
            if (entity2 instanceof EntityLiving) {
                ((EntityLiving)entity2).onInitialSpawn(entity2.worldObj.getDifficultyForLocation(new BlockPos(entity2)), null);
            }
            entity2.worldObj.spawnEntityInWorld(entity2);
        }
        return entity2;
    }

    private void resetTimer() {
        this.spawnDelay = this.maxSpawnDelay <= this.minSpawnDelay ? this.minSpawnDelay : this.minSpawnDelay + this.getSpawnerWorld().rand.nextInt(this.maxSpawnDelay - this.minSpawnDelay);
        if (this.minecartToSpawn.size() > 0) {
            this.setRandomEntity(WeightedRandom.getRandomItem(this.getSpawnerWorld().rand, this.minecartToSpawn));
        }
        this.func_98267_a(1);
    }

    public void readFromNBT(NBTTagCompound nBTTagCompound2) {
        NBTTagCompound nBTTagCompound2;
        this.mobID = nBTTagCompound2.getString("EntityId");
        this.spawnDelay = nBTTagCompound2.getShort("Delay");
        this.minecartToSpawn.clear();
        if (nBTTagCompound2.hasKey("SpawnPotentials", 9)) {
            NBTTagList nBTTagList = nBTTagCompound2.getTagList("SpawnPotentials", 10);
            for (int i = 0; i < nBTTagList.tagCount(); ++i) {
                this.minecartToSpawn.add(new WeightedRandomMinecart(nBTTagList.getCompoundTagAt(i)));
            }
        }
        if (nBTTagCompound2.hasKey("SpawnData", 10)) {
            this.setRandomEntity(new WeightedRandomMinecart(nBTTagCompound2.getCompoundTag("SpawnData"), this.mobID));
        } else {
            this.setRandomEntity(null);
        }
        if (nBTTagCompound2.hasKey("MinSpawnDelay", 99)) {
            this.minSpawnDelay = nBTTagCompound2.getShort("MinSpawnDelay");
            this.maxSpawnDelay = nBTTagCompound2.getShort("MaxSpawnDelay");
            this.spawnCount = nBTTagCompound2.getShort("SpawnCount");
        }
        if (nBTTagCompound2.hasKey("MaxNearbyEntities", 99)) {
            this.maxNearbyEntities = nBTTagCompound2.getShort("MaxNearbyEntities");
            this.activatingRangeFromPlayer = nBTTagCompound2.getShort("RequiredPlayerRange");
        }
        if (nBTTagCompound2.hasKey("SpawnRange", 99)) {
            this.spawnRange = nBTTagCompound2.getShort("SpawnRange");
        }
        if (this.getSpawnerWorld() != null) {
            this.cachedEntity = null;
        }
    }

    public void writeToNBT(NBTTagCompound nBTTagCompound2) {
        String string = this.getEntityNameToSpawn();
        if (StringUtils.isNullOrEmpty(string)) {
            return;
        }
        nBTTagCompound2.setString("EntityId", string);
        nBTTagCompound2.setShort("Delay", (short)this.spawnDelay);
        nBTTagCompound2.setShort("MinSpawnDelay", (short)this.minSpawnDelay);
        nBTTagCompound2.setShort("MaxSpawnDelay", (short)this.maxSpawnDelay);
        nBTTagCompound2.setShort("SpawnCount", (short)this.spawnCount);
        nBTTagCompound2.setShort("MaxNearbyEntities", (short)this.maxNearbyEntities);
        nBTTagCompound2.setShort("RequiredPlayerRange", (short)this.activatingRangeFromPlayer);
        nBTTagCompound2.setShort("SpawnRange", (short)this.spawnRange);
        if (this.getRandomEntity() != null) {
            nBTTagCompound2.setTag("SpawnData", this.getRandomEntity().nbtData.copy());
        }
        if (this.getRandomEntity() != null || this.minecartToSpawn.size() > 0) {
            NBTTagCompound nBTTagCompound2;
            NBTTagList nBTTagList = new NBTTagList();
            if (this.minecartToSpawn.size() > 0) {
                for (WeightedRandomMinecart weightedRandomMinecart : this.minecartToSpawn) {
                    nBTTagList.appendTag(weightedRandomMinecart.toNBT());
                }
            } else {
                nBTTagList.appendTag(this.getRandomEntity().toNBT());
            }
            nBTTagCompound2.setTag("SpawnPotentials", nBTTagList);
        }
    }

    public Entity func_180612_a(World world) {
        if (this.cachedEntity == null && (\u2603 = EntityList.createEntityByName(this.getEntityNameToSpawn(), world)) != null) {
            this.cachedEntity = \u2603 = this.spawnNewEntity(\u2603, false);
        }
        return this.cachedEntity;
    }

    public boolean setDelayToMin(int n) {
        if (n == 1 && this.getSpawnerWorld().isRemote) {
            this.spawnDelay = this.minSpawnDelay;
            return true;
        }
        return false;
    }

    private WeightedRandomMinecart getRandomEntity() {
        return this.randomEntity;
    }

    public void setRandomEntity(WeightedRandomMinecart weightedRandomMinecart) {
        this.randomEntity = weightedRandomMinecart;
    }

    public abstract void func_98267_a(int var1);

    public abstract World getSpawnerWorld();

    public abstract BlockPos getSpawnerPosition();

    public double getMobRotation() {
        return this.mobRotation;
    }

    public double getPrevMobRotation() {
        return this.prevMobRotation;
    }

    public class WeightedRandomMinecart
    extends WeightedRandom.Item {
        private final NBTTagCompound nbtData;
        private final String entityType;

        public WeightedRandomMinecart(NBTTagCompound nBTTagCompound) {
            this(nBTTagCompound.getCompoundTag("Properties"), nBTTagCompound.getString("Type"), nBTTagCompound.getInteger("Weight"));
        }

        public WeightedRandomMinecart(NBTTagCompound nBTTagCompound, String string) {
            this(nBTTagCompound, string, 1);
        }

        private WeightedRandomMinecart(NBTTagCompound nBTTagCompound2, String string2, int n) {
            NBTTagCompound nBTTagCompound2;
            super(n);
            if (string2.equals("Minecart")) {
                String string2 = nBTTagCompound2 != null ? EntityMinecart.EnumMinecartType.byNetworkID(nBTTagCompound2.getInteger("Type")).getName() : "MinecartRideable";
            }
            this.nbtData = nBTTagCompound2;
            this.entityType = string2;
        }

        public NBTTagCompound toNBT() {
            NBTTagCompound nBTTagCompound = new NBTTagCompound();
            nBTTagCompound.setTag("Properties", this.nbtData);
            nBTTagCompound.setString("Type", this.entityType);
            nBTTagCompound.setInteger("Weight", this.itemWeight);
            return nBTTagCompound;
        }
    }
}

