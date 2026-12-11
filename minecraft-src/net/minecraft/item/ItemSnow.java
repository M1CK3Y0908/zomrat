/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.item;

import net.minecraft.block.Block;
import net.minecraft.block.BlockSnow;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemStack;
import net.minecraft.util.BlockPos;
import net.minecraft.util.EnumFacing;
import net.minecraft.world.World;

public class ItemSnow
extends ItemBlock {
    public ItemSnow(Block block) {
        super(block);
        this.setMaxDamage(0);
        this.setHasSubtypes(true);
    }

    @Override
    public boolean onItemUse(ItemStack itemStack, EntityPlayer entityPlayer, World world, BlockPos blockPos, EnumFacing enumFacing, float f, float f2, float f3) {
        if (itemStack.stackSize == 0) {
            return false;
        }
        if (!entityPlayer.canPlayerEdit(blockPos, enumFacing, itemStack)) {
            return false;
        }
        IBlockState iBlockState = world.getBlockState(blockPos);
        Block \u26032 = iBlockState.getBlock();
        BlockPos \u26033 = blockPos;
        if (!(enumFacing == EnumFacing.UP && \u26032 == this.block || \u26032.isReplaceable(world, blockPos))) {
            \u26033 = blockPos.offset(enumFacing);
            iBlockState = world.getBlockState(\u26033);
            \u26032 = iBlockState.getBlock();
        }
        if (\u26032 == this.block && (\u2603 = iBlockState.getValue(BlockSnow.LAYERS).intValue()) <= 7 && (\u2603 = this.block.getCollisionBoundingBox(world, \u26033, \u2603 = iBlockState.withProperty(BlockSnow.LAYERS, \u2603 + 1))) != null && world.checkNoEntityCollision(\u2603) && world.setBlockState(\u26033, \u2603, 2)) {
            world.playSoundEffect((float)\u26033.getX() + 0.5f, (float)\u26033.getY() + 0.5f, (float)\u26033.getZ() + 0.5f, this.block.stepSound.getPlaceSound(), (this.block.stepSound.getVolume() + 1.0f) / 2.0f, this.block.stepSound.getFrequency() * 0.8f);
            --itemStack.stackSize;
            return true;
        }
        return super.onItemUse(itemStack, entityPlayer, world, \u26033, enumFacing, f, f2, f3);
    }

    @Override
    public int getMetadata(int n) {
        return n;
    }
}

