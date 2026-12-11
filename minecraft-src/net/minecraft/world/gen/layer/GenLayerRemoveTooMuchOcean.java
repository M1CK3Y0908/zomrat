/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.gen.layer;

import net.minecraft.world.gen.layer.GenLayer;
import net.minecraft.world.gen.layer.IntCache;

public class GenLayerRemoveTooMuchOcean
extends GenLayer {
    public GenLayerRemoveTooMuchOcean(long l, GenLayer genLayer) {
        super(l);
        this.parent = genLayer;
    }

    @Override
    public int[] getInts(int n, int n2, int n3, int n4) {
        int[] nArray;
        \u2603 = n - 1;
        \u2603 = n2 - 1;
        \u2603 = n3 + 2;
        \u2603 = n4 + 2;
        int[] nArray2 = this.parent.getInts(\u2603, \u2603, \u2603, \u2603);
        nArray = IntCache.getIntCache(n3 * n4);
        for (int i = 0; i < n4; ++i) {
            for (\u2603 = 0; \u2603 < n3; ++\u2603) {
                \u2603 = nArray2[\u2603 + 1 + (i + 1 - 1) * (n3 + 2)];
                \u2603 = nArray2[\u2603 + 1 + 1 + (i + 1) * (n3 + 2)];
                \u2603 = nArray2[\u2603 + 1 - 1 + (i + 1) * (n3 + 2)];
                \u2603 = nArray2[\u2603 + 1 + (i + 1 + 1) * (n3 + 2)];
                nArray[\u2603 + i * n3] = \u2603 = nArray2[\u2603 + 1 + (i + 1) * \u2603];
                this.initChunkSeed(\u2603 + n, i + n2);
                if (\u2603 != 0 || \u2603 != 0 || \u2603 != 0 || \u2603 != 0 || \u2603 != 0 || this.nextInt(2) != 0) continue;
                nArray[\u2603 + i * n3] = 1;
            }
        }
        return nArray;
    }
}

