/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.apache.logging.log4j.LogManager
 *  org.apache.logging.log4j.Logger
 */
package net.minecraft.world.gen.layer;

import net.minecraft.world.biome.BiomeGenBase;
import net.minecraft.world.gen.layer.GenLayer;
import net.minecraft.world.gen.layer.IntCache;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class GenLayerHills
extends GenLayer {
    private static final Logger logger = LogManager.getLogger();
    private GenLayer field_151628_d;

    public GenLayerHills(long l, GenLayer genLayer, GenLayer genLayer2) {
        super(l);
        this.parent = genLayer;
        this.field_151628_d = genLayer2;
    }

    @Override
    public int[] getInts(int n, int n2, int n3, int n4) {
        int[] nArray;
        int[] nArray2 = this.parent.getInts(n - 1, n2 - 1, n3 + 2, n4 + 2);
        \u2603 = this.field_151628_d.getInts(n - 1, n2 - 1, n3 + 2, n4 + 2);
        nArray = IntCache.getIntCache(n3 * n4);
        for (int i = 0; i < n4; ++i) {
            for (\u2603 = 0; \u2603 < n3; ++\u2603) {
                this.initChunkSeed(\u2603 + n, i + n2);
                \u2603 = nArray2[\u2603 + 1 + (i + 1) * (n3 + 2)];
                \u2603 = \u2603[\u2603 + 1 + (i + 1) * (n3 + 2)];
                boolean bl = \u2603 = (\u2603 - 2) % 29 == 0;
                if (\u2603 > 255) {
                    logger.debug("old! " + \u2603);
                }
                if (\u2603 != 0 && \u2603 >= 2 && (\u2603 - 2) % 29 == 1 && \u2603 < 128) {
                    if (BiomeGenBase.getBiome(\u2603 + 128) != null) {
                        nArray[\u2603 + i * n3] = \u2603 + 128;
                        continue;
                    }
                    nArray[\u2603 + i * n3] = \u2603;
                    continue;
                }
                if (this.nextInt(3) == 0 || \u2603) {
                    \u2603 = \u2603;
                    if (\u2603 == BiomeGenBase.desert.biomeID) {
                        \u2603 = BiomeGenBase.desertHills.biomeID;
                    } else if (\u2603 == BiomeGenBase.forest.biomeID) {
                        \u2603 = BiomeGenBase.forestHills.biomeID;
                    } else if (\u2603 == BiomeGenBase.birchForest.biomeID) {
                        \u2603 = BiomeGenBase.birchForestHills.biomeID;
                    } else if (\u2603 == BiomeGenBase.roofedForest.biomeID) {
                        \u2603 = BiomeGenBase.plains.biomeID;
                    } else if (\u2603 == BiomeGenBase.taiga.biomeID) {
                        \u2603 = BiomeGenBase.taigaHills.biomeID;
                    } else if (\u2603 == BiomeGenBase.megaTaiga.biomeID) {
                        \u2603 = BiomeGenBase.megaTaigaHills.biomeID;
                    } else if (\u2603 == BiomeGenBase.coldTaiga.biomeID) {
                        \u2603 = BiomeGenBase.coldTaigaHills.biomeID;
                    } else if (\u2603 == BiomeGenBase.plains.biomeID) {
                        \u2603 = this.nextInt(3) == 0 ? BiomeGenBase.forestHills.biomeID : BiomeGenBase.forest.biomeID;
                    } else if (\u2603 == BiomeGenBase.icePlains.biomeID) {
                        \u2603 = BiomeGenBase.iceMountains.biomeID;
                    } else if (\u2603 == BiomeGenBase.jungle.biomeID) {
                        \u2603 = BiomeGenBase.jungleHills.biomeID;
                    } else if (\u2603 == BiomeGenBase.ocean.biomeID) {
                        \u2603 = BiomeGenBase.deepOcean.biomeID;
                    } else if (\u2603 == BiomeGenBase.extremeHills.biomeID) {
                        \u2603 = BiomeGenBase.extremeHillsPlus.biomeID;
                    } else if (\u2603 == BiomeGenBase.savanna.biomeID) {
                        \u2603 = BiomeGenBase.savannaPlateau.biomeID;
                    } else if (GenLayerHills.biomesEqualOrMesaPlateau(\u2603, BiomeGenBase.mesaPlateau_F.biomeID)) {
                        \u2603 = BiomeGenBase.mesa.biomeID;
                    } else if (\u2603 == BiomeGenBase.deepOcean.biomeID && this.nextInt(3) == 0) {
                        \u2603 = this.nextInt(2);
                        \u2603 = \u2603 == 0 ? BiomeGenBase.plains.biomeID : BiomeGenBase.forest.biomeID;
                    }
                    if (\u2603 && \u2603 != \u2603) {
                        \u2603 = BiomeGenBase.getBiome(\u2603 + 128) != null ? (\u2603 += 128) : \u2603;
                    }
                    if (\u2603 == \u2603) {
                        nArray[\u2603 + i * n3] = \u2603;
                        continue;
                    }
                    \u2603 = nArray2[\u2603 + 1 + (i + 1 - 1) * (n3 + 2)];
                    \u2603 = nArray2[\u2603 + 1 + 1 + (i + 1) * (n3 + 2)];
                    \u2603 = nArray2[\u2603 + 1 - 1 + (i + 1) * (n3 + 2)];
                    \u2603 = nArray2[\u2603 + 1 + (i + 1 + 1) * (n3 + 2)];
                    \u2603 = 0;
                    if (GenLayerHills.biomesEqualOrMesaPlateau(\u2603, \u2603)) {
                        ++\u2603;
                    }
                    if (GenLayerHills.biomesEqualOrMesaPlateau(\u2603, \u2603)) {
                        ++\u2603;
                    }
                    if (GenLayerHills.biomesEqualOrMesaPlateau(\u2603, \u2603)) {
                        ++\u2603;
                    }
                    if (GenLayerHills.biomesEqualOrMesaPlateau(\u2603, \u2603)) {
                        ++\u2603;
                    }
                    if (\u2603 >= 3) {
                        nArray[\u2603 + i * n3] = \u2603;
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
}

