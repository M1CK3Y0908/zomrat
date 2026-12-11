/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.item;

import net.minecraft.block.Block;
import net.minecraft.block.BlockBed;
import net.minecraft.block.state.IBlockState;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.BlockPos;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

public class ItemBed
extends Item {
    public ItemBed() {
        this.setCreativeTab(CreativeTabs.tabDecorations);
    }

    @Override
    public boolean onItemUse(ItemStack itemStack, EntityPlayer entityPlayer2, World world, BlockPos blockPos2, EnumFacing enumFacing, float f, float f2, float f3) {
        EntityPlayer entityPlayer2;
        if (world.isRemote) {
            return true;
        }
        if (enumFacing != EnumFacing.UP) {
            return false;
        }
        IBlockState iBlockState = world.getBlockState(blockPos2);
        Block \u26032 = iBlockState.getBlock();
        boolean \u26033 = \u26032.isReplaceable(world, blockPos2);
        if (!\u26033) {
            BlockPos blockPos2 = blockPos2.up();
        }
        int \u26034 = MathHelper.floor_double((double)(entityPlayer2.rotationYaw * 4.0f / 360.0f) + 0.5) & 3;
        EnumFacing \u26035 = EnumFacing.getHorizontal(\u26034);
        BlockPos \u26036 = blockPos2.offset(\u26035);
        if (!entityPlayer2.canPlayerEdit(blockPos2, enumFacing, itemStack) || !entityPlayer2.canPlayerEdit(\u26036, enumFacing, itemStack)) {
            return false;
        }
        boolean \u26037 = world.getBlockState(\u26036).getBlock().isReplaceable(world, \u26036);
        boolean \u26038 = \u26033 || world.isAirBlock(blockPos2);
        boolean bl = \u2603 = \u26037 || world.isAirBlock(\u26036);
        if (\u26038 && \u2603 && World.doesBlockHaveSolidTopSurface(world, blockPos2.down()) && World.doesBlockHaveSolidTopSurface(world, \u26036.down())) {
            IBlockState iBlockState2 = Blocks.bed.getDefaultState().withProperty(BlockBed.OCCUPIED, false).withProperty(BlockBed.FACING, \u26035).withProperty(BlockBed.PART, BlockBed.EnumPartType.FOOT);
            if (world.setBlockState(blockPos2, iBlockState2, 3)) {
                \u2603 = iBlockState2.withProperty(BlockBed.PART, BlockBed.EnumPartType.HEAD);
                world.setBlockState(\u26036, \u2603, 3);
            }
            --itemStack.stackSize;
            return true;
        }
        return false;
    }
}

