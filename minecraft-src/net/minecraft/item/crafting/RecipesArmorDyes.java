/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.google.common.collect.Lists
 */
package net.minecraft.item.crafting;

import com.google.common.collect.Lists;
import java.util.ArrayList;
import net.minecraft.entity.passive.EntitySheep;
import net.minecraft.init.Items;
import net.minecraft.inventory.InventoryCrafting;
import net.minecraft.item.EnumDyeColor;
import net.minecraft.item.ItemArmor;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.IRecipe;
import net.minecraft.world.World;

public class RecipesArmorDyes
implements IRecipe {
    @Override
    public boolean matches(InventoryCrafting inventoryCrafting, World world) {
        ItemStack itemStack = null;
        ArrayList \u26032 = Lists.newArrayList();
        for (int i = 0; i < inventoryCrafting.getSizeInventory(); ++i) {
            ItemStack itemStack2 = inventoryCrafting.getStackInSlot(i);
            if (itemStack2 == null) continue;
            if (itemStack2.getItem() instanceof ItemArmor) {
                ItemArmor itemArmor = (ItemArmor)itemStack2.getItem();
                if (itemArmor.getArmorMaterial() == ItemArmor.ArmorMaterial.LEATHER && itemStack == null) {
                    itemStack = itemStack2;
                    continue;
                }
                return false;
            }
            if (itemStack2.getItem() == Items.dye) {
                \u26032.add(itemStack2);
                continue;
            }
            return false;
        }
        return itemStack != null && !\u26032.isEmpty();
    }

    @Override
    public ItemStack getCraftingResult(InventoryCrafting inventoryCrafting) {
        float \u26037;
        float \u26036;
        int n;
        ItemStack itemStack = null;
        int[] \u26032 = new int[3];
        int \u26033 = 0;
        int \u26034 = 0;
        ItemArmor \u26035 = null;
        for (n = 0; n < inventoryCrafting.getSizeInventory(); ++n) {
            ItemStack itemStack2 = inventoryCrafting.getStackInSlot(n);
            if (itemStack2 == null) continue;
            if (itemStack2.getItem() instanceof ItemArmor) {
                \u26035 = (ItemArmor)itemStack2.getItem();
                if (\u26035.getArmorMaterial() == ItemArmor.ArmorMaterial.LEATHER && itemStack == null) {
                    itemStack = itemStack2.copy();
                    itemStack.stackSize = 1;
                    if (!\u26035.hasColor(itemStack2)) continue;
                    int n2 = \u26035.getColor(itemStack);
                    \u26036 = (float)(n2 >> 16 & 0xFF) / 255.0f;
                    \u26037 = (float)(n2 >> 8 & 0xFF) / 255.0f;
                    float \u26038 = (float)(n2 & 0xFF) / 255.0f;
                    \u26033 = (int)((float)\u26033 + Math.max(\u26036, Math.max(\u26037, \u26038)) * 255.0f);
                    \u26032[0] = (int)((float)\u26032[0] + \u26036 * 255.0f);
                    \u26032[1] = (int)((float)\u26032[1] + \u26037 * 255.0f);
                    \u26032[2] = (int)((float)\u26032[2] + \u26038 * 255.0f);
                    ++\u26034;
                    continue;
                }
                return null;
            }
            if (itemStack2.getItem() == Items.dye) {
                float[] fArray = EntitySheep.getDyeRgb(EnumDyeColor.byDyeDamage(itemStack2.getMetadata()));
                int \u26039 = (int)(fArray[0] * 255.0f);
                int \u260310 = (int)(fArray[1] * 255.0f);
                int \u260311 = (int)(fArray[2] * 255.0f);
                \u26033 += Math.max(\u26039, Math.max(\u260310, \u260311));
                \u26032[0] = \u26032[0] + \u26039;
                \u26032[1] = \u26032[1] + \u260310;
                \u26032[2] = \u26032[2] + \u260311;
                ++\u26034;
                continue;
            }
            return null;
        }
        if (\u26035 == null) {
            return null;
        }
        n = \u26032[0] / \u26034;
        \u2603 = \u26032[1] / \u26034;
        n2 = \u26032[2] / \u26034;
        \u26036 = (float)\u26033 / (float)\u26034;
        \u26037 = Math.max(n, Math.max(\u2603, n2));
        n = (int)((float)n * \u26036 / \u26037);
        \u2603 = (int)((float)\u2603 * \u26036 / \u26037);
        n2 = (int)((float)n2 * \u26036 / \u26037);
        \u2603 = n;
        \u2603 = (\u2603 << 8) + \u2603;
        \u2603 = (\u2603 << 8) + n2;
        \u26035.setColor(itemStack, \u2603);
        return itemStack;
    }

    @Override
    public int getRecipeSize() {
        return 10;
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

