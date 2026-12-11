/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.inventory;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.IInventory;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;

public class ContainerDispenser
extends Container {
    private IInventory dispenserInventory;

    public ContainerDispenser(IInventory iInventory, IInventory iInventory2) {
        int n;
        this.dispenserInventory = iInventory2;
        for (n = 0; n < 3; ++n) {
            for (\u2603 = 0; \u2603 < 3; ++\u2603) {
                this.addSlotToContainer(new Slot(iInventory2, \u2603 + n * 3, 62 + \u2603 * 18, 17 + n * 18));
            }
        }
        for (n = 0; n < 3; ++n) {
            for (\u2603 = 0; \u2603 < 9; ++\u2603) {
                this.addSlotToContainer(new Slot(iInventory, \u2603 + n * 9 + 9, 8 + \u2603 * 18, 84 + n * 18));
            }
        }
        for (n = 0; n < 9; ++n) {
            this.addSlotToContainer(new Slot(iInventory, n, 8 + n * 18, 142));
        }
    }

    @Override
    public boolean canInteractWith(EntityPlayer entityPlayer) {
        return this.dispenserInventory.isUseableByPlayer(entityPlayer);
    }

    @Override
    public ItemStack transferStackInSlot(EntityPlayer entityPlayer, int n) {
        ItemStack itemStack = null;
        Slot \u26032 = (Slot)this.inventorySlots.get(n);
        if (\u26032 != null && \u26032.getHasStack()) {
            \u2603 = \u26032.getStack();
            itemStack = \u2603.copy();
            if (n < 9 ? !this.mergeItemStack(\u2603, 9, 45, true) : !this.mergeItemStack(\u2603, 0, 9, false)) {
                return null;
            }
            if (\u2603.stackSize == 0) {
                \u26032.putStack(null);
            } else {
                \u26032.onSlotChanged();
            }
            if (\u2603.stackSize == itemStack.stackSize) {
                return null;
            }
            \u26032.onPickupFromSlot(entityPlayer, \u2603);
        }
        return itemStack;
    }
}

