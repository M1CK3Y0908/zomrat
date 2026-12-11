/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.gen.layer;

import net.minecraft.world.gen.layer.GenLayer;
import net.minecraft.world.gen.layer.IntCache;

public class GenLayerEdge
extends GenLayer {
    private final Mode field_151627_c;

    public GenLayerEdge(long l, GenLayer genLayer, Mode mode) {
        super(l);
        this.parent = genLayer;
        this.field_151627_c = mode;
    }

    @Override
    public int[] getInts(int n, int n2, int n3, int n4) {
        switch (this.field_151627_c) {
            default: {
                return this.getIntsCoolWarm(n, n2, n3, n4);
            }
            case HEAT_ICE: {
                return this.getIntsHeatIce(n, n2, n3, n4);
            }
            case SPECIAL: 
        }
        return this.getIntsSpecial(n, n2, n3, n4);
    }

    private int[] getIntsCoolWarm(int n, int n2, int n3, int n4) {
        int[] nArray;
        \u2603 = n - 1;
        \u2603 = n2 - 1;
        \u2603 = 1 + n3 + 1;
        \u2603 = 1 + n4 + 1;
        int[] nArray2 = this.parent.getInts(\u2603, \u2603, \u2603, \u2603);
        nArray = IntCache.getIntCache(n3 * n4);
        for (int i = 0; i < n4; ++i) {
            for (\u2603 = 0; \u2603 < n3; ++\u2603) {
                int n5;
                this.initChunkSeed(\u2603 + n, i + n2);
                n5 = nArray2[\u2603 + 1 + (i + 1) * \u2603];
                if (n5 == 1) {
                    \u2603 = nArray2[\u2603 + 1 + (i + 1 - 1) * \u2603];
                    \u2603 = nArray2[\u2603 + 1 + 1 + (i + 1) * \u2603];
                    \u2603 = nArray2[\u2603 + 1 - 1 + (i + 1) * \u2603];
                    \u2603 = nArray2[\u2603 + 1 + (i + 1 + 1) * \u2603];
                    boolean bl = \u2603 == 3 || \u2603 == 3 || \u2603 == 3 || \u2603 == 3;
                    boolean bl2 = \u2603 = \u2603 == 4 || \u2603 == 4 || \u2603 == 4 || \u2603 == 4;
                    if (bl || \u2603) {
                        n5 = 2;
                    }
                }
                nArray[\u2603 + i * n3] = n5;
            }
        }
        return nArray;
    }

    private int[] getIntsHeatIce(int n, int n2, int n3, int n4) {
        int[] nArray;
        \u2603 = n - 1;
        \u2603 = n2 - 1;
        \u2603 = 1 + n3 + 1;
        \u2603 = 1 + n4 + 1;
        int[] nArray2 = this.parent.getInts(\u2603, \u2603, \u2603, \u2603);
        nArray = IntCache.getIntCache(n3 * n4);
        for (int i = 0; i < n4; ++i) {
            for (\u2603 = 0; \u2603 < n3; ++\u2603) {
                int n5;
                n5 = nArray2[\u2603 + 1 + (i + 1) * \u2603];
                if (n5 == 4) {
                    \u2603 = nArray2[\u2603 + 1 + (i + 1 - 1) * \u2603];
                    \u2603 = nArray2[\u2603 + 1 + 1 + (i + 1) * \u2603];
                    \u2603 = nArray2[\u2603 + 1 - 1 + (i + 1) * \u2603];
                    \u2603 = nArray2[\u2603 + 1 + (i + 1 + 1) * \u2603];
                    boolean bl = \u2603 == 2 || \u2603 == 2 || \u2603 == 2 || \u2603 == 2;
                    boolean bl2 = \u2603 = \u2603 == 1 || \u2603 == 1 || \u2603 == 1 || \u2603 == 1;
                    if (\u2603 || bl) {
                        n5 = 3;
                    }
                }
                nArray[\u2603 + i * n3] = n5;
            }
        }
        return nArray;
    }

    private int[] getIntsSpecial(int n, int n2, int n3, int n4) {
        int[] nArray;
        int[] nArray2 = this.parent.getInts(n, n2, n3, n4);
        nArray = IntCache.getIntCache(n3 * n4);
        for (int i = 0; i < n4; ++i) {
            for (\u2603 = 0; \u2603 < n3; ++\u2603) {
                this.initChunkSeed(\u2603 + n, i + n2);
                \u2603 = nArray2[\u2603 + i * n3];
                if (\u2603 != 0 && this.nextInt(13) == 0) {
                    \u2603 |= 1 + this.nextInt(15) << 8 & 0xF00;
                }
                nArray[\u2603 + i * n3] = \u2603;
            }
        }
        return nArray;
    }

    public static enum Mode {
        COOL_WARM,
        HEAT_ICE,
        SPECIAL;

    }
}

