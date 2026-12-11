/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.block;

import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.block.BlockDirectional;
import net.minecraft.block.BlockRedstoneWire;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.init.Blocks;
import net.minecraft.item.ItemStack;
import net.minecraft.util.BlockPos;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumWorldBlockLayer;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

public abstract class BlockRedstoneDiode
extends BlockDirectional {
    protected final boolean isRepeaterPowered;

    protected BlockRedstoneDiode(boolean bl) {
        super(Material.circuits);
        this.isRepeaterPowered = bl;
        this.setBlockBounds(0.0f, 0.0f, 0.0f, 1.0f, 0.125f, 1.0f);
    }

    @Override
    public boolean isFullCube() {
        return false;
    }

    @Override
    public boolean canPlaceBlockAt(World world, BlockPos blockPos) {
        if (World.doesBlockHaveSolidTopSurface(world, blockPos.down())) {
            return super.canPlaceBlockAt(world, blockPos);
        }
        return false;
    }

    public boolean canBlockStay(World world, BlockPos blockPos) {
        return World.doesBlockHaveSolidTopSurface(world, blockPos.down());
    }

    @Override
    public void randomTick(World world, BlockPos blockPos, IBlockState iBlockState, Random random) {
    }

    @Override
    public void updateTick(World world, BlockPos blockPos, IBlockState iBlockState, Random random) {
        if (this.isLocked(world, blockPos, iBlockState)) {
            return;
        }
        boolean bl = this.shouldBePowered(world, blockPos, iBlockState);
        if (this.isRepeaterPowered && !bl) {
            world.setBlockState(blockPos, this.getUnpoweredState(iBlockState), 2);
        } else if (!this.isRepeaterPowered) {
            world.setBlockState(blockPos, this.getPoweredState(iBlockState), 2);
            if (!bl) {
                world.updateBlockTick(blockPos, this.getPoweredState(iBlockState).getBlock(), this.getTickDelay(iBlockState), -1);
            }
        }
    }

    @Override
    public boolean shouldSideBeRendered(IBlockAccess iBlockAccess, BlockPos blockPos, EnumFacing enumFacing) {
        return enumFacing.getAxis() != EnumFacing.Axis.Y;
    }

    protected boolean isPowered(IBlockState iBlockState) {
        return this.isRepeaterPowered;
    }

    @Override
    public int getStrongPower(IBlockAccess iBlockAccess, BlockPos blockPos, IBlockState iBlockState, EnumFacing enumFacing) {
        return this.getWeakPower(iBlockAccess, blockPos, iBlockState, enumFacing);
    }

    @Override
    public int getWeakPower(IBlockAccess iBlockAccess, BlockPos blockPos, IBlockState iBlockState, EnumFacing enumFacing) {
        if (!this.isPowered(iBlockState)) {
            return 0;
        }
        if (iBlockState.getValue(FACING) == enumFacing) {
            return this.getActiveSignal(iBlockAccess, blockPos, iBlockState);
        }
        return 0;
    }

    @Override
    public void onNeighborBlockChange(World world, BlockPos blockPos, IBlockState iBlockState, Block block) {
        if (this.canBlockStay(world, blockPos)) {
            this.updateState(world, blockPos, iBlockState);
            return;
        }
        this.dropBlockAsItem(world, blockPos, iBlockState, 0);
        world.setBlockToAir(blockPos);
        for (EnumFacing enumFacing : EnumFacing.values()) {
            world.notifyNeighborsOfStateChange(blockPos.offset(enumFacing), this);
        }
    }

    protected void updateState(World world, BlockPos blockPos, IBlockState iBlockState) {
        if (this.isLocked(world, blockPos, iBlockState)) {
            return;
        }
        boolean bl = this.shouldBePowered(world, blockPos, iBlockState);
        if ((this.isRepeaterPowered && !bl || !this.isRepeaterPowered && bl) && !world.isBlockTickPending(blockPos, this)) {
            int n = -1;
            if (this.isFacingTowardsRepeater(world, blockPos, iBlockState)) {
                n = -3;
            } else if (this.isRepeaterPowered) {
                n = -2;
            }
            world.updateBlockTick(blockPos, this, this.getDelay(iBlockState), n);
        }
    }

    public boolean isLocked(IBlockAccess iBlockAccess, BlockPos blockPos, IBlockState iBlockState) {
        return false;
    }

    protected boolean shouldBePowered(World world, BlockPos blockPos, IBlockState iBlockState) {
        return this.calculateInputStrength(world, blockPos, iBlockState) > 0;
    }

    protected int calculateInputStrength(World world, BlockPos blockPos, IBlockState iBlockState) {
        EnumFacing enumFacing = iBlockState.getValue(FACING);
        BlockPos \u26032 = blockPos.offset(enumFacing);
        int \u26033 = world.getRedstonePower(\u26032, enumFacing);
        if (\u26033 >= 15) {
            return \u26033;
        }
        IBlockState \u26034 = world.getBlockState(\u26032);
        return Math.max(\u26033, \u26034.getBlock() == Blocks.redstone_wire ? \u26034.getValue(BlockRedstoneWire.POWER) : 0);
    }

    protected int getPowerOnSides(IBlockAccess iBlockAccess, BlockPos blockPos, IBlockState iBlockState) {
        EnumFacing enumFacing = iBlockState.getValue(FACING);
        \u2603 = enumFacing.rotateY();
        \u2603 = enumFacing.rotateYCCW();
        return Math.max(this.getPowerOnSide(iBlockAccess, blockPos.offset(\u2603), \u2603), this.getPowerOnSide(iBlockAccess, blockPos.offset(\u2603), \u2603));
    }

    protected int getPowerOnSide(IBlockAccess iBlockAccess, BlockPos blockPos, EnumFacing enumFacing) {
        IBlockState iBlockState = iBlockAccess.getBlockState(blockPos);
        Block \u26032 = iBlockState.getBlock();
        if (this.canPowerSide(\u26032)) {
            if (\u26032 == Blocks.redstone_wire) {
                return iBlockState.getValue(BlockRedstoneWire.POWER);
            }
            return iBlockAccess.getStrongPower(blockPos, enumFacing);
        }
        return 0;
    }

    @Override
    public boolean canProvidePower() {
        return true;
    }

    @Override
    public IBlockState onBlockPlaced(World world, BlockPos blockPos, EnumFacing enumFacing, float f, float f2, float f3, int n, EntityLivingBase entityLivingBase) {
        return this.getDefaultState().withProperty(FACING, entityLivingBase.getHorizontalFacing().getOpposite());
    }

    @Override
    public void onBlockPlacedBy(World world, BlockPos blockPos, IBlockState iBlockState, EntityLivingBase entityLivingBase, ItemStack itemStack) {
        if (this.shouldBePowered(world, blockPos, iBlockState)) {
            world.scheduleUpdate(blockPos, this, 1);
        }
    }

    @Override
    public void onBlockAdded(World world, BlockPos blockPos, IBlockState iBlockState) {
        this.notifyNeighbors(world, blockPos, iBlockState);
    }

    protected void notifyNeighbors(World world, BlockPos blockPos, IBlockState iBlockState) {
        EnumFacing enumFacing = iBlockState.getValue(FACING);
        BlockPos \u26032 = blockPos.offset(enumFacing.getOpposite());
        world.notifyBlockOfStateChange(\u26032, this);
        world.notifyNeighborsOfStateExcept(\u26032, this, enumFacing);
    }

    @Override
    public void onBlockDestroyedByPlayer(World world2, BlockPos blockPos, IBlockState iBlockState) {
        World world2;
        if (this.isRepeaterPowered) {
            for (EnumFacing enumFacing : EnumFacing.values()) {
                world2.notifyNeighborsOfStateChange(blockPos.offset(enumFacing), this);
            }
        }
        super.onBlockDestroyedByPlayer(world2, blockPos, iBlockState);
    }

    @Override
    public boolean isOpaqueCube() {
        return false;
    }

    protected boolean canPowerSide(Block block) {
        return block.canProvidePower();
    }

    protected int getActiveSignal(IBlockAccess iBlockAccess, BlockPos blockPos, IBlockState iBlockState) {
        return 15;
    }

    public static boolean isRedstoneRepeaterBlockID(Block block) {
        return Blocks.unpowered_repeater.isAssociated(block) || Blocks.unpowered_comparator.isAssociated(block);
    }

    public boolean isAssociated(Block block) {
        return block == this.getPoweredState(this.getDefaultState()).getBlock() || block == this.getUnpoweredState(this.getDefaultState()).getBlock();
    }

    public boolean isFacingTowardsRepeater(World world, BlockPos blockPos, IBlockState iBlockState) {
        EnumFacing enumFacing = iBlockState.getValue(FACING).getOpposite();
        BlockPos \u26032 = blockPos.offset(enumFacing);
        if (BlockRedstoneDiode.isRedstoneRepeaterBlockID(world.getBlockState(\u26032).getBlock())) {
            return world.getBlockState(\u26032).getValue(FACING) != enumFacing;
        }
        return false;
    }

    protected int getTickDelay(IBlockState iBlockState) {
        return this.getDelay(iBlockState);
    }

    protected abstract int getDelay(IBlockState var1);

    protected abstract IBlockState getPoweredState(IBlockState var1);

    protected abstract IBlockState getUnpoweredState(IBlockState var1);

    @Override
    public boolean isAssociatedBlock(Block block) {
        return this.isAssociated(block);
    }

    @Override
    public EnumWorldBlockLayer getBlockLayer() {
        return EnumWorldBlockLayer.CUTOUT;
    }
}

