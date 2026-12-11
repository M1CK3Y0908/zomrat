/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  io.netty.buffer.ByteBuf
 *  io.netty.channel.ChannelHandlerContext
 *  io.netty.handler.codec.ByteToMessageDecoder
 *  org.apache.logging.log4j.LogManager
 *  org.apache.logging.log4j.Logger
 *  org.apache.logging.log4j.Marker
 *  org.apache.logging.log4j.MarkerManager
 */
package net.minecraft.util;

import io.netty.buffer.ByteBuf;
import io.netty.channel.ChannelHandlerContext;
import io.netty.handler.codec.ByteToMessageDecoder;
import java.io.IOException;
import java.util.List;
import net.minecraft.network.EnumConnectionState;
import net.minecraft.network.EnumPacketDirection;
import net.minecraft.network.NetworkManager;
import net.minecraft.network.Packet;
import net.minecraft.network.PacketBuffer;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.apache.logging.log4j.Marker;
import org.apache.logging.log4j.MarkerManager;

public class MessageDeserializer
extends ByteToMessageDecoder {
    private static final Logger logger = LogManager.getLogger();
    private static final Marker RECEIVED_PACKET_MARKER = MarkerManager.getMarker((String)"PACKET_RECEIVED", (Marker)NetworkManager.logMarkerPackets);
    private final EnumPacketDirection direction;

    public MessageDeserializer(EnumPacketDirection enumPacketDirection) {
        this.direction = enumPacketDirection;
    }

    protected void decode(ChannelHandlerContext channelHandlerContext, ByteBuf byteBuf, List<Object> list) throws Exception {
        if (byteBuf.readableBytes() == 0) {
            return;
        }
        PacketBuffer packetBuffer = new PacketBuffer(byteBuf);
        int \u26032 = packetBuffer.readVarIntFromBuffer();
        Packet \u26033 = ((EnumConnectionState)((Object)channelHandlerContext.channel().attr(NetworkManager.attrKeyConnectionState).get())).getPacket(this.direction, \u26032);
        if (\u26033 == null) {
            throw new IOException("Bad packet id " + \u26032);
        }
        \u26033.readPacketData(packetBuffer);
        if (packetBuffer.readableBytes() > 0) {
            throw new IOException("Packet " + ((EnumConnectionState)((Object)channelHandlerContext.channel().attr(NetworkManager.attrKeyConnectionState).get())).getId() + "/" + \u26032 + " (" + \u26033.getClass().getSimpleName() + ") was larger than I expected, found " + packetBuffer.readableBytes() + " bytes extra whilst reading packet " + \u26032);
        }
        list.add(\u26033);
        if (logger.isDebugEnabled()) {
            logger.debug(RECEIVED_PACKET_MARKER, " IN: [{}:{}] {}", new Object[]{channelHandlerContext.channel().attr(NetworkManager.attrKeyConnectionState).get(), \u26032, \u26033.getClass().getName()});
        }
    }
}

