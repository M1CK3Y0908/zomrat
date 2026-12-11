/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.item;

import net.minecraft.block.BlockEndPortalFrame;
import net.minecraft.block.state.IBlockState;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.item.EntityEnderEye;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.stats.StatList;
import net.minecraft.util.BlockPos;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumParticleTypes;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.world.World;

public class ItemEnderEye
extends Item {
    public ItemEnderEye() {
        this.setCreativeTab(CreativeTabs.tabMisc);
    }

    @Override
    public boolean onItemUse(ItemStack itemStack, EntityPlayer entityPlayer, World world, BlockPos blockPos3, EnumFacing enumFacing, float f, float f2, float f3) {
        IBlockState iBlockState = world.getBlockState(blockPos3);
        if (entityPlayer.canPlayerEdit(blockPos3.offset(enumFacing), enumFacing, itemStack) && iBlockState.getBlock() == Blocks.end_portal_frame && !iBlockState.getValue(BlockEndPortalFrame.EYE).booleanValue()) {
            Object \u26038;
            if (world.isRemote) {
                return true;
            }
            world.setBlockState(blockPos3, iBlockState.withProperty(BlockEndPortalFrame.EYE, true), 2);
            world.updateComparatorOutputLevel(blockPos3, Blocks.end_portal_frame);
            --itemStack.stackSize;
            for (int i = 0; i < 16; ++i) {
                double d = (float)blockPos3.getX() + (5.0f + itemRand.nextFloat() * 6.0f) / 16.0f;
                \u2603 = (float)blockPos3.getY() + 0.8125f;
                \u2603 = (float)blockPos3.getZ() + (5.0f + itemRand.nextFloat() * 6.0f) / 16.0f;
                \u2603 = 0.0;
                \u2603 = 0.0;
                \u2603 = 0.0;
                world.spawnParticle(EnumParticleTypes.SMOKE_NORMAL, d, \u2603, \u2603, \u2603, \u2603, \u2603, new int[0]);
            }
            EnumFacing \u26032 = iBlockState.getValue(BlockEndPortalFrame.FACING);
            int \u26033 = 0;
            int \u26034 = 0;
            boolean \u26035 = false;
            boolean \u26036 = true;
            EnumFacing \u26037 = \u26032.rotateY();
            for (int i = -2; i <= 2; ++i) {
                BlockPos blockPos2 = blockPos3.offset(\u26037, i);
                \u26038 = world.getBlockState(blockPos2);
                if (\u26038.getBlock() != Blocks.end_portal_frame) continue;
                if (!\u26038.getValue(BlockEndPortalFrame.EYE).booleanValue()) {
                    \u26036 = false;
                    break;
                }
                \u26034 = i;
                if (\u26035) continue;
                \u26033 = i;
                \u26035 = true;
            }
            if (\u26036 && \u26034 == \u26033 + 2) {
                int \u26039;
                \u2603 = blockPos3.offset(\u26032, 4);
                for (\u26039 = \u26033; \u26039 <= \u26034; ++\u26039) {
                    \u26038 = \u2603.offset(\u26037, \u26039);
                    IBlockState iBlockState2 = world.getBlockState((BlockPos)\u26038);
                    if (iBlockState2.getBlock() == Blocks.end_portal_frame && iBlockState2.getValue(BlockEndPortalFrame.EYE).booleanValue()) continue;
                    \u26036 = false;
                    break;
                }
                block3: for (\u26039 = \u26033 - 1; \u26039 <= \u26034 + 1; \u26039 += 4) {
                    BlockPos blockPos3;
                    \u2603 = blockPos3.offset(\u26037, \u26039);
                    for (int i = 1; i <= 3; ++i) {
                        BlockPos blockPos4 = \u2603.offset(\u26032, i);
                        IBlockState \u260310 = world.getBlockState(blockPos4);
                        if (\u260310.getBlock() == Blocks.end_portal_frame && \u260310.getValue(BlockEndPortalFrame.EYE).booleanValue()) continue;
                        \u26036 = false;
                        continue block3;
                    }
                }
                if (\u26036) {
                    for (\u26039 = \u26033; \u26039 <= \u26034; ++\u26039) {
                        \u2603 = blockPos3.offset(\u26037, \u26039);
                        for (int \u260311 = 1; \u260311 <= 3; ++\u260311) {
                            \u2603 = \u2603.offset(\u26032, \u260311);
                            world.setBlockState(\u2603, Blocks.end_portal.getDefaultState(), 2);
                        }
                    }
                }
            }
            return true;
        }
        return false;
    }

    @Override
    public ItemStack onItemRightClick(ItemStack itemStack2, World world, EntityPlayer entityPlayer) {
        ItemStack itemStack2;
        MovingObjectPosition movingObjectPosition = this.getMovingObjectPositionFromPlayer(world, entityPlayer, false);
        if (movingObjectPosition != null && movingObjectPosition.typeOfHit == MovingObjectPosition.MovingObjectType.BLOCK && world.getBlockState(movingObjectPosition.getBlockPos()).getBlock() == Blocks.end_portal_frame) {
            return itemStack2;
        }
        if (!world.isRemote && (\u2603 = world.getStrongholdPos("Stronghold", new BlockPos(entityPlayer))) != null) {
            EntityEnderEye entityEnderEye = new EntityEnderEye(world, entityPlayer.posX, entityPlayer.posY, entityPlayer.posZ);
            entityEnderEye.moveTowards(\u2603);
            world.spawnEntityInWorld(entityEnderEye);
            world.playSoundAtEntity(entityPlayer, "random.bow", 0.5f, 0.4f / (itemRand.nextFloat() * 0.4f + 0.8f));
            world.playAuxSFXAtEntity(null, 1002, new BlockPos(entityPlayer), 0);
            if (!entityPlayer.capabilities.isCreativeMode) {
                --itemStack2.stackSize;
            }
            entityPlayer.triggerAchievement(StatList.objectUseStats[Item.getIdFromItem(this)]);
        }
        return itemStack2;
    }
}

