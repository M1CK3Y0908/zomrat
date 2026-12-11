/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.google.common.collect.Lists
 */
package net.minecraft.world.chunk.storage;

import com.google.common.collect.Lists;
import java.io.BufferedInputStream;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.File;
import java.io.IOException;
import java.io.RandomAccessFile;
import java.util.List;
import java.util.zip.DeflaterOutputStream;
import java.util.zip.GZIPInputStream;
import java.util.zip.InflaterInputStream;
import net.minecraft.server.MinecraftServer;

public class RegionFile {
    private static final byte[] emptySector = new byte[4096];
    private final File fileName;
    private RandomAccessFile dataFile;
    private final int[] offsets = new int[1024];
    private final int[] chunkTimestamps = new int[1024];
    private List<Boolean> sectorFree;
    private int sizeDelta;
    private long lastModified;

    public RegionFile(File file) {
        this.fileName = file;
        this.sizeDelta = 0;
        try {
            int n;
            if (file.exists()) {
                this.lastModified = file.lastModified();
            }
            this.dataFile = new RandomAccessFile(file, "rw");
            if (this.dataFile.length() < 4096L) {
                for (n = 0; n < 1024; ++n) {
                    this.dataFile.writeInt(0);
                }
                for (n = 0; n < 1024; ++n) {
                    this.dataFile.writeInt(0);
                }
                this.sizeDelta += 8192;
            }
            if ((this.dataFile.length() & 0xFFFL) != 0L) {
                n = 0;
                while ((long)n < (this.dataFile.length() & 0xFFFL)) {
                    this.dataFile.write(0);
                    ++n;
                }
            }
            n = (int)this.dataFile.length() / 4096;
            this.sectorFree = Lists.newArrayListWithCapacity((int)n);
            for (\u2603 = 0; \u2603 < n; ++\u2603) {
                this.sectorFree.add(true);
            }
            this.sectorFree.set(0, false);
            this.sectorFree.set(1, false);
            this.dataFile.seek(0L);
            for (\u2603 = 0; \u2603 < 1024; ++\u2603) {
                this.offsets[\u2603] = \u2603 = this.dataFile.readInt();
                if (\u2603 == 0 || (\u2603 >> 8) + (\u2603 & 0xFF) > this.sectorFree.size()) continue;
                for (\u2603 = 0; \u2603 < (\u2603 & 0xFF); ++\u2603) {
                    this.sectorFree.set((\u2603 >> 8) + \u2603, false);
                }
            }
            for (\u2603 = 0; \u2603 < 1024; ++\u2603) {
                this.chunkTimestamps[\u2603] = \u2603 = this.dataFile.readInt();
            }
        }
        catch (IOException iOException) {
            iOException.printStackTrace();
        }
    }

    public synchronized DataInputStream getChunkDataInputStream(int n, int n2) {
        if (this.outOfBounds(n, n2)) {
            return null;
        }
        try {
            \u2603 = this.getOffset(n, n2);
            if (\u2603 == 0) {
                return null;
            }
            \u2603 = \u2603 >> 8;
            \u2603 = \u2603 & 0xFF;
            if (\u2603 + \u2603 > this.sectorFree.size()) {
                return null;
            }
            this.dataFile.seek(\u2603 * 4096);
            \u2603 = this.dataFile.readInt();
            if (\u2603 > 4096 * \u2603) {
                return null;
            }
            if (\u2603 <= 0) {
                return null;
            }
            byte by = this.dataFile.readByte();
            if (by == 1) {
                byte[] byArray = new byte[\u2603 - 1];
                this.dataFile.read(byArray);
                return new DataInputStream(new BufferedInputStream(new GZIPInputStream(new ByteArrayInputStream(byArray))));
            }
            if (by == 2) {
                byte[] byArray = new byte[\u2603 - 1];
                this.dataFile.read(byArray);
                return new DataInputStream(new BufferedInputStream(new InflaterInputStream(new ByteArrayInputStream(byArray))));
            }
            return null;
        }
        catch (IOException iOException) {
            return null;
        }
    }

