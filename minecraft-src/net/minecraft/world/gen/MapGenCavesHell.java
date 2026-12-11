/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.gen;

import java.util.Random;
import net.minecraft.block.state.IBlockState;
import net.minecraft.init.Blocks;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;
import net.minecraft.world.chunk.ChunkPrimer;
import net.minecraft.world.gen.MapGenBase;

public class MapGenCavesHell
extends MapGenBase {
    protected void func_180705_a(long l, int n, int n2, ChunkPrimer chunkPrimer, double d, double d2, double d3) {
        this.func_180704_a(l, n, n2, chunkPrimer, d, d2, d3, 1.0f + this.rand.nextFloat() * 6.0f, 0.0f, 0.0f, -1, -1, 0.5);
    }

    protected void func_180704_a(long l, int n, int n2, ChunkPrimer chunkPrimer, double d, double d2, double d3, float f, float f2, float \u260352, int n32, int n4, double d4) {
        int n5;
        \u2603 = n * 16 + 8;
        \u2603 = n2 * 16 + 8;
        float f3 = 0.0f;
        \u2603 = 0.0f;
        Random \u26032 = new Random(l);
        if (n4 <= 0) {
            n5 = this.range * 16 - 16;
            n4 = n5 - \u26032.nextInt(n5 / 4);
        }
        n5 = 0;
        if (n32 == -1) {
            n32 = n4 / 2;
            n5 = 1;
        }
        \u2603 = \u26032.nextInt(n4 / 2) + n4 / 4;
        boolean bl = \u2603 = \u26032.nextInt(6) == 0;
        while (n32 < n4) {
            int n32;
            double d5 = 1.5 + (double)(MathHelper.sin((float)n32 * (float)Math.PI / (float)n4) * f * 1.0f);
            \u2603 = d5 * d4;
            float \u26033 = MathHelper.cos(\u260352);
            float \u26034 = MathHelper.sin(\u260352);
            d += (double)(MathHelper.cos(f2) * \u26033);
            d2 += (double)\u26034;
            d3 += (double)(MathHelper.sin(f2) * \u26033);
            float \u260352 = \u2603 ? (\u260352 *= 0.92f) : (\u260352 *= 0.7f);
            \u260352 += \u2603 * 0.1f;
            f2 += f3 * 0.1f;
            \u2603 *= 0.9f;
            f3 *= 0.75f;
            \u2603 += (\u26032.nextFloat() - \u26032.nextFloat()) * \u26032.nextFloat() * 2.0f;
            f3 += (\u26032.nextFloat() - \u26032.nextFloat()) * \u26032.nextFloat() * 4.0f;
            if (n5 == 0 && n32 == \u2603 && f > 1.0f) {
                this.func_180704_a(\u26032.nextLong(), n, n2, chunkPrimer, d, d2, d3, \u26032.nextFloat() * 0.5f + 0.5f, f2 - 1.5707964f, \u260352 / 3.0f, n32, n4, 1.0);
                this.func_180704_a(\u26032.nextLong(), n, n2, chunkPrimer, d, d2, d3, \u26032.nextFloat() * 0.5f + 0.5f, f2 + 1.5707964f, \u260352 / 3.0f, n32, n4, 1.0);
                return;
            }
            if (n5 != 0 || \u26032.nextInt(4) != 0) {
                \u2603 = d - \u2603;
                \u2603 = d3 - \u2603;
                \u2603 = n4 - n32;
                \u2603 = f + 2.0f + 16.0f;
                if (\u2603 * \u2603 + \u2603 * \u2603 - \u2603 * \u2603 > \u2603 * \u2603) {
                    return;
                }
                if (!(d < \u2603 - 16.0 - d5 * 2.0 || d3 < \u2603 - 16.0 - d5 * 2.0 || d > \u2603 + 16.0 + d5 * 2.0 || d3 > \u2603 + 16.0 + d5 * 2.0)) {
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
                    if (\u2603 > 120) {
                        \u2603 = 120;
                    }
                    if (\u2603 < 0) {
                        \u2603 = 0;
                    }
                    if (\u2603 > 16) {
                        \u2603 = 16;
                    }
                    boolean \u26036 = false;
                    for (i = n6; !\u26036 && i < \u2603; ++i) {
                        for (\u2603 = \u2603; !\u26036 && \u2603 < \u2603; ++\u2603) {
                            for (\u26037 = \u2603 + 1; !\u26036 && \u26037 >= \u2603 - 1; --\u26037) {
                                if (\u26037 < 0 || \u26037 >= 128) continue;
                                IBlockState iBlockState = chunkPrimer.getBlockState(i, \u26037, \u2603);
                                if (iBlockState.getBlock() == Blocks.flowing_lava || iBlockState.getBlock() == Blocks.lava) {
                                    \u26036 = true;
                                }
                                if (\u26037 == \u2603 - 1 || i == n6 || i == \u2603 - 1 || \u2603 == \u2603 || \u2603 == \u2603 - 1) continue;
                                int \u26037 = \u2603;
                            }
                        }
                    }
                    if (!\u26036) {
                        for (int i = n6; i < \u2603; ++i) {
                            double d6 = ((double)(i + n * 16) + 0.5 - d) / d5;
                            for (int j = \u2603; j < \u2603; ++j) {
                                double d7 = ((double)(j + n2 * 16) + 0.5 - d3) / d5;
                                for (int k = \u2603; k > \u2603; --k) {
                                    double d8 = ((double)(k - 1) + 0.5 - d2) / \u2603;
                                    if (!(d8 > -0.7) || !(d6 * d6 + d8 * d8 + d7 * d7 < 1.0) || (\u2603 = chunkPrimer.getBlockState(i, k, j)).getBlock() != Blocks.netherrack && \u2603.getBlock() != Blocks.dirt && \u2603.getBlock() != Blocks.grass) continue;
                                    chunkPrimer.setBlockState(i, k, j, Blocks.air.getDefaultState());
                                }
                            }
                        }
                        if (n5 != 0) break;
                    }
                }
            }
            ++n32;
        }
    }

    @Override
    protected void recursiveGenerate(World world, int n, int n2, int n3, int n4, ChunkPrimer chunkPrimer) {
        int n5 = this.rand.nextInt(this.rand.nextInt(this.rand.nextInt(10) + 1) + 1);
        if (this.rand.nextInt(5) != 0) {
            n5 = 0;
        }
        for (\u2603 = 0; \u2603 < n5; ++\u2603) {
            double d = n * 16 + this.rand.nextInt(16);
            \u2603 = this.rand.nextInt(128);
            \u2603 = n2 * 16 + this.rand.nextInt(16);
            int \u26032 = 1;
            if (this.rand.nextInt(4) == 0) {
                this.func_180705_a(this.rand.nextLong(), n3, n4, chunkPrimer, d, \u2603, \u2603);
                \u26032 += this.rand.nextInt(4);
            }
            for (int i = 0; i < \u26032; ++i) {
                float f = this.rand.nextFloat() * (float)Math.PI * 2.0f;
                \u2603 = (this.rand.nextFloat() - 0.5f) * 2.0f / 8.0f;
                \u2603 = this.rand.nextFloat() * 2.0f + this.rand.nextFloat();
                this.func_180704_a(this.rand.nextLong(), n3, n4, chunkPrimer, d, \u2603, \u2603, \u2603 * 2.0f, f, \u2603, 0, 0, 0.5);
            }
        }
    }
}

