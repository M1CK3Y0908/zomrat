/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.google.common.collect.Lists
 */
package net.minecraft.entity.boss;

import com.google.common.collect.Lists;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import net.minecraft.block.Block;
import net.minecraft.block.BlockTorch;
import net.minecraft.block.material.Material;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.IEntityMultiPart;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.boss.EntityDragonPart;
import net.minecraft.entity.boss.IBossDisplayData;
import net.minecraft.entity.item.EntityEnderCrystal;
import net.minecraft.entity.item.EntityXPOrb;
import net.minecraft.entity.monster.IMob;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.BlockPos;
import net.minecraft.util.DamageSource;
import net.minecraft.util.EntityDamageSource;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumParticleTypes;
import net.minecraft.util.MathHelper;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;

public class EntityDragon
extends EntityLiving
implements IBossDisplayData,
IEntityMultiPart,
IMob {
    public double targetX;
    public double targetY;
    public double targetZ;
    public double[][] ringBuffer = new double[64][3];
    public int ringBufferIndex = -1;
    public EntityDragonPart[] dragonPartArray;
    public EntityDragonPart dragonPartHead = new EntityDragonPart(this, "head", 6.0f, 6.0f);
    public EntityDragonPart dragonPartBody = new EntityDragonPart(this, "body", 8.0f, 8.0f);
    public EntityDragonPart dragonPartTail1 = new EntityDragonPart(this, "tail", 4.0f, 4.0f);
    public EntityDragonPart dragonPartTail2 = new EntityDragonPart(this, "tail", 4.0f, 4.0f);
    public EntityDragonPart dragonPartTail3 = new EntityDragonPart(this, "tail", 4.0f, 4.0f);
    public EntityDragonPart dragonPartWing1 = new EntityDragonPart(this, "wing", 4.0f, 4.0f);
    public EntityDragonPart dragonPartWing2 = new EntityDragonPart(this, "wing", 4.0f, 4.0f);
    public float prevAnimTime;
    public float animTime;
    public boolean forceNewTarget;
    public boolean slowed;
    private Entity target;
    public int deathTicks;
    public EntityEnderCrystal healingEnderCrystal;

    public EntityDragon(World world) {
        super(world);
        this.dragonPartArray = new EntityDragonPart[]{this.dragonPartHead, this.dragonPartBody, this.dragonPartTail1, this.dragonPartTail2, this.dragonPartTail3, this.dragonPartWing1, this.dragonPartWing2};
        this.setHealth(this.getMaxHealth());
        this.setSize(16.0f, 8.0f);
        this.noClip = true;
        this.isImmuneToFire = true;
        this.targetY = 100.0;
        this.ignoreFrustumCheck = true;
    }

    @Override
    protected void applyEntityAttributes() {
        super.applyEntityAttributes();
        this.getEntityAttribute(SharedMonsterAttributes.maxHealth).setBaseValue(200.0);
    }

    @Override
    protected void entityInit() {
        super.entityInit();
    }

    public double[] getMovementOffsets(int n, float f) {
        if (this.getHealth() <= 0.0f) {
            f = 0.0f;
        }
        f = 1.0f - f;
        int n2 = this.ringBufferIndex - n * 1 & 0x3F;
        \u2603 = this.ringBufferIndex - n * 1 - 1 & 0x3F;
        double[] \u26032 = new double[3];
        double \u26033 = this.ringBuffer[n2][0];
        double \u26034 = MathHelper.wrapAngleTo180_double(this.ringBuffer[\u2603][0] - \u26033);
        \u26032[0] = \u26033 + \u26034 * (double)f;
        \u26033 = this.ringBuffer[n2][1];
        \u26034 = this.ringBuffer[\u2603][1] - \u26033;
        \u26032[1] = \u26033 + \u26034 * (double)f;
        \u26032[2] = this.ringBuffer[n2][2] + (this.ringBuffer[\u2603][2] - this.ringBuffer[n2][2]) * (double)f;
        return \u26032;
    }

    @Override
    public void onLivingUpdate() {
        float \u26032;
        float f;
        if (this.worldObj.isRemote) {
            f = MathHelper.cos(this.animTime * (float)Math.PI * 2.0f);
            f2 = MathHelper.cos(this.prevAnimTime * (float)Math.PI * 2.0f);
            if (f2 <= -0.3f && f >= -0.3f && !this.isSilent()) {
                this.worldObj.playSound(this.posX, this.posY, this.posZ, "mob.enderdragon.wings", 5.0f, 0.8f + this.rand.nextFloat() * 0.3f, false);
            }
        }
        this.prevAnimTime = this.animTime;
        if (this.getHealth() <= 0.0f) {
            f = (this.rand.nextFloat() - 0.5f) * 8.0f;
            f2 = (this.rand.nextFloat() - 0.5f) * 4.0f;
            \u2603 = (this.rand.nextFloat() - 0.5f) * 8.0f;
            this.worldObj.spawnParticle(EnumParticleTypes.EXPLOSION_LARGE, this.posX + (double)f, this.posY + 2.0 + (double)f2, this.posZ + (double)\u2603, 0.0, 0.0, 0.0, new int[0]);
            return;
        }
        this.updateDragonEnderCrystal();
        f = 0.2f / (MathHelper.sqrt_double(this.motionX * this.motionX + this.motionZ * this.motionZ) * 10.0f + 1.0f);
        this.animTime = this.slowed ? (this.animTime += f * 0.5f) : (this.animTime += (f *= (float)Math.pow(2.0, this.motionY)));
        this.rotationYaw = MathHelper.wrapAngleTo180_float(this.rotationYaw);
        if (this.isAIDisabled()) {
            this.animTime = 0.5f;
            return;
        }
        if (this.ringBufferIndex < 0) {
            for (int i = 0; i < this.ringBuffer.length; ++i) {
                this.ringBuffer[i][0] = this.rotationYaw;
                this.ringBuffer[i][1] = this.posY;
            }
        }
        if (++this.ringBufferIndex == this.ringBuffer.length) {
            this.ringBufferIndex = 0;
        }
        this.ringBuffer[this.ringBufferIndex][0] = this.rotationYaw;
        this.ringBuffer[this.ringBufferIndex][1] = this.posY;
        if (this.worldObj.isRemote) {
            if (this.newPosRotationIncrements > 0) {
                double d = this.posX + (this.newPosX - this.posX) / (double)this.newPosRotationIncrements;
                \u2603 = this.posY + (this.newPosY - this.posY) / (double)this.newPosRotationIncrements;
                \u2603 = this.posZ + (this.newPosZ - this.posZ) / (double)this.newPosRotationIncrements;
                \u2603 = MathHelper.wrapAngleTo180_double(this.newRotationYaw - (double)this.rotationYaw);
                this.rotationYaw = (float)((double)this.rotationYaw + \u2603 / (double)this.newPosRotationIncrements);
                this.rotationPitch = (float)((double)this.rotationPitch + (this.newRotationPitch - (double)this.rotationPitch) / (double)this.newPosRotationIncrements);
                --this.newPosRotationIncrements;
                this.setPosition(d, \u2603, \u2603);
                this.setRotation(this.rotationYaw, this.rotationPitch);
            }
        } else {
            double d = this.targetX - this.posX;
            \u2603 = this.targetY - this.posY;
            \u2603 = this.targetZ - this.posZ;
            \u2603 = d * d + \u2603 * \u2603 + \u2603 * \u2603;
            if (this.target != null) {
                this.targetX = this.target.posX;
                this.targetZ = this.target.posZ;
                \u2603 = this.targetX - this.posX;
                \u2603 = this.targetZ - this.posZ;
                \u2603 = Math.sqrt(\u2603 * \u2603 + \u2603 * \u2603);
                \u2603 = (double)0.4f + \u2603 / 80.0 - 1.0;
                if (\u2603 > 10.0) {
                    \u2603 = 10.0;
                }
                this.targetY = this.target.getEntityBoundingBox().minY + \u2603;
            } else {
                this.targetX += this.rand.nextGaussian() * 2.0;
                this.targetZ += this.rand.nextGaussian() * 2.0;
            }
            if (this.forceNewTarget || \u2603 < 100.0 || \u2603 > 22500.0 || this.isCollidedHorizontally || this.isCollidedVertically) {
                this.setNewTarget();
            }
            \u2603 /= (double)MathHelper.sqrt_double(d * d + \u2603 * \u2603);
            \u26032 = 0.6f;
            \u2603 = MathHelper.clamp_double(\u2603, -\u26032, \u26032);
            this.motionY += \u2603 * (double)0.1f;
            this.rotationYaw = MathHelper.wrapAngleTo180_float(this.rotationYaw);
            \u2603 = 180.0 - MathHelper.atan2(d, \u2603) * 180.0 / 3.1415927410125732;
            \u2603 = MathHelper.wrapAngleTo180_double(\u2603 - (double)this.rotationYaw);
            if (\u2603 > 50.0) {
                \u2603 = 50.0;
            }
            if (\u2603 < -50.0) {
                \u2603 = -50.0;
            }
            Vec3 \u26033 = new Vec3(this.targetX - this.posX, this.targetY - this.posY, this.targetZ - this.posZ).normalize();
            \u2603 = -MathHelper.cos(this.rotationYaw * (float)Math.PI / 180.0f);
            Vec3 \u26034 = new Vec3(MathHelper.sin(this.rotationYaw * (float)Math.PI / 180.0f), this.motionY, \u2603).normalize();
            float \u26035 = ((float)\u26034.dotProduct(\u26033) + 0.5f) / 1.5f;
            if (\u26035 < 0.0f) {
                \u26035 = 0.0f;
            }
            this.randomYawVelocity *= 0.8f;
            float \u26036 = MathHelper.sqrt_double(this.motionX * this.motionX + this.motionZ * this.motionZ) * 1.0f + 1.0f;
            \u2603 = Math.sqrt(this.motionX * this.motionX + this.motionZ * this.motionZ) * 1.0 + 1.0;
            if (\u2603 > 40.0) {
                \u2603 = 40.0;
            }
            this.randomYawVelocity = (float)((double)this.randomYawVelocity + \u2603 * ((double)0.7f / \u2603 / (double)\u26036));
            this.rotationYaw += this.randomYawVelocity * 0.1f;
            float \u26037 = (float)(2.0 / (\u2603 + 1.0));
            float \u26038 = 0.06f;
            this.moveFlying(0.0f, -1.0f, \u26038 * (\u26035 * \u26037 + (1.0f - \u26037)));
            if (this.slowed) {
                this.moveEntity(this.motionX * (double)0.8f, this.motionY * (double)0.8f, this.motionZ * (double)0.8f);
            } else {
                this.moveEntity(this.motionX, this.motionY, this.motionZ);
            }
            Vec3 \u26039 = new Vec3(this.motionX, this.motionY, this.motionZ).normalize();
            float \u260310 = ((float)\u26039.dotProduct(\u26034) + 1.0f) / 2.0f;
            \u260310 = 0.8f + 0.15f * \u260310;
            this.motionX *= (double)\u260310;
            this.motionZ *= (double)\u260310;
            this.motionY *= (double)0.91f;
        }
        this.renderYawOffset = this.rotationYaw;
        this.dragonPartHead.height = 3.0f;
        this.dragonPartHead.width = 3.0f;
        this.dragonPartTail1.height = 2.0f;
        this.dragonPartTail1.width = 2.0f;
        this.dragonPartTail2.height = 2.0f;
        this.dragonPartTail2.width = 2.0f;
        this.dragonPartTail3.height = 2.0f;
        this.dragonPartTail3.width = 2.0f;
        this.dragonPartBody.height = 3.0f;
        this.dragonPartBody.width = 5.0f;
        this.dragonPartWing1.height = 2.0f;
        this.dragonPartWing1.width = 4.0f;
        this.dragonPartWing2.height = 3.0f;
        this.dragonPartWing2.width = 4.0f;
        float f2 = (float)(this.getMovementOffsets(5, 1.0f)[1] - this.getMovementOffsets(10, 1.0f)[1]) * 10.0f / 180.0f * (float)Math.PI;
        \u2603 = MathHelper.cos(f2);
        \u2603 = -MathHelper.sin(f2);
        \u2603 = this.rotationYaw * (float)Math.PI / 180.0f;
        \u2603 = MathHelper.sin(\u2603);
        \u2603 = MathHelper.cos(\u2603);
        this.dragonPartBody.onUpdate();
        this.dragonPartBody.setLocationAndAngles(this.posX + (double)(\u2603 * 0.5f), this.posY, this.posZ - (double)(\u2603 * 0.5f), 0.0f, 0.0f);
        this.dragonPartWing1.onUpdate();
        this.dragonPartWing1.setLocationAndAngles(this.posX + (double)(\u2603 * 4.5f), this.posY + 2.0, this.posZ + (double)(\u2603 * 4.5f), 0.0f, 0.0f);
        this.dragonPartWing2.onUpdate();
        this.dragonPartWing2.setLocationAndAngles(this.posX - (double)(\u2603 * 4.5f), this.posY + 2.0, this.posZ - (double)(\u2603 * 4.5f), 0.0f, 0.0f);
        if (!this.worldObj.isRemote && this.hurtTime == 0) {
            this.collideWithEntities(this.worldObj.getEntitiesWithinAABBExcludingEntity(this, this.dragonPartWing1.getEntityBoundingBox().expand(4.0, 2.0, 4.0).offset(0.0, -2.0, 0.0)));
            this.collideWithEntities(this.worldObj.getEntitiesWithinAABBExcludingEntity(this, this.dragonPartWing2.getEntityBoundingBox().expand(4.0, 2.0, 4.0).offset(0.0, -2.0, 0.0)));
            this.attackEntitiesInList(this.worldObj.getEntitiesWithinAABBExcludingEntity(this, this.dragonPartHead.getEntityBoundingBox().expand(1.0, 1.0, 1.0)));
        }
        double[] \u260311 = this.getMovementOffsets(5, 1.0f);
        double[] \u260312 = this.getMovementOffsets(0, 1.0f);
        \u26032 = MathHelper.sin(this.rotationYaw * (float)Math.PI / 180.0f - this.randomYawVelocity * 0.01f);
        \u2603 = MathHelper.cos(this.rotationYaw * (float)Math.PI / 180.0f - this.randomYawVelocity * 0.01f);
        this.dragonPartHead.onUpdate();
        this.dragonPartHead.setLocationAndAngles(this.posX + (double)(\u26032 * 5.5f * \u2603), this.posY + (\u260312[1] - \u260311[1]) * 1.0 + (double)(\u2603 * 5.5f), this.posZ - (double)(\u2603 * 5.5f * \u2603), 0.0f, 0.0f);
        for (int i = 0; i < 3; ++i) {
            EntityDragonPart entityDragonPart = null;
            if (i == 0) {
                entityDragonPart = this.dragonPartTail1;
            }
            if (i == 1) {
                entityDragonPart = this.dragonPartTail2;
            }
            if (i == 2) {
                entityDragonPart = this.dragonPartTail3;
            }
            double[] \u260313 = this.getMovementOffsets(12 + i * 2, 1.0f);
            float \u260314 = this.rotationYaw * (float)Math.PI / 180.0f + this.simplifyAngle(\u260313[0] - \u260311[0]) * (float)Math.PI / 180.0f * 1.0f;
            float \u260315 = MathHelper.sin(\u260314);
            float \u260316 = MathHelper.cos(\u260314);
            float \u260317 = 1.5f;
            float \u260318 = (float)(i + 1) * 2.0f;
            entityDragonPart.onUpdate();
            entityDragonPart.setLocationAndAngles(this.posX - (double)((\u2603 * \u260317 + \u260315 * \u260318) * \u2603), this.posY + (\u260313[1] - \u260311[1]) * 1.0 - (double)((\u260318 + \u260317) * \u2603) + 1.5, this.posZ + (double)((\u2603 * \u260317 + \u260316 * \u260318) * \u2603), 0.0f, 0.0f);
        }
        if (!this.worldObj.isRemote) {
            this.slowed = this.destroyBlocksInAABB(this.dragonPartHead.getEntityBoundingBox()) | this.destroyBlocksInAABB(this.dragonPartBody.getEntityBoundingBox());
        }
    }

    private void updateDragonEnderCrystal() {
        if (this.healingEnderCrystal != null) {
            if (this.healingEnderCrystal.isDead) {
                if (!this.worldObj.isRemote) {
                    this.attackEntityFromPart(this.dragonPartHead, DamageSource.setExplosionSource(null), 10.0f);
                }
                this.healingEnderCrystal = null;
            } else if (this.ticksExisted % 10 == 0 && this.getHealth() < this.getMaxHealth()) {
                this.setHealth(this.getHealth() + 1.0f);
            }
        }
        if (this.rand.nextInt(10) == 0) {
            float f = 32.0f;
            List<EntityEnderCrystal> \u26032 = this.worldObj.getEntitiesWithinAABB(EntityEnderCrystal.class, this.getEntityBoundingBox().expand(f, f, f));
            EntityEnderCrystal \u26033 = null;
            double \u26034 = Double.MAX_VALUE;
            for (EntityEnderCrystal entityEnderCrystal : \u26032) {
                double d = entityEnderCrystal.getDistanceSqToEntity(this);
                if (!(d < \u26034)) continue;
                \u26034 = d;
                \u26033 = entityEnderCrystal;
            }
            this.healingEnderCrystal = \u26033;
        }
    }

    private void collideWithEntities(List<Entity> list) {
        double d = (this.dragonPartBody.getEntityBoundingBox().minX + this.dragonPartBody.getEntityBoundingBox().maxX) / 2.0;
        \u2603 = (this.dragonPartBody.getEntityBoundingBox().minZ + this.dragonPartBody.getEntityBoundingBox().maxZ) / 2.0;
        for (Entity entity : list) {
            if (!(entity instanceof EntityLivingBase)) continue;
            double d2 = entity.posX - d;
            \u2603 = entity.posZ - \u2603;
            \u2603 = d2 * d2 + \u2603 * \u2603;
            entity.addVelocity(d2 / \u2603 * 4.0, 0.2f, \u2603 / \u2603 * 4.0);
        }
    }

    private void attackEntitiesInList(List<Entity> list) {
        for (int i = 0; i < list.size(); ++i) {
            Entity entity = list.get(i);
            if (!(entity instanceof EntityLivingBase)) continue;
            entity.attackEntityFrom(DamageSource.causeMobDamage(this), 10.0f);
            this.applyEnchantments(this, entity);
        }
    }

    private void setNewTarget() {
        this.forceNewTarget = false;
        ArrayList arrayList = Lists.newArrayList(this.worldObj.playerEntities);
        Iterator \u26032 = arrayList.iterator();
        while (\u26032.hasNext()) {
            if (!((EntityPlayer)\u26032.next()).isSpectator()) continue;
            \u26032.remove();
        }
        if (this.rand.nextInt(2) == 0 && !arrayList.isEmpty()) {
            this.target = (Entity)arrayList.get(this.rand.nextInt(arrayList.size()));
        } else {
            do {
                this.targetX = 0.0;
                this.targetY = 70.0f + this.rand.nextFloat() * 50.0f;
                this.targetZ = 0.0;
                this.targetX += (double)(this.rand.nextFloat() * 120.0f - 60.0f);
                this.targetZ += (double)(this.rand.nextFloat() * 120.0f - 60.0f);
            } while (!(\u2603 = (\u2603 = this.posX - this.targetX) * \u2603 + (\u2603 = this.posY - this.targetY) * \u2603 + (\u2603 = this.posZ - this.targetZ) * \u2603 > 100.0));
            this.target = null;
        }
    }

    private float simplifyAngle(double d) {
        return (float)MathHelper.wrapAngleTo180_double(d);
    }

    private boolean destroyBlocksInAABB(AxisAlignedBB axisAlignedBB) {
        int n = MathHelper.floor_double(axisAlignedBB.minX);
        \u2603 = MathHelper.floor_double(axisAlignedBB.minY);
        \u2603 = MathHelper.floor_double(axisAlignedBB.minZ);
        \u2603 = MathHelper.floor_double(axisAlignedBB.maxX);
        \u2603 = MathHelper.floor_double(axisAlignedBB.maxY);
        \u2603 = MathHelper.floor_double(axisAlignedBB.maxZ);
        boolean \u26032 = false;
        boolean \u26033 = false;
        for (\u2603 = n; \u2603 <= \u2603; ++\u2603) {
            for (\u2603 = \u2603; \u2603 <= \u2603; ++\u2603) {
                for (\u2603 = \u2603; \u2603 <= \u2603; ++\u2603) {
                    BlockPos blockPos = new BlockPos(\u2603, \u2603, \u2603);
                    Block \u26034 = this.worldObj.getBlockState(blockPos).getBlock();
                    if (\u26034.getMaterial() == Material.air) continue;
                    if (\u26034 == Blocks.barrier || \u26034 == Blocks.obsidian || \u26034 == Blocks.end_stone || \u26034 == Blocks.bedrock || \u26034 == Blocks.command_block || !this.worldObj.getGameRules().getBoolean("mobGriefing")) {
                        \u26032 = true;
                        continue;
                    }
                    \u26033 = this.worldObj.setBlockToAir(blockPos) || \u26033;
                }
            }
        }
        if (\u26033) {
            double d = axisAlignedBB.minX + (axisAlignedBB.maxX - axisAlignedBB.minX) * (double)this.rand.nextFloat();
            \u2603 = axisAlignedBB.minY + (axisAlignedBB.maxY - axisAlignedBB.minY) * (double)this.rand.nextFloat();
            \u2603 = axisAlignedBB.minZ + (axisAlignedBB.maxZ - axisAlignedBB.minZ) * (double)this.rand.nextFloat();
            this.worldObj.spawnParticle(EnumParticleTypes.EXPLOSION_LARGE, d, \u2603, \u2603, 0.0, 0.0, 0.0, new int[0]);
        }
        return \u26032;
    }

    @Override
    public boolean attackEntityFromPart(EntityDragonPart entityDragonPart, DamageSource damageSource, float f) {
        if (entityDragonPart != this.dragonPartHead) {
            f = f / 4.0f + 1.0f;
        }
        \u2603 = this.rotationYaw * (float)Math.PI / 180.0f;
        \u2603 = MathHelper.sin(\u2603);
        \u2603 = MathHelper.cos(\u2603);
        this.targetX = this.posX + (double)(\u2603 * 5.0f) + (double)((this.rand.nextFloat() - 0.5f) * 2.0f);
        this.targetY = this.posY + (double)(this.rand.nextFloat() * 3.0f) + 1.0;
        this.targetZ = this.posZ - (double)(\u2603 * 5.0f) + (double)((this.rand.nextFloat() - 0.5f) * 2.0f);
        this.target = null;
        if (damageSource.getEntity() instanceof EntityPlayer || damageSource.isExplosion()) {
            this.attackDragonFrom(damageSource, f);
        }
        return true;
    }

    @Override
    public boolean attackEntityFrom(DamageSource damageSource, float f) {
        if (damageSource instanceof EntityDamageSource && ((EntityDamageSource)damageSource).getIsThornsDamage()) {
            this.attackDragonFrom(damageSource, f);
        }
        return false;
    }

    protected boolean attackDragonFrom(DamageSource damageSource, float f) {
        return super.attackEntityFrom(damageSource, f);
    }

    @Override
    public void onKillCommand() {
        this.setDead();
    }

    @Override
    protected void onDeathUpdate() {
        ++this.deathTicks;
        if (this.deathTicks >= 180 && this.deathTicks <= 200) {
            float f = (this.rand.nextFloat() - 0.5f) * 8.0f;
            \u2603 = (this.rand.nextFloat() - 0.5f) * 4.0f;
            \u2603 = (this.rand.nextFloat() - 0.5f) * 8.0f;
            this.worldObj.spawnParticle(EnumParticleTypes.EXPLOSION_HUGE, this.posX + (double)f, this.posY + 2.0 + (double)\u2603, this.posZ + (double)\u2603, 0.0, 0.0, 0.0, new int[0]);
        }
        boolean bl = this.worldObj.getGameRules().getBoolean("doMobLoot");
        if (!this.worldObj.isRemote) {
            if (this.deathTicks > 150 && this.deathTicks % 5 == 0 && bl) {
                for (int i = 1000; i > 0; i -= \u2603) {
                    \u2603 = EntityXPOrb.getXPSplit(i);
                    this.worldObj.spawnEntityInWorld(new EntityXPOrb(this.worldObj, this.posX, this.posY, this.posZ, \u2603));
                }
            }
            if (this.deathTicks == 1) {
                this.worldObj.playBroadcastSound(1018, new BlockPos(this), 0);
            }
        }
        this.moveEntity(0.0, 0.1f, 0.0);
        this.renderYawOffset = this.rotationYaw += 20.0f;
        if (this.deathTicks == 200 && !this.worldObj.isRemote) {
            if (bl) {
                for (int i = 2000; i > 0; i -= \u2603) {
                    \u2603 = EntityXPOrb.getXPSplit(i);
                    this.worldObj.spawnEntityInWorld(new EntityXPOrb(this.worldObj, this.posX, this.posY, this.posZ, \u2603));
                }
            }
            this.generatePortal(new BlockPos(this.posX, 64.0, this.posZ));
            this.setDead();
        }
    }

    private void generatePortal(BlockPos blockPos) {
        int n = 4;
        double \u26032 = 12.25;
        double \u26033 = 6.25;
        for (\u2603 = -1; \u2603 <= 32; ++\u2603) {
            for (\u2603 = -4; \u2603 <= 4; ++\u2603) {
                for (\u2603 = -4; \u2603 <= 4; ++\u2603) {
                    double d = \u2603 * \u2603 + \u2603 * \u2603;
                    if (d > 12.25) continue;
                    BlockPos \u26034 = blockPos.add(\u2603, \u2603, \u2603);
                    if (\u2603 < 0) {
                        if (!(d <= 6.25)) continue;
                        this.worldObj.setBlockState(\u26034, Blocks.bedrock.getDefaultState());
                        continue;
                    }
                    if (\u2603 > 0) {
                        this.worldObj.setBlockState(\u26034, Blocks.air.getDefaultState());
                        continue;
                    }
                    if (d > 6.25) {
                        this.worldObj.setBlockState(\u26034, Blocks.bedrock.getDefaultState());
                        continue;
                    }
                    this.worldObj.setBlockState(\u26034, Blocks.end_portal.getDefaultState());
                }
            }
        }
        this.worldObj.setBlockState(blockPos, Blocks.bedrock.getDefaultState());
        this.worldObj.setBlockState(blockPos.up(), Blocks.bedrock.getDefaultState());
        BlockPos blockPos2 = blockPos.up(2);
        this.worldObj.setBlockState(blockPos2, Blocks.bedrock.getDefaultState());
        this.worldObj.setBlockState(blockPos2.west(), Blocks.torch.getDefaultState().withProperty(BlockTorch.FACING, EnumFacing.EAST));
        this.worldObj.setBlockState(blockPos2.east(), Blocks.torch.getDefaultState().withProperty(BlockTorch.FACING, EnumFacing.WEST));
        this.worldObj.setBlockState(blockPos2.north(), Blocks.torch.getDefaultState().withProperty(BlockTorch.FACING, EnumFacing.SOUTH));
        this.worldObj.setBlockState(blockPos2.south(), Blocks.torch.getDefaultState().withProperty(BlockTorch.FACING, EnumFacing.NORTH));
        this.worldObj.setBlockState(blockPos.up(3), Blocks.bedrock.getDefaultState());
        this.worldObj.setBlockState(blockPos.up(4), Blocks.dragon_egg.getDefaultState());
    }

    @Override
    protected void despawnEntity() {
    }

    @Override
    public Entity[] getParts() {
        return this.dragonPartArray;
    }

    @Override
    public boolean canBeCollidedWith() {
        return false;
    }

    @Override
    public World getWorld() {
        return this.worldObj;
    }

    @Override
    protected String getLivingSound() {
        return "mob.enderdragon.growl";
    }

    @Override
    protected String getHurtSound() {
        return "mob.enderdragon.hit";
    }

    @Override
    protected float getSoundVolume() {
        return 5.0f;
    }
}

