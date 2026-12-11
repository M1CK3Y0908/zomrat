/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.google.common.base.Predicate
 */
package net.minecraft.block;

import com.google.common.base.Predicate;
import net.minecraft.block.Block;
import net.minecraft.block.BlockRailBase;
import net.minecraft.block.properties.IProperty;
import net.minecraft.block.properties.PropertyBool;
import net.minecraft.block.properties.PropertyEnum;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.IBlockState;
import net.minecraft.util.BlockPos;
import net.minecraft.world.World;

public class BlockRailPowered
extends BlockRailBase {
    public static final PropertyEnum<BlockRailBase.EnumRailDirection> SHAPE = PropertyEnum.create("shape", BlockRailBase.EnumRailDirection.class, new Predicate<BlockRailBase.EnumRailDirection>(){

        public boolean apply(BlockRailBase.EnumRailDirection enumRailDirection) {
            return enumRailDirection != BlockRailBase.EnumRailDirection.NORTH_EAST && enumRailDirection != BlockRailBase.EnumRailDirection.NORTH_WEST && enumRailDirection != BlockRailBase.EnumRailDirection.SOUTH_EAST && enumRailDirection != BlockRailBase.EnumRailDirection.SOUTH_WEST;
        }

        public /* synthetic */ boolean apply(Object object) {
            return this.apply((BlockRailBase.EnumRailDirection)object);
        }
    });
    public static final PropertyBool POWERED = PropertyBool.create("powered");

    protected BlockRailPowered() {
        super(true);
        this.setDefaultState(this.blockState.getBaseState().withProperty(SHAPE, BlockRailBase.EnumRailDirection.NORTH_SOUTH).withProperty(POWERED, false));
    }

    protected boolean func_176566_a(World world, BlockPos blockPos, IBlockState iBlockState, boolean bl, int n) {
        if (n >= 8) {
            return false;
        }
        \u2603 = blockPos.getX();
        \u2603 = blockPos.getY();
        \u2603 = blockPos.getZ();
        boolean bl2 = true;
        BlockRailBase.EnumRailDirection \u26032 = iBlockState.getValue(SHAPE);
        switch (\u26032) {
            case NORTH_SOUTH: {
                if (bl) {
                    ++\u2603;
                    break;
                }
                --\u2603;
                break;
            }
            case EAST_WEST: {
                if (bl) {
                    --\u2603;
                    break;
                }
                ++\u2603;
                break;
            }
            case ASCENDING_EAST: {
                if (bl) {
                    --\u2603;
                } else {
                    ++\u2603;
                    ++\u2603;
                    bl2 = false;
                }
                \u26032 = BlockRailBase.EnumRailDirection.EAST_WEST;
                break;
            }
            case ASCENDING_WEST: {
                if (bl) {
                    --\u2603;
                    ++\u2603;
                    bl2 = false;
                } else {
                    ++\u2603;
                }
                \u26032 = BlockRailBase.EnumRailDirection.EAST_WEST;
                break;
            }
            case ASCENDING_NORTH: {
                if (bl) {
                    ++\u2603;
                } else {
                    --\u2603;
                    ++\u2603;
                    bl2 = false;
                }
                \u26032 = BlockRailBase.EnumRailDirection.NORTH_SOUTH;
                break;
            }
            case ASCENDING_SOUTH: {
                if (bl) {
                    ++\u2603;
                    ++\u2603;
                    bl2 = false;
                } else {
                    --\u2603;
                }
                \u26032 = BlockRailBase.EnumRailDirection.NORTH_SOUTH;
            }
        }
        if (this.func_176567_a(world, new BlockPos(\u2603, \u2603, \u2603), bl, n, \u26032)) {
            return true;
        }
        return bl2 && this.func_176567_a(world, new BlockPos(\u2603, \u2603 - 1, \u2603), bl, n, \u26032);
    }

    protected boolean func_176567_a(World world, BlockPos blockPos, boolean bl, int n, BlockRailBase.EnumRailDirection enumRailDirection) {
        IBlockState iBlockState = world.getBlockState(blockPos);
        if (iBlockState.getBlock() != this) {
            return false;
        }
        BlockRailBase.EnumRailDirection \u26032 = iBlockState.getValue(SHAPE);
        if (enumRailDirection == BlockRailBase.EnumRailDirection.EAST_WEST && (\u26032 == BlockRailBase.EnumRailDirection.NORTH_SOUTH || \u26032 == BlockRailBase.EnumRailDirection.ASCENDING_NORTH || \u26032 == BlockRailBase.EnumRailDirection.ASCENDING_SOUTH)) {
            return false;
        }
        if (enumRailDirection == BlockRailBase.EnumRailDirection.NORTH_SOUTH && (\u26032 == BlockRailBase.EnumRailDirection.EAST_WEST || \u26032 == BlockRailBase.EnumRailDirection.ASCENDING_EAST || \u26032 == BlockRailBase.EnumRailDirection.ASCENDING_WEST)) {
            return false;
        }
        if (iBlockState.getValue(POWERED).booleanValue()) {
            if (world.isBlockPowered(blockPos)) {
                return true;
            }
            return this.func_176566_a(world, blockPos, iBlockState, bl, n + 1);
        }
        return false;
    }

    @Override
    protected void onNeighborChangedInternal(World world, BlockPos blockPos, IBlockState iBlockState, Block block) {
        boolean bl = iBlockState.getValue(POWERED);
        boolean bl2 = \u2603 = world.isBlockPowered(blockPos) || this.func_176566_a(world, blockPos, iBlockState, true, 0) || this.func_176566_a(world, blockPos, iBlockState, false, 0);
        if (\u2603 != bl) {
            world.setBlockState(blockPos, iBlockState.withProperty(POWERED, \u2603), 3);
            world.notifyNeighborsOfStateChange(blockPos.down(), this);
            if (iBlockState.getValue(SHAPE).isAscending()) {
                world.notifyNeighborsOfStateChange(blockPos.up(), this);
            }
        }
    }

    @Override
    public IProperty<BlockRailBase.EnumRailDirection> getShapeProperty() {
        return SHAPE;
    }

    @Override
    public IBlockState getStateFromMeta(int n) {
        return this.getDefaultState().withProperty(SHAPE, BlockRailBase.EnumRailDirection.byMetadata(n & 7)).withProperty(POWERED, (n & 8) > 0);
    }

    @Override
    public int getMetaFromState(IBlockState iBlockState) {
        int n = 0;
        n |= iBlockState.getValue(SHAPE).getMetadata();
        if (iBlockState.getValue(POWERED).booleanValue()) {
            n |= 8;
        }
        return n;
    }

    @Override
    protected BlockState createBlockState() {
        return new BlockState(this, SHAPE, POWERED);
    }
}

