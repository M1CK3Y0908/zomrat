/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.item;

import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.EntityHanging;
import net.minecraft.entity.item.EntityItemFrame;
import net.minecraft.entity.item.EntityPainting;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.BlockPos;
import net.minecraft.util.EnumFacing;
import net.minecraft.world.World;

public class ItemHangingEntity
extends Item {
    private final Class<? extends EntityHanging> hangingEntityClass;

    public ItemHangingEntity(Class<? extends EntityHanging> clazz) {
        this.hangingEntityClass = clazz;
        this.setCreativeTab(CreativeTabs.tabDecorations);
    }

    @Override
    public boolean onItemUse(ItemStack itemStack, EntityPlayer entityPlayer, World world, BlockPos blockPos, EnumFacing enumFacing, float f, float f2, float f3) {
        if (enumFacing == EnumFacing.DOWN) {
            return false;
        }
        if (enumFacing == EnumFacing.UP) {
            return false;
        }
        BlockPos blockPos2 = blockPos.offset(enumFacing);
        if (!entityPlayer.canPlayerEdit(blockPos2, enumFacing, itemStack)) {
            return false;
        }
        EntityHanging \u26032 = this.createEntity(world, blockPos2, enumFacing);
        if (\u26032 != null && \u26032.onValidSurface()) {
            if (!world.isRemote) {
                world.spawnEntityInWorld(\u26032);
            }
            --itemStack.stackSize;
        }
        return true;
    }

    private EntityHanging createEntity(World world, BlockPos blockPos, EnumFacing enumFacing) {
        if (this.hangingEntityClass == EntityPainting.class) {
            return new EntityPainting(world, blockPos, enumFacing);
        }
        if (this.hangingEntityClass == EntityItemFrame.class) {
            return new EntityItemFrame(world, blockPos, enumFacing);
        }
        return null;
    }
}

