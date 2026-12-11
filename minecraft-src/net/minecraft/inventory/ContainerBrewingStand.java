/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.inventory;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.init.Items;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.ICrafting;
import net.minecraft.inventory.IInventory;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;
import net.minecraft.stats.AchievementList;

public class ContainerBrewingStand
extends Container {
    private IInventory tileBrewingStand;
    private final Slot theSlot;
    private int brewTime;

    public ContainerBrewingStand(InventoryPlayer inventoryPlayer, IInventory iInventory) {
        int n;
        this.tileBrewingStand = iInventory;
        this.addSlotToContainer(new Potion(inventoryPlayer.player, iInventory, 0, 56, 46));
        this.addSlotToContainer(new Potion(inventoryPlayer.player, iInventory, 1, 79, 53));
        this.addSlotToContainer(new Potion(inventoryPlayer.player, iInventory, 2, 102, 46));
        this.theSlot = this.addSlotToContainer(new Ingredient(iInventory, 3, 79, 17));
        for (n = 0; n < 3; ++n) {
            for (\u2603 = 0; \u2603 < 9; ++\u2603) {
                this.addSlotToContainer(new Slot(inventoryPlayer, \u2603 + n * 9 + 9, 8 + \u2603 * 18, 84 + n * 18));
            }
        }
        for (n = 0; n < 9; ++n) {
            this.addSlotToContainer(new Slot(inventoryPlayer, n, 8 + n * 18, 142));
        }
    }

    @Override
    public void onCraftGuiOpened(ICrafting iCrafting) {
        super.onCraftGuiOpened(iCrafting);
        iCrafting.sendAllWindowProperties(this, this.tileBrewingStand);
    }

    @Override
    public void detectAndSendChanges() {
        super.detectAndSendChanges();
        for (int i = 0; i < this.crafters.size(); ++i) {
            ICrafting iCrafting = (ICrafting)this.crafters.get(i);
            if (this.brewTime == this.tileBrewingStand.getField(0)) continue;
            iCrafting.sendProgressBarUpdate(this, 0, this.tileBrewingStand.getField(0));
        }
        this.brewTime = this.tileBrewingStand.getField(0);
    }

    @Override
    public void updateProgressBar(int n, int n2) {
        this.tileBrewingStand.setField(n, n2);
    }

    @Override
    public boolean canInteractWith(EntityPlayer entityPlayer) {
        return this.tileBrewingStand.isUseableByPlayer(entityPlayer);
    }

    @Override
    public ItemStack transferStackInSlot(EntityPlayer entityPlayer, int n) {
        ItemStack itemStack = null;
        Slot \u26032 = (Slot)this.inventorySlots.get(n);
        if (\u26032 != null && \u26032.getHasStack()) {
            \u2603 = \u26032.getStack();
            itemStack = \u2603.copy();
            if (n >= 0 && n <= 2 || n == 3) {
                if (!this.mergeItemStack(\u2603, 4, 40, true)) {
                    return null;
                }
                \u26032.onSlotChange(\u2603, itemStack);
            } else if (!this.theSlot.getHasStack() && this.theSlot.isItemValid(\u2603) ? !this.mergeItemStack(\u2603, 3, 4, false) : (Potion.canHoldPotion(itemStack) ? !this.mergeItemStack(\u2603, 0, 3, false) : (n >= 4 && n < 31 ? !this.mergeItemStack(\u2603, 31, 40, false) : (n >= 31 && n < 40 ? !this.mergeItemStack(\u2603, 4, 31, false) : !this.mergeItemStack(\u2603, 4, 40, false))))) {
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

    class Ingredient
    extends Slot {
        public Ingredient(IInventory iInventory, int n, int n2, int n3) {
            super(iInventory, n, n2, n3);
        }

        @Override
        public boolean isItemValid(ItemStack itemStack) {
            if (itemStack != null) {
                return itemStack.getItem().isPotionIngredient(itemStack);
            }
            return false;
        }

        @Override
        public int getSlotStackLimit() {
            return 64;
        }
    }

    static class Potion
    extends Slot {
        private EntityPlayer player;

        public Potion(EntityPlayer entityPlayer, IInventory iInventory, int n, int n2, int n3) {
            super(iInventory, n, n2, n3);
            this.player = entityPlayer;
        }

        @Override
        public boolean isItemValid(ItemStack itemStack) {
            return Potion.canHoldPotion(itemStack);
        }

        @Override
        public int getSlotStackLimit() {
            return 1;
        }

        @Override
        public void onPickupFromSlot(EntityPlayer entityPlayer, ItemStack itemStack) {
            if (itemStack.getItem() == Items.potionitem && itemStack.getMetadata() > 0) {
                this.player.triggerAchievement(AchievementList.potion);
            }
            super.onPickupFromSlot(entityPlayer, itemStack);
        }

        public static boolean canHoldPotion(ItemStack itemStack) {
            return itemStack != null && (itemStack.getItem() == Items.potionitem || itemStack.getItem() == Items.glass_bottle);
        }
    }
}

