/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.gen.feature;

import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.init.Blocks;
import net.minecraft.util.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.gen.feature.WorldGenerator;

public class WorldGenSand
extends WorldGenerator {
    private Block block;
    private int radius;

    public WorldGenSand(Block block, int n) {
        this.block = block;
        this.radius = n;
    }

    @Override
    public boolean generate(World world, Random random, BlockPos blockPos) {
        if (world.getBlockState(blockPos).getBlock().getMaterial() != Material.water) {
            return false;
        }
        int n = random.nextInt(this.radius - 2) + 2;
        \u2603 = 2;
        for (\u2603 = blockPos.getX() - n; \u2603 <= blockPos.getX() + n; ++\u2603) {
            for (\u2603 = blockPos.getZ() - n; \u2603 <= blockPos.getZ() + n; ++\u2603) {
                \u2603 = \u2603 - blockPos.getX();
                if (\u2603 * \u2603 + (\u2603 = \u2603 - blockPos.getZ()) * \u2603 > n * n) continue;
                for (\u2603 = blockPos.getY() - \u2603; \u2603 <= blockPos.getY() + \u2603; ++\u2603) {
                    BlockPos blockPos2 = new BlockPos(\u2603, \u2603, \u2603);
                    Block \u26032 = world.getBlockState(blockPos2).getBlock();
                    if (\u26032 != Blocks.dirt && \u26032 != Blocks.grass) continue;
                    world.setBlockState(blockPos2, this.block.getDefaultState(), 2);
                }
            }
        }
        return true;
    }
}

