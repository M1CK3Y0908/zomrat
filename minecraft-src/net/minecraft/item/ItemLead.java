/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.item;

import java.util.List;
import net.minecraft.block.Block;
import net.minecraft.block.BlockFence;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.EntityLeashKnot;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.BlockPos;
import net.minecraft.util.EnumFacing;
import net.minecraft.world.World;

public class ItemLead
extends Item {
    public ItemLead() {
        this.setCreativeTab(CreativeTabs.tabTools);
    }

    @Override
    public boolean onItemUse(ItemStack itemStack, EntityPlayer entityPlayer, World world, BlockPos blockPos, EnumFacing enumFacing, float f, float f2, float f3) {
        Block block = world.getBlockState(blockPos).getBlock();
        if (block instanceof BlockFence) {
            if (world.isRemote) {
                return true;
            }
            ItemLead.attachToFence(entityPlayer, world, blockPos);
            return true;
        }
        return false;
    }

    public static boolean attachToFence(EntityPlayer entityPlayer, World world, BlockPos blockPos) {
        EntityLeashKnot entityLeashKnot = EntityLeashKnot.getKnotForPosition(world, blockPos);
        boolean \u26032 = false;
        double \u26033 = 7.0;
        int \u26034 = blockPos.getX();
        int \u26035 = blockPos.getY();
        int \u26036 = blockPos.getZ();
        List<EntityLiving> \u26037 = world.getEntitiesWithinAABB(EntityLiving.class, new AxisAlignedBB((double)\u26034 - \u26033, (double)\u26035 - \u26033, (double)\u26036 - \u26033, (double)\u26034 + \u26033, (double)\u26035 + \u26033, (double)\u26036 + \u26033));
        for (EntityLiving entityLiving2 : \u26037) {
            EntityLiving entityLiving2;
            if (!entityLiving2.getLeashed() || entityLiving2.getLeashedToEntity() != entityPlayer) continue;
            if (entityLeashKnot == null) {
                entityLeashKnot = EntityLeashKnot.createKnot(world, blockPos);
            }
            entityLiving2.setLeashedToEntity(entityLeashKnot, true);
            \u26032 = true;
        }
        return \u26032;
    }
}

