/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.inventory;

import java.util.Random;
import net.minecraft.entity.Entity;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.inventory.IInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.BlockPos;
import net.minecraft.world.World;

public class InventoryHelper {
    private static final Random RANDOM = new Random();

    public static void dropInventoryItems(World world, BlockPos blockPos, IInventory iInventory) {
        InventoryHelper.dropInventoryItems(world, blockPos.getX(), blockPos.getY(), blockPos.getZ(), iInventory);
    }

    public static void dropInventoryItems(World world, Entity entity, IInventory iInventory) {
        InventoryHelper.dropInventoryItems(world, entity.posX, entity.posY, entity.posZ, iInventory);
    }

    private static void dropInventoryItems(World world, double d, double d2, double d3, IInventory iInventory) {
        for (int i = 0; i < iInventory.getSizeInventory(); ++i) {
            ItemStack itemStack = iInventory.getStackInSlot(i);
            if (itemStack == null) continue;
            InventoryHelper.spawnItemStack(world, d, d2, d3, itemStack);
        }
    }

    private static void spawnItemStack(World world, double d, double d2, double d3, ItemStack itemStack) {
        float f = RANDOM.nextFloat() * 0.8f + 0.1f;
        \u2603 = RANDOM.nextFloat() * 0.8f + 0.1f;
        \u2603 = RANDOM.nextFloat() * 0.8f + 0.1f;
        while (itemStack.stackSize > 0) {
            int n = RANDOM.nextInt(21) + 10;
            if (n > itemStack.stackSize) {
                n = itemStack.stackSize;
            }
            itemStack.stackSize -= n;
            EntityItem \u26032 = new EntityItem(world, d + (double)f, d2 + (double)\u2603, d3 + (double)\u2603, new ItemStack(itemStack.getItem(), n, itemStack.getMetadata()));
            if (itemStack.hasTagCompound()) {
                \u26032.getEntityItem().setTagCompound((NBTTagCompound)itemStack.getTagCompound().copy());
            }
            float \u26033 = 0.05f;
            \u26032.motionX = RANDOM.nextGaussian() * (double)\u26033;
            \u26032.motionY = RANDOM.nextGaussian() * (double)\u26033 + (double)0.2f;
            \u26032.motionZ = RANDOM.nextGaussian() * (double)\u26033;
            world.spawnEntityInWorld(\u26032);
        }
    }
}

