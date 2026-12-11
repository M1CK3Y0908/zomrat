/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.item;

import java.util.List;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.Entity;
import net.minecraft.entity.item.EntityBoat;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.stats.StatList;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.BlockPos;
import net.minecraft.util.MathHelper;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;

public class ItemBoat
extends Item {
    public ItemBoat() {
        this.maxStackSize = 1;
        this.setCreativeTab(CreativeTabs.tabTransport);
    }

    @Override
    public ItemStack onItemRightClick(ItemStack itemStack, World world, EntityPlayer entityPlayer) {
        Entity \u260313;
        float f = 1.0f;
        \u2603 = entityPlayer.prevRotationPitch + (entityPlayer.rotationPitch - entityPlayer.prevRotationPitch) * f;
        \u2603 = entityPlayer.prevRotationYaw + (entityPlayer.rotationYaw - entityPlayer.prevRotationYaw) * f;
        double \u26032 = entityPlayer.prevPosX + (entityPlayer.posX - entityPlayer.prevPosX) * (double)f;
        double \u26033 = entityPlayer.prevPosY + (entityPlayer.posY - entityPlayer.prevPosY) * (double)f + (double)entityPlayer.getEyeHeight();
        double \u26034 = entityPlayer.prevPosZ + (entityPlayer.posZ - entityPlayer.prevPosZ) * (double)f;
        Vec3 \u26035 = new Vec3(\u26032, \u26033, \u26034);
        \u2603 = MathHelper.cos(-\u2603 * ((float)Math.PI / 180) - (float)Math.PI);
        \u2603 = MathHelper.sin(-\u2603 * ((float)Math.PI / 180) - (float)Math.PI);
        \u2603 = \u2603 * (\u2603 = -MathHelper.cos(-\u2603 * ((float)Math.PI / 180)));
        Vec3 \u26036 = \u26035.addVector((double)\u2603 * (\u2603 = 5.0), (double)(\u2603 = (\u2603 = MathHelper.sin(-\u2603 * ((float)Math.PI / 180)))) * \u2603, (double)(\u2603 = \u2603 * \u2603) * \u2603);
        MovingObjectPosition \u26037 = world.rayTraceBlocks(\u26035, \u26036, true);
        if (\u26037 == null) {
            return itemStack;
        }
        Vec3 \u26038 = entityPlayer.getLook(f);
        boolean \u26039 = false;
        \u2603 = 1.0f;
        List<Entity> \u260310 = world.getEntitiesWithinAABBExcludingEntity(entityPlayer, entityPlayer.getEntityBoundingBox().addCoord(\u26038.xCoord * \u2603, \u26038.yCoord * \u2603, \u26038.zCoord * \u2603).expand(\u2603, \u2603, \u2603));
        for (int i = 0; i < \u260310.size(); ++i) {
            \u260313 = \u260310.get(i);
            if (!\u260313.canBeCollidedWith()) continue;
            float \u260311 = \u260313.getCollisionBorderSize();
            AxisAlignedBB \u260312 = \u260313.getEntityBoundingBox().expand(\u260311, \u260311, \u260311);
            if (!\u260312.isVecInside(\u26035)) continue;
            \u26039 = true;
        }
        if (\u26039) {
            return itemStack;
        }
        if (\u26037.typeOfHit == MovingObjectPosition.MovingObjectType.BLOCK) {
            BlockPos blockPos = \u26037.getBlockPos();
            if (world.getBlockState(blockPos).getBlock() == Blocks.snow_layer) {
                blockPos = blockPos.down();
            }
            \u260313 = new EntityBoat(world, (float)blockPos.getX() + 0.5f, (float)blockPos.getY() + 1.0f, (float)blockPos.getZ() + 0.5f);
            ((EntityBoat)\u260313).rotationYaw = ((MathHelper.floor_double((double)(entityPlayer.rotationYaw * 4.0f / 360.0f) + 0.5) & 3) - 1) * 90;
            if (!world.getCollidingBoundingBoxes(\u260313, \u260313.getEntityBoundingBox().expand(-0.1, -0.1, -0.1)).isEmpty()) {
                return itemStack;
            }
            if (!world.isRemote) {
                world.spawnEntityInWorld(\u260313);
            }
            if (!entityPlayer.capabilities.isCreativeMode) {
                --itemStack.stackSize;
            }
            entityPlayer.triggerAchievement(StatList.objectUseStats[Item.getIdFromItem(this)]);
        }
        return itemStack;
    }
}

