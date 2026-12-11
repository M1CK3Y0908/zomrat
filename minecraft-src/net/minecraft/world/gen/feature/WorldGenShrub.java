/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.gen.feature;

import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.init.Blocks;
import net.minecraft.util.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.gen.feature.WorldGenTrees;

public class WorldGenShrub
extends WorldGenTrees {
    private final IBlockState leavesMetadata;
    private final IBlockState woodMetadata;

    public WorldGenShrub(IBlockState iBlockState, IBlockState iBlockState2) {
        super(false);
        this.woodMetadata = iBlockState;
        this.leavesMetadata = iBlockState2;
    }

    @Override
    public boolean generate(World world, Random random, BlockPos blockPos2) {
        while (((\u2603 = world.getBlockState(blockPos2).getBlock()).getMaterial() == Material.air || \u2603.getMaterial() == Material.leaves) && blockPos2.getY() > 0) {
            blockPos2 = blockPos2.down();
        }
        Block block = world.getBlockState(blockPos2).getBlock();
        if (block == Blocks.dirt || block == Blocks.grass) {
            BlockPos blockPos2 = blockPos2.up();
            this.setBlockAndNotifyAdequately(world, blockPos2, this.woodMetadata);
            for (int i = blockPos2.getY(); i <= blockPos2.getY() + 2; ++i) {
                \u2603 = i - blockPos2.getY();
                \u2603 = 2 - \u2603;
                for (\u2603 = blockPos2.getX() - \u2603; \u2603 <= blockPos2.getX() + \u2603; ++\u2603) {
                    \u2603 = \u2603 - blockPos2.getX();
                    for (\u2603 = blockPos2.getZ() - \u2603; \u2603 <= blockPos2.getZ() + \u2603; ++\u2603) {
                        \u2603 = \u2603 - blockPos2.getZ();
                        if (Math.abs(\u2603) == \u2603 && Math.abs(\u2603) == \u2603 && random.nextInt(2) == 0 || world.getBlockState(\u2603 = new BlockPos(\u2603, i, \u2603)).getBlock().isFullBlock()) continue;
                        this.setBlockAndNotifyAdequately(world, \u2603, this.leavesMetadata);
                    }
                }
            }
        }
        return true;
    }
}

