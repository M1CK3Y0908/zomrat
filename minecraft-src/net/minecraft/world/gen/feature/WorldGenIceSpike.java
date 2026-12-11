/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.gen.feature;

import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.init.Blocks;
import net.minecraft.util.BlockPos;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;
import net.minecraft.world.gen.feature.WorldGenerator;

public class WorldGenIceSpike
extends WorldGenerator {
    @Override
    public boolean generate(World world, Random random, BlockPos blockPos2) {
        int \u26032;
        int n;
        while (world.isAirBlock(blockPos2) && blockPos2.getY() > 2) {
            blockPos2 = blockPos2.down();
        }
        if (world.getBlockState(blockPos2).getBlock() != Blocks.snow) {
            return false;
        }
        blockPos2 = blockPos2.up(random.nextInt(4));
        int n2 = random.nextInt(4) + 7;
        \u2603 = n2 / 4 + random.nextInt(2);
        if (\u2603 > 1 && random.nextInt(60) == 0) {
            BlockPos blockPos2 = blockPos2.up(10 + random.nextInt(30));
        }
        for (n = 0; n < n2; ++n) {
            float f = (1.0f - (float)n / (float)n2) * (float)\u2603;
            \u26032 = MathHelper.ceiling_float_int(f);
            for (int i = -\u26032; i <= \u26032; ++i) {
                float f2 = (float)MathHelper.abs_int(i) - 0.25f;
                for (int j = -\u26032; j <= \u26032; ++j) {
                    float f3 = (float)MathHelper.abs_int(j) - 0.25f;
                    if ((i != 0 || j != 0) && f2 * f2 + f3 * f3 > f * f || (i == -\u26032 || i == \u26032 || j == -\u26032 || j == \u26032) && random.nextFloat() > 0.75f) continue;
                    Block \u26033 = world.getBlockState(blockPos2.add(i, n, j)).getBlock();
                    if (\u26033.getMaterial() == Material.air || \u26033 == Blocks.dirt || \u26033 == Blocks.snow || \u26033 == Blocks.ice) {
                        this.setBlockAndNotifyAdequately(world, blockPos2.add(i, n, j), Blocks.packed_ice.getDefaultState());
                    }
                    if (n == 0 || \u26032 <= 1 || (\u26033 = world.getBlockState(blockPos2.add(i, -n, j)).getBlock()).getMaterial() != Material.air && \u26033 != Blocks.dirt && \u26033 != Blocks.snow && \u26033 != Blocks.ice) continue;
                    this.setBlockAndNotifyAdequately(world, blockPos2.add(i, -n, j), Blocks.packed_ice.getDefaultState());
                }
            }
        }
        n = \u2603 - 1;
        if (n < 0) {
            n = 0;
        } else if (n > 1) {
            n = 1;
        }
        for (\u2603 = -n; \u2603 <= n; ++\u2603) {
            for (\u26032 = -n; \u26032 <= n; ++\u26032) {
                BlockPos blockPos3 = blockPos2.add(\u2603, -1, \u26032);
                int \u26034 = 50;
                if (Math.abs(\u2603) == 1 && Math.abs(\u26032) == 1) {
                    \u26034 = random.nextInt(5);
                }
                while (blockPos3.getY() > 50 && ((\u2603 = world.getBlockState(blockPos3).getBlock()).getMaterial() == Material.air || \u2603 == Blocks.dirt || \u2603 == Blocks.snow || \u2603 == Blocks.ice || \u2603 == Blocks.packed_ice)) {
                    this.setBlockAndNotifyAdequately(world, blockPos3, Blocks.packed_ice.getDefaultState());
                    blockPos3 = blockPos3.down();
                    if (--\u26034 > 0) continue;
                    blockPos3 = blockPos3.down(random.nextInt(5) + 1);
                    \u26034 = random.nextInt(5);
                }
            }
        }
        return true;
    }
}

