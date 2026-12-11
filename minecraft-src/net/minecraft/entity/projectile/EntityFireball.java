/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.entity.projectile;

import java.util.List;
import net.minecraft.block.Block;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.BlockPos;
import net.minecraft.util.DamageSource;
import net.minecraft.util.EnumParticleTypes;
import net.minecraft.util.MathHelper;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;

public abstract class EntityFireball
extends Entity {
    private int xTile = -1;
    private int yTile = -1;
    private int zTile = -1;
    private Block inTile;
    private boolean inGround;
    public EntityLivingBase shootingEntity;
    private int ticksAlive;
    private int ticksInAir;
    public double accelerationX;
    public double accelerationY;
    public double accelerationZ;

    public EntityFireball(World world) {
        super(world);
        this.setSize(1.0f, 1.0f);
    }

    @Override
    protected void entityInit() {
    }

    @Override
    public boolean isInRangeToRenderDist(double d) {
        \u2603 = this.getEntityBoundingBox().getAverageEdgeLength() * 4.0;
        if (Double.isNaN(\u2603)) {
            \u2603 = 4.0;
        }
        return d < (\u2603 *= 64.0) * \u2603;
    }

    public EntityFireball(World world, double d, double d2, double d3, double d4, double d5, double d6) {
        super(world);
        this.setSize(1.0f, 1.0f);
        this.setLocationAndAngles(d, d2, d3, this.rotationYaw, this.rotationPitch);
        this.setPosition(d, d2, d3);
        \u2603 = MathHelper.sqrt_double(d4 * d4 + d5 * d5 + d6 * d6);
        this.accelerationX = d4 / \u2603 * 0.1;
        this.accelerationY = d5 / \u2603 * 0.1;
        this.accelerationZ = d6 / \u2603 * 0.1;
    }

    public EntityFireball(World world, EntityLivingBase entityLivingBase, double d, double d2, double d3) {
        super(world);
        this.shootingEntity = entityLivingBase;
        this.setSize(1.0f, 1.0f);
        this.setLocationAndAngles(entityLivingBase.posX, entityLivingBase.posY, entityLivingBase.posZ, entityLivingBase.rotationYaw, entityLivingBase.rotationPitch);
        this.setPosition(this.posX, this.posY, this.posZ);
        this.motionZ = 0.0;
        this.motionY = 0.0;
        this.motionX = 0.0;
        \u2603 = MathHelper.sqrt_double((d += this.rand.nextGaussian() * 0.4) * d + (d2 += this.rand.nextGaussian() * 0.4) * d2 + (d3 += this.rand.nextGaussian() * 0.4) * d3);
        this.accelerationX = d / \u2603 * 0.1;
        this.accelerationY = d2 / \u2603 * 0.1;
        this.accelerationZ = d3 / \u2603 * 0.1;
    }

    @Override
    public void onUpdate() {
        float f;
        if (!this.worldObj.isRemote && (this.shootingEntity != null && this.shootingEntity.isDead || !this.worldObj.isBlockLoaded(new BlockPos(this)))) {
            this.setDead();
            return;
        }
        super.onUpdate();
        this.setFire(1);
        if (this.inGround) {
            if (this.worldObj.getBlockState(new BlockPos(this.xTile, this.yTile, this.zTile)).getBlock() == this.inTile) {
                ++this.ticksAlive;
                if (this.ticksAlive == 600) {
                    this.setDead();
                }
                return;
            }
            this.inGround = false;
            this.motionX *= (double)(this.rand.nextFloat() * 0.2f);
            this.motionY *= (double)(this.rand.nextFloat() * 0.2f);
            this.motionZ *= (double)(this.rand.nextFloat() * 0.2f);
            this.ticksAlive = 0;
            this.ticksInAir = 0;
        } else {
            ++this.ticksInAir;
        }
        Vec3 vec3 = new Vec3(this.posX, this.posY, this.posZ);
        \u2603 = new Vec3(this.posX + this.motionX, this.posY + this.motionY, this.posZ + this.motionZ);
        MovingObjectPosition \u26032 = this.worldObj.rayTraceBlocks(vec3, \u2603);
        vec3 = new Vec3(this.posX, this.posY, this.posZ);
        \u2603 = new Vec3(this.posX + this.motionX, this.posY + this.motionY, this.posZ + this.motionZ);
        if (\u26032 != null) {
            \u2603 = new Vec3(\u26032.hitVec.xCoord, \u26032.hitVec.yCoord, \u26032.hitVec.zCoord);
        }
        Entity \u26033 = null;
        List<Entity> \u26034 = this.worldObj.getEntitiesWithinAABBExcludingEntity(this, this.getEntityBoundingBox().addCoord(this.motionX, this.motionY, this.motionZ).expand(1.0, 1.0, 1.0));
        double \u26035 = 0.0;
        for (int i = 0; i < \u26034.size(); ++i) {
            Entity entity = \u26034.get(i);
            if (!entity.canBeCollidedWith() || entity.isEntityEqual(this.shootingEntity) && this.ticksInAir < 25) continue;
            float \u26036 = 0.3f;
            AxisAlignedBB \u26037 = entity.getEntityBoundingBox().expand(\u26036, \u26036, \u26036);
            MovingObjectPosition \u26038 = \u26037.calculateIntercept(vec3, \u2603);
            if (\u26038 == null || !((\u2603 = vec3.squareDistanceTo(\u26038.hitVec)) < \u26035) && \u26035 != 0.0) continue;
            \u26033 = entity;
            \u26035 = \u2603;
        }
        if (\u26033 != null) {
            \u26032 = new MovingObjectPosition(\u26033);
        }
        if (\u26032 != null) {
            this.onImpact(\u26032);
        }
        this.posX += this.motionX;
        this.posY += this.motionY;
        this.posZ += this.motionZ;
        float f2 = MathHelper.sqrt_double(this.motionX * this.motionX + this.motionZ * this.motionZ);
        this.rotationYaw = (float)(MathHelper.atan2(this.motionZ, this.motionX) * 180.0 / 3.1415927410125732) + 90.0f;
        this.rotationPitch = (float)(MathHelper.atan2(f2, this.motionY) * 180.0 / 3.1415927410125732) - 90.0f;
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
        f = this.getMotionFactor();
        if (this.isInWater()) {
            for (int i = 0; i < 4; ++i) {
                float f3 = 0.25f;
                this.worldObj.spawnParticle(EnumParticleTypes.WATER_BUBBLE, this.posX - this.motionX * (double)f3, this.posY - this.motionY * (double)f3, this.posZ - this.motionZ * (double)f3, this.motionX, this.motionY, this.motionZ, new int[0]);
            }
            f = 0.8f;
        }
        this.motionX += this.accelerationX;
        this.motionY += this.accelerationY;
        this.motionZ += this.accelerationZ;
        this.motionX *= (double)f;
        this.motionY *= (double)f;
        this.motionZ *= (double)f;
        this.worldObj.spawnParticle(EnumParticleTypes.SMOKE_NORMAL, this.posX, this.posY + 0.5, this.posZ, 0.0, 0.0, 0.0, new int[0]);
        this.setPosition(this.posX, this.posY, this.posZ);
    }

    protected float getMotionFactor() {
        return 0.95f;
    }

    protected abstract void onImpact(MovingObjectPosition var1);

    @Override
    public void writeEntityToNBT(NBTTagCompound nBTTagCompound) {
        nBTTagCompound.setShort("xTile", (short)this.xTile);
        nBTTagCompound.setShort("yTile", (short)this.yTile);
        nBTTagCompound.setShort("zTile", (short)this.zTile);
        ResourceLocation resourceLocation = (ResourceLocation)Block.blockRegistry.getNameForObject(this.inTile);
        nBTTagCompound.setString("inTile", resourceLocation == null ? "" : resourceLocation.toString());
        nBTTagCompound.setByte("inGround", (byte)(this.inGround ? (char)'\u0001' : '\u0000'));
        nBTTagCompound.setTag("direction", this.newDoubleNBTList(this.motionX, this.motionY, this.motionZ));
    }

    @Override
    public void readEntityFromNBT(NBTTagCompound nBTTagCompound) {
        this.xTile = nBTTagCompound.getShort("xTile");
        this.yTile = nBTTagCompound.getShort("yTile");
        this.zTile = nBTTagCompound.getShort("zTile");
        this.inTile = nBTTagCompound.hasKey("inTile", 8) ? Block.getBlockFromName(nBTTagCompound.getString("inTile")) : Block.getBlockById(nBTTagCompound.getByte("inTile") & 0xFF);
        boolean bl = this.inGround = nBTTagCompound.getByte("inGround") == 1;
        if (nBTTagCompound.hasKey("direction", 9)) {
            NBTTagList nBTTagList = nBTTagCompound.getTagList("direction", 6);
            this.motionX = nBTTagList.getDoubleAt(0);
            this.motionY = nBTTagList.getDoubleAt(1);
            this.motionZ = nBTTagList.getDoubleAt(2);
        } else {
            this.setDead();
        }
    }

    @Override
    public boolean canBeCollidedWith() {
        return true;
    }

    @Override
    public float getCollisionBorderSize() {
        return 1.0f;
    }

    @Override
    public boolean attackEntityFrom(DamageSource damageSource, float f) {
        if (this.isEntityInvulnerable(damageSource)) {
            return false;
        }
        this.setBeenAttacked();
        if (damageSource.getEntity() != null) {
            Vec3 vec3 = damageSource.getEntity().getLookVec();
            if (vec3 != null) {
                this.motionX = vec3.xCoord;
                this.motionY = vec3.yCoord;
                this.motionZ = vec3.zCoord;
                this.accelerationX = this.motionX * 0.1;
                this.accelerationY = this.motionY * 0.1;
                this.accelerationZ = this.motionZ * 0.1;
            }
            if (damageSource.getEntity() instanceof EntityLivingBase) {
                this.shootingEntity = (EntityLivingBase)damageSource.getEntity();
            }
            return true;
        }
        return false;
    }

    @Override
    public float getBrightness(float f) {
        return 1.0f;
    }

    @Override
    public int getBrightnessForRender(float f) {
        return 0xF000F0;
    }
}

