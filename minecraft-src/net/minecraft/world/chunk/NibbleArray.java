/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.chunk;

public class NibbleArray {
    private final byte[] data;

    public NibbleArray() {
        this.data = new byte[2048];
    }

    public NibbleArray(byte[] byArray) {
        this.data = byArray;
        if (byArray.length != 2048) {
            throw new IllegalArgumentException("ChunkNibbleArrays should be 2048 bytes not: " + byArray.length);
        }
    }

    public int get(int n, int n2, int n3) {
        return this.getFromIndex(this.getCoordinateIndex(n, n2, n3));
    }

    public void set(int n, int n2, int n3, int n4) {
        this.setIndex(this.getCoordinateIndex(n, n2, n3), n4);
    }

    private int getCoordinateIndex(int n, int n2, int n3) {
        return n2 << 8 | n3 << 4 | n;
    }

    public int getFromIndex(int n) {
        \u2603 = this.getNibbleIndex(n);
        if (this.isLowerNibble(n)) {
            return this.data[\u2603] & 0xF;
        }
        return this.data[\u2603] >> 4 & 0xF;
    }

    public void setIndex(int n, int n2) {
        \u2603 = this.getNibbleIndex(n);
        this.data[\u2603] = this.isLowerNibble(n) ? (byte)(this.data[\u2603] & 0xF0 | n2 & 0xF) : (byte)(this.data[\u2603] & 0xF | (n2 & 0xF) << 4);
    }

    private boolean isLowerNibble(int n) {
        return (n & 1) == 0;
    }

    private int getNibbleIndex(int n) {
        return n >> 1;
    }

    public byte[] getData() {
        return this.data;
    }
}

