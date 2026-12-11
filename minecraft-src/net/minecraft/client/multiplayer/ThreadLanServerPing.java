/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.apache.logging.log4j.LogManager
 *  org.apache.logging.log4j.Logger
 */
package net.minecraft.client.multiplayer;

import java.io.IOException;
import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.InetAddress;
import java.util.concurrent.atomic.AtomicInteger;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class ThreadLanServerPing
extends Thread {
    private static final AtomicInteger field_148658_a = new AtomicInteger(0);
    private static final Logger logger = LogManager.getLogger();
    private final String motd;
    private final DatagramSocket socket;
    private boolean isStopping = true;
    private final String address;

    public ThreadLanServerPing(String string, String string2) throws IOException {
        super("LanServerPinger #" + field_148658_a.incrementAndGet());
        this.motd = string;
        this.address = string2;
        this.setDaemon(true);
        this.socket = new DatagramSocket();
    }

    @Override
    public void run() {
        String string = ThreadLanServerPing.getPingResponse(this.motd, this.address);
        byte[] \u26032 = string.getBytes();
        while (!this.isInterrupted() && this.isStopping) {
            try {
                InetAddress inetAddress = InetAddress.getByName("224.0.2.60");
                DatagramPacket \u26033 = new DatagramPacket(\u26032, \u26032.length, inetAddress, 4445);
                this.socket.send(\u26033);
            }
            catch (IOException iOException) {
                logger.warn("LanServerPinger: " + iOException.getMessage());
                break;
            }
            try {
                ThreadLanServerPing.sleep(1500L);
            }
            catch (InterruptedException interruptedException) {}
        }
    }

    @Override
    public void interrupt() {
        super.interrupt();
        this.isStopping = false;
    }

    public static String getPingResponse(String string, String string2) {
        return "[MOTD]" + string + "[/MOTD][AD]" + string2 + "[/AD]";
    }

    public static String getMotdFromPingResponse(String string) {
        int n = string.indexOf("[MOTD]");
        if (n < 0) {
            return "missing no";
        }
        \u2603 = string.indexOf("[/MOTD]", n + "[MOTD]".length());
        if (\u2603 < n) {
            return "missing no";
        }
        return string.substring(n + "[MOTD]".length(), \u2603);
    }

    public static String getAdFromPingResponse(String string) {
        int n = string.indexOf("[/MOTD]");
        if (n < 0) {
            return null;
        }
        \u2603 = string.indexOf("[/MOTD]", n + "[/MOTD]".length());
        if (\u2603 >= 0) {
            return null;
        }
        \u2603 = string.indexOf("[AD]", n + "[/MOTD]".length());
        if (\u2603 < 0) {
            return null;
        }
        \u2603 = string.indexOf("[/AD]", \u2603 + "[AD]".length());
        if (\u2603 < \u2603) {
            return null;
        }
        return string.substring(\u2603 + "[AD]".length(), \u2603);
    }
}

