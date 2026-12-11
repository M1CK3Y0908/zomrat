/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.google.common.collect.Lists
 */
package net.minecraft.network.play.server;

import com.google.common.collect.Lists;
import java.io.IOException;
import java.util.List;
import net.minecraft.network.Packet;
import net.minecraft.network.PacketBuffer;
import net.minecraft.network.play.INetHandlerPlayClient;
import net.minecraft.util.BlockPos;
import net.minecraft.util.Vec3;

public class S27PacketExplosion
implements Packet<INetHandlerPlayClient> {
    private double posX;
    private double posY;
    private double posZ;
    private float strength;
    private List<BlockPos> affectedBlockPositions;
    private float field_149152_f;
    private float field_149153_g;
    private float field_149159_h;

    public S27PacketExplosion() {
    }

    public S27PacketExplosion(double d, double d2, double d3, float f, List<BlockPos> list, Vec3 vec3) {
        this.posX = d;
        this.posY = d2;
        this.posZ = d3;
        this.strength = f;
        this.affectedBlockPositions = Lists.newArrayList(list);
        if (vec3 != null) {
            this.field_149152_f = (float)vec3.xCoord;
            this.field_149153_g = (float)vec3.yCoord;
            this.field_149159_h = (float)vec3.zCoord;
        }
    }

    @Override
    public void readPacketData(PacketBuffer packetBuffer) throws IOException {
        this.posX = packetBuffer.readFloat();
        this.posY = packetBuffer.readFloat();
        this.posZ = packetBuffer.readFloat();
        this.strength = packetBuffer.readFloat();
        int n = packetBuffer.readInt();
        this.affectedBlockPositions = Lists.newArrayListWithCapacity((int)n);
        \u2603 = (int)this.posX;
        \u2603 = (int)this.posY;
        \u2603 = (int)this.posZ;
        for (\u2603 = 0; \u2603 < n; ++\u2603) {
            \u2603 = packetBuffer.readByte() + \u2603;
            \u2603 = packetBuffer.readByte() + \u2603;
            \u2603 = packetBuffer.readByte() + \u2603;
            this.affectedBlockPositions.add(new BlockPos(\u2603, \u2603, \u2603));
        }
        this.field_149152_f = packetBuffer.readFloat();
        this.field_149153_g = packetBuffer.readFloat();
        this.field_149159_h = packetBuffer.readFloat();
    }

    @Override
    public void writePacketData(PacketBuffer packetBuffer2) throws IOException {
        PacketBuffer packetBuffer2;
        packetBuffer2.writeFloat((float)this.posX);
        packetBuffer2.writeFloat((float)this.posY);
        packetBuffer2.writeFloat((float)this.posZ);
        packetBuffer2.writeFloat(this.strength);
        packetBuffer2.writeInt(this.affectedBlockPositions.size());
        int n = (int)this.posX;
        \u2603 = (int)this.posY;
        \u2603 = (int)this.posZ;
        for (BlockPos blockPos : this.affectedBlockPositions) {
            int n2 = blockPos.getX() - n;
            \u2603 = blockPos.getY() - \u2603;
            \u2603 = blockPos.getZ() - \u2603;
            packetBuffer2.writeByte(n2);
            packetBuffer2.writeByte(\u2603);
            packetBuffer2.writeByte(\u2603);
        }
        packetBuffer2.writeFloat(this.field_149152_f);
        packetBuffer2.writeFloat(this.field_149153_g);
        packetBuffer2.writeFloat(this.field_149159_h);
    }

    @Override
    public void processPacket(INetHandlerPlayClient iNetHandlerPlayClient) {
        iNetHandlerPlayClient.handleExplosion(this);
    }

    public float func_149149_c() {
        return this.field_149152_f;
    }

    public float func_149144_d() {
        return this.field_149153_g;
    }

    public float func_149147_e() {
        return this.field_149159_h;
    }

    public double getX() {
        return this.posX;
    }

    public double getY() {
        return this.posY;
    }

    public double getZ() {
        return this.posZ;
    }

    public float getStrength() {
        return this.strength;
    }

    public List<BlockPos> getAffectedBlockPositions() {
        return this.affectedBlockPositions;
    }
}

