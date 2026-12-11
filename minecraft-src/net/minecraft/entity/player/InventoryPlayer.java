/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.entity.player;

import java.util.concurrent.Callable;
import net.minecraft.block.Block;
import net.minecraft.crash.CrashReport;
import net.minecraft.crash.CrashReportCategory;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.IInventory;
import net.minecraft.item.Item;
import net.minecraft.item.ItemArmor;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.nbt.NBTUtil;
import net.minecraft.util.ChatComponentText;
import net.minecraft.util.ChatComponentTranslation;
import net.minecraft.util.IChatComponent;
import net.minecraft.util.ReportedException;

public class InventoryPlayer
implements IInventory {
    public ItemStack[] mainInventory = new ItemStack[36];
    public ItemStack[] armorInventory = new ItemStack[4];
    public int currentItem;
    public EntityPlayer player;
    private ItemStack itemStack;
    public boolean inventoryChanged;

    public InventoryPlayer(EntityPlayer entityPlayer) {
        this.player = entityPlayer;
    }

    public ItemStack getCurrentItem() {
        if (this.currentItem < 9 && this.currentItem >= 0) {
            return this.mainInventory[this.currentItem];
        }
        return null;
    }

    public static int getHotbarSize() {
        return 9;
    }

    private int getInventorySlotContainItem(Item item) {
        for (int i = 0; i < this.mainInventory.length; ++i) {
            if (this.mainInventory[i] == null || this.mainInventory[i].getItem() != item) continue;
            return i;
        }
        return -1;
    }

    private int getInventorySlotContainItemAndDamage(Item item, int n) {
        for (\u2603 = 0; \u2603 < this.mainInventory.length; ++\u2603) {
            if (this.mainInventory[\u2603] == null || this.mainInventory[\u2603].getItem() != item || this.mainInventory[\u2603].getMetadata() != n) continue;
            return \u2603;
        }
        return -1;
    }

    private int storeItemStack(ItemStack itemStack) {
        for (int i = 0; i < this.mainInventory.length; ++i) {
            if (this.mainInventory[i] == null || this.mainInventory[i].getItem() != itemStack.getItem() || !this.mainInventory[i].isStackable() || this.mainInventory[i].stackSize >= this.mainInventory[i].getMaxStackSize() || this.mainInventory[i].stackSize >= this.getInventoryStackLimit() || this.mainInventory[i].getHasSubtypes() && this.mainInventory[i].getMetadata() != itemStack.getMetadata() || !ItemStack.areItemStackTagsEqual(this.mainInventory[i], itemStack)) continue;
            return i;
        }
        return -1;
    }

    public int getFirstEmptyStack() {
        for (int i = 0; i < this.mainInventory.length; ++i) {
            if (this.mainInventory[i] != null) continue;
            return i;
        }
        return -1;
    }

    public void setCurrentItem(Item item, int n, boolean bl, boolean bl2) {
        ItemStack itemStack = this.getCurrentItem();
        int n2 = \u2603 = bl ? this.getInventorySlotContainItemAndDamage(item, n) : this.getInventorySlotContainItem(item);
        if (\u2603 >= 0 && \u2603 < 9) {
            this.currentItem = \u2603;
            return;
        }
        if (!bl2 || item == null) {
            return;
        }
        int \u26032 = this.getFirstEmptyStack();
        if (\u26032 >= 0 && \u26032 < 9) {
            this.currentItem = \u26032;
        }
        if (itemStack == null || !itemStack.isItemEnchantable() || this.getInventorySlotContainItemAndDamage(itemStack.getItem(), itemStack.getItemDamage()) != this.currentItem) {
            int n3 = this.getInventorySlotContainItemAndDamage(item, n);
            if (n3 >= 0) {
                \u2603 = this.mainInventory[n3].stackSize;
                this.mainInventory[n3] = this.mainInventory[this.currentItem];
            } else {
                \u2603 = 1;
            }
            this.mainInventory[this.currentItem] = new ItemStack(item, \u2603, n);
        }
    }

    public void changeCurrentItem(int n) {
        if (n > 0) {
            n = 1;
        }
        if (n < 0) {
            n = -1;
        }
        this.currentItem -= n;
        while (this.currentItem < 0) {
            this.currentItem += 9;
        }
        while (this.currentItem >= 9) {
            this.currentItem -= 9;
        }
    }

    public int clearMatchingItems(Item item2, int n, int n2, NBTTagCompound nBTTagCompound) {
        int \u26033;
        int \u26032;
        ItemStack itemStack;
        int n3 = 0;
        for (\u26033 = 0; \u26033 < this.mainInventory.length; ++\u26033) {
            itemStack = this.mainInventory[\u26033];
            if (itemStack == null || item2 != null && itemStack.getItem() != item2 || n > -1 && itemStack.getMetadata() != n || nBTTagCompound != null && !NBTUtil.func_181123_a(nBTTagCompound, itemStack.getTagCompound(), true)) continue;
            \u26032 = n2 <= 0 ? itemStack.stackSize : Math.min(n2 - n3, itemStack.stackSize);
            n3 += \u26032;
            if (n2 == 0) continue;
            this.mainInventory[\u26033].stackSize -= \u26032;
            if (this.mainInventory[\u26033].stackSize == 0) {
                this.mainInventory[\u26033] = null;
            }
            if (n2 <= 0 || n3 < n2) continue;
            return n3;
        }
        for (\u26033 = 0; \u26033 < this.armorInventory.length; ++\u26033) {
            itemStack = this.armorInventory[\u26033];
            if (itemStack == null || item2 != null && itemStack.getItem() != item2 || n > -1 && itemStack.getMetadata() != n || nBTTagCompound != null && !NBTUtil.func_181123_a(nBTTagCompound, itemStack.getTagCompound(), false)) continue;
            \u26032 = n2 <= 0 ? itemStack.stackSize : Math.min(n2 - n3, itemStack.stackSize);
            n3 += \u26032;
            if (n2 == 0) continue;
            this.armorInventory[\u26033].stackSize -= \u26032;
            if (this.armorInventory[\u26033].stackSize == 0) {
                this.armorInventory[\u26033] = null;
            }
            if (n2 <= 0 || n3 < n2) continue;
            return n3;
        }
        if (this.itemStack != null) {
            Item item2;
            if (item2 != null && this.itemStack.getItem() != item2) {
                return n3;
            }
            if (n > -1 && this.itemStack.getMetadata() != n) {
                return n3;
            }
            if (nBTTagCompound != null && !NBTUtil.func_181123_a(nBTTagCompound, this.itemStack.getTagCompound(), false)) {
                return n3;
            }
            \u26033 = n2 <= 0 ? this.itemStack.stackSize : Math.min(n2 - n3, this.itemStack.stackSize);
            n3 += \u26033;
            if (n2 != 0) {
                this.itemStack.stackSize -= \u26033;
                if (this.itemStack.stackSize == 0) {
                    this.itemStack = null;
                }
                if (n2 > 0 && n3 >= n2) {
                    return n3;
                }
            }
        }
        return n3;
    }

    private int storePartialItemStack(ItemStack itemStack) {
        int n;
        Item item = itemStack.getItem();
        int \u26032 = itemStack.stackSize;
        int \u26033 = this.storeItemStack(itemStack);
        if (\u26033 < 0) {
            \u26033 = this.getFirstEmptyStack();
        }
        if (\u26033 < 0) {
            return \u26032;
        }
        if (this.mainInventory[\u26033] == null) {
            this.mainInventory[\u26033] = new ItemStack(item, 0, itemStack.getMetadata());
            if (itemStack.hasTagCompound()) {
                this.mainInventory[\u26033].setTagCompound((NBTTagCompound)itemStack.getTagCompound().copy());
            }
        }
        if ((n = \u26032) > this.mainInventory[\u26033].getMaxStackSize() - this.mainInventory[\u26033].stackSize) {
            n = this.mainInventory[\u26033].getMaxStackSize() - this.mainInventory[\u26033].stackSize;
        }
        if (n > this.getInventoryStackLimit() - this.mainInventory[\u26033].stackSize) {
            n = this.getInventoryStackLimit() - this.mainInventory[\u26033].stackSize;
        }
        if (n == 0) {
            return \u26032;
        }
        this.mainInventory[\u26033].stackSize += n;
        this.mainInventory[\u26033].animationsToGo = 5;
        return \u26032 -= n;
    }

    public void decrementAnimations() {
        for (int i = 0; i < this.mainInventory.length; ++i) {
            if (this.mainInventory[i] == null) continue;
            this.mainInventory[i].updateAnimation(this.player.worldObj, this.player, i, this.currentItem == i);
        }
    }

    public boolean consumeInventoryItem(Item item) {
        int n = this.getInventorySlotContainItem(item);
        if (n < 0) {
            return false;
        }
        if (--this.mainInventory[n].stackSize <= 0) {
            this.mainInventory[n] = null;
        }
        return true;
    }

    public boolean hasItem(Item item) {
        int n = this.getInventorySlotContainItem(item);
        return n >= 0;
    }

    public boolean addItemStackToInventory(final ItemStack itemStack2) {
        if (itemStack2 == null || itemStack2.stackSize == 0 || itemStack2.getItem() == null) {
            return false;
        }
        try {
            if (!itemStack2.isItemDamaged()) {
                ItemStack itemStack2;
                do {
                    int n = itemStack2.stackSize;
                    itemStack2.stackSize = this.storePartialItemStack(itemStack2);
                } while (itemStack2.stackSize > 0 && itemStack2.stackSize < n);
                if (itemStack2.stackSize == n && this.player.capabilities.isCreativeMode) {
                    itemStack2.stackSize = 0;
                    return true;
                }
                return itemStack2.stackSize < n;
            }
            int n = this.getFirstEmptyStack();
            if (n >= 0) {
                this.mainInventory[n] = ItemStack.copyItemStack(itemStack2);
                this.mainInventory[n].animationsToGo = 5;
                itemStack2.stackSize = 0;
                return true;
            }
            if (this.player.capabilities.isCreativeMode) {
                itemStack2.stackSize = 0;
                return true;
            }
            return false;
        }
        catch (Throwable throwable) {
            CrashReport crashReport = CrashReport.makeCrashReport(throwable, "Adding item to inventory");
            CrashReportCategory \u26032 = crashReport.makeCategory("Item being added");
            \u26032.addCrashSection("Item ID", Item.getIdFromItem(itemStack2.getItem()));
            \u26032.addCrashSection("Item data", itemStack2.getMetadata());
            \u26032.addCrashSectionCallable("Item name", new Callable<String>(){

                @Override
                public String call() throws Exception {
                    return itemStack2.getDisplayName();
                }

                @Override
                public /* synthetic */ Object call() throws Exception {
                    return this.call();
                }
            });
            throw new ReportedException(crashReport);
        }
    }

    @Override
    public ItemStack decrStackSize(int n, int n2) {
        ItemStack[] itemStackArray = this.mainInventory;
        if (n >= this.mainInventory.length) {
            itemStackArray = this.armorInventory;
            n -= this.mainInventory.length;
        }
        if (itemStackArray[n] != null) {
            if (itemStackArray[n].stackSize <= n2) {
                ItemStack itemStack = itemStackArray[n];
                itemStackArray[n] = null;
                return itemStack;
            }
            ItemStack \u26032 = itemStackArray[n].splitStack(n2);
            if (itemStackArray[n].stackSize == 0) {
                itemStackArray[n] = null;
            }
            return \u26032;
        }
        return null;
    }

    @Override
    public ItemStack removeStackFromSlot(int n) {
        ItemStack[] itemStackArray = this.mainInventory;
        if (n >= this.mainInventory.length) {
            itemStackArray = this.armorInventory;
            n -= this.mainInventory.length;
        }
        if (itemStackArray[n] != null) {
            ItemStack itemStack = itemStackArray[n];
            itemStackArray[n] = null;
            return itemStack;
        }
        return null;
    }

    @Override
    public void setInventorySlotContents(int n, ItemStack itemStack) {
        ItemStack[] itemStackArray = this.mainInventory;
        if (n >= itemStackArray.length) {
            n -= itemStackArray.length;
            itemStackArray = this.armorInventory;
        }
        itemStackArray[n] = itemStack;
    }

    public float getStrVsBlock(Block block) {
        float f = 1.0f;
        if (this.mainInventory[this.currentItem] != null) {
            f *= this.mainInventory[this.currentItem].getStrVsBlock(block);
        }
        return f;
    }

    public NBTTagList writeToNBT(NBTTagList nBTTagList2) {
        NBTTagList nBTTagList2;
        NBTTagCompound nBTTagCompound;
        int n;
        for (n = 0; n < this.mainInventory.length; ++n) {
            if (this.mainInventory[n] == null) continue;
            nBTTagCompound = new NBTTagCompound();
            nBTTagCompound.setByte("Slot", (byte)n);
            this.mainInventory[n].writeToNBT(nBTTagCompound);
            nBTTagList2.appendTag(nBTTagCompound);
        }
        for (n = 0; n < this.armorInventory.length; ++n) {
            if (this.armorInventory[n] == null) continue;
            nBTTagCompound = new NBTTagCompound();
            nBTTagCompound.setByte("Slot", (byte)(n + 100));
            this.armorInventory[n].writeToNBT(nBTTagCompound);
            nBTTagList2.appendTag(nBTTagCompound);
        }
        return nBTTagList2;
    }

    public void readFromNBT(NBTTagList nBTTagList) {
        this.mainInventory = new ItemStack[36];
        this.armorInventory = new ItemStack[4];
        for (int i = 0; i < nBTTagList.tagCount(); ++i) {
            NBTTagCompound nBTTagCompound = nBTTagList.getCompoundTagAt(i);
            int \u26032 = nBTTagCompound.getByte("Slot") & 0xFF;
            ItemStack \u26033 = ItemStack.loadItemStackFromNBT(nBTTagCompound);
            if (\u26033 == null) continue;
            if (\u26032 >= 0 && \u26032 < this.mainInventory.length) {
                this.mainInventory[\u26032] = \u26033;
            }
            if (\u26032 < 100 || \u26032 >= this.armorInventory.length + 100) continue;
            this.armorInventory[\u26032 - 100] = \u26033;
        }
    }

    @Override
    public int getSizeInventory() {
        return this.mainInventory.length + 4;
    }

    @Override
    public ItemStack getStackInSlot(int n) {
        ItemStack[] itemStackArray = this.mainInventory;
        if (n >= itemStackArray.length) {
            n -= itemStackArray.length;
            itemStackArray = this.armorInventory;
        }
        return itemStackArray[n];
    }

    @Override
    public String getName() {
        return "container.inventory";
    }

    @Override
    public boolean hasCustomName() {
        return false;
    }

    @Override
    public IChatComponent getDisplayName() {
        if (this.hasCustomName()) {
            return new ChatComponentText(this.getName());
        }
        return new ChatComponentTranslation(this.getName(), new Object[0]);
    }

    @Override
    public int getInventoryStackLimit() {
        return 64;
    }

    public boolean canHeldItemHarvest(Block block) {
        if (block.getMaterial().isToolNotRequired()) {
            return true;
        }
        ItemStack itemStack = this.getStackInSlot(this.currentItem);
        if (itemStack != null) {
            return itemStack.canHarvestBlock(block);
        }
        return false;
    }

    public ItemStack armorItemInSlot(int n) {
        return this.armorInventory[n];
    }

    public int getTotalArmorValue() {
        int n = 0;
        for (\u2603 = 0; \u2603 < this.armorInventory.length; ++\u2603) {
            if (this.armorInventory[\u2603] == null || !(this.armorInventory[\u2603].getItem() instanceof ItemArmor)) continue;
            \u2603 = ((ItemArmor)this.armorInventory[\u2603].getItem()).damageReduceAmount;
            n += \u2603;
        }
        return n;
    }

    public void damageArmor(float f) {
        if ((f /= 4.0f) < 1.0f) {
            f = 1.0f;
        }
        for (int i = 0; i < this.armorInventory.length; ++i) {
            if (this.armorInventory[i] == null || !(this.armorInventory[i].getItem() instanceof ItemArmor)) continue;
            this.armorInventory[i].damageItem((int)f, this.player);
            if (this.armorInventory[i].stackSize != 0) continue;
            this.armorInventory[i] = null;
        }
    }

    public void dropAllItems() {
        int n;
        for (n = 0; n < this.mainInventory.length; ++n) {
            if (this.mainInventory[n] == null) continue;
            this.player.dropItem(this.mainInventory[n], true, false);
            this.mainInventory[n] = null;
        }
        for (n = 0; n < this.armorInventory.length; ++n) {
            if (this.armorInventory[n] == null) continue;
            this.player.dropItem(this.armorInventory[n], true, false);
            this.armorInventory[n] = null;
        }
    }

    @Override
    public void markDirty() {
        this.inventoryChanged = true;
    }

    public void setItemStack(ItemStack itemStack) {
        this.itemStack = itemStack;
    }

    public ItemStack getItemStack() {
        return this.itemStack;
    }

    @Override
    public boolean isUseableByPlayer(EntityPlayer entityPlayer) {
        if (this.player.isDead) {
            return false;
        }
        return !(entityPlayer.getDistanceSqToEntity(this.player) > 64.0);
    }

    public boolean hasItemStack(ItemStack itemStack) {
        int n;
        for (n = 0; n < this.armorInventory.length; ++n) {
            if (this.armorInventory[n] == null || !this.armorInventory[n].isItemEqual(itemStack)) continue;
            return true;
        }
        for (n = 0; n < this.mainInventory.length; ++n) {
            if (this.mainInventory[n] == null || !this.mainInventory[n].isItemEqual(itemStack)) continue;
            return true;
        }
        return false;
    }

    @Override
    public void openInventory(EntityPlayer entityPlayer) {
    }

    @Override
    public void closeInventory(EntityPlayer entityPlayer) {
    }

    @Override
    public boolean isItemValidForSlot(int n, ItemStack itemStack) {
        return true;
    }

    public void copyInventory(InventoryPlayer inventoryPlayer2) {
        InventoryPlayer inventoryPlayer2;
        int n;
        for (n = 0; n < this.mainInventory.length; ++n) {
            this.mainInventory[n] = ItemStack.copyItemStack(inventoryPlayer2.mainInventory[n]);
        }
        for (n = 0; n < this.armorInventory.length; ++n) {
            this.armorInventory[n] = ItemStack.copyItemStack(inventoryPlayer2.armorInventory[n]);
        }
        this.currentItem = inventoryPlayer2.currentItem;
    }

    @Override
    public int getField(int n) {
        return 0;
    }

    @Override
    public void setField(int n, int n2) {
    }

    @Override
    public int getFieldCount() {
        return 0;
    }

    @Override
    public void clear() {
        int n;
        for (n = 0; n < this.mainInventory.length; ++n) {
            this.mainInventory[n] = null;
        }
        for (n = 0; n < this.armorInventory.length; ++n) {
            this.armorInventory[n] = null;
        }
    }
}

