/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.gen;

import java.util.Random;

public class NoiseGeneratorSimplex {
    private static int[][] field_151611_e = new int[][]{{1, 1, 0}, {-1, 1, 0}, {1, -1, 0}, {-1, -1, 0}, {1, 0, 1}, {-1, 0, 1}, {1, 0, -1}, {-1, 0, -1}, {0, 1, 1}, {0, -1, 1}, {0, 1, -1}, {0, -1, -1}};
    public static final double field_151614_a = Math.sqrt(3.0);
    private int[] field_151608_f = new int[512];
    public double field_151612_b;
    public double field_151613_c;
    public double field_151610_d;
    private static final double field_151609_g = 0.5 * (field_151614_a - 1.0);
    private static final double field_151615_h = (3.0 - field_151614_a) / 6.0;

    public NoiseGeneratorSimplex() {
        this(new Random());
    }

    public NoiseGeneratorSimplex(Random random) {
        int n;
        this.field_151612_b = random.nextDouble() * 256.0;
        this.field_151613_c = random.nextDouble() * 256.0;
        this.field_151610_d = random.nextDouble() * 256.0;
        for (n = 0; n < 256; ++n) {
            this.field_151608_f[n] = n;
        }
        for (n = 0; n < 256; ++n) {
            \u2603 = random.nextInt(256 - n) + n;
            \u2603 = this.field_151608_f[n];
            this.field_151608_f[n] = this.field_151608_f[\u2603];
            this.field_151608_f[\u2603] = \u2603;
            this.field_151608_f[n + 256] = this.field_151608_f[n];
        }
    }

    private static int func_151607_a(double d) {
        return d > 0.0 ? (int)d : (int)d - 1;
    }

    private static double func_151604_a(int[] nArray, double d, double d2) {
        return (double)nArray[0] * d + (double)nArray[1] * d2;
    }

    public double func_151605_a(double d, double d2) {
        double \u26039;
        \u2603 = 0.5 * (field_151614_a - 1.0);
        \u2603 = (d + d2) * \u2603;
        int n = NoiseGeneratorSimplex.func_151607_a(d + \u2603);
        double \u26032 = (double)n - (\u2603 = (double)(n + (\u2603 = NoiseGeneratorSimplex.func_151607_a(d2 + \u2603))) * (\u2603 = (3.0 - field_151614_a) / 6.0));
        double \u26033 = d - \u26032;
        if (\u26033 > (\u2603 = d2 - (\u2603 = (double)\u2603 - \u2603))) {
            \u2603 = 1;
            \u2603 = 0;
        } else {
            \u2603 = 0;
            \u2603 = 1;
        }
        double \u26034 = \u26033 - (double)\u2603 + \u2603;
        double \u26035 = \u2603 - (double)\u2603 + \u2603;
        double \u26036 = \u26033 - 1.0 + 2.0 * \u2603;
        double \u26037 = \u2603 - 1.0 + 2.0 * \u2603;
        \u2603 = n & 0xFF;
        \u2603 = \u2603 & 0xFF;
        n2 = this.field_151608_f[\u2603 + this.field_151608_f[\u2603]] % 12;
        \u2603 = this.field_151608_f[\u2603 + \u2603 + this.field_151608_f[\u2603 + \u2603]] % 12;
        \u2603 = this.field_151608_f[\u2603 + 1 + this.field_151608_f[\u2603 + 1]] % 12;
        double \u26038 = 0.5 - \u26033 * \u26033 - \u2603 * \u2603;
        if (\u26038 < 0.0) {
            \u26039 = 0.0;
        } else {
            int n2;
            \u26038 *= \u26038;
            \u26039 = \u26038 * \u26038 * NoiseGeneratorSimplex.func_151604_a(field_151611_e[n2], \u26033, \u2603);
        }
        double d3 = 0.5 - \u26034 * \u26034 - \u26035 * \u26035;
        if (d3 < 0.0) {
            \u2603 = 0.0;
        } else {
            d3 *= d3;
            \u2603 = d3 * d3 * NoiseGeneratorSimplex.func_151604_a(field_151611_e[\u2603], \u26034, \u26035);
        }
        \u2603 = 0.5 - \u26036 * \u26036 - \u26037 * \u26037;
        if (\u2603 < 0.0) {
            \u2603 = 0.0;
        } else {
            \u2603 *= \u2603;
            \u2603 = \u2603 * \u2603 * NoiseGeneratorSimplex.func_151604_a(field_151611_e[\u2603], \u26036, \u26037);
        }
        return 70.0 * (\u26039 + \u2603 + \u2603);
    }

