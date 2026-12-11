/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.tileentity;

import java.util.List;
import net.minecraft.block.Block;
import net.minecraft.block.BlockChest;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.ContainerChest;
import net.minecraft.inventory.IInventory;
import net.minecraft.inventory.InventoryLargeChest;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.tileentity.TileEntityLockable;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.BlockPos;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.ITickable;

public class TileEntityChest
extends TileEntityLockable
implements ITickable,
IInventory {
    private ItemStack[] chestContents = new ItemStack[27];
    public boolean adjacentChestChecked;
    public TileEntityChest adjacentChestZNeg;
    public TileEntityChest adjacentChestXPos;
    public TileEntityChest adjacentChestXNeg;
    public TileEntityChest adjacentChestZPos;
    public float lidAngle;
    public float prevLidAngle;
    public int numPlayersUsing;
    private int ticksSinceSync;
    private int cachedChestType;
    private String customName;

    public TileEntityChest() {
        this.cachedChestType = -1;
    }

    public TileEntityChest(int n) {
        this.cachedChestType = n;
    }

    @Override
    public int getSizeInventory() {
        return 27;
    }

    @Override
    public ItemStack getStackInSlot(int n) {
        return this.chestContents[n];
    }

    @Override
    public ItemStack decrStackSize(int n3, int n2) {
        if (this.chestContents[n3] != null) {
            int n3;
            if (this.chestContents[n3].stackSize <= n2) {
                ItemStack itemStack = this.chestContents[n3];
                this.chestContents[n3] = null;
                this.markDirty();
                return itemStack;
            }
            ItemStack \u26032 = this.chestContents[n3].splitStack(n2);
            if (this.chestContents[n3].stackSize == 0) {
                this.chestContents[n3] = null;
            }
            this.markDirty();
            return \u26032;
        }
        return null;
    }

    @Override
    public ItemStack removeStackFromSlot(int n) {
        if (this.chestContents[n] != null) {
            ItemStack itemStack = this.chestContents[n];
            this.chestContents[n] = null;
            return itemStack;
        }
        return null;
    }

    @Override
    public void setInventorySlotContents(int n, ItemStack itemStack) {
        this.chestContents[n] = itemStack;
        if (itemStack != null && itemStack.stackSize > this.getInventoryStackLimit()) {
            itemStack.stackSize = this.getInventoryStackLimit();
        }
        this.markDirty();
    }

    @Override
    public String getName() {
        return this.hasCustomName() ? this.customName : "container.chest";
    }

    @Override
    public boolean hasCustomName() {
        return this.customName != null && this.customName.length() > 0;
    }

    public void setCustomName(String string) {
        this.customName = string;
    }

    @Override
    public void readFromNBT(NBTTagCompound nBTTagCompound) {
        super.readFromNBT(nBTTagCompound);
        NBTTagList nBTTagList = nBTTagCompound.getTagList("Items", 10);
        this.chestContents = new ItemStack[this.getSizeInventory()];
        if (nBTTagCompound.hasKey("CustomName", 8)) {
            this.customName = nBTTagCompound.getString("CustomName");
        }
        for (int i = 0; i < nBTTagList.tagCount(); ++i) {
            NBTTagCompound nBTTagCompound2 = nBTTagList.getCompoundTagAt(i);
            int \u26032 = nBTTagCompound2.getByte("Slot") & 0xFF;
            if (\u26032 < 0 || \u26032 >= this.chestContents.length) continue;
            this.chestContents[\u26032] = ItemStack.loadItemStackFromNBT(nBTTagCompound2);
        }
    }

    @Override
    public void writeToNBT(NBTTagCompound nBTTagCompound2) {
        NBTTagCompound nBTTagCompound2;
        super.writeToNBT(nBTTagCompound2);
        NBTTagList nBTTagList = new NBTTagList();
        for (int i = 0; i < this.chestContents.length; ++i) {
            if (this.chestContents[i] == null) continue;
            NBTTagCompound nBTTagCompound3 = new NBTTagCompound();
            nBTTagCompound3.setByte("Slot", (byte)i);
            this.chestContents[i].writeToNBT(nBTTagCompound3);
            nBTTagList.appendTag(nBTTagCompound3);
        }
        nBTTagCompound2.setTag("Items", nBTTagList);
        if (this.hasCustomName()) {
            nBTTagCompound2.setString("CustomName", this.customName);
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
    public void updateContainingBlockInfo() {
        super.updateContainingBlockInfo();
        this.adjacentChestChecked = false;
    }

    private void func_174910_a(TileEntityChest tileEntityChest, EnumFacing enumFacing) {
        if (tileEntityChest.isInvalid()) {
            this.adjacentChestChecked = false;
        } else if (this.adjacentChestChecked) {
            switch (enumFacing) {
                case NORTH: {
                    if (this.adjacentChestZNeg == tileEntityChest) break;
                    this.adjacentChestChecked = false;
                    break;
                }
                case SOUTH: {
                    if (this.adjacentChestZPos == tileEntityChest) break;
                    this.adjacentChestChecked = false;
                    break;
                }
                case EAST: {
                    if (this.adjacentChestXPos == tileEntityChest) break;
                    this.adjacentChestChecked = false;
                    break;
                }
                case WEST: {
                    if (this.adjacentChestXNeg == tileEntityChest) break;
                    this.adjacentChestChecked = false;
                }
            }
        }
    }

    public void checkForAdjacentChests() {
        if (this.adjacentChestChecked) {
            return;
        }
        this.adjacentChestChecked = true;
        this.adjacentChestXNeg = this.getAdjacentChest(EnumFacing.WEST);
        this.adjacentChestXPos = this.getAdjacentChest(EnumFacing.EAST);
        this.adjacentChestZNeg = this.getAdjacentChest(EnumFacing.NORTH);
        this.adjacentChestZPos = this.getAdjacentChest(EnumFacing.SOUTH);
    }

    protected TileEntityChest getAdjacentChest(EnumFacing enumFacing) {
        BlockPos blockPos = this.pos.offset(enumFacing);
        if (this.isChestAt(blockPos) && (\u2603 = this.worldObj.getTileEntity(blockPos)) instanceof TileEntityChest) {
            TileEntityChest tileEntityChest = (TileEntityChest)\u2603;
            tileEntityChest.func_174910_a(this, enumFacing.getOpposite());
            return tileEntityChest;
        }
        return null;
    }

    private boolean isChestAt(BlockPos blockPos) {
        if (this.worldObj == null) {
            return false;
        }
        Block block = this.worldObj.getBlockState(blockPos).getBlock();
        return block instanceof BlockChest && ((BlockChest)block).chestType == this.getChestType();
    }

    @Override
    public void update() {
        float f;
        this.checkForAdjacentChests();
        int n = this.pos.getX();
        \u2603 = this.pos.getY();
        \u2603 = this.pos.getZ();
        ++this.ticksSinceSync;
        if (!this.worldObj.isRemote && this.numPlayersUsing != 0 && (this.ticksSinceSync + n + \u2603 + \u2603) % 200 == 0) {
            this.numPlayersUsing = 0;
            f = 5.0f;
            List<EntityPlayer> \u26032 = this.worldObj.getEntitiesWithinAABB(EntityPlayer.class, new AxisAlignedBB((float)n - f, (float)\u2603 - f, (float)\u2603 - f, (float)(n + 1) + f, (float)(\u2603 + 1) + f, (float)(\u2603 + 1) + f));
            for (EntityPlayer entityPlayer : \u26032) {
                if (!(entityPlayer.openContainer instanceof ContainerChest) || (\u2603 = ((ContainerChest)entityPlayer.openContainer).getLowerChestInventory()) != this && (!(\u2603 instanceof InventoryLargeChest) || !((InventoryLargeChest)\u2603).isPartOfLargeChest(this))) continue;
                ++this.numPlayersUsing;
            }
        }
        this.prevLidAngle = this.lidAngle;
        f = 0.1f;
        if (this.numPlayersUsing > 0 && this.lidAngle == 0.0f && this.adjacentChestZNeg == null && this.adjacentChestXNeg == null) {
            double d = (double)n + 0.5;
            \u2603 = (double)\u2603 + 0.5;
            if (this.adjacentChestZPos != null) {
                \u2603 += 0.5;
            }
            if (this.adjacentChestXPos != null) {
                d += 0.5;
            }
            this.worldObj.playSoundEffect(d, (double)\u2603 + 0.5, \u2603, "random.chestopen", 0.5f, this.worldObj.rand.nextFloat() * 0.1f + 0.9f);
        }
        if (this.numPlayersUsing == 0 && this.lidAngle > 0.0f || this.numPlayersUsing > 0 && this.lidAngle < 1.0f) {
            float f2 = this.lidAngle;
            this.lidAngle = this.numPlayersUsing > 0 ? (this.lidAngle += f) : (this.lidAngle -= f);
            if (this.lidAngle > 1.0f) {
                this.lidAngle = 1.0f;
            }
            if (this.lidAngle < (\u2603 = 0.5f) && f2 >= \u2603 && this.adjacentChestZNeg == null && this.adjacentChestXNeg == null) {
                double d = (double)n + 0.5;
                \u2603 = (double)\u2603 + 0.5;
                if (this.adjacentChestZPos != null) {
                    \u2603 += 0.5;
                }
                if (this.adjacentChestXPos != null) {
                    d += 0.5;
                }
                this.worldObj.playSoundEffect(d, (double)\u2603 + 0.5, \u2603, "random.chestclosed", 0.5f, this.worldObj.rand.nextFloat() * 0.1f + 0.9f);
            }
            if (this.lidAngle < 0.0f) {
                this.lidAngle = 0.0f;
            }
        }
    }

    @Override
    public boolean receiveClientEvent(int n, int n2) {
        if (n == 1) {
            this.numPlayersUsing = n2;
            return true;
        }
        return super.receiveClientEvent(n, n2);
    }

    @Override
    public void openInventory(EntityPlayer entityPlayer) {
        if (!entityPlayer.isSpectator()) {
            if (this.numPlayersUsing < 0) {
                this.numPlayersUsing = 0;
            }
            ++this.numPlayersUsing;
            this.worldObj.addBlockEvent(this.pos, this.getBlockType(), 1, this.numPlayersUsing);
            this.worldObj.notifyNeighborsOfStateChange(this.pos, this.getBlockType());
            this.worldObj.notifyNeighborsOfStateChange(this.pos.down(), this.getBlockType());
        }
    }

    @Override
    public void closeInventory(EntityPlayer entityPlayer) {
        if (!entityPlayer.isSpectator() && this.getBlockType() instanceof BlockChest) {
            --this.numPlayersUsing;
            this.worldObj.addBlockEvent(this.pos, this.getBlockType(), 1, this.numPlayersUsing);
            this.worldObj.notifyNeighborsOfStateChange(this.pos, this.getBlockType());
            this.worldObj.notifyNeighborsOfStateChange(this.pos.down(), this.getBlockType());
        }
    }

    @Override
    public boolean isItemValidForSlot(int n, ItemStack itemStack) {
        return true;
    }

    @Override
    public void invalidate() {
        super.invalidate();
        this.updateContainingBlockInfo();
        this.checkForAdjacentChests();
    }

    public int getChestType() {
        if (this.cachedChestType == -1) {
            if (this.worldObj != null && this.getBlockType() instanceof BlockChest) {
                this.cachedChestType = ((BlockChest)this.getBlockType()).chestType;
            } else {
                return 0;
            }
        }
        return this.cachedChestType;
    }

    @Override
    public String getGuiID() {
        return "minecraft:chest";
    }

    @Override
    public Container createContainer(InventoryPlayer inventoryPlayer, EntityPlayer entityPlayer) {
        return new ContainerChest(inventoryPlayer, this, entityPlayer);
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
        for (int i = 0; i < this.chestContents.length; ++i) {
            this.chestContents[i] = null;
        }
    }
}

