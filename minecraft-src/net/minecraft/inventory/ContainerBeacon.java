/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.inventory;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.ICrafting;
import net.minecraft.inventory.IInventory;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;

public class ContainerBeacon
extends Container {
    private IInventory tileBeacon;
    private final BeaconSlot beaconSlot;

    public ContainerBeacon(IInventory iInventory, IInventory iInventory2) {
        this.tileBeacon = iInventory2;
        this.beaconSlot = new BeaconSlot(iInventory2, 0, 136, 110);
        this.addSlotToContainer(this.beaconSlot);
        int n = 36;
        \u2603 = 137;
        for (\u2603 = 0; \u2603 < 3; ++\u2603) {
            for (\u2603 = 0; \u2603 < 9; ++\u2603) {
                this.addSlotToContainer(new Slot(iInventory, \u2603 + \u2603 * 9 + 9, n + \u2603 * 18, \u2603 + \u2603 * 18));
            }
        }
        for (\u2603 = 0; \u2603 < 9; ++\u2603) {
            this.addSlotToContainer(new Slot(iInventory, \u2603, n + \u2603 * 18, 58 + \u2603));
        }
    }

    @Override
    public void onCraftGuiOpened(ICrafting iCrafting) {
        super.onCraftGuiOpened(iCrafting);
        iCrafting.sendAllWindowProperties(this, this.tileBeacon);
    }

    @Override
    public void updateProgressBar(int n, int n2) {
        this.tileBeacon.setField(n, n2);
    }

    public IInventory func_180611_e() {
        return this.tileBeacon;
    }

    @Override
    public void onContainerClosed(EntityPlayer entityPlayer) {
        super.onContainerClosed(entityPlayer);
        if (entityPlayer == null || entityPlayer.worldObj.isRemote) {
            return;
        }
        ItemStack itemStack = this.beaconSlot.decrStackSize(this.beaconSlot.getSlotStackLimit());
        if (itemStack != null) {
            entityPlayer.dropPlayerItemWithRandomChoice(itemStack, false);
        }
    }

    @Override
    public boolean canInteractWith(EntityPlayer entityPlayer) {
        return this.tileBeacon.isUseableByPlayer(entityPlayer);
    }

    @Override
    public ItemStack transferStackInSlot(EntityPlayer entityPlayer, int n) {
        ItemStack itemStack = null;
        Slot \u26032 = (Slot)this.inventorySlots.get(n);
        if (\u26032 != null && \u26032.getHasStack()) {
            \u2603 = \u26032.getStack();
            itemStack = \u2603.copy();
            if (n == 0) {
                if (!this.mergeItemStack(\u2603, 1, 37, true)) {
                    return null;
                }
                \u26032.onSlotChange(\u2603, itemStack);
            } else if (!this.beaconSlot.getHasStack() && this.beaconSlot.isItemValid(\u2603) && \u2603.stackSize == 1 ? !this.mergeItemStack(\u2603, 0, 1, false) : (n >= 1 && n < 28 ? !this.mergeItemStack(\u2603, 28, 37, false) : (n >= 28 && n < 37 ? !this.mergeItemStack(\u2603, 1, 28, false) : !this.mergeItemStack(\u2603, 1, 37, false)))) {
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

    class BeaconSlot
    extends Slot {
        public BeaconSlot(IInventory iInventory, int n, int n2, int n3) {
            super(iInventory, n, n2, n3);
        }

        @Override
        public boolean isItemValid(ItemStack itemStack) {
            if (itemStack != null) {
                return itemStack.getItem() == Items.emerald || itemStack.getItem() == Items.diamond || itemStack.getItem() == Items.gold_ingot || itemStack.getItem() == Items.iron_ingot;
            }
            return false;
        }

        @Override
        public int getSlotStackLimit() {
            return 1;
        }
    }
}

