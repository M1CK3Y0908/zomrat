/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.gen.feature;

import java.util.Random;
import net.minecraft.block.material.Material;
import net.minecraft.init.Blocks;
import net.minecraft.util.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.gen.feature.WorldGenerator;

public class WorldGenReed
extends WorldGenerator {
    @Override
    public boolean generate(World world, Random random, BlockPos blockPos) {
        for (int i = 0; i < 20; ++i) {
            BlockPos blockPos2 = blockPos.add(random.nextInt(4) - random.nextInt(4), 0, random.nextInt(4) - random.nextInt(4));
            if (!world.isAirBlock(blockPos2) || world.getBlockState((\u2603 = blockPos2.down()).west()).getBlock().getMaterial() != Material.water && world.getBlockState(\u2603.east()).getBlock().getMaterial() != Material.water && world.getBlockState(\u2603.north()).getBlock().getMaterial() != Material.water && world.getBlockState(\u2603.south()).getBlock().getMaterial() != Material.water) continue;
            int \u26032 = 2 + random.nextInt(random.nextInt(3) + 1);
            for (int j = 0; j < \u26032; ++j) {
                if (!Blocks.reeds.canBlockStay(world, blockPos2)) continue;
                world.setBlockState(blockPos2.up(j), Blocks.reeds.getDefaultState(), 2);
            }
        }
        return true;
    }
}

