/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.google.common.collect.Lists
 */
package net.minecraft.item.crafting;

import com.google.common.collect.Lists;
import java.util.ArrayList;
import net.minecraft.inventory.InventoryCrafting;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.IRecipe;
import net.minecraft.world.World;

public class RecipeRepairItem
implements IRecipe {
    @Override
    public boolean matches(InventoryCrafting inventoryCrafting, World world) {
        ArrayList arrayList = Lists.newArrayList();
        for (int i = 0; i < inventoryCrafting.getSizeInventory(); ++i) {
            ItemStack itemStack = inventoryCrafting.getStackInSlot(i);
            if (itemStack == null) continue;
            arrayList.add(itemStack);
            if (arrayList.size() <= 1) continue;
            \u2603 = (ItemStack)arrayList.get(0);
            if (itemStack.getItem() == \u2603.getItem() && \u2603.stackSize == 1 && itemStack.stackSize == 1 && \u2603.getItem().isDamageable()) continue;
            return false;
        }
        return arrayList.size() == 2;
    }

    @Override
    public ItemStack getCraftingResult(InventoryCrafting inventoryCrafting) {
        Object \u26032;
        ArrayList arrayList = Lists.newArrayList();
        for (int i = 0; i < inventoryCrafting.getSizeInventory(); ++i) {
            ItemStack itemStack = inventoryCrafting.getStackInSlot(i);
            if (itemStack == null) continue;
            arrayList.add(itemStack);
            if (arrayList.size() <= 1) continue;
            \u26032 = (ItemStack)arrayList.get(0);
            if (itemStack.getItem() == ((ItemStack)\u26032).getItem() && ((ItemStack)\u26032).stackSize == 1 && itemStack.stackSize == 1 && ((ItemStack)\u26032).getItem().isDamageable()) continue;
            return null;
        }
        if (arrayList.size() == 2) {
            \u2603 = (ItemStack)arrayList.get(0);
            itemStack = (ItemStack)arrayList.get(1);
            if (\u2603.getItem() == itemStack.getItem() && \u2603.stackSize == 1 && itemStack.stackSize == 1 && \u2603.getItem().isDamageable()) {
                \u26032 = \u2603.getItem();
                int \u26033 = ((Item)\u26032).getMaxDamage() - \u2603.getItemDamage();
                int \u26034 = ((Item)\u26032).getMaxDamage() - itemStack.getItemDamage();
                int \u26035 = \u26033 + \u26034 + ((Item)\u26032).getMaxDamage() * 5 / 100;
                int \u26036 = ((Item)\u26032).getMaxDamage() - \u26035;
                if (\u26036 < 0) {
                    \u26036 = 0;
                }
                return new ItemStack(\u2603.getItem(), 1, \u26036);
            }
        }
        return null;
    }

    @Override
    public int getRecipeSize() {
        return 4;
    }

    @Override
    public ItemStack getRecipeOutput() {
        return null;
    }

    @Override
    public ItemStack[] getRemainingItems(InventoryCrafting inventoryCrafting) {
        ItemStack[] itemStackArray = new ItemStack[inventoryCrafting.getSizeInventory()];
        for (int i = 0; i < itemStackArray.length; ++i) {
            ItemStack itemStack = inventoryCrafting.getStackInSlot(i);
            if (itemStack == null || !itemStack.getItem().hasContainerItem()) continue;
            itemStackArray[i] = new ItemStack(itemStack.getItem().getContainerItem());
        }
        return itemStackArray;
    }
}

