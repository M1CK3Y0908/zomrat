/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.google.common.collect.Lists
 */
package net.minecraft.network.play.server;

import com.google.common.collect.Lists;
import java.io.IOException;
import java.util.ArrayList;
import net.minecraft.network.Packet;
import net.minecraft.network.PacketBuffer;
import net.minecraft.network.play.INetHandlerPlayClient;
import net.minecraft.world.chunk.Chunk;
import net.minecraft.world.chunk.storage.ExtendedBlockStorage;

public class S21PacketChunkData
implements Packet<INetHandlerPlayClient> {
    private int chunkX;
    private int chunkZ;
    private Extracted extractedData;
    private boolean field_149279_g;

    public S21PacketChunkData() {
    }

    public S21PacketChunkData(Chunk chunk, boolean bl, int n) {
        this.chunkX = chunk.xPosition;
        this.chunkZ = chunk.zPosition;
        this.field_149279_g = bl;
        this.extractedData = S21PacketChunkData.getExtractedData(chunk, bl, !chunk.getWorld().provider.getHasNoSky(), n);
    }

    @Override
    public void readPacketData(PacketBuffer packetBuffer) throws IOException {
        this.chunkX = packetBuffer.readInt();
        this.chunkZ = packetBuffer.readInt();
        this.field_149279_g = packetBuffer.readBoolean();
        this.extractedData = new Extracted();
        this.extractedData.dataSize = packetBuffer.readShort();
        this.extractedData.data = packetBuffer.readByteArray();
    }

    @Override
    public void writePacketData(PacketBuffer packetBuffer) throws IOException {
        packetBuffer.writeInt(this.chunkX);
        packetBuffer.writeInt(this.chunkZ);
        packetBuffer.writeBoolean(this.field_149279_g);
        packetBuffer.writeShort((short)(this.extractedData.dataSize & 0xFFFF));
        packetBuffer.writeByteArray(this.extractedData.data);
    }

    @Override
    public void processPacket(INetHandlerPlayClient iNetHandlerPlayClient) {
        iNetHandlerPlayClient.handleChunkData(this);
    }

    public byte[] getExtractedDataBytes() {
        return this.extractedData.data;
    }

    protected static int func_180737_a(int n, boolean bl, boolean bl2) {
        int n2 = n * 2 * 16 * 16 * 16;
        \u2603 = n * 16 * 16 * 16 / 2;
        \u2603 = bl ? n * 16 * 16 * 16 / 2 : 0;
        \u2603 = bl2 ? 256 : 0;
        return n2 + \u2603 + \u2603 + \u2603;
    }

    public static Extracted getExtractedData(Chunk chunk, boolean bl3, boolean bl22, int n) {
        boolean bl3;
        boolean bl22;
        int \u26034;
        ExtendedBlockStorage[] extendedBlockStorageArray = chunk.getBlockStorageArray();
        Extracted \u26032 = new Extracted();
        ArrayList \u26033 = Lists.newArrayList();
        for (\u26034 = 0; \u26034 < extendedBlockStorageArray.length; ++\u26034) {
            ExtendedBlockStorage extendedBlockStorage = extendedBlockStorageArray[\u26034];
            if (extendedBlockStorage == null || bl3 && extendedBlockStorage.isEmpty() || (n & 1 << \u26034) == 0) continue;
            \u26032.dataSize |= 1 << \u26034;
            \u26033.add(extendedBlockStorage);
        }
        \u26032.data = new byte[S21PacketChunkData.func_180737_a(Integer.bitCount(\u26032.dataSize), bl22, bl3)];
        \u26034 = 0;
        for (ExtendedBlockStorage extendedBlockStorage : \u26033) {
            for (char c : \u2603 = extendedBlockStorage.getData()) {
                \u26032.data[\u26034++] = (byte)(c & 0xFF);
                \u26032.data[\u26034++] = (byte)(c >> 8 & 0xFF);
            }
        }
        for (ExtendedBlockStorage extendedBlockStorage : \u26033) {
            \u26034 = S21PacketChunkData.func_179757_a(extendedBlockStorage.getBlocklightArray().getData(), \u26032.data, \u26034);
        }
        if (bl22) {
            for (ExtendedBlockStorage extendedBlockStorage : \u26033) {
                \u26034 = S21PacketChunkData.func_179757_a(extendedBlockStorage.getSkylightArray().getData(), \u26032.data, \u26034);
            }
        }
        if (bl3) {
            S21PacketChunkData.func_179757_a(chunk.getBiomeArray(), \u26032.data, \u26034);
        }
        return \u26032;
    }

    private static int func_179757_a(byte[] byArray, byte[] byArray2, int n) {
        System.arraycopy(byArray, 0, byArray2, n, byArray.length);
        return n + byArray.length;
    }

    public int getChunkX() {
        return this.chunkX;
    }

    public int getChunkZ() {
        return this.chunkZ;
    }

    public int getExtractedSize() {
        return this.extractedData.dataSize;
    }

    public boolean func_149274_i() {
        return this.field_149279_g;
    }

    public static class Extracted {
        public byte[] data;
        public int dataSize;
    }
}

