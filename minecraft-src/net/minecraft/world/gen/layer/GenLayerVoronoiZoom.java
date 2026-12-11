/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.gen.layer;

import net.minecraft.world.gen.layer.GenLayer;
import net.minecraft.world.gen.layer.IntCache;

public class GenLayerVoronoiZoom
extends GenLayer {
    public GenLayerVoronoiZoom(long l, GenLayer genLayer) {
        super(l);
        this.parent = genLayer;
    }

    @Override
    public int[] getInts(int n, int n2, int n32, int n4) {
        int n32;
        \u2603 = (n -= 2) >> 2;
        \u2603 = (n2 -= 2) >> 2;
        \u2603 = (n32 >> 2) + 2;
        \u2603 = (n4 >> 2) + 2;
        int[] nArray = this.parent.getInts(\u2603, \u2603, \u2603, \u2603);
        int \u26032 = \u2603 - 1 << 2;
        int \u26033 = \u2603 - 1 << 2;
        \u2603 = IntCache.getIntCache(\u26032 * \u26033);
        for (int i = 0; i < \u2603 - 1; ++i) {
            n5 = nArray[\u2603 + 0 + (i + 0) * \u2603];
            \u2603 = nArray[\u2603 + 0 + (i + 1) * \u2603];
            for (\u2603 = 0; \u2603 < \u2603 - 1; ++\u2603) {
                double d = 3.6;
                this.initChunkSeed(\u2603 + \u2603 << 2, i + \u2603 << 2);
                \u2603 = ((double)this.nextInt(1024) / 1024.0 - 0.5) * 3.6;
                \u2603 = ((double)this.nextInt(1024) / 1024.0 - 0.5) * 3.6;
                this.initChunkSeed(\u2603 + \u2603 + 1 << 2, i + \u2603 << 2);
                \u2603 = ((double)this.nextInt(1024) / 1024.0 - 0.5) * 3.6 + 4.0;
                \u2603 = ((double)this.nextInt(1024) / 1024.0 - 0.5) * 3.6;
                this.initChunkSeed(\u2603 + \u2603 << 2, i + \u2603 + 1 << 2);
                \u2603 = ((double)this.nextInt(1024) / 1024.0 - 0.5) * 3.6;
                \u2603 = ((double)this.nextInt(1024) / 1024.0 - 0.5) * 3.6 + 4.0;
                this.initChunkSeed(\u2603 + \u2603 + 1 << 2, i + \u2603 + 1 << 2);
                \u2603 = ((double)this.nextInt(1024) / 1024.0 - 0.5) * 3.6 + 4.0;
                \u2603 = ((double)this.nextInt(1024) / 1024.0 - 0.5) * 3.6 + 4.0;
                int \u26034 = nArray[\u2603 + 1 + (i + 0) * \u2603] & 0xFF;
                int \u26035 = nArray[\u2603 + 1 + (i + 1) * \u2603] & 0xFF;
                for (int j = 0; j < 4; ++j) {
                    \u2603 = ((i << 2) + j) * \u26032 + (\u2603 << 2);
                    for (\u2603 = 0; \u2603 < 4; ++\u2603) {
                        double d2 = ((double)j - \u2603) * ((double)j - \u2603) + ((double)\u2603 - \u2603) * ((double)\u2603 - \u2603);
                        \u2603 = ((double)j - \u2603) * ((double)j - \u2603) + ((double)\u2603 - \u2603) * ((double)\u2603 - \u2603);
                        \u2603 = ((double)j - \u2603) * ((double)j - \u2603) + ((double)\u2603 - \u2603) * ((double)\u2603 - \u2603);
                        \u2603 = ((double)j - \u2603) * ((double)j - \u2603) + ((double)\u2603 - \u2603) * ((double)\u2603 - \u2603);
                        \u2603[\u2603++] = d2 < \u2603 && d2 < \u2603 && d2 < \u2603 ? n5 : (\u2603 < d2 && \u2603 < \u2603 && \u2603 < \u2603 ? \u26034 : (\u2603 < d2 && \u2603 < \u2603 && \u2603 < \u2603 ? \u2603 : \u26035));
                    }
                }
                int n5 = \u26034;
                \u2603 = \u26035;
            }
        }
        int[] \u26036 = IntCache.getIntCache(n32 * n4);
        for (\u2603 = 0; \u2603 < n4; ++\u2603) {
            System.arraycopy(\u2603, (\u2603 + (n2 & 3)) * \u26032 + (n & 3), \u26036, \u2603 * n32, n32);
        }
        return \u26036;
    }
}

