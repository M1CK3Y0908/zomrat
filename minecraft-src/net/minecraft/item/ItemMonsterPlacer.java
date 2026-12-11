/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.item;

import java.util.List;
import net.minecraft.block.BlockFence;
import net.minecraft.block.BlockLiquid;
import net.minecraft.block.state.IBlockState;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityList;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.stats.StatList;
import net.minecraft.tileentity.MobSpawnerBaseLogic;
import net.minecraft.tileentity.TileEntityMobSpawner;
import net.minecraft.util.BlockPos;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.MathHelper;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.StatCollector;
import net.minecraft.world.World;

public class ItemMonsterPlacer
extends Item {
    public ItemMonsterPlacer() {
        this.setHasSubtypes(true);
        this.setCreativeTab(CreativeTabs.tabMisc);
    }

    @Override
    public String getItemStackDisplayName(ItemStack itemStack) {
        String string = ("" + StatCollector.translateToLocal(this.getUnlocalizedName() + ".name")).trim();
        \u2603 = EntityList.getStringFromID(itemStack.getMetadata());
        if (\u2603 != null) {
            string = string + " " + StatCollector.translateToLocal("entity." + \u2603 + ".name");
        }
        return string;
    }

    @Override
    public int getColorFromItemStack(ItemStack itemStack, int n) {
        EntityList.EntityEggInfo entityEggInfo = EntityList.entityEggs.get(itemStack.getMetadata());
        if (entityEggInfo != null) {
            if (n == 0) {
                return entityEggInfo.primaryColor;
            }
            return entityEggInfo.secondaryColor;
        }
        return 0xFFFFFF;
    }

    @Override
    public boolean onItemUse(ItemStack itemStack, EntityPlayer entityPlayer, World world, BlockPos blockPos2, EnumFacing enumFacing, float f, float f2, float f3) {
        BlockPos blockPos2;
        if (world.isRemote) {
            return true;
        }
        if (!entityPlayer.canPlayerEdit(blockPos2.offset(enumFacing), enumFacing, itemStack)) {
            return false;
        }
        IBlockState iBlockState = world.getBlockState(blockPos2);
        if (iBlockState.getBlock() == Blocks.mob_spawner && (\u2603 = world.getTileEntity(blockPos2)) instanceof TileEntityMobSpawner) {
            MobSpawnerBaseLogic mobSpawnerBaseLogic = ((TileEntityMobSpawner)\u2603).getSpawnerBaseLogic();
            mobSpawnerBaseLogic.setEntityName(EntityList.getStringFromID(itemStack.getMetadata()));
            \u2603.markDirty();
            world.markBlockForUpdate(blockPos2);
            if (!entityPlayer.capabilities.isCreativeMode) {
                --itemStack.stackSize;
            }
            return true;
        }
        blockPos2 = blockPos2.offset(enumFacing);
        double \u26032 = 0.0;
        if (enumFacing == EnumFacing.UP && iBlockState instanceof BlockFence) {
            \u26032 = 0.5;
        }
        if ((\u2603 = ItemMonsterPlacer.spawnCreature(world, itemStack.getMetadata(), (double)blockPos2.getX() + 0.5, (double)blockPos2.getY() + \u26032, (double)blockPos2.getZ() + 0.5)) != null) {
            if (\u2603 instanceof EntityLivingBase && itemStack.hasDisplayName()) {
                \u2603.setCustomNameTag(itemStack.getDisplayName());
            }
            if (!entityPlayer.capabilities.isCreativeMode) {
                --itemStack.stackSize;
            }
        }
        return true;
    }

    @Override
    public ItemStack onItemRightClick(ItemStack itemStack2, World world, EntityPlayer entityPlayer) {
        ItemStack itemStack2;
        if (world.isRemote) {
            return itemStack2;
        }
        MovingObjectPosition movingObjectPosition = this.getMovingObjectPositionFromPlayer(world, entityPlayer, true);
        if (movingObjectPosition == null) {
            return itemStack2;
        }
        if (movingObjectPosition.typeOfHit == MovingObjectPosition.MovingObjectType.BLOCK) {
            BlockPos blockPos = movingObjectPosition.getBlockPos();
            if (!world.isBlockModifiable(entityPlayer, blockPos)) {
                return itemStack2;
            }
            if (!entityPlayer.canPlayerEdit(blockPos, movingObjectPosition.sideHit, itemStack2)) {
                return itemStack2;
            }
            if (world.getBlockState(blockPos).getBlock() instanceof BlockLiquid && (\u2603 = ItemMonsterPlacer.spawnCreature(world, itemStack2.getMetadata(), (double)blockPos.getX() + 0.5, (double)blockPos.getY() + 0.5, (double)blockPos.getZ() + 0.5)) != null) {
                if (\u2603 instanceof EntityLivingBase && itemStack2.hasDisplayName()) {
                    ((EntityLiving)\u2603).setCustomNameTag(itemStack2.getDisplayName());
                }
                if (!entityPlayer.capabilities.isCreativeMode) {
                    --itemStack2.stackSize;
                }
                entityPlayer.triggerAchievement(StatList.objectUseStats[Item.getIdFromItem(this)]);
            }
        }
        return itemStack2;
    }

    public static Entity spawnCreature(World world, int n, double d, double d2, double d3) {
        if (!EntityList.entityEggs.containsKey(n)) {
            return null;
        }
        Entity entity = null;
        for (int i = 0; i < 1; ++i) {
            entity = EntityList.createEntityByID(n, world);
            if (!(entity instanceof EntityLivingBase)) continue;
            EntityLiving \u26032 = (EntityLiving)entity;
            entity.setLocationAndAngles(d, d2, d3, MathHelper.wrapAngleTo180_float(world.rand.nextFloat() * 360.0f), 0.0f);
            \u26032.rotationYawHead = \u26032.rotationYaw;
            \u26032.renderYawOffset = \u26032.rotationYaw;
            \u26032.onInitialSpawn(world.getDifficultyForLocation(new BlockPos(\u26032)), null);
            world.spawnEntityInWorld(entity);
            \u26032.playLivingSound();
        }
        return entity;
    }

    @Override
    public void getSubItems(Item item, CreativeTabs creativeTabs, List<ItemStack> list) {
        for (EntityList.EntityEggInfo entityEggInfo : EntityList.entityEggs.values()) {
            list.add(new ItemStack(item, 1, entityEggInfo.spawnedID));
        }
    }
}

