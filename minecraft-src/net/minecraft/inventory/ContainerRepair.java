/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.apache.commons.lang3.StringUtils
 *  org.apache.logging.log4j.LogManager
 *  org.apache.logging.log4j.Logger
 */
package net.minecraft.inventory;

import java.util.Map;
import net.minecraft.block.BlockAnvil;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.ICrafting;
import net.minecraft.inventory.IInventory;
import net.minecraft.inventory.InventoryBasic;
import net.minecraft.inventory.InventoryCraftResult;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;
import net.minecraft.util.BlockPos;
import net.minecraft.world.World;
import org.apache.commons.lang3.StringUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class ContainerRepair
extends Container {
    private static final Logger logger = LogManager.getLogger();
    private IInventory outputSlot = new InventoryCraftResult();
    private IInventory inputSlots = new InventoryBasic("Repair", true, 2){

        @Override
        public void markDirty() {
            super.markDirty();
            ContainerRepair.this.onCraftMatrixChanged(this);
        }
    };
    private World theWorld;
    private BlockPos selfPosition;
    public int maximumCost;
    private int materialCost;
    private String repairedItemName;
    private final EntityPlayer thePlayer;

    public ContainerRepair(InventoryPlayer inventoryPlayer, World world, EntityPlayer entityPlayer) {
        this(inventoryPlayer, world, BlockPos.ORIGIN, entityPlayer);
    }

    public ContainerRepair(InventoryPlayer inventoryPlayer, final World world, final BlockPos blockPos, EntityPlayer entityPlayer) {
        int n;
        this.selfPosition = blockPos;
        this.theWorld = world;
        this.thePlayer = entityPlayer;
        this.addSlotToContainer(new Slot(this.inputSlots, 0, 27, 47));
        this.addSlotToContainer(new Slot(this.inputSlots, 1, 76, 47));
        this.addSlotToContainer(new Slot(this.outputSlot, 2, 134, 47){

            @Override
            public boolean isItemValid(ItemStack itemStack) {
                return false;
            }

            @Override
            public boolean canTakeStack(EntityPlayer entityPlayer) {
                return (entityPlayer.capabilities.isCreativeMode || entityPlayer.experienceLevel >= ContainerRepair.this.maximumCost) && ContainerRepair.this.maximumCost > 0 && this.getHasStack();
            }

            @Override
            public void onPickupFromSlot(EntityPlayer entityPlayer, ItemStack itemStack) {
                Object object;
                if (!entityPlayer.capabilities.isCreativeMode) {
                    entityPlayer.addExperienceLevel(-ContainerRepair.this.maximumCost);
                }
                ContainerRepair.this.inputSlots.setInventorySlotContents(0, null);
                if (ContainerRepair.this.materialCost > 0) {
                    object = ContainerRepair.this.inputSlots.getStackInSlot(1);
                    if (object != null && ((ItemStack)object).stackSize > ContainerRepair.this.materialCost) {
                        ((ItemStack)object).stackSize -= ContainerRepair.this.materialCost;
                        ContainerRepair.this.inputSlots.setInventorySlotContents(1, (ItemStack)object);
                    } else {
                        ContainerRepair.this.inputSlots.setInventorySlotContents(1, null);
                    }
                } else {
                    ContainerRepair.this.inputSlots.setInventorySlotContents(1, null);
                }
                ContainerRepair.this.maximumCost = 0;
                object = world.getBlockState(blockPos);
                if (!entityPlayer.capabilities.isCreativeMode && !world.isRemote && object.getBlock() == Blocks.anvil && entityPlayer.getRNG().nextFloat() < 0.12f) {
                    int n = object.getValue(BlockAnvil.DAMAGE);
                    if (++n > 2) {
                        world.setBlockToAir(blockPos);
                        world.playAuxSFX(1020, blockPos, 0);
                    } else {
                        world.setBlockState(blockPos, object.withProperty(BlockAnvil.DAMAGE, n), 2);
                        world.playAuxSFX(1021, blockPos, 0);
                    }
                } else if (!world.isRemote) {
                    world.playAuxSFX(1021, blockPos, 0);
                }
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
    public void onCraftMatrixChanged(IInventory iInventory) {
        super.onCraftMatrixChanged(iInventory);
        if (iInventory == this.inputSlots) {
            this.updateRepairOutput();
        }
    }

    public void updateRepairOutput() {
        int n;
        boolean bl = false;
        \u2603 = true;
        \u2603 = true;
        \u2603 = true;
        int \u26032 = 2;
        \u2603 = true;
        \u2603 = true;
        ItemStack \u26033 = this.inputSlots.getStackInSlot(0);
        this.maximumCost = 1;
        int \u26034 = 0;
        int \u26035 = 0;
        int \u26036 = 0;
        if (\u26033 == null) {
            this.outputSlot.setInventorySlotContents(0, null);
            this.maximumCost = 0;
            return;
        }
        ItemStack \u26037 = \u26033.copy();
        ItemStack \u26038 = this.inputSlots.getStackInSlot(1);
        Map<Integer, Integer> \u26039 = EnchantmentHelper.getEnchantments(\u26037);
        bl3 = false;
        \u26035 += \u26033.getRepairCost() + (\u26038 == null ? 0 : \u26038.getRepairCost());
        this.materialCost = 0;
        if (\u26038 != null) {
            boolean bl2 = bl3 = \u26038.getItem() == Items.enchanted_book && Items.enchanted_book.getEnchantments(\u26038).tagCount() > 0;
            if (\u26037.isItemStackDamageable() && \u26037.getItem().getIsRepairable(\u26033, \u26038)) {
                n = Math.min(\u26037.getItemDamage(), \u26037.getMaxDamage() / 4);
                if (n <= 0) {
                    this.outputSlot.setInventorySlotContents(0, null);
                    this.maximumCost = 0;
                    return;
                }
                for (\u2603 = 0; n > 0 && \u2603 < \u26038.stackSize; ++\u2603) {
                    \u2603 = \u26037.getItemDamage() - n;
                    \u26037.setItemDamage(\u2603);
                    ++\u26034;
                    n = Math.min(\u26037.getItemDamage(), \u26037.getMaxDamage() / 4);
                }
                this.materialCost = \u2603;
            } else {
                boolean bl3;
                if (!(bl3 || \u26037.getItem() == \u26038.getItem() && \u26037.isItemStackDamageable())) {
                    this.outputSlot.setInventorySlotContents(0, null);
                    this.maximumCost = 0;
                    return;
                }
                if (\u26037.isItemStackDamageable() && !bl3) {
                    int n2 = \u26033.getMaxDamage() - \u26033.getItemDamage();
                    \u2603 = \u26038.getMaxDamage() - \u26038.getItemDamage();
                    n3 = \u2603 + \u26037.getMaxDamage() * 12 / 100;
                    \u2603 = n2 + n3;
                    \u260310 = \u26037.getMaxDamage() - \u2603;
                    if (\u260310 < 0) {
                        \u260310 = 0;
                    }
                    if (\u260310 < \u26037.getMetadata()) {
                        \u26037.setItemDamage(\u260310);
                        \u26034 += 2;
                    }
                }
                Map<Integer, Integer> map = EnchantmentHelper.getEnchantments(\u26038);
                for (int n3 : map.keySet()) {
                    Enchantment enchantment = Enchantment.getEnchantmentById(n3);
                    if (enchantment == null) continue;
                    int \u260310 = \u26039.containsKey(n3) ? \u26039.get(n3) : 0;
                    int \u260311 = map.get(n3);
                    \u260311 = \u260310 == \u260311 ? ++\u260311 : Math.max(\u260311, \u260310);
                    boolean \u260312 = enchantment.canApply(\u26033);
                    if (this.thePlayer.capabilities.isCreativeMode || \u26033.getItem() == Items.enchanted_book) {
                        \u260312 = true;
                    }
                    for (int n4 : \u26039.keySet()) {
                        if (n4 == n3 || enchantment.canApplyTogether(Enchantment.getEnchantmentById(n4))) continue;
                        \u260312 = false;
                        ++\u26034;
                    }
                    if (!\u260312) continue;
                    if (\u260311 > enchantment.getMaxLevel()) {
                        \u260311 = enchantment.getMaxLevel();
                    }
                    \u26039.put(n3, \u260311);
                    int \u260313 = 0;
                    switch (enchantment.getWeight()) {
                        case 10: {
                            \u260313 = 1;
                            break;
                        }
                        case 5: {
                            \u260313 = 2;
                            break;
                        }
                        case 2: {
                            \u260313 = 4;
                            break;
                        }
                        case 1: {
                            \u260313 = 8;
                        }
                    }
                    if (bl3) {
                        \u260313 = Math.max(1, \u260313 / 2);
                    }
                    \u26034 += \u260313 * \u260311;
                }
            }
        }
        if (StringUtils.isBlank((CharSequence)this.repairedItemName)) {
            if (\u26033.hasDisplayName()) {
                \u26036 = 1;
                \u26034 += \u26036;
                \u26037.clearCustomName();
            }
        } else if (!this.repairedItemName.equals(\u26033.getDisplayName())) {
            \u26036 = 1;
            \u26034 += \u26036;
            \u26037.setStackDisplayName(this.repairedItemName);
        }
        this.maximumCost = \u26035 + \u26034;
        if (\u26034 <= 0) {
            \u26037 = null;
        }
        if (\u26036 == \u26034 && \u26036 > 0 && this.maximumCost >= 40) {
            this.maximumCost = 39;
        }
        if (this.maximumCost >= 40 && !this.thePlayer.capabilities.isCreativeMode) {
            \u26037 = null;
        }
        if (\u26037 != null) {
            n = \u26037.getRepairCost();
            if (\u26038 != null && n < \u26038.getRepairCost()) {
                n = \u26038.getRepairCost();
            }
            n = n * 2 + 1;
            \u26037.setRepairCost(n);
            EnchantmentHelper.setEnchantments(\u26039, \u26037);
        }
        this.outputSlot.setInventorySlotContents(0, \u26037);
        this.detectAndSendChanges();
    }

    @Override
    public void onCraftGuiOpened(ICrafting iCrafting) {
        super.onCraftGuiOpened(iCrafting);
        iCrafting.sendProgressBarUpdate(this, 0, this.maximumCost);
    }

    @Override
    public void updateProgressBar(int n, int n2) {
        if (n == 0) {
            this.maximumCost = n2;
        }
    }

    @Override
    public void onContainerClosed(EntityPlayer entityPlayer) {
        super.onContainerClosed(entityPlayer);
        if (this.theWorld.isRemote) {
            return;
        }
        for (int i = 0; i < this.inputSlots.getSizeInventory(); ++i) {
            ItemStack itemStack = this.inputSlots.removeStackFromSlot(i);
            if (itemStack == null) continue;
            entityPlayer.dropPlayerItemWithRandomChoice(itemStack, false);
        }
    }

    @Override
    public boolean canInteractWith(EntityPlayer entityPlayer) {
        if (this.theWorld.getBlockState(this.selfPosition).getBlock() != Blocks.anvil) {
            return false;
        }
        return !(entityPlayer.getDistanceSq((double)this.selfPosition.getX() + 0.5, (double)this.selfPosition.getY() + 0.5, (double)this.selfPosition.getZ() + 0.5) > 64.0);
    }

    @Override
    public ItemStack transferStackInSlot(EntityPlayer entityPlayer, int n) {
        ItemStack itemStack = null;
        Slot \u26032 = (Slot)this.inventorySlots.get(n);
        if (\u26032 != null && \u26032.getHasStack()) {
            \u2603 = \u26032.getStack();
            itemStack = \u2603.copy();
            if (n == 2) {
                if (!this.mergeItemStack(\u2603, 3, 39, true)) {
                    return null;
                }
                \u26032.onSlotChange(\u2603, itemStack);
            } else if (n == 0 || n == 1 ? !this.mergeItemStack(\u2603, 3, 39, false) : n >= 3 && n < 39 && !this.mergeItemStack(\u2603, 0, 2, false)) {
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

    public void updateItemName(String string) {
        this.repairedItemName = string;
        if (this.getSlot(2).getHasStack()) {
            ItemStack itemStack = this.getSlot(2).getStack();
            if (StringUtils.isBlank((CharSequence)string)) {
                itemStack.clearCustomName();
            } else {
                itemStack.setStackDisplayName(this.repairedItemName);
            }
        }
        this.updateRepairOutput();
    }
}

