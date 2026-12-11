/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.block;

import net.minecraft.block.Block;
import net.minecraft.block.BlockContainer;
import net.minecraft.block.material.Material;
import net.minecraft.block.properties.PropertyDirection;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.IBlockState;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.passive.EntityOcelot;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.IInventory;
import net.minecraft.inventory.InventoryHelper;
import net.minecraft.inventory.InventoryLargeChest;
import net.minecraft.item.ItemStack;
import net.minecraft.stats.StatList;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.tileentity.TileEntityChest;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.BlockPos;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.MathHelper;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.ILockableContainer;
import net.minecraft.world.World;

public class BlockChest
extends BlockContainer {
    public static final PropertyDirection FACING = PropertyDirection.create("facing", EnumFacing.Plane.HORIZONTAL);
    public final int chestType;

    protected BlockChest(int n) {
        super(Material.wood);
        this.setDefaultState(this.blockState.getBaseState().withProperty(FACING, EnumFacing.NORTH));
        this.chestType = n;
        this.setCreativeTab(CreativeTabs.tabDecorations);
        this.setBlockBounds(0.0625f, 0.0f, 0.0625f, 0.9375f, 0.875f, 0.9375f);
    }

    @Override
    public boolean isOpaqueCube() {
        return false;
    }

    @Override
    public boolean isFullCube() {
        return false;
    }

    @Override
    public int getRenderType() {
        return 2;
    }

    @Override
    public void setBlockBoundsBasedOnState(IBlockAccess iBlockAccess, BlockPos blockPos) {
        if (iBlockAccess.getBlockState(blockPos.north()).getBlock() == this) {
            this.setBlockBounds(0.0625f, 0.0f, 0.0f, 0.9375f, 0.875f, 0.9375f);
        } else if (iBlockAccess.getBlockState(blockPos.south()).getBlock() == this) {
            this.setBlockBounds(0.0625f, 0.0f, 0.0625f, 0.9375f, 0.875f, 1.0f);
        } else if (iBlockAccess.getBlockState(blockPos.west()).getBlock() == this) {
            this.setBlockBounds(0.0f, 0.0f, 0.0625f, 0.9375f, 0.875f, 0.9375f);
        } else if (iBlockAccess.getBlockState(blockPos.east()).getBlock() == this) {
            this.setBlockBounds(0.0625f, 0.0f, 0.0625f, 1.0f, 0.875f, 0.9375f);
        } else {
            this.setBlockBounds(0.0625f, 0.0f, 0.0625f, 0.9375f, 0.875f, 0.9375f);
        }
    }

    @Override
    public void onBlockAdded(World world, BlockPos blockPos, IBlockState iBlockState) {
        this.checkForSurroundingChests(world, blockPos, iBlockState);
        for (EnumFacing enumFacing : EnumFacing.Plane.HORIZONTAL) {
            BlockPos blockPos2 = blockPos.offset(enumFacing);
            IBlockState \u26032 = world.getBlockState(blockPos2);
            if (\u26032.getBlock() != this) continue;
            this.checkForSurroundingChests(world, blockPos2, \u26032);
        }
    }

    @Override
    public IBlockState onBlockPlaced(World world, BlockPos blockPos, EnumFacing enumFacing, float f, float f2, float f3, int n, EntityLivingBase entityLivingBase) {
        return this.getDefaultState().withProperty(FACING, entityLivingBase.getHorizontalFacing());
    }

    @Override
    public void onBlockPlacedBy(World world, BlockPos blockPos, IBlockState \u260322, EntityLivingBase entityLivingBase, ItemStack itemStack) {
        EnumFacing enumFacing = EnumFacing.getHorizontal(MathHelper.floor_double((double)(entityLivingBase.rotationYaw * 4.0f / 360.0f) + 0.5) & 3).getOpposite();
        IBlockState \u260322 = \u260322.withProperty(FACING, enumFacing);
        BlockPos \u26033 = blockPos.north();
        BlockPos \u26034 = blockPos.south();
        BlockPos \u26035 = blockPos.west();
        BlockPos \u26036 = blockPos.east();
        boolean \u26037 = this == world.getBlockState(\u26033).getBlock();
        boolean \u26038 = this == world.getBlockState(\u26034).getBlock();
        boolean \u26039 = this == world.getBlockState(\u26035).getBlock();
        boolean bl = \u2603 = this == world.getBlockState(\u26036).getBlock();
        if (\u26037 || \u26038 || \u26039 || \u2603) {
            if (enumFacing.getAxis() == EnumFacing.Axis.X && (\u26037 || \u26038)) {
                if (\u26037) {
                    world.setBlockState(\u26033, \u260322, 3);
                } else {
                    world.setBlockState(\u26034, \u260322, 3);
                }
                world.setBlockState(blockPos, \u260322, 3);
            } else if (enumFacing.getAxis() == EnumFacing.Axis.Z && (\u26039 || \u2603)) {
                if (\u26039) {
                    world.setBlockState(\u26035, \u260322, 3);
                } else {
                    world.setBlockState(\u26036, \u260322, 3);
                }
                world.setBlockState(blockPos, \u260322, 3);
            }
        } else {
            world.setBlockState(blockPos, \u260322, 3);
        }
        if (itemStack.hasDisplayName() && (\u2603 = world.getTileEntity(blockPos)) instanceof TileEntityChest) {
            ((TileEntityChest)\u2603).setCustomName(itemStack.getDisplayName());
        }
    }

    public IBlockState checkForSurroundingChests(World world, BlockPos blockPos, IBlockState iBlockState) {
        if (world.isRemote) {
            return iBlockState;
        }
        \u2603 = world.getBlockState(blockPos.north());
        \u2603 = world.getBlockState(blockPos.south());
        \u2603 = world.getBlockState(blockPos.west());
        \u2603 = world.getBlockState(blockPos.east());
        EnumFacing \u26038 = iBlockState.getValue(FACING);
        Block \u26032 = \u2603.getBlock();
        Block \u26033 = \u2603.getBlock();
        Block \u26034 = \u2603.getBlock();
        Block \u26035 = \u2603.getBlock();
        if (\u26032 == this || \u26033 == this) {
            BlockPos blockPos2 = \u26032 == this ? blockPos.north() : blockPos.south();
            IBlockState \u26036 = world.getBlockState(blockPos2.west());
            IBlockState \u26037 = world.getBlockState(blockPos2.east());
            \u26038 = EnumFacing.EAST;
            EnumFacing \u26039 = \u26032 == this ? \u2603.getValue(FACING) : \u2603.getValue(FACING);
            if (\u26039 == EnumFacing.WEST) {
                \u26038 = EnumFacing.WEST;
            }
            Block \u260310 = \u26036.getBlock();
            Block \u260311 = \u26037.getBlock();
            if ((\u26034.isFullBlock() || \u260310.isFullBlock()) && !\u26035.isFullBlock() && !\u260311.isFullBlock()) {
                \u26038 = EnumFacing.EAST;
            }
            if ((\u26035.isFullBlock() || \u260311.isFullBlock()) && !\u26034.isFullBlock() && !\u260310.isFullBlock()) {
                \u26038 = EnumFacing.WEST;
            }
        } else {
            boolean \u260312 = \u26032.isFullBlock();
            boolean \u260313 = \u26033.isFullBlock();
            if (\u26034 == this || \u26035 == this) {
                \u2603 = \u26034 == this ? blockPos.west() : blockPos.east();
                IBlockState iBlockState2 = world.getBlockState(\u2603.north());
                \u2603 = world.getBlockState(\u2603.south());
                \u26038 = EnumFacing.SOUTH;
                EnumFacing \u260314 = \u26034 == this ? \u2603.getValue(FACING) : \u2603.getValue(FACING);
                if (\u260314 == EnumFacing.NORTH) {
                    \u26038 = EnumFacing.NORTH;
                }
                Block \u260315 = iBlockState2.getBlock();
                Block \u260316 = \u2603.getBlock();
                if ((\u260312 || \u260315.isFullBlock()) && !\u260313 && !\u260316.isFullBlock()) {
                    \u26038 = EnumFacing.SOUTH;
                }
                if ((\u260313 || \u260316.isFullBlock()) && !\u260312 && !\u260315.isFullBlock()) {
                    \u26038 = EnumFacing.NORTH;
                }
            }
        }
        iBlockState = iBlockState.withProperty(FACING, \u26038);
        world.setBlockState(blockPos, iBlockState, 3);
        return iBlockState;
    }

    public IBlockState correctFacing(World world, BlockPos blockPos, IBlockState iBlockState) {
        EnumFacing enumFacing = null;
        for (EnumFacing enumFacing2 : EnumFacing.Plane.HORIZONTAL) {
            IBlockState iBlockState2 = world.getBlockState(blockPos.offset(enumFacing2));
            if (iBlockState2.getBlock() == this) {
                return iBlockState;
            }
            if (!iBlockState2.getBlock().isFullBlock()) continue;
            if (enumFacing == null) {
                enumFacing = enumFacing2;
                continue;
            }
            enumFacing = null;
            break;
        }
        if (enumFacing != null) {
            return iBlockState.withProperty(FACING, enumFacing.getOpposite());
        }
        Object \u26032 = iBlockState.getValue(FACING);
        if (world.getBlockState(blockPos.offset((EnumFacing)\u26032)).getBlock().isFullBlock()) {
            \u26032 = ((EnumFacing)\u26032).getOpposite();
        }
        if (world.getBlockState(blockPos.offset((EnumFacing)\u26032)).getBlock().isFullBlock()) {
            \u26032 = ((EnumFacing)\u26032).rotateY();
        }
        if (world.getBlockState(blockPos.offset((EnumFacing)\u26032)).getBlock().isFullBlock()) {
            \u26032 = ((EnumFacing)\u26032).getOpposite();
        }
        return iBlockState.withProperty(FACING, \u26032);
    }

    @Override
    public boolean canPlaceBlockAt(World world, BlockPos blockPos) {
        int n = 0;
        BlockPos \u26032 = blockPos.west();
        BlockPos \u26033 = blockPos.east();
        BlockPos \u26034 = blockPos.north();
        BlockPos \u26035 = blockPos.south();
        if (world.getBlockState(\u26032).getBlock() == this) {
            if (this.isDoubleChest(world, \u26032)) {
                return false;
            }
            ++n;
        }
        if (world.getBlockState(\u26033).getBlock() == this) {
            if (this.isDoubleChest(world, \u26033)) {
                return false;
            }
            ++n;
        }
        if (world.getBlockState(\u26034).getBlock() == this) {
            if (this.isDoubleChest(world, \u26034)) {
                return false;
            }
            ++n;
        }
        if (world.getBlockState(\u26035).getBlock() == this) {
            if (this.isDoubleChest(world, \u26035)) {
                return false;
            }
            ++n;
        }
        return n <= 1;
    }

    private boolean isDoubleChest(World world, BlockPos blockPos) {
        if (world.getBlockState(blockPos).getBlock() != this) {
            return false;
        }
        for (EnumFacing enumFacing : EnumFacing.Plane.HORIZONTAL) {
            if (world.getBlockState(blockPos.offset(enumFacing)).getBlock() != this) continue;
            return true;
        }
        return false;
    }

    @Override
    public void onNeighborBlockChange(World world, BlockPos blockPos, IBlockState iBlockState, Block block) {
        super.onNeighborBlockChange(world, blockPos, iBlockState, block);
        TileEntity tileEntity = world.getTileEntity(blockPos);
        if (tileEntity instanceof TileEntityChest) {
            tileEntity.updateContainingBlockInfo();
        }
    }

    @Override
    public void breakBlock(World world, BlockPos blockPos, IBlockState iBlockState) {
        TileEntity tileEntity = world.getTileEntity(blockPos);
        if (tileEntity instanceof IInventory) {
            InventoryHelper.dropInventoryItems(world, blockPos, (IInventory)((Object)tileEntity));
            world.updateComparatorOutputLevel(blockPos, this);
        }
        super.breakBlock(world, blockPos, iBlockState);
    }

    @Override
    public boolean onBlockActivated(World world, BlockPos blockPos, IBlockState iBlockState, EntityPlayer entityPlayer, EnumFacing enumFacing, float f, float f2, float f3) {
        if (world.isRemote) {
            return true;
        }
        ILockableContainer iLockableContainer = this.getLockableContainer(world, blockPos);
        if (iLockableContainer != null) {
            entityPlayer.displayGUIChest(iLockableContainer);
            if (this.chestType == 0) {
                entityPlayer.triggerAchievement(StatList.field_181723_aa);
            } else if (this.chestType == 1) {
                entityPlayer.triggerAchievement(StatList.field_181737_U);
            }
        }
        return true;
    }

    public ILockableContainer getLockableContainer(World world, BlockPos blockPos) {
        TileEntity tileEntity = world.getTileEntity(blockPos);
        if (!(tileEntity instanceof TileEntityChest)) {
            return null;
        }
        ILockableContainer \u26032 = (TileEntityChest)tileEntity;
        if (this.isBlocked(world, blockPos)) {
            return null;
        }
        for (EnumFacing enumFacing : EnumFacing.Plane.HORIZONTAL) {
            BlockPos blockPos2 = blockPos.offset(enumFacing);
            Block \u26033 = world.getBlockState(blockPos2).getBlock();
            if (\u26033 != this) continue;
            if (this.isBlocked(world, blockPos2)) {
                return null;
            }
            TileEntity \u26034 = world.getTileEntity(blockPos2);
            if (!(\u26034 instanceof TileEntityChest)) continue;
            if (enumFacing == EnumFacing.WEST || enumFacing == EnumFacing.NORTH) {
                \u26032 = new InventoryLargeChest("container.chestDouble", (TileEntityChest)\u26034, \u26032);
                continue;
            }
            \u26032 = new InventoryLargeChest("container.chestDouble", \u26032, (TileEntityChest)\u26034);
        }
        return \u26032;
    }

    @Override
    public TileEntity createNewTileEntity(World world, int n) {
        return new TileEntityChest();
    }

    @Override
    public boolean canProvidePower() {
        return this.chestType == 1;
    }

    @Override
    public int getWeakPower(IBlockAccess iBlockAccess, BlockPos blockPos, IBlockState iBlockState, EnumFacing enumFacing) {
        if (!this.canProvidePower()) {
            return 0;
        }
        int n = 0;
        TileEntity \u26032 = iBlockAccess.getTileEntity(blockPos);
        if (\u26032 instanceof TileEntityChest) {
            n = ((TileEntityChest)\u26032).numPlayersUsing;
        }
        return MathHelper.clamp_int(n, 0, 15);
    }

    @Override
    public int getStrongPower(IBlockAccess iBlockAccess, BlockPos blockPos, IBlockState iBlockState, EnumFacing enumFacing) {
        if (enumFacing == EnumFacing.UP) {
            return this.getWeakPower(iBlockAccess, blockPos, iBlockState, enumFacing);
        }
        return 0;
    }

    private boolean isBlocked(World world, BlockPos blockPos) {
        return this.isBelowSolidBlock(world, blockPos) || this.isOcelotSittingOnChest(world, blockPos);
    }

    private boolean isBelowSolidBlock(World world, BlockPos blockPos) {
        return world.getBlockState(blockPos.up()).getBlock().isNormalCube();
    }

    private boolean isOcelotSittingOnChest(World world, BlockPos blockPos) {
        for (Entity entity : world.getEntitiesWithinAABB(EntityOcelot.class, new AxisAlignedBB(blockPos.getX(), blockPos.getY() + 1, blockPos.getZ(), blockPos.getX() + 1, blockPos.getY() + 2, blockPos.getZ() + 1))) {
            EntityOcelot entityOcelot = (EntityOcelot)entity;
            if (!entityOcelot.isSitting()) continue;
            return true;
        }
        return false;
    }

    @Override
    public boolean hasComparatorInputOverride() {
        return true;
    }

    @Override
    public int getComparatorInputOverride(World world, BlockPos blockPos) {
        return Container.calcRedstoneFromInventory(this.getLockableContainer(world, blockPos));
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

