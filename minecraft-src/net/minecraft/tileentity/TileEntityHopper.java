/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.tileentity;

import java.util.List;
import net.minecraft.block.Block;
import net.minecraft.block.BlockChest;
import net.minecraft.block.BlockHopper;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.ContainerHopper;
import net.minecraft.inventory.IInventory;
import net.minecraft.inventory.ISidedInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.tileentity.IHopper;
import net.minecraft.tileentity.TileEntityChest;
import net.minecraft.tileentity.TileEntityLockable;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.BlockPos;
import net.minecraft.util.EntitySelectors;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.ITickable;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

public class TileEntityHopper
extends TileEntityLockable
implements IHopper,
ITickable {
    private ItemStack[] inventory = new ItemStack[5];
    private String customName;
    private int transferCooldown = -1;

    @Override
    public void readFromNBT(NBTTagCompound nBTTagCompound) {
        super.readFromNBT(nBTTagCompound);
        NBTTagList nBTTagList = nBTTagCompound.getTagList("Items", 10);
        this.inventory = new ItemStack[this.getSizeInventory()];
        if (nBTTagCompound.hasKey("CustomName", 8)) {
            this.customName = nBTTagCompound.getString("CustomName");
        }
        this.transferCooldown = nBTTagCompound.getInteger("TransferCooldown");
        for (int i = 0; i < nBTTagList.tagCount(); ++i) {
            NBTTagCompound nBTTagCompound2 = nBTTagList.getCompoundTagAt(i);
            byte \u26032 = nBTTagCompound2.getByte("Slot");
            if (\u26032 < 0 || \u26032 >= this.inventory.length) continue;
            this.inventory[\u26032] = ItemStack.loadItemStackFromNBT(nBTTagCompound2);
        }
    }

    @Override
    public void writeToNBT(NBTTagCompound nBTTagCompound2) {
        NBTTagCompound nBTTagCompound2;
        super.writeToNBT(nBTTagCompound2);
        NBTTagList nBTTagList = new NBTTagList();
        for (int i = 0; i < this.inventory.length; ++i) {
            if (this.inventory[i] == null) continue;
            NBTTagCompound nBTTagCompound3 = new NBTTagCompound();
            nBTTagCompound3.setByte("Slot", (byte)i);
            this.inventory[i].writeToNBT(nBTTagCompound3);
            nBTTagList.appendTag(nBTTagCompound3);
        }
        nBTTagCompound2.setTag("Items", nBTTagList);
        nBTTagCompound2.setInteger("TransferCooldown", this.transferCooldown);
        if (this.hasCustomName()) {
            nBTTagCompound2.setString("CustomName", this.customName);
        }
    }

    @Override
    public void markDirty() {
        super.markDirty();
    }

    @Override
    public int getSizeInventory() {
        return this.inventory.length;
    }

    @Override
    public ItemStack getStackInSlot(int n) {
        return this.inventory[n];
    }

    @Override
    public ItemStack decrStackSize(int n3, int n2) {
        if (this.inventory[n3] != null) {
            int n3;
            if (this.inventory[n3].stackSize <= n2) {
                ItemStack itemStack = this.inventory[n3];
                this.inventory[n3] = null;
                return itemStack;
            }
            ItemStack \u26032 = this.inventory[n3].splitStack(n2);
            if (this.inventory[n3].stackSize == 0) {
                this.inventory[n3] = null;
            }
            return \u26032;
        }
        return null;
    }

    @Override
    public ItemStack removeStackFromSlot(int n) {
        if (this.inventory[n] != null) {
            ItemStack itemStack = this.inventory[n];
            this.inventory[n] = null;
            return itemStack;
        }
        return null;
    }

    @Override
    public void setInventorySlotContents(int n, ItemStack itemStack) {
        this.inventory[n] = itemStack;
        if (itemStack != null && itemStack.stackSize > this.getInventoryStackLimit()) {
            itemStack.stackSize = this.getInventoryStackLimit();
        }
    }

    @Override
    public String getName() {
        return this.hasCustomName() ? this.customName : "container.hopper";
    }

    @Override
    public boolean hasCustomName() {
        return this.customName != null && this.customName.length() > 0;
    }

    public void setCustomName(String string) {
        this.customName = string;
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
        return true;
    }

    @Override
    public void update() {
        if (this.worldObj == null || this.worldObj.isRemote) {
            return;
        }
        --this.transferCooldown;
        if (!this.isOnTransferCooldown()) {
            this.setTransferCooldown(0);
            this.updateHopper();
        }
    }

    public boolean updateHopper() {
        if (this.worldObj == null || this.worldObj.isRemote) {
            return false;
        }
        if (!this.isOnTransferCooldown() && BlockHopper.isEnabled(this.getBlockMetadata())) {
            boolean bl = false;
            if (!this.isEmpty()) {
                bl = this.transferItemsOut();
            }
            if (!this.isFull()) {
                boolean bl2 = bl = TileEntityHopper.captureDroppedItems(this) || bl;
            }
            if (bl) {
                this.setTransferCooldown(8);
                this.markDirty();
                return true;
            }
        }
        return false;
    }

    private boolean isEmpty() {
        for (ItemStack itemStack : this.inventory) {
            if (itemStack == null) continue;
            return false;
        }
        return true;
    }

    private boolean isFull() {
        for (ItemStack itemStack : this.inventory) {
            if (itemStack != null && itemStack.stackSize == itemStack.getMaxStackSize()) continue;
            return false;
        }
        return true;
    }

    private boolean transferItemsOut() {
        IInventory iInventory = this.getInventoryForHopperTransfer();
        if (iInventory == null) {
            return false;
        }
        EnumFacing \u26032 = BlockHopper.getFacing(this.getBlockMetadata()).getOpposite();
        if (this.isInventoryFull(iInventory, \u26032)) {
            return false;
        }
        for (int i = 0; i < this.getSizeInventory(); ++i) {
            if (this.getStackInSlot(i) == null) continue;
            ItemStack itemStack = this.getStackInSlot(i).copy();
            \u2603 = TileEntityHopper.putStackInInventoryAllSlots(iInventory, this.decrStackSize(i, 1), \u26032);
            if (\u2603 == null || \u2603.stackSize == 0) {
                iInventory.markDirty();
                return true;
            }
            this.setInventorySlotContents(i, itemStack);
        }
        return false;
    }

    private boolean isInventoryFull(IInventory iInventory2, EnumFacing enumFacing) {
        if (iInventory2 instanceof ISidedInventory) {
            ISidedInventory iSidedInventory = (ISidedInventory)iInventory2;
            int[] \u26032 = iSidedInventory.getSlotsForFace(enumFacing);
            for (int i = 0; i < \u26032.length; ++i) {
                ItemStack itemStack = iSidedInventory.getStackInSlot(\u26032[i]);
                if (itemStack != null && itemStack.stackSize == itemStack.getMaxStackSize()) continue;
                return false;
            }
        } else {
            IInventory iInventory2;
            int \u26033 = iInventory2.getSizeInventory();
            for (int i = 0; i < \u26033; ++i) {
                ItemStack itemStack = iInventory2.getStackInSlot(i);
                if (itemStack != null && itemStack.stackSize == itemStack.getMaxStackSize()) continue;
                return false;
            }
        }
        return true;
    }

    private static boolean isInventoryEmpty(IInventory iInventory2, EnumFacing enumFacing) {
        if (iInventory2 instanceof ISidedInventory) {
            ISidedInventory iSidedInventory = (ISidedInventory)iInventory2;
            int[] \u26032 = iSidedInventory.getSlotsForFace(enumFacing);
            for (int i = 0; i < \u26032.length; ++i) {
                if (iSidedInventory.getStackInSlot(\u26032[i]) == null) continue;
                return false;
            }
        } else {
            IInventory iInventory2;
            int \u26033 = iInventory2.getSizeInventory();
            for (int i = 0; i < \u26033; ++i) {
                if (iInventory2.getStackInSlot(i) == null) continue;
                return false;
            }
        }
        return true;
    }

    public static boolean captureDroppedItems(IHopper iHopper2) {
        IInventory iInventory = TileEntityHopper.getHopperInventory(iHopper2);
        if (iInventory != null) {
            EnumFacing enumFacing = EnumFacing.DOWN;
            if (TileEntityHopper.isInventoryEmpty(iInventory, enumFacing)) {
                return false;
            }
            if (iInventory instanceof ISidedInventory) {
                ISidedInventory iSidedInventory = (ISidedInventory)iInventory;
                int[] \u26032 = iSidedInventory.getSlotsForFace(enumFacing);
                for (int i = 0; i < \u26032.length; ++i) {
                    if (!TileEntityHopper.pullItemFromSlot(iHopper2, iInventory, \u26032[i], enumFacing)) continue;
                    return true;
                }
            } else {
                int \u26033 = iInventory.getSizeInventory();
                for (int i = 0; i < \u26033; ++i) {
                    if (!TileEntityHopper.pullItemFromSlot(iHopper2, iInventory, i, enumFacing)) continue;
                    return true;
                }
            }
        } else {
            IHopper iHopper2;
            for (EntityItem \u26034 : TileEntityHopper.func_181556_a(iHopper2.getWorld(), iHopper2.getXPos(), iHopper2.getYPos() + 1.0, iHopper2.getZPos())) {
                if (!TileEntityHopper.putDropInInventoryAllSlots(iHopper2, \u26034)) continue;
                return true;
            }
        }
        return false;
    }

    private static boolean pullItemFromSlot(IHopper iHopper, IInventory iInventory, int n, EnumFacing enumFacing) {
        ItemStack itemStack = iInventory.getStackInSlot(n);
        if (itemStack != null && TileEntityHopper.canExtractItemFromSlot(iInventory, itemStack, n, enumFacing)) {
            \u2603 = itemStack.copy();
            \u2603 = TileEntityHopper.putStackInInventoryAllSlots(iHopper, iInventory.decrStackSize(n, 1), null);
            if (\u2603 == null || \u2603.stackSize == 0) {
                iInventory.markDirty();
                return true;
            }
            iInventory.setInventorySlotContents(n, \u2603);
        }
        return false;
    }

    public static boolean putDropInInventoryAllSlots(IInventory iInventory, EntityItem entityItem) {
        boolean bl = false;
        if (entityItem == null) {
            return false;
        }
        ItemStack \u26032 = entityItem.getEntityItem().copy();
        ItemStack \u26033 = TileEntityHopper.putStackInInventoryAllSlots(iInventory, \u26032, null);
        if (\u26033 == null || \u26033.stackSize == 0) {
            bl = true;
            entityItem.setDead();
        } else {
            entityItem.setEntityItemStack(\u26033);
        }
        return bl;
    }

    public static ItemStack putStackInInventoryAllSlots(IInventory iInventory2, ItemStack itemStack2, EnumFacing enumFacing) {
        ItemStack itemStack2;
        if (iInventory2 instanceof ISidedInventory && enumFacing != null) {
            ISidedInventory iSidedInventory = (ISidedInventory)iInventory2;
            int[] \u26032 = iSidedInventory.getSlotsForFace(enumFacing);
            for (int i = 0; i < \u26032.length && itemStack2 != null && itemStack2.stackSize > 0; ++i) {
                itemStack2 = TileEntityHopper.insertStack(iInventory2, itemStack2, \u26032[i], enumFacing);
            }
        } else {
            IInventory iInventory2;
            int \u26033 = iInventory2.getSizeInventory();
            for (int i = 0; i < \u26033 && itemStack2 != null && itemStack2.stackSize > 0; ++i) {
                itemStack2 = TileEntityHopper.insertStack(iInventory2, itemStack2, i, enumFacing);
            }
        }
        if (itemStack2 != null && itemStack2.stackSize == 0) {
            itemStack2 = null;
        }
        return itemStack2;
    }

    private static boolean canInsertItemInSlot(IInventory iInventory, ItemStack itemStack, int n, EnumFacing enumFacing) {
        if (!iInventory.isItemValidForSlot(n, itemStack)) {
            return false;
        }
        return !(iInventory instanceof ISidedInventory) || ((ISidedInventory)iInventory).canInsertItem(n, itemStack, enumFacing);
    }

    private static boolean canExtractItemFromSlot(IInventory iInventory, ItemStack itemStack, int n, EnumFacing enumFacing) {
        return !(iInventory instanceof ISidedInventory) || ((ISidedInventory)iInventory).canExtractItem(n, itemStack, enumFacing);
    }

    private static ItemStack insertStack(IInventory iInventory2, ItemStack itemStack2, int n, EnumFacing enumFacing) {
        ItemStack itemStack2;
        ItemStack itemStack3 = iInventory2.getStackInSlot(n);
        if (TileEntityHopper.canInsertItemInSlot(iInventory2, itemStack2, n, enumFacing)) {
            boolean \u26032 = false;
            if (itemStack3 == null) {
                iInventory2.setInventorySlotContents(n, itemStack2);
                itemStack2 = null;
                \u26032 = true;
            } else if (TileEntityHopper.canCombine(itemStack3, itemStack2)) {
                int \u26033 = itemStack2.getMaxStackSize() - itemStack3.stackSize;
                int \u26034 = Math.min(itemStack2.stackSize, \u26033);
                itemStack2.stackSize -= \u26034;
                itemStack3.stackSize += \u26034;
                boolean bl = \u26032 = \u26034 > 0;
            }
            if (\u26032) {
                IInventory iInventory2;
                if (iInventory2 instanceof TileEntityHopper) {
                    TileEntityHopper tileEntityHopper = (TileEntityHopper)iInventory2;
                    if (tileEntityHopper.mayTransfer()) {
                        tileEntityHopper.setTransferCooldown(8);
                    }
                    iInventory2.markDirty();
                }
                iInventory2.markDirty();
            }
        }
        return itemStack2;
    }

    private IInventory getInventoryForHopperTransfer() {
        EnumFacing enumFacing = BlockHopper.getFacing(this.getBlockMetadata());
        return TileEntityHopper.getInventoryAtPosition(this.getWorld(), this.pos.getX() + enumFacing.getFrontOffsetX(), this.pos.getY() + enumFacing.getFrontOffsetY(), this.pos.getZ() + enumFacing.getFrontOffsetZ());
    }

    public static IInventory getHopperInventory(IHopper iHopper) {
        return TileEntityHopper.getInventoryAtPosition(iHopper.getWorld(), iHopper.getXPos(), iHopper.getYPos() + 1.0, iHopper.getZPos());
    }

    public static List<EntityItem> func_181556_a(World world, double d, double d2, double d3) {
        return world.getEntitiesWithinAABB(EntityItem.class, new AxisAlignedBB(d - 0.5, d2 - 0.5, d3 - 0.5, d + 0.5, d2 + 0.5, d3 + 0.5), EntitySelectors.selectAnything);
    }

    public static IInventory getInventoryAtPosition(World world, double d, double d2, double d3) {
        IInventory iInventory = null;
        int \u26032 = MathHelper.floor_double(d);
        BlockPos \u26033 = new BlockPos(\u26032, \u2603 = MathHelper.floor_double(d2), \u2603 = MathHelper.floor_double(d3));
        Block \u26034 = world.getBlockState(\u26033).getBlock();
        if (\u26034.hasTileEntity() && (\u2603 = world.getTileEntity(\u26033)) instanceof IInventory && (iInventory = (IInventory)\u2603) instanceof TileEntityChest && \u26034 instanceof BlockChest) {
            iInventory = ((BlockChest)\u26034).getLockableContainer(world, \u26033);
        }
        if (iInventory == null && (\u2603 = world.getEntitiesInAABBexcluding(null, new AxisAlignedBB(d - 0.5, d2 - 0.5, d3 - 0.5, d + 0.5, d2 + 0.5, d3 + 0.5), EntitySelectors.selectInventories)).size() > 0) {
            iInventory = (IInventory)\u2603.get(world.rand.nextInt(\u2603.size()));
        }
        return iInventory;
    }

    private static boolean canCombine(ItemStack itemStack, ItemStack itemStack2) {
        if (itemStack.getItem() != itemStack2.getItem()) {
            return false;
        }
        if (itemStack.getMetadata() != itemStack2.getMetadata()) {
            return false;
        }
        if (itemStack.stackSize > itemStack.getMaxStackSize()) {
            return false;
        }
        return ItemStack.areItemStackTagsEqual(itemStack, itemStack2);
    }

    @Override
    public double getXPos() {
        return (double)this.pos.getX() + 0.5;
    }

    @Override
    public double getYPos() {
        return (double)this.pos.getY() + 0.5;
    }

    @Override
    public double getZPos() {
        return (double)this.pos.getZ() + 0.5;
    }

    public void setTransferCooldown(int n) {
        this.transferCooldown = n;
    }

    public boolean isOnTransferCooldown() {
        return this.transferCooldown > 0;
    }

    public boolean mayTransfer() {
        return this.transferCooldown <= 1;
    }

    @Override
    public String getGuiID() {
        return "minecraft:hopper";
    }

    @Override
    public Container createContainer(InventoryPlayer inventoryPlayer, EntityPlayer entityPlayer) {
        return new ContainerHopper(inventoryPlayer, this, entityPlayer);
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
        for (int i = 0; i < this.inventory.length; ++i) {
            this.inventory[i] = null;
        }
    }
}

