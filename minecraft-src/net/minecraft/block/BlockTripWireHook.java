/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.google.common.base.Objects
 */
package net.minecraft.block;

import com.google.common.base.Objects;
import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.block.BlockTripWire;
import net.minecraft.block.material.Material;
import net.minecraft.block.properties.PropertyBool;
import net.minecraft.block.properties.PropertyDirection;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.IBlockState;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.init.Blocks;
import net.minecraft.item.ItemStack;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.BlockPos;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumWorldBlockLayer;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

public class BlockTripWireHook
extends Block {
    public static final PropertyDirection FACING = PropertyDirection.create("facing", EnumFacing.Plane.HORIZONTAL);
    public static final PropertyBool POWERED = PropertyBool.create("powered");
    public static final PropertyBool ATTACHED = PropertyBool.create("attached");
    public static final PropertyBool SUSPENDED = PropertyBool.create("suspended");

    public BlockTripWireHook() {
        super(Material.circuits);
        this.setDefaultState(this.blockState.getBaseState().withProperty(FACING, EnumFacing.NORTH).withProperty(POWERED, false).withProperty(ATTACHED, false).withProperty(SUSPENDED, false));
        this.setCreativeTab(CreativeTabs.tabRedstone);
        this.setTickRandomly(true);
    }

    @Override
    public IBlockState getActualState(IBlockState iBlockState, IBlockAccess iBlockAccess, BlockPos blockPos) {
        return iBlockState.withProperty(SUSPENDED, !World.doesBlockHaveSolidTopSurface(iBlockAccess, blockPos.down()));
    }

    @Override
    public AxisAlignedBB getCollisionBoundingBox(World world, BlockPos blockPos, IBlockState iBlockState) {
        return null;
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
    public boolean canPlaceBlockOnSide(World world, BlockPos blockPos, EnumFacing enumFacing) {
        return enumFacing.getAxis().isHorizontal() && world.getBlockState(blockPos.offset(enumFacing.getOpposite())).getBlock().isNormalCube();
    }

    @Override
    public boolean canPlaceBlockAt(World world, BlockPos blockPos) {
        for (EnumFacing enumFacing : EnumFacing.Plane.HORIZONTAL) {
            if (!world.getBlockState(blockPos.offset(enumFacing)).getBlock().isNormalCube()) continue;
            return true;
        }
        return false;
    }

    @Override
    public IBlockState onBlockPlaced(World world, BlockPos blockPos, EnumFacing enumFacing, float f, float f2, float f3, int n, EntityLivingBase entityLivingBase) {
        IBlockState iBlockState = this.getDefaultState().withProperty(POWERED, false).withProperty(ATTACHED, false).withProperty(SUSPENDED, false);
        if (enumFacing.getAxis().isHorizontal()) {
            iBlockState = iBlockState.withProperty(FACING, enumFacing);
        }
        return iBlockState;
    }

    @Override
    public void onBlockPlacedBy(World world, BlockPos blockPos, IBlockState iBlockState, EntityLivingBase entityLivingBase, ItemStack itemStack) {
        this.func_176260_a(world, blockPos, iBlockState, false, false, -1, null);
    }

    @Override
    public void onNeighborBlockChange(World world, BlockPos blockPos, IBlockState iBlockState, Block block) {
        if (block == this) {
            return;
        }
        if (this.checkForDrop(world, blockPos, iBlockState) && !world.getBlockState(blockPos.offset((\u2603 = iBlockState.getValue(FACING)).getOpposite())).getBlock().isNormalCube()) {
            this.dropBlockAsItem(world, blockPos, iBlockState, 0);
            world.setBlockToAir(blockPos);
        }
    }

    public void func_176260_a(World world2, BlockPos blockPos, IBlockState iBlockState, boolean bl, boolean bl2, int n, IBlockState iBlockState2) {
        World world2;
        Object \u26039;
        BlockPos blockPos2;
        EnumFacing enumFacing = iBlockState.getValue(FACING);
        boolean \u26032 = iBlockState.getValue(ATTACHED);
        boolean \u26033 = iBlockState.getValue(POWERED);
        boolean \u26034 = !World.doesBlockHaveSolidTopSurface(world2, blockPos.down());
        boolean \u26035 = !bl;
        boolean \u26036 = false;
        int \u26037 = 0;
        IBlockState[] \u26038 = new IBlockState[42];
        for (int i = 1; i < 42; ++i) {
            blockPos2 = blockPos.offset(enumFacing, i);
            \u26039 = world2.getBlockState(blockPos2);
            if (\u26039.getBlock() == Blocks.tripwire_hook) {
                if (\u26039.getValue(FACING) != enumFacing.getOpposite()) break;
                \u26037 = i;
                break;
            }
            if (\u26039.getBlock() == Blocks.tripwire || i == n) {
                if (i == n) {
                    \u26039 = (IBlockState)Objects.firstNonNull((Object)iBlockState2, (Object)\u26039);
                }
                boolean bl3 = \u26039.getValue(BlockTripWire.DISARMED) == false;
                \u2603 = \u26039.getValue(BlockTripWire.POWERED);
                \u2603 = \u26039.getValue(BlockTripWire.SUSPENDED);
                \u26035 &= \u2603 == \u26034;
                \u26036 |= bl3 && \u2603;
                \u26038[i] = \u26039;
                if (i != n) continue;
                world2.scheduleUpdate(blockPos, this, this.tickRate(world2));
                \u26035 &= bl3;
                continue;
            }
            \u26038[i] = null;
            \u26035 = false;
        }
        IBlockState iBlockState3 = this.getDefaultState().withProperty(ATTACHED, \u26035).withProperty(POWERED, \u26036 &= (\u26035 &= \u26037 > 1));
        if (\u26037 > 0) {
            blockPos2 = blockPos.offset(enumFacing, \u26037);
            \u26039 = enumFacing.getOpposite();
            world2.setBlockState(blockPos2, iBlockState3.withProperty(FACING, \u26039), 3);
            this.func_176262_b(world2, blockPos2, (EnumFacing)\u26039);
            this.func_180694_a(world2, blockPos2, \u26035, \u26036, \u26032, \u26033);
        }
        this.func_180694_a(world2, blockPos, \u26035, \u26036, \u26032, \u26033);
        if (!bl) {
            world2.setBlockState(blockPos, iBlockState3.withProperty(FACING, enumFacing), 3);
            if (bl2) {
                this.func_176262_b(world2, blockPos, enumFacing);
            }
        }
        if (\u26032 != \u26035) {
            for (int i = 1; i < \u26037; ++i) {
                \u26039 = blockPos.offset(enumFacing, i);
                IBlockState iBlockState4 = \u26038[i];
                if (iBlockState4 == null || world2.getBlockState((BlockPos)\u26039).getBlock() == Blocks.air) continue;
                world2.setBlockState((BlockPos)\u26039, iBlockState4.withProperty(ATTACHED, \u26035), 3);
            }
        }
    }

    @Override
    public void randomTick(World world, BlockPos blockPos, IBlockState iBlockState, Random random) {
    }

    @Override
    public void updateTick(World world, BlockPos blockPos, IBlockState iBlockState, Random random) {
        this.func_176260_a(world, blockPos, iBlockState, false, true, -1, null);
    }

    private void func_180694_a(World world, BlockPos blockPos, boolean bl, boolean bl2, boolean bl3, boolean bl4) {
        if (bl2 && !bl4) {
            world.playSoundEffect((double)blockPos.getX() + 0.5, (double)blockPos.getY() + 0.1, (double)blockPos.getZ() + 0.5, "random.click", 0.4f, 0.6f);
        } else if (!bl2 && bl4) {
            world.playSoundEffect((double)blockPos.getX() + 0.5, (double)blockPos.getY() + 0.1, (double)blockPos.getZ() + 0.5, "random.click", 0.4f, 0.5f);
        } else if (bl && !bl3) {
            world.playSoundEffect((double)blockPos.getX() + 0.5, (double)blockPos.getY() + 0.1, (double)blockPos.getZ() + 0.5, "random.click", 0.4f, 0.7f);
        } else if (!bl && bl3) {
            world.playSoundEffect((double)blockPos.getX() + 0.5, (double)blockPos.getY() + 0.1, (double)blockPos.getZ() + 0.5, "random.bowhit", 0.4f, 1.2f / (world.rand.nextFloat() * 0.2f + 0.9f));
        }
    }

    private void func_176262_b(World world, BlockPos blockPos, EnumFacing enumFacing) {
        world.notifyNeighborsOfStateChange(blockPos, this);
        world.notifyNeighborsOfStateChange(blockPos.offset(enumFacing.getOpposite()), this);
    }

    private boolean checkForDrop(World world, BlockPos blockPos, IBlockState iBlockState) {
        if (!this.canPlaceBlockAt(world, blockPos)) {
            this.dropBlockAsItem(world, blockPos, iBlockState, 0);
            world.setBlockToAir(blockPos);
            return false;
        }
        return true;
    }

    @Override
    public void setBlockBoundsBasedOnState(IBlockAccess iBlockAccess, BlockPos blockPos) {
        float f = 0.1875f;
        switch (iBlockAccess.getBlockState(blockPos).getValue(FACING)) {
            case EAST: {
                this.setBlockBounds(0.0f, 0.2f, 0.5f - f, f * 2.0f, 0.8f, 0.5f + f);
                break;
            }
            case WEST: {
                this.setBlockBounds(1.0f - f * 2.0f, 0.2f, 0.5f - f, 1.0f, 0.8f, 0.5f + f);
                break;
            }
            case SOUTH: {
                this.setBlockBounds(0.5f - f, 0.2f, 0.0f, 0.5f + f, 0.8f, f * 2.0f);
                break;
            }
            case NORTH: {
                this.setBlockBounds(0.5f - f, 0.2f, 1.0f - f * 2.0f, 0.5f + f, 0.8f, 1.0f);
            }
        }
    }

    @Override
    public void breakBlock(World world, BlockPos blockPos, IBlockState iBlockState) {
        boolean bl = iBlockState.getValue(ATTACHED);
        \u2603 = iBlockState.getValue(POWERED);
        if (bl || \u2603) {
            this.func_176260_a(world, blockPos, iBlockState, true, false, -1, null);
        }
        if (\u2603) {
            world.notifyNeighborsOfStateChange(blockPos, this);
            world.notifyNeighborsOfStateChange(blockPos.offset(iBlockState.getValue(FACING).getOpposite()), this);
        }
        super.breakBlock(world, blockPos, iBlockState);
    }

    @Override
    public int getWeakPower(IBlockAccess iBlockAccess, BlockPos blockPos, IBlockState iBlockState, EnumFacing enumFacing) {
        return iBlockState.getValue(POWERED) != false ? 15 : 0;
    }

    @Override
    public int getStrongPower(IBlockAccess iBlockAccess, BlockPos blockPos, IBlockState iBlockState, EnumFacing enumFacing) {
        if (!iBlockState.getValue(POWERED).booleanValue()) {
            return 0;
        }
        if (iBlockState.getValue(FACING) == enumFacing) {
            return 15;
        }
        return 0;
    }

    @Override
    public boolean canProvidePower() {
        return true;
    }

    @Override
    public EnumWorldBlockLayer getBlockLayer() {
        return EnumWorldBlockLayer.CUTOUT_MIPPED;
    }

    @Override
    public IBlockState getStateFromMeta(int n) {
        return this.getDefaultState().withProperty(FACING, EnumFacing.getHorizontal(n & 3)).withProperty(POWERED, (n & 8) > 0).withProperty(ATTACHED, (n & 4) > 0);
    }

    @Override
    public int getMetaFromState(IBlockState iBlockState) {
        int n = 0;
        n |= iBlockState.getValue(FACING).getHorizontalIndex();
        if (iBlockState.getValue(POWERED).booleanValue()) {
            n |= 8;
        }
        if (iBlockState.getValue(ATTACHED).booleanValue()) {
            n |= 4;
        }
        return n;
    }

    @Override
    protected BlockState createBlockState() {
        return new BlockState(this, FACING, POWERED, ATTACHED, SUSPENDED);
    }
}

