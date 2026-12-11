/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.entity;

import java.util.List;
import net.minecraft.block.BlockFence;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityHanging;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.BlockPos;
import net.minecraft.util.EnumFacing;
import net.minecraft.world.World;

public class EntityLeashKnot
extends EntityHanging {
    public EntityLeashKnot(World world) {
        super(world);
    }

    public EntityLeashKnot(World world, BlockPos blockPos) {
        super(world, blockPos);
        this.setPosition((double)blockPos.getX() + 0.5, (double)blockPos.getY() + 0.5, (double)blockPos.getZ() + 0.5);
        float f = 0.125f;
        \u2603 = 0.1875f;
        \u2603 = 0.25f;
        this.setEntityBoundingBox(new AxisAlignedBB(this.posX - 0.1875, this.posY - 0.25 + 0.125, this.posZ - 0.1875, this.posX + 0.1875, this.posY + 0.25 + 0.125, this.posZ + 0.1875));
    }

    @Override
    protected void entityInit() {
        super.entityInit();
    }

    @Override
    public void updateFacingWithBoundingBox(EnumFacing enumFacing) {
    }

    @Override
    public int getWidthPixels() {
        return 9;
    }

    @Override
    public int getHeightPixels() {
        return 9;
    }

    @Override
    public float getEyeHeight() {
        return -0.0625f;
    }

    @Override
    public boolean isInRangeToRenderDist(double d) {
        return d < 1024.0;
    }

    @Override
    public void onBroken(Entity entity) {
    }

    @Override
    public boolean writeToNBTOptional(NBTTagCompound nBTTagCompound) {
        return false;
    }

    @Override
    public void writeEntityToNBT(NBTTagCompound nBTTagCompound) {
    }

    @Override
    public void readEntityFromNBT(NBTTagCompound nBTTagCompound) {
    }

    @Override
    public boolean interactFirst(EntityPlayer entityPlayer2) {
        List<EntityLiving> \u26033;
        double d;
        ItemStack itemStack = entityPlayer2.getHeldItem();
        boolean \u26032 = false;
        if (itemStack != null && itemStack.getItem() == Items.lead && !this.worldObj.isRemote) {
            d = 7.0;
            \u26033 = this.worldObj.getEntitiesWithinAABB(EntityLiving.class, new AxisAlignedBB(this.posX - d, this.posY - d, this.posZ - d, this.posX + d, this.posY + d, this.posZ + d));
            for (EntityLiving entityLiving : \u26033) {
                if (!entityLiving.getLeashed() || entityLiving.getLeashedToEntity() != entityPlayer2) continue;
                entityLiving.setLeashedToEntity(this, true);
                \u26032 = true;
            }
        }
        if (!this.worldObj.isRemote && !\u26032) {
            EntityPlayer entityPlayer2;
            this.setDead();
            if (entityPlayer2.capabilities.isCreativeMode) {
                d = 7.0;
                \u26033 = this.worldObj.getEntitiesWithinAABB(EntityLiving.class, new AxisAlignedBB(this.posX - d, this.posY - d, this.posZ - d, this.posX + d, this.posY + d, this.posZ + d));
                for (EntityLiving entityLiving : \u26033) {
                    if (!entityLiving.getLeashed() || entityLiving.getLeashedToEntity() != this) continue;
                    entityLiving.clearLeashed(true, false);
                }
            }
        }
        return true;
    }

    @Override
    public boolean onValidSurface() {
        return this.worldObj.getBlockState(this.hangingPosition).getBlock() instanceof BlockFence;
    }

    public static EntityLeashKnot createKnot(World world, BlockPos blockPos) {
        EntityLeashKnot entityLeashKnot = new EntityLeashKnot(world, blockPos);
        entityLeashKnot.forceSpawn = true;
        world.spawnEntityInWorld(entityLeashKnot);
        return entityLeashKnot;
    }

    public static EntityLeashKnot getKnotForPosition(World world, BlockPos blockPos) {
        int n = blockPos.getX();
        \u2603 = blockPos.getY();
        \u2603 = blockPos.getZ();
        List<EntityLeashKnot> \u26032 = world.getEntitiesWithinAABB(EntityLeashKnot.class, new AxisAlignedBB((double)n - 1.0, (double)\u2603 - 1.0, (double)\u2603 - 1.0, (double)n + 1.0, (double)\u2603 + 1.0, (double)\u2603 + 1.0));
        for (EntityLeashKnot entityLeashKnot : \u26032) {
            if (!entityLeashKnot.getHangingPosition().equals(blockPos)) continue;
            return entityLeashKnot;
        }
        return null;
    }
}

