/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.inventory;

import net.minecraft.entity.passive.EntityHorse;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.IInventory;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;

public class ContainerHorseInventory
extends Container {
    private IInventory horseInventory;
    private EntityHorse theHorse;

    public ContainerHorseInventory(IInventory iInventory, IInventory iInventory2, final EntityHorse entityHorse, EntityPlayer entityPlayer) {
        this.horseInventory = iInventory2;
        this.theHorse = entityHorse;
        int n = 3;
        iInventory2.openInventory(entityPlayer);
        \u2603 = (n - 4) * 18;
        this.addSlotToContainer(new Slot(iInventory2, 0, 8, 18){

            @Override
            public boolean isItemValid(ItemStack itemStack) {
                return super.isItemValid(itemStack) && itemStack.getItem() == Items.saddle && !this.getHasStack();
            }
        });
        this.addSlotToContainer(new Slot(iInventory2, 1, 8, 36){

            @Override
            public boolean isItemValid(ItemStack itemStack) {
                return super.isItemValid(itemStack) && entityHorse.canWearArmor() && EntityHorse.isArmorItem(itemStack.getItem());
            }

            @Override
            public boolean canBeHovered() {
                return entityHorse.canWearArmor();
            }
        });
        if (entityHorse.isChested()) {
            for (\u2603 = 0; \u2603 < n; ++\u2603) {
                for (\u2603 = 0; \u2603 < 5; ++\u2603) {
                    this.addSlotToContainer(new Slot(iInventory2, 2 + \u2603 + \u2603 * 5, 80 + \u2603 * 18, 18 + \u2603 * 18));
                }
            }
        }
        for (\u2603 = 0; \u2603 < 3; ++\u2603) {
            for (\u2603 = 0; \u2603 < 9; ++\u2603) {
                this.addSlotToContainer(new Slot(iInventory, \u2603 + \u2603 * 9 + 9, 8 + \u2603 * 18, 102 + \u2603 * 18 + \u2603));
            }
        }
        for (\u2603 = 0; \u2603 < 9; ++\u2603) {
            this.addSlotToContainer(new Slot(iInventory, \u2603, 8 + \u2603 * 18, 160 + \u2603));
        }
    }

    @Override
    public boolean canInteractWith(EntityPlayer entityPlayer) {
        return this.horseInventory.isUseableByPlayer(entityPlayer) && this.theHorse.isEntityAlive() && this.theHorse.getDistanceToEntity(entityPlayer) < 8.0f;
    }

    @Override
    public ItemStack transferStackInSlot(EntityPlayer entityPlayer, int n) {
        ItemStack itemStack = null;
        Slot \u26032 = (Slot)this.inventorySlots.get(n);
        if (\u26032 != null && \u26032.getHasStack()) {
            \u2603 = \u26032.getStack();
            itemStack = \u2603.copy();
            if (n < this.horseInventory.getSizeInventory() ? !this.mergeItemStack(\u2603, this.horseInventory.getSizeInventory(), this.inventorySlots.size(), true) : (this.getSlot(1).isItemValid(\u2603) && !this.getSlot(1).getHasStack() ? !this.mergeItemStack(\u2603, 1, 2, false) : (this.getSlot(0).isItemValid(\u2603) ? !this.mergeItemStack(\u2603, 0, 1, false) : this.horseInventory.getSizeInventory() <= 2 || !this.mergeItemStack(\u2603, 2, this.horseInventory.getSizeInventory(), false)))) {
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
        this.horseInventory.closeInventory(entityPlayer);
    }
}

