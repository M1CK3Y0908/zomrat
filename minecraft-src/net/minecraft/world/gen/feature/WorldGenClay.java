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

public class WorldGenClay
extends WorldGenerator {
    private Block field_150546_a = Blocks.clay;
    private int numberOfBlocks;

    public WorldGenClay(int n) {
        this.numberOfBlocks = n;
    }

    @Override
    public boolean generate(World world, Random random, BlockPos blockPos) {
        if (world.getBlockState(blockPos).getBlock().getMaterial() != Material.water) {
            return false;
        }
        int n = random.nextInt(this.numberOfBlocks - 2) + 2;
        \u2603 = 1;
        for (\u2603 = blockPos.getX() - n; \u2603 <= blockPos.getX() + n; ++\u2603) {
            for (\u2603 = blockPos.getZ() - n; \u2603 <= blockPos.getZ() + n; ++\u2603) {
                \u2603 = \u2603 - blockPos.getX();
                if (\u2603 * \u2603 + (\u2603 = \u2603 - blockPos.getZ()) * \u2603 > n * n) continue;
                for (\u2603 = blockPos.getY() - \u2603; \u2603 <= blockPos.getY() + \u2603; ++\u2603) {
                    BlockPos blockPos2 = new BlockPos(\u2603, \u2603, \u2603);
                    Block \u26032 = world.getBlockState(blockPos2).getBlock();
                    if (\u26032 != Blocks.dirt && \u26032 != Blocks.clay) continue;
                    world.setBlockState(blockPos2, this.field_150546_a.getDefaultState(), 2);
                }
            }
        }
        return true;
    }
}

