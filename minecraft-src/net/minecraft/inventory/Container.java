/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.google.common.collect.Lists
 *  com.google.common.collect.Sets
 */
package net.minecraft.inventory;

import com.google.common.collect.Lists;
import com.google.common.collect.Sets;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.ICrafting;
import net.minecraft.inventory.IInventory;
import net.minecraft.inventory.Slot;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.MathHelper;

public abstract class Container {
    public List<ItemStack> inventoryItemStacks = Lists.newArrayList();
    public List<Slot> inventorySlots = Lists.newArrayList();
    public int windowId;
    private short transactionID;
    private int dragMode = -1;
    private int dragEvent;
    private final Set<Slot> dragSlots = Sets.newHashSet();
    protected List<ICrafting> crafters = Lists.newArrayList();
    private Set<EntityPlayer> playerList = Sets.newHashSet();

    protected Slot addSlotToContainer(Slot slot) {
        slot.slotNumber = this.inventorySlots.size();
        this.inventorySlots.add(slot);
        this.inventoryItemStacks.add(null);
        return slot;
    }

    public void onCraftGuiOpened(ICrafting iCrafting) {
        if (this.crafters.contains(iCrafting)) {
            throw new IllegalArgumentException("Listener already listening");
        }
        this.crafters.add(iCrafting);
        iCrafting.updateCraftingInventory(this, this.getInventory());
        this.detectAndSendChanges();
    }

    public void removeCraftingFromCrafters(ICrafting iCrafting) {
        this.crafters.remove(iCrafting);
    }

    public List<ItemStack> getInventory() {
        ArrayList arrayList = Lists.newArrayList();
        for (int i = 0; i < this.inventorySlots.size(); ++i) {
            arrayList.add(this.inventorySlots.get(i).getStack());
        }
        return arrayList;
    }

    public void detectAndSendChanges() {
        for (int i = 0; i < this.inventorySlots.size(); ++i) {
            ItemStack itemStack = this.inventorySlots.get(i).getStack();
            \u2603 = this.inventoryItemStacks.get(i);
            if (ItemStack.areItemStacksEqual(\u2603, itemStack)) continue;
            \u2603 = itemStack == null ? null : itemStack.copy();
            this.inventoryItemStacks.set(i, \u2603);
            for (int j = 0; j < this.crafters.size(); ++j) {
                this.crafters.get(j).sendSlotContents(this, i, \u2603);
            }
        }
    }

    public boolean enchantItem(EntityPlayer entityPlayer, int n) {
        return false;
    }

    public Slot getSlotFromInventory(IInventory iInventory, int n) {
        for (\u2603 = 0; \u2603 < this.inventorySlots.size(); ++\u2603) {
            Slot slot = this.inventorySlots.get(\u2603);
            if (!slot.isHere(iInventory, n)) continue;
            return slot;
        }
        return null;
    }

    public Slot getSlot(int n) {
        return this.inventorySlots.get(n);
    }

    public ItemStack transferStackInSlot(EntityPlayer entityPlayer, int n) {
        Slot slot = this.inventorySlots.get(n);
        if (slot != null) {
            return slot.getStack();
        }
        return null;
    }

