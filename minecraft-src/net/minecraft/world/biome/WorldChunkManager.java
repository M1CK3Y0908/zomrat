/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.google.common.collect.Lists
 */
package net.minecraft.world.biome;

import com.google.common.collect.Lists;
import java.util.List;
import java.util.Random;
import net.minecraft.crash.CrashReport;
import net.minecraft.crash.CrashReportCategory;
import net.minecraft.util.BlockPos;
import net.minecraft.util.ReportedException;
import net.minecraft.world.World;
import net.minecraft.world.WorldType;
import net.minecraft.world.biome.BiomeCache;
import net.minecraft.world.biome.BiomeGenBase;
import net.minecraft.world.gen.layer.GenLayer;
import net.minecraft.world.gen.layer.IntCache;

public class WorldChunkManager {
    private GenLayer genBiomes;
    private GenLayer biomeIndexLayer;
    private BiomeCache biomeCache = new BiomeCache(this);
    private List<BiomeGenBase> biomesToSpawnIn = Lists.newArrayList();
    private String generatorOptions = "";

    protected WorldChunkManager() {
        this.biomesToSpawnIn.add(BiomeGenBase.forest);
        this.biomesToSpawnIn.add(BiomeGenBase.plains);
        this.biomesToSpawnIn.add(BiomeGenBase.taiga);
        this.biomesToSpawnIn.add(BiomeGenBase.taigaHills);
        this.biomesToSpawnIn.add(BiomeGenBase.forestHills);
        this.biomesToSpawnIn.add(BiomeGenBase.jungle);
        this.biomesToSpawnIn.add(BiomeGenBase.jungleHills);
    }

    public WorldChunkManager(long l, WorldType worldType, String string) {
        this();
        this.generatorOptions = string;
        GenLayer[] genLayerArray = GenLayer.initializeAllBiomeGenerators(l, worldType, string);
        this.genBiomes = genLayerArray[0];
        this.biomeIndexLayer = genLayerArray[1];
    }

    public WorldChunkManager(World world) {
        this(world.getSeed(), world.getWorldInfo().getTerrainType(), world.getWorldInfo().getGeneratorOptions());
    }

    public List<BiomeGenBase> getBiomesToSpawnIn() {
        return this.biomesToSpawnIn;
    }

    public BiomeGenBase getBiomeGenerator(BlockPos blockPos) {
        return this.getBiomeGenerator(blockPos, null);
    }

    public BiomeGenBase getBiomeGenerator(BlockPos blockPos, BiomeGenBase biomeGenBase) {
        return this.biomeCache.func_180284_a(blockPos.getX(), blockPos.getZ(), biomeGenBase);
    }

    public float[] getRainfall(float[] fArray2, int n5, int n2, int n3, int n4) {
        int n5;
        IntCache.resetIntCache();
        if (fArray2 == null || fArray2.length < n3 * n4) {
            float[] fArray2 = new float[n3 * n4];
        }
        int[] \u26032 = this.biomeIndexLayer.getInts(n5, n2, n3, n4);
        for (\u2603 = 0; \u2603 < n3 * n4; ++\u2603) {
            try {
                float f = (float)BiomeGenBase.getBiomeFromBiomeList(\u26032[\u2603], BiomeGenBase.field_180279_ad).getIntRainfall() / 65536.0f;
                if (f > 1.0f) {
                    f = 1.0f;
                }
                fArray2[\u2603] = f;
                continue;
            }
            catch (Throwable throwable) {
                CrashReport crashReport = CrashReport.makeCrashReport(throwable, "Invalid Biome id");
                CrashReportCategory \u26033 = crashReport.makeCategory("DownfallBlock");
                \u26033.addCrashSection("biome id", \u2603);
                \u26033.addCrashSection("downfalls[] size", fArray2.length);
                \u26033.addCrashSection("x", n5);
                \u26033.addCrashSection("z", n2);
                \u26033.addCrashSection("w", n3);
                \u26033.addCrashSection("h", n4);
                throw new ReportedException(crashReport);
            }
        }
        return fArray2;
    }

    public float getTemperatureAtHeight(float f, int n) {
        return f;
    }

    public BiomeGenBase[] getBiomesForGeneration(BiomeGenBase[] biomeGenBaseArray2, int n5, int n2, int n3, int n4) {
        int n5;
        IntCache.resetIntCache();
        if (biomeGenBaseArray2 == null || biomeGenBaseArray2.length < n3 * n4) {
            BiomeGenBase[] biomeGenBaseArray2 = new BiomeGenBase[n3 * n4];
        }
        int[] \u26032 = this.genBiomes.getInts(n5, n2, n3, n4);
        try {
            for (\u2603 = 0; \u2603 < n3 * n4; ++\u2603) {
                biomeGenBaseArray2[\u2603] = BiomeGenBase.getBiomeFromBiomeList(\u26032[\u2603], BiomeGenBase.field_180279_ad);
            }
        }
        catch (Throwable \u26033) {
            CrashReport crashReport = CrashReport.makeCrashReport(\u26033, "Invalid Biome id");
            CrashReportCategory \u26034 = crashReport.makeCategory("RawBiomeBlock");
            \u26034.addCrashSection("biomes[] size", biomeGenBaseArray2.length);
            \u26034.addCrashSection("x", n5);
            \u26034.addCrashSection("z", n2);
            \u26034.addCrashSection("w", n3);
            \u26034.addCrashSection("h", n4);
            throw new ReportedException(crashReport);
        }
        return biomeGenBaseArray2;
    }

