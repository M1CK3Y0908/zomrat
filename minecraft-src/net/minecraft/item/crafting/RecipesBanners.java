/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.item.crafting;

import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.inventory.InventoryCrafting;
import net.minecraft.item.EnumDyeColor;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.CraftingManager;
import net.minecraft.item.crafting.IRecipe;
import net.minecraft.nbt.NBTBase;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.tileentity.TileEntityBanner;
import net.minecraft.world.World;

public class RecipesBanners {
    void addRecipes(CraftingManager craftingManager2) {
        CraftingManager craftingManager2;
        for (EnumDyeColor enumDyeColor : EnumDyeColor.values()) {
            craftingManager2.addRecipe(new ItemStack(Items.banner, 1, enumDyeColor.getDyeDamage()), "###", "###", " | ", Character.valueOf('#'), new ItemStack(Blocks.wool, 1, enumDyeColor.getMetadata()), Character.valueOf('|'), Items.stick);
        }
        craftingManager2.addRecipe(new RecipeDuplicatePattern());
        craftingManager2.addRecipe(new RecipeAddPattern());
    }

    static class RecipeAddPattern
    implements IRecipe {
        private RecipeAddPattern() {
        }

        @Override
        public boolean matches(InventoryCrafting inventoryCrafting, World world) {
            boolean \u26032 = false;
            for (int i = 0; i < inventoryCrafting.getSizeInventory(); ++i) {
                ItemStack itemStack = inventoryCrafting.getStackInSlot(i);
                if (itemStack == null || itemStack.getItem() != Items.banner) continue;
                if (\u26032) {
                    return false;
                }
                if (TileEntityBanner.getPatterns(itemStack) >= 6) {
                    return false;
                }
                \u26032 = true;
            }
            if (!\u26032) {
                return false;
            }
            return this.func_179533_c(inventoryCrafting) != null;
        }

        @Override
        public ItemStack getCraftingResult(InventoryCrafting inventoryCrafting) {
            TileEntityBanner.EnumBannerPattern enumBannerPattern;
            ItemStack itemStack = null;
            for (int i = 0; i < inventoryCrafting.getSizeInventory(); ++i) {
                ItemStack itemStack2 = inventoryCrafting.getStackInSlot(i);
                if (itemStack2 == null || itemStack2.getItem() != Items.banner) continue;
                itemStack = itemStack2.copy();
                itemStack.stackSize = 1;
                break;
            }
            if ((enumBannerPattern = this.func_179533_c(inventoryCrafting)) != null) {
                Object \u26033;
                int \u26032 = 0;
                for (\u2603 = 0; \u2603 < inventoryCrafting.getSizeInventory(); ++\u2603) {
                    \u26033 = inventoryCrafting.getStackInSlot(\u2603);
                    if (\u26033 == null || ((ItemStack)\u26033).getItem() != Items.dye) continue;
                    \u26032 = ((ItemStack)\u26033).getMetadata();
                    break;
                }
                NBTTagCompound nBTTagCompound = itemStack.getSubCompound("BlockEntityTag", true);
                \u26033 = null;
                if (nBTTagCompound.hasKey("Patterns", 9)) {
                    \u26033 = nBTTagCompound.getTagList("Patterns", 10);
                } else {
                    \u26033 = new NBTTagList();
                    nBTTagCompound.setTag("Patterns", (NBTBase)\u26033);
                }
                \u2603 = new NBTTagCompound();
                \u2603.setString("Pattern", enumBannerPattern.getPatternID());
                \u2603.setInteger("Color", \u26032);
                ((NBTTagList)\u26033).appendTag(\u2603);
            }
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

        private TileEntityBanner.EnumBannerPattern func_179533_c(InventoryCrafting inventoryCrafting) {
            for (TileEntityBanner.EnumBannerPattern enumBannerPattern : TileEntityBanner.EnumBannerPattern.values()) {
                if (!enumBannerPattern.hasValidCrafting()) continue;
                boolean \u26032 = true;
                if (enumBannerPattern.hasCraftingStack()) {
                    int n = 0;
                    n2 = 0;
                    for (\u2603 = 0; \u2603 < inventoryCrafting.getSizeInventory() && \u26032; ++\u2603) {
                        ItemStack itemStack = inventoryCrafting.getStackInSlot(\u2603);
                        if (itemStack == null || itemStack.getItem() == Items.banner) continue;
                        if (itemStack.getItem() == Items.dye) {
                            if (n2 != 0) {
                                \u26032 = false;
                                break;
                            }
                            int n2 = 1;
                            continue;
                        }
                        if (n == 0 && itemStack.isItemEqual(enumBannerPattern.getCraftingStack())) {
                            n = 1;
                            continue;
                        }
                        \u26032 = false;
                        break;
                    }
                    if (n == 0) {
                        \u26032 = false;
                    }
                } else if (inventoryCrafting.getSizeInventory() == enumBannerPattern.getCraftingLayers().length * enumBannerPattern.getCraftingLayers()[0].length()) {
                    n = -1;
                    for (n2 = 0; n2 < inventoryCrafting.getSizeInventory() && \u26032; ++n2) {
                        \u2603 = n2 / 3;
                        \u2603 = n2 % 3;
                        ItemStack \u26033 = inventoryCrafting.getStackInSlot(n2);
                        if (\u26033 == null || \u26033.getItem() == Items.banner) {
                            if (enumBannerPattern.getCraftingLayers()[\u2603].charAt(\u2603) == ' ') continue;
                            \u26032 = false;
                            break;
                        }
                        if (\u26033.getItem() != Items.dye) {
                            \u26032 = false;
                            break;
                        }
                        if (n != -1 && n != \u26033.getMetadata()) {
                            \u26032 = false;
                            break;
                        }
                        if (enumBannerPattern.getCraftingLayers()[\u2603].charAt(\u2603) == ' ') {
                            \u26032 = false;
                            break;
                        }
                        n = \u26033.getMetadata();
                    }
                } else {
                    \u26032 = false;
                }
                if (!\u26032) continue;
                return enumBannerPattern;
            }
            return null;
        }
    }

    static class RecipeDuplicatePattern
    implements IRecipe {
        private RecipeDuplicatePattern() {
        }

        @Override
        public boolean matches(InventoryCrafting inventoryCrafting, World world) {
            ItemStack itemStack = null;
            \u2603 = null;
            for (int i = 0; i < inventoryCrafting.getSizeInventory(); ++i) {
                ItemStack itemStack2 = inventoryCrafting.getStackInSlot(i);
                if (itemStack2 == null) continue;
                if (itemStack2.getItem() != Items.banner) {
                    return false;
                }
                if (itemStack != null && \u2603 != null) {
                    return false;
                }
                int \u26032 = TileEntityBanner.getBaseColor(itemStack2);
                boolean bl = \u2603 = TileEntityBanner.getPatterns(itemStack2) > 0;
                if (itemStack != null) {
                    if (\u2603) {
                        return false;
                    }
                    if (\u26032 != TileEntityBanner.getBaseColor(itemStack)) {
                        return false;
                    }
                    \u2603 = itemStack2;
                    continue;
                }
                if (\u2603 != null) {
                    if (!\u2603) {
                        return false;
                    }
                    if (\u26032 != TileEntityBanner.getBaseColor(\u2603)) {
                        return false;
                    }
                    itemStack = itemStack2;
                    continue;
                }
                if (\u2603) {
                    itemStack = itemStack2;
                    continue;
                }
                \u2603 = itemStack2;
            }
            return itemStack != null && \u2603 != null;
        }

        @Override
        public ItemStack getCraftingResult(InventoryCrafting inventoryCrafting) {
            for (int i = 0; i < inventoryCrafting.getSizeInventory(); ++i) {
                ItemStack itemStack = inventoryCrafting.getStackInSlot(i);
                if (itemStack == null || TileEntityBanner.getPatterns(itemStack) <= 0) continue;
                \u2603 = itemStack.copy();
                \u2603.stackSize = 1;
                return \u2603;
            }
            return null;
        }

        @Override
        public int getRecipeSize() {
            return 2;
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
                if (itemStack == null) continue;
                if (itemStack.getItem().hasContainerItem()) {
                    itemStackArray[i] = new ItemStack(itemStack.getItem().getContainerItem());
                    continue;
                }
                if (!itemStack.hasTagCompound() || TileEntityBanner.getPatterns(itemStack) <= 0) continue;
                itemStackArray[i] = itemStack.copy();
                itemStackArray[i].stackSize = 1;
            }
            return itemStackArray;
        }
    }
}

