/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.gen.layer;

import net.minecraft.world.biome.BiomeGenBase;
import net.minecraft.world.biome.BiomeGenJungle;
import net.minecraft.world.biome.BiomeGenMesa;
import net.minecraft.world.gen.layer.GenLayer;
import net.minecraft.world.gen.layer.IntCache;

public class GenLayerShore
extends GenLayer {
    public GenLayerShore(long l, GenLayer genLayer) {
        super(l);
        this.parent = genLayer;
    }

    @Override
    public int[] getInts(int n, int n2, int n3, int n4) {
        int[] nArray;
        int[] nArray2 = this.parent.getInts(n - 1, n2 - 1, n3 + 2, n4 + 2);
        nArray = IntCache.getIntCache(n3 * n4);
        for (int i = 0; i < n4; ++i) {
            for (\u2603 = 0; \u2603 < n3; ++\u2603) {
                int n5;
                int n6;
                this.initChunkSeed(\u2603 + n, i + n2);
                n5 = nArray2[\u2603 + 1 + (i + 1) * (n3 + 2)];
                BiomeGenBase biomeGenBase = BiomeGenBase.getBiome(n5);
                if (n5 == BiomeGenBase.mushroomIsland.biomeID) {
                    n6 = nArray2[\u2603 + 1 + (i + 1 - 1) * (n3 + 2)];
                    \u2603 = nArray2[\u2603 + 1 + 1 + (i + 1) * (n3 + 2)];
                    \u2603 = nArray2[\u2603 + 1 - 1 + (i + 1) * (n3 + 2)];
                    \u2603 = nArray2[\u2603 + 1 + (i + 1 + 1) * (n3 + 2)];
                    if (n6 == BiomeGenBase.ocean.biomeID || \u2603 == BiomeGenBase.ocean.biomeID || \u2603 == BiomeGenBase.ocean.biomeID || \u2603 == BiomeGenBase.ocean.biomeID) {
                        nArray[\u2603 + i * n3] = BiomeGenBase.mushroomIslandShore.biomeID;
                        continue;
                    }
                    nArray[\u2603 + i * n3] = n5;
                    continue;
                }
                if (biomeGenBase != null && biomeGenBase.getBiomeClass() == BiomeGenJungle.class) {
                    n6 = nArray2[\u2603 + 1 + (i + 1 - 1) * (n3 + 2)];
                    \u2603 = nArray2[\u2603 + 1 + 1 + (i + 1) * (n3 + 2)];
                    \u2603 = nArray2[\u2603 + 1 - 1 + (i + 1) * (n3 + 2)];
                    \u2603 = nArray2[\u2603 + 1 + (i + 1 + 1) * (n3 + 2)];
                    if (!(this.func_151631_c(n6) && this.func_151631_c(\u2603) && this.func_151631_c(\u2603) && this.func_151631_c(\u2603))) {
                        nArray[\u2603 + i * n3] = BiomeGenBase.jungleEdge.biomeID;
                        continue;
                    }
                    if (GenLayerShore.isBiomeOceanic(n6) || GenLayerShore.isBiomeOceanic(\u2603) || GenLayerShore.isBiomeOceanic(\u2603) || GenLayerShore.isBiomeOceanic(\u2603)) {
                        nArray[\u2603 + i * n3] = BiomeGenBase.beach.biomeID;
                        continue;
                    }
                    nArray[\u2603 + i * n3] = n5;
                    continue;
                }
                if (n5 == BiomeGenBase.extremeHills.biomeID || n5 == BiomeGenBase.extremeHillsPlus.biomeID || n5 == BiomeGenBase.extremeHillsEdge.biomeID) {
                    this.func_151632_a(nArray2, nArray, \u2603, i, n3, n5, BiomeGenBase.stoneBeach.biomeID);
                    continue;
                }
                if (biomeGenBase != null && biomeGenBase.isSnowyBiome()) {
                    this.func_151632_a(nArray2, nArray, \u2603, i, n3, n5, BiomeGenBase.coldBeach.biomeID);
                    continue;
                }
                if (n5 == BiomeGenBase.mesa.biomeID || n5 == BiomeGenBase.mesaPlateau_F.biomeID) {
                    n6 = nArray2[\u2603 + 1 + (i + 1 - 1) * (n3 + 2)];
                    \u2603 = nArray2[\u2603 + 1 + 1 + (i + 1) * (n3 + 2)];
                    \u2603 = nArray2[\u2603 + 1 - 1 + (i + 1) * (n3 + 2)];
                    \u2603 = nArray2[\u2603 + 1 + (i + 1 + 1) * (n3 + 2)];
                    if (GenLayerShore.isBiomeOceanic(n6) || GenLayerShore.isBiomeOceanic(\u2603) || GenLayerShore.isBiomeOceanic(\u2603) || GenLayerShore.isBiomeOceanic(\u2603)) {
                        nArray[\u2603 + i * n3] = n5;
                        continue;
                    }
                    if (!(this.func_151633_d(n6) && this.func_151633_d(\u2603) && this.func_151633_d(\u2603) && this.func_151633_d(\u2603))) {
                        nArray[\u2603 + i * n3] = BiomeGenBase.desert.biomeID;
                        continue;
                    }
                    nArray[\u2603 + i * n3] = n5;
                    continue;
                }
                if (n5 != BiomeGenBase.ocean.biomeID && n5 != BiomeGenBase.deepOcean.biomeID && n5 != BiomeGenBase.river.biomeID && n5 != BiomeGenBase.swampland.biomeID) {
                    n6 = nArray2[\u2603 + 1 + (i + 1 - 1) * (n3 + 2)];
                    \u2603 = nArray2[\u2603 + 1 + 1 + (i + 1) * (n3 + 2)];
                    \u2603 = nArray2[\u2603 + 1 - 1 + (i + 1) * (n3 + 2)];
                    \u2603 = nArray2[\u2603 + 1 + (i + 1 + 1) * (n3 + 2)];
                    if (GenLayerShore.isBiomeOceanic(n6) || GenLayerShore.isBiomeOceanic(\u2603) || GenLayerShore.isBiomeOceanic(\u2603) || GenLayerShore.isBiomeOceanic(\u2603)) {
                        nArray[\u2603 + i * n3] = BiomeGenBase.beach.biomeID;
                        continue;
                    }
                    nArray[\u2603 + i * n3] = n5;
                    continue;
                }
                nArray[\u2603 + i * n3] = n5;
            }
        }
        return nArray;
    }

    private void func_151632_a(int[] nArray, int[] nArray2, int n, int n2, int n3, int n4, int n5) {
        if (GenLayerShore.isBiomeOceanic(n4)) {
            nArray2[n + n2 * n3] = n4;
            return;
        }
        \u2603 = nArray[n + 1 + (n2 + 1 - 1) * (n3 + 2)];
        \u2603 = nArray[n + 1 + 1 + (n2 + 1) * (n3 + 2)];
        \u2603 = nArray[n + 1 - 1 + (n2 + 1) * (n3 + 2)];
        \u2603 = nArray[n + 1 + (n2 + 1 + 1) * (n3 + 2)];
        nArray2[n + n2 * n3] = GenLayerShore.isBiomeOceanic(\u2603) || GenLayerShore.isBiomeOceanic(\u2603) || GenLayerShore.isBiomeOceanic(\u2603) || GenLayerShore.isBiomeOceanic(\u2603) ? n5 : n4;
    }

    private boolean func_151631_c(int n) {
        if (BiomeGenBase.getBiome(n) != null && BiomeGenBase.getBiome(n).getBiomeClass() == BiomeGenJungle.class) {
            return true;
        }
        return n == BiomeGenBase.jungleEdge.biomeID || n == BiomeGenBase.jungle.biomeID || n == BiomeGenBase.jungleHills.biomeID || n == BiomeGenBase.forest.biomeID || n == BiomeGenBase.taiga.biomeID || GenLayerShore.isBiomeOceanic(n);
    }

    private boolean func_151633_d(int n) {
        return BiomeGenBase.getBiome(n) instanceof BiomeGenMesa;
    }
}

