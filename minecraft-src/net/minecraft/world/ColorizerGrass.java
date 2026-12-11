/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world;

public class ColorizerGrass {
    private static int[] grassBuffer = new int[65536];

    public static void setGrassBiomeColorizer(int[] nArray) {
        grassBuffer = nArray;
    }

    public static int getGrassColor(double d, double d2) {
        int n = (int)((1.0 - (d2 *= d)) * 255.0);
        \u2603 = (int)((1.0 - d) * 255.0);
        \u2603 = n << 8 | \u2603;
        if (\u2603 > grassBuffer.length) {
            return -65281;
        }
        return grassBuffer[\u2603];
    }
}

