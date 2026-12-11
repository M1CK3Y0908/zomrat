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

public class WorldGenLiquids
extends WorldGenerator {
    private Block block;

    public WorldGenLiquids(Block block) {
        this.block = block;
    }

    @Override
    public boolean generate(World world, Random random, BlockPos blockPos) {
        if (world.getBlockState(blockPos.up()).getBlock() != Blocks.stone) {
            return false;
        }
        if (world.getBlockState(blockPos.down()).getBlock() != Blocks.stone) {
            return false;
        }
        if (world.getBlockState(blockPos).getBlock().getMaterial() != Material.air && world.getBlockState(blockPos).getBlock() != Blocks.stone) {
            return false;
        }
        int n = 0;
        if (world.getBlockState(blockPos.west()).getBlock() == Blocks.stone) {
            ++n;
        }
        if (world.getBlockState(blockPos.east()).getBlock() == Blocks.stone) {
            ++n;
        }
        if (world.getBlockState(blockPos.north()).getBlock() == Blocks.stone) {
            ++n;
        }
        if (world.getBlockState(blockPos.south()).getBlock() == Blocks.stone) {
            ++n;
        }
        \u2603 = 0;
        if (world.isAirBlock(blockPos.west())) {
            ++\u2603;
        }
        if (world.isAirBlock(blockPos.east())) {
            ++\u2603;
        }
        if (world.isAirBlock(blockPos.north())) {
            ++\u2603;
        }
        if (world.isAirBlock(blockPos.south())) {
            ++\u2603;
        }
        if (n == 3 && \u2603 == 1) {
            world.setBlockState(blockPos, this.block.getDefaultState(), 2);
            world.forceBlockUpdateTick(this.block, blockPos, random);
        }
        return true;
    }
}

