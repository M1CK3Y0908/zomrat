/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.gen;

import java.util.List;
import java.util.Random;
import net.minecraft.block.BlockFalling;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.block.state.pattern.BlockHelper;
import net.minecraft.entity.EnumCreatureType;
import net.minecraft.init.Blocks;
import net.minecraft.util.BlockPos;
import net.minecraft.util.IProgressUpdate;
import net.minecraft.util.MathHelper;
import net.minecraft.world.ChunkCoordIntPair;
import net.minecraft.world.World;
import net.minecraft.world.biome.BiomeGenBase;
import net.minecraft.world.chunk.Chunk;
import net.minecraft.world.chunk.ChunkPrimer;
import net.minecraft.world.chunk.IChunkProvider;
import net.minecraft.world.gen.GeneratorBushFeature;
import net.minecraft.world.gen.MapGenBase;
import net.minecraft.world.gen.MapGenCavesHell;
import net.minecraft.world.gen.NoiseGeneratorOctaves;
import net.minecraft.world.gen.feature.WorldGenFire;
import net.minecraft.world.gen.feature.WorldGenGlowStone1;
import net.minecraft.world.gen.feature.WorldGenGlowStone2;
import net.minecraft.world.gen.feature.WorldGenHellLava;
import net.minecraft.world.gen.feature.WorldGenMinable;
import net.minecraft.world.gen.feature.WorldGenerator;
import net.minecraft.world.gen.structure.MapGenNetherBridge;

