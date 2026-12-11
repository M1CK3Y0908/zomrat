/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.item.crafting;

import net.minecraft.init.Items;
import net.minecraft.inventory.InventoryCrafting;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.IRecipe;
import net.minecraft.world.World;

public class RecipesMapCloning
implements IRecipe {
    @Override
    public boolean matches(InventoryCrafting inventoryCrafting, World world) {
        int n = 0;
        ItemStack \u26032 = null;
        for (\u2603 = 0; \u2603 < inventoryCrafting.getSizeInventory(); ++\u2603) {
            ItemStack itemStack = inventoryCrafting.getStackInSlot(\u2603);
            if (itemStack == null) continue;
            if (itemStack.getItem() == Items.filled_map) {
                if (\u26032 != null) {
                    return false;
                }
                \u26032 = itemStack;
                continue;
            }
            if (itemStack.getItem() == Items.map) {
                ++n;
                continue;
            }
            return false;
        }
        return \u26032 != null && n > 0;
    }

    @Override
    public ItemStack getCraftingResult(InventoryCrafting inventoryCrafting) {
        int n = 0;
        ItemStack \u26032 = null;
        for (\u2603 = 0; \u2603 < inventoryCrafting.getSizeInventory(); ++\u2603) {
            ItemStack itemStack = inventoryCrafting.getStackInSlot(\u2603);
            if (itemStack == null) continue;
            if (itemStack.getItem() == Items.filled_map) {
                if (\u26032 != null) {
                    return null;
                }
                \u26032 = itemStack;
                continue;
            }
            if (itemStack.getItem() == Items.map) {
                ++n;
                continue;
            }
            return null;
        }
        if (\u26032 == null || n < 1) {
            return null;
        }
        ItemStack \u26033 = new ItemStack(Items.filled_map, n + 1, \u26032.getMetadata());
        if (\u26032.hasDisplayName()) {
            \u26033.setStackDisplayName(\u26032.getDisplayName());
        }
        return \u26033;
    }

    @Override
    public int getRecipeSize() {
        return 9;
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

