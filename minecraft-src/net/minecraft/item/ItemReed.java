/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.item;

import net.minecraft.block.Block;
import net.minecraft.block.BlockSnow;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.item.Item;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemStack;
import net.minecraft.util.BlockPos;
import net.minecraft.util.EnumFacing;
import net.minecraft.world.World;

public class ItemReed
extends Item {
    private Block block;

    public ItemReed(Block block) {
        this.block = block;
    }

    @Override
    public boolean onItemUse(ItemStack itemStack, EntityPlayer entityPlayer2, World world2, BlockPos blockPos2, EnumFacing enumFacing2, float f, float f2, float f3) {
        EntityPlayer entityPlayer2;
        World world2;
        IBlockState iBlockState = world2.getBlockState(blockPos2);
        Block \u26032 = iBlockState.getBlock();
        if (\u26032 == Blocks.snow_layer && iBlockState.getValue(BlockSnow.LAYERS) < 1) {
            EnumFacing enumFacing2 = EnumFacing.UP;
        } else if (!\u26032.isReplaceable(world2, blockPos2)) {
            BlockPos blockPos2 = blockPos2.offset(enumFacing2);
        }
        if (!entityPlayer2.canPlayerEdit(blockPos2, enumFacing2, itemStack)) {
            return false;
        }
        if (itemStack.stackSize == 0) {
            return false;
        }
        if (world2.canBlockBePlaced(this.block, blockPos2, false, enumFacing2, null, itemStack) && world2.setBlockState(blockPos2, iBlockState2 = this.block.onBlockPlaced(world2, blockPos2, enumFacing2, f, f2, f3, 0, entityPlayer2), 3)) {
            IBlockState iBlockState2 = world2.getBlockState(blockPos2);
            if (iBlockState2.getBlock() == this.block) {
                ItemBlock.setTileEntityNBT(world2, entityPlayer2, blockPos2, itemStack);
                iBlockState2.getBlock().onBlockPlacedBy(world2, blockPos2, iBlockState2, entityPlayer2, itemStack);
            }
            world2.playSoundEffect((float)blockPos2.getX() + 0.5f, (float)blockPos2.getY() + 0.5f, (float)blockPos2.getZ() + 0.5f, this.block.stepSound.getPlaceSound(), (this.block.stepSound.getVolume() + 1.0f) / 2.0f, this.block.stepSound.getFrequency() * 0.8f);
            --itemStack.stackSize;
            return true;
        }
        return false;
    }
}