    public BiomeGenBase[] loadBlockGeneratorData(BiomeGenBase[] biomeGenBaseArray, int n, int n2, int n3, int n4) {
        return this.getBiomeGenAt(biomeGenBaseArray, n, n2, n3, n4, true);
    }

    public BiomeGenBase[] getBiomeGenAt(BiomeGenBase[] biomeGenBaseArray2, int n5, int n2, int n3, int n4, boolean bl2) {
        int n5;
        boolean bl2;
        IntCache.resetIntCache();
        if (biomeGenBaseArray2 == null || biomeGenBaseArray2.length < n3 * n4) {
            BiomeGenBase[] biomeGenBaseArray2 = new BiomeGenBase[n3 * n4];
        }
        if (bl2 && n3 == 16 && n4 == 16 && (n5 & 0xF) == 0 && (n2 & 0xF) == 0) {
            BiomeGenBase[] biomeGenBaseArray3 = this.biomeCache.getCachedBiomes(n5, n2);
            System.arraycopy(biomeGenBaseArray3, 0, biomeGenBaseArray2, 0, n3 * n4);
            return biomeGenBaseArray2;
        }
        int[] \u26032 = this.biomeIndexLayer.getInts(n5, n2, n3, n4);
        for (\u2603 = 0; \u2603 < n3 * n4; ++\u2603) {
            biomeGenBaseArray2[\u2603] = BiomeGenBase.getBiomeFromBiomeList(\u26032[\u2603], BiomeGenBase.field_180279_ad);
        }
        return biomeGenBaseArray2;
    }

    public boolean areBiomesViable(int n, int n2, int n3, List<BiomeGenBase> list) {
        IntCache.resetIntCache();
        int n4 = n - n3 >> 2;
        \u2603 = n2 - n3 >> 2;
        \u2603 = n + n3 >> 2;
        \u2603 = n2 + n3 >> 2;
        \u2603 = \u2603 - n4 + 1;
        \u2603 = \u2603 - \u2603 + 1;
        int[] \u26032 = this.genBiomes.getInts(n4, \u2603, \u2603, \u2603);
        try {
            for (\u2603 = 0; \u2603 < \u2603 * \u2603; ++\u2603) {
                BiomeGenBase biomeGenBase = BiomeGenBase.getBiome(\u26032[\u2603]);
                if (list.contains(biomeGenBase)) continue;
                return false;
            }
        }
        catch (Throwable throwable) {
            CrashReport crashReport = CrashReport.makeCrashReport(throwable, "Invalid Biome id");
            CrashReportCategory \u26033 = crashReport.makeCategory("Layer");
            \u26033.addCrashSection("Layer", this.genBiomes.toString());
            \u26033.addCrashSection("x", n);
            \u26033.addCrashSection("z", n2);
            \u26033.addCrashSection("radius", n3);
            \u26033.addCrashSection("allowed", list);
            throw new ReportedException(crashReport);
        }
        return true;
    }

    public BlockPos findBiomePosition(int n, int n2, int n3, List<BiomeGenBase> list, Random random) {
        IntCache.resetIntCache();
        int n4 = n - n3 >> 2;
        \u2603 = n2 - n3 >> 2;
        \u2603 = n + n3 >> 2;
        \u2603 = n2 + n3 >> 2;
        \u2603 = \u2603 - n4 + 1;
        \u2603 = \u2603 - \u2603 + 1;
        int[] \u26032 = this.genBiomes.getInts(n4, \u2603, \u2603, \u2603);
        BlockPos \u26033 = null;
        \u2603 = 0;
        for (\u2603 = 0; \u2603 < \u2603 * \u2603; ++\u2603) {
            \u2603 = n4 + \u2603 % \u2603 << 2;
            \u2603 = \u2603 + \u2603 / \u2603 << 2;
            BiomeGenBase biomeGenBase = BiomeGenBase.getBiome(\u26032[\u2603]);
            if (!list.contains(biomeGenBase) || \u26033 != null && random.nextInt(\u2603 + 1) != 0) continue;
            \u26033 = new BlockPos(\u2603, 0, \u2603);
            ++\u2603;
        }
        return \u26033;
    }

    public void cleanupCache() {
        this.biomeCache.cleanupCache();
    }
}

