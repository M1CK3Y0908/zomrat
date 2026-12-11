/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.inventory;

import net.minecraft.entity.IMerchant;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.IInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ChatComponentText;
import net.minecraft.util.ChatComponentTranslation;
import net.minecraft.util.IChatComponent;
import net.minecraft.village.MerchantRecipe;
import net.minecraft.village.MerchantRecipeList;

public class InventoryMerchant
implements IInventory {
    private final IMerchant theMerchant;
    private ItemStack[] theInventory = new ItemStack[3];
    private final EntityPlayer thePlayer;
    private MerchantRecipe currentRecipe;
    private int currentRecipeIndex;

    public InventoryMerchant(EntityPlayer entityPlayer, IMerchant iMerchant) {
        this.thePlayer = entityPlayer;
        this.theMerchant = iMerchant;
    }

    @Override
    public int getSizeInventory() {
        return this.theInventory.length;
    }

    @Override
    public ItemStack getStackInSlot(int n) {
        return this.theInventory[n];
    }

    @Override
    public ItemStack decrStackSize(int n3, int n2) {
        if (this.theInventory[n3] != null) {
            int n3;
            if (n3 == 2) {
                ItemStack itemStack = this.theInventory[n3];
                this.theInventory[n3] = null;
                return itemStack;
            }
            if (this.theInventory[n3].stackSize <= n2) {
                ItemStack itemStack = this.theInventory[n3];
                this.theInventory[n3] = null;
                if (this.inventoryResetNeededOnSlotChange(n3)) {
                    this.resetRecipeAndSlots();
                }
                return itemStack;
            }
            ItemStack \u26032 = this.theInventory[n3].splitStack(n2);
            if (this.theInventory[n3].stackSize == 0) {
                this.theInventory[n3] = null;
            }
            if (this.inventoryResetNeededOnSlotChange(n3)) {
                this.resetRecipeAndSlots();
            }
            return \u26032;
        }
        return null;
    }

    private boolean inventoryResetNeededOnSlotChange(int n) {
        return n == 0 || n == 1;
    }

    @Override
    public ItemStack removeStackFromSlot(int n) {
        if (this.theInventory[n] != null) {
            ItemStack itemStack = this.theInventory[n];
            this.theInventory[n] = null;
            return itemStack;
        }
        return null;
    }

    @Override
    public void setInventorySlotContents(int n, ItemStack itemStack) {
        this.theInventory[n] = itemStack;
        if (itemStack != null && itemStack.stackSize > this.getInventoryStackLimit()) {
            itemStack.stackSize = this.getInventoryStackLimit();
        }
        if (this.inventoryResetNeededOnSlotChange(n)) {
            this.resetRecipeAndSlots();
        }
    }

    @Override
    public String getName() {
        return "mob.villager";
    }

    @Override
    public boolean hasCustomName() {
        return false;
    }

    @Override
    public IChatComponent getDisplayName() {
        if (this.hasCustomName()) {
            return new ChatComponentText(this.getName());
        }
        return new ChatComponentTranslation(this.getName(), new Object[0]);
    }

    @Override
    public int getInventoryStackLimit() {
        return 64;
    }

    @Override
    public boolean isUseableByPlayer(EntityPlayer entityPlayer) {
        return this.theMerchant.getCustomer() == entityPlayer;
    }

    @Override
    public void openInventory(EntityPlayer entityPlayer) {
    }

    @Override
    public void closeInventory(EntityPlayer entityPlayer) {
    }

    @Override
    public boolean isItemValidForSlot(int n, ItemStack itemStack) {
        return true;
    }

    @Override
    public void markDirty() {
        this.resetRecipeAndSlots();
    }

    public void resetRecipeAndSlots() {
        this.currentRecipe = null;
        ItemStack itemStack = this.theInventory[0];
        \u2603 = this.theInventory[1];
        if (itemStack == null) {
            itemStack = \u2603;
            \u2603 = null;
        }
        if (itemStack == null) {
            this.setInventorySlotContents(2, null);
        } else {
            MerchantRecipeList merchantRecipeList = this.theMerchant.getRecipes(this.thePlayer);
            if (merchantRecipeList != null) {
                MerchantRecipe merchantRecipe = merchantRecipeList.canRecipeBeUsed(itemStack, \u2603, this.currentRecipeIndex);
                if (merchantRecipe != null && !merchantRecipe.isRecipeDisabled()) {
                    this.currentRecipe = merchantRecipe;
                    this.setInventorySlotContents(2, merchantRecipe.getItemToSell().copy());
                } else if (\u2603 != null) {
                    merchantRecipe = merchantRecipeList.canRecipeBeUsed(\u2603, itemStack, this.currentRecipeIndex);
                    if (merchantRecipe != null && !merchantRecipe.isRecipeDisabled()) {
                        this.currentRecipe = merchantRecipe;
                        this.setInventorySlotContents(2, merchantRecipe.getItemToSell().copy());
                    } else {
                        this.setInventorySlotContents(2, null);
                    }
                } else {
                    this.setInventorySlotContents(2, null);
                }
            }
        }
        this.theMerchant.verifySellingItem(this.getStackInSlot(2));
    }

    public MerchantRecipe getCurrentRecipe() {
        return this.currentRecipe;
    }

    public void setCurrentRecipeIndex(int n) {
        this.currentRecipeIndex = n;
        this.resetRecipeAndSlots();
    }

    @Override
    public int getField(int n) {
        return 0;
    }

    @Override
    public void setField(int n, int n2) {
    }

    @Override
    public int getFieldCount() {
        return 0;
    }

    @Override
    public void clear() {
        for (int i = 0; i < this.theInventory.length; ++i) {
            this.theInventory[i] = null;
        }
    }
}

