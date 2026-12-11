/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.block;

import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.block.BlockContainer;
import net.minecraft.block.BlockPistonBase;
import net.minecraft.block.BlockSourceImpl;
import net.minecraft.block.material.Material;
import net.minecraft.block.properties.PropertyBool;
import net.minecraft.block.properties.PropertyDirection;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.IBlockState;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.dispenser.BehaviorDefaultDispenseItem;
import net.minecraft.dispenser.IBehaviorDispenseItem;
import net.minecraft.dispenser.IBlockSource;
import net.minecraft.dispenser.IPosition;
import net.minecraft.dispenser.PositionImpl;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.IInventory;
import net.minecraft.inventory.InventoryHelper;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.stats.StatList;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.tileentity.TileEntityDispenser;
import net.minecraft.tileentity.TileEntityDropper;
import net.minecraft.util.BlockPos;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.RegistryDefaulted;
import net.minecraft.world.World;

public class BlockDispenser
extends BlockContainer {
    public static final PropertyDirection FACING = PropertyDirection.create("facing");
    public static final PropertyBool TRIGGERED = PropertyBool.create("triggered");
    public static final RegistryDefaulted<Item, IBehaviorDispenseItem> dispenseBehaviorRegistry = new RegistryDefaulted(new BehaviorDefaultDispenseItem());
    protected Random rand = new Random();

    protected BlockDispenser() {
        super(Material.rock);
        this.setDefaultState(this.blockState.getBaseState().withProperty(FACING, EnumFacing.NORTH).withProperty(TRIGGERED, false));
        this.setCreativeTab(CreativeTabs.tabRedstone);
    }

    @Override
    public int tickRate(World world) {
        return 4;
    }

    @Override
    public void onBlockAdded(World world, BlockPos blockPos, IBlockState iBlockState) {
        super.onBlockAdded(world, blockPos, iBlockState);
        this.setDefaultDirection(world, blockPos, iBlockState);
    }

    private void setDefaultDirection(World world2, BlockPos blockPos, IBlockState iBlockState) {
        World world2;
        if (world2.isRemote) {
            return;
        }
        EnumFacing enumFacing = iBlockState.getValue(FACING);
        boolean \u26032 = world2.getBlockState(blockPos.north()).getBlock().isFullBlock();
        boolean \u26033 = world2.getBlockState(blockPos.south()).getBlock().isFullBlock();
        if (enumFacing == EnumFacing.NORTH && \u26032 && !\u26033) {
            enumFacing = EnumFacing.SOUTH;
        } else if (enumFacing == EnumFacing.SOUTH && \u26033 && !\u26032) {
            enumFacing = EnumFacing.NORTH;
        } else {
            boolean bl = world2.getBlockState(blockPos.west()).getBlock().isFullBlock();
            \u2603 = world2.getBlockState(blockPos.east()).getBlock().isFullBlock();
            if (enumFacing == EnumFacing.WEST && bl && !\u2603) {
                enumFacing = EnumFacing.EAST;
            } else if (enumFacing == EnumFacing.EAST && \u2603 && !bl) {
                enumFacing = EnumFacing.WEST;
            }
        }
        world2.setBlockState(blockPos, iBlockState.withProperty(FACING, enumFacing).withProperty(TRIGGERED, false), 2);
    }

    @Override
    public boolean onBlockActivated(World world, BlockPos blockPos, IBlockState iBlockState, EntityPlayer entityPlayer, EnumFacing enumFacing, float f, float f2, float f3) {
        if (world.isRemote) {
            return true;
        }
        TileEntity tileEntity = world.getTileEntity(blockPos);
        if (tileEntity instanceof TileEntityDispenser) {
            entityPlayer.displayGUIChest((TileEntityDispenser)tileEntity);
            if (tileEntity instanceof TileEntityDropper) {
                entityPlayer.triggerAchievement(StatList.field_181731_O);
            } else {
                entityPlayer.triggerAchievement(StatList.field_181733_Q);
            }
        }
        return true;
    }

    protected void dispense(World world, BlockPos blockPos) {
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
        IBehaviorDispenseItem \u26035 = this.getBehavior(\u26034);
        if (\u26035 != IBehaviorDispenseItem.itemDispenseBehaviorProvider) {
            ItemStack itemStack = \u26035.dispense(blockSourceImpl, \u26034);
            \u26032.setInventorySlotContents(\u26033, itemStack.stackSize <= 0 ? null : itemStack);
        }
    }

    protected IBehaviorDispenseItem getBehavior(ItemStack itemStack) {
        return dispenseBehaviorRegistry.getObject(itemStack == null ? null : itemStack.getItem());
    }

    @Override
    public void onNeighborBlockChange(World world, BlockPos blockPos, IBlockState iBlockState, Block block) {
        boolean bl = world.isBlockPowered(blockPos) || world.isBlockPowered(blockPos.up());
        \u2603 = iBlockState.getValue(TRIGGERED);
        if (bl && !\u2603) {
            world.scheduleUpdate(blockPos, this, this.tickRate(world));
            world.setBlockState(blockPos, iBlockState.withProperty(TRIGGERED, true), 4);
        } else if (!bl && \u2603) {
            world.setBlockState(blockPos, iBlockState.withProperty(TRIGGERED, false), 4);
        }
    }

    @Override
    public void updateTick(World world, BlockPos blockPos, IBlockState iBlockState, Random random) {
        if (!world.isRemote) {
            this.dispense(world, blockPos);
        }
    }

    @Override
    public TileEntity createNewTileEntity(World world, int n) {
        return new TileEntityDispenser();
    }

    @Override
    public IBlockState onBlockPlaced(World world, BlockPos blockPos, EnumFacing enumFacing, float f, float f2, float f3, int n, EntityLivingBase entityLivingBase) {
        return this.getDefaultState().withProperty(FACING, BlockPistonBase.getFacingFromEntity(world, blockPos, entityLivingBase)).withProperty(TRIGGERED, false);
    }

    @Override
    public void onBlockPlacedBy(World world, BlockPos blockPos, IBlockState iBlockState, EntityLivingBase entityLivingBase, ItemStack itemStack) {
        world.setBlockState(blockPos, iBlockState.withProperty(FACING, BlockPistonBase.getFacingFromEntity(world, blockPos, entityLivingBase)), 2);
        if (itemStack.hasDisplayName() && (\u2603 = world.getTileEntity(blockPos)) instanceof TileEntityDispenser) {
            ((TileEntityDispenser)\u2603).setCustomName(itemStack.getDisplayName());
        }
    }

    @Override
    public void breakBlock(World world, BlockPos blockPos, IBlockState iBlockState) {
        TileEntity tileEntity = world.getTileEntity(blockPos);
        if (tileEntity instanceof TileEntityDispenser) {
            InventoryHelper.dropInventoryItems(world, blockPos, (IInventory)((TileEntityDispenser)tileEntity));
            world.updateComparatorOutputLevel(blockPos, this);
        }
        super.breakBlock(world, blockPos, iBlockState);
    }

    public static IPosition getDispensePosition(IBlockSource iBlockSource) {
        EnumFacing enumFacing = BlockDispenser.getFacing(iBlockSource.getBlockMetadata());
        double \u26032 = iBlockSource.getX() + 0.7 * (double)enumFacing.getFrontOffsetX();
        double \u26033 = iBlockSource.getY() + 0.7 * (double)enumFacing.getFrontOffsetY();
        double \u26034 = iBlockSource.getZ() + 0.7 * (double)enumFacing.getFrontOffsetZ();
        return new PositionImpl(\u26032, \u26033, \u26034);
    }

    public static EnumFacing getFacing(int n) {
        return EnumFacing.getFront(n & 7);
    }

    @Override
    public boolean hasComparatorInputOverride() {
        return true;
    }

    @Override
    public int getComparatorInputOverride(World world, BlockPos blockPos) {
        return Container.calcRedstone(world.getTileEntity(blockPos));
    }

    @Override
    public int getRenderType() {
        return 3;
    }

    @Override
    public IBlockState getStateForEntityRender(IBlockState iBlockState) {
        return this.getDefaultState().withProperty(FACING, EnumFacing.SOUTH);
    }

    @Override
    public IBlockState getStateFromMeta(int n) {
        return this.getDefaultState().withProperty(FACING, BlockDispenser.getFacing(n)).withProperty(TRIGGERED, (n & 8) > 0);
    }

    @Override
    public int getMetaFromState(IBlockState iBlockState) {
        int n = 0;
        n |= iBlockState.getValue(FACING).getIndex();
        if (iBlockState.getValue(TRIGGERED).booleanValue()) {
            n |= 8;
        }
        return n;
    }

    @Override
    protected BlockState createBlockState() {
        return new BlockState(this, FACING, TRIGGERED);
    }
}

