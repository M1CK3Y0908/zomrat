/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.google.common.collect.Lists
 *  com.google.common.collect.Maps
 */
package net.minecraft.world.storage;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.util.List;
import java.util.Map;
import net.minecraft.nbt.CompressedStreamTools;
import net.minecraft.nbt.NBTBase;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagShort;
import net.minecraft.world.WorldSavedData;
import net.minecraft.world.storage.ISaveHandler;

public class MapStorage {
    private ISaveHandler saveHandler;
    protected Map<String, WorldSavedData> loadedDataMap = Maps.newHashMap();
    private List<WorldSavedData> loadedDataList = Lists.newArrayList();
    private Map<String, Short> idCounts = Maps.newHashMap();

    public MapStorage(ISaveHandler iSaveHandler) {
        this.saveHandler = iSaveHandler;
        this.loadIdCounts();
    }

    public WorldSavedData loadData(Class<? extends WorldSavedData> clazz, String string) {
        WorldSavedData worldSavedData;
        block7: {
            worldSavedData = this.loadedDataMap.get(string);
            if (worldSavedData != null) {
                return worldSavedData;
            }
            if (this.saveHandler != null) {
                try {
                    File file = this.saveHandler.getMapFileFromName(string);
                    if (file == null || !file.exists()) break block7;
                    try {
                        worldSavedData = clazz.getConstructor(String.class).newInstance(string);
                    }
                    catch (Exception exception) {
                        throw new RuntimeException("Failed to instantiate " + clazz.toString(), exception);
                    }
                    FileInputStream fileInputStream = new FileInputStream(file);
                    NBTTagCompound \u26032 = CompressedStreamTools.readCompressed(fileInputStream);
                    fileInputStream.close();
                    worldSavedData.readFromNBT(\u26032.getCompoundTag("data"));
                }
                catch (Exception exception) {
                    exception.printStackTrace();
                }
            }
        }
        if (worldSavedData != null) {
            this.loadedDataMap.put(string, worldSavedData);
            this.loadedDataList.add(worldSavedData);
        }
        return worldSavedData;
    }

    public void setData(String string, WorldSavedData worldSavedData) {
        if (this.loadedDataMap.containsKey(string)) {
            this.loadedDataList.remove(this.loadedDataMap.remove(string));
        }
        this.loadedDataMap.put(string, worldSavedData);
        this.loadedDataList.add(worldSavedData);
    }

    public void saveAllData() {
        for (int i = 0; i < this.loadedDataList.size(); ++i) {
            WorldSavedData worldSavedData = this.loadedDataList.get(i);
            if (!worldSavedData.isDirty()) continue;
            this.saveData(worldSavedData);
            worldSavedData.setDirty(false);
        }
    }

    private void saveData(WorldSavedData worldSavedData) {
        if (this.saveHandler == null) {
            return;
        }
        try {
            File file = this.saveHandler.getMapFileFromName(worldSavedData.mapName);
            if (file != null) {
                NBTTagCompound nBTTagCompound = new NBTTagCompound();
                worldSavedData.writeToNBT(nBTTagCompound);
                \u2603 = new NBTTagCompound();
                \u2603.setTag("data", nBTTagCompound);
                FileOutputStream \u26032 = new FileOutputStream(file);
                CompressedStreamTools.writeCompressed(\u2603, \u26032);
                \u26032.close();
            }
        }
        catch (Exception exception) {
            exception.printStackTrace();
        }
    }

    private void loadIdCounts() {
        try {
            this.idCounts.clear();
            if (this.saveHandler == null) {
                return;
            }
            File file = this.saveHandler.getMapFileFromName("idcounts");
            if (file != null && file.exists()) {
                DataInputStream dataInputStream = new DataInputStream(new FileInputStream(file));
                NBTTagCompound \u26032 = CompressedStreamTools.read(dataInputStream);
                dataInputStream.close();
                for (String string : \u26032.getKeySet()) {
                    NBTBase nBTBase = \u26032.getTag(string);
                    if (!(nBTBase instanceof NBTTagShort)) continue;
                    NBTTagShort \u26033 = (NBTTagShort)nBTBase;
                    String \u26034 = string;
                    short \u26035 = \u26033.getShort();
                    this.idCounts.put(\u26034, \u26035);
                }
            }
        }
        catch (Exception exception) {
            exception.printStackTrace();
        }
    }

    public int getUniqueDataId(String string) {
        Short s = this.idCounts.get(string);
        if (s == null) {
            s = 0;
        } else {
            Short s2 = s;
            Short s3 = s = Short.valueOf((short)(s + 1));
        }
        this.idCounts.put(string, s);
        if (this.saveHandler == null) {
            return s.shortValue();
        }
        try {
            File file = this.saveHandler.getMapFileFromName("idcounts");
            if (file != null) {
                NBTTagCompound nBTTagCompound = new NBTTagCompound();
                for (String string2 : this.idCounts.keySet()) {
                    short s4 = this.idCounts.get(string2);
                    nBTTagCompound.setShort(string2, s4);
                }
                DataOutputStream \u26032 = new DataOutputStream(new FileOutputStream(file));
                CompressedStreamTools.write(nBTTagCompound, \u26032);
                \u26032.close();
            }
        }
        catch (Exception exception) {
            exception.printStackTrace();
        }
        return s.shortValue();
    }
}

