/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.block;

import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.block.BlockBush;
import net.minecraft.block.BlockFarmland;
import net.minecraft.block.IGrowable;
import net.minecraft.block.properties.PropertyInteger;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.IBlockState;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.BlockPos;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

public class BlockCrops
extends BlockBush
implements IGrowable {
    public static final PropertyInteger AGE = PropertyInteger.create("age", 0, 7);

    protected BlockCrops() {
        this.setDefaultState(this.blockState.getBaseState().withProperty(AGE, 0));
        this.setTickRandomly(true);
        float f = 0.5f;
        this.setBlockBounds(0.5f - f, 0.0f, 0.5f - f, 0.5f + f, 0.25f, 0.5f + f);
        this.setCreativeTab(null);
        this.setHardness(0.0f);
        this.setStepSound(soundTypeGrass);
        this.disableStats();
    }

    @Override
    protected boolean canPlaceBlockOn(Block block) {
        return block == Blocks.farmland;
    }

    @Override
    public void updateTick(World world, BlockPos blockPos, IBlockState iBlockState, Random random) {
        super.updateTick(world, blockPos, iBlockState, random);
        if (world.getLightFromNeighbors(blockPos.up()) >= 9 && (\u2603 = iBlockState.getValue(AGE).intValue()) < 7 && random.nextInt((int)(25.0f / (\u2603 = BlockCrops.getGrowthChance(this, world, blockPos))) + 1) == 0) {
            world.setBlockState(blockPos, iBlockState.withProperty(AGE, \u2603 + 1), 2);
        }
    }

    public void grow(World world, BlockPos blockPos, IBlockState iBlockState) {
        int n = iBlockState.getValue(AGE) + MathHelper.getRandomIntegerInRange(world.rand, 2, 5);
        if (n > 7) {
            n = 7;
        }
        world.setBlockState(blockPos, iBlockState.withProperty(AGE, n), 2);
    }

    protected static float getGrowthChance(Block block, World world, BlockPos blockPos) {
        Object \u26033;
        float f = 1.0f;
        BlockPos \u26032 = blockPos.down();
        for (int i = -1; i <= 1; ++i) {
            for (\u2603 = -1; \u2603 <= 1; ++\u2603) {
                float f2 = 0.0f;
                \u26033 = world.getBlockState(\u26032.add(i, 0, \u2603));
                if (\u26033.getBlock() == Blocks.farmland) {
                    f2 = 1.0f;
                    if (\u26033.getValue(BlockFarmland.MOISTURE) > 0) {
                        f2 = 3.0f;
                    }
                }
                if (i != 0 || \u2603 != 0) {
                    f2 /= 4.0f;
                }
                f += f2;
            }
        }
        BlockPos blockPos2 = blockPos.north();
        \u2603 = blockPos.south();
        \u2603 = blockPos.west();
        \u26033 = blockPos.east();
        boolean \u26034 = block == world.getBlockState(\u2603).getBlock() || block == world.getBlockState((BlockPos)\u26033).getBlock();
        boolean bl = \u2603 = block == world.getBlockState(blockPos2).getBlock() || block == world.getBlockState(\u2603).getBlock();
        if (\u26034 && \u2603) {
            f /= 2.0f;
        } else {
            boolean bl2 = \u2603 = block == world.getBlockState(\u2603.north()).getBlock() || block == world.getBlockState(((BlockPos)\u26033).north()).getBlock() || block == world.getBlockState(((BlockPos)\u26033).south()).getBlock() || block == world.getBlockState(\u2603.south()).getBlock();
            if (\u2603) {
                f /= 2.0f;
            }
        }
        return f;
    }

    @Override
    public boolean canBlockStay(World world, BlockPos blockPos, IBlockState iBlockState) {
        return (world.getLight(blockPos) >= 8 || world.canSeeSky(blockPos)) && this.canPlaceBlockOn(world.getBlockState(blockPos.down()).getBlock());
    }

    protected Item getSeed() {
        return Items.wheat_seeds;
    }

    protected Item getCrop() {
        return Items.wheat;
    }

    @Override
    public void dropBlockAsItemWithChance(World world, BlockPos blockPos, IBlockState iBlockState, float f, int n) {
        super.dropBlockAsItemWithChance(world, blockPos, iBlockState, f, 0);
        if (world.isRemote) {
            return;
        }
        \u2603 = iBlockState.getValue(AGE);
        if (\u2603 >= 7) {
            \u2603 = 3 + n;
            for (\u2603 = 0; \u2603 < \u2603; ++\u2603) {
                if (world.rand.nextInt(15) > \u2603) continue;
                BlockCrops.spawnAsEntity(world, blockPos, new ItemStack(this.getSeed(), 1, 0));
            }
        }
    }

    @Override
    public Item getItemDropped(IBlockState iBlockState, Random random, int n) {
        if (iBlockState.getValue(AGE) == 7) {
            return this.getCrop();
        }
        return this.getSeed();
    }

    @Override
    public Item getItem(World world, BlockPos blockPos) {
        return this.getSeed();
    }

    @Override
    public boolean canGrow(World world, BlockPos blockPos, IBlockState iBlockState, boolean bl) {
        return iBlockState.getValue(AGE) < 7;
    }

    @Override
    public boolean canUseBonemeal(World world, Random random, BlockPos blockPos, IBlockState iBlockState) {
        return true;
    }

    @Override
    public void grow(World world, Random random, BlockPos blockPos, IBlockState iBlockState) {
        this.grow(world, blockPos, iBlockState);
    }

    @Override
    public IBlockState getStateFromMeta(int n) {
        return this.getDefaultState().withProperty(AGE, n);
    }

    @Override
    public int getMetaFromState(IBlockState iBlockState) {
        return iBlockState.getValue(AGE);
    }

    @Override
    protected BlockState createBlockState() {
        return new BlockState(this, AGE);
    }
}

