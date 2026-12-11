/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.chunk.storage;

import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.util.BlockPos;
import net.minecraft.world.biome.BiomeGenBase;
import net.minecraft.world.biome.WorldChunkManager;
import net.minecraft.world.chunk.NibbleArray;
import net.minecraft.world.chunk.storage.NibbleArrayReader;

public class ChunkLoader {
    public static AnvilConverterData load(NBTTagCompound nBTTagCompound) {
        int n = nBTTagCompound.getInteger("xPos");
        \u2603 = nBTTagCompound.getInteger("zPos");
        AnvilConverterData \u26032 = new AnvilConverterData(n, \u2603);
        \u26032.blocks = nBTTagCompound.getByteArray("Blocks");
        \u26032.data = new NibbleArrayReader(nBTTagCompound.getByteArray("Data"), 7);
        \u26032.skyLight = new NibbleArrayReader(nBTTagCompound.getByteArray("SkyLight"), 7);
        \u26032.blockLight = new NibbleArrayReader(nBTTagCompound.getByteArray("BlockLight"), 7);
        \u26032.heightmap = nBTTagCompound.getByteArray("HeightMap");
        \u26032.terrainPopulated = nBTTagCompound.getBoolean("TerrainPopulated");
        \u26032.entities = nBTTagCompound.getTagList("Entities", 10);
        \u26032.tileEntities = nBTTagCompound.getTagList("TileEntities", 10);
        \u26032.tileTicks = nBTTagCompound.getTagList("TileTicks", 10);
        try {
            \u26032.lastUpdated = nBTTagCompound.getLong("LastUpdate");
        }
        catch (ClassCastException \u26033) {
            \u26032.lastUpdated = nBTTagCompound.getInteger("LastUpdate");
        }
        return \u26032;
    }

    public static void convertToAnvilFormat(AnvilConverterData anvilConverterData, NBTTagCompound nBTTagCompound2, WorldChunkManager worldChunkManager) {
        int n;
        NBTTagCompound nBTTagCompound2;
        nBTTagCompound2.setInteger("xPos", anvilConverterData.x);
        nBTTagCompound2.setInteger("zPos", anvilConverterData.z);
        nBTTagCompound2.setLong("LastUpdate", anvilConverterData.lastUpdated);
        int[] nArray = new int[anvilConverterData.heightmap.length];
        for (int i = 0; i < anvilConverterData.heightmap.length; ++i) {
            nArray[i] = anvilConverterData.heightmap[i];
        }
        nBTTagCompound2.setIntArray("HeightMap", nArray);
        nBTTagCompound2.setBoolean("TerrainPopulated", anvilConverterData.terrainPopulated);
        NBTTagList \u26032 = new NBTTagList();
        for (int i = 0; i < 8; ++i) {
            boolean bl = true;
            for (n = 0; n < 16 && bl; ++n) {
                block3: for (\u2603 = 0; \u2603 < 16 && bl; ++\u2603) {
                    for (\u2603 = 0; \u2603 < 16; ++\u2603) {
                        \u2603 = n << 11 | \u2603 << 7 | \u2603 + (i << 4);
                        j = anvilConverterData.blocks[\u2603];
                        if (j == 0) continue;
                        bl = false;
                        continue block3;
                    }
                }
            }
            if (bl) continue;
            byte[] \u26033 = new byte[4096];
            NibbleArray \u26034 = new NibbleArray();
            NibbleArray \u26035 = new NibbleArray();
            NibbleArray \u26036 = new NibbleArray();
            for (int j = 0; j < 16; ++j) {
                for (\u2603 = 0; \u2603 < 16; ++\u2603) {
                    for (\u2603 = 0; \u2603 < 16; ++\u2603) {
                        \u2603 = j << 11 | \u2603 << 7 | \u2603 + (i << 4);
                        byte by = anvilConverterData.blocks[\u2603];
                        \u26033[\u2603 << 8 | \u2603 << 4 | j] = (byte)(by & 0xFF);
                        \u26034.set(j, \u2603, \u2603, anvilConverterData.data.get(j, \u2603 + (i << 4), \u2603));
                        \u26035.set(j, \u2603, \u2603, anvilConverterData.skyLight.get(j, \u2603 + (i << 4), \u2603));
                        \u26036.set(j, \u2603, \u2603, anvilConverterData.blockLight.get(j, \u2603 + (i << 4), \u2603));
                    }
                }
            }
            NBTTagCompound nBTTagCompound3 = new NBTTagCompound();
            nBTTagCompound3.setByte("Y", (byte)(i & 0xFF));
            nBTTagCompound3.setByteArray("Blocks", \u26033);
            nBTTagCompound3.setByteArray("Data", \u26034.getData());
            nBTTagCompound3.setByteArray("SkyLight", \u26035.getData());
            nBTTagCompound3.setByteArray("BlockLight", \u26036.getData());
            \u26032.appendTag(nBTTagCompound3);
        }
        nBTTagCompound2.setTag("Sections", \u26032);
        byte[] \u26037 = new byte[256];
        BlockPos.MutableBlockPos \u26038 = new BlockPos.MutableBlockPos();
        for (n = 0; n < 16; ++n) {
            for (\u2603 = 0; \u2603 < 16; ++\u2603) {
                \u26038.set(anvilConverterData.x << 4 | n, 0, anvilConverterData.z << 4 | \u2603);
                \u26037[\u2603 << 4 | n] = (byte)(worldChunkManager.getBiomeGenerator((BlockPos)\u26038, (BiomeGenBase)BiomeGenBase.field_180279_ad).biomeID & 0xFF);
            }
        }
        nBTTagCompound2.setByteArray("Biomes", \u26037);
        nBTTagCompound2.setTag("Entities", anvilConverterData.entities);
        nBTTagCompound2.setTag("TileEntities", anvilConverterData.tileEntities);
        if (anvilConverterData.tileTicks != null) {
            nBTTagCompound2.setTag("TileTicks", anvilConverterData.tileTicks);
        }
    }

    public static class AnvilConverterData {
        public long lastUpdated;
        public boolean terrainPopulated;
        public byte[] heightmap;
        public NibbleArrayReader blockLight;
        public NibbleArrayReader skyLight;
        public NibbleArrayReader data;
        public byte[] blocks;
        public NBTTagList entities;
        public NBTTagList tileEntities;
        public NBTTagList tileTicks;
        public final int x;
        public final int z;

        public AnvilConverterData(int n, int n2) {
            this.x = n;
            this.z = n2;
        }
    }
}

