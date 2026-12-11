/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.google.common.collect.Lists
 *  com.google.common.collect.Sets
 */
package net.minecraft.block;

import com.google.common.collect.Lists;
import com.google.common.collect.Sets;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.Random;
import java.util.Set;
import net.minecraft.block.Block;
import net.minecraft.block.BlockRedstoneDiode;
import net.minecraft.block.BlockRedstoneRepeater;
import net.minecraft.block.material.Material;
import net.minecraft.block.properties.PropertyEnum;
import net.minecraft.block.properties.PropertyInteger;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.IBlockState;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.BlockPos;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumParticleTypes;
import net.minecraft.util.EnumWorldBlockLayer;
import net.minecraft.util.IStringSerializable;
import net.minecraft.util.MathHelper;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

public class BlockRedstoneWire
extends Block {
    public static final PropertyEnum<EnumAttachPosition> NORTH = PropertyEnum.create("north", EnumAttachPosition.class);
    public static final PropertyEnum<EnumAttachPosition> EAST = PropertyEnum.create("east", EnumAttachPosition.class);
    public static final PropertyEnum<EnumAttachPosition> SOUTH = PropertyEnum.create("south", EnumAttachPosition.class);
    public static final PropertyEnum<EnumAttachPosition> WEST = PropertyEnum.create("west", EnumAttachPosition.class);
    public static final PropertyInteger POWER = PropertyInteger.create("power", 0, 15);
    private boolean canProvidePower = true;
    private final Set<BlockPos> blocksNeedingUpdate = Sets.newHashSet();

    public BlockRedstoneWire() {
        super(Material.circuits);
        this.setDefaultState(this.blockState.getBaseState().withProperty(NORTH, EnumAttachPosition.NONE).withProperty(EAST, EnumAttachPosition.NONE).withProperty(SOUTH, EnumAttachPosition.NONE).withProperty(WEST, EnumAttachPosition.NONE).withProperty(POWER, 0));
        this.setBlockBounds(0.0f, 0.0f, 0.0f, 1.0f, 0.0625f, 1.0f);
    }

    @Override
    public IBlockState getActualState(IBlockState iBlockState2, IBlockAccess iBlockAccess, BlockPos blockPos) {
        IBlockState iBlockState2 = iBlockState2.withProperty(WEST, this.getAttachPosition(iBlockAccess, blockPos, EnumFacing.WEST));
        iBlockState2 = iBlockState2.withProperty(EAST, this.getAttachPosition(iBlockAccess, blockPos, EnumFacing.EAST));
        iBlockState2 = iBlockState2.withProperty(NORTH, this.getAttachPosition(iBlockAccess, blockPos, EnumFacing.NORTH));
        iBlockState2 = iBlockState2.withProperty(SOUTH, this.getAttachPosition(iBlockAccess, blockPos, EnumFacing.SOUTH));
        return iBlockState2;
    }

    private EnumAttachPosition getAttachPosition(IBlockAccess iBlockAccess, BlockPos blockPos, EnumFacing enumFacing) {
        BlockPos blockPos2 = blockPos.offset(enumFacing);
        Block \u26032 = iBlockAccess.getBlockState(blockPos.offset(enumFacing)).getBlock();
        if (BlockRedstoneWire.canConnectTo(iBlockAccess.getBlockState(blockPos2), enumFacing) || !\u26032.isBlockNormalCube() && BlockRedstoneWire.canConnectUpwardsTo(iBlockAccess.getBlockState(blockPos2.down()))) {
            return EnumAttachPosition.SIDE;
        }
        Block \u26033 = iBlockAccess.getBlockState(blockPos.up()).getBlock();
        if (!\u26033.isBlockNormalCube() && \u26032.isBlockNormalCube() && BlockRedstoneWire.canConnectUpwardsTo(iBlockAccess.getBlockState(blockPos2.up()))) {
            return EnumAttachPosition.UP;
        }
        return EnumAttachPosition.NONE;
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
    public int colorMultiplier(IBlockAccess iBlockAccess, BlockPos blockPos, int n) {
        IBlockState iBlockState = iBlockAccess.getBlockState(blockPos);
        if (iBlockState.getBlock() != this) {
            return super.colorMultiplier(iBlockAccess, blockPos, n);
        }
        return this.colorMultiplier(iBlockState.getValue(POWER));
    }

    @Override
    public boolean canPlaceBlockAt(World world, BlockPos blockPos) {
        return World.doesBlockHaveSolidTopSurface(world, blockPos.down()) || world.getBlockState(blockPos.down()).getBlock() == Blocks.glowstone;
    }

    private IBlockState updateSurroundingRedstone(World world, BlockPos blockPos, IBlockState iBlockState2) {
        IBlockState iBlockState2;
        iBlockState2 = this.calculateCurrentChanges(world, blockPos, blockPos, iBlockState2);
        ArrayList arrayList = Lists.newArrayList(this.blocksNeedingUpdate);
        this.blocksNeedingUpdate.clear();
        for (BlockPos blockPos2 : arrayList) {
            world.notifyNeighborsOfStateChange(blockPos2, this);
        }
        return iBlockState2;
    }

    private IBlockState calculateCurrentChanges(World world2, BlockPos blockPos, BlockPos blockPos2, IBlockState iBlockState2) {
        IBlockState iBlockState2;
        int \u26032;
        \u2603 = iBlockState2;
        int n = \u2603.getValue(POWER);
        n2 = 0;
        n2 = this.getMaxCurrentStrength(world2, blockPos2, n2);
        this.canProvidePower = false;
        \u2603 = world2.isBlockIndirectlyGettingPowered(blockPos);
        this.canProvidePower = true;
        if (\u2603 > 0 && \u2603 > n2 - 1) {
            n2 = \u2603;
        }
        \u26032 = 0;
        for (EnumFacing enumFacing : EnumFacing.Plane.HORIZONTAL) {
            World world2;
            BlockPos blockPos3 = blockPos.offset(enumFacing);
            boolean bl = \u2603 = blockPos3.getX() != blockPos2.getX() || blockPos3.getZ() != blockPos2.getZ();
            if (\u2603) {
                \u26032 = this.getMaxCurrentStrength(world2, blockPos3, \u26032);
            }
            if (world2.getBlockState(blockPos3).getBlock().isNormalCube() && !world2.getBlockState(blockPos.up()).getBlock().isNormalCube()) {
                if (!\u2603 || blockPos.getY() < blockPos2.getY()) continue;
                \u26032 = this.getMaxCurrentStrength(world2, blockPos3.up(), \u26032);
                continue;
            }
            if (world2.getBlockState(blockPos3).getBlock().isNormalCube() || !\u2603 || blockPos.getY() > blockPos2.getY()) continue;
            \u26032 = this.getMaxCurrentStrength(world2, blockPos3.down(), \u26032);
        }
        int n2 = \u26032 > n2 ? \u26032 - 1 : (n2 > 0 ? --n2 : 0);
        if (\u2603 > n2 - 1) {
            n2 = \u2603;
        }
        if (n != n2) {
            iBlockState2 = iBlockState2.withProperty(POWER, n2);
            if (world2.getBlockState(blockPos) == \u2603) {
                world2.setBlockState(blockPos, iBlockState2, 2);
            }
            this.blocksNeedingUpdate.add(blockPos);
            for (EnumFacing enumFacing : EnumFacing.values()) {
                this.blocksNeedingUpdate.add(blockPos.offset(enumFacing));
            }
        }
        return iBlockState2;
    }

    private void notifyWireNeighborsOfStateChange(World world, BlockPos blockPos) {
        if (world.getBlockState(blockPos).getBlock() != this) {
            return;
        }
        world.notifyNeighborsOfStateChange(blockPos, this);
        for (EnumFacing enumFacing : EnumFacing.values()) {
            world.notifyNeighborsOfStateChange(blockPos.offset(enumFacing), this);
        }
    }

    @Override
    public void onBlockAdded(World world, BlockPos blockPos, IBlockState iBlockState) {
        if (world.isRemote) {
            return;
        }
        this.updateSurroundingRedstone(world, blockPos, iBlockState);
        for (EnumFacing enumFacing : EnumFacing.Plane.VERTICAL) {
            world.notifyNeighborsOfStateChange(blockPos.offset(enumFacing), this);
        }
        for (EnumFacing enumFacing : EnumFacing.Plane.HORIZONTAL) {
            this.notifyWireNeighborsOfStateChange(world, blockPos.offset(enumFacing));
        }
        for (EnumFacing enumFacing : EnumFacing.Plane.HORIZONTAL) {
            BlockPos blockPos2 = blockPos.offset(enumFacing);
            if (world.getBlockState(blockPos2).getBlock().isNormalCube()) {
                this.notifyWireNeighborsOfStateChange(world, blockPos2.up());
                continue;
            }
            this.notifyWireNeighborsOfStateChange(world, blockPos2.down());
        }
    }

    @Override
    public void breakBlock(World world2, BlockPos blockPos, IBlockState iBlockState) {
        World world2;
        super.breakBlock(world2, blockPos, iBlockState);
        if (world2.isRemote) {
            return;
        }
        for (EnumFacing enumFacing : EnumFacing.values()) {
            world2.notifyNeighborsOfStateChange(blockPos.offset(enumFacing), this);
        }
        this.updateSurroundingRedstone(world2, blockPos, iBlockState);
        for (EnumFacing enumFacing : EnumFacing.Plane.HORIZONTAL) {
            this.notifyWireNeighborsOfStateChange(world2, blockPos.offset(enumFacing));
        }
        for (EnumFacing enumFacing : EnumFacing.Plane.HORIZONTAL) {
            BlockPos blockPos2 = blockPos.offset(enumFacing);
            if (world2.getBlockState(blockPos2).getBlock().isNormalCube()) {
                this.notifyWireNeighborsOfStateChange(world2, blockPos2.up());
                continue;
            }
            this.notifyWireNeighborsOfStateChange(world2, blockPos2.down());
        }
    }

    private int getMaxCurrentStrength(World world, BlockPos blockPos, int n) {
        if (world.getBlockState(blockPos).getBlock() != this) {
            return n;
        }
        \u2603 = world.getBlockState(blockPos).getValue(POWER);
        if (\u2603 > n) {
            return \u2603;
        }
        return n;
    }

    @Override
    public void onNeighborBlockChange(World world, BlockPos blockPos, IBlockState iBlockState, Block block) {
        if (world.isRemote) {
            return;
        }
        if (this.canPlaceBlockAt(world, blockPos)) {
            this.updateSurroundingRedstone(world, blockPos, iBlockState);
        } else {
            this.dropBlockAsItem(world, blockPos, iBlockState, 0);
            world.setBlockToAir(blockPos);
        }
    }

    @Override
    public Item getItemDropped(IBlockState iBlockState, Random random, int n) {
        return Items.redstone;
    }

    @Override
    public int getStrongPower(IBlockAccess iBlockAccess, BlockPos blockPos, IBlockState iBlockState, EnumFacing enumFacing) {
        if (!this.canProvidePower) {
            return 0;
        }
        return this.getWeakPower(iBlockAccess, blockPos, iBlockState, enumFacing);
    }

    @Override
    public int getWeakPower(IBlockAccess iBlockAccess, BlockPos blockPos, IBlockState iBlockState, EnumFacing enumFacing2) {
        EnumFacing enumFacing2;
        if (!this.canProvidePower) {
            return 0;
        }
        int n = iBlockState.getValue(POWER);
        if (n == 0) {
            return 0;
        }
        if (enumFacing2 == EnumFacing.UP) {
            return n;
        }
        EnumSet<EnumFacing> \u26032 = EnumSet.noneOf(EnumFacing.class);
        for (EnumFacing enumFacing3 : EnumFacing.Plane.HORIZONTAL) {
            if (!this.func_176339_d(iBlockAccess, blockPos, enumFacing3)) continue;
            \u26032.add(enumFacing3);
        }
        if (enumFacing2.getAxis().isHorizontal() && \u26032.isEmpty()) {
            return n;
        }
        if (\u26032.contains(enumFacing2) && !\u26032.contains(enumFacing2.rotateYCCW()) && !\u26032.contains(enumFacing2.rotateY())) {
            return n;
        }
        return 0;
    }

    private boolean func_176339_d(IBlockAccess iBlockAccess, BlockPos blockPos, EnumFacing enumFacing) {
        BlockPos blockPos2 = blockPos.offset(enumFacing);
        IBlockState \u26032 = iBlockAccess.getBlockState(blockPos2);
        Block \u26033 = \u26032.getBlock();
        boolean \u26034 = \u26033.isNormalCube();
        boolean \u26035 = iBlockAccess.getBlockState(blockPos.up()).getBlock().isNormalCube();
        if (!\u26035 && \u26034 && BlockRedstoneWire.canConnectUpwardsTo(iBlockAccess, blockPos2.up())) {
            return true;
        }
        if (BlockRedstoneWire.canConnectTo(\u26032, enumFacing)) {
            return true;
        }
        if (\u26033 == Blocks.powered_repeater && \u26032.getValue(BlockRedstoneDiode.FACING) == enumFacing) {
            return true;
        }
        return !\u26034 && BlockRedstoneWire.canConnectUpwardsTo(iBlockAccess, blockPos2.down());
    }

    protected static boolean canConnectUpwardsTo(IBlockAccess iBlockAccess, BlockPos blockPos) {
        return BlockRedstoneWire.canConnectUpwardsTo(iBlockAccess.getBlockState(blockPos));
    }

    protected static boolean canConnectUpwardsTo(IBlockState iBlockState) {
        return BlockRedstoneWire.canConnectTo(iBlockState, null);
    }

    protected static boolean canConnectTo(IBlockState iBlockState, EnumFacing enumFacing) {
        Block block = iBlockState.getBlock();
        if (block == Blocks.redstone_wire) {
            return true;
        }
        if (Blocks.unpowered_repeater.isAssociated(block)) {
            EnumFacing enumFacing2 = iBlockState.getValue(BlockRedstoneRepeater.FACING);
            return enumFacing2 == enumFacing || enumFacing2.getOpposite() == enumFacing;
        }
        return block.canProvidePower() && enumFacing != null;
    }

    @Override
    public boolean canProvidePower() {
        return this.canProvidePower;
    }

    private int colorMultiplier(int n) {
        float f = (float)n / 15.0f;
        \u2603 = f * 0.6f + 0.4f;
        if (n == 0) {
            \u2603 = 0.3f;
        }
        \u2603 = f * f * 0.7f - 0.5f;
        \u2603 = f * f * 0.6f - 0.7f;
        if (\u2603 < 0.0f) {
            \u2603 = 0.0f;
        }
        if (\u2603 < 0.0f) {
            \u2603 = 0.0f;
        }
        int \u26032 = MathHelper.clamp_int((int)(\u2603 * 255.0f), 0, 255);
        int \u26033 = MathHelper.clamp_int((int)(\u2603 * 255.0f), 0, 255);
        int \u26034 = MathHelper.clamp_int((int)(\u2603 * 255.0f), 0, 255);
        return 0xFF000000 | \u26032 << 16 | \u26033 << 8 | \u26034;
    }

    @Override
    public void randomDisplayTick(World world, BlockPos blockPos, IBlockState iBlockState, Random random) {
        int n = iBlockState.getValue(POWER);
        if (n == 0) {
            return;
        }
        double \u26032 = (double)blockPos.getX() + 0.5 + ((double)random.nextFloat() - 0.5) * 0.2;
        double \u26033 = (float)blockPos.getY() + 0.0625f;
        double \u26034 = (double)blockPos.getZ() + 0.5 + ((double)random.nextFloat() - 0.5) * 0.2;
        float \u26035 = (float)n / 15.0f;
        float \u26036 = \u26035 * 0.6f + 0.4f;
        float \u26037 = Math.max(0.0f, \u26035 * \u26035 * 0.7f - 0.5f);
        float \u26038 = Math.max(0.0f, \u26035 * \u26035 * 0.6f - 0.7f);
        world.spawnParticle(EnumParticleTypes.REDSTONE, \u26032, \u26033, \u26034, (double)\u26036, (double)\u26037, (double)\u26038, new int[0]);
    }

    @Override
    public Item getItem(World world, BlockPos blockPos) {
        return Items.redstone;
    }

    @Override
    public EnumWorldBlockLayer getBlockLayer() {
        return EnumWorldBlockLayer.CUTOUT;
    }

    @Override
    public IBlockState getStateFromMeta(int n) {
        return this.getDefaultState().withProperty(POWER, n);
    }

    @Override
    public int getMetaFromState(IBlockState iBlockState) {
        return iBlockState.getValue(POWER);
    }

    @Override
    protected BlockState createBlockState() {
        return new BlockState(this, NORTH, EAST, SOUTH, WEST, POWER);
    }

    static enum EnumAttachPosition implements IStringSerializable
    {
        UP("up"),
        SIDE("side"),
        NONE("none");

        private final String name;

        private EnumAttachPosition(String string2) {
            this.name = string2;
        }

        public String toString() {
            return this.getName();
        }

        @Override
        public String getName() {
            return this.name;
        }
    }
}

