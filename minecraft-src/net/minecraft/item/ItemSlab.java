/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.item;

import net.minecraft.block.Block;
import net.minecraft.block.BlockSlab;
import net.minecraft.block.properties.IProperty;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemStack;
import net.minecraft.util.BlockPos;
import net.minecraft.util.EnumFacing;
import net.minecraft.world.World;

public class ItemSlab
extends ItemBlock {
    private final BlockSlab singleSlab;
    private final BlockSlab doubleSlab;

    public ItemSlab(Block block, BlockSlab blockSlab, BlockSlab blockSlab2) {
        super(block);
        this.singleSlab = blockSlab;
        this.doubleSlab = blockSlab2;
        this.setMaxDamage(0);
        this.setHasSubtypes(true);
    }

    @Override
    public int getMetadata(int n) {
        return n;
    }

    @Override
    public String getUnlocalizedName(ItemStack itemStack) {
        return this.singleSlab.getUnlocalizedName(itemStack.getMetadata());
    }

    @Override
    public boolean onItemUse(ItemStack itemStack2, EntityPlayer entityPlayer, World world, BlockPos blockPos, EnumFacing enumFacing, float f, float f2, float f3) {
        ItemStack itemStack2;
        if (itemStack2.stackSize == 0) {
            return false;
        }
        if (!entityPlayer.canPlayerEdit(blockPos.offset(enumFacing), enumFacing, itemStack2)) {
            return false;
        }
        Object object = this.singleSlab.getVariant(itemStack2);
        IBlockState \u26032 = world.getBlockState(blockPos);
        if (\u26032.getBlock() == this.singleSlab) {
            IProperty<?> iProperty = this.singleSlab.getVariantProperty();
            Object \u26033 = \u26032.getValue(iProperty);
            BlockSlab.EnumBlockHalf \u26034 = \u26032.getValue(BlockSlab.HALF);
            if ((enumFacing == EnumFacing.UP && \u26034 == BlockSlab.EnumBlockHalf.BOTTOM || enumFacing == EnumFacing.DOWN && \u26034 == BlockSlab.EnumBlockHalf.TOP) && \u26033 == object) {
                IBlockState iBlockState = this.doubleSlab.getDefaultState().withProperty(iProperty, \u26033);
                if (world.checkNoEntityCollision(this.doubleSlab.getCollisionBoundingBox(world, blockPos, iBlockState)) && world.setBlockState(blockPos, iBlockState, 3)) {
                    world.playSoundEffect((float)blockPos.getX() + 0.5f, (float)blockPos.getY() + 0.5f, (float)blockPos.getZ() + 0.5f, this.doubleSlab.stepSound.getPlaceSound(), (this.doubleSlab.stepSound.getVolume() + 1.0f) / 2.0f, this.doubleSlab.stepSound.getFrequency() * 0.8f);
                    --itemStack2.stackSize;
                }
                return true;
            }
        }
        if (this.tryPlace(itemStack2, world, blockPos.offset(enumFacing), object)) {
            return true;
        }
        return super.onItemUse(itemStack2, entityPlayer, world, blockPos, enumFacing, f, f2, f3);
    }

    @Override
    public boolean canPlaceBlockOnSide(World world, BlockPos blockPos, EnumFacing enumFacing, EntityPlayer entityPlayer, ItemStack itemStack) {
        BlockPos blockPos2 = blockPos;
        IProperty<?> \u26032 = this.singleSlab.getVariantProperty();
        Object \u26033 = this.singleSlab.getVariant(itemStack);
        IBlockState \u26034 = world.getBlockState(blockPos);
        if (\u26034.getBlock() == this.singleSlab) {
            boolean bl = \u2603 = \u26034.getValue(BlockSlab.HALF) == BlockSlab.EnumBlockHalf.TOP;
            if ((enumFacing == EnumFacing.UP && !\u2603 || enumFacing == EnumFacing.DOWN && \u2603) && \u26033 == \u26034.getValue(\u26032)) {
                return true;
            }
        }
        if ((\u2603 = world.getBlockState(blockPos = blockPos.offset(enumFacing))).getBlock() == this.singleSlab && \u26033 == \u2603.getValue(\u26032)) {
            return true;
        }
        return super.canPlaceBlockOnSide(world, blockPos2, enumFacing, entityPlayer, itemStack);
    }

    private boolean tryPlace(ItemStack itemStack, World world, BlockPos blockPos, Object object) {
        IBlockState iBlockState = world.getBlockState(blockPos);
        if (iBlockState.getBlock() == this.singleSlab && (\u2603 = iBlockState.getValue(this.singleSlab.getVariantProperty())) == object) {
            \u2603 = this.doubleSlab.getDefaultState().withProperty(this.singleSlab.getVariantProperty(), \u2603);
            if (world.checkNoEntityCollision(this.doubleSlab.getCollisionBoundingBox(world, blockPos, \u2603)) && world.setBlockState(blockPos, \u2603, 3)) {
                world.playSoundEffect((float)blockPos.getX() + 0.5f, (float)blockPos.getY() + 0.5f, (float)blockPos.getZ() + 0.5f, this.doubleSlab.stepSound.getPlaceSound(), (this.doubleSlab.stepSound.getVolume() + 1.0f) / 2.0f, this.doubleSlab.stepSound.getFrequency() * 0.8f);
                --itemStack.stackSize;
            }
            return true;
        }
        return false;
    }
}