public class ChunkProviderHell
implements IChunkProvider {
    private final World worldObj;
    private final boolean field_177466_i;
    private final Random hellRNG;
    private double[] slowsandNoise = new double[256];
    private double[] gravelNoise = new double[256];
    private double[] netherrackExclusivityNoise = new double[256];
    private double[] noiseField;
    private final NoiseGeneratorOctaves netherNoiseGen1;
    private final NoiseGeneratorOctaves netherNoiseGen2;
    private final NoiseGeneratorOctaves netherNoiseGen3;
    private final NoiseGeneratorOctaves slowsandGravelNoiseGen;
    private final NoiseGeneratorOctaves netherrackExculsivityNoiseGen;
    public final NoiseGeneratorOctaves netherNoiseGen6;
    public final NoiseGeneratorOctaves netherNoiseGen7;
    private final WorldGenFire field_177470_t = new WorldGenFire();
    private final WorldGenGlowStone1 field_177469_u = new WorldGenGlowStone1();
    private final WorldGenGlowStone2 field_177468_v = new WorldGenGlowStone2();
    private final WorldGenerator field_177467_w = new WorldGenMinable(Blocks.quartz_ore.getDefaultState(), 14, BlockHelper.forBlock(Blocks.netherrack));
    private final WorldGenHellLava field_177473_x = new WorldGenHellLava(Blocks.flowing_lava, true);
    private final WorldGenHellLava field_177472_y = new WorldGenHellLava(Blocks.flowing_lava, false);
    private final GeneratorBushFeature field_177471_z = new GeneratorBushFeature(Blocks.brown_mushroom);
    private final GeneratorBushFeature field_177465_A = new GeneratorBushFeature(Blocks.red_mushroom);
    private final MapGenNetherBridge genNetherBridge = new MapGenNetherBridge();
    private final MapGenBase netherCaveGenerator = new MapGenCavesHell();
    double[] noiseData1;
    double[] noiseData2;
    double[] noiseData3;
    double[] noiseData4;
    double[] noiseData5;

    public ChunkProviderHell(World world, boolean bl, long l) {
        this.worldObj = world;
        this.field_177466_i = bl;
        this.hellRNG = new Random(l);
        this.netherNoiseGen1 = new NoiseGeneratorOctaves(this.hellRNG, 16);
        this.netherNoiseGen2 = new NoiseGeneratorOctaves(this.hellRNG, 16);
        this.netherNoiseGen3 = new NoiseGeneratorOctaves(this.hellRNG, 8);
        this.slowsandGravelNoiseGen = new NoiseGeneratorOctaves(this.hellRNG, 4);
        this.netherrackExculsivityNoiseGen = new NoiseGeneratorOctaves(this.hellRNG, 4);
        this.netherNoiseGen6 = new NoiseGeneratorOctaves(this.hellRNG, 10);
        this.netherNoiseGen7 = new NoiseGeneratorOctaves(this.hellRNG, 16);
        world.setSeaLevel(63);
    }

    public void func_180515_a(int n, int n2, ChunkPrimer chunkPrimer) {
        int n3 = 4;
        \u2603 = this.worldObj.getSeaLevel() / 2 + 1;
        \u2603 = n3 + 1;
        \u2603 = 17;
        \u2603 = n3 + 1;
        this.noiseField = this.initializeNoiseField(this.noiseField, n * n3, 0, n2 * n3, \u2603, \u2603, \u2603);
        for (\u2603 = 0; \u2603 < n3; ++\u2603) {
            for (\u2603 = 0; \u2603 < n3; ++\u2603) {
                for (\u2603 = 0; \u2603 < 16; ++\u2603) {
                    double d = 0.125;
                    \u2603 = this.noiseField[((\u2603 + 0) * \u2603 + (\u2603 + 0)) * \u2603 + (\u2603 + 0)];
                    \u2603 = this.noiseField[((\u2603 + 0) * \u2603 + (\u2603 + 1)) * \u2603 + (\u2603 + 0)];
                    \u2603 = this.noiseField[((\u2603 + 1) * \u2603 + (\u2603 + 0)) * \u2603 + (\u2603 + 0)];
                    \u2603 = this.noiseField[((\u2603 + 1) * \u2603 + (\u2603 + 1)) * \u2603 + (\u2603 + 0)];
                    \u2603 = (this.noiseField[((\u2603 + 0) * \u2603 + (\u2603 + 0)) * \u2603 + (\u2603 + 1)] - \u2603) * d;
                    \u2603 = (this.noiseField[((\u2603 + 0) * \u2603 + (\u2603 + 1)) * \u2603 + (\u2603 + 1)] - \u2603) * d;
                    \u2603 = (this.noiseField[((\u2603 + 1) * \u2603 + (\u2603 + 0)) * \u2603 + (\u2603 + 1)] - \u2603) * d;
                    \u2603 = (this.noiseField[((\u2603 + 1) * \u2603 + (\u2603 + 1)) * \u2603 + (\u2603 + 1)] - \u2603) * d;
                    for (int i = 0; i < 8; ++i) {
                        double d2 = 0.25;
                        \u2603 = \u2603;
                        \u2603 = \u2603;
                        \u2603 = (\u2603 - \u2603) * d2;
                        \u2603 = (\u2603 - \u2603) * d2;
                        for (int j = 0; j < 4; ++j) {
                            double d3 = 0.25;
                            \u2603 = \u2603;
                            \u2603 = (\u2603 - \u2603) * d3;
                            for (int k = 0; k < 4; ++k) {
                                IBlockState iBlockState = null;
                                if (\u2603 * 8 + i < \u2603) {
                                    iBlockState = Blocks.lava.getDefaultState();
                                }
                                if (\u2603 > 0.0) {
                                    iBlockState = Blocks.netherrack.getDefaultState();
                                }
                                int \u26032 = j + \u2603 * 4;
                                int \u26033 = i + \u2603 * 8;
                                int \u26034 = k + \u2603 * 4;
                                chunkPrimer.setBlockState(\u26032, \u26033, \u26034, iBlockState);
                                \u2603 += \u2603;
                            }
                            \u2603 += \u2603;
                            \u2603 += \u2603;
                        }
                        \u2603 += \u2603;
                        \u2603 += \u2603;
                        \u2603 += \u2603;
                        \u2603 += \u2603;
                    }
                }
            }
        }
    }

    public void func_180516_b(int n, int n2, ChunkPrimer chunkPrimer) {
        int n3 = this.worldObj.getSeaLevel() + 1;
        double \u26032 = 0.03125;
        this.slowsandNoise = this.slowsandGravelNoiseGen.generateNoiseOctaves(this.slowsandNoise, n * 16, n2 * 16, 0, 16, 16, 1, \u26032, \u26032, 1.0);
        this.gravelNoise = this.slowsandGravelNoiseGen.generateNoiseOctaves(this.gravelNoise, n * 16, 109, n2 * 16, 16, 1, 16, \u26032, 1.0, \u26032);
        this.netherrackExclusivityNoise = this.netherrackExculsivityNoiseGen.generateNoiseOctaves(this.netherrackExclusivityNoise, n * 16, n2 * 16, 0, 16, 16, 1, \u26032 * 2.0, \u26032 * 2.0, \u26032 * 2.0);
        for (\u2603 = 0; \u2603 < 16; ++\u2603) {
            for (\u2603 = 0; \u2603 < 16; ++\u2603) {
                boolean bl = this.slowsandNoise[\u2603 + \u2603 * 16] + this.hellRNG.nextDouble() * 0.2 > 0.0;
                \u2603 = this.gravelNoise[\u2603 + \u2603 * 16] + this.hellRNG.nextDouble() * 0.2 > 0.0;
                int \u26033 = (int)(this.netherrackExclusivityNoise[\u2603 + \u2603 * 16] / 3.0 + 3.0 + this.hellRNG.nextDouble() * 0.25);
                int \u26034 = -1;
                IBlockState \u26035 = Blocks.netherrack.getDefaultState();
                IBlockState \u26036 = Blocks.netherrack.getDefaultState();
                for (int i = 127; i >= 0; --i) {
                    if (i >= 127 - this.hellRNG.nextInt(5) || i <= this.hellRNG.nextInt(5)) {
                        chunkPrimer.setBlockState(\u2603, i, \u2603, Blocks.bedrock.getDefaultState());
                        continue;
                    }
                    IBlockState iBlockState = chunkPrimer.getBlockState(\u2603, i, \u2603);
                    if (iBlockState.getBlock() == null || iBlockState.getBlock().getMaterial() == Material.air) {
                        \u26034 = -1;
                        continue;
                    }
                    if (iBlockState.getBlock() != Blocks.netherrack) continue;
                    if (\u26034 == -1) {
                        if (\u26033 <= 0) {
                            \u26035 = null;
                            \u26036 = Blocks.netherrack.getDefaultState();
                        } else if (i >= n3 - 4 && i <= n3 + 1) {
                            \u26035 = Blocks.netherrack.getDefaultState();
                            \u26036 = Blocks.netherrack.getDefaultState();
                            if (\u2603) {
                                \u26035 = Blocks.gravel.getDefaultState();
                                \u26036 = Blocks.netherrack.getDefaultState();
                            }
                            if (bl) {
                                \u26035 = Blocks.soul_sand.getDefaultState();
                                \u26036 = Blocks.soul_sand.getDefaultState();
                            }
                        }
                        if (i < n3 && (\u26035 == null || \u26035.getBlock().getMaterial() == Material.air)) {
                            \u26035 = Blocks.lava.getDefaultState();
                        }
                        \u26034 = \u26033;
                        if (i >= n3 - 1) {
                            chunkPrimer.setBlockState(\u2603, i, \u2603, \u26035);
                            continue;
                        }
                        chunkPrimer.setBlockState(\u2603, i, \u2603, \u26036);
                        continue;
                    }
                    if (\u26034 <= 0) continue;
                    --\u26034;
                    chunkPrimer.setBlockState(\u2603, i, \u2603, \u26036);
                }
            }
        }
    }

    @Override
    public Chunk provideChunk(int n, int n2) {
        this.hellRNG.setSeed((long)n * 341873128712L + (long)n2 * 132897987541L);
        ChunkPrimer chunkPrimer = new ChunkPrimer();
        this.func_180515_a(n, n2, chunkPrimer);
        this.func_180516_b(n, n2, chunkPrimer);
        this.netherCaveGenerator.generate(this, this.worldObj, n, n2, chunkPrimer);
        if (this.field_177466_i) {
            this.genNetherBridge.generate(this, this.worldObj, n, n2, chunkPrimer);
        }
        Chunk \u26032 = new Chunk(this.worldObj, chunkPrimer, n, n2);
        BiomeGenBase[] \u26033 = this.worldObj.getWorldChunkManager().loadBlockGeneratorData(null, n * 16, n2 * 16, 16, 16);
        byte[] \u26034 = \u26032.getBiomeArray();
        for (int i = 0; i < \u26034.length; ++i) {
            \u26034[i] = (byte)\u26033[i].biomeID;
        }
        \u26032.resetRelightChecks();
        return \u26032;
    }

    private double[] initializeNoiseField(double[] dArray2, int n, int n2, int n3, int n4, int n5, int n6) {
        int n7;
        double[] dArray2;
        if (dArray2 == null) {
            dArray2 = new double[n4 * n5 * n6];
        }
        double d = 684.412;
        \u2603 = 2053.236;
        this.noiseData4 = this.netherNoiseGen6.generateNoiseOctaves(this.noiseData4, n, n2, n3, n4, 1, n6, 1.0, 0.0, 1.0);
        this.noiseData5 = this.netherNoiseGen7.generateNoiseOctaves(this.noiseData5, n, n2, n3, n4, 1, n6, 100.0, 0.0, 100.0);
        this.noiseData1 = this.netherNoiseGen3.generateNoiseOctaves(this.noiseData1, n, n2, n3, n4, n5, n6, d / 80.0, \u2603 / 60.0, d / 80.0);
        this.noiseData2 = this.netherNoiseGen1.generateNoiseOctaves(this.noiseData2, n, n2, n3, n4, n5, n6, d, \u2603, d);
        this.noiseData3 = this.netherNoiseGen2.generateNoiseOctaves(this.noiseData3, n, n2, n3, n4, n5, n6, d, \u2603, d);
        int \u26032 = 0;
        double[] \u26033 = new double[n5];
        for (n7 = 0; n7 < n5; ++n7) {
            \u26033[n7] = Math.cos((double)n7 * Math.PI * 6.0 / (double)n5) * 2.0;
            double d2 = n7;
            if (n7 > n5 / 2) {
                d2 = n5 - 1 - n7;
            }
            if (!(d2 < 4.0)) continue;
            d2 = 4.0 - d2;
            int n8 = n7;
            \u26033[n8] = \u26033[n8] - d2 * d2 * d2 * 10.0;
        }
        for (n7 = 0; n7 < n4; ++n7) {
            for (\u2603 = 0; \u2603 < n6; ++\u2603) {
                double d3 = 0.0;
                for (int i = 0; i < n5; ++i) {
                    double d4 = 0.0;
                    \u2603 = \u26033[i];
                    \u2603 = this.noiseData2[\u26032] / 512.0;
                    \u2603 = this.noiseData3[\u26032] / 512.0;
                    \u2603 = (this.noiseData1[\u26032] / 10.0 + 1.0) / 2.0;
                    d4 = \u2603 < 0.0 ? \u2603 : (\u2603 > 1.0 ? \u2603 : \u2603 + (\u2603 - \u2603) * \u2603);
                    d4 -= \u2603;
                    if (i > n5 - 4) {
                        \u2603 = (float)(i - (n5 - 4)) / 3.0f;
                        d4 = d4 * (1.0 - \u2603) + -10.0 * \u2603;
                    }
                    if ((double)i < d3) {
                        \u2603 = (d3 - (double)i) / 4.0;
                        \u2603 = MathHelper.clamp_double(\u2603, 0.0, 1.0);
                        d4 = d4 * (1.0 - \u2603) + -10.0 * \u2603;
                    }
                    dArray2[\u26032] = d4;
                    ++\u26032;
                }
            }
        }
        return dArray2;
    }

    @Override
    public boolean chunkExists(int n, int n2) {
        return true;
    }

    @Override
    public void populate(IChunkProvider iChunkProvider, int n, int n2) {
        int n3;
        BlockFalling.fallInstantly = true;
        BlockPos blockPos = new BlockPos(n * 16, 0, n2 * 16);
        ChunkCoordIntPair \u26032 = new ChunkCoordIntPair(n, n2);
        this.genNetherBridge.generateStructure(this.worldObj, this.hellRNG, \u26032);
        for (n3 = 0; n3 < 8; ++n3) {
            this.field_177472_y.generate(this.worldObj, this.hellRNG, blockPos.add(this.hellRNG.nextInt(16) + 8, this.hellRNG.nextInt(120) + 4, this.hellRNG.nextInt(16) + 8));
        }
        for (n3 = 0; n3 < this.hellRNG.nextInt(this.hellRNG.nextInt(10) + 1) + 1; ++n3) {
            this.field_177470_t.generate(this.worldObj, this.hellRNG, blockPos.add(this.hellRNG.nextInt(16) + 8, this.hellRNG.nextInt(120) + 4, this.hellRNG.nextInt(16) + 8));
        }
        for (n3 = 0; n3 < this.hellRNG.nextInt(this.hellRNG.nextInt(10) + 1); ++n3) {
            this.field_177469_u.generate(this.worldObj, this.hellRNG, blockPos.add(this.hellRNG.nextInt(16) + 8, this.hellRNG.nextInt(120) + 4, this.hellRNG.nextInt(16) + 8));
        }
        for (n3 = 0; n3 < 10; ++n3) {
            this.field_177468_v.generate(this.worldObj, this.hellRNG, blockPos.add(this.hellRNG.nextInt(16) + 8, this.hellRNG.nextInt(128), this.hellRNG.nextInt(16) + 8));
        }
        if (this.hellRNG.nextBoolean()) {
            this.field_177471_z.generate(this.worldObj, this.hellRNG, blockPos.add(this.hellRNG.nextInt(16) + 8, this.hellRNG.nextInt(128), this.hellRNG.nextInt(16) + 8));
        }
        if (this.hellRNG.nextBoolean()) {
            this.field_177465_A.generate(this.worldObj, this.hellRNG, blockPos.add(this.hellRNG.nextInt(16) + 8, this.hellRNG.nextInt(128), this.hellRNG.nextInt(16) + 8));
        }
        for (n3 = 0; n3 < 16; ++n3) {
            this.field_177467_w.generate(this.worldObj, this.hellRNG, blockPos.add(this.hellRNG.nextInt(16), this.hellRNG.nextInt(108) + 10, this.hellRNG.nextInt(16)));
        }
        for (n3 = 0; n3 < 16; ++n3) {
            this.field_177473_x.generate(this.worldObj, this.hellRNG, blockPos.add(this.hellRNG.nextInt(16), this.hellRNG.nextInt(108) + 10, this.hellRNG.nextInt(16)));
        }
        BlockFalling.fallInstantly = false;
    }

    @Override
    public boolean populateChunk(IChunkProvider iChunkProvider, Chunk chunk, int n, int n2) {
        return false;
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
        return "HellRandomLevelSource";
    }

    @Override
    public List<BiomeGenBase.SpawnListEntry> getPossibleCreatures(EnumCreatureType enumCreatureType, BlockPos blockPos) {
        if (enumCreatureType == EnumCreatureType.MONSTER) {
            if (this.genNetherBridge.func_175795_b(blockPos)) {
                return this.genNetherBridge.getSpawnList();
            }
            if (this.genNetherBridge.isPositionInStructure(this.worldObj, blockPos) && this.worldObj.getBlockState(blockPos.down()).getBlock() == Blocks.nether_brick) {
                return this.genNetherBridge.getSpawnList();
            }
        }
        BiomeGenBase biomeGenBase = this.worldObj.getBiomeGenForCoords(blockPos);
        return biomeGenBase.getSpawnableList(enumCreatureType);
    }

    @Override
    public BlockPos getStrongholdGen(World world, String string, BlockPos blockPos) {
        return null;
    }

    @Override
    public int getLoadedChunkCount() {
        return 0;
    }

    @Override
    public void recreateStructures(Chunk chunk, int n, int n2) {
        this.genNetherBridge.generate(this, this.worldObj, n, n2, null);
    }

    @Override
    public Chunk provideChunk(BlockPos blockPos) {
        return this.provideChunk(blockPos.getX() >> 4, blockPos.getZ() >> 4);
    }
}

