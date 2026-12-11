/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.dispenser;

import net.minecraft.block.BlockDispenser;
import net.minecraft.dispenser.IBehaviorDispenseItem;
import net.minecraft.dispenser.IBlockSource;
import net.minecraft.dispenser.IPosition;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumFacing;
import net.minecraft.world.World;

public class BehaviorDefaultDispenseItem
implements IBehaviorDispenseItem {
    @Override
    public final ItemStack dispense(IBlockSource iBlockSource, ItemStack itemStack) {
        \u2603 = this.dispenseStack(iBlockSource, itemStack);
        this.playDispenseSound(iBlockSource);
        this.spawnDispenseParticles(iBlockSource, BlockDispenser.getFacing(iBlockSource.getBlockMetadata()));
        return \u2603;
    }

    protected ItemStack dispenseStack(IBlockSource iBlockSource, ItemStack itemStack) {
        EnumFacing enumFacing = BlockDispenser.getFacing(iBlockSource.getBlockMetadata());
        IPosition \u26032 = BlockDispenser.getDispensePosition(iBlockSource);
        ItemStack \u26033 = itemStack.splitStack(1);
        BehaviorDefaultDispenseItem.doDispense(iBlockSource.getWorld(), \u26033, 6, enumFacing, \u26032);
        return itemStack;
    }

    public static void doDispense(World world, ItemStack itemStack, int n, EnumFacing enumFacing, IPosition iPosition) {
        double d = iPosition.getX();
        \u2603 = iPosition.getY();
        \u2603 = iPosition.getZ();
        \u2603 = enumFacing.getAxis() == EnumFacing.Axis.Y ? (\u2603 -= 0.125) : (\u2603 -= 0.15625);
        EntityItem \u26032 = new EntityItem(world, d, \u2603, \u2603, itemStack);
        \u2603 = world.rand.nextDouble() * 0.1 + 0.2;
        \u26032.motionX = (double)enumFacing.getFrontOffsetX() * \u2603;
        \u26032.motionY = 0.2f;
        \u26032.motionZ = (double)enumFacing.getFrontOffsetZ() * \u2603;
        \u26032.motionX += world.rand.nextGaussian() * (double)0.0075f * (double)n;
        \u26032.motionY += world.rand.nextGaussian() * (double)0.0075f * (double)n;
        \u26032.motionZ += world.rand.nextGaussian() * (double)0.0075f * (double)n;
        world.spawnEntityInWorld(\u26032);
    }

    protected void playDispenseSound(IBlockSource iBlockSource) {
        iBlockSource.getWorld().playAuxSFX(1000, iBlockSource.getBlockPos(), 0);
    }

    protected void spawnDispenseParticles(IBlockSource iBlockSource, EnumFacing enumFacing) {
        iBlockSource.getWorld().playAuxSFX(2000, iBlockSource.getBlockPos(), this.func_82488_a(enumFacing));
    }

    private int func_82488_a(EnumFacing enumFacing) {
        return enumFacing.getFrontOffsetX() + 1 + (enumFacing.getFrontOffsetZ() + 1) * 3;
    }
}

