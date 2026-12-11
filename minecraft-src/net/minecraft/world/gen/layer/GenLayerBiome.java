/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.gen.layer;

import net.minecraft.world.WorldType;
import net.minecraft.world.biome.BiomeGenBase;
import net.minecraft.world.gen.ChunkProviderSettings;
import net.minecraft.world.gen.layer.GenLayer;
import net.minecraft.world.gen.layer.IntCache;

public class GenLayerBiome
extends GenLayer {
    private BiomeGenBase[] field_151623_c = new BiomeGenBase[]{BiomeGenBase.desert, BiomeGenBase.desert, BiomeGenBase.desert, BiomeGenBase.savanna, BiomeGenBase.savanna, BiomeGenBase.plains};
    private BiomeGenBase[] field_151621_d = new BiomeGenBase[]{BiomeGenBase.forest, BiomeGenBase.roofedForest, BiomeGenBase.extremeHills, BiomeGenBase.plains, BiomeGenBase.birchForest, BiomeGenBase.swampland};
    private BiomeGenBase[] field_151622_e = new BiomeGenBase[]{BiomeGenBase.forest, BiomeGenBase.extremeHills, BiomeGenBase.taiga, BiomeGenBase.plains};
    private BiomeGenBase[] field_151620_f = new BiomeGenBase[]{BiomeGenBase.icePlains, BiomeGenBase.icePlains, BiomeGenBase.icePlains, BiomeGenBase.coldTaiga};
    private final ChunkProviderSettings field_175973_g;

    public GenLayerBiome(long l, GenLayer genLayer, WorldType worldType, String string) {
        super(l);
        this.parent = genLayer;
        if (worldType == WorldType.DEFAULT_1_1) {
            this.field_151623_c = new BiomeGenBase[]{BiomeGenBase.desert, BiomeGenBase.forest, BiomeGenBase.extremeHills, BiomeGenBase.swampland, BiomeGenBase.plains, BiomeGenBase.taiga};
            this.field_175973_g = null;
        } else {
            this.field_175973_g = worldType == WorldType.CUSTOMIZED ? ChunkProviderSettings.Factory.jsonToFactory(string).func_177864_b() : null;
        }
    }

    @Override
    public int[] getInts(int n, int n2, int n3, int n4) {
        int[] nArray;
        int[] nArray2 = this.parent.getInts(n, n2, n3, n4);
        nArray = IntCache.getIntCache(n3 * n4);
        for (int i = 0; i < n4; ++i) {
            for (\u2603 = 0; \u2603 < n3; ++\u2603) {
                this.initChunkSeed(\u2603 + n, i + n2);
                \u2603 = nArray2[\u2603 + i * n3];
                \u2603 = (\u2603 & 0xF00) >> 8;
                \u2603 &= 0xFFFFF0FF;
                if (this.field_175973_g != null && this.field_175973_g.fixedBiome >= 0) {
                    nArray[\u2603 + i * n3] = this.field_175973_g.fixedBiome;
                    continue;
                }
                if (GenLayerBiome.isBiomeOceanic(\u2603)) {
                    nArray[\u2603 + i * n3] = \u2603;
                    continue;
                }
                if (\u2603 == BiomeGenBase.mushroomIsland.biomeID) {
                    nArray[\u2603 + i * n3] = \u2603;
                    continue;
                }
                if (\u2603 == 1) {
                    if (\u2603 > 0) {
                        if (this.nextInt(3) == 0) {
                            nArray[\u2603 + i * n3] = BiomeGenBase.mesaPlateau.biomeID;
                            continue;
                        }
                        nArray[\u2603 + i * n3] = BiomeGenBase.mesaPlateau_F.biomeID;
                        continue;
                    }
                    nArray[\u2603 + i * n3] = this.field_151623_c[this.nextInt((int)this.field_151623_c.length)].biomeID;
                    continue;
                }
                if (\u2603 == 2) {
                    if (\u2603 > 0) {
                        nArray[\u2603 + i * n3] = BiomeGenBase.jungle.biomeID;
                        continue;
                    }
                    nArray[\u2603 + i * n3] = this.field_151621_d[this.nextInt((int)this.field_151621_d.length)].biomeID;
                    continue;
                }
                if (\u2603 == 3) {
                    if (\u2603 > 0) {
                        nArray[\u2603 + i * n3] = BiomeGenBase.megaTaiga.biomeID;
                        continue;
                    }
                    nArray[\u2603 + i * n3] = this.field_151622_e[this.nextInt((int)this.field_151622_e.length)].biomeID;
                    continue;
                }
                nArray[\u2603 + i * n3] = \u2603 == 4 ? this.field_151620_f[this.nextInt((int)this.field_151620_f.length)].biomeID : BiomeGenBase.mushroomIsland.biomeID;
            }
        }
        return nArray;
    }
}

