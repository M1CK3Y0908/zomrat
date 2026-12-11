/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.apache.commons.lang3.Validate
 */
package net.minecraft.entity;

import java.util.List;
import net.minecraft.block.Block;
import net.minecraft.block.BlockRedstoneDiode;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.BlockPos;
import net.minecraft.util.DamageSource;
import net.minecraft.util.EnumFacing;
import net.minecraft.world.World;
import org.apache.commons.lang3.Validate;

public abstract class EntityHanging
extends Entity {
    private int tickCounter1;
    protected BlockPos hangingPosition;
    public EnumFacing facingDirection;

    public EntityHanging(World world) {
        super(world);
        this.setSize(0.5f, 0.5f);
    }

    public EntityHanging(World world, BlockPos blockPos) {
        this(world);
        this.hangingPosition = blockPos;
    }

    @Override
    protected void entityInit() {
    }

    protected void updateFacingWithBoundingBox(EnumFacing enumFacing) {
        Validate.notNull((Object)enumFacing);
        Validate.isTrue((boolean)enumFacing.getAxis().isHorizontal());
        this.facingDirection = enumFacing;
        this.prevRotationYaw = this.rotationYaw = (float)(this.facingDirection.getHorizontalIndex() * 90);
        this.updateBoundingBox();
    }

    private void updateBoundingBox() {
        if (this.facingDirection == null) {
            return;
        }
        double d = (double)this.hangingPosition.getX() + 0.5;
        \u2603 = (double)this.hangingPosition.getY() + 0.5;
        \u2603 = (double)this.hangingPosition.getZ() + 0.5;
        \u2603 = 0.46875;
        \u2603 = this.func_174858_a(this.getWidthPixels());
        \u2603 = this.func_174858_a(this.getHeightPixels());
        d -= (double)this.facingDirection.getFrontOffsetX() * 0.46875;
        \u2603 -= (double)this.facingDirection.getFrontOffsetZ() * 0.46875;
        EnumFacing \u26032 = this.facingDirection.rotateYCCW();
        this.posX = d += \u2603 * (double)\u26032.getFrontOffsetX();
        this.posY = \u2603 += \u2603;
        this.posZ = \u2603 += \u2603 * (double)\u26032.getFrontOffsetZ();
        \u2603 = this.getWidthPixels();
        \u2603 = this.getHeightPixels();
        \u2603 = this.getWidthPixels();
        if (this.facingDirection.getAxis() == EnumFacing.Axis.Z) {
            \u2603 = 1.0;
        } else {
            \u2603 = 1.0;
        }
        this.setEntityBoundingBox(new AxisAlignedBB(d - (\u2603 /= 32.0), \u2603 - (\u2603 /= 32.0), \u2603 - (\u2603 /= 32.0), d + \u2603, \u2603 + \u2603, \u2603 + \u2603));
    }

    private double func_174858_a(int n) {
        return n % 32 == 0 ? 0.5 : 0.0;
    }

    @Override
    public void onUpdate() {
        this.prevPosX = this.posX;
        this.prevPosY = this.posY;
        this.prevPosZ = this.posZ;
        if (this.tickCounter1++ == 100 && !this.worldObj.isRemote) {
            this.tickCounter1 = 0;
            if (!this.isDead && !this.onValidSurface()) {
                this.setDead();
                this.onBroken(null);
            }
        }
    }

    public boolean onValidSurface() {
        if (!this.worldObj.getCollidingBoundingBoxes(this, this.getEntityBoundingBox()).isEmpty()) {
            return false;
        }
        int n = Math.max(1, this.getWidthPixels() / 16);
        int n2 = Math.max(1, this.getHeightPixels() / 16);
        BlockPos \u26032 = this.hangingPosition.offset(this.facingDirection.getOpposite());
        EnumFacing \u26033 = this.facingDirection.rotateYCCW();
        for (\u2603 = 0; \u2603 < n; ++\u2603) {
            for (\u2603 = 0; \u2603 < n2; ++\u2603) {
                BlockPos blockPos = \u26032.offset(\u26033, \u2603).up(\u2603);
                Block \u26034 = this.worldObj.getBlockState(blockPos).getBlock();
                if (\u26034.getMaterial().isSolid() || BlockRedstoneDiode.isRedstoneRepeaterBlockID(\u26034)) continue;
                return false;
            }
        }
        List<Entity> list = this.worldObj.getEntitiesWithinAABBExcludingEntity(this, this.getEntityBoundingBox());
        for (Entity entity : list) {
            if (!(entity instanceof EntityHanging)) continue;
            return false;
        }
        return true;
    }

    @Override
    public boolean canBeCollidedWith() {
        return true;
    }

    @Override
    public boolean hitByEntity(Entity entity) {
        if (entity instanceof EntityPlayer) {
            return this.attackEntityFrom(DamageSource.causePlayerDamage((EntityPlayer)entity), 0.0f);
        }
        return false;
    }

    @Override
    public EnumFacing getHorizontalFacing() {
        return this.facingDirection;
    }

    @Override
    public boolean attackEntityFrom(DamageSource damageSource, float f) {
        if (this.isEntityInvulnerable(damageSource)) {
            return false;
        }
        if (!this.isDead && !this.worldObj.isRemote) {
            this.setDead();
            this.setBeenAttacked();
            this.onBroken(damageSource.getEntity());
        }
        return true;
    }

    @Override
    public void moveEntity(double d, double d2, double d3) {
        if (!this.worldObj.isRemote && !this.isDead && d * d + d2 * d2 + d3 * d3 > 0.0) {
            this.setDead();
            this.onBroken(null);
        }
    }

    @Override
    public void addVelocity(double d, double d2, double d3) {
        if (!this.worldObj.isRemote && !this.isDead && d * d + d2 * d2 + d3 * d3 > 0.0) {
            this.setDead();
            this.onBroken(null);
        }
    }

    @Override
    public void writeEntityToNBT(NBTTagCompound nBTTagCompound) {
        nBTTagCompound.setByte("Facing", (byte)this.facingDirection.getHorizontalIndex());
        nBTTagCompound.setInteger("TileX", this.getHangingPosition().getX());
        nBTTagCompound.setInteger("TileY", this.getHangingPosition().getY());
        nBTTagCompound.setInteger("TileZ", this.getHangingPosition().getZ());
    }

    @Override
    public void readEntityFromNBT(NBTTagCompound nBTTagCompound2) {
        EnumFacing \u26032;
        this.hangingPosition = new BlockPos(nBTTagCompound2.getInteger("TileX"), nBTTagCompound2.getInteger("TileY"), nBTTagCompound2.getInteger("TileZ"));
        if (nBTTagCompound2.hasKey("Direction", 99)) {
            \u26032 = EnumFacing.getHorizontal(nBTTagCompound2.getByte("Direction"));
            this.hangingPosition = this.hangingPosition.offset(\u26032);
        } else {
            NBTTagCompound nBTTagCompound2;
            \u26032 = nBTTagCompound2.hasKey("Facing", 99) ? EnumFacing.getHorizontal(nBTTagCompound2.getByte("Facing")) : EnumFacing.getHorizontal(nBTTagCompound2.getByte("Dir"));
        }
        this.updateFacingWithBoundingBox(\u26032);
    }

    public abstract int getWidthPixels();

    public abstract int getHeightPixels();

    public abstract void onBroken(Entity var1);

    @Override
    protected boolean shouldSetPosAfterLoading() {
        return false;
    }

    @Override
    public void setPosition(double d, double d2, double d3) {
        this.posX = d;
        this.posY = d2;
        this.posZ = d3;
        BlockPos blockPos = this.hangingPosition;
        this.hangingPosition = new BlockPos(d, d2, d3);
        if (!this.hangingPosition.equals(blockPos)) {
            this.updateBoundingBox();
            this.isAirBorne = true;
        }
    }

    public BlockPos getHangingPosition() {
        return this.hangingPosition;
    }
}

