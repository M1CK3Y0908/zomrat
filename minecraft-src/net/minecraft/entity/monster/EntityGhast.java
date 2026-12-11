/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.entity.monster;

import java.util.Random;
import net.minecraft.entity.EntityFlying;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.EntityAIBase;
import net.minecraft.entity.ai.EntityAIFindEntityNearestPlayer;
import net.minecraft.entity.ai.EntityMoveHelper;
import net.minecraft.entity.monster.IMob;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.projectile.EntityLargeFireball;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.stats.AchievementList;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.BlockPos;
import net.minecraft.util.DamageSource;
import net.minecraft.util.MathHelper;
import net.minecraft.util.Vec3;
import net.minecraft.world.EnumDifficulty;
import net.minecraft.world.World;

public class EntityGhast
extends EntityFlying
implements IMob {
    private int explosionStrength = 1;

    public EntityGhast(World world) {
        super(world);
        this.setSize(4.0f, 4.0f);
        this.isImmuneToFire = true;
        this.experienceValue = 5;
        this.moveHelper = new GhastMoveHelper(this);
        this.tasks.addTask(5, new AIRandomFly(this));
        this.tasks.addTask(7, new AILookAround(this));
        this.tasks.addTask(7, new AIFireballAttack(this));
        this.targetTasks.addTask(1, new EntityAIFindEntityNearestPlayer(this));
    }

    public boolean isAttacking() {
        return this.dataWatcher.getWatchableObjectByte(16) != 0;
    }

    public void setAttacking(boolean bl) {
        this.dataWatcher.updateObject(16, bl ? (byte)1 : 0);
    }

    public int getFireballStrength() {
        return this.explosionStrength;
    }

    @Override
    public void onUpdate() {
        super.onUpdate();
        if (!this.worldObj.isRemote && this.worldObj.getDifficulty() == EnumDifficulty.PEACEFUL) {
            this.setDead();
        }
    }

    @Override
    public boolean attackEntityFrom(DamageSource damageSource, float f) {
        if (this.isEntityInvulnerable(damageSource)) {
            return false;
        }
        if ("fireball".equals(damageSource.getDamageType()) && damageSource.getEntity() instanceof EntityPlayer) {
            super.attackEntityFrom(damageSource, 1000.0f);
            ((EntityPlayer)damageSource.getEntity()).triggerAchievement(AchievementList.ghast);
            return true;
        }
        return super.attackEntityFrom(damageSource, f);
    }

    @Override
    protected void entityInit() {
        super.entityInit();
        this.dataWatcher.addObject(16, (byte)0);
    }

    @Override
    protected void applyEntityAttributes() {
        super.applyEntityAttributes();
        this.getEntityAttribute(SharedMonsterAttributes.maxHealth).setBaseValue(10.0);
        this.getEntityAttribute(SharedMonsterAttributes.followRange).setBaseValue(100.0);
    }

    @Override
    protected String getLivingSound() {
        return "mob.ghast.moan";
    }

    @Override
    protected String getHurtSound() {
        return "mob.ghast.scream";
    }

    @Override
    protected String getDeathSound() {
        return "mob.ghast.death";
    }

    @Override
    protected Item getDropItem() {
        return Items.gunpowder;
    }

    @Override
    protected void dropFewItems(boolean bl, int n) {
        \u2603 = this.rand.nextInt(2) + this.rand.nextInt(1 + n);
        for (\u2603 = 0; \u2603 < \u2603; ++\u2603) {
            this.dropItem(Items.ghast_tear, 1);
        }
        \u2603 = this.rand.nextInt(3) + this.rand.nextInt(1 + n);
        for (\u2603 = 0; \u2603 < \u2603; ++\u2603) {
            this.dropItem(Items.gunpowder, 1);
        }
    }

    @Override
    protected float getSoundVolume() {
        return 10.0f;
    }

    @Override
    public boolean getCanSpawnHere() {
        return this.rand.nextInt(20) == 0 && super.getCanSpawnHere() && this.worldObj.getDifficulty() != EnumDifficulty.PEACEFUL;
    }

    @Override
    public int getMaxSpawnedInChunk() {
        return 1;
    }

    @Override
    public void writeEntityToNBT(NBTTagCompound nBTTagCompound) {
        super.writeEntityToNBT(nBTTagCompound);
        nBTTagCompound.setInteger("ExplosionPower", this.explosionStrength);
    }

    @Override
    public void readEntityFromNBT(NBTTagCompound nBTTagCompound) {
        super.readEntityFromNBT(nBTTagCompound);
        if (nBTTagCompound.hasKey("ExplosionPower", 99)) {
            this.explosionStrength = nBTTagCompound.getInteger("ExplosionPower");
        }
    }

    @Override
    public float getEyeHeight() {
        return 2.6f;
    }

    static class AIFireballAttack
    extends EntityAIBase {
        private EntityGhast parentEntity;
        public int attackTimer;

        public AIFireballAttack(EntityGhast entityGhast) {
            this.parentEntity = entityGhast;
        }

        @Override
        public boolean shouldExecute() {
            return this.parentEntity.getAttackTarget() != null;
        }

        @Override
        public void startExecuting() {
            this.attackTimer = 0;
        }

        @Override
        public void resetTask() {
            this.parentEntity.setAttacking(false);
        }

        @Override
        public void updateTask() {
            EntityLivingBase entityLivingBase = this.parentEntity.getAttackTarget();
            double \u26032 = 64.0;
            if (entityLivingBase.getDistanceSqToEntity(this.parentEntity) < \u26032 * \u26032 && this.parentEntity.canEntityBeSeen(entityLivingBase)) {
                World world = this.parentEntity.worldObj;
                ++this.attackTimer;
                if (this.attackTimer == 10) {
                    world.playAuxSFXAtEntity(null, 1007, new BlockPos(this.parentEntity), 0);
                }
                if (this.attackTimer == 20) {
                    double d = 4.0;
                    Vec3 \u26033 = this.parentEntity.getLook(1.0f);
                    \u2603 = entityLivingBase.posX - (this.parentEntity.posX + \u26033.xCoord * d);
                    \u2603 = entityLivingBase.getEntityBoundingBox().minY + (double)(entityLivingBase.height / 2.0f) - (0.5 + this.parentEntity.posY + (double)(this.parentEntity.height / 2.0f));
                    \u2603 = entityLivingBase.posZ - (this.parentEntity.posZ + \u26033.zCoord * d);
                    world.playAuxSFXAtEntity(null, 1008, new BlockPos(this.parentEntity), 0);
                    EntityLargeFireball \u26034 = new EntityLargeFireball(world, this.parentEntity, \u2603, \u2603, \u2603);
                    \u26034.explosionPower = this.parentEntity.getFireballStrength();
                    \u26034.posX = this.parentEntity.posX + \u26033.xCoord * d;
                    \u26034.posY = this.parentEntity.posY + (double)(this.parentEntity.height / 2.0f) + 0.5;
                    \u26034.posZ = this.parentEntity.posZ + \u26033.zCoord * d;
                    world.spawnEntityInWorld(\u26034);
                    this.attackTimer = -40;
                }
            } else if (this.attackTimer > 0) {
                --this.attackTimer;
            }
            this.parentEntity.setAttacking(this.attackTimer > 10);
        }
    }

    static class AILookAround
    extends EntityAIBase {
        private EntityGhast parentEntity;

        public AILookAround(EntityGhast entityGhast) {
            this.parentEntity = entityGhast;
            this.setMutexBits(2);
        }

        @Override
        public boolean shouldExecute() {
            return true;
        }

        @Override
        public void updateTask() {
            if (this.parentEntity.getAttackTarget() == null) {
                this.parentEntity.renderYawOffset = this.parentEntity.rotationYaw = -((float)MathHelper.atan2(this.parentEntity.motionX, this.parentEntity.motionZ)) * 180.0f / (float)Math.PI;
            } else {
                EntityLivingBase entityLivingBase = this.parentEntity.getAttackTarget();
                double \u26032 = 64.0;
                if (entityLivingBase.getDistanceSqToEntity(this.parentEntity) < \u26032 * \u26032) {
                    double d = entityLivingBase.posX - this.parentEntity.posX;
                    \u2603 = entityLivingBase.posZ - this.parentEntity.posZ;
                    this.parentEntity.renderYawOffset = this.parentEntity.rotationYaw = -((float)MathHelper.atan2(d, \u2603)) * 180.0f / (float)Math.PI;
                }
            }
        }
    }

    static class AIRandomFly
    extends EntityAIBase {
        private EntityGhast parentEntity;

        public AIRandomFly(EntityGhast entityGhast) {
            this.parentEntity = entityGhast;
            this.setMutexBits(1);
        }

        @Override
        public boolean shouldExecute() {
            EntityMoveHelper entityMoveHelper = this.parentEntity.getMoveHelper();
            if (!entityMoveHelper.isUpdating()) {
                return true;
            }
            double \u26032 = entityMoveHelper.getX() - this.parentEntity.posX;
            double \u26033 = \u26032 * \u26032 + (\u2603 = entityMoveHelper.getY() - this.parentEntity.posY) * \u2603 + (\u2603 = entityMoveHelper.getZ() - this.parentEntity.posZ) * \u2603;
            return \u26033 < 1.0 || \u26033 > 3600.0;
        }

        @Override
        public boolean continueExecuting() {
            return false;
        }

        @Override
        public void startExecuting() {
            Random random = this.parentEntity.getRNG();
            double \u26032 = this.parentEntity.posX + (double)((random.nextFloat() * 2.0f - 1.0f) * 16.0f);
            double \u26033 = this.parentEntity.posY + (double)((random.nextFloat() * 2.0f - 1.0f) * 16.0f);
            double \u26034 = this.parentEntity.posZ + (double)((random.nextFloat() * 2.0f - 1.0f) * 16.0f);
            this.parentEntity.getMoveHelper().setMoveTo(\u26032, \u26033, \u26034, 1.0);
        }
    }

    static class GhastMoveHelper
    extends EntityMoveHelper {
        private EntityGhast parentEntity;
        private int courseChangeCooldown;

        public GhastMoveHelper(EntityGhast entityGhast) {
            super(entityGhast);
            this.parentEntity = entityGhast;
        }

        @Override
        public void onUpdateMoveHelper() {
            if (!this.update) {
                return;
            }
            double d = this.posX - this.parentEntity.posX;
            \u2603 = this.posY - this.parentEntity.posY;
            \u2603 = this.posZ - this.parentEntity.posZ;
            \u2603 = d * d + \u2603 * \u2603 + \u2603 * \u2603;
            if (this.courseChangeCooldown-- <= 0) {
                this.courseChangeCooldown += this.parentEntity.getRNG().nextInt(5) + 2;
                if (this.isNotColliding(this.posX, this.posY, this.posZ, \u2603 = (double)MathHelper.sqrt_double(\u2603))) {
                    this.parentEntity.motionX += d / \u2603 * 0.1;
                    this.parentEntity.motionY += \u2603 / \u2603 * 0.1;
                    this.parentEntity.motionZ += \u2603 / \u2603 * 0.1;
                } else {
                    this.update = false;
                }
            }
        }

        private boolean isNotColliding(double d, double d2, double d3, double d4) {
            \u2603 = (d - this.parentEntity.posX) / d4;
            \u2603 = (d2 - this.parentEntity.posY) / d4;
            \u2603 = (d3 - this.parentEntity.posZ) / d4;
            AxisAlignedBB axisAlignedBB = this.parentEntity.getEntityBoundingBox();
            int \u26032 = 1;
            while ((double)\u26032 < d4) {
                if (!this.parentEntity.worldObj.getCollidingBoundingBoxes(this.parentEntity, axisAlignedBB = axisAlignedBB.offset(\u2603, \u2603, \u2603)).isEmpty()) {
                    return false;
                }
                ++\u26032;
            }
            return true;
        }
    }
}

