/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.gen;

import java.util.List;
import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.block.BlockFalling;
import net.minecraft.entity.EnumCreatureType;
import net.minecraft.init.Blocks;
import net.minecraft.util.BlockPos;
import net.minecraft.util.IProgressUpdate;
import net.minecraft.util.MathHelper;
import net.minecraft.world.ChunkCoordIntPair;
import net.minecraft.world.SpawnerAnimals;
import net.minecraft.world.World;
import net.minecraft.world.WorldType;
import net.minecraft.world.biome.BiomeGenBase;
import net.minecraft.world.chunk.Chunk;
import net.minecraft.world.chunk.ChunkPrimer;
import net.minecraft.world.chunk.IChunkProvider;
import net.minecraft.world.gen.ChunkProviderSettings;
import net.minecraft.world.gen.MapGenBase;
import net.minecraft.world.gen.MapGenCaves;
import net.minecraft.world.gen.MapGenRavine;
import net.minecraft.world.gen.NoiseGeneratorOctaves;
import net.minecraft.world.gen.NoiseGeneratorPerlin;
import net.minecraft.world.gen.feature.WorldGenDungeons;
import net.minecraft.world.gen.feature.WorldGenLakes;
import net.minecraft.world.gen.structure.MapGenMineshaft;
import net.minecraft.world.gen.structure.MapGenScatteredFeature;
import net.minecraft.world.gen.structure.MapGenStronghold;
import net.minecraft.world.gen.structure.MapGenVillage;
import net.minecraft.world.gen.structure.StructureOceanMonument;

