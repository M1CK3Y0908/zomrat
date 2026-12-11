/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.item;

import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;

public class ItemNameTag
extends Item {
    public ItemNameTag() {
        this.setCreativeTab(CreativeTabs.tabTools);
    }

    @Override
    public boolean itemInteractionForEntity(ItemStack itemStack2, EntityPlayer entityPlayer, EntityLivingBase entityLivingBase) {
        ItemStack itemStack2;
        if (!itemStack2.hasDisplayName()) {
            return false;
        }
        if (entityLivingBase instanceof EntityLiving) {
            EntityLiving entityLiving = (EntityLiving)entityLivingBase;
            entityLiving.setCustomNameTag(itemStack2.getDisplayName());
            entityLiving.enablePersistence();
            --itemStack2.stackSize;
            return true;
        }
        return super.itemInteractionForEntity(itemStack2, entityPlayer, entityLivingBase);
    }
}

