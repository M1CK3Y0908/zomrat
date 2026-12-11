/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.google.common.base.Charsets
 *  io.netty.buffer.ByteBuf
 *  io.netty.buffer.Unpooled
 *  io.netty.channel.ChannelFutureListener
 *  io.netty.channel.ChannelHandlerContext
 *  io.netty.channel.ChannelInboundHandlerAdapter
 *  io.netty.util.concurrent.GenericFutureListener
 *  org.apache.logging.log4j.LogManager
 *  org.apache.logging.log4j.Logger
 */
package net.minecraft.network;

import com.google.common.base.Charsets;
import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;
import io.netty.channel.ChannelFutureListener;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.ChannelInboundHandlerAdapter;
import io.netty.util.concurrent.GenericFutureListener;
import java.net.InetSocketAddress;
import net.minecraft.network.NetworkSystem;
import net.minecraft.server.MinecraftServer;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class PingResponseHandler
extends ChannelInboundHandlerAdapter {
    private static final Logger logger = LogManager.getLogger();
    private NetworkSystem networkSystem;

    public PingResponseHandler(NetworkSystem networkSystem) {
        this.networkSystem = networkSystem;
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    public void channelRead(ChannelHandlerContext channelHandlerContext, Object object) throws Exception {
        ByteBuf byteBuf = (ByteBuf)object;
        byteBuf.markReaderIndex();
        boolean \u26032 = true;
        try {
            if (byteBuf.readUnsignedByte() != 254) {
                return;
            }
            InetSocketAddress inetSocketAddress = (InetSocketAddress)channelHandlerContext.channel().remoteAddress();
            MinecraftServer \u26033 = this.networkSystem.getServer();
            int \u26034 = byteBuf.readableBytes();
            switch (\u26034) {
                case 0: {
                    logger.debug("Ping: (<1.3.x) from {}:{}", new Object[]{inetSocketAddress.getAddress(), inetSocketAddress.getPort()});
                    String string = String.format("%s\u00a7%d\u00a7%d", \u26033.getMOTD(), \u26033.getCurrentPlayerCount(), \u26033.getMaxPlayers());
                    this.writeAndFlush(channelHandlerContext, this.getStringBuffer(string));
                    break;
                }
                case 1: {
                    if (byteBuf.readUnsignedByte() != 1) {
                        return;
                    }
                    logger.debug("Ping: (1.4-1.5.x) from {}:{}", new Object[]{inetSocketAddress.getAddress(), inetSocketAddress.getPort()});
                    String \u26035 = String.format("\u00a71\u0000%d\u0000%s\u0000%s\u0000%d\u0000%d", 127, \u26033.getMinecraftVersion(), \u26033.getMOTD(), \u26033.getCurrentPlayerCount(), \u26033.getMaxPlayers());
                    this.writeAndFlush(channelHandlerContext, this.getStringBuffer(\u26035));
                    break;
                }
                default: {
                    boolean \u26036 = byteBuf.readUnsignedByte() == 1;
                    \u26036 &= byteBuf.readUnsignedByte() == 250;
                    \u26036 &= "MC|PingHost".equals(new String(byteBuf.readBytes(byteBuf.readShort() * 2).array(), Charsets.UTF_16BE));
                    int \u26037 = byteBuf.readUnsignedShort();
                    \u26036 &= byteBuf.readUnsignedByte() >= 73;
                    \u26036 &= 3 + byteBuf.readBytes(byteBuf.readShort() * 2).array().length + 4 == \u26037;
                    \u26036 &= byteBuf.readInt() <= 65535;
                    if (!(\u26036 &= byteBuf.readableBytes() == 0)) {
                        return;
                    }
                    logger.debug("Ping: (1.6) from {}:{}", new Object[]{inetSocketAddress.getAddress(), inetSocketAddress.getPort()});
                    String \u26038 = String.format("\u00a71\u0000%d\u0000%s\u0000%s\u0000%d\u0000%d", 127, \u26033.getMinecraftVersion(), \u26033.getMOTD(), \u26033.getCurrentPlayerCount(), \u26033.getMaxPlayers());
                    \u2603 = this.getStringBuffer(\u26038);
                    try {
                        this.writeAndFlush(channelHandlerContext, \u2603);
                        break;
                    }
                    finally {
                        \u2603.release();
                    }
                }
            }
            byteBuf.release();
            \u26032 = false;
        }
        catch (RuntimeException runtimeException) {
        }
        finally {
            if (\u26032) {
                byteBuf.resetReaderIndex();
                channelHandlerContext.channel().pipeline().remove("legacy_query");
                channelHandlerContext.fireChannelRead(object);
            }
        }
    }

    private void writeAndFlush(ChannelHandlerContext channelHandlerContext, ByteBuf byteBuf) {
        channelHandlerContext.pipeline().firstContext().writeAndFlush((Object)byteBuf).addListener((GenericFutureListener)ChannelFutureListener.CLOSE);
    }

    private ByteBuf getStringBuffer(String string) {
        ByteBuf byteBuf = Unpooled.buffer();
        byteBuf.writeByte(255);
        char[] \u26032 = string.toCharArray();
        byteBuf.writeShort(\u26032.length);
        for (char c : \u26032) {
            byteBuf.writeChar((int)c);
        }
        return byteBuf;
    }
}

