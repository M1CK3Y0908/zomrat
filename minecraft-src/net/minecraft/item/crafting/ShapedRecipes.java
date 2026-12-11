/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.item.crafting;

import net.minecraft.inventory.InventoryCrafting;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.IRecipe;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.world.World;

public class ShapedRecipes
implements IRecipe {
    private final int recipeWidth;
    private final int recipeHeight;
    private final ItemStack[] recipeItems;
    private final ItemStack recipeOutput;
    private boolean copyIngredientNBT;

    public ShapedRecipes(int n, int n2, ItemStack[] itemStackArray, ItemStack itemStack) {
        this.recipeWidth = n;
        this.recipeHeight = n2;
        this.recipeItems = itemStackArray;
        this.recipeOutput = itemStack;
    }

    @Override
    public ItemStack getRecipeOutput() {
        return this.recipeOutput;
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

    @Override
    public boolean matches(InventoryCrafting inventoryCrafting, World world) {
        for (int i = 0; i <= 3 - this.recipeWidth; ++i) {
            for (\u2603 = 0; \u2603 <= 3 - this.recipeHeight; ++\u2603) {
                if (this.checkMatch(inventoryCrafting, i, \u2603, true)) {
                    return true;
                }
                if (!this.checkMatch(inventoryCrafting, i, \u2603, false)) continue;
                return true;
            }
        }
        return false;
    }

    private boolean checkMatch(InventoryCrafting inventoryCrafting, int n, int n2, boolean bl) {
        for (int i = 0; i < 3; ++i) {
            for (\u2603 = 0; \u2603 < 3; ++\u2603) {
                \u2603 = i - n;
                \u2603 = \u2603 - n2;
                ItemStack itemStack = null;
                if (\u2603 >= 0 && \u2603 >= 0 && \u2603 < this.recipeWidth && \u2603 < this.recipeHeight) {
                    itemStack = bl ? this.recipeItems[this.recipeWidth - \u2603 - 1 + \u2603 * this.recipeWidth] : this.recipeItems[\u2603 + \u2603 * this.recipeWidth];
                }
                if ((\u2603 = inventoryCrafting.getStackInRowAndColumn(i, \u2603)) == null && itemStack == null) continue;
                if (\u2603 == null && itemStack != null || \u2603 != null && itemStack == null) {
                    return false;
                }
                if (itemStack.getItem() != \u2603.getItem()) {
                    return false;
                }
                if (itemStack.getMetadata() == Short.MAX_VALUE || itemStack.getMetadata() == \u2603.getMetadata()) continue;
                return false;
            }
        }
        return true;
    }

    @Override
    public ItemStack getCraftingResult(InventoryCrafting inventoryCrafting) {
        ItemStack itemStack = this.getRecipeOutput().copy();
        if (this.copyIngredientNBT) {
            for (int i = 0; i < inventoryCrafting.getSizeInventory(); ++i) {
                ItemStack itemStack2 = inventoryCrafting.getStackInSlot(i);
                if (itemStack2 == null || !itemStack2.hasTagCompound()) continue;
                itemStack.setTagCompound((NBTTagCompound)itemStack2.getTagCompound().copy());
            }
        }
        return itemStack;
    }

    @Override
    public int getRecipeSize() {
        return this.recipeWidth * this.recipeHeight;
    }
}