    public ItemStack slotClick(int n, int n2, int n32, EntityPlayer entityPlayer) {
        int n32;
        ItemStack \u26035 = null;
        InventoryPlayer \u26032 = entityPlayer.inventory;
        if (n32 == 5) {
            int n4 = this.dragEvent;
            this.dragEvent = Container.getDragEvent(n2);
            if ((n4 != 1 || this.dragEvent != 2) && n4 != this.dragEvent) {
                this.resetDrag();
            } else if (\u26032.getItemStack() == null) {
                this.resetDrag();
            } else if (this.dragEvent == 0) {
                this.dragMode = Container.extractDragMode(n2);
                if (Container.isValidDragMode(this.dragMode, entityPlayer)) {
                    this.dragEvent = 1;
                    this.dragSlots.clear();
                } else {
                    this.resetDrag();
                }
            } else if (this.dragEvent == 1) {
                Slot slot = this.inventorySlots.get(n);
                if (slot != null && Container.canAddItemToSlot(slot, \u26032.getItemStack(), true) && slot.isItemValid(\u26032.getItemStack()) && \u26032.getItemStack().stackSize > this.dragSlots.size() && this.canDragIntoSlot(slot)) {
                    this.dragSlots.add(slot);
                }
            } else if (this.dragEvent == 2) {
                if (!this.dragSlots.isEmpty()) {
                    ItemStack itemStack = \u26032.getItemStack().copy();
                    int \u26033 = \u26032.getItemStack().stackSize;
                    for (Slot slot : this.dragSlots) {
                        if (slot == null || !Container.canAddItemToSlot(slot, \u26032.getItemStack(), true) || !slot.isItemValid(\u26032.getItemStack()) || \u26032.getItemStack().stackSize < this.dragSlots.size() || !this.canDragIntoSlot(slot)) continue;
                        ItemStack itemStack2 = itemStack.copy();
                        int \u26034 = slot.getHasStack() ? slot.getStack().stackSize : 0;
                        Container.computeStackSize(this.dragSlots, this.dragMode, itemStack2, \u26034);
                        if (itemStack2.stackSize > itemStack2.getMaxStackSize()) {
                            itemStack2.stackSize = itemStack2.getMaxStackSize();
                        }
                        if (itemStack2.stackSize > slot.getItemStackLimit(itemStack2)) {
                            itemStack2.stackSize = slot.getItemStackLimit(itemStack2);
                        }
                        \u26033 -= itemStack2.stackSize - \u26034;
                        slot.putStack(itemStack2);
                    }
                    itemStack.stackSize = \u26033;
                    if (itemStack.stackSize <= 0) {
                        itemStack = null;
                    }
                    \u26032.setItemStack(itemStack);
                }
                this.resetDrag();
            } else {
                this.resetDrag();
            }
        } else if (this.dragEvent != 0) {
            this.resetDrag();
        } else if (!(n32 != 0 && n32 != 1 || n2 != 0 && n2 != 1)) {
            if (n == -999) {
                if (\u26032.getItemStack() != null) {
                    if (n2 == 0) {
                        entityPlayer.dropPlayerItemWithRandomChoice(\u26032.getItemStack(), true);
                        \u26032.setItemStack(null);
                    }
                    if (n2 == 1) {
                        entityPlayer.dropPlayerItemWithRandomChoice(\u26032.getItemStack().splitStack(1), true);
                        if (\u26032.getItemStack().stackSize == 0) {
                            \u26032.setItemStack(null);
                        }
                    }
                }
            } else if (n32 == 1) {
                if (n < 0) {
                    return null;
                }
                Slot slot = this.inventorySlots.get(n);
                if (slot != null && slot.canTakeStack(entityPlayer) && (\u2603 = this.transferStackInSlot(entityPlayer, n)) != null) {
                    Item item = \u2603.getItem();
                    \u26035 = \u2603.copy();
                    if (slot.getStack() != null && slot.getStack().getItem() == item) {
                        this.retrySlotClick(n, n2, true, entityPlayer);
                    }
                }
            } else {
                if (n < 0) {
                    return null;
                }
                Slot slot = this.inventorySlots.get(n);
                if (slot != null) {
                    ItemStack \u26037 = slot.getStack();
                    itemStack = \u26032.getItemStack();
                    if (\u26037 != null) {
                        \u26035 = \u26037.copy();
                    }
                    if (\u26037 == null) {
                        if (itemStack != null && slot.isItemValid(itemStack)) {
                            ItemStack itemStack;
                            int n5 = n6 = n2 == 0 ? itemStack.stackSize : 1;
                            if (n6 > slot.getItemStackLimit(itemStack)) {
                                int n6 = slot.getItemStackLimit(itemStack);
                            }
                            if (itemStack.stackSize >= n6) {
                                slot.putStack(itemStack.splitStack(n6));
                            }
                            if (itemStack.stackSize == 0) {
                                \u26032.setItemStack(null);
                            }
                        }
                    } else if (slot.canTakeStack(entityPlayer)) {
                        if (itemStack == null) {
                            int n7 = n2 == 0 ? \u26037.stackSize : (\u26037.stackSize + 1) / 2;
                            ItemStack \u26036 = slot.decrStackSize(n7);
                            \u26032.setItemStack(\u26036);
                            if (\u26037.stackSize == 0) {
                                slot.putStack(null);
                            }
                            slot.onPickupFromSlot(entityPlayer, \u26032.getItemStack());
                        } else if (slot.isItemValid(itemStack)) {
                            if (\u26037.getItem() != itemStack.getItem() || \u26037.getMetadata() != itemStack.getMetadata() || !ItemStack.areItemStackTagsEqual(\u26037, itemStack)) {
                                if (itemStack.stackSize <= slot.getItemStackLimit(itemStack)) {
                                    slot.putStack(itemStack);
                                    \u26032.setItemStack(\u26037);
                                }
                            } else {
                                int n8 = \u2603 = n2 == 0 ? itemStack.stackSize : 1;
                                if (\u2603 > slot.getItemStackLimit(itemStack) - \u26037.stackSize) {
                                    \u2603 = slot.getItemStackLimit(itemStack) - \u26037.stackSize;
                                }
                                if (\u2603 > itemStack.getMaxStackSize() - \u26037.stackSize) {
                                    \u2603 = itemStack.getMaxStackSize() - \u26037.stackSize;
                                }
                                itemStack.splitStack(\u2603);
                                if (itemStack.stackSize == 0) {
                                    \u26032.setItemStack(null);
                                }
                                \u26037.stackSize += \u2603;
                            }
                        } else if (\u26037.getItem() == itemStack.getItem() && itemStack.getMaxStackSize() > 1 && (!\u26037.getHasSubtypes() || \u26037.getMetadata() == itemStack.getMetadata()) && ItemStack.areItemStackTagsEqual(\u26037, itemStack) && (\u2603 = \u26037.stackSize) > 0 && \u2603 + itemStack.stackSize <= itemStack.getMaxStackSize()) {
                            itemStack.stackSize += \u2603;
                            \u26037 = slot.decrStackSize(\u2603);
                            if (\u26037.stackSize == 0) {
                                slot.putStack(null);
                            }
                            slot.onPickupFromSlot(entityPlayer, \u26032.getItemStack());
                        }
                    }
                    slot.onSlotChanged();
                }
            }
        } else if (n32 == 2 && n2 >= 0 && n2 < 9) {
            Slot slot = this.inventorySlots.get(n);
            if (slot.canTakeStack(entityPlayer)) {
                ItemStack itemStack = \u26032.getStackInSlot(n2);
                boolean \u26038 = itemStack == null || slot.inventory == \u26032 && slot.isItemValid(itemStack);
                int \u26039 = -1;
                if (!\u26038) {
                    \u26039 = \u26032.getFirstEmptyStack();
                    \u26038 |= \u26039 > -1;
                }
                if (slot.getHasStack() && \u26038) {
                    \u2603 = slot.getStack();
                    \u26032.setInventorySlotContents(n2, \u2603.copy());
                    if (slot.inventory == \u26032 && slot.isItemValid(itemStack) || itemStack == null) {
                        slot.decrStackSize(\u2603.stackSize);
                        slot.putStack(itemStack);
                        slot.onPickupFromSlot(entityPlayer, \u2603);
                    } else if (\u26039 > -1) {
                        \u26032.addItemStackToInventory(itemStack);
                        slot.decrStackSize(\u2603.stackSize);
                        slot.putStack(null);
                        slot.onPickupFromSlot(entityPlayer, \u2603);
                    }
                } else if (!slot.getHasStack() && itemStack != null && slot.isItemValid(itemStack)) {
                    \u26032.setInventorySlotContents(n2, null);
                    slot.putStack(itemStack);
                }
            }
        } else if (n32 == 3 && entityPlayer.capabilities.isCreativeMode && \u26032.getItemStack() == null && n >= 0) {
            Slot slot = this.inventorySlots.get(n);
            if (slot != null && slot.getHasStack()) {
                ItemStack itemStack = slot.getStack().copy();
                itemStack.stackSize = itemStack.getMaxStackSize();
                \u26032.setItemStack(itemStack);
            }
        } else if (n32 == 4 && \u26032.getItemStack() == null && n >= 0) {
            Slot slot = this.inventorySlots.get(n);
            if (slot != null && slot.getHasStack() && slot.canTakeStack(entityPlayer)) {
                ItemStack itemStack = slot.decrStackSize(n2 == 0 ? 1 : slot.getStack().stackSize);
                slot.onPickupFromSlot(entityPlayer, itemStack);
                entityPlayer.dropPlayerItemWithRandomChoice(itemStack, true);
            }
        } else if (n32 == 6 && n >= 0) {
            Slot slot = this.inventorySlots.get(n);
            ItemStack \u260310 = \u26032.getItemStack();
            if (!(\u260310 == null || slot != null && slot.getHasStack() && slot.canTakeStack(entityPlayer))) {
                int n9 = n2 == 0 ? 0 : this.inventorySlots.size() - 1;
                \u2603 = n2 == 0 ? 1 : -1;
                for (\u2603 = 0; \u2603 < 2; ++\u2603) {
                    for (\u2603 = n9; \u2603 >= 0 && \u2603 < this.inventorySlots.size() && \u260310.stackSize < \u260310.getMaxStackSize(); \u2603 += \u2603) {
                        Slot slot2 = this.inventorySlots.get(\u2603);
                        if (!slot2.getHasStack() || !Container.canAddItemToSlot(slot2, \u260310, true) || !slot2.canTakeStack(entityPlayer) || !this.canMergeSlot(\u260310, slot2) || \u2603 == 0 && slot2.getStack().stackSize == slot2.getStack().getMaxStackSize()) continue;
                        int \u260311 = Math.min(\u260310.getMaxStackSize() - \u260310.stackSize, slot2.getStack().stackSize);
                        ItemStack \u260312 = slot2.decrStackSize(\u260311);
                        \u260310.stackSize += \u260311;
                        if (\u260312.stackSize <= 0) {
                            slot2.putStack(null);
                        }
                        slot2.onPickupFromSlot(entityPlayer, \u260312);
                    }
                }
            }
            this.detectAndSendChanges();
        }
        return \u26035;
    }

