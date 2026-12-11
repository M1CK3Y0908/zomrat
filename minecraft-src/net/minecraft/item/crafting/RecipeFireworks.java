/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.google.common.collect.Lists
 */
package net.minecraft.item.crafting;

import com.google.common.collect.Lists;
import java.util.ArrayList;
import net.minecraft.init.Items;
import net.minecraft.inventory.InventoryCrafting;
import net.minecraft.item.ItemDye;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.IRecipe;
import net.minecraft.nbt.NBTBase;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.world.World;

public class RecipeFireworks
implements IRecipe {
    private ItemStack field_92102_a;

    @Override
    public boolean matches(InventoryCrafting inventoryCrafting, World world) {
        int n;
        int n2;
        Object \u26032;
        this.field_92102_a = null;
        int n3 = 0;
        n = 0;
        n2 = 0;
        \u2603 = 0;
        \u2603 = 0;
        \u2603 = 0;
        for (\u2603 = 0; \u2603 < inventoryCrafting.getSizeInventory(); ++\u2603) {
            \u26032 = inventoryCrafting.getStackInSlot(\u2603);
            if (\u26032 == null) continue;
            if (((ItemStack)\u26032).getItem() == Items.gunpowder) {
                ++n;
                continue;
            }
            if (((ItemStack)\u26032).getItem() == Items.firework_charge) {
                ++\u2603;
                continue;
            }
            if (((ItemStack)\u26032).getItem() == Items.dye) {
                ++n2;
                continue;
            }
            if (((ItemStack)\u26032).getItem() == Items.paper) {
                ++n3;
                continue;
            }
            if (((ItemStack)\u26032).getItem() == Items.glowstone_dust) {
                ++\u2603;
                continue;
            }
            if (((ItemStack)\u26032).getItem() == Items.diamond) {
                ++\u2603;
                continue;
            }
            if (((ItemStack)\u26032).getItem() == Items.fire_charge) {
                ++\u2603;
                continue;
            }
            if (((ItemStack)\u26032).getItem() == Items.feather) {
                ++\u2603;
                continue;
            }
            if (((ItemStack)\u26032).getItem() == Items.gold_nugget) {
                ++\u2603;
                continue;
            }
            if (((ItemStack)\u26032).getItem() == Items.skull) {
                ++\u2603;
                continue;
            }
            return false;
        }
        \u2603 += n2 + \u2603;
        if (n > 3 || n3 > 1) {
            return false;
        }
        if (n >= 1 && n3 == 1 && \u2603 == 0) {
            this.field_92102_a = new ItemStack(Items.fireworks);
            if (\u2603 > 0) {
                NBTTagCompound nBTTagCompound = new NBTTagCompound();
                \u26032 = new NBTTagCompound();
                NBTTagList \u26033 = new NBTTagList();
                for (int i = 0; i < inventoryCrafting.getSizeInventory(); ++i) {
                    ItemStack itemStack = inventoryCrafting.getStackInSlot(i);
                    if (itemStack == null || itemStack.getItem() != Items.firework_charge || !itemStack.hasTagCompound() || !itemStack.getTagCompound().hasKey("Explosion", 10)) continue;
                    \u26033.appendTag(itemStack.getTagCompound().getCompoundTag("Explosion"));
                }
                ((NBTTagCompound)\u26032).setTag("Explosions", \u26033);
                ((NBTTagCompound)\u26032).setByte("Flight", (byte)n);
                nBTTagCompound.setTag("Fireworks", (NBTBase)\u26032);
                this.field_92102_a.setTagCompound(nBTTagCompound);
            }
            return true;
        }
        if (n == 1 && n3 == 0 && \u2603 == 0 && n2 > 0 && \u2603 <= 1) {
            this.field_92102_a = new ItemStack(Items.firework_charge);
            NBTTagCompound nBTTagCompound = new NBTTagCompound();
            \u26032 = new NBTTagCompound();
            int \u26034 = 0;
            ArrayList \u26035 = Lists.newArrayList();
            for (int i = 0; i < inventoryCrafting.getSizeInventory(); ++i) {
                ItemStack itemStack = inventoryCrafting.getStackInSlot(i);
                if (itemStack == null) continue;
                if (itemStack.getItem() == Items.dye) {
                    \u26035.add(ItemDye.dyeColors[itemStack.getMetadata() & 0xF]);
                    continue;
                }
                if (itemStack.getItem() == Items.glowstone_dust) {
                    ((NBTTagCompound)\u26032).setBoolean("Flicker", true);
                    continue;
                }
                if (itemStack.getItem() == Items.diamond) {
                    ((NBTTagCompound)\u26032).setBoolean("Trail", true);
                    continue;
                }
                if (itemStack.getItem() == Items.fire_charge) {
                    \u26034 = 1;
                    continue;
                }
                if (itemStack.getItem() == Items.feather) {
                    \u26034 = 4;
                    continue;
                }
                if (itemStack.getItem() == Items.gold_nugget) {
                    \u26034 = 2;
                    continue;
                }
                if (itemStack.getItem() != Items.skull) continue;
                \u26034 = 3;
            }
            int[] nArray = new int[\u26035.size()];
            for (int i = 0; i < nArray.length; ++i) {
                nArray[i] = (Integer)\u26035.get(i);
            }
            ((NBTTagCompound)\u26032).setIntArray("Colors", nArray);
            ((NBTTagCompound)\u26032).setByte("Type", (byte)\u26034);
            nBTTagCompound.setTag("Explosion", (NBTBase)\u26032);
            this.field_92102_a.setTagCompound(nBTTagCompound);
            return true;
        }
        if (n == 0 && n3 == 0 && \u2603 == 1 && n2 > 0 && n2 == \u2603) {
            NBTTagCompound nBTTagCompound;
            ArrayList arrayList = Lists.newArrayList();
            for (int i = 0; i < inventoryCrafting.getSizeInventory(); ++i) {
                ItemStack itemStack = inventoryCrafting.getStackInSlot(i);
                if (itemStack == null) continue;
                if (itemStack.getItem() == Items.dye) {
                    arrayList.add(ItemDye.dyeColors[itemStack.getMetadata() & 0xF]);
                    continue;
                }
                if (itemStack.getItem() != Items.firework_charge) continue;
                this.field_92102_a = itemStack.copy();
                this.field_92102_a.stackSize = 1;
            }
            int[] \u26036 = new int[arrayList.size()];
            for (int i = 0; i < \u26036.length; ++i) {
                \u26036[i] = (Integer)arrayList.get(i);
            }
            if (this.field_92102_a != null && this.field_92102_a.hasTagCompound()) {
                nBTTagCompound = this.field_92102_a.getTagCompound().getCompoundTag("Explosion");
                if (nBTTagCompound == null) {
                    return false;
                }
            } else {
                return false;
            }
            nBTTagCompound.setIntArray("FadeColors", \u26036);
            return true;
        }
        return false;
    }

    @Override
    public ItemStack getCraftingResult(InventoryCrafting inventoryCrafting) {
        return this.field_92102_a.copy();
    }

    @Override
    public int getRecipeSize() {
        return 10;
    }

    @Override
    public ItemStack getRecipeOutput() {
        return this.field_92102_a;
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

