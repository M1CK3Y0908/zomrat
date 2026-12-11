/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.biome;

import java.util.Random;
import net.minecraft.block.BlockDirt;
import net.minecraft.block.BlockDoublePlant;
import net.minecraft.block.BlockTallGrass;
import net.minecraft.entity.passive.EntityWolf;
import net.minecraft.init.Blocks;
import net.minecraft.util.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.biome.BiomeGenBase;
import net.minecraft.world.chunk.ChunkPrimer;
import net.minecraft.world.gen.feature.WorldGenAbstractTree;
import net.minecraft.world.gen.feature.WorldGenBlockBlob;
import net.minecraft.world.gen.feature.WorldGenMegaPineTree;
import net.minecraft.world.gen.feature.WorldGenTaiga1;
import net.minecraft.world.gen.feature.WorldGenTaiga2;
import net.minecraft.world.gen.feature.WorldGenTallGrass;
import net.minecraft.world.gen.feature.WorldGenerator;

public class BiomeGenTaiga
extends BiomeGenBase {
    private static final WorldGenTaiga1 field_150639_aC = new WorldGenTaiga1();
    private static final WorldGenTaiga2 field_150640_aD = new WorldGenTaiga2(false);
    private static final WorldGenMegaPineTree field_150641_aE = new WorldGenMegaPineTree(false, false);
    private static final WorldGenMegaPineTree field_150642_aF = new WorldGenMegaPineTree(false, true);
    private static final WorldGenBlockBlob field_150643_aG = new WorldGenBlockBlob(Blocks.mossy_cobblestone, 0);
    private int field_150644_aH;

    public BiomeGenTaiga(int n, int n2) {
        super(n);
        this.field_150644_aH = n2;
        this.spawnableCreatureList.add(new BiomeGenBase.SpawnListEntry(EntityWolf.class, 8, 4, 4));
        this.theBiomeDecorator.treesPerChunk = 10;
        if (n2 == 1 || n2 == 2) {
            this.theBiomeDecorator.grassPerChunk = 7;
            this.theBiomeDecorator.deadBushPerChunk = 1;
            this.theBiomeDecorator.mushroomsPerChunk = 3;
        } else {
            this.theBiomeDecorator.grassPerChunk = 1;
            this.theBiomeDecorator.mushroomsPerChunk = 1;
        }
    }

    @Override
    public WorldGenAbstractTree genBigTreeChance(Random random) {
        if ((this.field_150644_aH == 1 || this.field_150644_aH == 2) && random.nextInt(3) == 0) {
            if (this.field_150644_aH == 2 || random.nextInt(13) == 0) {
                return field_150642_aF;
            }
            return field_150641_aE;
        }
        if (random.nextInt(3) == 0) {
            return field_150639_aC;
        }
        return field_150640_aD;
    }

    @Override
    public WorldGenerator getRandomWorldGenForGrass(Random random) {
        if (random.nextInt(5) > 0) {
            return new WorldGenTallGrass(BlockTallGrass.EnumType.FERN);
        }
        return new WorldGenTallGrass(BlockTallGrass.EnumType.GRASS);
    }

    @Override
    public void decorate(World world2, Random random, BlockPos blockPos) {
        World world2;
        int n;
        if (this.field_150644_aH == 1 || this.field_150644_aH == 2) {
            n = random.nextInt(3);
            for (\u2603 = 0; \u2603 < n; ++\u2603) {
                \u2603 = random.nextInt(16) + 8;
                \u2603 = random.nextInt(16) + 8;
                BlockPos blockPos2 = world2.getHeight(blockPos.add(\u2603, 0, \u2603));
                field_150643_aG.generate(world2, random, blockPos2);
            }
        }
        DOUBLE_PLANT_GENERATOR.setPlantType(BlockDoublePlant.EnumPlantType.FERN);
        for (n = 0; n < 7; ++n) {
            \u2603 = random.nextInt(16) + 8;
            \u2603 = random.nextInt(16) + 8;
            \u2603 = random.nextInt(world2.getHeight(blockPos.add(\u2603, 0, \u2603)).getY() + 32);
            DOUBLE_PLANT_GENERATOR.generate(world2, random, blockPos.add(\u2603, \u2603, \u2603));
        }
        super.decorate(world2, random, blockPos);
    }

    @Override
    public void genTerrainBlocks(World world, Random random, ChunkPrimer chunkPrimer, int n, int n2, double d) {
        if (this.field_150644_aH == 1 || this.field_150644_aH == 2) {
            this.topBlock = Blocks.grass.getDefaultState();
            this.fillerBlock = Blocks.dirt.getDefaultState();
            if (d > 1.75) {
                this.topBlock = Blocks.dirt.getDefaultState().withProperty(BlockDirt.VARIANT, BlockDirt.DirtType.COARSE_DIRT);
            } else if (d > -0.95) {
                this.topBlock = Blocks.dirt.getDefaultState().withProperty(BlockDirt.VARIANT, BlockDirt.DirtType.PODZOL);
            }
        }
        this.generateBiomeTerrain(world, random, chunkPrimer, n, n2, d);
    }

    @Override
    protected BiomeGenBase createMutatedBiome(int n) {
        if (this.biomeID == BiomeGenBase.megaTaiga.biomeID) {
            return new BiomeGenTaiga(n, 2).func_150557_a(5858897, true).setBiomeName("Mega Spruce Taiga").setFillerBlockMetadata(5159473).setTemperatureRainfall(0.25f, 0.8f).setHeight(new BiomeGenBase.Height(this.minHeight, this.maxHeight));
        }
        return super.createMutatedBiome(n);
    }
}

