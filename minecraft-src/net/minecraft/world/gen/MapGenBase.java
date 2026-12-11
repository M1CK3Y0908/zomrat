/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.gen;

import java.util.Random;
import net.minecraft.world.World;
import net.minecraft.world.chunk.ChunkPrimer;
import net.minecraft.world.chunk.IChunkProvider;

public class MapGenBase {
    protected int range = 8;
    protected Random rand = new Random();
    protected World worldObj;

    public void generate(IChunkProvider iChunkProvider, World world, int n, int n2, ChunkPrimer chunkPrimer) {
        int n3 = this.range;
        this.worldObj = world;
        this.rand.setSeed(world.getSeed());
        long \u26032 = this.rand.nextLong();
        long \u26033 = this.rand.nextLong();
        for (\u2603 = n - n3; \u2603 <= n + n3; ++\u2603) {
            for (\u2603 = n2 - n3; \u2603 <= n2 + n3; ++\u2603) {
                long l = (long)\u2603 * \u26032;
                \u2603 = (long)\u2603 * \u26033;
                this.rand.setSeed(l ^ \u2603 ^ world.getSeed());
                this.recursiveGenerate(world, \u2603, \u2603, n, n2, chunkPrimer);
            }
        }
    }

    protected void recursiveGenerate(World world, int n, int n2, int n3, int n4, ChunkPrimer chunkPrimer) {
    }
}

