/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.inventory;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.InventoryBasic;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.tileentity.TileEntityEnderChest;

public class InventoryEnderChest
extends InventoryBasic {
    private TileEntityEnderChest associatedChest;

    public InventoryEnderChest() {
        super("container.enderchest", false, 27);
    }

    public void setChestTileEntity(TileEntityEnderChest tileEntityEnderChest) {
        this.associatedChest = tileEntityEnderChest;
    }

    public void loadInventoryFromNBT(NBTTagList nBTTagList) {
        int n;
        for (n = 0; n < this.getSizeInventory(); ++n) {
            this.setInventorySlotContents(n, null);
        }
        for (n = 0; n < nBTTagList.tagCount(); ++n) {
            NBTTagCompound nBTTagCompound = nBTTagList.getCompoundTagAt(n);
            int \u26032 = nBTTagCompound.getByte("Slot") & 0xFF;
            if (\u26032 < 0 || \u26032 >= this.getSizeInventory()) continue;
            this.setInventorySlotContents(\u26032, ItemStack.loadItemStackFromNBT(nBTTagCompound));
        }
    }

    public NBTTagList saveInventoryToNBT() {
        NBTTagList nBTTagList = new NBTTagList();
        for (int i = 0; i < this.getSizeInventory(); ++i) {
            ItemStack itemStack = this.getStackInSlot(i);
            if (itemStack == null) continue;
            NBTTagCompound \u26032 = new NBTTagCompound();
            \u26032.setByte("Slot", (byte)i);
            itemStack.writeToNBT(\u26032);
            nBTTagList.appendTag(\u26032);
        }
        return nBTTagList;
    }

    @Override
    public boolean isUseableByPlayer(EntityPlayer entityPlayer) {
        if (this.associatedChest != null && !this.associatedChest.canBeUsed(entityPlayer)) {
            return false;
        }
        return super.isUseableByPlayer(entityPlayer);
    }

    @Override
    public void openInventory(EntityPlayer entityPlayer) {
        if (this.associatedChest != null) {
            this.associatedChest.openChest();
        }
        super.openInventory(entityPlayer);
    }

    @Override
    public void closeInventory(EntityPlayer entityPlayer) {
        if (this.associatedChest != null) {
            this.associatedChest.closeChest();
        }
        super.closeInventory(entityPlayer);
        this.associatedChest = null;
    }
}

