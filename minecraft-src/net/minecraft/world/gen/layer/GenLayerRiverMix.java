/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.gen.layer;

import net.minecraft.world.biome.BiomeGenBase;
import net.minecraft.world.gen.layer.GenLayer;
import net.minecraft.world.gen.layer.IntCache;

public class GenLayerRiverMix
extends GenLayer {
    private GenLayer biomePatternGeneratorChain;
    private GenLayer riverPatternGeneratorChain;

    public GenLayerRiverMix(long l, GenLayer genLayer, GenLayer genLayer2) {
        super(l);
        this.biomePatternGeneratorChain = genLayer;
        this.riverPatternGeneratorChain = genLayer2;
    }

    @Override
    public void initWorldGenSeed(long l) {
        this.biomePatternGeneratorChain.initWorldGenSeed(l);
        this.riverPatternGeneratorChain.initWorldGenSeed(l);
        super.initWorldGenSeed(l);
    }

    @Override
    public int[] getInts(int n, int n2, int n3, int n4) {
        int[] nArray;
        int[] nArray2 = this.biomePatternGeneratorChain.getInts(n, n2, n3, n4);
        \u2603 = this.riverPatternGeneratorChain.getInts(n, n2, n3, n4);
        nArray = IntCache.getIntCache(n3 * n4);
        for (int i = 0; i < n3 * n4; ++i) {
            if (nArray2[i] == BiomeGenBase.ocean.biomeID || nArray2[i] == BiomeGenBase.deepOcean.biomeID) {
                nArray[i] = nArray2[i];
                continue;
            }
            if (\u2603[i] == BiomeGenBase.river.biomeID) {
                if (nArray2[i] == BiomeGenBase.icePlains.biomeID) {
                    nArray[i] = BiomeGenBase.frozenRiver.biomeID;
                    continue;
                }
                if (nArray2[i] == BiomeGenBase.mushroomIsland.biomeID || nArray2[i] == BiomeGenBase.mushroomIslandShore.biomeID) {
                    nArray[i] = BiomeGenBase.mushroomIslandShore.biomeID;
                    continue;
                }
                nArray[i] = \u2603[i] & 0xFF;
                continue;
            }
            nArray[i] = nArray2[i];
        }
        return nArray;
    }
}

