/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.biome;

import java.util.Arrays;
import java.util.Random;
import net.minecraft.block.BlockColored;
import net.minecraft.block.BlockDirt;
import net.minecraft.block.BlockSand;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.init.Blocks;
import net.minecraft.item.EnumDyeColor;
import net.minecraft.util.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.biome.BiomeGenBase;
import net.minecraft.world.chunk.ChunkPrimer;
import net.minecraft.world.gen.NoiseGeneratorPerlin;
import net.minecraft.world.gen.feature.WorldGenAbstractTree;

public class BiomeGenMesa
extends BiomeGenBase {
    private IBlockState[] field_150621_aC;
    private long field_150622_aD;
    private NoiseGeneratorPerlin field_150623_aE;
    private NoiseGeneratorPerlin field_150624_aF;
    private NoiseGeneratorPerlin field_150625_aG;
    private boolean field_150626_aH;
    private boolean field_150620_aI;

    public BiomeGenMesa(int n, boolean bl, boolean bl2) {
        super(n);
        this.field_150626_aH = bl;
        this.field_150620_aI = bl2;
        this.setDisableRain();
        this.setTemperatureRainfall(2.0f, 0.0f);
        this.spawnableCreatureList.clear();
        this.topBlock = Blocks.sand.getDefaultState().withProperty(BlockSand.VARIANT, BlockSand.EnumType.RED_SAND);
        this.fillerBlock = Blocks.stained_hardened_clay.getDefaultState();
        this.theBiomeDecorator.treesPerChunk = -999;
        this.theBiomeDecorator.deadBushPerChunk = 20;
        this.theBiomeDecorator.reedsPerChunk = 3;
        this.theBiomeDecorator.cactiPerChunk = 5;
        this.theBiomeDecorator.flowersPerChunk = 0;
        this.spawnableCreatureList.clear();
        if (bl2) {
            this.theBiomeDecorator.treesPerChunk = 5;
        }
    }

    @Override
    public WorldGenAbstractTree genBigTreeChance(Random random) {
        return this.worldGeneratorTrees;
    }

    @Override
    public int getFoliageColorAtPos(BlockPos blockPos) {
        return 10387789;
    }

    @Override
    public int getGrassColorAtPos(BlockPos blockPos) {
        return 9470285;
    }

    @Override
    public void decorate(World world, Random random, BlockPos blockPos) {
        super.decorate(world, random, blockPos);
    }

    @Override
    public void genTerrainBlocks(World world2, Random random, ChunkPrimer chunkPrimer2, int n3, int n2, double d) {
        int n3;
        World world2;
        if (this.field_150621_aC == null || this.field_150622_aD != world2.getSeed()) {
            this.func_150619_a(world2.getSeed());
        }
        if (this.field_150623_aE == null || this.field_150624_aF == null || this.field_150622_aD != world2.getSeed()) {
            Random random2 = new Random(this.field_150622_aD);
            this.field_150623_aE = new NoiseGeneratorPerlin(random2, 4);
            this.field_150624_aF = new NoiseGeneratorPerlin(random2, 1);
        }
        this.field_150622_aD = world2.getSeed();
        double \u26032 = 0.0;
        if (this.field_150626_aH) {
            int n4 = (n3 & 0xFFFFFFF0) + (n2 & 0xF);
            \u2603 = (n2 & 0xFFFFFFF0) + (n3 & 0xF);
            double \u26033 = Math.min(Math.abs(d), this.field_150623_aE.func_151601_a((double)n4 * 0.25, (double)\u2603 * 0.25));
            if (\u26033 > 0.0) {
                \u26032 = \u26033 * \u26033 * 2.5;
                double d2 = 0.001953125;
                \u2603 = Math.abs(this.field_150624_aF.func_151601_a((double)n4 * d2, (double)\u2603 * d2));
                \u2603 = Math.ceil(\u2603 * 50.0) + 14.0;
                if (\u26032 > \u2603) {
                    \u26032 = \u2603;
                }
                \u26032 += 64.0;
            }
        }
        n4 = n3 & 0xF;
        \u2603 = n2 & 0xF;
        \u2603 = world2.getSeaLevel();
        IBlockState \u26034 = Blocks.stained_hardened_clay.getDefaultState();
        IBlockState \u26035 = this.fillerBlock;
        \u2603 = (int)(d / 3.0 + 3.0 + random.nextDouble() * 0.25);
        boolean \u26036 = Math.cos(d / 3.0 * Math.PI) > 0.0;
        n5 = -1;
        boolean \u26037 = false;
        for (\u2603 = 255; \u2603 >= 0; --\u2603) {
            IBlockState \u26038;
            int n5;
            if (chunkPrimer2.getBlockState(\u2603, \u2603, n4).getBlock().getMaterial() == Material.air && \u2603 < (int)\u26032) {
                chunkPrimer2.setBlockState(\u2603, \u2603, n4, Blocks.stone.getDefaultState());
            }
            if (\u2603 <= random.nextInt(5)) {
                chunkPrimer2.setBlockState(\u2603, \u2603, n4, Blocks.bedrock.getDefaultState());
                continue;
            }
            IBlockState iBlockState = chunkPrimer2.getBlockState(\u2603, \u2603, n4);
            if (iBlockState.getBlock().getMaterial() == Material.air) {
                n5 = -1;
                continue;
            }
            if (iBlockState.getBlock() != Blocks.stone) continue;
            if (n5 == -1) {
                ChunkPrimer chunkPrimer2;
                \u26037 = false;
                if (\u2603 <= 0) {
                    \u26034 = null;
                    \u26035 = Blocks.stone.getDefaultState();
                } else if (\u2603 >= \u2603 - 4 && \u2603 <= \u2603 + 1) {
                    \u26034 = Blocks.stained_hardened_clay.getDefaultState();
                    \u26035 = this.fillerBlock;
                }
                if (\u2603 < \u2603 && (\u26034 == null || \u26034.getBlock().getMaterial() == Material.air)) {
                    \u26034 = Blocks.water.getDefaultState();
                }
                n5 = \u2603 + Math.max(0, \u2603 - \u2603);
                if (\u2603 >= \u2603 - 1) {
                    if (this.field_150620_aI && \u2603 > 86 + \u2603 * 2) {
                        if (\u26036) {
                            chunkPrimer2.setBlockState(\u2603, \u2603, n4, Blocks.dirt.getDefaultState().withProperty(BlockDirt.VARIANT, BlockDirt.DirtType.COARSE_DIRT));
                            continue;
                        }
                        chunkPrimer2.setBlockState(\u2603, \u2603, n4, Blocks.grass.getDefaultState());
                        continue;
                    }
                    if (\u2603 > \u2603 + 3 + \u2603) {
                        \u26038 = \u2603 < 64 || \u2603 > 127 ? Blocks.stained_hardened_clay.getDefaultState().withProperty(BlockColored.COLOR, EnumDyeColor.ORANGE) : (\u26036 ? Blocks.hardened_clay.getDefaultState() : this.func_180629_a(n3, \u2603, n2));
                        chunkPrimer2.setBlockState(\u2603, \u2603, n4, \u26038);
                        continue;
                    }
                    chunkPrimer2.setBlockState(\u2603, \u2603, n4, this.topBlock);
                    \u26037 = true;
                    continue;
                }
                chunkPrimer2.setBlockState(\u2603, \u2603, n4, \u26035);
                if (\u26035.getBlock() != Blocks.stained_hardened_clay) continue;
                chunkPrimer2.setBlockState(\u2603, \u2603, n4, \u26035.getBlock().getDefaultState().withProperty(BlockColored.COLOR, EnumDyeColor.ORANGE));
                continue;
            }
            if (n5 <= 0) continue;
            --n5;
            if (\u26037) {
                chunkPrimer2.setBlockState(\u2603, \u2603, n4, Blocks.stained_hardened_clay.getDefaultState().withProperty(BlockColored.COLOR, EnumDyeColor.ORANGE));
                continue;
            }
            \u26038 = this.func_180629_a(n3, \u2603, n2);
            chunkPrimer2.setBlockState(\u2603, \u2603, n4, \u26038);
        }
    }

    private void func_150619_a(long l) {
        int \u26035;
        int \u26034;
        int \u26033;
        int \u26032;
        this.field_150621_aC = new IBlockState[64];
        Arrays.fill(this.field_150621_aC, Blocks.hardened_clay.getDefaultState());
        Random random = new Random(l);
        this.field_150625_aG = new NoiseGeneratorPerlin(random, 1);
        for (\u26032 = 0; \u26032 < 64; ++\u26032) {
            if ((\u26032 += random.nextInt(5) + 1) >= 64) continue;
            this.field_150621_aC[\u26032] = Blocks.stained_hardened_clay.getDefaultState().withProperty(BlockColored.COLOR, EnumDyeColor.ORANGE);
        }
        \u26032 = random.nextInt(4) + 2;
        for (\u26033 = 0; \u26033 < \u26032; ++\u26033) {
            \u26034 = random.nextInt(3) + 1;
            \u26035 = random.nextInt(64);
            for (\u26036 = 0; \u26035 + \u26036 < 64 && \u26036 < \u26034; ++\u26036) {
                this.field_150621_aC[\u26035 + \u26036] = Blocks.stained_hardened_clay.getDefaultState().withProperty(BlockColored.COLOR, EnumDyeColor.YELLOW);
            }
        }
        \u26033 = random.nextInt(4) + 2;
        for (\u26034 = 0; \u26034 < \u26033; ++\u26034) {
            \u26035 = random.nextInt(3) + 2;
            \u26036 = random.nextInt(64);
            for (i = 0; \u26036 + i < 64 && i < \u26035; ++i) {
                this.field_150621_aC[\u26036 + i] = Blocks.stained_hardened_clay.getDefaultState().withProperty(BlockColored.COLOR, EnumDyeColor.BROWN);
            }
        }
        \u26034 = random.nextInt(4) + 2;
        for (\u26035 = 0; \u26035 < \u26034; ++\u26035) {
            \u26036 = random.nextInt(3) + 1;
            i = random.nextInt(64);
            for (\u2603 = 0; i + \u2603 < 64 && \u2603 < \u26036; ++\u2603) {
                this.field_150621_aC[i + \u2603] = Blocks.stained_hardened_clay.getDefaultState().withProperty(BlockColored.COLOR, EnumDyeColor.RED);
            }
        }
        \u26035 = random.nextInt(3) + 3;
        int \u26036 = 0;
        for (int i = 0; i < \u26035; ++i) {
            \u2603 = 1;
            \u26036 += random.nextInt(16) + 4;
            for (\u2603 = 0; \u26036 + \u2603 < 64 && \u2603 < \u2603; ++\u2603) {
                this.field_150621_aC[\u26036 + \u2603] = Blocks.stained_hardened_clay.getDefaultState().withProperty(BlockColored.COLOR, EnumDyeColor.WHITE);
                if (\u26036 + \u2603 > 1 && random.nextBoolean()) {
                    this.field_150621_aC[\u26036 + \u2603 - 1] = Blocks.stained_hardened_clay.getDefaultState().withProperty(BlockColored.COLOR, EnumDyeColor.SILVER);
                }
                if (\u26036 + \u2603 >= 63 || !random.nextBoolean()) continue;
                this.field_150621_aC[\u26036 + \u2603 + 1] = Blocks.stained_hardened_clay.getDefaultState().withProperty(BlockColored.COLOR, EnumDyeColor.SILVER);
            }
        }
    }

    private IBlockState func_180629_a(int n, int n2, int n3) {
        \u2603 = (int)Math.round(this.field_150625_aG.func_151601_a((double)n * 1.0 / 512.0, (double)n * 1.0 / 512.0) * 2.0);
        return this.field_150621_aC[(n2 + \u2603 + 64) % 64];
    }

    @Override
    protected BiomeGenBase createMutatedBiome(int n) {
        boolean bl = this.biomeID == BiomeGenBase.mesa.biomeID;
        BiomeGenMesa \u26032 = new BiomeGenMesa(n, bl, this.field_150620_aI);
        if (!bl) {
            \u26032.setHeight(height_LowHills);
            \u26032.setBiomeName(this.biomeName + " M");
        } else {
            \u26032.setBiomeName(this.biomeName + " (Bryce)");
        }
        \u26032.func_150557_a(this.color, true);
        return \u26032;
    }
}

