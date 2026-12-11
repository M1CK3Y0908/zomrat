/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.inventory;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.IInventory;
import net.minecraft.inventory.InventoryCraftResult;
import net.minecraft.inventory.InventoryCrafting;
import net.minecraft.inventory.Slot;
import net.minecraft.inventory.SlotCrafting;
import net.minecraft.item.Item;
import net.minecraft.item.ItemArmor;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.CraftingManager;

public class ContainerPlayer
extends Container {
    public InventoryCrafting craftMatrix = new InventoryCrafting(this, 2, 2);
    public IInventory craftResult = new InventoryCraftResult();
    public boolean isLocalWorld;
    private final EntityPlayer thePlayer;

    public ContainerPlayer(InventoryPlayer inventoryPlayer, boolean bl, EntityPlayer entityPlayer) {
        int n;
        this.isLocalWorld = bl;
        this.thePlayer = entityPlayer;
        this.addSlotToContainer(new SlotCrafting(inventoryPlayer.player, this.craftMatrix, this.craftResult, 0, 144, 36));
        for (n = 0; n < 2; ++n) {
            for (\u2603 = 0; \u2603 < 2; ++\u2603) {
                this.addSlotToContainer(new Slot(this.craftMatrix, \u2603 + n * 2, 88 + \u2603 * 18, 26 + n * 18));
            }
        }
        for (n = 0; n < 4; ++n) {
            \u2603 = n;
            this.addSlotToContainer(new Slot(inventoryPlayer, inventoryPlayer.getSizeInventory() - 1 - n, 8, 8 + n * 18){

                @Override
                public int getSlotStackLimit() {
                    return 1;
                }

                @Override
                public boolean isItemValid(ItemStack itemStack) {
                    if (itemStack == null) {
                        return false;
                    }
                    if (itemStack.getItem() instanceof ItemArmor) {
                        return ((ItemArmor)itemStack.getItem()).armorType == \u2603;
                    }
                    if (itemStack.getItem() == Item.getItemFromBlock(Blocks.pumpkin) || itemStack.getItem() == Items.skull) {
                        return \u2603 == 0;
                    }
                    return false;
                }

                @Override
                public String getSlotTexture() {
                    return ItemArmor.EMPTY_SLOT_NAMES[\u2603];
                }
            });
        }
        for (n = 0; n < 3; ++n) {
            for (\u2603 = 0; \u2603 < 9; ++\u2603) {
                this.addSlotToContainer(new Slot(inventoryPlayer, \u2603 + (n + 1) * 9, 8 + \u2603 * 18, 84 + n * 18));
            }
        }
        for (n = 0; n < 9; ++n) {
            this.addSlotToContainer(new Slot(inventoryPlayer, n, 8 + n * 18, 142));
        }
        this.onCraftMatrixChanged(this.craftMatrix);
    }

    @Override
    public void onCraftMatrixChanged(IInventory iInventory) {
        this.craftResult.setInventorySlotContents(0, CraftingManager.getInstance().findMatchingRecipe(this.craftMatrix, this.thePlayer.worldObj));
    }

    @Override
    public void onContainerClosed(EntityPlayer entityPlayer) {
        super.onContainerClosed(entityPlayer);
        for (int i = 0; i < 4; ++i) {
            ItemStack itemStack = this.craftMatrix.removeStackFromSlot(i);
            if (itemStack == null) continue;
            entityPlayer.dropPlayerItemWithRandomChoice(itemStack, false);
        }
        this.craftResult.setInventorySlotContents(0, null);
    }

    @Override
    public boolean canInteractWith(EntityPlayer entityPlayer) {
        return true;
    }

    @Override
    public ItemStack transferStackInSlot(EntityPlayer entityPlayer, int n) {
        ItemStack itemStack = null;
        Slot \u26032 = (Slot)this.inventorySlots.get(n);
        if (\u26032 != null && \u26032.getHasStack()) {
            \u2603 = \u26032.getStack();
            itemStack = \u2603.copy();
            if (n == 0) {
                if (!this.mergeItemStack(\u2603, 9, 45, true)) {
                    return null;
                }
                \u26032.onSlotChange(\u2603, itemStack);
            } else if (n >= 1 && n < 5 ? !this.mergeItemStack(\u2603, 9, 45, false) : (n >= 5 && n < 9 ? !this.mergeItemStack(\u2603, 9, 45, false) : (itemStack.getItem() instanceof ItemArmor && !((Slot)this.inventorySlots.get(5 + ((ItemArmor)itemStack.getItem()).armorType)).getHasStack() ? !this.mergeItemStack(\u2603, \u2603 = 5 + ((ItemArmor)itemStack.getItem()).armorType, \u2603 + 1, false) : (n >= 9 && n < 36 ? !this.mergeItemStack(\u2603, 36, 45, false) : (n >= 36 && n < 45 ? !this.mergeItemStack(\u2603, 9, 36, false) : !this.mergeItemStack(\u2603, 9, 45, false)))))) {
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

    @Override
    public boolean canMergeSlot(ItemStack itemStack, Slot slot) {
        return slot.inventory != this.craftResult && super.canMergeSlot(itemStack, slot);
    }
}

