/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.item;

import net.minecraft.block.Block;
import net.minecraft.block.BlockLiquid;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.stats.StatList;
import net.minecraft.util.BlockPos;
import net.minecraft.util.EnumParticleTypes;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.world.World;

public class ItemBucket
extends Item {
    private Block isFull;

    public ItemBucket(Block block) {
        this.maxStackSize = 1;
        this.isFull = block;
        this.setCreativeTab(CreativeTabs.tabMisc);
    }

    @Override
    public ItemStack onItemRightClick(ItemStack itemStack, World world, EntityPlayer entityPlayer) {
        boolean bl = this.isFull == Blocks.air;
        MovingObjectPosition \u26032 = this.getMovingObjectPositionFromPlayer(world, entityPlayer, bl);
        if (\u26032 == null) {
            return itemStack;
        }
        if (\u26032.typeOfHit == MovingObjectPosition.MovingObjectType.BLOCK) {
            BlockPos blockPos = \u26032.getBlockPos();
            if (!world.isBlockModifiable(entityPlayer, blockPos)) {
                return itemStack;
            }
            if (bl) {
                if (!entityPlayer.canPlayerEdit(blockPos.offset(\u26032.sideHit), \u26032.sideHit, itemStack)) {
                    return itemStack;
                }
                IBlockState iBlockState = world.getBlockState(blockPos);
                Material \u26033 = iBlockState.getBlock().getMaterial();
                if (\u26033 == Material.water && iBlockState.getValue(BlockLiquid.LEVEL) == 0) {
                    world.setBlockToAir(blockPos);
                    entityPlayer.triggerAchievement(StatList.objectUseStats[Item.getIdFromItem(this)]);
                    return this.fillBucket(itemStack, entityPlayer, Items.water_bucket);
                }
                if (\u26033 == Material.lava && iBlockState.getValue(BlockLiquid.LEVEL) == 0) {
                    world.setBlockToAir(blockPos);
                    entityPlayer.triggerAchievement(StatList.objectUseStats[Item.getIdFromItem(this)]);
                    return this.fillBucket(itemStack, entityPlayer, Items.lava_bucket);
                }
            } else {
                if (this.isFull == Blocks.air) {
                    return new ItemStack(Items.bucket);
                }
                BlockPos \u26034 = blockPos.offset(\u26032.sideHit);
                if (!entityPlayer.canPlayerEdit(\u26034, \u26032.sideHit, itemStack)) {
                    return itemStack;
                }
                if (this.tryPlaceContainedLiquid(world, \u26034) && !entityPlayer.capabilities.isCreativeMode) {
                    entityPlayer.triggerAchievement(StatList.objectUseStats[Item.getIdFromItem(this)]);
                    return new ItemStack(Items.bucket);
                }
            }
        }
        return itemStack;
    }

    private ItemStack fillBucket(ItemStack itemStack, EntityPlayer entityPlayer, Item item) {
        if (entityPlayer.capabilities.isCreativeMode) {
            return itemStack;
        }
        if (--itemStack.stackSize <= 0) {
            return new ItemStack(item);
        }
        if (!entityPlayer.inventory.addItemStackToInventory(new ItemStack(item))) {
            entityPlayer.dropPlayerItemWithRandomChoice(new ItemStack(item, 1, 0), false);
        }
        return itemStack;
    }

    public boolean tryPlaceContainedLiquid(World world2, BlockPos blockPos) {
        if (this.isFull == Blocks.air) {
            return false;
        }
        Material material = world2.getBlockState(blockPos).getBlock().getMaterial();
        boolean bl = \u2603 = !material.isSolid();
        if (world2.isAirBlock(blockPos) || \u2603) {
            if (world2.provider.doesWaterVaporize() && this.isFull == Blocks.flowing_water) {
                int n = blockPos.getX();
                \u2603 = blockPos.getY();
                \u2603 = blockPos.getZ();
                world2.playSoundEffect((float)n + 0.5f, (float)\u2603 + 0.5f, (float)\u2603 + 0.5f, "random.fizz", 0.5f, 2.6f + (world2.rand.nextFloat() - world2.rand.nextFloat()) * 0.8f);
                for (\u2603 = 0; \u2603 < 8; ++\u2603) {
                    world2.spawnParticle(EnumParticleTypes.SMOKE_LARGE, (double)n + Math.random(), (double)\u2603 + Math.random(), (double)\u2603 + Math.random(), 0.0, 0.0, 0.0, new int[0]);
                }
            } else {
                World world2;
                if (!world2.isRemote && \u2603 && !material.isLiquid()) {
                    world2.destroyBlock(blockPos, true);
                }
                world2.setBlockState(blockPos, this.isFull.getDefaultState(), 3);
            }
            return true;
        }
        return false;
    }
}

