/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.google.common.base.Charsets
 *  com.google.common.base.Splitter
 *  com.google.common.collect.Iterables
 *  com.google.common.collect.Lists
 *  com.mojang.authlib.GameProfile
 *  io.netty.bootstrap.Bootstrap
 *  io.netty.buffer.ByteBuf
 *  io.netty.buffer.Unpooled
 *  io.netty.channel.Channel
 *  io.netty.channel.ChannelException
 *  io.netty.channel.ChannelFutureListener
 *  io.netty.channel.ChannelHandler
 *  io.netty.channel.ChannelHandlerContext
 *  io.netty.channel.ChannelInitializer
 *  io.netty.channel.ChannelOption
 *  io.netty.channel.EventLoopGroup
 *  io.netty.channel.SimpleChannelInboundHandler
 *  io.netty.channel.socket.nio.NioSocketChannel
 *  io.netty.util.concurrent.GenericFutureListener
 *  org.apache.commons.lang3.ArrayUtils
 *  org.apache.logging.log4j.LogManager
 *  org.apache.logging.log4j.Logger
 */
package net.minecraft.client.network;

import com.google.common.base.Charsets;
import com.google.common.base.Splitter;
import com.google.common.collect.Iterables;
import com.google.common.collect.Lists;
import com.mojang.authlib.GameProfile;
import io.netty.bootstrap.Bootstrap;
import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;
import io.netty.channel.Channel;
import io.netty.channel.ChannelException;
import io.netty.channel.ChannelFutureListener;
import io.netty.channel.ChannelHandler;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.ChannelInitializer;
import io.netty.channel.ChannelOption;
import io.netty.channel.EventLoopGroup;
import io.netty.channel.SimpleChannelInboundHandler;
import io.netty.channel.socket.nio.NioSocketChannel;
import io.netty.util.concurrent.GenericFutureListener;
import java.net.InetAddress;
import java.net.UnknownHostException;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ServerAddress;
import net.minecraft.client.multiplayer.ServerData;
import net.minecraft.network.EnumConnectionState;
import net.minecraft.network.NetworkManager;
import net.minecraft.network.ServerStatusResponse;
import net.minecraft.network.handshake.client.C00Handshake;
import net.minecraft.network.status.INetHandlerStatusClient;
import net.minecraft.network.status.client.C00PacketServerQuery;
import net.minecraft.network.status.client.C01PacketPing;
import net.minecraft.network.status.server.S00PacketServerInfo;
import net.minecraft.network.status.server.S01PacketPong;
import net.minecraft.util.ChatComponentText;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.IChatComponent;
import net.minecraft.util.MathHelper;
import org.apache.commons.lang3.ArrayUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class OldServerPinger {
    private static final Splitter PING_RESPONSE_SPLITTER = Splitter.on((char)'\u0000').limit(6);
    private static final Logger logger = LogManager.getLogger();
    private final List<NetworkManager> pingDestinations = Collections.synchronizedList(Lists.newArrayList());

    public void ping(final ServerData serverData) throws UnknownHostException {
        ServerAddress serverAddress = ServerAddress.fromString(serverData.serverIP);
        final NetworkManager \u26032 = NetworkManager.createNetworkManagerAndConnect(InetAddress.getByName(serverAddress.getIP()), serverAddress.getPort(), false);
        this.pingDestinations.add(\u26032);
        serverData.serverMOTD = "Pinging...";
        serverData.pingToServer = -1L;
        serverData.playerList = null;
        \u26032.setNetHandler(new INetHandlerStatusClient(){
            private boolean field_147403_d = false;
            private boolean field_183009_e = false;
            private long field_175092_e = 0L;

            @Override
            public void handleServerInfo(S00PacketServerInfo s00PacketServerInfo) {
                CharSequence charSequence;
                if (this.field_183009_e) {
                    \u26032.closeChannel(new ChatComponentText("Received unrequested status"));
                    return;
                }
                this.field_183009_e = true;
                ServerStatusResponse serverStatusResponse = s00PacketServerInfo.getResponse();
                serverData.serverMOTD = serverStatusResponse.getServerDescription() != null ? serverStatusResponse.getServerDescription().getFormattedText() : "";
                if (serverStatusResponse.getProtocolVersionInfo() != null) {
                    serverData.gameVersion = serverStatusResponse.getProtocolVersionInfo().getName();
                    serverData.version = serverStatusResponse.getProtocolVersionInfo().getProtocol();
                } else {
                    serverData.gameVersion = "Old";
                    serverData.version = 0;
                }
                if (serverStatusResponse.getPlayerCountData() != null) {
                    serverData.populationInfo = (Object)((Object)EnumChatFormatting.GRAY) + "" + serverStatusResponse.getPlayerCountData().getOnlinePlayerCount() + "" + (Object)((Object)EnumChatFormatting.DARK_GRAY) + "/" + (Object)((Object)EnumChatFormatting.GRAY) + serverStatusResponse.getPlayerCountData().getMaxPlayers();
                    if (ArrayUtils.isNotEmpty((Object[])serverStatusResponse.getPlayerCountData().getPlayers())) {
                        charSequence = new StringBuilder();
                        for (GameProfile gameProfile : serverStatusResponse.getPlayerCountData().getPlayers()) {
                            if (((StringBuilder)charSequence).length() > 0) {
                                ((StringBuilder)charSequence).append("\n");
                            }
                            ((StringBuilder)charSequence).append(gameProfile.getName());
                        }
                        if (serverStatusResponse.getPlayerCountData().getPlayers().length < serverStatusResponse.getPlayerCountData().getOnlinePlayerCount()) {
                            if (((StringBuilder)charSequence).length() > 0) {
                                ((StringBuilder)charSequence).append("\n");
                            }
                            ((StringBuilder)charSequence).append("... and ").append(serverStatusResponse.getPlayerCountData().getOnlinePlayerCount() - serverStatusResponse.getPlayerCountData().getPlayers().length).append(" more ...");
                        }
                        serverData.playerList = ((StringBuilder)charSequence).toString();
                    }
                } else {
                    serverData.populationInfo = (Object)((Object)EnumChatFormatting.DARK_GRAY) + "???";
                }
                if (serverStatusResponse.getFavicon() != null) {
                    charSequence = serverStatusResponse.getFavicon();
                    if (((String)charSequence).startsWith("data:image/png;base64,")) {
                        serverData.setBase64EncodedIconData(((String)charSequence).substring("data:image/png;base64,".length()));
                    } else {
                        logger.error("Invalid server icon (unknown format)");
                    }
                } else {
                    serverData.setBase64EncodedIconData(null);
                }
                this.field_175092_e = Minecraft.getSystemTime();
                \u26032.sendPacket(new C01PacketPing(this.field_175092_e));
                this.field_147403_d = true;
            }

            @Override
            public void handlePong(S01PacketPong s01PacketPong) {
                long l = this.field_175092_e;
                \u2603 = Minecraft.getSystemTime();
                serverData.pingToServer = \u2603 - l;
                \u26032.closeChannel(new ChatComponentText("Finished"));
            }

            @Override
            public void onDisconnect(IChatComponent iChatComponent) {
                if (!this.field_147403_d) {
                    logger.error("Can't ping " + serverData.serverIP + ": " + iChatComponent.getUnformattedText());
                    serverData.serverMOTD = (Object)((Object)EnumChatFormatting.DARK_RED) + "Can't connect to server.";
                    serverData.populationInfo = "";
                    OldServerPinger.this.tryCompatibilityPing(serverData);
                }
            }
        });
        try {
            \u26032.sendPacket(new C00Handshake(47, serverAddress.getIP(), serverAddress.getPort(), EnumConnectionState.STATUS));
            \u26032.sendPacket(new C00PacketServerQuery());
        }
        catch (Throwable \u26033) {
            logger.error((Object)\u26033);
        }
    }

    private void tryCompatibilityPing(final ServerData serverData) {
        final ServerAddress serverAddress = ServerAddress.fromString(serverData.serverIP);
        ((Bootstrap)((Bootstrap)((Bootstrap)new Bootstrap().group((EventLoopGroup)NetworkManager.CLIENT_NIO_EVENTLOOP.getValue())).handler((ChannelHandler)new ChannelInitializer<Channel>(){

            protected void initChannel(Channel channel) throws Exception {
                try {
                    channel.config().setOption(ChannelOption.TCP_NODELAY, (Object)true);
                }
                catch (ChannelException channelException) {
                    // empty catch block
                }
                channel.pipeline().addLast(new ChannelHandler[]{new SimpleChannelInboundHandler<ByteBuf>(){

                    /*
                     * WARNING - Removed try catching itself - possible behaviour change.
                     */
                    public void channelActive(ChannelHandlerContext channelHandlerContext) throws Exception {
                        super.channelActive(channelHandlerContext);
                        ByteBuf byteBuf = Unpooled.buffer();
                        try {
                            byteBuf.writeByte(254);
                            byteBuf.writeByte(1);
                            byteBuf.writeByte(250);
                            char[] \u26032 = "MC|PingHost".toCharArray();
                            byteBuf.writeShort(\u26032.length);
                            for (char c : \u26032) {
                                byteBuf.writeChar((int)c);
                            }
                            byteBuf.writeShort(7 + 2 * serverAddress.getIP().length());
                            byteBuf.writeByte(127);
                            \u26032 = serverAddress.getIP().toCharArray();
                            byteBuf.writeShort(\u26032.length);
                            for (char c : \u26032) {
                                byteBuf.writeChar((int)c);
                            }
                            byteBuf.writeInt(serverAddress.getPort());
                            channelHandlerContext.channel().writeAndFlush((Object)byteBuf).addListener((GenericFutureListener)ChannelFutureListener.CLOSE_ON_FAILURE);
                        }
                        finally {
                            byteBuf.release();
                        }
                    }

                    protected void channelRead0(ChannelHandlerContext channelHandlerContext, ByteBuf byteBuf) throws Exception {
                        short s = byteBuf.readUnsignedByte();
                        if (s == 255) {
                            String string = new String(byteBuf.readBytes(byteBuf.readShort() * 2).array(), Charsets.UTF_16BE);
                            String[] \u26032 = (String[])Iterables.toArray((Iterable)PING_RESPONSE_SPLITTER.split((CharSequence)string), String.class);
                            if ("\u00a71".equals(\u26032[0])) {
                                int n = MathHelper.parseIntWithDefault(\u26032[1], 0);
                                String \u26033 = \u26032[2];
                                String \u26034 = \u26032[3];
                                \u2603 = MathHelper.parseIntWithDefault(\u26032[4], -1);
                                \u2603 = MathHelper.parseIntWithDefault(\u26032[5], -1);
                                serverData.version = -1;
                                serverData.gameVersion = \u26033;
                                serverData.serverMOTD = \u26034;
                                serverData.populationInfo = (Object)((Object)EnumChatFormatting.GRAY) + "" + \u2603 + "" + (Object)((Object)EnumChatFormatting.DARK_GRAY) + "/" + (Object)((Object)EnumChatFormatting.GRAY) + \u2603;
                            }
                        }
                        channelHandlerContext.close();
                    }

                    public void exceptionCaught(ChannelHandlerContext channelHandlerContext, Throwable throwable) throws Exception {
                        channelHandlerContext.close();
                    }

                    protected /* synthetic */ void channelRead0(ChannelHandlerContext channelHandlerContext, Object object) throws Exception {
                        this.channelRead0(channelHandlerContext, (ByteBuf)object);
                    }
                }});
            }
        })).channel(NioSocketChannel.class)).connect(serverAddress.getIP(), serverAddress.getPort());
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    public void pingPendingNetworks() {
        List<NetworkManager> list = this.pingDestinations;
        synchronized (list) {
            Iterator<NetworkManager> iterator = this.pingDestinations.iterator();
            while (iterator.hasNext()) {
                NetworkManager networkManager = iterator.next();
                if (networkManager.isChannelOpen()) {
                    networkManager.processReceivedPackets();
                    continue;
                }
                iterator.remove();
                networkManager.checkDisconnected();
            }
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    public void clearPendingNetworks() {
        List<NetworkManager> list = this.pingDestinations;
        synchronized (list) {
            Iterator<NetworkManager> iterator = this.pingDestinations.iterator();
            while (iterator.hasNext()) {
                NetworkManager networkManager = iterator.next();
                if (!networkManager.isChannelOpen()) continue;
                iterator.remove();
                networkManager.closeChannel(new ChatComponentText("Cancelled"));
            }
        }
    }
}

