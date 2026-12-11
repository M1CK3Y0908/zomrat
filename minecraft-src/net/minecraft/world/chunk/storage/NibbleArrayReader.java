/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.chunk.storage;

public class NibbleArrayReader {
    public final byte[] data;
    private final int depthBits;
    private final int depthBitsPlusFour;

    public NibbleArrayReader(byte[] byArray, int n) {
        this.data = byArray;
        this.depthBits = n;
        this.depthBitsPlusFour = n + 4;
    }

    public int get(int n, int n2, int n3) {
        \u2603 = n << this.depthBitsPlusFour | n3 << this.depthBits | n2;
        \u2603 = \u2603 >> 1;
        \u2603 = \u2603 & 1;
        if (\u2603 == 0) {
            return this.data[\u2603] & 0xF;
        }
        return this.data[\u2603] >> 4 & 0xF;
    }
}

