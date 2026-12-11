/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.block;

import java.util.List;
import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.block.properties.PropertyBool;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.IBlockState;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.Entity;
import net.minecraft.init.Blocks;
import net.minecraft.item.Item;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.BlockPos;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumWorldBlockLayer;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

public class BlockPane
extends Block {
    public static final PropertyBool NORTH = PropertyBool.create("north");
    public static final PropertyBool EAST = PropertyBool.create("east");
    public static final PropertyBool SOUTH = PropertyBool.create("south");
    public static final PropertyBool WEST = PropertyBool.create("west");
    private final boolean canDrop;

    protected BlockPane(Material material, boolean bl) {
        super(material);
        this.setDefaultState(this.blockState.getBaseState().withProperty(NORTH, false).withProperty(EAST, false).withProperty(SOUTH, false).withProperty(WEST, false));
        this.canDrop = bl;
        this.setCreativeTab(CreativeTabs.tabDecorations);
    }

    @Override
    public IBlockState getActualState(IBlockState iBlockState, IBlockAccess iBlockAccess, BlockPos blockPos) {
        return iBlockState.withProperty(NORTH, this.canPaneConnectToBlock(iBlockAccess.getBlockState(blockPos.north()).getBlock())).withProperty(SOUTH, this.canPaneConnectToBlock(iBlockAccess.getBlockState(blockPos.south()).getBlock())).withProperty(WEST, this.canPaneConnectToBlock(iBlockAccess.getBlockState(blockPos.west()).getBlock())).withProperty(EAST, this.canPaneConnectToBlock(iBlockAccess.getBlockState(blockPos.east()).getBlock()));
    }

    @Override
    public Item getItemDropped(IBlockState iBlockState, Random random, int n) {
        if (!this.canDrop) {
            return null;
        }
        return super.getItemDropped(iBlockState, random, n);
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
    public boolean shouldSideBeRendered(IBlockAccess iBlockAccess, BlockPos blockPos, EnumFacing enumFacing) {
        if (iBlockAccess.getBlockState(blockPos).getBlock() == this) {
            return false;
        }
        return super.shouldSideBeRendered(iBlockAccess, blockPos, enumFacing);
    }

    @Override
    public void addCollisionBoxesToList(World world, BlockPos blockPos, IBlockState iBlockState, AxisAlignedBB axisAlignedBB, List<AxisAlignedBB> list, Entity entity) {
        boolean bl = this.canPaneConnectToBlock(world.getBlockState(blockPos.north()).getBlock());
        \u2603 = this.canPaneConnectToBlock(world.getBlockState(blockPos.south()).getBlock());
        \u2603 = this.canPaneConnectToBlock(world.getBlockState(blockPos.west()).getBlock());
        \u2603 = this.canPaneConnectToBlock(world.getBlockState(blockPos.east()).getBlock());
        if (\u2603 && \u2603 || !\u2603 && !\u2603 && !bl && !\u2603) {
            this.setBlockBounds(0.0f, 0.0f, 0.4375f, 1.0f, 1.0f, 0.5625f);
            super.addCollisionBoxesToList(world, blockPos, iBlockState, axisAlignedBB, list, entity);
        } else if (\u2603) {
            this.setBlockBounds(0.0f, 0.0f, 0.4375f, 0.5f, 1.0f, 0.5625f);
            super.addCollisionBoxesToList(world, blockPos, iBlockState, axisAlignedBB, list, entity);
        } else if (\u2603) {
            this.setBlockBounds(0.5f, 0.0f, 0.4375f, 1.0f, 1.0f, 0.5625f);
            super.addCollisionBoxesToList(world, blockPos, iBlockState, axisAlignedBB, list, entity);
        }
        if (bl && \u2603 || !\u2603 && !\u2603 && !bl && !\u2603) {
            this.setBlockBounds(0.4375f, 0.0f, 0.0f, 0.5625f, 1.0f, 1.0f);
            super.addCollisionBoxesToList(world, blockPos, iBlockState, axisAlignedBB, list, entity);
        } else if (bl) {
            this.setBlockBounds(0.4375f, 0.0f, 0.0f, 0.5625f, 1.0f, 0.5f);
            super.addCollisionBoxesToList(world, blockPos, iBlockState, axisAlignedBB, list, entity);
        } else if (\u2603) {
            this.setBlockBounds(0.4375f, 0.0f, 0.5f, 0.5625f, 1.0f, 1.0f);
            super.addCollisionBoxesToList(world, blockPos, iBlockState, axisAlignedBB, list, entity);
        }
    }

    @Override
    public void setBlockBoundsForItemRender() {
        this.setBlockBounds(0.0f, 0.0f, 0.0f, 1.0f, 1.0f, 1.0f);
    }

    @Override
    public void setBlockBoundsBasedOnState(IBlockAccess iBlockAccess, BlockPos blockPos) {
        float f = 0.4375f;
        \u2603 = 0.5625f;
        \u2603 = 0.4375f;
        \u2603 = 0.5625f;
        boolean \u26032 = this.canPaneConnectToBlock(iBlockAccess.getBlockState(blockPos.north()).getBlock());
        boolean \u26033 = this.canPaneConnectToBlock(iBlockAccess.getBlockState(blockPos.south()).getBlock());
        boolean \u26034 = this.canPaneConnectToBlock(iBlockAccess.getBlockState(blockPos.west()).getBlock());
        boolean \u26035 = this.canPaneConnectToBlock(iBlockAccess.getBlockState(blockPos.east()).getBlock());
        if (\u26034 && \u26035 || !\u26034 && !\u26035 && !\u26032 && !\u26033) {
            f = 0.0f;
            \u2603 = 1.0f;
        } else if (\u26034) {
            f = 0.0f;
        } else if (\u26035) {
            \u2603 = 1.0f;
        }
        if (\u26032 && \u26033 || !\u26034 && !\u26035 && !\u26032 && !\u26033) {
            \u2603 = 0.0f;
            \u2603 = 1.0f;
        } else if (\u26032) {
            \u2603 = 0.0f;
        } else if (\u26033) {
            \u2603 = 1.0f;
        }
        this.setBlockBounds(f, 0.0f, \u2603, \u2603, 1.0f, \u2603);
    }

    public final boolean canPaneConnectToBlock(Block block) {
        return block.isFullBlock() || block == this || block == Blocks.glass || block == Blocks.stained_glass || block == Blocks.stained_glass_pane || block instanceof BlockPane;
    }

    @Override
    protected boolean canSilkHarvest() {
        return true;
    }

    @Override
    public EnumWorldBlockLayer getBlockLayer() {
        return EnumWorldBlockLayer.CUTOUT_MIPPED;
    }

    @Override
    public int getMetaFromState(IBlockState iBlockState) {
        return 0;
    }

    @Override
    protected BlockState createBlockState() {
        return new BlockState(this, NORTH, EAST, WEST, SOUTH);
    }
}

