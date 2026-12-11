/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  io.netty.buffer.ByteBuf
 *  io.netty.channel.ChannelHandlerContext
 *  io.netty.handler.codec.MessageToByteEncoder
 */
package net.minecraft.util;

import io.netty.buffer.ByteBuf;
import io.netty.channel.ChannelHandlerContext;
import io.netty.handler.codec.MessageToByteEncoder;
import net.minecraft.network.PacketBuffer;

public class MessageSerializer2
extends MessageToByteEncoder<ByteBuf> {
    protected void encode(ChannelHandlerContext channelHandlerContext, ByteBuf byteBuf, ByteBuf byteBuf2) throws Exception {
        int n = byteBuf.readableBytes();
        \u2603 = PacketBuffer.getVarIntSize(n);
        if (\u2603 > 3) {
            throw new IllegalArgumentException("unable to fit " + n + " into " + 3);
        }
        PacketBuffer \u26032 = new PacketBuffer(byteBuf2);
        \u26032.ensureWritable(\u2603 + n);
        \u26032.writeVarIntToBuffer(n);
        \u26032.writeBytes(byteBuf, byteBuf.readerIndex(), n);
    }

    protected /* synthetic */ void encode(ChannelHandlerContext channelHandlerContext, Object object, ByteBuf byteBuf) throws Exception {
        this.encode(channelHandlerContext, (ByteBuf)object, byteBuf);
    }
}

