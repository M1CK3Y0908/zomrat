/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.item;

import net.minecraft.block.BlockDispenser;
import net.minecraft.block.BlockRailBase;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.dispenser.BehaviorDefaultDispenseItem;
import net.minecraft.dispenser.IBehaviorDispenseItem;
import net.minecraft.dispenser.IBlockSource;
import net.minecraft.entity.Entity;
import net.minecraft.entity.item.EntityMinecart;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.BlockPos;
import net.minecraft.util.EnumFacing;
import net.minecraft.world.World;

public class ItemMinecart
extends Item {
    private static final IBehaviorDispenseItem dispenserMinecartBehavior = new BehaviorDefaultDispenseItem(){
        private final BehaviorDefaultDispenseItem behaviourDefaultDispenseItem = new BehaviorDefaultDispenseItem();

        @Override
        public ItemStack dispenseStack(IBlockSource iBlockSource, ItemStack itemStack) {
            double \u26038;
            EnumFacing enumFacing = BlockDispenser.getFacing(iBlockSource.getBlockMetadata());
            World \u26032 = iBlockSource.getWorld();
            double \u26033 = iBlockSource.getX() + (double)enumFacing.getFrontOffsetX() * 1.125;
            double \u26034 = Math.floor(iBlockSource.getY()) + (double)enumFacing.getFrontOffsetY();
            double \u26035 = iBlockSource.getZ() + (double)enumFacing.getFrontOffsetZ() * 1.125;
            BlockPos \u26036 = iBlockSource.getBlockPos().offset(enumFacing);
            IBlockState \u26037 = \u26032.getBlockState(\u26036);
            BlockRailBase.EnumRailDirection enumRailDirection = \u2603 = \u26037.getBlock() instanceof BlockRailBase ? \u26037.getValue(((BlockRailBase)\u26037.getBlock()).getShapeProperty()) : BlockRailBase.EnumRailDirection.NORTH_SOUTH;
            if (BlockRailBase.isRailBlock(\u26037)) {
                \u26038 = \u2603.isAscending() ? 0.6 : 0.1;
            } else if (\u26037.getBlock().getMaterial() == Material.air && BlockRailBase.isRailBlock(\u26032.getBlockState(\u26036.down()))) {
                Object object = \u26032.getBlockState(\u26036.down());
                BlockRailBase.EnumRailDirection enumRailDirection2 = \u2603 = object.getBlock() instanceof BlockRailBase ? object.getValue(((BlockRailBase)object.getBlock()).getShapeProperty()) : BlockRailBase.EnumRailDirection.NORTH_SOUTH;
                \u26038 = enumFacing == EnumFacing.DOWN || !\u2603.isAscending() ? -0.9 : -0.4;
            } else {
                return this.behaviourDefaultDispenseItem.dispense(iBlockSource, itemStack);
            }
            object = EntityMinecart.getMinecart(\u26032, \u26033, \u26034 + \u26038, \u26035, ((ItemMinecart)itemStack.getItem()).minecartType);
            if (itemStack.hasDisplayName()) {
                ((EntityMinecart)object).setCustomNameTag(itemStack.getDisplayName());
            }
            \u26032.spawnEntityInWorld((Entity)object);
            itemStack.splitStack(1);
            return itemStack;
        }

        @Override
        protected void playDispenseSound(IBlockSource iBlockSource) {
            iBlockSource.getWorld().playAuxSFX(1000, iBlockSource.getBlockPos(), 0);
        }
    };
    private final EntityMinecart.EnumMinecartType minecartType;

    public ItemMinecart(EntityMinecart.EnumMinecartType enumMinecartType) {
        this.maxStackSize = 1;
        this.minecartType = enumMinecartType;
        this.setCreativeTab(CreativeTabs.tabTransport);
        BlockDispenser.dispenseBehaviorRegistry.putObject(this, dispenserMinecartBehavior);
    }

    @Override
    public boolean onItemUse(ItemStack itemStack, EntityPlayer entityPlayer, World world, BlockPos blockPos, EnumFacing enumFacing, float f, float f2, float f3) {
        IBlockState iBlockState = world.getBlockState(blockPos);
        if (BlockRailBase.isRailBlock(iBlockState)) {
            if (!world.isRemote) {
                BlockRailBase.EnumRailDirection enumRailDirection = iBlockState.getBlock() instanceof BlockRailBase ? iBlockState.getValue(((BlockRailBase)iBlockState.getBlock()).getShapeProperty()) : BlockRailBase.EnumRailDirection.NORTH_SOUTH;
                double \u26032 = 0.0;
                if (enumRailDirection.isAscending()) {
                    \u26032 = 0.5;
                }
                EntityMinecart \u26033 = EntityMinecart.getMinecart(world, (double)blockPos.getX() + 0.5, (double)blockPos.getY() + 0.0625 + \u26032, (double)blockPos.getZ() + 0.5, this.minecartType);
                if (itemStack.hasDisplayName()) {
                    \u26033.setCustomNameTag(itemStack.getDisplayName());
                }
                world.spawnEntityInWorld(\u26033);
            }
            --itemStack.stackSize;
            return true;
        }
        return false;
    }
}

