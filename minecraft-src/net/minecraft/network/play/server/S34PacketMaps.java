/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.network.play.server;

import java.io.IOException;
import java.util.Collection;
import net.minecraft.network.Packet;
import net.minecraft.network.PacketBuffer;
import net.minecraft.network.play.INetHandlerPlayClient;
import net.minecraft.util.Vec4b;
import net.minecraft.world.storage.MapData;

public class S34PacketMaps
implements Packet<INetHandlerPlayClient> {
    private int mapId;
    private byte mapScale;
    private Vec4b[] mapVisiblePlayersVec4b;
    private int mapMinX;
    private int mapMinY;
    private int mapMaxX;
    private int mapMaxY;
    private byte[] mapDataBytes;

    public S34PacketMaps() {
    }

    public S34PacketMaps(int n, byte by, Collection<Vec4b> collection, byte[] byArray, int n2, int n3, int n4, int n5) {
        this.mapId = n;
        this.mapScale = by;
        this.mapVisiblePlayersVec4b = collection.toArray(new Vec4b[collection.size()]);
        this.mapMinX = n2;
        this.mapMinY = n3;
        this.mapMaxX = n4;
        this.mapMaxY = n5;
        this.mapDataBytes = new byte[n4 * n5];
        for (\u2603 = 0; \u2603 < n4; ++\u2603) {
            for (\u2603 = 0; \u2603 < n5; ++\u2603) {
                this.mapDataBytes[\u2603 + \u2603 * n4] = byArray[n2 + \u2603 + (n3 + \u2603) * 128];
            }
        }
    }

    @Override
    public void readPacketData(PacketBuffer packetBuffer2) throws IOException {
        PacketBuffer packetBuffer2;
        this.mapId = packetBuffer2.readVarIntFromBuffer();
        this.mapScale = packetBuffer2.readByte();
        this.mapVisiblePlayersVec4b = new Vec4b[packetBuffer2.readVarIntFromBuffer()];
        for (int i = 0; i < this.mapVisiblePlayersVec4b.length; ++i) {
            short s = packetBuffer2.readByte();
            this.mapVisiblePlayersVec4b[i] = new Vec4b((byte)(s >> 4 & 0xF), packetBuffer2.readByte(), packetBuffer2.readByte(), (byte)(s & 0xF));
        }
        this.mapMaxX = packetBuffer2.readUnsignedByte();
        if (this.mapMaxX > 0) {
            this.mapMaxY = packetBuffer2.readUnsignedByte();
            this.mapMinX = packetBuffer2.readUnsignedByte();
            this.mapMinY = packetBuffer2.readUnsignedByte();
            this.mapDataBytes = packetBuffer2.readByteArray();
        }
    }

    @Override
    public void writePacketData(PacketBuffer packetBuffer2) throws IOException {
        PacketBuffer packetBuffer2;
        packetBuffer2.writeVarIntToBuffer(this.mapId);
        packetBuffer2.writeByte(this.mapScale);
        packetBuffer2.writeVarIntToBuffer(this.mapVisiblePlayersVec4b.length);
        for (Vec4b vec4b : this.mapVisiblePlayersVec4b) {
            packetBuffer2.writeByte((vec4b.func_176110_a() & 0xF) << 4 | vec4b.func_176111_d() & 0xF);
            packetBuffer2.writeByte(vec4b.func_176112_b());
            packetBuffer2.writeByte(vec4b.func_176113_c());
        }
        packetBuffer2.writeByte(this.mapMaxX);
        if (this.mapMaxX > 0) {
            packetBuffer2.writeByte(this.mapMaxY);
            packetBuffer2.writeByte(this.mapMinX);
            packetBuffer2.writeByte(this.mapMinY);
            packetBuffer2.writeByteArray(this.mapDataBytes);
        }
    }

    @Override
    public void processPacket(INetHandlerPlayClient iNetHandlerPlayClient) {
        iNetHandlerPlayClient.handleMaps(this);
    }

    public int getMapId() {
        return this.mapId;
    }

    public void setMapdataTo(MapData mapData) {
        int n;
        mapData.scale = this.mapScale;
        mapData.mapDecorations.clear();
        for (n = 0; n < this.mapVisiblePlayersVec4b.length; ++n) {
            Vec4b vec4b = this.mapVisiblePlayersVec4b[n];
            mapData.mapDecorations.put("icon-" + n, vec4b);
        }
        for (n = 0; n < this.mapMaxX; ++n) {
            for (\u2603 = 0; \u2603 < this.mapMaxY; ++\u2603) {
                mapData.colors[this.mapMinX + n + (this.mapMinY + \u2603) * 128] = this.mapDataBytes[n + \u2603 * this.mapMaxX];
            }
        }
    }
}