    public boolean canMergeSlot(ItemStack itemStack, Slot slot) {
        return true;
    }

    protected void retrySlotClick(int n, int n2, boolean bl, EntityPlayer entityPlayer) {
        this.slotClick(n, n2, 1, entityPlayer);
    }

    public void onContainerClosed(EntityPlayer entityPlayer) {
        InventoryPlayer inventoryPlayer = entityPlayer.inventory;
        if (inventoryPlayer.getItemStack() != null) {
            entityPlayer.dropPlayerItemWithRandomChoice(inventoryPlayer.getItemStack(), false);
            inventoryPlayer.setItemStack(null);
        }
    }

    public void onCraftMatrixChanged(IInventory iInventory) {
        this.detectAndSendChanges();
    }

    public void putStackInSlot(int n, ItemStack itemStack) {
        this.getSlot(n).putStack(itemStack);
    }

    public void putStacksInSlots(ItemStack[] itemStackArray) {
        for (int i = 0; i < itemStackArray.length; ++i) {
            this.getSlot(i).putStack(itemStackArray[i]);
        }
    }

    public void updateProgressBar(int n, int n2) {
    }

    public short getNextTransactionID(InventoryPlayer inventoryPlayer) {
        this.transactionID = (short)(this.transactionID + 1);
        return this.transactionID;
    }

