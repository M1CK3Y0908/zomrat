/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.google.common.collect.Maps
 */
package net.minecraft.world.chunk.storage;

import com.google.common.collect.Maps;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.File;
import java.io.IOException;
import java.util.Map;
import net.minecraft.world.chunk.storage.RegionFile;

public class RegionFileCache {
    private static final Map<File, RegionFile> regionsByFilename = Maps.newHashMap();

    public static synchronized RegionFile createOrLoadRegionFile(File file, int n, int n2) {
        File file2 = new File(file, "region");
        \u2603 = new File(file2, "r." + (n >> 5) + "." + (n2 >> 5) + ".mca");
        RegionFile \u26032 = regionsByFilename.get(\u2603);
        if (\u26032 != null) {
            return \u26032;
        }
        if (!file2.exists()) {
            file2.mkdirs();
        }
        if (regionsByFilename.size() >= 256) {
            RegionFileCache.clearRegionFileReferences();
        }
        RegionFile \u26033 = new RegionFile(\u2603);
        regionsByFilename.put(\u2603, \u26033);
        return \u26033;
    }

    public static synchronized void clearRegionFileReferences() {
        for (RegionFile regionFile : regionsByFilename.values()) {
            try {
                if (regionFile == null) continue;
                regionFile.close();
            }
            catch (IOException iOException) {
                iOException.printStackTrace();
            }
        }
        regionsByFilename.clear();
    }

    public static DataInputStream getChunkInputStream(File file, int n, int n2) {
        RegionFile regionFile = RegionFileCache.createOrLoadRegionFile(file, n, n2);
        return regionFile.getChunkDataInputStream(n & 0x1F, n2 & 0x1F);
    }

    public static DataOutputStream getChunkOutputStream(File file, int n, int n2) {
        RegionFile regionFile = RegionFileCache.createOrLoadRegionFile(file, n, n2);
        return regionFile.getChunkDataOutputStream(n & 0x1F, n2 & 0x1F);
    }
}

