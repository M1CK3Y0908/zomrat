/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.gen.layer;

import net.minecraft.world.gen.layer.GenLayer;
import net.minecraft.world.gen.layer.IntCache;

public class GenLayerRiverInit
extends GenLayer {
    public GenLayerRiverInit(long l, GenLayer genLayer) {
        super(l);
        this.parent = genLayer;
    }

    @Override
    public int[] getInts(int n, int n2, int n3, int n4) {
        int[] nArray;
        int[] nArray2 = this.parent.getInts(n, n2, n3, n4);
        nArray = IntCache.getIntCache(n3 * n4);
        for (int i = 0; i < n4; ++i) {
            for (\u2603 = 0; \u2603 < n3; ++\u2603) {
                this.initChunkSeed(\u2603 + n, i + n2);
                nArray[\u2603 + i * n3] = nArray2[\u2603 + i * n3] > 0 ? this.nextInt(299999) + 2 : 0;
            }
        }
        return nArray;
    }
}

