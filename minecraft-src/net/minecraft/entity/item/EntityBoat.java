/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.entity.item;

import java.util.List;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.BlockPos;
import net.minecraft.util.DamageSource;
import net.minecraft.util.EntityDamageSourceIndirect;
import net.minecraft.util.EnumParticleTypes;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

public class EntityBoat
extends Entity {
    private boolean isBoatEmpty = true;
    private double speedMultiplier = 0.07;
    private int boatPosRotationIncrements;
    private double boatX;
    private double boatY;
    private double boatZ;
    private double boatYaw;
    private double boatPitch;
    private double velocityX;
    private double velocityY;
    private double velocityZ;

    public EntityBoat(World world) {
        super(world);
        this.preventEntitySpawning = true;
        this.setSize(1.5f, 0.6f);
    }

    @Override
    protected boolean canTriggerWalking() {
        return false;
    }

    @Override
    protected void entityInit() {
        this.dataWatcher.addObject(17, new Integer(0));
        this.dataWatcher.addObject(18, new Integer(1));
        this.dataWatcher.addObject(19, new Float(0.0f));
    }

    @Override
    public AxisAlignedBB getCollisionBox(Entity entity) {
        return entity.getEntityBoundingBox();
    }

    @Override
    public AxisAlignedBB getCollisionBoundingBox() {
        return this.getEntityBoundingBox();
    }

    @Override
    public boolean canBePushed() {
        return true;
    }

    public EntityBoat(World world, double d, double d2, double d3) {
        this(world);
        this.setPosition(d, d2, d3);
        this.motionX = 0.0;
        this.motionY = 0.0;
        this.motionZ = 0.0;
        this.prevPosX = d;
        this.prevPosY = d2;
        this.prevPosZ = d3;
    }

    @Override
    public double getMountedYOffset() {
        return -0.3;
    }

    @Override
    public boolean attackEntityFrom(DamageSource damageSource, float f) {
        if (this.isEntityInvulnerable(damageSource)) {
            return false;
        }
        if (this.worldObj.isRemote || this.isDead) {
            return true;
        }
        if (this.riddenByEntity != null && this.riddenByEntity == damageSource.getEntity() && damageSource instanceof EntityDamageSourceIndirect) {
            return false;
        }
        this.setForwardDirection(-this.getForwardDirection());
        this.setTimeSinceHit(10);
        this.setDamageTaken(this.getDamageTaken() + f * 10.0f);
        this.setBeenAttacked();
        boolean bl = \u2603 = damageSource.getEntity() instanceof EntityPlayer && ((EntityPlayer)damageSource.getEntity()).capabilities.isCreativeMode;
        if (\u2603 || this.getDamageTaken() > 40.0f) {
            if (this.riddenByEntity != null) {
                this.riddenByEntity.mountEntity(this);
            }
            if (!\u2603 && this.worldObj.getGameRules().getBoolean("doEntityDrops")) {
                this.dropItemWithOffset(Items.boat, 1, 0.0f);
            }
            this.setDead();
        }
        return true;
    }

    @Override
    public void performHurtAnimation() {
        this.setForwardDirection(-this.getForwardDirection());
        this.setTimeSinceHit(10);
        this.setDamageTaken(this.getDamageTaken() * 11.0f);
    }

    @Override
    public boolean canBeCollidedWith() {
        return !this.isDead;
    }

    @Override
    public void setPositionAndRotation2(double d4, double d2, double d3, float f, float f2, int n, boolean bl) {
        double d4;
        if (bl && this.riddenByEntity != null) {
            this.prevPosX = this.posX = d4;
            this.prevPosY = this.posY = d2;
            this.prevPosZ = this.posZ = d3;
            this.rotationYaw = f;
            this.rotationPitch = f2;
            this.boatPosRotationIncrements = 0;
            this.setPosition(d4, d2, d3);
            this.velocityX = 0.0;
            this.motionX = 0.0;
            this.velocityY = 0.0;
            this.motionY = 0.0;
            this.velocityZ = 0.0;
            this.motionZ = 0.0;
            return;
        }
        if (this.isBoatEmpty) {
            this.boatPosRotationIncrements = n + 5;
        } else {
            double d5 = d4 - this.posX;
            \u2603 = d2 - this.posY;
            \u2603 = d3 - this.posZ;
            \u2603 = d5 * d5 + \u2603 * \u2603 + \u2603 * \u2603;
            if (\u2603 > 1.0) {
                this.boatPosRotationIncrements = 3;
            } else {
                return;
            }
        }
        this.boatX = d4;
        this.boatY = d2;
        this.boatZ = d3;
        this.boatYaw = f;
        this.boatPitch = f2;
        this.motionX = this.velocityX;
        this.motionY = this.velocityY;
        this.motionZ = this.velocityZ;
    }

    @Override
    public void setVelocity(double d, double d2, double d3) {
        this.velocityX = this.motionX = d;
        this.velocityY = this.motionY = d2;
        this.velocityZ = this.motionZ = d3;
    }

    @Override
    public void onUpdate() {
        int \u26037;
        double \u26036;
        double d;
        super.onUpdate();
        if (this.getTimeSinceHit() > 0) {
            this.setTimeSinceHit(this.getTimeSinceHit() - 1);
        }
        if (this.getDamageTaken() > 0.0f) {
            this.setDamageTaken(this.getDamageTaken() - 1.0f);
        }
        this.prevPosX = this.posX;
        this.prevPosY = this.posY;
        this.prevPosZ = this.posZ;
        int n = 5;
        double \u26032 = 0.0;
        for (\u2603 = 0; \u2603 < n; ++\u2603) {
            double d2 = this.getEntityBoundingBox().minY + (this.getEntityBoundingBox().maxY - this.getEntityBoundingBox().minY) * (double)(\u2603 + 0) / (double)n - 0.125;
            \u2603 = this.getEntityBoundingBox().minY + (this.getEntityBoundingBox().maxY - this.getEntityBoundingBox().minY) * (double)(\u2603 + 1) / (double)n - 0.125;
            AxisAlignedBB \u26033 = new AxisAlignedBB(this.getEntityBoundingBox().minX, d2, this.getEntityBoundingBox().minZ, this.getEntityBoundingBox().maxX, \u2603, this.getEntityBoundingBox().maxZ);
            if (!this.worldObj.isAABBInMaterial(\u26033, Material.water)) continue;
            \u26032 += 1.0 / (double)n;
        }
        \u2603 = Math.sqrt(this.motionX * this.motionX + this.motionZ * this.motionZ);
        if (\u2603 > 0.2975) {
            d = Math.cos((double)this.rotationYaw * Math.PI / 180.0);
            \u26035 = Math.sin((double)this.rotationYaw * Math.PI / 180.0);
            int n2 = 0;
            while ((double)n2 < 1.0 + \u2603 * 60.0) {
                double d3 = this.rand.nextFloat() * 2.0f - 1.0f;
                \u2603 = (double)(this.rand.nextInt(2) * 2 - 1) * 0.7;
                if (this.rand.nextBoolean()) {
                    \u2603 = this.posX - d * d3 * 0.8 + \u26035 * \u2603;
                    \u2603 = this.posZ - \u26035 * d3 * 0.8 - d * \u2603;
                    this.worldObj.spawnParticle(EnumParticleTypes.WATER_SPLASH, \u2603, this.posY - 0.125, \u2603, this.motionX, this.motionY, this.motionZ, new int[0]);
                } else {
                    \u2603 = this.posX + d + \u26035 * d3 * 0.7;
                    \u2603 = this.posZ + \u26035 - d * d3 * 0.7;
                    this.worldObj.spawnParticle(EnumParticleTypes.WATER_SPLASH, \u2603, this.posY - 0.125, \u2603, this.motionX, this.motionY, this.motionZ, new int[0]);
                }
                ++n2;
            }
        }
        if (this.worldObj.isRemote && this.isBoatEmpty) {
            if (this.boatPosRotationIncrements > 0) {
                d = this.posX + (this.boatX - this.posX) / (double)this.boatPosRotationIncrements;
                \u26035 = this.posY + (this.boatY - this.posY) / (double)this.boatPosRotationIncrements;
                \u2603 = this.posZ + (this.boatZ - this.posZ) / (double)this.boatPosRotationIncrements;
                \u2603 = MathHelper.wrapAngleTo180_double(this.boatYaw - (double)this.rotationYaw);
                this.rotationYaw = (float)((double)this.rotationYaw + \u2603 / (double)this.boatPosRotationIncrements);
                this.rotationPitch = (float)((double)this.rotationPitch + (this.boatPitch - (double)this.rotationPitch) / (double)this.boatPosRotationIncrements);
                --this.boatPosRotationIncrements;
                this.setPosition(d, \u26035, \u2603);
                this.setRotation(this.rotationYaw, this.rotationPitch);
            } else {
                d = this.posX + this.motionX;
                \u26035 = this.posY + this.motionY;
                \u2603 = this.posZ + this.motionZ;
                this.setPosition(d, \u26035, \u2603);
                if (this.onGround) {
                    this.motionX *= 0.5;
                    this.motionY *= 0.5;
                    this.motionZ *= 0.5;
                }
                this.motionX *= (double)0.99f;
                this.motionY *= (double)0.95f;
                this.motionZ *= (double)0.99f;
            }
            return;
        }
        if (\u26032 < 1.0) {
            d = \u26032 * 2.0 - 1.0;
            this.motionY += (double)0.04f * d;
        } else {
            if (this.motionY < 0.0) {
                this.motionY /= 2.0;
            }
            this.motionY += (double)0.007f;
        }
        if (this.riddenByEntity instanceof EntityLivingBase) {
            EntityLivingBase entityLivingBase = (EntityLivingBase)this.riddenByEntity;
            float \u26034 = this.riddenByEntity.rotationYaw + -entityLivingBase.moveStrafing * 90.0f;
            this.motionX += -Math.sin(\u26034 * (float)Math.PI / 180.0f) * this.speedMultiplier * (double)entityLivingBase.moveForward * (double)0.05f;
            this.motionZ += Math.cos(\u26034 * (float)Math.PI / 180.0f) * this.speedMultiplier * (double)entityLivingBase.moveForward * (double)0.05f;
        }
        if ((\u26036 = Math.sqrt(this.motionX * this.motionX + this.motionZ * this.motionZ)) > 0.35) {
            double \u26035 = 0.35 / \u26036;
            this.motionX *= \u26035;
            this.motionZ *= \u26035;
            \u26036 = 0.35;
        }
        if (\u26036 > \u2603 && this.speedMultiplier < 0.35) {
            this.speedMultiplier += (0.35 - this.speedMultiplier) / 35.0;
            if (this.speedMultiplier > 0.35) {
                this.speedMultiplier = 0.35;
            }
        } else {
            this.speedMultiplier -= (this.speedMultiplier - 0.07) / 35.0;
            if (this.speedMultiplier < 0.07) {
                this.speedMultiplier = 0.07;
            }
        }
        for (\u26037 = 0; \u26037 < 4; ++\u26037) {
            int n3 = MathHelper.floor_double(this.posX + ((double)(\u26037 % 2) - 0.5) * 0.8);
            n2 = MathHelper.floor_double(this.posZ + ((double)(\u26037 / 2) - 0.5) * 0.8);
            for (\u2603 = 0; \u2603 < 2; ++\u2603) {
                \u2603 = MathHelper.floor_double(this.posY) + \u2603;
                BlockPos blockPos = new BlockPos(n3, \u2603, n2);
                Block \u26038 = this.worldObj.getBlockState(blockPos).getBlock();
                if (\u26038 == Blocks.snow_layer) {
                    this.worldObj.setBlockToAir(blockPos);
                    this.isCollidedHorizontally = false;
                    continue;
                }
                if (\u26038 != Blocks.waterlily) continue;
                this.worldObj.destroyBlock(blockPos, true);
                this.isCollidedHorizontally = false;
            }
        }
        if (this.onGround) {
            this.motionX *= 0.5;
            this.motionY *= 0.5;
            this.motionZ *= 0.5;
        }
        this.moveEntity(this.motionX, this.motionY, this.motionZ);
        if (this.isCollidedHorizontally && \u2603 > 0.2975) {
            if (!this.worldObj.isRemote && !this.isDead) {
                this.setDead();
                if (this.worldObj.getGameRules().getBoolean("doEntityDrops")) {
                    for (\u26037 = 0; \u26037 < 3; ++\u26037) {
                        this.dropItemWithOffset(Item.getItemFromBlock(Blocks.planks), 1, 0.0f);
                    }
                    for (\u26037 = 0; \u26037 < 2; ++\u26037) {
                        this.dropItemWithOffset(Items.stick, 1, 0.0f);
                    }
                }
            }
        } else {
            this.motionX *= (double)0.99f;
            this.motionY *= (double)0.95f;
            this.motionZ *= (double)0.99f;
        }
        this.rotationPitch = 0.0f;
        double d4 = this.rotationYaw;
        \u2603 = this.prevPosX - this.posX;
        \u2603 = this.prevPosZ - this.posZ;
        if (\u2603 * \u2603 + \u2603 * \u2603 > 0.001) {
            d4 = (float)(MathHelper.atan2(\u2603, \u2603) * 180.0 / Math.PI);
        }
        if ((\u2603 = MathHelper.wrapAngleTo180_double(d4 - (double)this.rotationYaw)) > 20.0) {
            \u2603 = 20.0;
        }
        if (\u2603 < -20.0) {
            \u2603 = -20.0;
        }
        this.rotationYaw = (float)((double)this.rotationYaw + \u2603);
        this.setRotation(this.rotationYaw, this.rotationPitch);
        if (this.worldObj.isRemote) {
            return;
        }
        List<Entity> \u26039 = this.worldObj.getEntitiesWithinAABBExcludingEntity(this, this.getEntityBoundingBox().expand(0.2f, 0.0, 0.2f));
        if (\u26039 != null && !\u26039.isEmpty()) {
            for (int i = 0; i < \u26039.size(); ++i) {
                Entity entity = \u26039.get(i);
                if (entity == this.riddenByEntity || !entity.canBePushed() || !(entity instanceof EntityBoat)) continue;
                entity.applyEntityCollision(this);
            }
        }
        if (this.riddenByEntity != null && this.riddenByEntity.isDead) {
            this.riddenByEntity = null;
        }
    }

    @Override
    public void updateRiderPosition() {
        if (this.riddenByEntity == null) {
            return;
        }
        double d = Math.cos((double)this.rotationYaw * Math.PI / 180.0) * 0.4;
        \u2603 = Math.sin((double)this.rotationYaw * Math.PI / 180.0) * 0.4;
        this.riddenByEntity.setPosition(this.posX + d, this.posY + this.getMountedYOffset() + this.riddenByEntity.getYOffset(), this.posZ + \u2603);
    }

    @Override
    protected void writeEntityToNBT(NBTTagCompound nBTTagCompound) {
    }

    @Override
    protected void readEntityFromNBT(NBTTagCompound nBTTagCompound) {
    }

    @Override
    public boolean interactFirst(EntityPlayer entityPlayer) {
        if (this.riddenByEntity != null && this.riddenByEntity instanceof EntityPlayer && this.riddenByEntity != entityPlayer) {
            return true;
        }
        if (!this.worldObj.isRemote) {
            entityPlayer.mountEntity(this);
        }
        return true;
    }

    @Override
    protected void updateFallState(double d2, boolean bl, Block block, BlockPos blockPos) {
        double d2;
        if (bl) {
            if (this.fallDistance > 3.0f) {
                this.fall(this.fallDistance, 1.0f);
                if (!this.worldObj.isRemote && !this.isDead) {
                    this.setDead();
                    if (this.worldObj.getGameRules().getBoolean("doEntityDrops")) {
                        int n;
                        for (n = 0; n < 3; ++n) {
                            this.dropItemWithOffset(Item.getItemFromBlock(Blocks.planks), 1, 0.0f);
                        }
                        for (n = 0; n < 2; ++n) {
                            this.dropItemWithOffset(Items.stick, 1, 0.0f);
                        }
                    }
                }
                this.fallDistance = 0.0f;
            }
        } else if (this.worldObj.getBlockState(new BlockPos(this).down()).getBlock().getMaterial() != Material.water && d2 < 0.0) {
            this.fallDistance = (float)((double)this.fallDistance - d2);
        }
    }

    public void setDamageTaken(float f) {
        this.dataWatcher.updateObject(19, Float.valueOf(f));
    }

    public float getDamageTaken() {
        return this.dataWatcher.getWatchableObjectFloat(19);
    }

    public void setTimeSinceHit(int n) {
        this.dataWatcher.updateObject(17, n);
    }

    public int getTimeSinceHit() {
        return this.dataWatcher.getWatchableObjectInt(17);
    }

    public void setForwardDirection(int n) {
        this.dataWatcher.updateObject(18, n);
    }

    public int getForwardDirection() {
        return this.dataWatcher.getWatchableObjectInt(18);
    }

    public void setIsBoatEmpty(boolean bl) {
        this.isBoatEmpty = bl;
    }
}

