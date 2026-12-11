/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.item;

import net.minecraft.block.Block;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.BlockPos;
import net.minecraft.util.EnumFacing;
import net.minecraft.world.World;

public class ItemRedstone
extends Item {
    public ItemRedstone() {
        this.setCreativeTab(CreativeTabs.tabRedstone);
    }

    @Override
    public boolean onItemUse(ItemStack itemStack, EntityPlayer entityPlayer, World world, BlockPos blockPos, EnumFacing enumFacing, float f, float f2, float f3) {
        boolean bl = world.getBlockState(blockPos).getBlock().isReplaceable(world, blockPos);
        BlockPos blockPos2 = \u2603 = bl ? blockPos : blockPos.offset(enumFacing);
        if (!entityPlayer.canPlayerEdit(\u2603, enumFacing, itemStack)) {
            return false;
        }
        Block \u26032 = world.getBlockState(\u2603).getBlock();
        if (!world.canBlockBePlaced(\u26032, \u2603, false, enumFacing, null, itemStack)) {
            return false;
        }
        if (Blocks.redstone_wire.canPlaceBlockAt(world, \u2603)) {
            --itemStack.stackSize;
            world.setBlockState(\u2603, Blocks.redstone_wire.getDefaultState());
            return true;
        }
        return false;
    }
}

