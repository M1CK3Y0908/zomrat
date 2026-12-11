/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.google.common.collect.Maps
 */
package net.minecraft.nbt;

import com.google.common.collect.Maps;
import java.io.DataInput;
import java.io.DataOutput;
import java.io.IOException;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.Callable;
import net.minecraft.crash.CrashReport;
import net.minecraft.crash.CrashReportCategory;
import net.minecraft.nbt.NBTBase;
import net.minecraft.nbt.NBTSizeTracker;
import net.minecraft.nbt.NBTTagByte;
import net.minecraft.nbt.NBTTagByteArray;
import net.minecraft.nbt.NBTTagDouble;
import net.minecraft.nbt.NBTTagFloat;
import net.minecraft.nbt.NBTTagInt;
import net.minecraft.nbt.NBTTagIntArray;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.nbt.NBTTagLong;
import net.minecraft.nbt.NBTTagShort;
import net.minecraft.nbt.NBTTagString;
import net.minecraft.util.ReportedException;

public class NBTTagCompound
extends NBTBase {
    private Map<String, NBTBase> tagMap = Maps.newHashMap();

    @Override
    void write(DataOutput dataOutput2) throws IOException {
        DataOutput dataOutput2;
        for (String string : this.tagMap.keySet()) {
            NBTBase nBTBase = this.tagMap.get(string);
            NBTTagCompound.writeEntry(string, nBTBase, dataOutput2);
        }
        dataOutput2.writeByte(0);
    }

    @Override
    void read(DataInput dataInput, int n, NBTSizeTracker nBTSizeTracker) throws IOException {
        nBTSizeTracker.read(384L);
        if (n > 512) {
            throw new RuntimeException("Tried to read NBT tag with too high complexity, depth > 512");
        }
        this.tagMap.clear();
        while ((\u2603 = NBTTagCompound.readType(dataInput, nBTSizeTracker)) != 0) {
            String string = NBTTagCompound.readKey(dataInput, nBTSizeTracker);
            nBTSizeTracker.read(224 + 16 * string.length());
            NBTBase \u26032 = NBTTagCompound.readNBT(\u2603, string, dataInput, n + 1, nBTSizeTracker);
            if (this.tagMap.put(string, \u26032) == null) continue;
            nBTSizeTracker.read(288L);
        }
    }

    public Set<String> getKeySet() {
        return this.tagMap.keySet();
    }

    @Override
    public byte getId() {
        return 10;
    }

    public void setTag(String string, NBTBase nBTBase) {
        this.tagMap.put(string, nBTBase);
    }

    public void setByte(String string, byte by) {
        this.tagMap.put(string, new NBTTagByte(by));
    }

    public void setShort(String string, short s) {
        this.tagMap.put(string, new NBTTagShort(s));
    }

    public void setInteger(String string, int n) {
        this.tagMap.put(string, new NBTTagInt(n));
    }

    public void setLong(String string, long l) {
        this.tagMap.put(string, new NBTTagLong(l));
    }

    public void setFloat(String string, float f) {
        this.tagMap.put(string, new NBTTagFloat(f));
    }

    public void setDouble(String string, double d) {
        this.tagMap.put(string, new NBTTagDouble(d));
    }

    public void setString(String string, String string2) {
        this.tagMap.put(string, new NBTTagString(string2));
    }

    public void setByteArray(String string, byte[] byArray) {
        this.tagMap.put(string, new NBTTagByteArray(byArray));
    }

    public void setIntArray(String string, int[] nArray) {
        this.tagMap.put(string, new NBTTagIntArray(nArray));
    }

    public void setBoolean(String string, boolean bl) {
        this.setByte(string, bl ? (byte)1 : 0);
    }

    public NBTBase getTag(String string) {
        return this.tagMap.get(string);
    }

    public byte getTagId(String string) {
        NBTBase nBTBase = this.tagMap.get(string);
        if (nBTBase != null) {
            return nBTBase.getId();
        }
        return 0;
    }

    public boolean hasKey(String string) {
        return this.tagMap.containsKey(string);
    }

    public boolean hasKey(String string, int n) {
        byte by = this.getTagId(string);
        if (by == n) {
            return true;
        }
        if (n == 99) {
            return by == 1 || by == 2 || by == 3 || by == 4 || by == 5 || by == 6;
        }
        if (by > 0) {
            // empty if block
        }
        return false;
    }

    public byte getByte(String string) {
        try {
            if (!this.hasKey(string, 99)) {
                return 0;
            }
            return ((NBTBase.NBTPrimitive)this.tagMap.get(string)).getByte();
        }
        catch (ClassCastException classCastException) {
            return 0;
        }
    }

    public short getShort(String string) {
        try {
            if (!this.hasKey(string, 99)) {
                return 0;
            }
            return ((NBTBase.NBTPrimitive)this.tagMap.get(string)).getShort();
        }
        catch (ClassCastException classCastException) {
            return 0;
        }
    }

    public int getInteger(String string) {
        try {
            if (!this.hasKey(string, 99)) {
                return 0;
            }
            return ((NBTBase.NBTPrimitive)this.tagMap.get(string)).getInt();
        }
        catch (ClassCastException classCastException) {
            return 0;
        }
    }

    public long getLong(String string) {
        try {
            if (!this.hasKey(string, 99)) {
                return 0L;
            }
            return ((NBTBase.NBTPrimitive)this.tagMap.get(string)).getLong();
        }
        catch (ClassCastException classCastException) {
            return 0L;
        }
    }

    public float getFloat(String string) {
        try {
            if (!this.hasKey(string, 99)) {
                return 0.0f;
            }
            return ((NBTBase.NBTPrimitive)this.tagMap.get(string)).getFloat();
        }
        catch (ClassCastException classCastException) {
            return 0.0f;
        }
    }

    public double getDouble(String string) {
        try {
            if (!this.hasKey(string, 99)) {
                return 0.0;
            }
            return ((NBTBase.NBTPrimitive)this.tagMap.get(string)).getDouble();
        }
        catch (ClassCastException classCastException) {
            return 0.0;
        }
    }

    public String getString(String string) {
        try {
            if (!this.hasKey(string, 8)) {
                return "";
            }
            return this.tagMap.get(string).getString();
        }
        catch (ClassCastException classCastException) {
            return "";
        }
    }

    public byte[] getByteArray(String string) {
        try {
            if (!this.hasKey(string, 7)) {
                return new byte[0];
            }
            return ((NBTTagByteArray)this.tagMap.get(string)).getByteArray();
        }
        catch (ClassCastException classCastException) {
            throw new ReportedException(this.createCrashReport(string, 7, classCastException));
        }
    }

    public int[] getIntArray(String string) {
        try {
            if (!this.hasKey(string, 11)) {
                return new int[0];
            }
            return ((NBTTagIntArray)this.tagMap.get(string)).getIntArray();
        }
        catch (ClassCastException classCastException) {
            throw new ReportedException(this.createCrashReport(string, 11, classCastException));
        }
    }

    public NBTTagCompound getCompoundTag(String string) {
        try {
            if (!this.hasKey(string, 10)) {
                return new NBTTagCompound();
            }
            return (NBTTagCompound)this.tagMap.get(string);
        }
        catch (ClassCastException classCastException) {
            throw new ReportedException(this.createCrashReport(string, 10, classCastException));
        }
    }

    public NBTTagList getTagList(String string, int n) {
        try {
            if (this.getTagId(string) != 9) {
                return new NBTTagList();
            }
            NBTTagList nBTTagList = (NBTTagList)this.tagMap.get(string);
            if (nBTTagList.tagCount() > 0 && nBTTagList.getTagType() != n) {
                return new NBTTagList();
            }
            return nBTTagList;
        }
        catch (ClassCastException classCastException) {
            throw new ReportedException(this.createCrashReport(string, 9, classCastException));
        }
    }

    public boolean getBoolean(String string) {
        return this.getByte(string) != 0;
    }

    public void removeTag(String string) {
        this.tagMap.remove(string);
    }

    @Override
    public String toString() {
        StringBuilder stringBuilder = new StringBuilder("{");
        for (Map.Entry<String, NBTBase> entry : this.tagMap.entrySet()) {
            if (stringBuilder.length() != 1) {
                stringBuilder.append(',');
            }
            stringBuilder.append(entry.getKey()).append(':').append(entry.getValue());
        }
        return stringBuilder.append('}').toString();
    }

    @Override
    public boolean hasNoTags() {
        return this.tagMap.isEmpty();
    }

    private CrashReport createCrashReport(final String string, final int n, ClassCastException classCastException) {
        CrashReport crashReport = CrashReport.makeCrashReport(classCastException, "Reading NBT data");
        CrashReportCategory \u26032 = crashReport.makeCategoryDepth("Corrupt NBT tag", 1);
        \u26032.addCrashSectionCallable("Tag type found", new Callable<String>(){

            @Override
            public String call() throws Exception {
                return NBTBase.NBT_TYPES[((NBTBase)NBTTagCompound.this.tagMap.get(string)).getId()];
            }

            @Override
            public /* synthetic */ Object call() throws Exception {
                return this.call();
            }
        });
        \u26032.addCrashSectionCallable("Tag type expected", new Callable<String>(){

            @Override
            public String call() throws Exception {
                return NBTBase.NBT_TYPES[n];
            }

            @Override
            public /* synthetic */ Object call() throws Exception {
                return this.call();
            }
        });
        \u26032.addCrashSection("Tag name", string);
        return crashReport;
    }

    @Override
    public NBTBase copy() {
        NBTTagCompound nBTTagCompound = new NBTTagCompound();
        for (String string : this.tagMap.keySet()) {
            nBTTagCompound.setTag(string, this.tagMap.get(string).copy());
        }
        return nBTTagCompound;
    }

    @Override
    public boolean equals(Object object) {
        if (super.equals(object)) {
            NBTTagCompound nBTTagCompound = (NBTTagCompound)object;
            return this.tagMap.entrySet().equals(nBTTagCompound.tagMap.entrySet());
        }
        return false;
    }

    @Override
    public int hashCode() {
        return super.hashCode() ^ this.tagMap.hashCode();
    }

    private static void writeEntry(String string, NBTBase nBTBase, DataOutput dataOutput) throws IOException {
        dataOutput.writeByte(nBTBase.getId());
        if (nBTBase.getId() == 0) {
            return;
        }
        dataOutput.writeUTF(string);
        nBTBase.write(dataOutput);
    }

    private static byte readType(DataInput dataInput, NBTSizeTracker nBTSizeTracker) throws IOException {
        return dataInput.readByte();
    }

    private static String readKey(DataInput dataInput, NBTSizeTracker nBTSizeTracker) throws IOException {
        return dataInput.readUTF();
    }

    static NBTBase readNBT(byte by, String string, DataInput dataInput, int n, NBTSizeTracker nBTSizeTracker) throws IOException {
        NBTBase nBTBase = NBTBase.createNewByType(by);
        try {
            nBTBase.read(dataInput, n, nBTSizeTracker);
        }
        catch (IOException \u26032) {
            CrashReport crashReport = CrashReport.makeCrashReport(\u26032, "Loading NBT data");
            CrashReportCategory \u26033 = crashReport.makeCategory("NBT Tag");
            \u26033.addCrashSection("Tag name", string);
            \u26033.addCrashSection("Tag type", by);
            throw new ReportedException(crashReport);
        }
        return nBTBase;
    }

    public void merge(NBTTagCompound nBTTagCompound) {
        for (String string2 : nBTTagCompound.tagMap.keySet()) {
            String string2;
            NBTBase nBTBase = nBTTagCompound.tagMap.get(string2);
            if (nBTBase.getId() == 10) {
                if (this.hasKey(string2, 10)) {
                    NBTTagCompound nBTTagCompound2 = this.getCompoundTag(string2);
                    nBTTagCompound2.merge((NBTTagCompound)nBTBase);
                    continue;
                }
                this.setTag(string2, nBTBase.copy());
                continue;
            }
            this.setTag(string2, nBTBase.copy());
        }
    }
}

