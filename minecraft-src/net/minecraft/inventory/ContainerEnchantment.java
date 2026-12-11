/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.inventory;

import java.util.List;
import java.util.Random;
import net.minecraft.enchantment.EnchantmentData;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.ICrafting;
import net.minecraft.inventory.IInventory;
import net.minecraft.inventory.InventoryBasic;
import net.minecraft.inventory.Slot;
import net.minecraft.item.EnumDyeColor;
import net.minecraft.item.ItemStack;
import net.minecraft.stats.StatList;
import net.minecraft.util.BlockPos;
import net.minecraft.world.World;

public class ContainerEnchantment
extends Container {
    public IInventory tableInventory = new InventoryBasic("Enchant", true, 2){

        @Override
        public int getInventoryStackLimit() {
            return 64;
        }

        @Override
        public void markDirty() {
            super.markDirty();
            ContainerEnchantment.this.onCraftMatrixChanged(this);
        }
    };
    private World worldPointer;
    private BlockPos position;
    private Random rand = new Random();
    public int xpSeed;
    public int[] enchantLevels = new int[3];
    public int[] enchantmentIds = new int[]{-1, -1, -1};

    public ContainerEnchantment(InventoryPlayer inventoryPlayer, World world) {
        this(inventoryPlayer, world, BlockPos.ORIGIN);
    }

    public ContainerEnchantment(InventoryPlayer inventoryPlayer, World world, BlockPos blockPos) {
        int n;
        this.worldPointer = world;
        this.position = blockPos;
        this.xpSeed = inventoryPlayer.player.getXPSeed();
        this.addSlotToContainer(new Slot(this.tableInventory, 0, 15, 47){

            @Override
            public boolean isItemValid(ItemStack itemStack) {
                return true;
            }

            @Override
            public int getSlotStackLimit() {
                return 1;
            }
        });
        this.addSlotToContainer(new Slot(this.tableInventory, 1, 35, 47){

            @Override
            public boolean isItemValid(ItemStack itemStack) {
                return itemStack.getItem() == Items.dye && EnumDyeColor.byDyeDamage(itemStack.getMetadata()) == EnumDyeColor.BLUE;
            }
        });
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
        iCrafting.sendProgressBarUpdate(this, 0, this.enchantLevels[0]);
        iCrafting.sendProgressBarUpdate(this, 1, this.enchantLevels[1]);
        iCrafting.sendProgressBarUpdate(this, 2, this.enchantLevels[2]);
        iCrafting.sendProgressBarUpdate(this, 3, this.xpSeed & 0xFFFFFFF0);
        iCrafting.sendProgressBarUpdate(this, 4, this.enchantmentIds[0]);
        iCrafting.sendProgressBarUpdate(this, 5, this.enchantmentIds[1]);
        iCrafting.sendProgressBarUpdate(this, 6, this.enchantmentIds[2]);
    }

    @Override
    public void detectAndSendChanges() {
        super.detectAndSendChanges();
        for (int i = 0; i < this.crafters.size(); ++i) {
            ICrafting iCrafting = (ICrafting)this.crafters.get(i);
            iCrafting.sendProgressBarUpdate(this, 0, this.enchantLevels[0]);
            iCrafting.sendProgressBarUpdate(this, 1, this.enchantLevels[1]);
            iCrafting.sendProgressBarUpdate(this, 2, this.enchantLevels[2]);
            iCrafting.sendProgressBarUpdate(this, 3, this.xpSeed & 0xFFFFFFF0);
            iCrafting.sendProgressBarUpdate(this, 4, this.enchantmentIds[0]);
            iCrafting.sendProgressBarUpdate(this, 5, this.enchantmentIds[1]);
            iCrafting.sendProgressBarUpdate(this, 6, this.enchantmentIds[2]);
        }
    }

    @Override
    public void updateProgressBar(int n, int n2) {
        if (n >= 0 && n <= 2) {
            this.enchantLevels[n] = n2;
        } else if (n == 3) {
            this.xpSeed = n2;
        } else if (n >= 4 && n <= 6) {
            this.enchantmentIds[n - 4] = n2;
        } else {
            super.updateProgressBar(n, n2);
        }
    }

    @Override
    public void onCraftMatrixChanged(IInventory iInventory) {
        if (iInventory == this.tableInventory) {
            ItemStack itemStack = iInventory.getStackInSlot(0);
            if (itemStack == null || !itemStack.isItemEnchantable()) {
                for (int i = 0; i < 3; ++i) {
                    this.enchantLevels[i] = 0;
                    this.enchantmentIds[i] = -1;
                }
            } else if (!this.worldPointer.isRemote) {
                int n = 0;
                for (\u2603 = -1; \u2603 <= 1; ++\u2603) {
                    for (\u2603 = -1; \u2603 <= 1; ++\u2603) {
                        if (\u2603 == 0 && \u2603 == 0 || !this.worldPointer.isAirBlock(this.position.add(\u2603, 0, \u2603)) || !this.worldPointer.isAirBlock(this.position.add(\u2603, 1, \u2603))) continue;
                        if (this.worldPointer.getBlockState(this.position.add(\u2603 * 2, 0, \u2603 * 2)).getBlock() == Blocks.bookshelf) {
                            ++n;
                        }
                        if (this.worldPointer.getBlockState(this.position.add(\u2603 * 2, 1, \u2603 * 2)).getBlock() == Blocks.bookshelf) {
                            ++n;
                        }
                        if (\u2603 == 0 || \u2603 == 0) continue;
                        if (this.worldPointer.getBlockState(this.position.add(\u2603 * 2, 0, \u2603)).getBlock() == Blocks.bookshelf) {
                            ++n;
                        }
                        if (this.worldPointer.getBlockState(this.position.add(\u2603 * 2, 1, \u2603)).getBlock() == Blocks.bookshelf) {
                            ++n;
                        }
                        if (this.worldPointer.getBlockState(this.position.add(\u2603, 0, \u2603 * 2)).getBlock() == Blocks.bookshelf) {
                            ++n;
                        }
                        if (this.worldPointer.getBlockState(this.position.add(\u2603, 1, \u2603 * 2)).getBlock() != Blocks.bookshelf) continue;
                        ++n;
                    }
                }
                this.rand.setSeed(this.xpSeed);
                for (\u2603 = 0; \u2603 < 3; ++\u2603) {
                    this.enchantLevels[\u2603] = EnchantmentHelper.calcItemStackEnchantability(this.rand, \u2603, n, itemStack);
                    this.enchantmentIds[\u2603] = -1;
                    if (this.enchantLevels[\u2603] >= \u2603 + 1) continue;
                    this.enchantLevels[\u2603] = 0;
                }
                for (\u2603 = 0; \u2603 < 3; ++\u2603) {
                    if (this.enchantLevels[\u2603] <= 0 || (\u2603 = this.func_178148_a(itemStack, \u2603, this.enchantLevels[\u2603])) == null || \u2603.isEmpty()) continue;
                    EnchantmentData enchantmentData = \u2603.get(this.rand.nextInt(\u2603.size()));
                    this.enchantmentIds[\u2603] = enchantmentData.enchantmentobj.effectId | enchantmentData.enchantmentLevel << 8;
                }
                this.detectAndSendChanges();
            }
        }
    }

    @Override
    public boolean enchantItem(EntityPlayer entityPlayer2, int n) {
        ItemStack itemStack = this.tableInventory.getStackInSlot(0);
        \u2603 = this.tableInventory.getStackInSlot(1);
        int \u26032 = n + 1;
        if (!(\u2603 != null && \u2603.stackSize >= \u26032 || entityPlayer2.capabilities.isCreativeMode)) {
            return false;
        }
        if (this.enchantLevels[n] > 0 && itemStack != null && (entityPlayer2.experienceLevel >= \u26032 && entityPlayer2.experienceLevel >= this.enchantLevels[n] || entityPlayer2.capabilities.isCreativeMode)) {
            if (!this.worldPointer.isRemote) {
                List<EnchantmentData> list = this.func_178148_a(itemStack, n, this.enchantLevels[n]);
                boolean bl = \u2603 = itemStack.getItem() == Items.book;
                if (list != null) {
                    EntityPlayer entityPlayer2;
                    entityPlayer2.removeExperienceLevel(\u26032);
                    if (\u2603) {
                        itemStack.setItem(Items.enchanted_book);
                    }
                    for (int i = 0; i < list.size(); ++i) {
                        EnchantmentData enchantmentData = list.get(i);
                        if (\u2603) {
                            Items.enchanted_book.addEnchantment(itemStack, enchantmentData);
                            continue;
                        }
                        itemStack.addEnchantment(enchantmentData.enchantmentobj, enchantmentData.enchantmentLevel);
                    }
                    if (!entityPlayer2.capabilities.isCreativeMode) {
                        \u2603.stackSize -= \u26032;
                        if (\u2603.stackSize <= 0) {
                            this.tableInventory.setInventorySlotContents(1, null);
                        }
                    }
                    entityPlayer2.triggerAchievement(StatList.field_181739_W);
                    this.tableInventory.markDirty();
                    this.xpSeed = entityPlayer2.getXPSeed();
                    this.onCraftMatrixChanged(this.tableInventory);
                }
            }
            return true;
        }
        return false;
    }

    private List<EnchantmentData> func_178148_a(ItemStack itemStack, int n, int n2) {
        this.rand.setSeed(this.xpSeed + n);
        List<EnchantmentData> list = EnchantmentHelper.buildEnchantmentList(this.rand, itemStack, n2);
        if (itemStack.getItem() == Items.book && list != null && list.size() > 1) {
            list.remove(this.rand.nextInt(list.size()));
        }
        return list;
    }

    public int getLapisAmount() {
        ItemStack itemStack = this.tableInventory.getStackInSlot(1);
        if (itemStack == null) {
            return 0;
        }
        return itemStack.stackSize;
    }

    @Override
    public void onContainerClosed(EntityPlayer entityPlayer) {
        super.onContainerClosed(entityPlayer);
        if (this.worldPointer.isRemote) {
            return;
        }
        for (int i = 0; i < this.tableInventory.getSizeInventory(); ++i) {
            ItemStack itemStack = this.tableInventory.removeStackFromSlot(i);
            if (itemStack == null) continue;
            entityPlayer.dropPlayerItemWithRandomChoice(itemStack, false);
        }
    }

    @Override
    public boolean canInteractWith(EntityPlayer entityPlayer) {
        if (this.worldPointer.getBlockState(this.position).getBlock() != Blocks.enchanting_table) {
            return false;
        }
        return !(entityPlayer.getDistanceSq((double)this.position.getX() + 0.5, (double)this.position.getY() + 0.5, (double)this.position.getZ() + 0.5) > 64.0);
    }

    @Override
    public ItemStack transferStackInSlot(EntityPlayer entityPlayer, int n) {
        ItemStack itemStack = null;
        Slot \u26032 = (Slot)this.inventorySlots.get(n);
        if (\u26032 != null && \u26032.getHasStack()) {
            \u2603 = \u26032.getStack();
            itemStack = \u2603.copy();
            if (n == 0) {
                if (!this.mergeItemStack(\u2603, 2, 38, true)) {
                    return null;
                }
            } else if (n == 1) {
                if (!this.mergeItemStack(\u2603, 2, 38, true)) {
                    return null;
                }
            } else if (\u2603.getItem() == Items.dye && EnumDyeColor.byDyeDamage(\u2603.getMetadata()) == EnumDyeColor.BLUE) {
                if (!this.mergeItemStack(\u2603, 1, 2, true)) {
                    return null;
                }
            } else if (!((Slot)this.inventorySlots.get(0)).getHasStack() && ((Slot)this.inventorySlots.get(0)).isItemValid(\u2603)) {
                if (\u2603.hasTagCompound() && \u2603.stackSize == 1) {
                    ((Slot)this.inventorySlots.get(0)).putStack(\u2603.copy());
                    \u2603.stackSize = 0;
                } else if (\u2603.stackSize >= 1) {
                    ((Slot)this.inventorySlots.get(0)).putStack(new ItemStack(\u2603.getItem(), 1, \u2603.getMetadata()));
                    --\u2603.stackSize;
                }
            } else {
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
}

