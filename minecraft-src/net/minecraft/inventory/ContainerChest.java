/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.inventory;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.IInventory;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;

public class ContainerChest
extends Container {
    private IInventory lowerChestInventory;
    private int numRows;

    public ContainerChest(IInventory iInventory, IInventory iInventory2, EntityPlayer entityPlayer) {
        this.lowerChestInventory = iInventory2;
        this.numRows = iInventory2.getSizeInventory() / 9;
        iInventory2.openInventory(entityPlayer);
        int n = (this.numRows - 4) * 18;
        for (\u2603 = 0; \u2603 < this.numRows; ++\u2603) {
            for (\u2603 = 0; \u2603 < 9; ++\u2603) {
                this.addSlotToContainer(new Slot(iInventory2, \u2603 + \u2603 * 9, 8 + \u2603 * 18, 18 + \u2603 * 18));
            }
        }
        for (\u2603 = 0; \u2603 < 3; ++\u2603) {
            for (\u2603 = 0; \u2603 < 9; ++\u2603) {
                this.addSlotToContainer(new Slot(iInventory, \u2603 + \u2603 * 9 + 9, 8 + \u2603 * 18, 103 + \u2603 * 18 + n));
            }
        }
        for (\u2603 = 0; \u2603 < 9; ++\u2603) {
            this.addSlotToContainer(new Slot(iInventory, \u2603, 8 + \u2603 * 18, 161 + n));
        }
    }

    @Override
    public boolean canInteractWith(EntityPlayer entityPlayer) {
        return this.lowerChestInventory.isUseableByPlayer(entityPlayer);
    }

    @Override
    public ItemStack transferStackInSlot(EntityPlayer entityPlayer, int n) {
        ItemStack itemStack = null;
        Slot \u26032 = (Slot)this.inventorySlots.get(n);
        if (\u26032 != null && \u26032.getHasStack()) {
            \u2603 = \u26032.getStack();
            itemStack = \u2603.copy();
            if (n < this.numRows * 9 ? !this.mergeItemStack(\u2603, this.numRows * 9, this.inventorySlots.size(), true) : !this.mergeItemStack(\u2603, 0, this.numRows * 9, false)) {
                return null;
            }
            if (\u2603.stackSize == 0) {
                \u26032.putStack(null);
            } else {
                \u26032.onSlotChanged();
            }
        }
        return itemStack;
    }

    @Override
    public void onContainerClosed(EntityPlayer entityPlayer) {
        super.onContainerClosed(entityPlayer);
        this.lowerChestInventory.closeInventory(entityPlayer);
    }

    public IInventory getLowerChestInventory() {
        return this.lowerChestInventory;
    }
}

