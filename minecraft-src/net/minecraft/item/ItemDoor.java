/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.item;

import net.minecraft.block.Block;
import net.minecraft.block.BlockDoor;
import net.minecraft.block.state.IBlockState;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.BlockPos;
import net.minecraft.util.EnumFacing;
import net.minecraft.world.World;

public class ItemDoor
extends Item {
    private Block block;

    public ItemDoor(Block block) {
        this.block = block;
        this.setCreativeTab(CreativeTabs.tabRedstone);
    }

    @Override
    public boolean onItemUse(ItemStack itemStack, EntityPlayer entityPlayer2, World world, BlockPos blockPos2, EnumFacing enumFacing, float f, float f2, float f3) {
        EntityPlayer entityPlayer2;
        if (enumFacing != EnumFacing.UP) {
            return false;
        }
        IBlockState iBlockState = world.getBlockState(blockPos2);
        Block \u26032 = iBlockState.getBlock();
        if (!\u26032.isReplaceable(world, blockPos2)) {
            BlockPos blockPos2 = blockPos2.offset(enumFacing);
        }
        if (!entityPlayer2.canPlayerEdit(blockPos2, enumFacing, itemStack)) {
            return false;
        }
        if (!this.block.canPlaceBlockAt(world, blockPos2)) {
            return false;
        }
        ItemDoor.placeDoor(world, blockPos2, EnumFacing.fromAngle(entityPlayer2.rotationYaw), this.block);
        --itemStack.stackSize;
        return true;
    }

    public static void placeDoor(World world, BlockPos blockPos, EnumFacing enumFacing, Block block) {
        BlockPos blockPos2 = blockPos.offset(enumFacing.rotateY());
        \u2603 = blockPos.offset(enumFacing.rotateYCCW());
        int \u26032 = (world.getBlockState(\u2603).getBlock().isNormalCube() ? 1 : 0) + (world.getBlockState(\u2603.up()).getBlock().isNormalCube() ? 1 : 0);
        int \u26033 = (world.getBlockState(blockPos2).getBlock().isNormalCube() ? 1 : 0) + (world.getBlockState(blockPos2.up()).getBlock().isNormalCube() ? 1 : 0);
        boolean \u26034 = world.getBlockState(\u2603).getBlock() == block || world.getBlockState(\u2603.up()).getBlock() == block;
        boolean \u26035 = world.getBlockState(blockPos2).getBlock() == block || world.getBlockState(blockPos2.up()).getBlock() == block;
        boolean \u26036 = false;
        if (\u26034 && !\u26035 || \u26033 > \u26032) {
            \u26036 = true;
        }
        \u2603 = blockPos.up();
        IBlockState \u26037 = block.getDefaultState().withProperty(BlockDoor.FACING, enumFacing).withProperty(BlockDoor.HINGE, \u26036 ? BlockDoor.EnumHingePosition.RIGHT : BlockDoor.EnumHingePosition.LEFT);
        world.setBlockState(blockPos, \u26037.withProperty(BlockDoor.HALF, BlockDoor.EnumDoorHalf.LOWER), 2);
        world.setBlockState(\u2603, \u26037.withProperty(BlockDoor.HALF, BlockDoor.EnumDoorHalf.UPPER), 2);
        world.notifyNeighborsOfStateChange(blockPos, block);
        world.notifyNeighborsOfStateChange(\u2603, block);
    }
}

