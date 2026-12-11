/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.google.common.collect.Lists
 *  org.apache.commons.lang3.StringUtils
 *  org.apache.logging.log4j.LogManager
 *  org.apache.logging.log4j.Logger
 */
package net.minecraft.world.chunk.storage;

import com.google.common.collect.Lists;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.File;
import java.io.FilenameFilter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import net.minecraft.client.AnvilConverterException;
import net.minecraft.nbt.CompressedStreamTools;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.IProgressUpdate;
import net.minecraft.world.WorldType;
import net.minecraft.world.biome.BiomeGenBase;
import net.minecraft.world.biome.WorldChunkManager;
import net.minecraft.world.biome.WorldChunkManagerHell;
import net.minecraft.world.chunk.storage.AnvilSaveHandler;
import net.minecraft.world.chunk.storage.ChunkLoader;
import net.minecraft.world.chunk.storage.RegionFile;
import net.minecraft.world.chunk.storage.RegionFileCache;
import net.minecraft.world.storage.ISaveHandler;
import net.minecraft.world.storage.SaveFormatComparator;
import net.minecraft.world.storage.SaveFormatOld;
import net.minecraft.world.storage.WorldInfo;
import org.apache.commons.lang3.StringUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class AnvilSaveConverter
extends SaveFormatOld {
    private static final Logger logger = LogManager.getLogger();

    public AnvilSaveConverter(File file) {
        super(file);
    }

    @Override
    public String getName() {
        return "Anvil";
    }

    @Override
    public List<SaveFormatComparator> getSaveList() throws AnvilConverterException {
        if (this.savesDirectory == null || !this.savesDirectory.exists() || !this.savesDirectory.isDirectory()) {
            throw new AnvilConverterException("Unable to read or access folder where game worlds are saved!");
        }
        ArrayList arrayList = Lists.newArrayList();
        for (File file : \u2603 = this.savesDirectory.listFiles()) {
            if (!file.isDirectory() || (\u2603 = this.getWorldInfo(\u2603 = file.getName())) == null || \u2603.getSaveVersion() != 19132 && \u2603.getSaveVersion() != 19133) continue;
            boolean bl = \u2603.getSaveVersion() != this.getSaveVersion();
            String \u26032 = \u2603.getWorldName();
            if (StringUtils.isEmpty((CharSequence)\u26032)) {
                \u26032 = \u2603;
            }
            long \u26033 = 0L;
            arrayList.add(new SaveFormatComparator(\u2603, \u26032, \u2603.getLastTimePlayed(), \u26033, \u2603.getGameType(), bl, \u2603.isHardcoreModeEnabled(), \u2603.areCommandsAllowed()));
        }
        return arrayList;
    }

    protected int getSaveVersion() {
        return 19133;
    }

    @Override
    public void flushCache() {
        RegionFileCache.clearRegionFileReferences();
    }

    @Override
    public ISaveHandler getSaveLoader(String string, boolean bl) {
        return new AnvilSaveHandler(this.savesDirectory, string, bl);
    }

    @Override
    public boolean isConvertible(String string) {
        WorldInfo worldInfo = this.getWorldInfo(string);
        return worldInfo != null && worldInfo.getSaveVersion() == 19132;
    }

    @Override
    public boolean isOldMapFormat(String string) {
        WorldInfo worldInfo = this.getWorldInfo(string);
        return worldInfo != null && worldInfo.getSaveVersion() != this.getSaveVersion();
    }

    @Override
    public boolean convertMapFormat(String string, IProgressUpdate iProgressUpdate) {
        iProgressUpdate.setLoadingProgress(0);
        ArrayList arrayList = Lists.newArrayList();
        \u2603 = Lists.newArrayList();
        \u2603 = Lists.newArrayList();
        File \u26032 = new File(this.savesDirectory, string);
        File \u26033 = new File(\u26032, "DIM-1");
        File \u26034 = new File(\u26032, "DIM1");
        logger.info("Scanning folders...");
        this.addRegionFilesToCollection(\u26032, arrayList);
        if (\u26033.exists()) {
            this.addRegionFilesToCollection(\u26033, \u2603);
        }
        if (\u26034.exists()) {
            this.addRegionFilesToCollection(\u26034, \u2603);
        }
        int \u26035 = arrayList.size() + \u2603.size() + \u2603.size();
        logger.info("Total conversion count is " + \u26035);
        WorldInfo \u26036 = this.getWorldInfo(string);
        WorldChunkManager \u26037 = null;
        \u26037 = \u26036.getTerrainType() == WorldType.FLAT ? new WorldChunkManagerHell(BiomeGenBase.plains, 0.5f) : new WorldChunkManager(\u26036.getSeed(), \u26036.getTerrainType(), \u26036.getGeneratorOptions());
        this.convertFile(new File(\u26032, "region"), arrayList, \u26037, 0, \u26035, iProgressUpdate);
        this.convertFile(new File(\u26033, "region"), \u2603, new WorldChunkManagerHell(BiomeGenBase.hell, 0.0f), arrayList.size(), \u26035, iProgressUpdate);
        this.convertFile(new File(\u26034, "region"), \u2603, new WorldChunkManagerHell(BiomeGenBase.sky, 0.0f), arrayList.size() + \u2603.size(), \u26035, iProgressUpdate);
        \u26036.setSaveVersion(19133);
        if (\u26036.getTerrainType() == WorldType.DEFAULT_1_1) {
            \u26036.setTerrainType(WorldType.DEFAULT);
        }
        this.createFile(string);
        ISaveHandler \u26038 = this.getSaveLoader(string, false);
        \u26038.saveWorldInfo(\u26036);
        return true;
    }

    private void createFile(String string) {
        File file = new File(this.savesDirectory, string);
        if (!file.exists()) {
            logger.warn("Unable to create level.dat_mcr backup");
            return;
        }
        \u2603 = new File(file, "level.dat");
        if (!\u2603.exists()) {
            logger.warn("Unable to create level.dat_mcr backup");
            return;
        }
        \u2603 = new File(file, "level.dat_mcr");
        if (!\u2603.renameTo(\u2603)) {
            logger.warn("Unable to create level.dat_mcr backup");
        }
    }

    private void convertFile(File file, Iterable<File> iterable, WorldChunkManager worldChunkManager, int n, int n2, IProgressUpdate iProgressUpdate) {
        for (File file2 : iterable) {
            this.convertChunks(file, file2, worldChunkManager, n, n2, iProgressUpdate);
            int n3 = (int)Math.round(100.0 * (double)(++n) / (double)n2);
            iProgressUpdate.setLoadingProgress(n3);
        }
    }

    private void convertChunks(File file, File file2, WorldChunkManager worldChunkManager, int n, int n2, IProgressUpdate iProgressUpdate) {
        try {
            String string = file2.getName();
            RegionFile \u26032 = new RegionFile(file2);
            RegionFile \u26033 = new RegionFile(new File(file, string.substring(0, string.length() - ".mcr".length()) + ".mca"));
            for (int i = 0; i < 32; ++i) {
                for (n3 = 0; n3 < 32; ++n3) {
                    if (!\u26032.isChunkSaved(i, n3) || \u26033.isChunkSaved(i, n3)) continue;
                    DataInputStream dataInputStream = \u26032.getChunkDataInputStream(i, n3);
                    if (dataInputStream == null) {
                        logger.warn("Failed to fetch input stream");
                        continue;
                    }
                    NBTTagCompound \u26034 = CompressedStreamTools.read(dataInputStream);
                    dataInputStream.close();
                    NBTTagCompound \u26035 = \u26034.getCompoundTag("Level");
                    ChunkLoader.AnvilConverterData \u26036 = ChunkLoader.load(\u26035);
                    NBTTagCompound \u26037 = new NBTTagCompound();
                    NBTTagCompound \u26038 = new NBTTagCompound();
                    \u26037.setTag("Level", \u26038);
                    ChunkLoader.convertToAnvilFormat(\u26036, \u26038, worldChunkManager);
                    DataOutputStream \u26039 = \u26033.getChunkDataOutputStream(i, n3);
                    CompressedStreamTools.write(\u26037, \u26039);
                    \u26039.close();
                }
                int n3 = (int)Math.round(100.0 * (double)(n * 1024) / (double)(n2 * 1024));
                \u2603 = (int)Math.round(100.0 * (double)((i + 1) * 32 + n * 1024) / (double)(n2 * 1024));
                if (\u2603 <= n3) continue;
                iProgressUpdate.setLoadingProgress(\u2603);
            }
            \u26032.close();
            \u26033.close();
        }
        catch (IOException iOException) {
            iOException.printStackTrace();
        }
    }

    private void addRegionFilesToCollection(File file, Collection<File> collection) {
        File file2 = new File(file, "region");
        File[] \u26032 = file2.listFiles(new FilenameFilter(){

            @Override
            public boolean accept(File file, String string) {
                return string.endsWith(".mcr");
            }
        });
        if (\u26032 != null) {
            Collections.addAll(collection, \u26032);
        }
    }
}