public class ChunkProviderGenerate
implements IChunkProvider {
    private Random rand;
    private NoiseGeneratorOctaves field_147431_j;
    private NoiseGeneratorOctaves field_147432_k;
    private NoiseGeneratorOctaves field_147429_l;
    private NoiseGeneratorPerlin field_147430_m;
    public NoiseGeneratorOctaves noiseGen5;
    public NoiseGeneratorOctaves noiseGen6;
    public NoiseGeneratorOctaves mobSpawnerNoise;
    private World worldObj;
    private final boolean mapFeaturesEnabled;
    private WorldType field_177475_o;
    private final double[] field_147434_q;
    private final float[] parabolicField;
    private ChunkProviderSettings settings;
    private Block oceanBlockTmpl = Blocks.water;
    private double[] stoneNoise = new double[256];
    private MapGenBase caveGenerator = new MapGenCaves();
    private MapGenStronghold strongholdGenerator = new MapGenStronghold();
    private MapGenVillage villageGenerator = new MapGenVillage();
    private MapGenMineshaft mineshaftGenerator = new MapGenMineshaft();
    private MapGenScatteredFeature scatteredFeatureGenerator = new MapGenScatteredFeature();
    private MapGenBase ravineGenerator = new MapGenRavine();
    private StructureOceanMonument oceanMonumentGenerator = new StructureOceanMonument();
    private BiomeGenBase[] biomesForGeneration;
    double[] mainNoiseArray;
    double[] lowerLimitNoiseArray;
    double[] upperLimitNoiseArray;
    double[] depthNoiseArray;

    public ChunkProviderGenerate(World world, long l, boolean bl, String string2) {
        String string2;
        this.worldObj = world;
        this.mapFeaturesEnabled = bl;
        this.field_177475_o = world.getWorldInfo().getTerrainType();
        this.rand = new Random(l);
        this.field_147431_j = new NoiseGeneratorOctaves(this.rand, 16);
        this.field_147432_k = new NoiseGeneratorOctaves(this.rand, 16);
        this.field_147429_l = new NoiseGeneratorOctaves(this.rand, 8);
        this.field_147430_m = new NoiseGeneratorPerlin(this.rand, 4);
        this.noiseGen5 = new NoiseGeneratorOctaves(this.rand, 10);
        this.noiseGen6 = new NoiseGeneratorOctaves(this.rand, 16);
        this.mobSpawnerNoise = new NoiseGeneratorOctaves(this.rand, 8);
        this.field_147434_q = new double[825];
        this.parabolicField = new float[25];
        for (int i = -2; i <= 2; ++i) {
            for (\u2603 = -2; \u2603 <= 2; ++\u2603) {
                this.parabolicField[i + 2 + (\u2603 + 2) * 5] = \u2603 = 10.0f / MathHelper.sqrt_float((float)(i * i + \u2603 * \u2603) + 0.2f);
            }
        }
        if (string2 != null) {
            this.settings = ChunkProviderSettings.Factory.jsonToFactory(string2).func_177864_b();
            this.oceanBlockTmpl = this.settings.useLavaOceans ? Blocks.lava : Blocks.water;
            world.setSeaLevel(this.settings.seaLevel);
        }
    }

    public void setBlocksInChunk(int n, int n2, ChunkPrimer chunkPrimer) {
        this.biomesForGeneration = this.worldObj.getWorldChunkManager().getBiomesForGeneration(this.biomesForGeneration, n * 4 - 2, n2 * 4 - 2, 10, 10);
        this.func_147423_a(n * 4, 0, n2 * 4);
        for (int i = 0; i < 4; ++i) {
            \u2603 = i * 5;
            \u2603 = (i + 1) * 5;
            for (\u2603 = 0; \u2603 < 4; ++\u2603) {
                \u2603 = (\u2603 + \u2603) * 33;
                \u2603 = (\u2603 + \u2603 + 1) * 33;
                \u2603 = (\u2603 + \u2603) * 33;
                \u2603 = (\u2603 + \u2603 + 1) * 33;
                for (\u2603 = 0; \u2603 < 32; ++\u2603) {
                    double d = 0.125;
                    \u2603 = this.field_147434_q[\u2603 + \u2603];
                    \u2603 = this.field_147434_q[\u2603 + \u2603];
                    \u2603 = this.field_147434_q[\u2603 + \u2603];
                    \u2603 = this.field_147434_q[\u2603 + \u2603];
                    d2 = (this.field_147434_q[\u2603 + \u2603 + 1] - \u2603) * d;
                    \u2603 = (this.field_147434_q[\u2603 + \u2603 + 1] - \u2603) * d;
                    \u2603 = (this.field_147434_q[\u2603 + \u2603 + 1] - \u2603) * d;
                    \u2603 = (this.field_147434_q[\u2603 + \u2603 + 1] - \u2603) * d;
                    for (int j = 0; j < 8; ++j) {
                        double d2;
                        double d3 = 0.25;
                        \u2603 = \u2603;
                        \u2603 = \u2603;
                        d4 = (\u2603 - \u2603) * d3;
                        \u2603 = (\u2603 - \u2603) * d3;
                        for (int k = 0; k < 4; ++k) {
                            double d4;
                            double d5 = 0.25;
                            \u2603 = \u2603;
                            \u2603 = (\u2603 - \u2603) * d5;
                            \u2603 -= \u2603;
                            for (int i2 = 0; i2 < 4; ++i2) {
                                double d6;
                                \u2603 += \u2603;
                                if (d6 > 0.0) {
                                    chunkPrimer.setBlockState(i * 4 + k, \u2603 * 8 + j, \u2603 * 4 + i2, Blocks.stone.getDefaultState());
                                    continue;
                                }
                                if (\u2603 * 8 + j >= this.settings.seaLevel) continue;
                                chunkPrimer.setBlockState(i * 4 + k, \u2603 * 8 + j, \u2603 * 4 + i2, this.oceanBlockTmpl.getDefaultState());
                            }
                            \u2603 += d4;
                            \u2603 += \u2603;
                        }
                        \u2603 += d2;
                        \u2603 += \u2603;
                        \u2603 += \u2603;
                        \u2603 += \u2603;
                    }
                }
            }
        }
    }

    public void replaceBlocksForBiome(int n, int n2, ChunkPrimer chunkPrimer, BiomeGenBase[] biomeGenBaseArray) {
        double d = 0.03125;
        this.stoneNoise = this.field_147430_m.func_151599_a(this.stoneNoise, n * 16, n2 * 16, 16, 16, d * 2.0, d * 2.0, 1.0);
        for (int i = 0; i < 16; ++i) {
            for (\u2603 = 0; \u2603 < 16; ++\u2603) {
                BiomeGenBase biomeGenBase = biomeGenBaseArray[\u2603 + i * 16];
                biomeGenBase.genTerrainBlocks(this.worldObj, this.rand, chunkPrimer, n * 16 + i, n2 * 16 + \u2603, this.stoneNoise[\u2603 + i * 16]);
            }
        }
    }

    @Override
    public Chunk provideChunk(int n, int n2) {
        this.rand.setSeed((long)n * 341873128712L + (long)n2 * 132897987541L);
        ChunkPrimer chunkPrimer = new ChunkPrimer();
        this.setBlocksInChunk(n, n2, chunkPrimer);
        this.biomesForGeneration = this.worldObj.getWorldChunkManager().loadBlockGeneratorData(this.biomesForGeneration, n * 16, n2 * 16, 16, 16);
        this.replaceBlocksForBiome(n, n2, chunkPrimer, this.biomesForGeneration);
        if (this.settings.useCaves) {
            this.caveGenerator.generate(this, this.worldObj, n, n2, chunkPrimer);
        }
        if (this.settings.useRavines) {
            this.ravineGenerator.generate(this, this.worldObj, n, n2, chunkPrimer);
        }
        if (this.settings.useMineShafts && this.mapFeaturesEnabled) {
            this.mineshaftGenerator.generate(this, this.worldObj, n, n2, chunkPrimer);
        }
        if (this.settings.useVillages && this.mapFeaturesEnabled) {
            this.villageGenerator.generate(this, this.worldObj, n, n2, chunkPrimer);
        }
        if (this.settings.useStrongholds && this.mapFeaturesEnabled) {
            this.strongholdGenerator.generate(this, this.worldObj, n, n2, chunkPrimer);
        }
        if (this.settings.useTemples && this.mapFeaturesEnabled) {
            this.scatteredFeatureGenerator.generate(this, this.worldObj, n, n2, chunkPrimer);
        }
        if (this.settings.useMonuments && this.mapFeaturesEnabled) {
            this.oceanMonumentGenerator.generate(this, this.worldObj, n, n2, chunkPrimer);
        }
        Chunk \u26032 = new Chunk(this.worldObj, chunkPrimer, n, n2);
        byte[] \u26033 = \u26032.getBiomeArray();
        for (int i = 0; i < \u26033.length; ++i) {
            \u26033[i] = (byte)this.biomesForGeneration[i].biomeID;
        }
        \u26032.generateSkylightMap();
        return \u26032;
    }

    private void func_147423_a(int \u260332, int n, int \u260322) {
        this.depthNoiseArray = this.noiseGen6.generateNoiseOctaves(this.depthNoiseArray, \u260332, \u260322, 5, 5, this.settings.depthNoiseScaleX, this.settings.depthNoiseScaleZ, this.settings.depthNoiseScaleExponent);
        float f = this.settings.coordinateScale;
        \u2603 = this.settings.heightScale;
        this.mainNoiseArray = this.field_147429_l.generateNoiseOctaves(this.mainNoiseArray, \u260332, n, \u260322, 5, 33, 5, f / this.settings.mainNoiseScaleX, \u2603 / this.settings.mainNoiseScaleY, f / this.settings.mainNoiseScaleZ);
        this.lowerLimitNoiseArray = this.field_147431_j.generateNoiseOctaves(this.lowerLimitNoiseArray, \u260332, n, \u260322, 5, 33, 5, f, \u2603, f);
        this.upperLimitNoiseArray = this.field_147432_k.generateNoiseOctaves(this.upperLimitNoiseArray, \u260332, n, \u260322, 5, 33, 5, f, \u2603, f);
        int \u260322 = 0;
        int \u260332 = 0;
        int n2 = 0;
        \u2603 = 0;
        for (\u2603 = 0; \u2603 < 5; ++\u2603) {
            for (\u2603 = 0; \u2603 < 5; ++\u2603) {
                float f2 = 0.0f;
                \u2603 = 0.0f;
                \u2603 = 0.0f;
                int \u26034 = 2;
                BiomeGenBase \u26035 = this.biomesForGeneration[\u2603 + 2 + (\u2603 + 2) * 10];
                for (int i = -\u26034; i <= \u26034; ++i) {
                    for (\u2603 = -\u26034; \u2603 <= \u26034; ++\u2603) {
                        BiomeGenBase biomeGenBase = this.biomesForGeneration[\u2603 + i + 2 + (\u2603 + \u2603 + 2) * 10];
                        float \u26036 = this.settings.biomeDepthOffSet + biomeGenBase.minHeight * this.settings.biomeDepthWeight;
                        float \u26037 = this.settings.biomeScaleOffset + biomeGenBase.maxHeight * this.settings.biomeScaleWeight;
                        if (this.field_177475_o == WorldType.AMPLIFIED && \u26036 > 0.0f) {
                            \u26036 = 1.0f + \u26036 * 2.0f;
                            \u26037 = 1.0f + \u26037 * 4.0f;
                        }
                        float \u26038 = this.parabolicField[i + 2 + (\u2603 + 2) * 5] / (\u26036 + 2.0f);
                        if (biomeGenBase.minHeight > \u26035.minHeight) {
                            \u26038 /= 2.0f;
                        }
                        f2 += \u26037 * \u26038;
                        \u2603 += \u26036 * \u26038;
                        \u2603 += \u26038;
                    }
                }
                f2 /= \u2603;
                \u2603 /= \u2603;
                f2 = f2 * 0.9f + 0.1f;
                \u2603 = (\u2603 * 4.0f - 1.0f) / 8.0f;
                double \u26039 = this.depthNoiseArray[\u2603] / 8000.0;
                if (\u26039 < 0.0) {
                    \u26039 = -\u26039 * 0.3;
                }
                if ((\u26039 = \u26039 * 3.0 - 2.0) < 0.0) {
                    if ((\u26039 /= 2.0) < -1.0) {
                        \u26039 = -1.0;
                    }
                    \u26039 /= 1.4;
                    \u26039 /= 2.0;
                } else {
                    if (\u26039 > 1.0) {
                        \u26039 = 1.0;
                    }
                    \u26039 /= 8.0;
                }
                ++\u2603;
                double \u260310 = \u2603;
                double \u260311 = f2;
                \u260310 += \u26039 * 0.2;
                \u260310 = \u260310 * (double)this.settings.baseSize / 8.0;
                double \u260312 = (double)this.settings.baseSize + \u260310 * 4.0;
                for (int i = 0; i < 33; ++i) {
                    double d = ((double)i - \u260312) * (double)this.settings.stretchY * 128.0 / 256.0 / \u260311;
                    if (d < 0.0) {
                        d *= 4.0;
                    }
                    \u2603 = this.lowerLimitNoiseArray[n2] / (double)this.settings.lowerLimitScale;
                    \u2603 = this.upperLimitNoiseArray[n2] / (double)this.settings.upperLimitScale;
                    \u2603 = (this.mainNoiseArray[n2] / 10.0 + 1.0) / 2.0;
                    \u2603 = MathHelper.denormalizeClamp(\u2603, \u2603, \u2603) - d;
                    if (i > 29) {
                        \u2603 = (float)(i - 29) / 3.0f;
                        \u2603 = \u2603 * (1.0 - \u2603) + -10.0 * \u2603;
                    }
                    this.field_147434_q[n2] = \u2603;
                    ++n2;
                }
            }
        }
    }

    @Override
    public boolean chunkExists(int n, int n2) {
        return true;
    }

    @Override
    public void populate(IChunkProvider iChunkProvider, int n, int n2) {
        int n3;
        int n4;
        BlockFalling.fallInstantly = true;
        n3 = n * 16;
        \u2603 = n2 * 16;
        BlockPos \u26037 = new BlockPos(n3, 0, \u2603);
        BiomeGenBase \u26032 = this.worldObj.getBiomeGenForCoords(\u26037.add(16, 0, 16));
        this.rand.setSeed(this.worldObj.getSeed());
        long \u26033 = this.rand.nextLong() / 2L * 2L + 1L;
        long \u26034 = this.rand.nextLong() / 2L * 2L + 1L;
        this.rand.setSeed((long)n * \u26033 + (long)n2 * \u26034 ^ this.worldObj.getSeed());
        boolean \u26035 = false;
        ChunkCoordIntPair \u26036 = new ChunkCoordIntPair(n, n2);
        if (this.settings.useMineShafts && this.mapFeaturesEnabled) {
            this.mineshaftGenerator.generateStructure(this.worldObj, this.rand, \u26036);
        }
        if (this.settings.useVillages && this.mapFeaturesEnabled) {
            \u26035 = this.villageGenerator.generateStructure(this.worldObj, this.rand, \u26036);
        }
        if (this.settings.useStrongholds && this.mapFeaturesEnabled) {
            this.strongholdGenerator.generateStructure(this.worldObj, this.rand, \u26036);
        }
        if (this.settings.useTemples && this.mapFeaturesEnabled) {
            this.scatteredFeatureGenerator.generateStructure(this.worldObj, this.rand, \u26036);
        }
        if (this.settings.useMonuments && this.mapFeaturesEnabled) {
            this.oceanMonumentGenerator.generateStructure(this.worldObj, this.rand, \u26036);
        }
        if (\u26032 != BiomeGenBase.desert && \u26032 != BiomeGenBase.desertHills && this.settings.useWaterLakes && !\u26035 && this.rand.nextInt(this.settings.waterLakeChance) == 0) {
            n4 = this.rand.nextInt(16) + 8;
            \u2603 = this.rand.nextInt(256);
            \u2603 = this.rand.nextInt(16) + 8;
            new WorldGenLakes(Blocks.water).generate(this.worldObj, this.rand, \u26037.add(n4, \u2603, \u2603));
        }
        if (!\u26035 && this.rand.nextInt(this.settings.lavaLakeChance / 10) == 0 && this.settings.useLavaLakes) {
            n4 = this.rand.nextInt(16) + 8;
            \u2603 = this.rand.nextInt(this.rand.nextInt(248) + 8);
            \u2603 = this.rand.nextInt(16) + 8;
            if (\u2603 < this.worldObj.getSeaLevel() || this.rand.nextInt(this.settings.lavaLakeChance / 8) == 0) {
                new WorldGenLakes(Blocks.lava).generate(this.worldObj, this.rand, \u26037.add(n4, \u2603, \u2603));
            }
        }
        if (this.settings.useDungeons) {
            for (n4 = 0; n4 < this.settings.dungeonChance; ++n4) {
                \u2603 = this.rand.nextInt(16) + 8;
                \u2603 = this.rand.nextInt(256);
                \u2603 = this.rand.nextInt(16) + 8;
                new WorldGenDungeons().generate(this.worldObj, this.rand, \u26037.add(\u2603, \u2603, \u2603));
            }
        }
        \u26032.decorate(this.worldObj, this.rand, new BlockPos(n3, 0, \u2603));
        SpawnerAnimals.performWorldGenSpawning(this.worldObj, \u26032, n3 + 8, \u2603 + 8, 16, 16, this.rand);
        \u26037 = \u26037.add(8, 0, 8);
        for (n4 = 0; n4 < 16; ++n4) {
            for (\u2603 = 0; \u2603 < 16; ++\u2603) {
                BlockPos blockPos = this.worldObj.getPrecipitationHeight(\u26037.add(n4, 0, \u2603));
                \u2603 = blockPos.down();
                if (this.worldObj.canBlockFreezeWater(\u2603)) {
                    this.worldObj.setBlockState(\u2603, Blocks.ice.getDefaultState(), 2);
                }
                if (!this.worldObj.canSnowAt(blockPos, true)) continue;
                this.worldObj.setBlockState(blockPos, Blocks.snow_layer.getDefaultState(), 2);
            }
        }
        BlockFalling.fallInstantly = false;
    }

    @Override
    public boolean populateChunk(IChunkProvider iChunkProvider, Chunk chunk, int n, int n2) {
        boolean bl = false;
        if (this.settings.useMonuments && this.mapFeaturesEnabled && chunk.getInhabitedTime() < 3600L) {
            bl |= this.oceanMonumentGenerator.generateStructure(this.worldObj, this.rand, new ChunkCoordIntPair(n, n2));
        }
        return bl;
    }

    @Override
    public boolean saveChunks(boolean bl, IProgressUpdate iProgressUpdate) {
        return true;
    }

    @Override
    public void saveExtraData() {
    }

    @Override
    public boolean unloadQueuedChunks() {
        return false;
    }

    @Override
    public boolean canSave() {
        return true;
    }

    @Override
    public String makeString() {
        return "RandomLevelSource";
    }

    @Override
    public List<BiomeGenBase.SpawnListEntry> getPossibleCreatures(EnumCreatureType enumCreatureType, BlockPos blockPos) {
        BiomeGenBase biomeGenBase = this.worldObj.getBiomeGenForCoords(blockPos);
        if (this.mapFeaturesEnabled) {
            if (enumCreatureType == EnumCreatureType.MONSTER && this.scatteredFeatureGenerator.func_175798_a(blockPos)) {
                return this.scatteredFeatureGenerator.getScatteredFeatureSpawnList();
            }
            if (enumCreatureType == EnumCreatureType.MONSTER && this.settings.useMonuments && this.oceanMonumentGenerator.isPositionInStructure(this.worldObj, blockPos)) {
                return this.oceanMonumentGenerator.getScatteredFeatureSpawnList();
            }
        }
        return biomeGenBase.getSpawnableList(enumCreatureType);
    }

    @Override
    public BlockPos getStrongholdGen(World world, String string, BlockPos blockPos) {
        if ("Stronghold".equals(string) && this.strongholdGenerator != null) {
            return this.strongholdGenerator.getClosestStrongholdPos(world, blockPos);
        }
        return null;
    }

    @Override
    public int getLoadedChunkCount() {
        return 0;
    }

    @Override
    public void recreateStructures(Chunk chunk, int n, int n2) {
        if (this.settings.useMineShafts && this.mapFeaturesEnabled) {
            this.mineshaftGenerator.generate(this, this.worldObj, n, n2, null);
        }
        if (this.settings.useVillages && this.mapFeaturesEnabled) {
            this.villageGenerator.generate(this, this.worldObj, n, n2, null);
        }
        if (this.settings.useStrongholds && this.mapFeaturesEnabled) {
            this.strongholdGenerator.generate(this, this.worldObj, n, n2, null);
        }
        if (this.settings.useTemples && this.mapFeaturesEnabled) {
            this.scatteredFeatureGenerator.generate(this, this.worldObj, n, n2, null);
        }
        if (this.settings.useMonuments && this.mapFeaturesEnabled) {
            this.oceanMonumentGenerator.generate(this, this.worldObj, n, n2, null);
        }
    }

    @Override
    public Chunk provideChunk(BlockPos blockPos) {
        return this.provideChunk(blockPos.getX() >> 4, blockPos.getZ() >> 4);
    }
}

