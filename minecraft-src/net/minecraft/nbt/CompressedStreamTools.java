/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.nbt;

import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;
import java.io.DataInput;
import java.io.DataInputStream;
import java.io.DataOutput;
import java.io.DataOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.zip.GZIPInputStream;
import java.util.zip.GZIPOutputStream;
import net.minecraft.crash.CrashReport;
import net.minecraft.crash.CrashReportCategory;
import net.minecraft.nbt.NBTBase;
import net.minecraft.nbt.NBTSizeTracker;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagEnd;
import net.minecraft.util.ReportedException;

public class CompressedStreamTools {
    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    public static NBTTagCompound readCompressed(InputStream inputStream) throws IOException {
        DataInputStream dataInputStream = new DataInputStream(new BufferedInputStream(new GZIPInputStream(inputStream)));
        try {
            NBTTagCompound nBTTagCompound = CompressedStreamTools.read(dataInputStream, NBTSizeTracker.INFINITE);
            return nBTTagCompound;
        }
        finally {
            dataInputStream.close();
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    public static void writeCompressed(NBTTagCompound nBTTagCompound, OutputStream outputStream) throws IOException {
        DataOutputStream dataOutputStream = new DataOutputStream(new BufferedOutputStream(new GZIPOutputStream(outputStream)));
        try {
            CompressedStreamTools.write(nBTTagCompound, dataOutputStream);
        }
        finally {
            dataOutputStream.close();
        }
    }

    public static void safeWrite(NBTTagCompound nBTTagCompound, File file) throws IOException {
        \u2603 = new File(file.getAbsolutePath() + "_tmp");
        if (\u2603.exists()) {
            \u2603.delete();
        }
        CompressedStreamTools.write(nBTTagCompound, \u2603);
        if (file.exists()) {
            file.delete();
        }
        if (file.exists()) {
            throw new IOException("Failed to delete " + file);
        }
        \u2603.renameTo(file);
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    public static void write(NBTTagCompound nBTTagCompound, File file) throws IOException {
        DataOutputStream dataOutputStream = new DataOutputStream(new FileOutputStream(file));
        try {
            CompressedStreamTools.write(nBTTagCompound, dataOutputStream);
        }
        finally {
            dataOutputStream.close();
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    public static NBTTagCompound read(File file) throws IOException {
        if (!file.exists()) {
            return null;
        }
        DataInputStream dataInputStream = new DataInputStream(new FileInputStream(file));
        try {
            NBTTagCompound nBTTagCompound = CompressedStreamTools.read(dataInputStream, NBTSizeTracker.INFINITE);
            return nBTTagCompound;
        }
        finally {
            dataInputStream.close();
        }
    }

    public static NBTTagCompound read(DataInputStream dataInputStream) throws IOException {
        return CompressedStreamTools.read(dataInputStream, NBTSizeTracker.INFINITE);
    }

    public static NBTTagCompound read(DataInput dataInput, NBTSizeTracker nBTSizeTracker) throws IOException {
        NBTBase nBTBase = CompressedStreamTools.func_152455_a(dataInput, 0, nBTSizeTracker);
        if (nBTBase instanceof NBTTagCompound) {
            return (NBTTagCompound)nBTBase;
        }
        throw new IOException("Root tag must be a named compound tag");
    }

    public static void write(NBTTagCompound nBTTagCompound, DataOutput dataOutput) throws IOException {
        CompressedStreamTools.writeTag(nBTTagCompound, dataOutput);
    }

    private static void writeTag(NBTBase nBTBase, DataOutput dataOutput) throws IOException {
        dataOutput.writeByte(nBTBase.getId());
        if (nBTBase.getId() == 0) {
            return;
        }
        dataOutput.writeUTF("");
        nBTBase.write(dataOutput);
    }

    private static NBTBase func_152455_a(DataInput dataInput, int n, NBTSizeTracker nBTSizeTracker) throws IOException {
        byte by = dataInput.readByte();
        if (by == 0) {
            return new NBTTagEnd();
        }
        dataInput.readUTF();
        NBTBase \u26032 = NBTBase.createNewByType(by);
        try {
            \u26032.read(dataInput, n, nBTSizeTracker);
        }
        catch (IOException \u26033) {
            CrashReport crashReport = CrashReport.makeCrashReport(\u26033, "Loading NBT data");
            CrashReportCategory \u26034 = crashReport.makeCategory("NBT Tag");
            \u26034.addCrashSection("Tag name", "[UNNAMED TAG]");
            \u26034.addCrashSection("Tag type", by);
            throw new ReportedException(crashReport);
        }
        return \u26032;
    }
}

