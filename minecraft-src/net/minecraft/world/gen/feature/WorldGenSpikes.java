/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.gen.feature;

import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.entity.item.EntityEnderCrystal;
import net.minecraft.init.Blocks;
import net.minecraft.util.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.gen.feature.WorldGenerator;

public class WorldGenSpikes
extends WorldGenerator {
    private Block baseBlockRequired;

    public WorldGenSpikes(Block block) {
        this.baseBlockRequired = block;
    }

    @Override
    public boolean generate(World world, Random random, BlockPos blockPos) {
        if (!world.isAirBlock(blockPos) || world.getBlockState(blockPos.down()).getBlock() != this.baseBlockRequired) {
            return false;
        }
        int n = random.nextInt(32) + 6;
        \u2603 = random.nextInt(4) + 1;
        BlockPos.MutableBlockPos \u26032 = new BlockPos.MutableBlockPos();
        for (\u2603 = blockPos.getX() - \u2603; \u2603 <= blockPos.getX() + \u2603; ++\u2603) {
            for (\u2603 = blockPos.getZ() - \u2603; \u2603 <= blockPos.getZ() + \u2603; ++\u2603) {
                \u2603 = \u2603 - blockPos.getX();
                if (\u2603 * \u2603 + (\u2603 = \u2603 - blockPos.getZ()) * \u2603 > \u2603 * \u2603 + 1 || world.getBlockState(\u26032.set(\u2603, blockPos.getY() - 1, \u2603)).getBlock() == this.baseBlockRequired) continue;
                return false;
            }
        }
        for (\u2603 = blockPos.getY(); \u2603 < blockPos.getY() + n && \u2603 < 256; ++\u2603) {
            for (\u2603 = blockPos.getX() - \u2603; \u2603 <= blockPos.getX() + \u2603; ++\u2603) {
                for (\u2603 = blockPos.getZ() - \u2603; \u2603 <= blockPos.getZ() + \u2603; ++\u2603) {
                    \u2603 = \u2603 - blockPos.getX();
                    if (\u2603 * \u2603 + (\u2603 = \u2603 - blockPos.getZ()) * \u2603 > \u2603 * \u2603 + 1) continue;
                    world.setBlockState(new BlockPos(\u2603, \u2603, \u2603), Blocks.obsidian.getDefaultState(), 2);
                }
            }
        }
        EntityEnderCrystal \u26033 = new EntityEnderCrystal(world);
        \u26033.setLocationAndAngles((float)blockPos.getX() + 0.5f, blockPos.getY() + n, (float)blockPos.getZ() + 0.5f, random.nextFloat() * 360.0f, 0.0f);
        world.spawnEntityInWorld(\u26033);
        world.setBlockState(blockPos.up(n), Blocks.bedrock.getDefaultState(), 2);
        return true;
    }
}

