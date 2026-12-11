/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.gen;

import java.util.Random;
import net.minecraft.world.gen.NoiseGenerator;
import net.minecraft.world.gen.NoiseGeneratorSimplex;

public class NoiseGeneratorPerlin
extends NoiseGenerator {
    private NoiseGeneratorSimplex[] field_151603_a;
    private int field_151602_b;

    public NoiseGeneratorPerlin(Random random, int n) {
        this.field_151602_b = n;
        this.field_151603_a = new NoiseGeneratorSimplex[n];
        for (\u2603 = 0; \u2603 < n; ++\u2603) {
            this.field_151603_a[\u2603] = new NoiseGeneratorSimplex(random);
        }
    }

    public double func_151601_a(double d, double d2) {
        double d3;
        d3 = 0.0;
        \u2603 = 1.0;
        for (int i = 0; i < this.field_151602_b; ++i) {
            d3 += this.field_151603_a[i].func_151605_a(d * \u2603, d2 * \u2603) / \u2603;
            \u2603 /= 2.0;
        }
        return d3;
    }

    public double[] func_151599_a(double[] dArray, double d, double d2, int n, int n2, double d3, double d4, double d5) {
        return this.func_151600_a(dArray, d, d2, n, n2, d3, d4, d5, 0.5);
    }

    public double[] func_151600_a(double[] dArray2, double d, double d2, int n, int n2, double d3, double d4, double d5, double d6) {
        double[] dArray2;
        if (dArray2 == null || dArray2.length < n * n2) {
            dArray2 = new double[n * n2];
        } else {
            for (int i = 0; i < dArray2.length; ++i) {
                dArray2[i] = 0.0;
            }
        }
        double d7 = 1.0;
        \u2603 = 1.0;
        for (int i = 0; i < this.field_151602_b; ++i) {
            this.field_151603_a[i].func_151606_a(dArray2, d, d2, n, n2, d3 * \u2603 * d7, d4 * \u2603 * d7, 0.55 / d7);
            \u2603 *= d5;
            d7 *= d6;
        }
        return dArray2;
    }
}

