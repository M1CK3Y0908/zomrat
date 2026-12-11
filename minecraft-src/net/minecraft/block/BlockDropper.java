/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.block;

import net.minecraft.block.BlockDispenser;
import net.minecraft.block.BlockSourceImpl;
import net.minecraft.dispenser.BehaviorDefaultDispenseItem;
import net.minecraft.dispenser.IBehaviorDispenseItem;
import net.minecraft.inventory.IInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.tileentity.TileEntityDispenser;
import net.minecraft.tileentity.TileEntityDropper;
import net.minecraft.tileentity.TileEntityHopper;
import net.minecraft.util.BlockPos;
import net.minecraft.util.EnumFacing;
import net.minecraft.world.World;

public class BlockDropper
extends BlockDispenser {
    private final IBehaviorDispenseItem dropBehavior = new BehaviorDefaultDispenseItem();

    @Override
    protected IBehaviorDispenseItem getBehavior(ItemStack itemStack) {
        return this.dropBehavior;
    }

    @Override
    public TileEntity createNewTileEntity(World world, int n) {
        return new TileEntityDropper();
    }

    @Override
    protected void dispense(World world, BlockPos blockPos) {
        ItemStack itemStack;
        BlockSourceImpl blockSourceImpl = new BlockSourceImpl(world, blockPos);
        TileEntityDispenser \u26032 = (TileEntityDispenser)blockSourceImpl.getBlockTileEntity();
        if (\u26032 == null) {
            return;
        }
        int \u26033 = \u26032.getDispenseSlot();
        if (\u26033 < 0) {
            world.playAuxSFX(1001, blockPos, 0);
            return;
        }
        ItemStack \u26034 = \u26032.getStackInSlot(\u26033);
        if (\u26034 == null) {
            return;
        }
        EnumFacing \u26035 = world.getBlockState(blockPos).getValue(FACING);
        BlockPos \u26036 = blockPos.offset(\u26035);
        IInventory \u26037 = TileEntityHopper.getInventoryAtPosition(world, \u26036.getX(), \u26036.getY(), \u26036.getZ());
        if (\u26037 == null) {
            itemStack = this.dropBehavior.dispense(blockSourceImpl, \u26034);
            if (itemStack != null && itemStack.stackSize <= 0) {
                itemStack = null;
            }
        } else {
            itemStack = TileEntityHopper.putStackInInventoryAllSlots(\u26037, \u26034.copy().splitStack(1), \u26035.getOpposite());
            if (itemStack == null) {
                itemStack = \u26034.copy();
                if (--itemStack.stackSize <= 0) {
                    itemStack = null;
                }
            } else {
                itemStack = \u26034.copy();
            }
        }
        \u26032.setInventorySlotContents(\u26033, itemStack);
    }
}

