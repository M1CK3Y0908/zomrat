/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.client.multiplayer;

import java.net.IDN;
import java.util.Hashtable;
import javax.naming.directory.Attributes;
import javax.naming.directory.InitialDirContext;

public class ServerAddress {
    private final String ipAddress;
    private final int serverPort;

    private ServerAddress(String string, int n) {
        this.ipAddress = string;
        this.serverPort = n;
    }

    public String getIP() {
        return IDN.toASCII(this.ipAddress);
    }

    public int getPort() {
        return this.serverPort;
    }

    public static ServerAddress fromString(String string) {
        String string2;
        Object \u26032;
        if (string == null) {
            return null;
        }
        String[] \u26033 = string.split(":");
        if (string.startsWith("[") && (\u2603 = string.indexOf("]")) > 0) {
            String string3 = string.substring(1, \u2603);
            \u26032 = string.substring(\u2603 + 1).trim();
            if (\u26032.startsWith(":") && \u26032.length() > 0) {
                \u26032 = \u26032.substring(1);
                \u26033 = new String[]{string3, \u26032};
            } else {
                \u26033 = new String[]{string3};
            }
        }
        if (\u26033.length > 2) {
            \u26033 = new String[]{string};
        }
        string2 = \u26033[0];
        int n = n2 = \u26033.length > 1 ? ServerAddress.parseIntWithDefault(\u26033[1], 25565) : 25565;
        if (n2 == 25565) {
            \u26032 = ServerAddress.getServerAddress(string2);
            string2 = \u26032[0];
            int n2 = ServerAddress.parseIntWithDefault(\u26032[1], 25565);
        }
        return new ServerAddress(string2, n2);
    }

    private static String[] getServerAddress(String string) {
        try {
            \u2603 = "com.sun.jndi.dns.DnsContextFactory";
            Class.forName("com.sun.jndi.dns.DnsContextFactory");
            Hashtable<String, String> hashtable = new Hashtable<String, String>();
            hashtable.put("java.naming.factory.initial", "com.sun.jndi.dns.DnsContextFactory");
            hashtable.put("java.naming.provider.url", "dns:");
            hashtable.put("com.sun.jndi.dns.timeout.retries", "1");
            InitialDirContext \u26032 = new InitialDirContext(hashtable);
            Attributes \u26033 = \u26032.getAttributes("_minecraft._tcp." + string, new String[]{"SRV"});
            String[] \u26034 = \u26033.get("srv").get().toString().split(" ", 4);
            return new String[]{\u26034[3], \u26034[2]};
        }
        catch (Throwable throwable) {
            return new String[]{string, Integer.toString(25565)};
        }
    }

    private static int parseIntWithDefault(String string, int n) {
        try {
            return Integer.parseInt(string.trim());
        }
        catch (Exception exception) {
            return n;
        }
    }
}

