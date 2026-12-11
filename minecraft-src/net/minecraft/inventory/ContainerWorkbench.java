/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.inventory;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.IInventory;
import net.minecraft.inventory.InventoryCraftResult;
import net.minecraft.inventory.InventoryCrafting;
import net.minecraft.inventory.Slot;
import net.minecraft.inventory.SlotCrafting;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.CraftingManager;
import net.minecraft.util.BlockPos;
import net.minecraft.world.World;

public class ContainerWorkbench
extends Container {
    public InventoryCrafting craftMatrix = new InventoryCrafting(this, 3, 3);
    public IInventory craftResult = new InventoryCraftResult();
    private World worldObj;
    private BlockPos pos;

    public ContainerWorkbench(InventoryPlayer inventoryPlayer, World world, BlockPos blockPos) {
        int n;
        this.worldObj = world;
        this.pos = blockPos;
        this.addSlotToContainer(new SlotCrafting(inventoryPlayer.player, this.craftMatrix, this.craftResult, 0, 124, 35));
        for (n = 0; n < 3; ++n) {
            for (\u2603 = 0; \u2603 < 3; ++\u2603) {
                this.addSlotToContainer(new Slot(this.craftMatrix, \u2603 + n * 3, 30 + \u2603 * 18, 17 + n * 18));
            }
        }
        for (n = 0; n < 3; ++n) {
            for (\u2603 = 0; \u2603 < 9; ++\u2603) {
                this.addSlotToContainer(new Slot(inventoryPlayer, \u2603 + n * 9 + 9, 8 + \u2603 * 18, 84 + n * 18));
            }
        }
        for (n = 0; n < 9; ++n) {
            this.addSlotToContainer(new Slot(inventoryPlayer, n, 8 + n * 18, 142));
        }
        this.onCraftMatrixChanged(this.craftMatrix);
    }

    @Override
    public void onCraftMatrixChanged(IInventory iInventory) {
        this.craftResult.setInventorySlotContents(0, CraftingManager.getInstance().findMatchingRecipe(this.craftMatrix, this.worldObj));
    }

    @Override
    public void onContainerClosed(EntityPlayer entityPlayer) {
        super.onContainerClosed(entityPlayer);
        if (this.worldObj.isRemote) {
            return;
        }
        for (int i = 0; i < 9; ++i) {
            ItemStack itemStack = this.craftMatrix.removeStackFromSlot(i);
            if (itemStack == null) continue;
            entityPlayer.dropPlayerItemWithRandomChoice(itemStack, false);
        }
    }

    @Override
    public boolean canInteractWith(EntityPlayer entityPlayer) {
        if (this.worldObj.getBlockState(this.pos).getBlock() != Blocks.crafting_table) {
            return false;
        }
        return !(entityPlayer.getDistanceSq((double)this.pos.getX() + 0.5, (double)this.pos.getY() + 0.5, (double)this.pos.getZ() + 0.5) > 64.0);
    }

    @Override
    public ItemStack transferStackInSlot(EntityPlayer entityPlayer, int n) {
        ItemStack itemStack = null;
        Slot \u26032 = (Slot)this.inventorySlots.get(n);
        if (\u26032 != null && \u26032.getHasStack()) {
            \u2603 = \u26032.getStack();
            itemStack = \u2603.copy();
            if (n == 0) {
                if (!this.mergeItemStack(\u2603, 10, 46, true)) {
                    return null;
                }
                \u26032.onSlotChange(\u2603, itemStack);
            } else if (n >= 10 && n < 37 ? !this.mergeItemStack(\u2603, 37, 46, false) : (n >= 37 && n < 46 ? !this.mergeItemStack(\u2603, 10, 37, false) : !this.mergeItemStack(\u2603, 10, 46, false))) {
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

