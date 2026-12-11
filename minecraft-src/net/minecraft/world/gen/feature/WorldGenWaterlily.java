/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.gen.feature;

import java.util.Random;
import net.minecraft.init.Blocks;
import net.minecraft.util.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.gen.feature.WorldGenerator;

public class WorldGenWaterlily
extends WorldGenerator {
    @Override
    public boolean generate(World world, Random random, BlockPos blockPos) {
        for (int i = 0; i < 10; ++i) {
            \u2603 = blockPos.getX() + random.nextInt(8) - random.nextInt(8);
            if (!world.isAirBlock(new BlockPos(\u2603, \u2603 = blockPos.getY() + random.nextInt(4) - random.nextInt(4), \u2603 = blockPos.getZ() + random.nextInt(8) - random.nextInt(8))) || !Blocks.waterlily.canPlaceBlockAt(world, new BlockPos(\u2603, \u2603, \u2603))) continue;
            world.setBlockState(new BlockPos(\u2603, \u2603, \u2603), Blocks.waterlily.getDefaultState(), 2);
        }
        return true;
    }
}

