/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.gen.layer;

import java.util.concurrent.Callable;
import net.minecraft.crash.CrashReport;
import net.minecraft.crash.CrashReportCategory;
import net.minecraft.util.ReportedException;
import net.minecraft.world.WorldType;
import net.minecraft.world.biome.BiomeGenBase;
import net.minecraft.world.gen.ChunkProviderSettings;
import net.minecraft.world.gen.layer.GenLayerAddIsland;
import net.minecraft.world.gen.layer.GenLayerAddMushroomIsland;
import net.minecraft.world.gen.layer.GenLayerAddSnow;
import net.minecraft.world.gen.layer.GenLayerBiome;
import net.minecraft.world.gen.layer.GenLayerBiomeEdge;
import net.minecraft.world.gen.layer.GenLayerDeepOcean;
import net.minecraft.world.gen.layer.GenLayerEdge;
import net.minecraft.world.gen.layer.GenLayerFuzzyZoom;
import net.minecraft.world.gen.layer.GenLayerHills;
import net.minecraft.world.gen.layer.GenLayerIsland;
import net.minecraft.world.gen.layer.GenLayerRareBiome;
import net.minecraft.world.gen.layer.GenLayerRemoveTooMuchOcean;
import net.minecraft.world.gen.layer.GenLayerRiver;
import net.minecraft.world.gen.layer.GenLayerRiverInit;
import net.minecraft.world.gen.layer.GenLayerRiverMix;
import net.minecraft.world.gen.layer.GenLayerShore;
import net.minecraft.world.gen.layer.GenLayerSmooth;
import net.minecraft.world.gen.layer.GenLayerVoronoiZoom;
import net.minecraft.world.gen.layer.GenLayerZoom;

public abstract class GenLayer {
    private long worldGenSeed;
    protected GenLayer parent;
    private long chunkSeed;
    protected long baseSeed;

    public static GenLayer[] initializeAllBiomeGenerators(long l, WorldType worldType2, String string) {
        GenLayer genLayer;
        WorldType worldType2;
        int n;
        GenLayer genLayer2 = new GenLayerIsland(1L);
        genLayer2 = new GenLayerFuzzyZoom(2000L, genLayer2);
        genLayer2 = new GenLayerAddIsland(1L, genLayer2);
        genLayer2 = new GenLayerZoom(2001L, genLayer2);
        genLayer2 = new GenLayerAddIsland(2L, genLayer2);
        genLayer2 = new GenLayerAddIsland(50L, genLayer2);
        genLayer2 = new GenLayerAddIsland(70L, genLayer2);
        genLayer2 = new GenLayerRemoveTooMuchOcean(2L, genLayer2);
        genLayer2 = new GenLayerAddSnow(2L, genLayer2);
        genLayer2 = new GenLayerAddIsland(3L, genLayer2);
        genLayer2 = new GenLayerEdge(2L, genLayer2, GenLayerEdge.Mode.COOL_WARM);
        genLayer2 = new GenLayerEdge(2L, genLayer2, GenLayerEdge.Mode.HEAT_ICE);
        genLayer2 = new GenLayerEdge(3L, genLayer2, GenLayerEdge.Mode.SPECIAL);
        genLayer2 = new GenLayerZoom(2002L, genLayer2);
        genLayer2 = new GenLayerZoom(2003L, genLayer2);
        genLayer2 = new GenLayerAddIsland(4L, genLayer2);
        genLayer2 = new GenLayerAddMushroomIsland(5L, genLayer2);
        genLayer2 = new GenLayerDeepOcean(4L, genLayer2);
        genLayer2 = GenLayerZoom.magnify(1000L, genLayer2, 0);
        ChunkProviderSettings \u26032 = null;
        int \u26033 = n = 4;
        if (worldType2 == WorldType.CUSTOMIZED && string.length() > 0) {
            \u26032 = ChunkProviderSettings.Factory.jsonToFactory(string).func_177864_b();
            n = \u26032.biomeSize;
            \u26033 = \u26032.riverSize;
        }
        if (worldType2 == WorldType.LARGE_BIOMES) {
            n = 6;
        }
        \u2603 = genLayer2;
        \u2603 = GenLayerZoom.magnify(1000L, \u2603, 0);
        \u2603 = new GenLayerRiverInit(100L, \u2603);
        genLayer = genLayer2;
        genLayer = new GenLayerBiome(200L, genLayer, worldType2, string);
        genLayer = GenLayerZoom.magnify(1000L, genLayer, 2);
        genLayer = new GenLayerBiomeEdge(1000L, genLayer);
        \u2603 = \u2603;
        \u2603 = GenLayerZoom.magnify(1000L, \u2603, 2);
        genLayer = new GenLayerHills(1000L, genLayer, \u2603);
        \u2603 = GenLayerZoom.magnify(1000L, \u2603, 2);
        \u2603 = GenLayerZoom.magnify(1000L, \u2603, \u26033);
        \u2603 = new GenLayerRiver(1L, \u2603);
        \u2603 = new GenLayerSmooth(1000L, \u2603);
        genLayer = new GenLayerRareBiome(1001L, genLayer);
        for (int i = 0; i < n; ++i) {
            genLayer = new GenLayerZoom(1000 + i, genLayer);
            if (i == 0) {
                genLayer = new GenLayerAddIsland(3L, genLayer);
            }
            if (i != 1 && n != 1) continue;
            genLayer = new GenLayerShore(1000L, genLayer);
        }
        genLayer = new GenLayerSmooth(1000L, genLayer);
        genLayer = new GenLayerRiverMix(100L, genLayer, \u2603);
        \u2603 = genLayer;
        GenLayerVoronoiZoom \u26034 = new GenLayerVoronoiZoom(10L, genLayer);
        genLayer.initWorldGenSeed(l);
        \u26034.initWorldGenSeed(l);
        return new GenLayer[]{genLayer, \u26034, \u2603};
    }

