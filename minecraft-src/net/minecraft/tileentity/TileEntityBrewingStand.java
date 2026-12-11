/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.tileentity;

import java.util.Arrays;
import java.util.List;
import net.minecraft.block.BlockBrewingStand;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.init.Items;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.ContainerBrewingStand;
import net.minecraft.inventory.ISidedInventory;
import net.minecraft.item.Item;
import net.minecraft.item.ItemPotion;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.potion.PotionEffect;
import net.minecraft.potion.PotionHelper;
import net.minecraft.tileentity.TileEntityLockable;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.ITickable;

public class TileEntityBrewingStand
extends TileEntityLockable
implements ITickable,
ISidedInventory {
    private static final int[] inputSlots = new int[]{3};
    private static final int[] outputSlots = new int[]{0, 1, 2};
    private ItemStack[] brewingItemStacks = new ItemStack[4];
    private int brewTime;
    private boolean[] filledSlots;
    private Item ingredientID;
    private String customName;

    @Override
    public String getName() {
        return this.hasCustomName() ? this.customName : "container.brewing";
    }

    @Override
    public boolean hasCustomName() {
        return this.customName != null && this.customName.length() > 0;
    }

    public void setName(String string) {
        this.customName = string;
    }

    @Override
    public int getSizeInventory() {
        return this.brewingItemStacks.length;
    }

    @Override
    public void update() {
        boolean[] blArray;
        if (this.brewTime > 0) {
            --this.brewTime;
            if (this.brewTime == 0) {
                this.brewPotions();
                this.markDirty();
            } else if (!this.canBrew()) {
                this.brewTime = 0;
                this.markDirty();
            } else if (this.ingredientID != this.brewingItemStacks[3].getItem()) {
                this.brewTime = 0;
                this.markDirty();
            }
        } else if (this.canBrew()) {
            this.brewTime = 400;
            this.ingredientID = this.brewingItemStacks[3].getItem();
        }
        if (!this.worldObj.isRemote && !Arrays.equals(blArray = this.func_174902_m(), this.filledSlots)) {
            this.filledSlots = blArray;
            IBlockState iBlockState = this.worldObj.getBlockState(this.getPos());
            if (!(iBlockState.getBlock() instanceof BlockBrewingStand)) {
                return;
            }
            for (int i = 0; i < BlockBrewingStand.HAS_BOTTLE.length; ++i) {
                iBlockState = iBlockState.withProperty(BlockBrewingStand.HAS_BOTTLE[i], blArray[i]);
            }
            this.worldObj.setBlockState(this.pos, iBlockState, 2);
        }
    }

    private boolean canBrew() {
        if (this.brewingItemStacks[3] == null || this.brewingItemStacks[3].stackSize <= 0) {
            return false;
        }
        ItemStack itemStack = this.brewingItemStacks[3];
        if (!itemStack.getItem().isPotionIngredient(itemStack)) {
            return false;
        }
        boolean \u26032 = false;
        for (int i = 0; i < 3; ++i) {
            if (this.brewingItemStacks[i] == null || this.brewingItemStacks[i].getItem() != Items.potionitem) continue;
            \u2603 = this.brewingItemStacks[i].getMetadata();
            \u2603 = this.getPotionResult(\u2603, itemStack);
            if (!ItemPotion.isSplash(\u2603) && ItemPotion.isSplash(\u2603)) {
                \u26032 = true;
                break;
            }
            List<PotionEffect> list = Items.potionitem.getEffects(\u2603);
            \u2603 = Items.potionitem.getEffects(\u2603);
            if (\u2603 > 0 && list == \u2603 || list != null && (list.equals(\u2603) || \u2603 == null) || \u2603 == \u2603) continue;
            \u26032 = true;
            break;
        }
        return \u26032;
    }

    private void brewPotions() {
        if (!this.canBrew()) {
            return;
        }
        ItemStack itemStack = this.brewingItemStacks[3];
        for (int i = 0; i < 3; ++i) {
            if (this.brewingItemStacks[i] == null || this.brewingItemStacks[i].getItem() != Items.potionitem) continue;
            \u2603 = this.brewingItemStacks[i].getMetadata();
            \u2603 = this.getPotionResult(\u2603, itemStack);
            List<PotionEffect> list = Items.potionitem.getEffects(\u2603);
            \u2603 = Items.potionitem.getEffects(\u2603);
            if (\u2603 > 0 && list == \u2603 || list != null && (list.equals(\u2603) || \u2603 == null)) {
                if (ItemPotion.isSplash(\u2603) || !ItemPotion.isSplash(\u2603)) continue;
                this.brewingItemStacks[i].setItemDamage(\u2603);
                continue;
            }
            if (\u2603 == \u2603) continue;
            this.brewingItemStacks[i].setItemDamage(\u2603);
        }
        if (itemStack.getItem().hasContainerItem()) {
            this.brewingItemStacks[3] = new ItemStack(itemStack.getItem().getContainerItem());
        } else {
            --this.brewingItemStacks[3].stackSize;
            if (this.brewingItemStacks[3].stackSize <= 0) {
                this.brewingItemStacks[3] = null;
            }
        }
    }

    private int getPotionResult(int n, ItemStack itemStack) {
        if (itemStack == null) {
            return n;
        }
        if (itemStack.getItem().isPotionIngredient(itemStack)) {
            return PotionHelper.applyIngredient(n, itemStack.getItem().getPotionEffect(itemStack));
        }
        return n;
    }

    @Override
    public void readFromNBT(NBTTagCompound nBTTagCompound) {
        super.readFromNBT(nBTTagCompound);
        NBTTagList nBTTagList = nBTTagCompound.getTagList("Items", 10);
        this.brewingItemStacks = new ItemStack[this.getSizeInventory()];
        for (int i = 0; i < nBTTagList.tagCount(); ++i) {
            NBTTagCompound nBTTagCompound2 = nBTTagList.getCompoundTagAt(i);
            byte \u26032 = nBTTagCompound2.getByte("Slot");
            if (\u26032 < 0 || \u26032 >= this.brewingItemStacks.length) continue;
            this.brewingItemStacks[\u26032] = ItemStack.loadItemStackFromNBT(nBTTagCompound2);
        }
        this.brewTime = nBTTagCompound.getShort("BrewTime");
        if (nBTTagCompound.hasKey("CustomName", 8)) {
            this.customName = nBTTagCompound.getString("CustomName");
        }
    }

    @Override
    public void writeToNBT(NBTTagCompound nBTTagCompound2) {
        NBTTagCompound nBTTagCompound2;
        super.writeToNBT(nBTTagCompound2);
        nBTTagCompound2.setShort("BrewTime", (short)this.brewTime);
        NBTTagList nBTTagList = new NBTTagList();
        for (int i = 0; i < this.brewingItemStacks.length; ++i) {
            if (this.brewingItemStacks[i] == null) continue;
            NBTTagCompound nBTTagCompound3 = new NBTTagCompound();
            nBTTagCompound3.setByte("Slot", (byte)i);
            this.brewingItemStacks[i].writeToNBT(nBTTagCompound3);
            nBTTagList.appendTag(nBTTagCompound3);
        }
        nBTTagCompound2.setTag("Items", nBTTagList);
        if (this.hasCustomName()) {
            nBTTagCompound2.setString("CustomName", this.customName);
        }
    }

    @Override
    public ItemStack getStackInSlot(int n) {
        if (n >= 0 && n < this.brewingItemStacks.length) {
            return this.brewingItemStacks[n];
        }
        return null;
    }

    @Override
    public ItemStack decrStackSize(int n, int n2) {
        if (n >= 0 && n < this.brewingItemStacks.length) {
            ItemStack itemStack = this.brewingItemStacks[n];
            this.brewingItemStacks[n] = null;
            return itemStack;
        }
        return null;
    }

    @Override
    public ItemStack removeStackFromSlot(int n) {
        if (n >= 0 && n < this.brewingItemStacks.length) {
            ItemStack itemStack = this.brewingItemStacks[n];
            this.brewingItemStacks[n] = null;
            return itemStack;
        }
        return null;
    }

    @Override
    public void setInventorySlotContents(int n, ItemStack itemStack) {
        if (n >= 0 && n < this.brewingItemStacks.length) {
            this.brewingItemStacks[n] = itemStack;
        }
    }

    @Override
    public int getInventoryStackLimit() {
        return 64;
    }

    @Override
    public boolean isUseableByPlayer(EntityPlayer entityPlayer) {
        if (this.worldObj.getTileEntity(this.pos) != this) {
            return false;
        }
        return !(entityPlayer.getDistanceSq((double)this.pos.getX() + 0.5, (double)this.pos.getY() + 0.5, (double)this.pos.getZ() + 0.5) > 64.0);
    }

    @Override
    public void openInventory(EntityPlayer entityPlayer) {
    }

    @Override
    public void closeInventory(EntityPlayer entityPlayer) {
    }

    @Override
    public boolean isItemValidForSlot(int n, ItemStack itemStack) {
        if (n == 3) {
            return itemStack.getItem().isPotionIngredient(itemStack);
        }
        return itemStack.getItem() == Items.potionitem || itemStack.getItem() == Items.glass_bottle;
    }

    public boolean[] func_174902_m() {
        boolean[] blArray = new boolean[3];
        for (int i = 0; i < 3; ++i) {
            if (this.brewingItemStacks[i] == null) continue;
            blArray[i] = true;
        }
        return blArray;
    }

    @Override
    public int[] getSlotsForFace(EnumFacing enumFacing) {
        if (enumFacing == EnumFacing.UP) {
            return inputSlots;
        }
        return outputSlots;
    }

    @Override
    public boolean canInsertItem(int n, ItemStack itemStack, EnumFacing enumFacing) {
        return this.isItemValidForSlot(n, itemStack);
    }

    @Override
    public boolean canExtractItem(int n, ItemStack itemStack, EnumFacing enumFacing) {
        return true;
    }

    @Override
    public String getGuiID() {
        return "minecraft:brewing_stand";
    }

    @Override
    public Container createContainer(InventoryPlayer inventoryPlayer, EntityPlayer entityPlayer) {
        return new ContainerBrewingStand(inventoryPlayer, this);
    }

    @Override
    public int getField(int n) {
        switch (n) {
            case 0: {
                return this.brewTime;
            }
        }
        return 0;
    }

    @Override
    public void setField(int n, int n2) {
        switch (n) {
            case 0: {
                this.brewTime = n2;
            }
        }
    }

    @Override
    public int getFieldCount() {
        return 1;
    }

    @Override
    public void clear() {
        for (int i = 0; i < this.brewingItemStacks.length; ++i) {
            this.brewingItemStacks[i] = null;
        }
    }
}

