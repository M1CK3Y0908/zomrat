/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.block;

import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.block.BlockBush;
import net.minecraft.block.BlockDirt;
import net.minecraft.block.IGrowable;
import net.minecraft.block.state.IBlockState;
import net.minecraft.init.Blocks;
import net.minecraft.util.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.gen.feature.WorldGenBigMushroom;
import net.minecraft.world.gen.feature.WorldGenerator;

public class BlockMushroom
extends BlockBush
implements IGrowable {
    protected BlockMushroom() {
        float f = 0.2f;
        this.setBlockBounds(0.5f - f, 0.0f, 0.5f - f, 0.5f + f, f * 2.0f, 0.5f + f);
        this.setTickRandomly(true);
    }

    /*
     * WARNING - void declaration
     */
    @Override
    public void updateTick(World world2, BlockPos object2, IBlockState iBlockState, Random random) {
        if (random.nextInt(25) == 0) {
            void var8_10;
            int n = 5;
            int n2 = 4;
            for (BlockPos blockPos : BlockPos.getAllInBoxMutable(((BlockPos)object2).add(-4, -1, -4), ((BlockPos)object2).add(4, 1, 4))) {
                if (world2.getBlockState(blockPos).getBlock() != this || --n > 0) continue;
                return;
            }
            Object \u26032 = ((BlockPos)object2).add(random.nextInt(3) - 1, random.nextInt(2) - random.nextInt(2), random.nextInt(3) - 1);
            boolean bl = false;
            while (var8_10 < 4) {
                if (world2.isAirBlock((BlockPos)\u26032) && this.canBlockStay(world2, (BlockPos)\u26032, this.getDefaultState())) {
                    object2 = \u26032;
                }
                \u26032 = ((BlockPos)object2).add(random.nextInt(3) - 1, random.nextInt(2) - random.nextInt(2), random.nextInt(3) - 1);
                ++var8_10;
            }
            if (world2.isAirBlock((BlockPos)\u26032) && this.canBlockStay(world2, (BlockPos)\u26032, this.getDefaultState())) {
                world2.setBlockState((BlockPos)\u26032, this.getDefaultState(), 2);
            }
        }
    }

    @Override
    public boolean canPlaceBlockAt(World world, BlockPos blockPos) {
        return super.canPlaceBlockAt(world, blockPos) && this.canBlockStay(world, blockPos, this.getDefaultState());
    }

    @Override
    protected boolean canPlaceBlockOn(Block block) {
        return block.isFullBlock();
    }

    @Override
    public boolean canBlockStay(World world, BlockPos blockPos, IBlockState iBlockState) {
        if (blockPos.getY() < 0 || blockPos.getY() >= 256) {
            return false;
        }
        \u2603 = world.getBlockState(blockPos.down());
        if (\u2603.getBlock() == Blocks.mycelium) {
            return true;
        }
        if (\u2603.getBlock() == Blocks.dirt && \u2603.getValue(BlockDirt.VARIANT) == BlockDirt.DirtType.PODZOL) {
            return true;
        }
        return world.getLight(blockPos) < 13 && this.canPlaceBlockOn(\u2603.getBlock());
    }

    public boolean generateBigMushroom(World world, BlockPos blockPos, IBlockState iBlockState, Random random) {
        world.setBlockToAir(blockPos);
        WorldGenBigMushroom worldGenBigMushroom = null;
        if (this == Blocks.brown_mushroom) {
            worldGenBigMushroom = new WorldGenBigMushroom(Blocks.brown_mushroom_block);
        } else if (this == Blocks.red_mushroom) {
            worldGenBigMushroom = new WorldGenBigMushroom(Blocks.red_mushroom_block);
        }
        if (worldGenBigMushroom != null && ((WorldGenerator)worldGenBigMushroom).generate(world, random, blockPos)) {
            return true;
        }
        world.setBlockState(blockPos, iBlockState, 3);
        return false;
    }

    @Override
    public boolean canGrow(World world, BlockPos blockPos, IBlockState iBlockState, boolean bl) {
        return true;
    }

    @Override
    public boolean canUseBonemeal(World world, Random random, BlockPos blockPos, IBlockState iBlockState) {
        return (double)random.nextFloat() < 0.4;
    }

    @Override
    public void grow(World world, Random random, BlockPos blockPos, IBlockState iBlockState) {
        this.generateBigMushroom(world, blockPos, iBlockState, random);
    }
}

