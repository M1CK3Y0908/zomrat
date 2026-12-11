/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  io.netty.buffer.ByteBuf
 *  io.netty.buffer.Unpooled
 *  io.netty.channel.ChannelHandlerContext
 *  io.netty.handler.codec.ByteToMessageDecoder
 *  io.netty.handler.codec.DecoderException
 */
package net.minecraft.network;

import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;
import io.netty.channel.ChannelHandlerContext;
import io.netty.handler.codec.ByteToMessageDecoder;
import io.netty.handler.codec.DecoderException;
import java.util.List;
import java.util.zip.Inflater;
import net.minecraft.network.PacketBuffer;

public class NettyCompressionDecoder
extends ByteToMessageDecoder {
    private final Inflater inflater;
    private int treshold;

    public NettyCompressionDecoder(int n) {
        this.treshold = n;
        this.inflater = new Inflater();
    }

    protected void decode(ChannelHandlerContext channelHandlerContext, ByteBuf byteBuf, List<Object> list) throws Exception {
        if (byteBuf.readableBytes() == 0) {
            return;
        }
        PacketBuffer packetBuffer = new PacketBuffer(byteBuf);
        int \u26032 = packetBuffer.readVarIntFromBuffer();
        if (\u26032 == 0) {
            list.add(packetBuffer.readBytes(packetBuffer.readableBytes()));
        } else {
            if (\u26032 < this.treshold) {
                throw new DecoderException("Badly compressed packet - size of " + \u26032 + " is below server threshold of " + this.treshold);
            }
            if (\u26032 > 0x200000) {
                throw new DecoderException("Badly compressed packet - size of " + \u26032 + " is larger than protocol maximum of " + 0x200000);
            }
            byte[] byArray = new byte[packetBuffer.readableBytes()];
            packetBuffer.readBytes(byArray);
            this.inflater.setInput(byArray);
            \u2603 = new byte[\u26032];
            this.inflater.inflate(\u2603);
            list.add(Unpooled.wrappedBuffer((byte[])\u2603));
            this.inflater.reset();
        }
    }

    public void setCompressionTreshold(int n) {
        this.treshold = n;
    }
}

