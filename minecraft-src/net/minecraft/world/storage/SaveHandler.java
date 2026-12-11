/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.apache.logging.log4j.LogManager
 *  org.apache.logging.log4j.Logger
 */
package net.minecraft.world.storage;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.nbt.CompressedStreamTools;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.MinecraftException;
import net.minecraft.world.WorldProvider;
import net.minecraft.world.chunk.storage.IChunkLoader;
import net.minecraft.world.storage.IPlayerFileData;
import net.minecraft.world.storage.ISaveHandler;
import net.minecraft.world.storage.WorldInfo;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class SaveHandler
implements ISaveHandler,
IPlayerFileData {
    private static final Logger logger = LogManager.getLogger();
    private final File worldDirectory;
    private final File playersDirectory;
    private final File mapDataDir;
    private final long initializationTime = MinecraftServer.getCurrentTimeMillis();
    private final String saveDirectoryName;

    public SaveHandler(File file, String string, boolean bl) {
        this.worldDirectory = new File(file, string);
        this.worldDirectory.mkdirs();
        this.playersDirectory = new File(this.worldDirectory, "playerdata");
        this.mapDataDir = new File(this.worldDirectory, "data");
        this.mapDataDir.mkdirs();
        this.saveDirectoryName = string;
        if (bl) {
            this.playersDirectory.mkdirs();
        }
        this.setSessionLock();
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private void setSessionLock() {
        try {
            File file = new File(this.worldDirectory, "session.lock");
            DataOutputStream \u26032 = new DataOutputStream(new FileOutputStream(file));
            try {
                \u26032.writeLong(this.initializationTime);
            }
            finally {
                \u26032.close();
            }
        }
        catch (IOException iOException) {
            iOException.printStackTrace();
            throw new RuntimeException("Failed to check session lock, aborting");
        }
    }

    @Override
    public File getWorldDirectory() {
        return this.worldDirectory;
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    @Override
    public void checkSessionLock() throws MinecraftException {
        try {
            File file = new File(this.worldDirectory, "session.lock");
            DataInputStream \u26032 = new DataInputStream(new FileInputStream(file));
            try {
                if (\u26032.readLong() != this.initializationTime) {
                    throw new MinecraftException("The save is being accessed from another location, aborting");
                }
            }
            finally {
                \u26032.close();
            }
        }
        catch (IOException iOException) {
            throw new MinecraftException("Failed to check session lock, aborting");
        }
    }

    @Override
    public IChunkLoader getChunkLoader(WorldProvider worldProvider) {
        throw new RuntimeException("Old Chunk Storage is no longer supported.");
    }

    @Override
    public WorldInfo loadWorldInfo() {
        File file = new File(this.worldDirectory, "level.dat");
        if (file.exists()) {
            try {
                NBTTagCompound nBTTagCompound = CompressedStreamTools.readCompressed(new FileInputStream(file));
                \u2603 = nBTTagCompound.getCompoundTag("Data");
                return new WorldInfo(\u2603);
            }
            catch (Exception exception) {
                exception.printStackTrace();
            }
        }
        if ((file = new File(this.worldDirectory, "level.dat_old")).exists()) {
            try {
                NBTTagCompound nBTTagCompound = CompressedStreamTools.readCompressed(new FileInputStream(file));
                \u2603 = nBTTagCompound.getCompoundTag("Data");
                return new WorldInfo(\u2603);
            }
            catch (Exception exception) {
                exception.printStackTrace();
            }
        }
        return null;
    }

    @Override
    public void saveWorldInfoWithPlayer(WorldInfo worldInfo, NBTTagCompound nBTTagCompound) {
        \u2603 = worldInfo.cloneNBTCompound(nBTTagCompound);
        \u2603 = new NBTTagCompound();
        \u2603.setTag("Data", \u2603);
        try {
            File file = new File(this.worldDirectory, "level.dat_new");
            \u2603 = new File(this.worldDirectory, "level.dat_old");
            \u2603 = new File(this.worldDirectory, "level.dat");
            CompressedStreamTools.writeCompressed(\u2603, new FileOutputStream(file));
            if (\u2603.exists()) {
                \u2603.delete();
            }
            \u2603.renameTo(\u2603);
            if (\u2603.exists()) {
                \u2603.delete();
            }
            file.renameTo(\u2603);
            if (file.exists()) {
                file.delete();
            }
        }
        catch (Exception exception) {
            exception.printStackTrace();
        }
    }

    @Override
    public void saveWorldInfo(WorldInfo worldInfo) {
        NBTTagCompound nBTTagCompound = worldInfo.getNBTTagCompound();
        \u2603 = new NBTTagCompound();
        \u2603.setTag("Data", nBTTagCompound);
        try {
            File file = new File(this.worldDirectory, "level.dat_new");
            \u2603 = new File(this.worldDirectory, "level.dat_old");
            \u2603 = new File(this.worldDirectory, "level.dat");
            CompressedStreamTools.writeCompressed(\u2603, new FileOutputStream(file));
            if (\u2603.exists()) {
                \u2603.delete();
            }
            \u2603.renameTo(\u2603);
            if (\u2603.exists()) {
                \u2603.delete();
            }
            file.renameTo(\u2603);
            if (file.exists()) {
                file.delete();
            }
        }
        catch (Exception exception) {
            exception.printStackTrace();
        }
    }

    @Override
    public void writePlayerData(EntityPlayer entityPlayer) {
        try {
            NBTTagCompound nBTTagCompound = new NBTTagCompound();
            entityPlayer.writeToNBT(nBTTagCompound);
            File \u26032 = new File(this.playersDirectory, entityPlayer.getUniqueID().toString() + ".dat.tmp");
            File \u26033 = new File(this.playersDirectory, entityPlayer.getUniqueID().toString() + ".dat");
            CompressedStreamTools.writeCompressed(nBTTagCompound, new FileOutputStream(\u26032));
            if (\u26033.exists()) {
                \u26033.delete();
            }
            \u26032.renameTo(\u26033);
        }
        catch (Exception exception) {
            logger.warn("Failed to save player data for " + entityPlayer.getName());
        }
    }

    @Override
    public NBTTagCompound readPlayerData(EntityPlayer entityPlayer) {
        NBTTagCompound nBTTagCompound = null;
        try {
            File file = new File(this.playersDirectory, entityPlayer.getUniqueID().toString() + ".dat");
            if (file.exists() && file.isFile()) {
                nBTTagCompound = CompressedStreamTools.readCompressed(new FileInputStream(file));
            }
        }
        catch (Exception exception) {
            logger.warn("Failed to load player data for " + entityPlayer.getName());
        }
        if (nBTTagCompound != null) {
            entityPlayer.readFromNBT(nBTTagCompound);
        }
        return nBTTagCompound;
    }

    @Override
    public IPlayerFileData getPlayerNBTManager() {
        return this;
    }

    @Override
    public String[] getAvailablePlayerDat() {
        String[] stringArray = this.playersDirectory.list();
        if (stringArray == null) {
            stringArray = new String[]{};
        }
        for (int i = 0; i < stringArray.length; ++i) {
            if (!stringArray[i].endsWith(".dat")) continue;
            stringArray[i] = stringArray[i].substring(0, stringArray[i].length() - 4);
        }
        return stringArray;
    }

    @Override
    public void flush() {
    }

    @Override
    public File getMapFileFromName(String string) {
        return new File(this.mapDataDir, string + ".dat");
    }

    @Override
    public String getWorldDirectoryName() {
        return this.saveDirectoryName;
    }
}