    public boolean getCanCraft(EntityPlayer entityPlayer) {
        return !this.playerList.contains(entityPlayer);
    }

    public void setCanCraft(EntityPlayer entityPlayer, boolean bl) {
        if (bl) {
            this.playerList.remove(entityPlayer);
        } else {
            this.playerList.add(entityPlayer);
        }
    }

    public abstract boolean canInteractWith(EntityPlayer var1);

    protected boolean mergeItemStack(ItemStack itemStack2, int n, int n2, boolean bl2) {
        boolean bl2;
        ItemStack itemStack2;
        boolean bl3;
        ItemStack \u26032;
        Slot slot;
        bl3 = false;
        int n3 = n;
        if (bl2) {
            n3 = n2 - 1;
        }
        if (itemStack2.isStackable()) {
            while (itemStack2.stackSize > 0 && (!bl2 && n3 < n2 || bl2 && n3 >= n)) {
                slot = this.inventorySlots.get(n3);
                \u26032 = slot.getStack();
                if (\u26032 != null && \u26032.getItem() == itemStack2.getItem() && (!itemStack2.getHasSubtypes() || itemStack2.getMetadata() == \u26032.getMetadata()) && ItemStack.areItemStackTagsEqual(itemStack2, \u26032)) {
                    int n4 = \u26032.stackSize + itemStack2.stackSize;
                    if (n4 <= itemStack2.getMaxStackSize()) {
                        itemStack2.stackSize = 0;
                        \u26032.stackSize = n4;
                        slot.onSlotChanged();
                        bl3 = true;
                    } else if (\u26032.stackSize < itemStack2.getMaxStackSize()) {
                        itemStack2.stackSize -= itemStack2.getMaxStackSize() - \u26032.stackSize;
                        \u26032.stackSize = itemStack2.getMaxStackSize();
                        slot.onSlotChanged();
                        bl3 = true;
                    }
                }
                if (bl2) {
                    --n3;
                    continue;
                }
                ++n3;
            }
        }
        if (itemStack2.stackSize > 0) {
            n3 = bl2 ? n2 - 1 : n;
            while (!bl2 && n3 < n2 || bl2 && n3 >= n) {
                slot = this.inventorySlots.get(n3);
                \u26032 = slot.getStack();
                if (\u26032 == null) {
                    slot.putStack(itemStack2.copy());
                    slot.onSlotChanged();
                    itemStack2.stackSize = 0;
                    bl3 = true;
                    break;
                }
                if (bl2) {
                    --n3;
                    continue;
                }
                ++n3;
            }
        }
        return bl3;
    }

