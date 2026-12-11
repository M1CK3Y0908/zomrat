/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.gen;

import java.util.List;
import java.util.Random;
import net.minecraft.block.BlockFalling;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.EnumCreatureType;
import net.minecraft.init.Blocks;
import net.minecraft.util.BlockPos;
import net.minecraft.util.IProgressUpdate;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;
import net.minecraft.world.biome.BiomeGenBase;
import net.minecraft.world.chunk.Chunk;
import net.minecraft.world.chunk.ChunkPrimer;
import net.minecraft.world.chunk.IChunkProvider;
import net.minecraft.world.gen.NoiseGeneratorOctaves;

public class ChunkProviderEnd
implements IChunkProvider {
    private Random endRNG;
    private NoiseGeneratorOctaves noiseGen1;
    private NoiseGeneratorOctaves noiseGen2;
    private NoiseGeneratorOctaves noiseGen3;
    public NoiseGeneratorOctaves noiseGen4;
    public NoiseGeneratorOctaves noiseGen5;
    private World endWorld;
    private double[] densities;
    private BiomeGenBase[] biomesForGeneration;
    double[] noiseData1;
    double[] noiseData2;
    double[] noiseData3;
    double[] noiseData4;
    double[] noiseData5;

    public ChunkProviderEnd(World world, long l) {
        this.endWorld = world;
        this.endRNG = new Random(l);
        this.noiseGen1 = new NoiseGeneratorOctaves(this.endRNG, 16);
        this.noiseGen2 = new NoiseGeneratorOctaves(this.endRNG, 16);
        this.noiseGen3 = new NoiseGeneratorOctaves(this.endRNG, 8);
        this.noiseGen4 = new NoiseGeneratorOctaves(this.endRNG, 10);
        this.noiseGen5 = new NoiseGeneratorOctaves(this.endRNG, 16);
    }

    public void func_180520_a(int n, int n2, ChunkPrimer chunkPrimer) {
        int n3 = 2;
        \u2603 = n3 + 1;
        \u2603 = 33;
        \u2603 = n3 + 1;
        this.densities = this.initializeNoiseField(this.densities, n * n3, 0, n2 * n3, \u2603, \u2603, \u2603);
        for (\u2603 = 0; \u2603 < n3; ++\u2603) {
            for (\u2603 = 0; \u2603 < n3; ++\u2603) {
                for (\u2603 = 0; \u2603 < 32; ++\u2603) {
                    double d = 0.25;
                    \u2603 = this.densities[((\u2603 + 0) * \u2603 + \u2603 + 0) * \u2603 + \u2603 + 0];
                    \u2603 = this.densities[((\u2603 + 0) * \u2603 + \u2603 + 1) * \u2603 + \u2603 + 0];
                    \u2603 = this.densities[((\u2603 + 1) * \u2603 + \u2603 + 0) * \u2603 + \u2603 + 0];
                    \u2603 = this.densities[((\u2603 + 1) * \u2603 + \u2603 + 1) * \u2603 + \u2603 + 0];
                    \u2603 = (this.densities[((\u2603 + 0) * \u2603 + \u2603 + 0) * \u2603 + \u2603 + 1] - \u2603) * d;
                    \u2603 = (this.densities[((\u2603 + 0) * \u2603 + \u2603 + 1) * \u2603 + \u2603 + 1] - \u2603) * d;
                    \u2603 = (this.densities[((\u2603 + 1) * \u2603 + \u2603 + 0) * \u2603 + \u2603 + 1] - \u2603) * d;
                    \u2603 = (this.densities[((\u2603 + 1) * \u2603 + \u2603 + 1) * \u2603 + \u2603 + 1] - \u2603) * d;
                    for (int i = 0; i < 4; ++i) {
                        double d2 = 0.125;
                        \u2603 = \u2603;
                        \u2603 = \u2603;
                        \u2603 = (\u2603 - \u2603) * d2;
                        \u2603 = (\u2603 - \u2603) * d2;
                        for (int j = 0; j < 8; ++j) {
                            double d3 = 0.125;
                            \u2603 = \u2603;
                            \u2603 = (\u2603 - \u2603) * d3;
                            for (int k = 0; k < 8; ++k) {
                                IBlockState iBlockState = null;
                                if (\u2603 > 0.0) {
                                    iBlockState = Blocks.end_stone.getDefaultState();
                                }
                                int \u26032 = j + \u2603 * 8;
                                int \u26033 = i + \u2603 * 4;
                                int \u26034 = k + \u2603 * 8;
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

    public void func_180519_a(ChunkPrimer chunkPrimer) {
        for (int i = 0; i < 16; ++i) {
            for (\u2603 = 0; \u2603 < 16; ++\u2603) {
                \u2603 = 1;
                n = -1;
                IBlockState iBlockState = Blocks.end_stone.getDefaultState();
                \u2603 = Blocks.end_stone.getDefaultState();
                for (int j = 127; j >= 0; --j) {
                    int n;
                    IBlockState iBlockState2 = chunkPrimer.getBlockState(i, j, \u2603);
                    if (iBlockState2.getBlock().getMaterial() == Material.air) {
                        n = -1;
                        continue;
                    }
                    if (iBlockState2.getBlock() != Blocks.stone) continue;
                    if (n == -1) {
                        if (\u2603 <= 0) {
                            iBlockState = Blocks.air.getDefaultState();
                            \u2603 = Blocks.end_stone.getDefaultState();
                        }
                        n = \u2603;
                        if (j >= 0) {
                            chunkPrimer.setBlockState(i, j, \u2603, iBlockState);
                            continue;
                        }
                        chunkPrimer.setBlockState(i, j, \u2603, \u2603);
                        continue;
                    }
                    if (n <= 0) continue;
                    --n;
                    chunkPrimer.setBlockState(i, j, \u2603, \u2603);
                }
            }
        }
    }

    @Override
    public Chunk provideChunk(int n, int n2) {
        this.endRNG.setSeed((long)n * 341873128712L + (long)n2 * 132897987541L);
        ChunkPrimer chunkPrimer = new ChunkPrimer();
        this.biomesForGeneration = this.endWorld.getWorldChunkManager().loadBlockGeneratorData(this.biomesForGeneration, n * 16, n2 * 16, 16, 16);
        this.func_180520_a(n, n2, chunkPrimer);
        this.func_180519_a(chunkPrimer);
        Chunk \u26032 = new Chunk(this.endWorld, chunkPrimer, n, n2);
        byte[] \u26033 = \u26032.getBiomeArray();
        for (int i = 0; i < \u26033.length; ++i) {
            \u26033[i] = (byte)this.biomesForGeneration[i].biomeID;
        }
        \u26032.generateSkylightMap();
        return \u26032;
    }

    private double[] initializeNoiseField(double[] dArray2, int n, int n2, int n3, int n4, int n5, int n6) {
        if (dArray2 == null) {
            double[] dArray2 = new double[n4 * n5 * n6];
        }
        double d = 684.412;
        \u2603 = 684.412;
        this.noiseData4 = this.noiseGen4.generateNoiseOctaves(this.noiseData4, n, n3, n4, n6, 1.121, 1.121, 0.5);
        this.noiseData5 = this.noiseGen5.generateNoiseOctaves(this.noiseData5, n, n3, n4, n6, 200.0, 200.0, 0.5);
        this.noiseData1 = this.noiseGen3.generateNoiseOctaves(this.noiseData1, n, n2, n3, n4, n5, n6, (d *= 2.0) / 80.0, \u2603 / 160.0, d / 80.0);
        this.noiseData2 = this.noiseGen1.generateNoiseOctaves(this.noiseData2, n, n2, n3, n4, n5, n6, d, \u2603, d);
        this.noiseData3 = this.noiseGen2.generateNoiseOctaves(this.noiseData3, n, n2, n3, n4, n5, n6, d, \u2603, d);
        int \u26032 = 0;
        for (int i = 0; i < n4; ++i) {
            for (\u2603 = 0; \u2603 < n6; ++\u2603) {
                float f = (float)(i + n) / 1.0f;
                \u2603 = (float)(\u2603 + n3) / 1.0f;
                \u2603 = 100.0f - MathHelper.sqrt_float(f * f + \u2603 * \u2603) * 8.0f;
                if (\u2603 > 80.0f) {
                    \u2603 = 80.0f;
                }
                if (\u2603 < -100.0f) {
                    \u2603 = -100.0f;
                }
                for (int j = 0; j < n5; ++j) {
                    double d2 = 0.0;
                    \u2603 = this.noiseData2[\u26032] / 512.0;
                    \u2603 = this.noiseData3[\u26032] / 512.0;
                    \u2603 = (this.noiseData1[\u26032] / 10.0 + 1.0) / 2.0;
                    d2 = \u2603 < 0.0 ? \u2603 : (\u2603 > 1.0 ? \u2603 : \u2603 + (\u2603 - \u2603) * \u2603);
                    d2 -= 8.0;
                    d2 += (double)\u2603;
                    int \u26033 = 2;
                    if (j > n5 / 2 - \u26033) {
                        \u2603 = (float)(j - (n5 / 2 - \u26033)) / 64.0f;
                        \u2603 = MathHelper.clamp_double(\u2603, 0.0, 1.0);
                        d2 = d2 * (1.0 - \u2603) + -3000.0 * \u2603;
                    }
                    if (j < (\u26033 = 8)) {
                        \u2603 = (float)(\u26033 - j) / ((float)\u26033 - 1.0f);
                        d2 = d2 * (1.0 - \u2603) + -30.0 * \u2603;
                    }
                    dArray2[\u26032] = d2;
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
        BlockFalling.fallInstantly = true;
        BlockPos blockPos = new BlockPos(n * 16, 0, n2 * 16);
        this.endWorld.getBiomeGenForCoords(blockPos.add(16, 0, 16)).decorate(this.endWorld, this.endWorld.rand, blockPos);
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
        return "RandomLevelSource";
    }

    @Override
    public List<BiomeGenBase.SpawnListEntry> getPossibleCreatures(EnumCreatureType enumCreatureType, BlockPos blockPos) {
        return this.endWorld.getBiomeGenForCoords(blockPos).getSpawnableList(enumCreatureType);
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
    }

    @Override
    public Chunk provideChunk(BlockPos blockPos) {
        return this.provideChunk(blockPos.getX() >> 4, blockPos.getZ() >> 4);
    }
}

