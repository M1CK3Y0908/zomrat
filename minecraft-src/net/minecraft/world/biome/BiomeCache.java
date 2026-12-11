/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.google.common.collect.Lists
 */
package net.minecraft.world.biome;

import com.google.common.collect.Lists;
import java.util.List;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.LongHashMap;
import net.minecraft.world.biome.BiomeGenBase;
import net.minecraft.world.biome.WorldChunkManager;

public class BiomeCache {
    private final WorldChunkManager chunkManager;
    private long lastCleanupTime;
    private LongHashMap<Block> cacheMap = new LongHashMap();
    private List<Block> cache = Lists.newArrayList();

    public BiomeCache(WorldChunkManager worldChunkManager) {
        this.chunkManager = worldChunkManager;
    }

    public Block getBiomeCacheBlock(int n, int n2) {
        long l = (long)(n >>= 4) & 0xFFFFFFFFL | ((long)(n2 >>= 4) & 0xFFFFFFFFL) << 32;
        Block \u26032 = this.cacheMap.getValueByKey(l);
        if (\u26032 == null) {
            \u26032 = new Block(n, n2);
            this.cacheMap.add(l, \u26032);
            this.cache.add(\u26032);
        }
        \u26032.lastAccessTime = MinecraftServer.getCurrentTimeMillis();
        return \u26032;
    }

    public BiomeGenBase func_180284_a(int n, int n2, BiomeGenBase biomeGenBase) {
        \u2603 = this.getBiomeCacheBlock(n, n2).getBiomeGenAt(n, n2);
        if (\u2603 == null) {
            return biomeGenBase;
        }
        return \u2603;
    }

    public void cleanupCache() {
        long l = MinecraftServer.getCurrentTimeMillis();
        \u2603 = l - this.lastCleanupTime;
        if (\u2603 > 7500L || \u2603 < 0L) {
            this.lastCleanupTime = l;
            for (int i = 0; i < this.cache.size(); ++i) {
                Block block = this.cache.get(i);
                long \u26032 = l - block.lastAccessTime;
                if (\u26032 <= 30000L && \u26032 >= 0L) continue;
                this.cache.remove(i--);
                long \u26033 = (long)block.xPosition & 0xFFFFFFFFL | ((long)block.zPosition & 0xFFFFFFFFL) << 32;
                this.cacheMap.remove(\u26033);
            }
        }
    }

    public BiomeGenBase[] getCachedBiomes(int n, int n2) {
        return this.getBiomeCacheBlock((int)n, (int)n2).biomes;
    }

    public class Block {
        public float[] rainfallValues = new float[256];
        public BiomeGenBase[] biomes = new BiomeGenBase[256];
        public int xPosition;
        public int zPosition;
        public long lastAccessTime;

        public Block(int n, int n2) {
            this.xPosition = n;
            this.zPosition = n2;
            BiomeCache.this.chunkManager.getRainfall(this.rainfallValues, n << 4, n2 << 4, 16, 16);
            BiomeCache.this.chunkManager.getBiomeGenAt(this.biomes, n << 4, n2 << 4, 16, 16, false);
        }

        public BiomeGenBase getBiomeGenAt(int n, int n2) {
            return this.biomes[n & 0xF | (n2 & 0xF) << 4];
        }
    }
}