    public static int extractDragMode(int n) {
        return n >> 2 & 3;
    }

    public static int getDragEvent(int n) {
        return n & 3;
    }

    public static int func_94534_d(int n, int n2) {
        return n & 3 | (n2 & 3) << 2;
    }

    public static boolean isValidDragMode(int n, EntityPlayer entityPlayer) {
        if (n == 0) {
            return true;
        }
        if (n == 1) {
            return true;
        }
        return n == 2 && entityPlayer.capabilities.isCreativeMode;
    }

    protected void resetDrag() {
        this.dragEvent = 0;
        this.dragSlots.clear();
    }

    public static boolean canAddItemToSlot(Slot slot, ItemStack itemStack, boolean bl) {
        boolean bl2 = \u2603 = slot == null || !slot.getHasStack();
        if (slot != null && slot.getHasStack() && itemStack != null && itemStack.isItemEqual(slot.getStack()) && ItemStack.areItemStackTagsEqual(slot.getStack(), itemStack)) {
            \u2603 |= slot.getStack().stackSize + (bl ? 0 : itemStack.stackSize) <= itemStack.getMaxStackSize();
        }
        return \u2603;
    }

    public static void computeStackSize(Set<Slot> set, int n, ItemStack itemStack, int n2) {
        switch (n) {
            case 0: {
                itemStack.stackSize = MathHelper.floor_float((float)itemStack.stackSize / (float)set.size());
                break;
            }
            case 1: {
                itemStack.stackSize = 1;
                break;
            }
            case 2: {
                itemStack.stackSize = itemStack.getItem().getItemStackLimit();
            }
        }
        itemStack.stackSize += n2;
    }

    public boolean canDragIntoSlot(Slot slot) {
        return true;
    }

    public static int calcRedstone(TileEntity tileEntity) {
        if (tileEntity instanceof IInventory) {
            return Container.calcRedstoneFromInventory((IInventory)((Object)tileEntity));
        }
        return 0;
    }

    public static int calcRedstoneFromInventory(IInventory iInventory2) {
        IInventory iInventory2;
        if (iInventory2 == null) {
            return 0;
        }
        int n = 0;
        float \u26032 = 0.0f;
        for (\u2603 = 0; \u2603 < iInventory2.getSizeInventory(); ++\u2603) {
            ItemStack itemStack = iInventory2.getStackInSlot(\u2603);
            if (itemStack == null) continue;
            \u26032 += (float)itemStack.stackSize / (float)Math.min(iInventory2.getInventoryStackLimit(), itemStack.getMaxStackSize());
            ++n;
        }
        return MathHelper.floor_float((\u26032 /= (float)iInventory2.getSizeInventory()) * 14.0f) + (n > 0 ? 1 : 0);
    }
}

