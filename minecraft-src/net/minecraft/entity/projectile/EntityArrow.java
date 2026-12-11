/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.entity.projectile;

import java.util.List;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.IProjectile;
import net.minecraft.entity.monster.EntityEnderman;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.network.play.server.S2BPacketChangeGameState;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.BlockPos;
import net.minecraft.util.DamageSource;
import net.minecraft.util.EnumParticleTypes;
import net.minecraft.util.MathHelper;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;

public class EntityArrow
extends Entity
implements IProjectile {
    private int xTile = -1;
    private int yTile = -1;
    private int zTile = -1;
    private Block inTile;
    private int inData;
    private boolean inGround;
    public int canBePickedUp;
    public int arrowShake;
    public Entity shootingEntity;
    private int ticksInGround;
    private int ticksInAir;
    private double damage = 2.0;
    private int knockbackStrength;

    public EntityArrow(World world) {
        super(world);
        this.renderDistanceWeight = 10.0;
        this.setSize(0.5f, 0.5f);
    }

    public EntityArrow(World world, double d, double d2, double d3) {
        super(world);
        this.renderDistanceWeight = 10.0;
        this.setSize(0.5f, 0.5f);
        this.setPosition(d, d2, d3);
    }

    public EntityArrow(World world, EntityLivingBase entityLivingBase, EntityLivingBase entityLivingBase2, float f, float f2) {
        super(world);
        this.renderDistanceWeight = 10.0;
        this.shootingEntity = entityLivingBase;
        if (entityLivingBase instanceof EntityPlayer) {
            this.canBePickedUp = 1;
        }
        this.posY = entityLivingBase.posY + (double)entityLivingBase.getEyeHeight() - (double)0.1f;
        double d = entityLivingBase2.posX - entityLivingBase.posX;
        \u2603 = entityLivingBase2.getEntityBoundingBox().minY + (double)(entityLivingBase2.height / 3.0f) - this.posY;
        \u2603 = entityLivingBase2.posZ - entityLivingBase.posZ;
        \u2603 = MathHelper.sqrt_double(d * d + \u2603 * \u2603);
        if (\u2603 < 1.0E-7) {
            return;
        }
        float \u26032 = (float)(MathHelper.atan2(\u2603, d) * 180.0 / 3.1415927410125732) - 90.0f;
        float \u26033 = (float)(-(MathHelper.atan2(\u2603, \u2603) * 180.0 / 3.1415927410125732));
        \u2603 = d / \u2603;
        \u2603 = \u2603 / \u2603;
        this.setLocationAndAngles(entityLivingBase.posX + \u2603, this.posY, entityLivingBase.posZ + \u2603, \u26032, \u26033);
        float \u26034 = (float)(\u2603 * (double)0.2f);
        this.setThrowableHeading(d, \u2603 + (double)\u26034, \u2603, f, f2);
    }

    public EntityArrow(World world, EntityLivingBase entityLivingBase, float f) {
        super(world);
        this.renderDistanceWeight = 10.0;
        this.shootingEntity = entityLivingBase;
        if (entityLivingBase instanceof EntityPlayer) {
            this.canBePickedUp = 1;
        }
        this.setSize(0.5f, 0.5f);
        this.setLocationAndAngles(entityLivingBase.posX, entityLivingBase.posY + (double)entityLivingBase.getEyeHeight(), entityLivingBase.posZ, entityLivingBase.rotationYaw, entityLivingBase.rotationPitch);
        this.posX -= (double)(MathHelper.cos(this.rotationYaw / 180.0f * (float)Math.PI) * 0.16f);
        this.posY -= (double)0.1f;
        this.posZ -= (double)(MathHelper.sin(this.rotationYaw / 180.0f * (float)Math.PI) * 0.16f);
        this.setPosition(this.posX, this.posY, this.posZ);
        this.motionX = -MathHelper.sin(this.rotationYaw / 180.0f * (float)Math.PI) * MathHelper.cos(this.rotationPitch / 180.0f * (float)Math.PI);
        this.motionZ = MathHelper.cos(this.rotationYaw / 180.0f * (float)Math.PI) * MathHelper.cos(this.rotationPitch / 180.0f * (float)Math.PI);
        this.motionY = -MathHelper.sin(this.rotationPitch / 180.0f * (float)Math.PI);
        this.setThrowableHeading(this.motionX, this.motionY, this.motionZ, f * 1.5f, 1.0f);
    }

    @Override
    protected void entityInit() {
        this.dataWatcher.addObject(16, (byte)0);
    }

    @Override
    public void setThrowableHeading(double d, double d2, double d3, float f, float f2) {
        \u2603 = MathHelper.sqrt_double(d * d + d2 * d2 + d3 * d3);
        d /= (double)\u2603;
        d2 /= (double)\u2603;
        d3 /= (double)\u2603;
        d += this.rand.nextGaussian() * (double)(this.rand.nextBoolean() ? -1 : 1) * (double)0.0075f * (double)f2;
        d2 += this.rand.nextGaussian() * (double)(this.rand.nextBoolean() ? -1 : 1) * (double)0.0075f * (double)f2;
        d3 += this.rand.nextGaussian() * (double)(this.rand.nextBoolean() ? -1 : 1) * (double)0.0075f * (double)f2;
        this.motionX = d *= (double)f;
        this.motionY = d2 *= (double)f;
        this.motionZ = d3 *= (double)f;
        \u2603 = MathHelper.sqrt_double(d * d + d3 * d3);
        this.prevRotationYaw = this.rotationYaw = (float)(MathHelper.atan2(d, d3) * 180.0 / 3.1415927410125732);
        this.prevRotationPitch = this.rotationPitch = (float)(MathHelper.atan2(d2, \u2603) * 180.0 / 3.1415927410125732);
        this.ticksInGround = 0;
    }

    @Override
    public void setPositionAndRotation2(double d, double d2, double d3, float f, float f2, int n, boolean bl) {
        this.setPosition(d, d2, d3);
        this.setRotation(f, f2);
    }

    @Override
    public void setVelocity(double d, double d2, double d3) {
        this.motionX = d;
        this.motionY = d2;
        this.motionZ = d3;
        if (this.prevRotationPitch == 0.0f && this.prevRotationYaw == 0.0f) {
            float f = MathHelper.sqrt_double(d * d + d3 * d3);
            this.prevRotationYaw = this.rotationYaw = (float)(MathHelper.atan2(d, d3) * 180.0 / 3.1415927410125732);
            this.prevRotationPitch = this.rotationPitch = (float)(MathHelper.atan2(d2, f) * 180.0 / 3.1415927410125732);
            this.prevRotationPitch = this.rotationPitch;
            this.prevRotationYaw = this.rotationYaw;
            this.setLocationAndAngles(this.posX, this.posY, this.posZ, this.rotationYaw, this.rotationPitch);
            this.ticksInGround = 0;
        }
    }

    @Override
    public void onUpdate() {
        float f;
        float \u26037;
        Object \u260311;
        int \u260312;
        Object object;
        Block block;
        super.onUpdate();
        if (this.prevRotationPitch == 0.0f && this.prevRotationYaw == 0.0f) {
            float f2 = MathHelper.sqrt_double(this.motionX * this.motionX + this.motionZ * this.motionZ);
            this.prevRotationYaw = this.rotationYaw = (float)(MathHelper.atan2(this.motionX, this.motionZ) * 180.0 / 3.1415927410125732);
            this.prevRotationPitch = this.rotationPitch = (float)(MathHelper.atan2(this.motionY, f2) * 180.0 / 3.1415927410125732);
        }
        if ((block = (\u2603 = this.worldObj.getBlockState(\u2603 = new BlockPos(this.xTile, this.yTile, this.zTile))).getBlock()).getMaterial() != Material.air) {
            block.setBlockBoundsBasedOnState(this.worldObj, \u2603);
            object = block.getCollisionBoundingBox(this.worldObj, \u2603, \u2603);
            if (object != null && ((AxisAlignedBB)object).isVecInside(new Vec3(this.posX, this.posY, this.posZ))) {
                this.inGround = true;
            }
        }
        if (this.arrowShake > 0) {
            --this.arrowShake;
        }
        if (this.inGround) {
            int \u26032 = block.getMetaFromState(\u2603);
            if (block != this.inTile || \u26032 != this.inData) {
                this.inGround = false;
                this.motionX *= (double)(this.rand.nextFloat() * 0.2f);
                this.motionY *= (double)(this.rand.nextFloat() * 0.2f);
                this.motionZ *= (double)(this.rand.nextFloat() * 0.2f);
                this.ticksInGround = 0;
                this.ticksInAir = 0;
            } else {
                ++this.ticksInGround;
                if (this.ticksInGround >= 1200) {
                    this.setDead();
                }
            }
            return;
        }
        ++this.ticksInAir;
        object = new Vec3(this.posX, this.posY, this.posZ);
        Vec3 \u26033 = new Vec3(this.posX + this.motionX, this.posY + this.motionY, this.posZ + this.motionZ);
        MovingObjectPosition \u26034 = this.worldObj.rayTraceBlocks((Vec3)object, \u26033, false, true, false);
        object = new Vec3(this.posX, this.posY, this.posZ);
        \u26033 = new Vec3(this.posX + this.motionX, this.posY + this.motionY, this.posZ + this.motionZ);
        if (\u26034 != null) {
            \u26033 = new Vec3(\u26034.hitVec.xCoord, \u26034.hitVec.yCoord, \u26034.hitVec.zCoord);
        }
        \u2603 = null;
        List<Entity> \u26035 = this.worldObj.getEntitiesWithinAABBExcludingEntity(this, this.getEntityBoundingBox().addCoord(this.motionX, this.motionY, this.motionZ).expand(1.0, 1.0, 1.0));
        double \u26036 = 0.0;
        for (\u260312 = 0; \u260312 < \u26035.size(); ++\u260312) {
            \u260311 = \u26035.get(\u260312);
            if (!((Entity)\u260311).canBeCollidedWith() || \u260311 == this.shootingEntity && this.ticksInAir < 5) continue;
            \u26037 = 0.3f;
            object2 = ((Entity)\u260311).getEntityBoundingBox().expand(\u26037, \u26037, \u26037);
            MovingObjectPosition \u26038 = ((AxisAlignedBB)object2).calculateIntercept((Vec3)object, \u26033);
            if (\u26038 == null || !((\u2603 = ((Vec3)object).squareDistanceTo(\u26038.hitVec)) < \u26036) && \u26036 != 0.0) continue;
            \u2603 = \u260311;
            \u26036 = \u2603;
        }
        if (\u2603 != null) {
            \u26034 = new MovingObjectPosition((Entity)\u2603);
        }
        if (\u26034 != null && \u26034.entityHit != null && \u26034.entityHit instanceof EntityPlayer) {
            EntityPlayer entityPlayer = (EntityPlayer)\u26034.entityHit;
            if (entityPlayer.capabilities.disableDamage || this.shootingEntity instanceof EntityPlayer && !((EntityPlayer)this.shootingEntity).canAttackPlayer(entityPlayer)) {
                \u26034 = null;
            }
        }
        if (\u26034 != null) {
            if (\u26034.entityHit != null) {
                float f3 = MathHelper.sqrt_double(this.motionX * this.motionX + this.motionY * this.motionY + this.motionZ * this.motionZ);
                int \u26039 = MathHelper.ceiling_double_int((double)f3 * this.damage);
                if (this.getIsCritical()) {
                    \u26039 += this.rand.nextInt(\u26039 / 2 + 2);
                }
                DamageSource \u260310 = this.shootingEntity == null ? DamageSource.causeArrowDamage(this, this) : DamageSource.causeArrowDamage(this, this.shootingEntity);
                if (this.isBurning() && !(\u26034.entityHit instanceof EntityEnderman)) {
                    \u26034.entityHit.setFire(5);
                }
                if (\u26034.entityHit.attackEntityFrom(\u260310, \u26039)) {
                    if (\u26034.entityHit instanceof EntityLivingBase) {
                        Object object2 = (EntityLivingBase)\u26034.entityHit;
                        if (!this.worldObj.isRemote) {
                            ((EntityLivingBase)object2).setArrowCountInEntity(((EntityLivingBase)object2).getArrowCountInEntity() + 1);
                        }
                        if (this.knockbackStrength > 0 && (\u2603 = MathHelper.sqrt_double(this.motionX * this.motionX + this.motionZ * this.motionZ)) > 0.0f) {
                            \u26034.entityHit.addVelocity(this.motionX * (double)this.knockbackStrength * (double)0.6f / (double)\u2603, 0.1, this.motionZ * (double)this.knockbackStrength * (double)0.6f / (double)\u2603);
                        }
                        if (this.shootingEntity instanceof EntityLivingBase) {
                            EnchantmentHelper.applyThornEnchantments((EntityLivingBase)object2, this.shootingEntity);
                            EnchantmentHelper.applyArthropodEnchantments((EntityLivingBase)this.shootingEntity, (Entity)object2);
                        }
                        if (this.shootingEntity != null && \u26034.entityHit != this.shootingEntity && \u26034.entityHit instanceof EntityPlayer && this.shootingEntity instanceof EntityPlayerMP) {
                            ((EntityPlayerMP)this.shootingEntity).playerNetServerHandler.sendPacket(new S2BPacketChangeGameState(6, 0.0f));
                        }
                    }
                    this.playSound("random.bowhit", 1.0f, 1.2f / (this.rand.nextFloat() * 0.2f + 0.9f));
                    if (!(\u26034.entityHit instanceof EntityEnderman)) {
                        this.setDead();
                    }
                } else {
                    this.motionX *= (double)-0.1f;
                    this.motionY *= (double)-0.1f;
                    this.motionZ *= (double)-0.1f;
                    this.rotationYaw += 180.0f;
                    this.prevRotationYaw += 180.0f;
                    this.ticksInAir = 0;
                }
            } else {
                BlockPos blockPos = \u26034.getBlockPos();
                this.xTile = blockPos.getX();
                this.yTile = blockPos.getY();
                this.zTile = blockPos.getZ();
                \u260311 = this.worldObj.getBlockState(blockPos);
                this.inTile = \u260311.getBlock();
                this.inData = this.inTile.getMetaFromState((IBlockState)\u260311);
                this.motionX = (float)(\u26034.hitVec.xCoord - this.posX);
                this.motionY = (float)(\u26034.hitVec.yCoord - this.posY);
                this.motionZ = (float)(\u26034.hitVec.zCoord - this.posZ);
                \u26037 = MathHelper.sqrt_double(this.motionX * this.motionX + this.motionY * this.motionY + this.motionZ * this.motionZ);
                this.posX -= this.motionX / (double)\u26037 * (double)0.05f;
                this.posY -= this.motionY / (double)\u26037 * (double)0.05f;
                this.posZ -= this.motionZ / (double)\u26037 * (double)0.05f;
                this.playSound("random.bowhit", 1.0f, 1.2f / (this.rand.nextFloat() * 0.2f + 0.9f));
                this.inGround = true;
                this.arrowShake = 7;
                this.setIsCritical(false);
                if (this.inTile.getMaterial() != Material.air) {
                    this.inTile.onEntityCollidedWithBlock(this.worldObj, blockPos, (IBlockState)\u260311, this);
                }
            }
        }
        if (this.getIsCritical()) {
            for (\u260312 = 0; \u260312 < 4; ++\u260312) {
                this.worldObj.spawnParticle(EnumParticleTypes.CRIT, this.posX + this.motionX * (double)\u260312 / 4.0, this.posY + this.motionY * (double)\u260312 / 4.0, this.posZ + this.motionZ * (double)\u260312 / 4.0, -this.motionX, -this.motionY + 0.2, -this.motionZ, new int[0]);
            }
        }
        this.posX += this.motionX;
        this.posY += this.motionY;
        this.posZ += this.motionZ;
        float f4 = MathHelper.sqrt_double(this.motionX * this.motionX + this.motionZ * this.motionZ);
        this.rotationYaw = (float)(MathHelper.atan2(this.motionX, this.motionZ) * 180.0 / 3.1415927410125732);
        this.rotationPitch = (float)(MathHelper.atan2(this.motionY, f4) * 180.0 / 3.1415927410125732);
        while (this.rotationPitch - this.prevRotationPitch < -180.0f) {
            this.prevRotationPitch -= 360.0f;
        }
        while (this.rotationPitch - this.prevRotationPitch >= 180.0f) {
            this.prevRotationPitch += 360.0f;
        }
        while (this.rotationYaw - this.prevRotationYaw < -180.0f) {
            this.prevRotationYaw -= 360.0f;
        }
        while (this.rotationYaw - this.prevRotationYaw >= 180.0f) {
            this.prevRotationYaw += 360.0f;
        }
        this.rotationPitch = this.prevRotationPitch + (this.rotationPitch - this.prevRotationPitch) * 0.2f;
        this.rotationYaw = this.prevRotationYaw + (this.rotationYaw - this.prevRotationYaw) * 0.2f;
        f = 0.99f;
        \u2603 = 0.05f;
        if (this.isInWater()) {
            for (int i = 0; i < 4; ++i) {
                float f5 = 0.25f;
                this.worldObj.spawnParticle(EnumParticleTypes.WATER_BUBBLE, this.posX - this.motionX * (double)f5, this.posY - this.motionY * (double)f5, this.posZ - this.motionZ * (double)f5, this.motionX, this.motionY, this.motionZ, new int[0]);
            }
            f = 0.6f;
        }
        if (this.isWet()) {
            this.extinguish();
        }
        this.motionX *= (double)f;
        this.motionY *= (double)f;
        this.motionZ *= (double)f;
        this.motionY -= (double)\u2603;
        this.setPosition(this.posX, this.posY, this.posZ);
        this.doBlockCollisions();
    }

    @Override
    public void writeEntityToNBT(NBTTagCompound nBTTagCompound) {
        nBTTagCompound.setShort("xTile", (short)this.xTile);
        nBTTagCompound.setShort("yTile", (short)this.yTile);
        nBTTagCompound.setShort("zTile", (short)this.zTile);
        nBTTagCompound.setShort("life", (short)this.ticksInGround);
        ResourceLocation resourceLocation = (ResourceLocation)Block.blockRegistry.getNameForObject(this.inTile);
        nBTTagCompound.setString("inTile", resourceLocation == null ? "" : resourceLocation.toString());
        nBTTagCompound.setByte("inData", (byte)this.inData);
        nBTTagCompound.setByte("shake", (byte)this.arrowShake);
        nBTTagCompound.setByte("inGround", (byte)(this.inGround ? (char)'\u0001' : '\u0000'));
        nBTTagCompound.setByte("pickup", (byte)this.canBePickedUp);
        nBTTagCompound.setDouble("damage", this.damage);
    }

    @Override
    public void readEntityFromNBT(NBTTagCompound nBTTagCompound) {
        this.xTile = nBTTagCompound.getShort("xTile");
        this.yTile = nBTTagCompound.getShort("yTile");
        this.zTile = nBTTagCompound.getShort("zTile");
        this.ticksInGround = nBTTagCompound.getShort("life");
        this.inTile = nBTTagCompound.hasKey("inTile", 8) ? Block.getBlockFromName(nBTTagCompound.getString("inTile")) : Block.getBlockById(nBTTagCompound.getByte("inTile") & 0xFF);
        this.inData = nBTTagCompound.getByte("inData") & 0xFF;
        this.arrowShake = nBTTagCompound.getByte("shake") & 0xFF;
        boolean bl = this.inGround = nBTTagCompound.getByte("inGround") == 1;
        if (nBTTagCompound.hasKey("damage", 99)) {
            this.damage = nBTTagCompound.getDouble("damage");
        }
        if (nBTTagCompound.hasKey("pickup", 99)) {
            this.canBePickedUp = nBTTagCompound.getByte("pickup");
        } else if (nBTTagCompound.hasKey("player", 99)) {
            this.canBePickedUp = nBTTagCompound.getBoolean("player") ? 1 : 0;
        }
    }

    @Override
    public void onCollideWithPlayer(EntityPlayer entityPlayer) {
        boolean bl;
        if (this.worldObj.isRemote || !this.inGround || this.arrowShake > 0) {
            return;
        }
        boolean bl2 = bl = this.canBePickedUp == 1 || this.canBePickedUp == 2 && entityPlayer.capabilities.isCreativeMode;
        if (this.canBePickedUp == 1 && !entityPlayer.inventory.addItemStackToInventory(new ItemStack(Items.arrow, 1))) {
            bl = false;
        }
        if (bl) {
            this.playSound("random.pop", 0.2f, ((this.rand.nextFloat() - this.rand.nextFloat()) * 0.7f + 1.0f) * 2.0f);
            entityPlayer.onItemPickup(this, 1);
            this.setDead();
        }
    }

    @Override
    protected boolean canTriggerWalking() {
        return false;
    }

    public void setDamage(double d) {
        this.damage = d;
    }

    public double getDamage() {
        return this.damage;
    }

    public void setKnockbackStrength(int n) {
        this.knockbackStrength = n;
    }

    @Override
    public boolean canAttackWithItem() {
        return false;
    }

    @Override
    public float getEyeHeight() {
        return 0.0f;
    }

    public void setIsCritical(boolean bl) {
        byte by = this.dataWatcher.getWatchableObjectByte(16);
        if (bl) {
            this.dataWatcher.updateObject(16, (byte)(by | 1));
        } else {
            this.dataWatcher.updateObject(16, (byte)(by & 0xFFFFFFFE));
        }
    }

    public boolean getIsCritical() {
        byte by = this.dataWatcher.getWatchableObjectByte(16);
        return (by & 1) != 0;
    }
}

