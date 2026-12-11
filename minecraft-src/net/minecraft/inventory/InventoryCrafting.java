/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.inventory;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.IInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ChatComponentText;
import net.minecraft.util.ChatComponentTranslation;
import net.minecraft.util.IChatComponent;

public class InventoryCrafting
implements IInventory {
    private final ItemStack[] stackList;
    private final int inventoryWidth;
    private final int inventoryHeight;
    private final Container eventHandler;

    public InventoryCrafting(Container container, int n, int n2) {
        \u2603 = n * n2;
        this.stackList = new ItemStack[\u2603];
        this.eventHandler = container;
        this.inventoryWidth = n;
        this.inventoryHeight = n2;
    }

    @Override
    public int getSizeInventory() {
        return this.stackList.length;
    }

    @Override
    public ItemStack getStackInSlot(int n) {
        if (n >= this.getSizeInventory()) {
            return null;
        }
        return this.stackList[n];
    }

    public ItemStack getStackInRowAndColumn(int n, int n2) {
        if (n < 0 || n >= this.inventoryWidth || n2 < 0 || n2 > this.inventoryHeight) {
            return null;
        }
        return this.getStackInSlot(n + n2 * this.inventoryWidth);
    }

    @Override
    public String getName() {
        return "container.crafting";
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
    public ItemStack removeStackFromSlot(int n) {
        if (this.stackList[n] != null) {
            ItemStack itemStack = this.stackList[n];
            this.stackList[n] = null;
            return itemStack;
        }
        return null;
    }

    @Override
    public ItemStack decrStackSize(int n3, int n2) {
        if (this.stackList[n3] != null) {
            int n3;
            if (this.stackList[n3].stackSize <= n2) {
                ItemStack itemStack = this.stackList[n3];
                this.stackList[n3] = null;
                this.eventHandler.onCraftMatrixChanged(this);
                return itemStack;
            }
            ItemStack \u26032 = this.stackList[n3].splitStack(n2);
            if (this.stackList[n3].stackSize == 0) {
                this.stackList[n3] = null;
            }
            this.eventHandler.onCraftMatrixChanged(this);
            return \u26032;
        }
        return null;
    }

    @Override
    public void setInventorySlotContents(int n, ItemStack itemStack) {
        this.stackList[n] = itemStack;
        this.eventHandler.onCraftMatrixChanged(this);
    }

    @Override
    public int getInventoryStackLimit() {
        return 64;
    }

    @Override
    public void markDirty() {
    }

    @Override
    public boolean isUseableByPlayer(EntityPlayer entityPlayer) {
        return true;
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
        for (int i = 0; i < this.stackList.length; ++i) {
            this.stackList[i] = null;
        }
    }

    public int getHeight() {
        return this.inventoryHeight;
    }

    public int getWidth() {
        return this.inventoryWidth;
    }
}

