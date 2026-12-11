/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.block;

import java.util.List;
import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.block.BlockPistonBase;
import net.minecraft.block.material.Material;
import net.minecraft.block.properties.PropertyBool;
import net.minecraft.block.properties.PropertyDirection;
import net.minecraft.block.properties.PropertyEnum;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.item.Item;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.BlockPos;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.IStringSerializable;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

public class BlockPistonExtension
extends Block {
    public static final PropertyDirection FACING = PropertyDirection.create("facing");
    public static final PropertyEnum<EnumPistonType> TYPE = PropertyEnum.create("type", EnumPistonType.class);
    public static final PropertyBool SHORT = PropertyBool.create("short");

    public BlockPistonExtension() {
        super(Material.piston);
        this.setDefaultState(this.blockState.getBaseState().withProperty(FACING, EnumFacing.NORTH).withProperty(TYPE, EnumPistonType.DEFAULT).withProperty(SHORT, false));
        this.setStepSound(soundTypePiston);
        this.setHardness(0.5f);
    }

    @Override
    public void onBlockHarvested(World world, BlockPos blockPos, IBlockState iBlockState, EntityPlayer entityPlayer) {
        if (entityPlayer.capabilities.isCreativeMode && (\u2603 = iBlockState.getValue(FACING)) != null && ((\u2603 = world.getBlockState(\u2603 = blockPos.offset(\u2603.getOpposite())).getBlock()) == Blocks.piston || \u2603 == Blocks.sticky_piston)) {
            world.setBlockToAir(\u2603);
        }
        super.onBlockHarvested(world, blockPos, iBlockState, entityPlayer);
    }

    @Override
    public void breakBlock(World world, BlockPos \u260322, IBlockState iBlockState) {
        super.breakBlock(world, \u260322, iBlockState);
        EnumFacing enumFacing = iBlockState.getValue(FACING).getOpposite();
        BlockPos \u260322 = \u260322.offset(enumFacing);
        IBlockState \u26033 = world.getBlockState(\u260322);
        if ((\u26033.getBlock() == Blocks.piston || \u26033.getBlock() == Blocks.sticky_piston) && \u26033.getValue(BlockPistonBase.EXTENDED).booleanValue()) {
            \u26033.getBlock().dropBlockAsItem(world, \u260322, \u26033, 0);
            world.setBlockToAir(\u260322);
        }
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
    public boolean canPlaceBlockAt(World world, BlockPos blockPos) {
        return false;
    }

    @Override
    public boolean canPlaceBlockOnSide(World world, BlockPos blockPos, EnumFacing enumFacing) {
        return false;
    }

    @Override
    public int quantityDropped(Random random) {
        return 0;
    }

    @Override
    public void addCollisionBoxesToList(World world, BlockPos blockPos, IBlockState iBlockState, AxisAlignedBB axisAlignedBB, List<AxisAlignedBB> list, Entity entity) {
        this.applyHeadBounds(iBlockState);
        super.addCollisionBoxesToList(world, blockPos, iBlockState, axisAlignedBB, list, entity);
        this.applyCoreBounds(iBlockState);
        super.addCollisionBoxesToList(world, blockPos, iBlockState, axisAlignedBB, list, entity);
        this.setBlockBounds(0.0f, 0.0f, 0.0f, 1.0f, 1.0f, 1.0f);
    }

    private void applyCoreBounds(IBlockState iBlockState) {
        float f = 0.25f;
        \u2603 = 0.375f;
        \u2603 = 0.625f;
        \u2603 = 0.25f;
        \u2603 = 0.75f;
        switch (iBlockState.getValue(FACING)) {
            case DOWN: {
                this.setBlockBounds(0.375f, 0.25f, 0.375f, 0.625f, 1.0f, 0.625f);
                break;
            }
            case UP: {
                this.setBlockBounds(0.375f, 0.0f, 0.375f, 0.625f, 0.75f, 0.625f);
                break;
            }
            case NORTH: {
                this.setBlockBounds(0.25f, 0.375f, 0.25f, 0.75f, 0.625f, 1.0f);
                break;
            }
            case SOUTH: {
                this.setBlockBounds(0.25f, 0.375f, 0.0f, 0.75f, 0.625f, 0.75f);
                break;
            }
            case WEST: {
                this.setBlockBounds(0.375f, 0.25f, 0.25f, 0.625f, 0.75f, 1.0f);
                break;
            }
            case EAST: {
                this.setBlockBounds(0.0f, 0.375f, 0.25f, 0.75f, 0.625f, 0.75f);
            }
        }
    }

    @Override
    public void setBlockBoundsBasedOnState(IBlockAccess iBlockAccess, BlockPos blockPos) {
        this.applyHeadBounds(iBlockAccess.getBlockState(blockPos));
    }

    public void applyHeadBounds(IBlockState iBlockState) {
        float f = 0.25f;
        EnumFacing \u26032 = iBlockState.getValue(FACING);
        if (\u26032 == null) {
            return;
        }
        switch (\u26032) {
            case DOWN: {
                this.setBlockBounds(0.0f, 0.0f, 0.0f, 1.0f, 0.25f, 1.0f);
                break;
            }
            case UP: {
                this.setBlockBounds(0.0f, 0.75f, 0.0f, 1.0f, 1.0f, 1.0f);
                break;
            }
            case NORTH: {
                this.setBlockBounds(0.0f, 0.0f, 0.0f, 1.0f, 1.0f, 0.25f);
                break;
            }
            case SOUTH: {
                this.setBlockBounds(0.0f, 0.0f, 0.75f, 1.0f, 1.0f, 1.0f);
                break;
            }
            case WEST: {
                this.setBlockBounds(0.0f, 0.0f, 0.0f, 0.25f, 1.0f, 1.0f);
                break;
            }
            case EAST: {
                this.setBlockBounds(0.75f, 0.0f, 0.0f, 1.0f, 1.0f, 1.0f);
            }
        }
    }

    @Override
    public void onNeighborBlockChange(World world, BlockPos blockPos, IBlockState iBlockState, Block block) {
        EnumFacing enumFacing = iBlockState.getValue(FACING);
        BlockPos \u26032 = blockPos.offset(enumFacing.getOpposite());
        IBlockState \u26033 = world.getBlockState(\u26032);
        if (\u26033.getBlock() != Blocks.piston && \u26033.getBlock() != Blocks.sticky_piston) {
            world.setBlockToAir(blockPos);
        } else {
            \u26033.getBlock().onNeighborBlockChange(world, \u26032, \u26033, block);
        }
    }

    @Override
    public boolean shouldSideBeRendered(IBlockAccess iBlockAccess, BlockPos blockPos, EnumFacing enumFacing) {
        return true;
    }

    public static EnumFacing getFacing(int n) {
        \u2603 = n & 7;
        if (\u2603 > 5) {
            return null;
        }
        return EnumFacing.getFront(\u2603);
    }

    @Override
    public Item getItem(World world, BlockPos blockPos) {
        if (world.getBlockState(blockPos).getValue(TYPE) == EnumPistonType.STICKY) {
            return Item.getItemFromBlock(Blocks.sticky_piston);
        }
        return Item.getItemFromBlock(Blocks.piston);
    }

    @Override
    public IBlockState getStateFromMeta(int n) {
        return this.getDefaultState().withProperty(FACING, BlockPistonExtension.getFacing(n)).withProperty(TYPE, (n & 8) > 0 ? EnumPistonType.STICKY : EnumPistonType.DEFAULT);
    }

    @Override
    public int getMetaFromState(IBlockState iBlockState) {
        int n = 0;
        n |= iBlockState.getValue(FACING).getIndex();
        if (iBlockState.getValue(TYPE) == EnumPistonType.STICKY) {
            n |= 8;
        }
        return n;
    }

    @Override
    protected BlockState createBlockState() {
        return new BlockState(this, FACING, TYPE, SHORT);
    }

    public static enum EnumPistonType implements IStringSerializable
    {
        DEFAULT("normal"),
        STICKY("sticky");

        private final String VARIANT;

        private EnumPistonType(String string2) {
            this.VARIANT = string2;
        }

        public String toString() {
            return this.VARIANT;
        }

        @Override
        public String getName() {
            return this.VARIANT;
        }
    }
}

