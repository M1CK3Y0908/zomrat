/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.block;

import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.block.BlockDirectional;
import net.minecraft.block.BlockPlanks;
import net.minecraft.block.IGrowable;
import net.minecraft.block.material.Material;
import net.minecraft.block.properties.PropertyInteger;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.EnumDyeColor;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.BlockPos;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumWorldBlockLayer;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

public class BlockCocoa
extends BlockDirectional
implements IGrowable {
    public static final PropertyInteger AGE = PropertyInteger.create("age", 0, 2);

    public BlockCocoa() {
        super(Material.plants);
        this.setDefaultState(this.blockState.getBaseState().withProperty(FACING, EnumFacing.NORTH).withProperty(AGE, 0));
        this.setTickRandomly(true);
    }

    @Override
    public void updateTick(World world, BlockPos blockPos, IBlockState iBlockState, Random random) {
        if (!this.canBlockStay(world, blockPos, iBlockState)) {
            this.dropBlock(world, blockPos, iBlockState);
        } else if (world.rand.nextInt(5) == 0 && (\u2603 = iBlockState.getValue(AGE).intValue()) < 2) {
            world.setBlockState(blockPos, iBlockState.withProperty(AGE, \u2603 + 1), 2);
        }
    }

    public boolean canBlockStay(World world, BlockPos blockPos, IBlockState iBlockState) {
        \u2603 = world.getBlockState(blockPos = blockPos.offset(iBlockState.getValue(FACING)));
        return \u2603.getBlock() == Blocks.log && \u2603.getValue(BlockPlanks.VARIANT) == BlockPlanks.EnumType.JUNGLE;
    }

    @Override
    public boolean isFullCube() {
        return false;
    }

    @Override
    public boolean isOpaqueCube() {
        return false;
    }

    @Override
    public AxisAlignedBB getCollisionBoundingBox(World world, BlockPos blockPos, IBlockState iBlockState) {
        this.setBlockBoundsBasedOnState(world, blockPos);
        return super.getCollisionBoundingBox(world, blockPos, iBlockState);
    }

    @Override
    public AxisAlignedBB getSelectedBoundingBox(World world, BlockPos blockPos) {
        this.setBlockBoundsBasedOnState(world, blockPos);
        return super.getSelectedBoundingBox(world, blockPos);
    }

    @Override
    public void setBlockBoundsBasedOnState(IBlockAccess iBlockAccess, BlockPos blockPos) {
        IBlockState iBlockState = iBlockAccess.getBlockState(blockPos);
        EnumFacing \u26032 = iBlockState.getValue(FACING);
        int \u26033 = iBlockState.getValue(AGE);
        int \u26034 = 4 + \u26033 * 2;
        int \u26035 = 5 + \u26033 * 2;
        float \u26036 = (float)\u26034 / 2.0f;
        switch (\u26032) {
            case SOUTH: {
                this.setBlockBounds((8.0f - \u26036) / 16.0f, (12.0f - (float)\u26035) / 16.0f, (15.0f - (float)\u26034) / 16.0f, (8.0f + \u26036) / 16.0f, 0.75f, 0.9375f);
                break;
            }
            case NORTH: {
                this.setBlockBounds((8.0f - \u26036) / 16.0f, (12.0f - (float)\u26035) / 16.0f, 0.0625f, (8.0f + \u26036) / 16.0f, 0.75f, (1.0f + (float)\u26034) / 16.0f);
                break;
            }
            case WEST: {
                this.setBlockBounds(0.0625f, (12.0f - (float)\u26035) / 16.0f, (8.0f - \u26036) / 16.0f, (1.0f + (float)\u26034) / 16.0f, 0.75f, (8.0f + \u26036) / 16.0f);
                break;
            }
            case EAST: {
                this.setBlockBounds((15.0f - (float)\u26034) / 16.0f, (12.0f - (float)\u26035) / 16.0f, (8.0f - \u26036) / 16.0f, 0.9375f, 0.75f, (8.0f + \u26036) / 16.0f);
            }
        }
    }

    @Override
    public void onBlockPlacedBy(World world, BlockPos blockPos, IBlockState iBlockState, EntityLivingBase entityLivingBase, ItemStack itemStack) {
        EnumFacing enumFacing = EnumFacing.fromAngle(entityLivingBase.rotationYaw);
        world.setBlockState(blockPos, iBlockState.withProperty(FACING, enumFacing), 2);
    }

    @Override
    public IBlockState onBlockPlaced(World world, BlockPos blockPos, EnumFacing enumFacing2, float f, float f2, float f3, int n, EntityLivingBase entityLivingBase) {
        EnumFacing enumFacing2;
        if (!enumFacing2.getAxis().isHorizontal()) {
            enumFacing2 = EnumFacing.NORTH;
        }
        return this.getDefaultState().withProperty(FACING, enumFacing2.getOpposite()).withProperty(AGE, 0);
    }

    @Override
    public void onNeighborBlockChange(World world, BlockPos blockPos, IBlockState iBlockState, Block block) {
        if (!this.canBlockStay(world, blockPos, iBlockState)) {
            this.dropBlock(world, blockPos, iBlockState);
        }
    }

    private void dropBlock(World world, BlockPos blockPos, IBlockState iBlockState) {
        world.setBlockState(blockPos, Blocks.air.getDefaultState(), 3);
        this.dropBlockAsItem(world, blockPos, iBlockState, 0);
    }

    @Override
    public void dropBlockAsItemWithChance(World world, BlockPos blockPos, IBlockState iBlockState, float f, int n) {
        \u2603 = iBlockState.getValue(AGE);
        \u2603 = 1;
        if (\u2603 >= 2) {
            \u2603 = 3;
        }
        for (\u2603 = 0; \u2603 < \u2603; ++\u2603) {
            BlockCocoa.spawnAsEntity(world, blockPos, new ItemStack(Items.dye, 1, EnumDyeColor.BROWN.getDyeDamage()));
        }
    }

    @Override
    public Item getItem(World world, BlockPos blockPos) {
        return Items.dye;
    }

    @Override
    public int getDamageValue(World world, BlockPos blockPos) {
        return EnumDyeColor.BROWN.getDyeDamage();
    }

    @Override
    public boolean canGrow(World world, BlockPos blockPos, IBlockState iBlockState, boolean bl) {
        return iBlockState.getValue(AGE) < 2;
    }

    @Override
    public boolean canUseBonemeal(World world, Random random, BlockPos blockPos, IBlockState iBlockState) {
        return true;
    }

    @Override
    public void grow(World world, Random random, BlockPos blockPos, IBlockState iBlockState) {
        world.setBlockState(blockPos, iBlockState.withProperty(AGE, iBlockState.getValue(AGE) + 1), 2);
    }

    @Override
    public EnumWorldBlockLayer getBlockLayer() {
        return EnumWorldBlockLayer.CUTOUT;
    }

    @Override
    public IBlockState getStateFromMeta(int n) {
        return this.getDefaultState().withProperty(FACING, EnumFacing.getHorizontal(n)).withProperty(AGE, (n & 0xF) >> 2);
    }

    @Override
    public int getMetaFromState(IBlockState iBlockState) {
        int n = 0;
        n |= iBlockState.getValue(FACING).getHorizontalIndex();
        return n |= iBlockState.getValue(AGE) << 2;
    }

    @Override
    protected BlockState createBlockState() {
        return new BlockState(this, FACING, AGE);
    }
}

