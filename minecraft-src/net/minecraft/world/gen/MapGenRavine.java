/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.gen;

import java.util.Random;
import net.minecraft.block.state.IBlockState;
import net.minecraft.init.Blocks;
import net.minecraft.util.BlockPos;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;
import net.minecraft.world.chunk.ChunkPrimer;
import net.minecraft.world.gen.MapGenBase;

public class MapGenRavine
extends MapGenBase {
    private float[] field_75046_d = new float[1024];

    protected void func_180707_a(long l, int n, int n2, ChunkPrimer chunkPrimer, double d, double d2, double d3, float f, float f2, float f3, int n3, int n4, double d4) {
        int n5;
        Random random = new Random(l);
        double \u26032 = n * 16 + 8;
        double \u26033 = n2 * 16 + 8;
        float \u26034 = 0.0f;
        float \u26035 = 0.0f;
        if (n4 <= 0) {
            n5 = this.range * 16 - 16;
            n4 = n5 - random.nextInt(n5 / 4);
        }
        n5 = 0;
        if (n3 == -1) {
            n3 = n4 / 2;
            n5 = 1;
        }
        float \u26036 = 1.0f;
        for (\u2603 = 0; \u2603 < 256; ++\u2603) {
            if (\u2603 == 0 || random.nextInt(3) == 0) {
                \u26036 = 1.0f + random.nextFloat() * random.nextFloat() * 1.0f;
            }
            this.field_75046_d[\u2603] = \u26036 * \u26036;
        }
        while (n3 < n4) {
            double d5 = 1.5 + (double)(MathHelper.sin((float)n3 * (float)Math.PI / (float)n4) * f * 1.0f);
            \u2603 = d5 * d4;
            d5 *= (double)random.nextFloat() * 0.25 + 0.75;
            \u2603 *= (double)random.nextFloat() * 0.25 + 0.75;
            float \u26037 = MathHelper.cos(f3);
            float \u26038 = MathHelper.sin(f3);
            d += (double)(MathHelper.cos(f2) * \u26037);
            d2 += (double)\u26038;
            d3 += (double)(MathHelper.sin(f2) * \u26037);
            f3 *= 0.7f;
            f3 += \u26035 * 0.05f;
            f2 += \u26034 * 0.05f;
            \u26035 *= 0.8f;
            \u26034 *= 0.5f;
            \u26035 += (random.nextFloat() - random.nextFloat()) * random.nextFloat() * 2.0f;
            \u26034 += (random.nextFloat() - random.nextFloat()) * random.nextFloat() * 4.0f;
            if (n5 != 0 || random.nextInt(4) != 0) {
                \u2603 = d - \u26032;
                \u2603 = d3 - \u26033;
                \u2603 = n4 - n3;
                \u2603 = f + 2.0f + 16.0f;
                if (\u2603 * \u2603 + \u2603 * \u2603 - \u2603 * \u2603 > \u2603 * \u2603) {
                    return;
                }
                if (!(d < \u26032 - 16.0 - d5 * 2.0 || d3 < \u26033 - 16.0 - d5 * 2.0 || d > \u26032 + 16.0 + d5 * 2.0 || d3 > \u26033 + 16.0 + d5 * 2.0)) {
                    int n6 = MathHelper.floor_double(d - d5) - n * 16 - 1;
                    \u2603 = MathHelper.floor_double(d + d5) - n * 16 + 1;
                    \u2603 = MathHelper.floor_double(d2 - \u2603) - 1;
                    \u2603 = MathHelper.floor_double(d2 + \u2603) + 1;
                    \u2603 = MathHelper.floor_double(d3 - d5) - n2 * 16 - 1;
                    \u2603 = MathHelper.floor_double(d3 + d5) - n2 * 16 + 1;
                    if (n6 < 0) {
                        n6 = 0;
                    }
                    if (\u2603 > 16) {
                        \u2603 = 16;
                    }
                    if (\u2603 < 1) {
                        \u2603 = 1;
                    }
                    if (\u2603 > 248) {
                        \u2603 = 248;
                    }
                    if (\u2603 < 0) {
                        \u2603 = 0;
                    }
                    if (\u2603 > 16) {
                        \u2603 = 16;
                    }
                    boolean \u26039 = false;
                    for (\u2603 = n6; !\u26039 && \u2603 < \u2603; ++\u2603) {
                        for (i = \u2603; !\u26039 && i < \u2603; ++i) {
                            for (\u260310 = \u2603 + 1; !\u26039 && \u260310 >= \u2603 - 1; --\u260310) {
                                if (\u260310 < 0 || \u260310 >= 256) continue;
                                IBlockState iBlockState = chunkPrimer.getBlockState(\u2603, \u260310, i);
                                if (iBlockState.getBlock() == Blocks.flowing_water || iBlockState.getBlock() == Blocks.water) {
                                    \u26039 = true;
                                }
                                if (\u260310 == \u2603 - 1 || \u2603 == n6 || \u2603 == \u2603 - 1 || i == \u2603 || i == \u2603 - 1) continue;
                                int \u260310 = \u2603;
                            }
                        }
                    }
                    if (!\u26039) {
                        BlockPos.MutableBlockPos mutableBlockPos = new BlockPos.MutableBlockPos();
                        for (int i = n6; i < \u2603; ++i) {
                            double d6 = ((double)(i + n * 16) + 0.5 - d) / d5;
                            for (int j = \u2603; j < \u2603; ++j) {
                                double d7 = ((double)(j + n2 * 16) + 0.5 - d3) / d5;
                                boolean \u260311 = false;
                                if (!(d6 * d6 + d7 * d7 < 1.0)) continue;
                                for (int k = \u2603; k > \u2603; --k) {
                                    double d8 = ((double)(k - 1) + 0.5 - d2) / \u2603;
                                    if (!((d6 * d6 + d7 * d7) * (double)this.field_75046_d[k - 1] + d8 * d8 / 6.0 < 1.0)) continue;
                                    IBlockState \u260312 = chunkPrimer.getBlockState(i, k, j);
                                    if (\u260312.getBlock() == Blocks.grass) {
                                        \u260311 = true;
                                    }
                                    if (\u260312.getBlock() != Blocks.stone && \u260312.getBlock() != Blocks.dirt && \u260312.getBlock() != Blocks.grass) continue;
                                    if (k - 1 < 10) {
                                        chunkPrimer.setBlockState(i, k, j, Blocks.flowing_lava.getDefaultState());
                                        continue;
                                    }
                                    chunkPrimer.setBlockState(i, k, j, Blocks.air.getDefaultState());
                                    if (!\u260311 || chunkPrimer.getBlockState(i, k - 1, j).getBlock() != Blocks.dirt) continue;
                                    mutableBlockPos.set(i + n * 16, 0, j + n2 * 16);
                                    chunkPrimer.setBlockState(i, k - 1, j, this.worldObj.getBiomeGenForCoords((BlockPos)mutableBlockPos).topBlock);
                                }
                            }
                        }
                        if (n5 != 0) break;
                    }
                }
            }
            ++n3;
        }
    }

    @Override
    protected void recursiveGenerate(World world, int n, int n2, int n3, int n4, ChunkPrimer chunkPrimer) {
        if (this.rand.nextInt(50) != 0) {
            return;
        }
        double d = n * 16 + this.rand.nextInt(16);
        \u2603 = this.rand.nextInt(this.rand.nextInt(40) + 8) + 20;
        \u2603 = n2 * 16 + this.rand.nextInt(16);
        int \u26032 = 1;
        for (int i = 0; i < \u26032; ++i) {
            float f = this.rand.nextFloat() * (float)Math.PI * 2.0f;
            \u2603 = (this.rand.nextFloat() - 0.5f) * 2.0f / 8.0f;
            \u2603 = (this.rand.nextFloat() * 2.0f + this.rand.nextFloat()) * 2.0f;
            this.func_180707_a(this.rand.nextLong(), n3, n4, chunkPrimer, d, \u2603, \u2603, \u2603, f, \u2603, 0, 0, 3.0);
        }
    }
}