    public void func_151606_a(double[] dArray, double d, double d2, int n, int n2, double d3, double d4, double d5) {
        int n3 = 0;
        for (\u2603 = 0; \u2603 < n2; ++\u2603) {
            double d6 = (d2 + (double)\u2603) * d4 + this.field_151613_c;
            for (int i = 0; i < n; ++i) {
                double d7;
                int n4;
                double d8 = (d + (double)i) * d3 + this.field_151612_b;
                \u2603 = (d8 + d6) * field_151609_g;
                int \u26032 = NoiseGeneratorSimplex.func_151607_a(d8 + \u2603);
                \u2603 = (double)\u26032 - (\u2603 = (double)(\u26032 + (\u2603 = NoiseGeneratorSimplex.func_151607_a(d6 + \u2603))) * field_151615_h);
                d7 = d8 - \u2603;
                if (d7 > (\u2603 = d6 - (\u2603 = (double)\u2603 - \u2603))) {
                    n4 = 1;
                    \u2603 = 0;
                } else {
                    n4 = 0;
                    \u2603 = 1;
                }
                \u2603 = d7 - (double)n4 + field_151615_h;
                \u2603 = \u2603 - (double)\u2603 + field_151615_h;
                \u2603 = d7 - 1.0 + 2.0 * field_151615_h;
                \u2603 = \u2603 - 1.0 + 2.0 * field_151615_h;
                int \u26033 = \u26032 & 0xFF;
                int \u26034 = \u2603 & 0xFF;
                int \u26035 = this.field_151608_f[\u26033 + this.field_151608_f[\u26034]] % 12;
                int \u26036 = this.field_151608_f[\u26033 + n4 + this.field_151608_f[\u26034 + \u2603]] % 12;
                int \u26037 = this.field_151608_f[\u26033 + 1 + this.field_151608_f[\u26034 + 1]] % 12;
                \u2603 = 0.5 - d7 * d7 - \u2603 * \u2603;
                if (\u2603 < 0.0) {
                    \u2603 = 0.0;
                } else {
                    \u2603 *= \u2603;
                    \u2603 = \u2603 * \u2603 * NoiseGeneratorSimplex.func_151604_a(field_151611_e[\u26035], d7, \u2603);
                }
                \u2603 = 0.5 - \u2603 * \u2603 - \u2603 * \u2603;
                if (\u2603 < 0.0) {
                    \u2603 = 0.0;
                } else {
                    \u2603 *= \u2603;
                    \u2603 = \u2603 * \u2603 * NoiseGeneratorSimplex.func_151604_a(field_151611_e[\u26036], \u2603, \u2603);
                }
                \u2603 = 0.5 - \u2603 * \u2603 - \u2603 * \u2603;
                if (\u2603 < 0.0) {
                    \u2603 = 0.0;
                } else {
                    \u2603 *= \u2603;
                    \u2603 = \u2603 * \u2603 * NoiseGeneratorSimplex.func_151604_a(field_151611_e[\u26037], \u2603, \u2603);
                }
                int n5 = n3++;
                dArray[n5] = dArray[n5] + 70.0 * (\u2603 + \u2603 + \u2603) * d5;
            }
        }
    }
}

