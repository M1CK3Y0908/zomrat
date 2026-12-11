/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.gen.feature;

import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraft.util.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.gen.feature.WorldGenerator;

public class WorldGenIcePath
extends WorldGenerator {
    private Block block = Blocks.packed_ice;
    private int basePathWidth;

    public WorldGenIcePath(int n) {
        this.basePathWidth = n;
    }

    @Override
    public boolean generate(World world, Random random, BlockPos blockPos) {
        while (world.isAirBlock(blockPos) && blockPos.getY() > 2) {
            blockPos = blockPos.down();
        }
        if (world.getBlockState(blockPos).getBlock() != Blocks.snow) {
            return false;
        }
        int n = random.nextInt(this.basePathWidth - 2) + 2;
        \u2603 = 1;
        for (\u2603 = blockPos.getX() - n; \u2603 <= blockPos.getX() + n; ++\u2603) {
            for (\u2603 = blockPos.getZ() - n; \u2603 <= blockPos.getZ() + n; ++\u2603) {
                \u2603 = \u2603 - blockPos.getX();
                if (\u2603 * \u2603 + (\u2603 = \u2603 - blockPos.getZ()) * \u2603 > n * n) continue;
                for (\u2603 = blockPos.getY() - \u2603; \u2603 <= blockPos.getY() + \u2603; ++\u2603) {
                    BlockPos blockPos2 = new BlockPos(\u2603, \u2603, \u2603);
                    Block \u26032 = world.getBlockState(blockPos2).getBlock();
                    if (\u26032 != Blocks.dirt && \u26032 != Blocks.snow && \u26032 != Blocks.ice) continue;
                    world.setBlockState(blockPos2, this.block.getDefaultState(), 2);
                }
            }
        }
        return true;
    }
}

