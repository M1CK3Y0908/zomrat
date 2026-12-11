/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.gen.layer;

import net.minecraft.world.biome.BiomeGenBase;
import net.minecraft.world.gen.layer.GenLayer;
import net.minecraft.world.gen.layer.IntCache;

public class GenLayerBiomeEdge
extends GenLayer {
    public GenLayerBiomeEdge(long l, GenLayer genLayer) {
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
                this.initChunkSeed(\u2603 + n, i + n2);
                \u2603 = nArray2[\u2603 + 1 + (i + 1) * (n3 + 2)];
                if (this.replaceBiomeEdgeIfNecessary(nArray2, nArray, \u2603, i, n3, \u2603, BiomeGenBase.extremeHills.biomeID, BiomeGenBase.extremeHillsEdge.biomeID) || this.replaceBiomeEdge(nArray2, nArray, \u2603, i, n3, \u2603, BiomeGenBase.mesaPlateau_F.biomeID, BiomeGenBase.mesa.biomeID) || this.replaceBiomeEdge(nArray2, nArray, \u2603, i, n3, \u2603, BiomeGenBase.mesaPlateau.biomeID, BiomeGenBase.mesa.biomeID) || this.replaceBiomeEdge(nArray2, nArray, \u2603, i, n3, \u2603, BiomeGenBase.megaTaiga.biomeID, BiomeGenBase.taiga.biomeID)) continue;
                if (\u2603 == BiomeGenBase.desert.biomeID) {
                    \u2603 = nArray2[\u2603 + 1 + (i + 1 - 1) * (n3 + 2)];
                    \u2603 = nArray2[\u2603 + 1 + 1 + (i + 1) * (n3 + 2)];
                    \u2603 = nArray2[\u2603 + 1 - 1 + (i + 1) * (n3 + 2)];
                    \u2603 = nArray2[\u2603 + 1 + (i + 1 + 1) * (n3 + 2)];
                    if (\u2603 == BiomeGenBase.icePlains.biomeID || \u2603 == BiomeGenBase.icePlains.biomeID || \u2603 == BiomeGenBase.icePlains.biomeID || \u2603 == BiomeGenBase.icePlains.biomeID) {
                        nArray[\u2603 + i * n3] = BiomeGenBase.extremeHillsPlus.biomeID;
                        continue;
                    }
                    nArray[\u2603 + i * n3] = \u2603;
                    continue;
                }
                if (\u2603 == BiomeGenBase.swampland.biomeID) {
                    \u2603 = nArray2[\u2603 + 1 + (i + 1 - 1) * (n3 + 2)];
                    \u2603 = nArray2[\u2603 + 1 + 1 + (i + 1) * (n3 + 2)];
                    \u2603 = nArray2[\u2603 + 1 - 1 + (i + 1) * (n3 + 2)];
                    \u2603 = nArray2[\u2603 + 1 + (i + 1 + 1) * (n3 + 2)];
                    if (\u2603 == BiomeGenBase.desert.biomeID || \u2603 == BiomeGenBase.desert.biomeID || \u2603 == BiomeGenBase.desert.biomeID || \u2603 == BiomeGenBase.desert.biomeID || \u2603 == BiomeGenBase.coldTaiga.biomeID || \u2603 == BiomeGenBase.coldTaiga.biomeID || \u2603 == BiomeGenBase.coldTaiga.biomeID || \u2603 == BiomeGenBase.coldTaiga.biomeID || \u2603 == BiomeGenBase.icePlains.biomeID || \u2603 == BiomeGenBase.icePlains.biomeID || \u2603 == BiomeGenBase.icePlains.biomeID || \u2603 == BiomeGenBase.icePlains.biomeID) {
                        nArray[\u2603 + i * n3] = BiomeGenBase.plains.biomeID;
                        continue;
                    }
                    if (\u2603 == BiomeGenBase.jungle.biomeID || \u2603 == BiomeGenBase.jungle.biomeID || \u2603 == BiomeGenBase.jungle.biomeID || \u2603 == BiomeGenBase.jungle.biomeID) {
                        nArray[\u2603 + i * n3] = BiomeGenBase.jungleEdge.biomeID;
                        continue;
                    }
                    nArray[\u2603 + i * n3] = \u2603;
                    continue;
                }
                nArray[\u2603 + i * n3] = \u2603;
            }
        }
        return nArray;
    }

    private boolean replaceBiomeEdgeIfNecessary(int[] nArray, int[] nArray2, int n, int n2, int n3, int n4, int n5, int n6) {
        if (GenLayerBiomeEdge.biomesEqualOrMesaPlateau(n4, n5)) {
            \u2603 = nArray[n + 1 + (n2 + 1 - 1) * (n3 + 2)];
            \u2603 = nArray[n + 1 + 1 + (n2 + 1) * (n3 + 2)];
            \u2603 = nArray[n + 1 - 1 + (n2 + 1) * (n3 + 2)];
            \u2603 = nArray[n + 1 + (n2 + 1 + 1) * (n3 + 2)];
            nArray2[n + n2 * n3] = !this.canBiomesBeNeighbors(\u2603, n5) || !this.canBiomesBeNeighbors(\u2603, n5) || !this.canBiomesBeNeighbors(\u2603, n5) || !this.canBiomesBeNeighbors(\u2603, n5) ? n6 : n4;
            return true;
        }
        return false;
    }

    private boolean replaceBiomeEdge(int[] nArray, int[] nArray2, int n, int n2, int n3, int n4, int n5, int n6) {
        if (n4 == n5) {
            \u2603 = nArray[n + 1 + (n2 + 1 - 1) * (n3 + 2)];
            \u2603 = nArray[n + 1 + 1 + (n2 + 1) * (n3 + 2)];
            \u2603 = nArray[n + 1 - 1 + (n2 + 1) * (n3 + 2)];
            \u2603 = nArray[n + 1 + (n2 + 1 + 1) * (n3 + 2)];
            nArray2[n + n2 * n3] = !GenLayerBiomeEdge.biomesEqualOrMesaPlateau(\u2603, n5) || !GenLayerBiomeEdge.biomesEqualOrMesaPlateau(\u2603, n5) || !GenLayerBiomeEdge.biomesEqualOrMesaPlateau(\u2603, n5) || !GenLayerBiomeEdge.biomesEqualOrMesaPlateau(\u2603, n5) ? n6 : n4;
            return true;
        }
        return false;
    }

    private boolean canBiomesBeNeighbors(int n, int n2) {
        if (GenLayerBiomeEdge.biomesEqualOrMesaPlateau(n, n2)) {
            return true;
        }
        BiomeGenBase biomeGenBase = BiomeGenBase.getBiome(n);
        \u2603 = BiomeGenBase.getBiome(n2);
        if (biomeGenBase != null && \u2603 != null) {
            BiomeGenBase.TempCategory tempCategory = biomeGenBase.getTempCategory();
            return tempCategory == (\u2603 = \u2603.getTempCategory()) || tempCategory == BiomeGenBase.TempCategory.MEDIUM || \u2603 == BiomeGenBase.TempCategory.MEDIUM;
        }
        return false;
    }
}

