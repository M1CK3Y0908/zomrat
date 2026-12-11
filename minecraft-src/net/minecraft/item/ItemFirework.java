/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.google.common.collect.Lists
 */
package net.minecraft.item;

import com.google.common.collect.Lists;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.entity.item.EntityFireworkRocket;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemFireworkCharge;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.BlockPos;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.StatCollector;
import net.minecraft.world.World;

public class ItemFirework
extends Item {
    @Override
    public boolean onItemUse(ItemStack itemStack, EntityPlayer entityPlayer, World world, BlockPos blockPos, EnumFacing enumFacing, float f, float f2, float f3) {
        if (!world.isRemote) {
            EntityFireworkRocket entityFireworkRocket = new EntityFireworkRocket(world, (float)blockPos.getX() + f, (float)blockPos.getY() + f2, (float)blockPos.getZ() + f3, itemStack);
            world.spawnEntityInWorld(entityFireworkRocket);
            if (!entityPlayer.capabilities.isCreativeMode) {
                --itemStack.stackSize;
            }
            return true;
        }
        return false;
    }

    @Override
    public void addInformation(ItemStack itemStack, EntityPlayer entityPlayer, List<String> list2, boolean bl) {
        if (!itemStack.hasTagCompound()) {
            return;
        }
        NBTTagCompound nBTTagCompound = itemStack.getTagCompound().getCompoundTag("Fireworks");
        if (nBTTagCompound == null) {
            return;
        }
        if (nBTTagCompound.hasKey("Flight", 99)) {
            list2.add(StatCollector.translateToLocal("item.fireworks.flight") + " " + nBTTagCompound.getByte("Flight"));
        }
        if ((\u2603 = nBTTagCompound.getTagList("Explosions", 10)) != null && \u2603.tagCount() > 0) {
            for (int i = 0; i < \u2603.tagCount(); ++i) {
                List<String> list2;
                NBTTagCompound nBTTagCompound2 = \u2603.getCompoundTagAt(i);
                ArrayList \u26032 = Lists.newArrayList();
                ItemFireworkCharge.addExplosionInfo(nBTTagCompound2, \u26032);
                if (\u26032.size() <= 0) continue;
                for (int j = 1; j < \u26032.size(); ++j) {
                    \u26032.set(j, "  " + (String)\u26032.get(j));
                }
                list2.addAll(\u26032);
            }
        }
    }
}

