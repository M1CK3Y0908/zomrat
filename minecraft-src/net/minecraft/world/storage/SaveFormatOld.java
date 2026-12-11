/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.google.common.collect.Lists
 *  org.apache.logging.log4j.LogManager
 *  org.apache.logging.log4j.Logger
 */
package net.minecraft.world.storage;

import com.google.common.collect.Lists;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.AnvilConverterException;
import net.minecraft.nbt.CompressedStreamTools;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.IProgressUpdate;
import net.minecraft.world.storage.ISaveFormat;
import net.minecraft.world.storage.ISaveHandler;
import net.minecraft.world.storage.SaveFormatComparator;
import net.minecraft.world.storage.SaveHandler;
import net.minecraft.world.storage.WorldInfo;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class SaveFormatOld
implements ISaveFormat {
    private static final Logger logger = LogManager.getLogger();
    protected final File savesDirectory;

    public SaveFormatOld(File file) {
        if (!file.exists()) {
            file.mkdirs();
        }
        this.savesDirectory = file;
    }

    @Override
    public String getName() {
        return "Old Format";
    }

    @Override
    public List<SaveFormatComparator> getSaveList() throws AnvilConverterException {
        ArrayList arrayList = Lists.newArrayList();
        for (int i = 0; i < 5; ++i) {
            String string = "World" + (i + 1);
            WorldInfo \u26032 = this.getWorldInfo(string);
            if (\u26032 == null) continue;
            arrayList.add(new SaveFormatComparator(string, "", \u26032.getLastTimePlayed(), \u26032.getSizeOnDisk(), \u26032.getGameType(), false, \u26032.isHardcoreModeEnabled(), \u26032.areCommandsAllowed()));
        }
        return arrayList;
    }

    @Override
    public void flushCache() {
    }

    @Override
    public WorldInfo getWorldInfo(String string) {
        File file;
        File file2 = new File(this.savesDirectory, string);
        if (!file2.exists()) {
            return null;
        }
        file = new File(file2, "level.dat");
        if (file.exists()) {
            try {
                NBTTagCompound nBTTagCompound = CompressedStreamTools.readCompressed(new FileInputStream(file));
                \u2603 = nBTTagCompound.getCompoundTag("Data");
                return new WorldInfo(\u2603);
            }
            catch (Exception exception) {
                logger.error("Exception reading " + file, (Throwable)exception);
            }
        }
        if ((file = new File(file2, "level.dat_old")).exists()) {
            try {
                NBTTagCompound nBTTagCompound = CompressedStreamTools.readCompressed(new FileInputStream(file));
                \u2603 = nBTTagCompound.getCompoundTag("Data");
                return new WorldInfo(\u2603);
            }
            catch (Exception exception) {
                logger.error("Exception reading " + file, (Throwable)exception);
            }
        }
        return null;
    }

    @Override
    public void renameWorld(String string, String string2) {
        File file = new File(this.savesDirectory, string);
        if (!file.exists()) {
            return;
        }
        \u2603 = new File(file, "level.dat");
        if (\u2603.exists()) {
            try {
                NBTTagCompound nBTTagCompound = CompressedStreamTools.readCompressed(new FileInputStream(\u2603));
                \u2603 = nBTTagCompound.getCompoundTag("Data");
                \u2603.setString("LevelName", string2);
                CompressedStreamTools.writeCompressed(nBTTagCompound, new FileOutputStream(\u2603));
            }
            catch (Exception exception) {
                exception.printStackTrace();
            }
        }
    }

    @Override
    public boolean isNewLevelIdAcceptable(String string) {
        File file = new File(this.savesDirectory, string);
        if (file.exists()) {
            return false;
        }
        try {
            file.mkdir();
            file.delete();
        }
        catch (Throwable \u26032) {
            logger.warn("Couldn't make new level", \u26032);
            return false;
        }
        return true;
    }

    @Override
    public boolean deleteWorldDirectory(String string) {
        File file = new File(this.savesDirectory, string);
        if (!file.exists()) {
            return true;
        }
        logger.info("Deleting level " + string);
        for (int i = 1; i <= 5; ++i) {
            logger.info("Attempt " + i + "...");
            if (SaveFormatOld.deleteFiles(file.listFiles())) break;
            logger.warn("Unsuccessful in deleting contents.");
            if (i >= 5) continue;
            try {
                Thread.sleep(500L);
                continue;
            }
            catch (InterruptedException interruptedException) {
                // empty catch block
            }
        }
        return file.delete();
    }

    protected static boolean deleteFiles(File[] fileArray) {
        for (int i = 0; i < fileArray.length; ++i) {
            File file = fileArray[i];
            logger.debug("Deleting " + file);
            if (file.isDirectory() && !SaveFormatOld.deleteFiles(file.listFiles())) {
                logger.warn("Couldn't delete directory " + file);
                return false;
            }
            if (file.delete()) continue;
            logger.warn("Couldn't delete file " + file);
            return false;
        }
        return true;
    }

    @Override
    public ISaveHandler getSaveLoader(String string, boolean bl) {
        return new SaveHandler(this.savesDirectory, string, bl);
    }

    @Override
    public boolean isConvertible(String string) {
        return false;
    }

    @Override
    public boolean isOldMapFormat(String string) {
        return false;
    }

    @Override
    public boolean convertMapFormat(String string, IProgressUpdate iProgressUpdate) {
        return false;
    }

    @Override
    public boolean canLoadWorld(String string) {
        File file = new File(this.savesDirectory, string);
        return file.isDirectory();
    }
}

