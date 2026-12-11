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

public class WorldGenBlockBlob
extends WorldGenerator {
    private final Block field_150545_a;
    private final int field_150544_b;

    public WorldGenBlockBlob(Block block, int n) {
        super(false);
        this.field_150545_a = block;
        this.field_150544_b = n;
    }

    @Override
    public boolean generate(World world, Random random, BlockPos blockPos2) {
        while (blockPos2.getY() > 3 && (world.isAirBlock(blockPos2.down()) || (\u2603 = world.getBlockState(blockPos2.down()).getBlock()) != Blocks.grass && \u2603 != Blocks.dirt && \u2603 != Blocks.stone)) {
            blockPos2 = blockPos2.down();
        }
        if (blockPos2.getY() <= 3) {
            return false;
        }
        int n = this.field_150544_b;
        for (\u2603 = 0; n >= 0 && \u2603 < 3; ++\u2603) {
            BlockPos blockPos2;
            \u2603 = n + random.nextInt(2);
            \u2603 = n + random.nextInt(2);
            \u2603 = n + random.nextInt(2);
            float f = (float)(\u2603 + \u2603 + \u2603) * 0.333f + 0.5f;
            for (BlockPos blockPos3 : BlockPos.getAllInBox(blockPos2.add(-\u2603, -\u2603, -\u2603), blockPos2.add(\u2603, \u2603, \u2603))) {
                if (!(blockPos3.distanceSq(blockPos2) <= (double)(f * f))) continue;
                world.setBlockState(blockPos3, this.field_150545_a.getDefaultState(), 4);
            }
            blockPos2 = blockPos2.add(-(n + 1) + random.nextInt(2 + n * 2), 0 - random.nextInt(2), -(n + 1) + random.nextInt(2 + n * 2));
        }
        return true;
    }
}