    public GenLayer(long l) {
        this.baseSeed = l;
        this.baseSeed *= this.baseSeed * 6364136223846793005L + 1442695040888963407L;
        this.baseSeed += l;
        this.baseSeed *= this.baseSeed * 6364136223846793005L + 1442695040888963407L;
        this.baseSeed += l;
        this.baseSeed *= this.baseSeed * 6364136223846793005L + 1442695040888963407L;
        this.baseSeed += l;
    }

    public void initWorldGenSeed(long l) {
        this.worldGenSeed = l;
        if (this.parent != null) {
            this.parent.initWorldGenSeed(l);
        }
        this.worldGenSeed *= this.worldGenSeed * 6364136223846793005L + 1442695040888963407L;
        this.worldGenSeed += this.baseSeed;
        this.worldGenSeed *= this.worldGenSeed * 6364136223846793005L + 1442695040888963407L;
        this.worldGenSeed += this.baseSeed;
        this.worldGenSeed *= this.worldGenSeed * 6364136223846793005L + 1442695040888963407L;
        this.worldGenSeed += this.baseSeed;
    }

    public void initChunkSeed(long l, long l2) {
        this.chunkSeed = this.worldGenSeed;
        this.chunkSeed *= this.chunkSeed * 6364136223846793005L + 1442695040888963407L;
        this.chunkSeed += l;
        this.chunkSeed *= this.chunkSeed * 6364136223846793005L + 1442695040888963407L;
        this.chunkSeed += l2;
        this.chunkSeed *= this.chunkSeed * 6364136223846793005L + 1442695040888963407L;
        this.chunkSeed += l;
        this.chunkSeed *= this.chunkSeed * 6364136223846793005L + 1442695040888963407L;
        this.chunkSeed += l2;
    }

    protected int nextInt(int n) {
        \u2603 = (int)((this.chunkSeed >> 24) % (long)n);
        if (\u2603 < 0) {
            \u2603 += n;
        }
        this.chunkSeed *= this.chunkSeed * 6364136223846793005L + 1442695040888963407L;
        this.chunkSeed += this.worldGenSeed;
        return \u2603;
    }

    public abstract int[] getInts(int var1, int var2, int var3, int var4);

    protected static boolean biomesEqualOrMesaPlateau(int n, int n2) {
        if (n == n2) {
            return true;
        }
        if (n == BiomeGenBase.mesaPlateau_F.biomeID || n == BiomeGenBase.mesaPlateau.biomeID) {
            return n2 == BiomeGenBase.mesaPlateau_F.biomeID || n2 == BiomeGenBase.mesaPlateau.biomeID;
        }
        final BiomeGenBase biomeGenBase = BiomeGenBase.getBiome(n);
        \u2603 = BiomeGenBase.getBiome(n2);
        try {
            if (biomeGenBase != null && \u2603 != null) {
                return biomeGenBase.isEqualTo(\u2603);
            }
        }
        catch (Throwable \u26032) {
            CrashReport crashReport = CrashReport.makeCrashReport(\u26032, "Comparing biomes");
            CrashReportCategory \u26033 = crashReport.makeCategory("Biomes being compared");
            \u26033.addCrashSection("Biome A ID", n);
            \u26033.addCrashSection("Biome B ID", n2);
            \u26033.addCrashSectionCallable("Biome A", new Callable<String>(){

                @Override
                public String call() throws Exception {
                    return String.valueOf(biomeGenBase);
                }

                @Override
                public /* synthetic */ Object call() throws Exception {
                    return this.call();
                }
            });
            \u26033.addCrashSectionCallable("Biome B", new Callable<String>(){

                @Override
                public String call() throws Exception {
                    return String.valueOf(\u2603);
                }

                @Override
                public /* synthetic */ Object call() throws Exception {
                    return this.call();
                }
            });
            throw new ReportedException(crashReport);
        }
        return false;
    }

    protected static boolean isBiomeOceanic(int n) {
        return n == BiomeGenBase.ocean.biomeID || n == BiomeGenBase.deepOcean.biomeID || n == BiomeGenBase.frozenOcean.biomeID;
    }

    protected int selectRandom(int ... nArray) {
        return nArray[this.nextInt(nArray.length)];
    }

    protected int selectModeOrRandom(int n, int n2, int n3, int n4) {
        if (n2 == n3 && n3 == n4) {
            return n2;
        }
        if (n == n2 && n == n3) {
            return n;
        }
        if (n == n2 && n == n4) {
            return n;
        }
        if (n == n3 && n == n4) {
            return n;
        }
        if (n == n2 && n3 != n4) {
            return n;
        }
        if (n == n3 && n2 != n4) {
            return n;
        }
        if (n == n4 && n2 != n3) {
            return n;
        }
        if (n2 == n3 && n != n4) {
            return n2;
        }
        if (n2 == n4 && n != n3) {
            return n2;
        }
        if (n3 == n4 && n != n2) {
            return n3;
        }
        return this.selectRandom(n, n2, n3, n4);
    }
}

