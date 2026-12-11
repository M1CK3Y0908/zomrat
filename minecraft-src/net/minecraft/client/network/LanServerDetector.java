/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.google.common.collect.Lists
 *  org.apache.logging.log4j.LogManager
 *  org.apache.logging.log4j.Logger
 */
package net.minecraft.client.network;

import com.google.common.collect.Lists;
import java.io.IOException;
import java.net.DatagramPacket;
import java.net.InetAddress;
import java.net.MulticastSocket;
import java.net.SocketTimeoutException;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ThreadLanServerPing;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class LanServerDetector {
    private static final AtomicInteger field_148551_a = new AtomicInteger(0);
    private static final Logger logger = LogManager.getLogger();

    public static class ThreadLanServerFind
    extends Thread {
        private final LanServerList localServerList;
        private final InetAddress broadcastAddress;
        private final MulticastSocket socket;

        public ThreadLanServerFind(LanServerList lanServerList) throws IOException {
            super("LanServerDetector #" + field_148551_a.incrementAndGet());
            this.localServerList = lanServerList;
            this.setDaemon(true);
            this.socket = new MulticastSocket(4445);
            this.broadcastAddress = InetAddress.getByName("224.0.2.60");
            this.socket.setSoTimeout(5000);
            this.socket.joinGroup(this.broadcastAddress);
        }

        @Override
        public void run() {
            byte[] byArray = new byte[1024];
            while (!this.isInterrupted()) {
                DatagramPacket datagramPacket = new DatagramPacket(byArray, byArray.length);
                try {
                    this.socket.receive(datagramPacket);
                }
                catch (SocketTimeoutException \u26032) {
                    continue;
                }
                catch (IOException \u26033) {
                    logger.error("Couldn't ping server", (Throwable)\u26033);
                    break;
                }
                String \u26034 = new String(datagramPacket.getData(), datagramPacket.getOffset(), datagramPacket.getLength());
                logger.debug(datagramPacket.getAddress() + ": " + \u26034);
                this.localServerList.func_77551_a(\u26034, datagramPacket.getAddress());
            }
            try {
                this.socket.leaveGroup(this.broadcastAddress);
            }
            catch (IOException iOException) {
                // empty catch block
            }
            this.socket.close();
        }
    }

    public static class LanServer {
        private String lanServerMotd;
        private String lanServerIpPort;
        private long timeLastSeen;

        public LanServer(String string, String string2) {
            this.lanServerMotd = string;
            this.lanServerIpPort = string2;
            this.timeLastSeen = Minecraft.getSystemTime();
        }

        public String getServerMotd() {
            return this.lanServerMotd;
        }

        public String getServerIpPort() {
            return this.lanServerIpPort;
        }

        public void updateLastSeen() {
            this.timeLastSeen = Minecraft.getSystemTime();
        }
    }

    public static class LanServerList {
        private List<LanServer> listOfLanServers = Lists.newArrayList();
        boolean wasUpdated;

        public synchronized boolean getWasUpdated() {
            return this.wasUpdated;
        }

        public synchronized void setWasNotUpdated() {
            this.wasUpdated = false;
        }

        public synchronized List<LanServer> getLanServers() {
            return Collections.unmodifiableList(this.listOfLanServers);
        }

        public synchronized void func_77551_a(String string, InetAddress inetAddress) {
            String string2 = ThreadLanServerPing.getMotdFromPingResponse(string);
            \u2603 = ThreadLanServerPing.getAdFromPingResponse(string);
            if (\u2603 == null) {
                return;
            }
            \u2603 = inetAddress.getHostAddress() + ":" + \u2603;
            boolean \u26032 = false;
            for (LanServer lanServer : this.listOfLanServers) {
                if (!lanServer.getServerIpPort().equals(\u2603)) continue;
                lanServer.updateLastSeen();
                \u26032 = true;
                break;
            }
            if (!\u26032) {
                this.listOfLanServers.add(new LanServer(string2, \u2603));
                this.wasUpdated = true;
            }
        }
    }
}

