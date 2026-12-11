/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.block;

import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.block.BlockContainer;
import net.minecraft.block.material.Material;
import net.minecraft.block.properties.PropertyDirection;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.IInventory;
import net.minecraft.inventory.InventoryHelper;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.stats.StatList;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.tileentity.TileEntityFurnace;
import net.minecraft.util.BlockPos;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumParticleTypes;
import net.minecraft.world.World;

public class BlockFurnace
extends BlockContainer {
    public static final PropertyDirection FACING = PropertyDirection.create("facing", EnumFacing.Plane.HORIZONTAL);
    private final boolean isBurning;
    private static boolean keepInventory;

    protected BlockFurnace(boolean bl) {
        super(Material.rock);
        this.setDefaultState(this.blockState.getBaseState().withProperty(FACING, EnumFacing.NORTH));
        this.isBurning = bl;
    }

    @Override
    public Item getItemDropped(IBlockState iBlockState, Random random, int n) {
        return Item.getItemFromBlock(Blocks.furnace);
    }

    @Override
    public void onBlockAdded(World world, BlockPos blockPos, IBlockState iBlockState) {
        this.setDefaultFacing(world, blockPos, iBlockState);
    }

    private void setDefaultFacing(World world, BlockPos blockPos, IBlockState iBlockState) {
        if (world.isRemote) {
            return;
        }
        Block block = world.getBlockState(blockPos.north()).getBlock();
        \u2603 = world.getBlockState(blockPos.south()).getBlock();
        \u2603 = world.getBlockState(blockPos.west()).getBlock();
        \u2603 = world.getBlockState(blockPos.east()).getBlock();
        EnumFacing \u26032 = iBlockState.getValue(FACING);
        if (\u26032 == EnumFacing.NORTH && block.isFullBlock() && !\u2603.isFullBlock()) {
            \u26032 = EnumFacing.SOUTH;
        } else if (\u26032 == EnumFacing.SOUTH && \u2603.isFullBlock() && !block.isFullBlock()) {
            \u26032 = EnumFacing.NORTH;
        } else if (\u26032 == EnumFacing.WEST && \u2603.isFullBlock() && !\u2603.isFullBlock()) {
            \u26032 = EnumFacing.EAST;
        } else if (\u26032 == EnumFacing.EAST && \u2603.isFullBlock() && !\u2603.isFullBlock()) {
            \u26032 = EnumFacing.WEST;
        }
        world.setBlockState(blockPos, iBlockState.withProperty(FACING, \u26032), 2);
    }

    @Override
    public void randomDisplayTick(World world, BlockPos blockPos, IBlockState iBlockState, Random random) {
        if (!this.isBurning) {
            return;
        }
        EnumFacing enumFacing = iBlockState.getValue(FACING);
        double \u26032 = (double)blockPos.getX() + 0.5;
        double \u26033 = (double)blockPos.getY() + random.nextDouble() * 6.0 / 16.0;
        double \u26034 = (double)blockPos.getZ() + 0.5;
        double \u26035 = 0.52;
        double \u26036 = random.nextDouble() * 0.6 - 0.3;
        switch (enumFacing) {
            case WEST: {
                world.spawnParticle(EnumParticleTypes.SMOKE_NORMAL, \u26032 - \u26035, \u26033, \u26034 + \u26036, 0.0, 0.0, 0.0, new int[0]);
                world.spawnParticle(EnumParticleTypes.FLAME, \u26032 - \u26035, \u26033, \u26034 + \u26036, 0.0, 0.0, 0.0, new int[0]);
                break;
            }
            case EAST: {
                world.spawnParticle(EnumParticleTypes.SMOKE_NORMAL, \u26032 + \u26035, \u26033, \u26034 + \u26036, 0.0, 0.0, 0.0, new int[0]);
                world.spawnParticle(EnumParticleTypes.FLAME, \u26032 + \u26035, \u26033, \u26034 + \u26036, 0.0, 0.0, 0.0, new int[0]);
                break;
            }
            case NORTH: {
                world.spawnParticle(EnumParticleTypes.SMOKE_NORMAL, \u26032 + \u26036, \u26033, \u26034 - \u26035, 0.0, 0.0, 0.0, new int[0]);
                world.spawnParticle(EnumParticleTypes.FLAME, \u26032 + \u26036, \u26033, \u26034 - \u26035, 0.0, 0.0, 0.0, new int[0]);
                break;
            }
            case SOUTH: {
                world.spawnParticle(EnumParticleTypes.SMOKE_NORMAL, \u26032 + \u26036, \u26033, \u26034 + \u26035, 0.0, 0.0, 0.0, new int[0]);
                world.spawnParticle(EnumParticleTypes.FLAME, \u26032 + \u26036, \u26033, \u26034 + \u26035, 0.0, 0.0, 0.0, new int[0]);
            }
        }
    }

    @Override
    public boolean onBlockActivated(World world, BlockPos blockPos, IBlockState iBlockState, EntityPlayer entityPlayer, EnumFacing enumFacing, float f, float f2, float f3) {
        if (world.isRemote) {
            return true;
        }
        TileEntity tileEntity = world.getTileEntity(blockPos);
        if (tileEntity instanceof TileEntityFurnace) {
            entityPlayer.displayGUIChest((TileEntityFurnace)tileEntity);
            entityPlayer.triggerAchievement(StatList.field_181741_Y);
        }
        return true;
    }

    public static void setState(boolean bl, World world, BlockPos blockPos) {
        IBlockState iBlockState = world.getBlockState(blockPos);
        TileEntity \u26032 = world.getTileEntity(blockPos);
        keepInventory = true;
        if (bl) {
            world.setBlockState(blockPos, Blocks.lit_furnace.getDefaultState().withProperty(FACING, iBlockState.getValue(FACING)), 3);
            world.setBlockState(blockPos, Blocks.lit_furnace.getDefaultState().withProperty(FACING, iBlockState.getValue(FACING)), 3);
        } else {
            world.setBlockState(blockPos, Blocks.furnace.getDefaultState().withProperty(FACING, iBlockState.getValue(FACING)), 3);
            world.setBlockState(blockPos, Blocks.furnace.getDefaultState().withProperty(FACING, iBlockState.getValue(FACING)), 3);
        }
        keepInventory = false;
        if (\u26032 != null) {
            \u26032.validate();
            world.setTileEntity(blockPos, \u26032);
        }
    }

    @Override
    public TileEntity createNewTileEntity(World world, int n) {
        return new TileEntityFurnace();
    }

    @Override
    public IBlockState onBlockPlaced(World world, BlockPos blockPos, EnumFacing enumFacing, float f, float f2, float f3, int n, EntityLivingBase entityLivingBase) {
        return this.getDefaultState().withProperty(FACING, entityLivingBase.getHorizontalFacing().getOpposite());
    }

    @Override
    public void onBlockPlacedBy(World world, BlockPos blockPos, IBlockState iBlockState, EntityLivingBase entityLivingBase, ItemStack itemStack) {
        world.setBlockState(blockPos, iBlockState.withProperty(FACING, entityLivingBase.getHorizontalFacing().getOpposite()), 2);
        if (itemStack.hasDisplayName() && (\u2603 = world.getTileEntity(blockPos)) instanceof TileEntityFurnace) {
            ((TileEntityFurnace)\u2603).setCustomInventoryName(itemStack.getDisplayName());
        }
    }

    @Override
    public void breakBlock(World world, BlockPos blockPos, IBlockState iBlockState) {
        if (!keepInventory && (\u2603 = world.getTileEntity(blockPos)) instanceof TileEntityFurnace) {
            InventoryHelper.dropInventoryItems(world, blockPos, (IInventory)((TileEntityFurnace)\u2603));
            world.updateComparatorOutputLevel(blockPos, this);
        }
        super.breakBlock(world, blockPos, iBlockState);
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
    public Item getItem(World world, BlockPos blockPos) {
        return Item.getItemFromBlock(Blocks.furnace);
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
        EnumFacing enumFacing = EnumFacing.getFront(n);
        if (enumFacing.getAxis() == EnumFacing.Axis.Y) {
            enumFacing = EnumFacing.NORTH;
        }
        return this.getDefaultState().withProperty(FACING, enumFacing);
    }

    @Override
    public int getMetaFromState(IBlockState iBlockState) {
        return iBlockState.getValue(FACING).getIndex();
    }

    @Override
    protected BlockState createBlockState() {
        return new BlockState(this, FACING);
    }
}

