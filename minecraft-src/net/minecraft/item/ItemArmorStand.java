/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.item;

import java.util.List;
import java.util.Random;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.Entity;
import net.minecraft.entity.item.EntityArmorStand;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.BlockPos;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.MathHelper;
import net.minecraft.util.Rotations;
import net.minecraft.world.World;

public class ItemArmorStand
extends Item {
    public ItemArmorStand() {
        this.setCreativeTab(CreativeTabs.tabDecorations);
    }

    @Override
    public boolean onItemUse(ItemStack itemStack2, EntityPlayer entityPlayer, World world2, BlockPos blockPos, EnumFacing enumFacing, float f, float f2, float f3) {
        ItemStack itemStack2;
        if (enumFacing == EnumFacing.DOWN) {
            return false;
        }
        boolean bl = world2.getBlockState(blockPos).getBlock().isReplaceable(world2, blockPos);
        BlockPos blockPos2 = \u2603 = bl ? blockPos : blockPos.offset(enumFacing);
        if (!entityPlayer.canPlayerEdit(\u2603, enumFacing, itemStack2)) {
            return false;
        }
        BlockPos \u26032 = \u2603.up();
        \u2603 = !world2.isAirBlock(\u2603) && !world2.getBlockState(\u2603).getBlock().isReplaceable(world2, \u2603);
        if (\u2603 |= !world2.isAirBlock(\u26032) && !world2.getBlockState(\u26032).getBlock().isReplaceable(world2, \u26032)) {
            return false;
        }
        double \u26033 = \u2603.getX();
        List<Entity> \u26034 = world2.getEntitiesWithinAABBExcludingEntity(null, AxisAlignedBB.fromBounds(\u26033, \u2603 = (double)\u2603.getY(), \u2603 = (double)\u2603.getZ(), \u26033 + 1.0, \u2603 + 2.0, \u2603 + 1.0));
        if (\u26034.size() > 0) {
            return false;
        }
        if (!world2.isRemote) {
            World world2;
            world2.setBlockToAir(\u2603);
            world2.setBlockToAir(\u26032);
            EntityArmorStand entityArmorStand = new EntityArmorStand(world2, \u26033 + 0.5, \u2603, \u2603 + 0.5);
            float \u26035 = (float)MathHelper.floor_float((MathHelper.wrapAngleTo180_float(entityPlayer.rotationYaw - 180.0f) + 22.5f) / 45.0f) * 45.0f;
            entityArmorStand.setLocationAndAngles(\u26033 + 0.5, \u2603, \u2603 + 0.5, \u26035, 0.0f);
            this.applyRandomRotations(entityArmorStand, world2.rand);
            NBTTagCompound \u26036 = itemStack2.getTagCompound();
            if (\u26036 != null && \u26036.hasKey("EntityTag", 10)) {
                NBTTagCompound nBTTagCompound = new NBTTagCompound();
                entityArmorStand.writeToNBTOptional(nBTTagCompound);
                nBTTagCompound.merge(\u26036.getCompoundTag("EntityTag"));
                entityArmorStand.readFromNBT(nBTTagCompound);
            }
            world2.spawnEntityInWorld(entityArmorStand);
        }
        --itemStack2.stackSize;
        return true;
    }

    private void applyRandomRotations(EntityArmorStand entityArmorStand, Random random) {
        Rotations rotations = entityArmorStand.getHeadRotation();
        float \u26032 = random.nextFloat() * 5.0f;
        float \u26033 = random.nextFloat() * 20.0f - 10.0f;
        \u2603 = new Rotations(rotations.getX() + \u26032, rotations.getY() + \u26033, rotations.getZ());
        entityArmorStand.setHeadRotation(\u2603);
        rotations = entityArmorStand.getBodyRotation();
        \u26032 = random.nextFloat() * 10.0f - 5.0f;
        \u2603 = new Rotations(rotations.getX(), rotations.getY() + \u26032, rotations.getZ());
        entityArmorStand.setBodyRotation(\u2603);
    }
}

