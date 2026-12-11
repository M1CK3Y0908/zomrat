/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.inventory;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.IInventory;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;

public class ContainerHopper
extends Container {
    private final IInventory hopperInventory;

    public ContainerHopper(InventoryPlayer inventoryPlayer, IInventory iInventory, EntityPlayer entityPlayer) {
        this.hopperInventory = iInventory;
        iInventory.openInventory(entityPlayer);
        int n = 51;
        for (\u2603 = 0; \u2603 < iInventory.getSizeInventory(); ++\u2603) {
            this.addSlotToContainer(new Slot(iInventory, \u2603, 44 + \u2603 * 18, 20));
        }
        for (\u2603 = 0; \u2603 < 3; ++\u2603) {
            for (\u2603 = 0; \u2603 < 9; ++\u2603) {
                this.addSlotToContainer(new Slot(inventoryPlayer, \u2603 + \u2603 * 9 + 9, 8 + \u2603 * 18, \u2603 * 18 + n));
            }
        }
        for (\u2603 = 0; \u2603 < 9; ++\u2603) {
            this.addSlotToContainer(new Slot(inventoryPlayer, \u2603, 8 + \u2603 * 18, 58 + n));
        }
    }

    @Override
    public boolean canInteractWith(EntityPlayer entityPlayer) {
        return this.hopperInventory.isUseableByPlayer(entityPlayer);
    }

    @Override
    public ItemStack transferStackInSlot(EntityPlayer entityPlayer, int n) {
        ItemStack itemStack = null;
        Slot \u26032 = (Slot)this.inventorySlots.get(n);
        if (\u26032 != null && \u26032.getHasStack()) {
            \u2603 = \u26032.getStack();
            itemStack = \u2603.copy();
            if (n < this.hopperInventory.getSizeInventory() ? !this.mergeItemStack(\u2603, this.hopperInventory.getSizeInventory(), this.inventorySlots.size(), true) : !this.mergeItemStack(\u2603, 0, this.hopperInventory.getSizeInventory(), false)) {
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
        this.hopperInventory.closeInventory(entityPlayer);
    }
}

