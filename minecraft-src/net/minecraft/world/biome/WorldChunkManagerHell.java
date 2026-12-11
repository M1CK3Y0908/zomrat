/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.biome;

import java.util.Arrays;
import java.util.List;
import java.util.Random;
import net.minecraft.util.BlockPos;
import net.minecraft.world.biome.BiomeGenBase;
import net.minecraft.world.biome.WorldChunkManager;

public class WorldChunkManagerHell
extends WorldChunkManager {
    private BiomeGenBase biomeGenerator;
    private float rainfall;

    public WorldChunkManagerHell(BiomeGenBase biomeGenBase, float f) {
        this.biomeGenerator = biomeGenBase;
        this.rainfall = f;
    }

    @Override
    public BiomeGenBase getBiomeGenerator(BlockPos blockPos) {
        return this.biomeGenerator;
    }

    @Override
    public BiomeGenBase[] getBiomesForGeneration(BiomeGenBase[] biomeGenBaseArray2, int n, int n2, int n3, int n4) {
        BiomeGenBase[] biomeGenBaseArray2;
        if (biomeGenBaseArray2 == null || biomeGenBaseArray2.length < n3 * n4) {
            biomeGenBaseArray2 = new BiomeGenBase[n3 * n4];
        }
        Arrays.fill(biomeGenBaseArray2, 0, n3 * n4, this.biomeGenerator);
        return biomeGenBaseArray2;
    }

    @Override
    public float[] getRainfall(float[] fArray2, int n, int n2, int n3, int n4) {
        float[] fArray2;
        if (fArray2 == null || fArray2.length < n3 * n4) {
            fArray2 = new float[n3 * n4];
        }
        Arrays.fill(fArray2, 0, n3 * n4, this.rainfall);
        return fArray2;
    }

    @Override
    public BiomeGenBase[] loadBlockGeneratorData(BiomeGenBase[] biomeGenBaseArray2, int n, int n2, int n3, int n4) {
        BiomeGenBase[] biomeGenBaseArray2;
        if (biomeGenBaseArray2 == null || biomeGenBaseArray2.length < n3 * n4) {
            biomeGenBaseArray2 = new BiomeGenBase[n3 * n4];
        }
        Arrays.fill(biomeGenBaseArray2, 0, n3 * n4, this.biomeGenerator);
        return biomeGenBaseArray2;
    }

    @Override
    public BiomeGenBase[] getBiomeGenAt(BiomeGenBase[] biomeGenBaseArray, int n, int n2, int n3, int n4, boolean bl) {
        return this.loadBlockGeneratorData(biomeGenBaseArray, n, n2, n3, n4);
    }

    @Override
    public BlockPos findBiomePosition(int n, int n2, int n3, List<BiomeGenBase> list, Random random) {
        if (list.contains(this.biomeGenerator)) {
            return new BlockPos(n - n3 + random.nextInt(n3 * 2 + 1), 0, n2 - n3 + random.nextInt(n3 * 2 + 1));
        }
        return null;
    }

    @Override
    public boolean areBiomesViable(int n, int n2, int n3, List<BiomeGenBase> list) {
        return list.contains(this.biomeGenerator);
    }
}

