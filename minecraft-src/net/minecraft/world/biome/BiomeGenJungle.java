/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.biome;

import java.util.Random;
import net.minecraft.block.BlockLeaves;
import net.minecraft.block.BlockOldLeaf;
import net.minecraft.block.BlockOldLog;
import net.minecraft.block.BlockPlanks;
import net.minecraft.block.BlockTallGrass;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.passive.EntityChicken;
import net.minecraft.entity.passive.EntityOcelot;
import net.minecraft.init.Blocks;
import net.minecraft.util.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.biome.BiomeGenBase;
import net.minecraft.world.gen.feature.WorldGenAbstractTree;
import net.minecraft.world.gen.feature.WorldGenMegaJungle;
import net.minecraft.world.gen.feature.WorldGenMelon;
import net.minecraft.world.gen.feature.WorldGenShrub;
import net.minecraft.world.gen.feature.WorldGenTallGrass;
import net.minecraft.world.gen.feature.WorldGenTrees;
import net.minecraft.world.gen.feature.WorldGenVines;
import net.minecraft.world.gen.feature.WorldGenerator;

public class BiomeGenJungle
extends BiomeGenBase {
    private boolean field_150614_aC;
    private static final IBlockState field_181620_aE = Blocks.log.getDefaultState().withProperty(BlockOldLog.VARIANT, BlockPlanks.EnumType.JUNGLE);
    private static final IBlockState field_181621_aF = Blocks.leaves.getDefaultState().withProperty(BlockOldLeaf.VARIANT, BlockPlanks.EnumType.JUNGLE).withProperty(BlockLeaves.CHECK_DECAY, false);
    private static final IBlockState field_181622_aG = Blocks.leaves.getDefaultState().withProperty(BlockOldLeaf.VARIANT, BlockPlanks.EnumType.OAK).withProperty(BlockLeaves.CHECK_DECAY, false);

    public BiomeGenJungle(int n, boolean bl) {
        super(n);
        this.field_150614_aC = bl;
        this.theBiomeDecorator.treesPerChunk = bl ? 2 : 50;
        this.theBiomeDecorator.grassPerChunk = 25;
        this.theBiomeDecorator.flowersPerChunk = 4;
        if (!bl) {
            this.spawnableMonsterList.add(new BiomeGenBase.SpawnListEntry(EntityOcelot.class, 2, 1, 1));
        }
        this.spawnableCreatureList.add(new BiomeGenBase.SpawnListEntry(EntityChicken.class, 10, 4, 4));
    }

    @Override
    public WorldGenAbstractTree genBigTreeChance(Random random) {
        if (random.nextInt(10) == 0) {
            return this.worldGeneratorBigTree;
        }
        if (random.nextInt(2) == 0) {
            return new WorldGenShrub(field_181620_aE, field_181622_aG);
        }
        if (!this.field_150614_aC && random.nextInt(3) == 0) {
            return new WorldGenMegaJungle(false, 10, 20, field_181620_aE, field_181621_aF);
        }
        return new WorldGenTrees(false, 4 + random.nextInt(7), field_181620_aE, field_181621_aF, true);
    }

    @Override
    public WorldGenerator getRandomWorldGenForGrass(Random random) {
        if (random.nextInt(4) == 0) {
            return new WorldGenTallGrass(BlockTallGrass.EnumType.FERN);
        }
        return new WorldGenTallGrass(BlockTallGrass.EnumType.GRASS);
    }

    @Override
    public void decorate(World world, Random random, BlockPos blockPos) {
        super.decorate(world, random, blockPos);
        int n = random.nextInt(16) + 8;
        \u2603 = random.nextInt(16) + 8;
        \u2603 = random.nextInt(world.getHeight(blockPos.add(n, 0, \u2603)).getY() * 2);
        new WorldGenMelon().generate(world, random, blockPos.add(n, \u2603, \u2603));
        WorldGenVines \u26032 = new WorldGenVines();
        for (\u2603 = 0; \u2603 < 50; ++\u2603) {
            \u2603 = random.nextInt(16) + 8;
            \u2603 = 128;
            \u2603 = random.nextInt(16) + 8;
            \u26032.generate(world, random, blockPos.add(\u2603, 128, \u2603));
        }
    }
}

