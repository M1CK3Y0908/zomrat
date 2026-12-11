/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.biome;

import java.util.Random;
import net.minecraft.block.BlockFlower;
import net.minecraft.block.material.Material;
import net.minecraft.entity.monster.EntitySlime;
import net.minecraft.init.Blocks;
import net.minecraft.util.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.biome.BiomeGenBase;
import net.minecraft.world.chunk.ChunkPrimer;
import net.minecraft.world.gen.feature.WorldGenAbstractTree;

public class BiomeGenSwamp
extends BiomeGenBase {
    protected BiomeGenSwamp(int n) {
        super(n);
        this.theBiomeDecorator.treesPerChunk = 2;
        this.theBiomeDecorator.flowersPerChunk = 1;
        this.theBiomeDecorator.deadBushPerChunk = 1;
        this.theBiomeDecorator.mushroomsPerChunk = 8;
        this.theBiomeDecorator.reedsPerChunk = 10;
        this.theBiomeDecorator.clayPerChunk = 1;
        this.theBiomeDecorator.waterlilyPerChunk = 4;
        this.theBiomeDecorator.sandPerChunk2 = 0;
        this.theBiomeDecorator.sandPerChunk = 0;
        this.theBiomeDecorator.grassPerChunk = 5;
        this.waterColorMultiplier = 14745518;
        this.spawnableMonsterList.add(new BiomeGenBase.SpawnListEntry(EntitySlime.class, 1, 1, 1));
    }

    @Override
    public WorldGenAbstractTree genBigTreeChance(Random random) {
        return this.worldGeneratorSwamp;
    }

    @Override
    public int getGrassColorAtPos(BlockPos blockPos) {
        double d = GRASS_COLOR_NOISE.func_151601_a((double)blockPos.getX() * 0.0225, (double)blockPos.getZ() * 0.0225);
        if (d < -0.1) {
            return 5011004;
        }
        return 6975545;
    }

    @Override
    public int getFoliageColorAtPos(BlockPos blockPos) {
        return 6975545;
    }

    @Override
    public BlockFlower.EnumFlowerType pickRandomFlower(Random random, BlockPos blockPos) {
        return BlockFlower.EnumFlowerType.BLUE_ORCHID;
    }

    @Override
    public void genTerrainBlocks(World world2, Random random, ChunkPrimer chunkPrimer, int n, int n2, double d) {
        World world2;
        \u2603 = GRASS_COLOR_NOISE.func_151601_a((double)n * 0.25, (double)n2 * 0.25);
        if (\u2603 > 0.0) {
            int n3 = n & 0xF;
            \u2603 = n2 & 0xF;
            for (\u2603 = 255; \u2603 >= 0; --\u2603) {
                if (chunkPrimer.getBlockState(\u2603, \u2603, n3).getBlock().getMaterial() == Material.air) continue;
                if (\u2603 != 62 || chunkPrimer.getBlockState(\u2603, \u2603, n3).getBlock() == Blocks.water) break;
                chunkPrimer.setBlockState(\u2603, \u2603, n3, Blocks.water.getDefaultState());
                if (!(\u2603 < 0.12)) break;
                chunkPrimer.setBlockState(\u2603, \u2603 + 1, n3, Blocks.waterlily.getDefaultState());
                break;
            }
        }
        this.generateBiomeTerrain(world2, random, chunkPrimer, n, n2, d);
    }
}