    public DataOutputStream getChunkDataOutputStream(int n, int n2) {
        if (this.outOfBounds(n, n2)) {
            return null;
        }
        return new DataOutputStream(new DeflaterOutputStream(new ChunkBuffer(n, n2)));
    }

    protected synchronized void write(int n, int n2, byte[] byArray, int n3) {
        try {
            \u2603 = this.getOffset(n, n2);
            \u2603 = \u2603 >> 8;
            \u2603 = \u2603 & 0xFF;
            \u2603 = (n3 + 5) / 4096 + 1;
            if (\u2603 >= 256) {
                return;
            }
            if (\u2603 != 0 && \u2603 == \u2603) {
                this.write(\u2603, byArray, n3);
            } else {
                for (\u2603 = 0; \u2603 < \u2603; ++\u2603) {
                    this.sectorFree.set(\u2603 + \u2603, true);
                }
                \u2603 = this.sectorFree.indexOf(true);
                \u2603 = 0;
                if (\u2603 != -1) {
                    for (\u2603 = \u2603; \u2603 < this.sectorFree.size(); ++\u2603) {
                        if (\u2603 != 0) {
                            \u2603 = this.sectorFree.get(\u2603).booleanValue() ? ++\u2603 : 0;
                        } else if (this.sectorFree.get(\u2603).booleanValue()) {
                            \u2603 = \u2603;
                            \u2603 = 1;
                        }
                        if (\u2603 >= \u2603) break;
                    }
                }
                if (\u2603 >= \u2603) {
                    \u2603 = \u2603;
                    this.setOffset(n, n2, \u2603 << 8 | \u2603);
                    for (\u2603 = 0; \u2603 < \u2603; ++\u2603) {
                        this.sectorFree.set(\u2603 + \u2603, false);
                    }
                    this.write(\u2603, byArray, n3);
                } else {
                    this.dataFile.seek(this.dataFile.length());
                    \u2603 = this.sectorFree.size();
                    for (\u2603 = 0; \u2603 < \u2603; ++\u2603) {
                        this.dataFile.write(emptySector);
                        this.sectorFree.add(false);
                    }
                    this.sizeDelta += 4096 * \u2603;
                    this.write(\u2603, byArray, n3);
                    this.setOffset(n, n2, \u2603 << 8 | \u2603);
                }
            }
            this.setChunkTimestamp(n, n2, (int)(MinecraftServer.getCurrentTimeMillis() / 1000L));
        }
        catch (IOException iOException) {
            iOException.printStackTrace();
        }
    }

    private void write(int n, byte[] byArray, int n2) throws IOException {
        this.dataFile.seek(n * 4096);
        this.dataFile.writeInt(n2 + 1);
        this.dataFile.writeByte(2);
        this.dataFile.write(byArray, 0, n2);
    }

    private boolean outOfBounds(int n, int n2) {
        return n < 0 || n >= 32 || n2 < 0 || n2 >= 32;
    }

    private int getOffset(int n, int n2) {
        return this.offsets[n + n2 * 32];
    }

    public boolean isChunkSaved(int n, int n2) {
        return this.getOffset(n, n2) != 0;
    }

    private void setOffset(int n, int n2, int n3) throws IOException {
        this.offsets[n + n2 * 32] = n3;
        this.dataFile.seek((n + n2 * 32) * 4);
        this.dataFile.writeInt(n3);
    }

    private void setChunkTimestamp(int n, int n2, int n3) throws IOException {
        this.chunkTimestamps[n + n2 * 32] = n3;
        this.dataFile.seek(4096 + (n + n2 * 32) * 4);
        this.dataFile.writeInt(n3);
    }

    public void close() throws IOException {
        if (this.dataFile != null) {
            this.dataFile.close();
        }
    }

    class ChunkBuffer
    extends ByteArrayOutputStream {
        private int chunkX;
        private int chunkZ;

        public ChunkBuffer(int n, int n2) {
            super(8096);
            this.chunkX = n;
            this.chunkZ = n2;
        }

        @Override
        public void close() {
            RegionFile.this.write(this.chunkX, this.chunkZ, this.buf, this.count);
        }
    }
}

