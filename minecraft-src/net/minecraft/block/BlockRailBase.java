/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.google.common.collect.Lists
 */
package net.minecraft.block;

import com.google.common.collect.Lists;
import java.util.List;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.block.properties.IProperty;
import net.minecraft.block.state.IBlockState;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.init.Blocks;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.BlockPos;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumWorldBlockLayer;
import net.minecraft.util.IStringSerializable;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.Vec3;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

public abstract class BlockRailBase
extends Block {
    protected final boolean isPowered;

    public static boolean isRailBlock(World world, BlockPos blockPos) {
        return BlockRailBase.isRailBlock(world.getBlockState(blockPos));
    }

    public static boolean isRailBlock(IBlockState iBlockState) {
        Block block = iBlockState.getBlock();
        return block == Blocks.rail || block == Blocks.golden_rail || block == Blocks.detector_rail || block == Blocks.activator_rail;
    }

    protected BlockRailBase(boolean bl) {
        super(Material.circuits);
        this.isPowered = bl;
        this.setBlockBounds(0.0f, 0.0f, 0.0f, 1.0f, 0.125f, 1.0f);
        this.setCreativeTab(CreativeTabs.tabTransport);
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
    public MovingObjectPosition collisionRayTrace(World world, BlockPos blockPos, Vec3 vec3, Vec3 vec32) {
        this.setBlockBoundsBasedOnState(world, blockPos);
        return super.collisionRayTrace(world, blockPos, vec3, vec32);
    }

    @Override
    public void setBlockBoundsBasedOnState(IBlockAccess iBlockAccess, BlockPos blockPos) {
        IBlockState iBlockState = iBlockAccess.getBlockState(blockPos);
        EnumRailDirection enumRailDirection = \u2603 = iBlockState.getBlock() == this ? iBlockState.getValue(this.getShapeProperty()) : null;
        if (\u2603 != null && \u2603.isAscending()) {
            this.setBlockBounds(0.0f, 0.0f, 0.0f, 1.0f, 0.625f, 1.0f);
        } else {
            this.setBlockBounds(0.0f, 0.0f, 0.0f, 1.0f, 0.125f, 1.0f);
        }
    }

    @Override
    public boolean isFullCube() {
        return false;
    }

    @Override
    public boolean canPlaceBlockAt(World world, BlockPos blockPos) {
        return World.doesBlockHaveSolidTopSurface(world, blockPos.down());
    }

    @Override
    public void onBlockAdded(World world, BlockPos blockPos, IBlockState iBlockState) {
        if (!world.isRemote) {
            iBlockState = this.func_176564_a(world, blockPos, iBlockState, true);
            if (this.isPowered) {
                this.onNeighborBlockChange(world, blockPos, iBlockState, this);
            }
        }
    }

    @Override
    public void onNeighborBlockChange(World world, BlockPos blockPos, IBlockState iBlockState, Block block) {
        if (world.isRemote) {
            return;
        }
        EnumRailDirection enumRailDirection = iBlockState.getValue(this.getShapeProperty());
        boolean \u26032 = false;
        if (!World.doesBlockHaveSolidTopSurface(world, blockPos.down())) {
            \u26032 = true;
        }
        if (enumRailDirection == EnumRailDirection.ASCENDING_EAST && !World.doesBlockHaveSolidTopSurface(world, blockPos.east())) {
            \u26032 = true;
        } else if (enumRailDirection == EnumRailDirection.ASCENDING_WEST && !World.doesBlockHaveSolidTopSurface(world, blockPos.west())) {
            \u26032 = true;
        } else if (enumRailDirection == EnumRailDirection.ASCENDING_NORTH && !World.doesBlockHaveSolidTopSurface(world, blockPos.north())) {
            \u26032 = true;
        } else if (enumRailDirection == EnumRailDirection.ASCENDING_SOUTH && !World.doesBlockHaveSolidTopSurface(world, blockPos.south())) {
            \u26032 = true;
        }
        if (\u26032) {
            this.dropBlockAsItem(world, blockPos, iBlockState, 0);
            world.setBlockToAir(blockPos);
        } else {
            this.onNeighborChangedInternal(world, blockPos, iBlockState, block);
        }
    }

    protected void onNeighborChangedInternal(World world, BlockPos blockPos, IBlockState iBlockState, Block block) {
    }

    protected IBlockState func_176564_a(World world, BlockPos blockPos, IBlockState iBlockState, boolean bl) {
        if (world.isRemote) {
            return iBlockState;
        }
        return new Rail(world, blockPos, iBlockState).func_180364_a(world.isBlockPowered(blockPos), bl).getBlockState();
    }

    @Override
    public int getMobilityFlag() {
        return 0;
    }

    @Override
    public EnumWorldBlockLayer getBlockLayer() {
        return EnumWorldBlockLayer.CUTOUT;
    }

    @Override
    public void breakBlock(World world, BlockPos blockPos, IBlockState iBlockState) {
        super.breakBlock(world, blockPos, iBlockState);
        if (iBlockState.getValue(this.getShapeProperty()).isAscending()) {
            world.notifyNeighborsOfStateChange(blockPos.up(), this);
        }
        if (this.isPowered) {
            world.notifyNeighborsOfStateChange(blockPos, this);
            world.notifyNeighborsOfStateChange(blockPos.down(), this);
        }
    }

    public abstract IProperty<EnumRailDirection> getShapeProperty();

    public static enum EnumRailDirection implements IStringSerializable
    {
        NORTH_SOUTH(0, "north_south"),
        EAST_WEST(1, "east_west"),
        ASCENDING_EAST(2, "ascending_east"),
        ASCENDING_WEST(3, "ascending_west"),
        ASCENDING_NORTH(4, "ascending_north"),
        ASCENDING_SOUTH(5, "ascending_south"),
        SOUTH_EAST(6, "south_east"),
        SOUTH_WEST(7, "south_west"),
        NORTH_WEST(8, "north_west"),
        NORTH_EAST(9, "north_east");

        private static final EnumRailDirection[] META_LOOKUP;
        private final int meta;
        private final String name;

        private EnumRailDirection(int n2, String string2) {
            this.meta = n2;
            this.name = string2;
        }

        public int getMetadata() {
            return this.meta;
        }

        public String toString() {
            return this.name;
        }

        public boolean isAscending() {
            return this == ASCENDING_NORTH || this == ASCENDING_EAST || this == ASCENDING_SOUTH || this == ASCENDING_WEST;
        }

        public static EnumRailDirection byMetadata(int n) {
            if (n < 0 || n >= META_LOOKUP.length) {
                n = 0;
            }
            return META_LOOKUP[n];
        }

        @Override
        public String getName() {
            return this.name;
        }

        static {
            META_LOOKUP = new EnumRailDirection[EnumRailDirection.values().length];
            EnumRailDirection[] enumRailDirectionArray = EnumRailDirection.values();
            int \u26032 = enumRailDirectionArray.length;
            for (int i = 0; i < \u26032; ++i) {
                EnumRailDirection.META_LOOKUP[\u2603.getMetadata()] = \u2603 = enumRailDirectionArray[i];
            }
        }
    }

    public class Rail {
        private final World world;
        private final BlockPos pos;
        private final BlockRailBase block;
        private IBlockState state;
        private final boolean isPowered;
        private final List<BlockPos> field_150657_g = Lists.newArrayList();

        public Rail(World world, BlockPos blockPos, IBlockState iBlockState) {
            this.world = world;
            this.pos = blockPos;
            this.state = iBlockState;
            this.block = (BlockRailBase)iBlockState.getBlock();
            EnumRailDirection enumRailDirection = iBlockState.getValue(BlockRailBase.this.getShapeProperty());
            this.isPowered = this.block.isPowered;
            this.func_180360_a(enumRailDirection);
        }

        private void func_180360_a(EnumRailDirection enumRailDirection) {
            this.field_150657_g.clear();
            switch (enumRailDirection) {
                case NORTH_SOUTH: {
                    this.field_150657_g.add(this.pos.north());
                    this.field_150657_g.add(this.pos.south());
                    break;
                }
                case EAST_WEST: {
                    this.field_150657_g.add(this.pos.west());
                    this.field_150657_g.add(this.pos.east());
                    break;
                }
                case ASCENDING_EAST: {
                    this.field_150657_g.add(this.pos.west());
                    this.field_150657_g.add(this.pos.east().up());
                    break;
                }
                case ASCENDING_WEST: {
                    this.field_150657_g.add(this.pos.west().up());
                    this.field_150657_g.add(this.pos.east());
                    break;
                }
                case ASCENDING_NORTH: {
                    this.field_150657_g.add(this.pos.north().up());
                    this.field_150657_g.add(this.pos.south());
                    break;
                }
                case ASCENDING_SOUTH: {
                    this.field_150657_g.add(this.pos.north());
                    this.field_150657_g.add(this.pos.south().up());
                    break;
                }
                case SOUTH_EAST: {
                    this.field_150657_g.add(this.pos.east());
                    this.field_150657_g.add(this.pos.south());
                    break;
                }
                case SOUTH_WEST: {
                    this.field_150657_g.add(this.pos.west());
                    this.field_150657_g.add(this.pos.south());
                    break;
                }
                case NORTH_WEST: {
                    this.field_150657_g.add(this.pos.west());
                    this.field_150657_g.add(this.pos.north());
                    break;
                }
                case NORTH_EAST: {
                    this.field_150657_g.add(this.pos.east());
                    this.field_150657_g.add(this.pos.north());
                }
            }
        }

        private void func_150651_b() {
            for (int i = 0; i < this.field_150657_g.size(); ++i) {
                Rail rail = this.findRailAt(this.field_150657_g.get(i));
                if (rail == null || !rail.func_150653_a(this)) {
                    this.field_150657_g.remove(i--);
                    continue;
                }
                this.field_150657_g.set(i, rail.pos);
            }
        }

        private boolean hasRailAt(BlockPos blockPos) {
            return BlockRailBase.isRailBlock(this.world, blockPos) || BlockRailBase.isRailBlock(this.world, blockPos.up()) || BlockRailBase.isRailBlock(this.world, blockPos.down());
        }

        private Rail findRailAt(BlockPos blockPos) {
            \u26032 = blockPos;
            IBlockState iBlockState = this.world.getBlockState(\u26032);
            if (BlockRailBase.isRailBlock(iBlockState)) {
                return new Rail(this.world, \u26032, iBlockState);
            }
            BlockPos \u26032 = blockPos.up();
            iBlockState = this.world.getBlockState(\u26032);
            if (BlockRailBase.isRailBlock(iBlockState)) {
                return new Rail(this.world, \u26032, iBlockState);
            }
            \u26032 = blockPos.down();
            iBlockState = this.world.getBlockState(\u26032);
            if (BlockRailBase.isRailBlock(iBlockState)) {
                return new Rail(this.world, \u26032, iBlockState);
            }
            return null;
        }

        private boolean func_150653_a(Rail rail) {
            return this.func_180363_c(rail.pos);
        }

        private boolean func_180363_c(BlockPos blockPos) {
            for (int i = 0; i < this.field_150657_g.size(); ++i) {
                BlockPos blockPos2 = this.field_150657_g.get(i);
                if (blockPos2.getX() != blockPos.getX() || blockPos2.getZ() != blockPos.getZ()) continue;
                return true;
            }
            return false;
        }

        protected int countAdjacentRails() {
            int n = 0;
            for (EnumFacing enumFacing : EnumFacing.Plane.HORIZONTAL) {
                if (!this.hasRailAt(this.pos.offset(enumFacing))) continue;
                ++n;
            }
            return n;
        }

        private boolean func_150649_b(Rail rail) {
            return this.func_150653_a(rail) || this.field_150657_g.size() != 2;
        }

        private void func_150645_c(Rail rail) {
            this.field_150657_g.add(rail.pos);
            BlockPos blockPos = this.pos.north();
            \u2603 = this.pos.south();
            \u2603 = this.pos.west();
            \u2603 = this.pos.east();
            boolean \u26032 = this.func_180363_c(blockPos);
            boolean \u26033 = this.func_180363_c(\u2603);
            boolean \u26034 = this.func_180363_c(\u2603);
            boolean \u26035 = this.func_180363_c(\u2603);
            EnumRailDirection \u26036 = null;
            if (\u26032 || \u26033) {
                \u26036 = EnumRailDirection.NORTH_SOUTH;
            }
            if (\u26034 || \u26035) {
                \u26036 = EnumRailDirection.EAST_WEST;
            }
            if (!this.isPowered) {
                if (\u26033 && \u26035 && !\u26032 && !\u26034) {
                    \u26036 = EnumRailDirection.SOUTH_EAST;
                }
                if (\u26033 && \u26034 && !\u26032 && !\u26035) {
                    \u26036 = EnumRailDirection.SOUTH_WEST;
                }
                if (\u26032 && \u26034 && !\u26033 && !\u26035) {
                    \u26036 = EnumRailDirection.NORTH_WEST;
                }
                if (\u26032 && \u26035 && !\u26033 && !\u26034) {
                    \u26036 = EnumRailDirection.NORTH_EAST;
                }
            }
            if (\u26036 == EnumRailDirection.NORTH_SOUTH) {
                if (BlockRailBase.isRailBlock(this.world, blockPos.up())) {
                    \u26036 = EnumRailDirection.ASCENDING_NORTH;
                }
                if (BlockRailBase.isRailBlock(this.world, \u2603.up())) {
                    \u26036 = EnumRailDirection.ASCENDING_SOUTH;
                }
            }
            if (\u26036 == EnumRailDirection.EAST_WEST) {
                if (BlockRailBase.isRailBlock(this.world, \u2603.up())) {
                    \u26036 = EnumRailDirection.ASCENDING_EAST;
                }
                if (BlockRailBase.isRailBlock(this.world, \u2603.up())) {
                    \u26036 = EnumRailDirection.ASCENDING_WEST;
                }
            }
            if (\u26036 == null) {
                \u26036 = EnumRailDirection.NORTH_SOUTH;
            }
            this.state = this.state.withProperty(this.block.getShapeProperty(), \u26036);
            this.world.setBlockState(this.pos, this.state, 3);
        }

        private boolean func_180361_d(BlockPos blockPos) {
            Rail rail = this.findRailAt(blockPos);
            if (rail == null) {
                return false;
            }
            rail.func_150651_b();
            return rail.func_150649_b(this);
        }

        public Rail func_180364_a(boolean bl, boolean bl2) {
            BlockPos blockPos = this.pos.north();
            \u2603 = this.pos.south();
            \u2603 = this.pos.west();
            \u2603 = this.pos.east();
            boolean \u26032 = this.func_180361_d(blockPos);
            boolean \u26033 = this.func_180361_d(\u2603);
            boolean \u26034 = this.func_180361_d(\u2603);
            boolean \u26035 = this.func_180361_d(\u2603);
            EnumRailDirection \u26036 = null;
            if ((\u26032 || \u26033) && !\u26034 && !\u26035) {
                \u26036 = EnumRailDirection.NORTH_SOUTH;
            }
            if ((\u26034 || \u26035) && !\u26032 && !\u26033) {
                \u26036 = EnumRailDirection.EAST_WEST;
            }
            if (!this.isPowered) {
                if (\u26033 && \u26035 && !\u26032 && !\u26034) {
                    \u26036 = EnumRailDirection.SOUTH_EAST;
                }
                if (\u26033 && \u26034 && !\u26032 && !\u26035) {
                    \u26036 = EnumRailDirection.SOUTH_WEST;
                }
                if (\u26032 && \u26034 && !\u26033 && !\u26035) {
                    \u26036 = EnumRailDirection.NORTH_WEST;
                }
                if (\u26032 && \u26035 && !\u26033 && !\u26034) {
                    \u26036 = EnumRailDirection.NORTH_EAST;
                }
            }
            if (\u26036 == null) {
                if (\u26032 || \u26033) {
                    \u26036 = EnumRailDirection.NORTH_SOUTH;
                }
                if (\u26034 || \u26035) {
                    \u26036 = EnumRailDirection.EAST_WEST;
                }
                if (!this.isPowered) {
                    if (bl) {
                        if (\u26033 && \u26035) {
                            \u26036 = EnumRailDirection.SOUTH_EAST;
                        }
                        if (\u26034 && \u26033) {
                            \u26036 = EnumRailDirection.SOUTH_WEST;
                        }
                        if (\u26035 && \u26032) {
                            \u26036 = EnumRailDirection.NORTH_EAST;
                        }
                        if (\u26032 && \u26034) {
                            \u26036 = EnumRailDirection.NORTH_WEST;
                        }
                    } else {
                        if (\u26032 && \u26034) {
                            \u26036 = EnumRailDirection.NORTH_WEST;
                        }
                        if (\u26035 && \u26032) {
                            \u26036 = EnumRailDirection.NORTH_EAST;
                        }
                        if (\u26034 && \u26033) {
                            \u26036 = EnumRailDirection.SOUTH_WEST;
                        }
                        if (\u26033 && \u26035) {
                            \u26036 = EnumRailDirection.SOUTH_EAST;
                        }
                    }
                }
            }
            if (\u26036 == EnumRailDirection.NORTH_SOUTH) {
                if (BlockRailBase.isRailBlock(this.world, blockPos.up())) {
                    \u26036 = EnumRailDirection.ASCENDING_NORTH;
                }
                if (BlockRailBase.isRailBlock(this.world, \u2603.up())) {
                    \u26036 = EnumRailDirection.ASCENDING_SOUTH;
                }
            }
            if (\u26036 == EnumRailDirection.EAST_WEST) {
                if (BlockRailBase.isRailBlock(this.world, \u2603.up())) {
                    \u26036 = EnumRailDirection.ASCENDING_EAST;
                }
                if (BlockRailBase.isRailBlock(this.world, \u2603.up())) {
                    \u26036 = EnumRailDirection.ASCENDING_WEST;
                }
            }
            if (\u26036 == null) {
                \u26036 = EnumRailDirection.NORTH_SOUTH;
            }
            this.func_180360_a(\u26036);
            this.state = this.state.withProperty(this.block.getShapeProperty(), \u26036);
            if (bl2 || this.world.getBlockState(this.pos) != this.state) {
                this.world.setBlockState(this.pos, this.state, 3);
                for (int i = 0; i < this.field_150657_g.size(); ++i) {
                    Rail rail = this.findRailAt(this.field_150657_g.get(i));
                    if (rail == null) continue;
                    rail.func_150651_b();
                    if (!rail.func_150649_b(this)) continue;
                    rail.func_150645_c(this);
                }
            }
            return this;
        }

        public IBlockState getBlockState() {
            return this.state;
        }
    }
}

