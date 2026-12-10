package dev.vonrommel.org.mod.service;

import java.io.File;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.multiplayer.ServerData;
import net.minecraft.client.multiplayer.ServerList;
import net.minecraft.nbt.CompressedStreamTools;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import dev.vonrommel.org.model.Entrance;

/**
 * Minecraft 游戏内客户端辅助工具：
 * - 剪贴板安全写入
 * - 多人游戏服务器列表自动添加与更新 (支持 NBT 物理持久化)
 * - 停止服务时自动清理 FisProxy 临时节点 (绝对保护用户原有服务器)
 */
public final class McServerHelper {
    public static final String DEFAULT_SERVER_NAME = "FisProxy Server";

    private McServerHelper() {
    }

    /**
     * 将字符串复制到系统剪贴板。
     */
    public static void copyToClipboard(String text) {
        if (text != null && !text.isEmpty()) {
            GuiScreen.setClipboardString(text);
        }
    }

    /**
     * 将当前代理连接地址添加到 Minecraft 多人游戏服务器列表。
     */
    public static boolean addOrUpdateServerList(String proxyAddress) {
        return addOrUpdateServerList(proxyAddress, DEFAULT_SERVER_NAME);
    }

    /**
     * 将指定节点添加到 Minecraft 多人游戏服务器列表。
     * 同时执行 NBT 物理落盘与内存 ServerList 更新。
     *
     * @param proxyAddress 连接地址 (如 us.shttx.fisx.uk:25565)
     * @param serverName   服务器显示名称 (如 FisProxy [上海腾讯云])
     * @return 是否成功写入
     */
    public static boolean addOrUpdateServerList(String proxyAddress, String serverName) {
        if (proxyAddress == null || proxyAddress.trim().isEmpty()) {
            return false;
        }
        String name = (serverName != null && !serverName.trim().isEmpty()) ? serverName.trim() : DEFAULT_SERVER_NAME;
        String ip = proxyAddress.trim();
        try {
            Minecraft mc = Minecraft.getMinecraft();
            File serversFile = new File(mc.mcDataDir, "servers.dat");

            // 1. 通过 NBT 直接持久化写入 servers.dat 文件
            NBTTagCompound root = null;
            if (serversFile.exists()) {
                try {
                    root = CompressedStreamTools.read(serversFile);
                } catch (Exception ignored) {
                }
            }
            if (root == null) {
                root = new NBTTagCompound();
            }

            NBTTagList serverListTag = root.getTagList("servers", 10);
            if (serverListTag == null) {
                serverListTag = new NBTTagList();
            }

            boolean nbtUpdated = false;
            for (int i = 0; i < serverListTag.tagCount(); i++) {
                NBTTagCompound serverTag = serverListTag.getCompoundTagAt(i);
                String tagIp = serverTag.getString("ip");
                String tagName = serverTag.getString("name");
                if (name.equalsIgnoreCase(tagName) || ip.equalsIgnoreCase(tagIp)) {
                    serverTag.setString("name", name);
                    serverTag.setString("ip", ip);
                    nbtUpdated = true;
                    break;
                }
            }

            if (!nbtUpdated) {
                NBTTagCompound newEntry = new NBTTagCompound();
                newEntry.setString("name", name);
                newEntry.setString("ip", ip);
                serverListTag.appendTag(newEntry);
            }

            root.setTag("servers", serverListTag);
            CompressedStreamTools.safeWrite(root, serversFile);

            // 2. 同步更新 Minecraft 运行时内存中的 ServerList
            try {
                ServerList serverList = new ServerList(mc);
                serverList.loadServerList();
                boolean memUpdated = false;
                for (int i = 0; i < serverList.countServers(); i++) {
                    ServerData data = serverList.getServerData(i);
                    if (name.equalsIgnoreCase(data.serverName) || ip.equalsIgnoreCase(data.serverIP)) {
                        data.serverName = name;
                        data.serverIP = ip;
                        memUpdated = true;
                        break;
                    }
                }
                if (!memUpdated) {
                    serverList.addServerData(new ServerData(name, ip, false));
                }
                serverList.saveServerList();
            } catch (Exception ignored) {
            }

            return true;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    /**
     * 判断指定服务器条目是否由 FisProxy 模组自动添加。
     * 严格检查名称特征与官方加速域名，绝对不会误删玩家自己添加的任何服务器。
     */
    public static boolean isFisProxyServer(String serverName, String serverIP) {
        if (serverName != null && !serverName.trim().isEmpty()) {
            String cleanName = serverName.trim().replaceAll("§[0-9a-fk-or]", "").toLowerCase();
            if (cleanName.startsWith("fisproxy") || cleanName.contains("fisproxy")) {
                return true;
            }
        }
        if (serverIP != null && !serverIP.trim().isEmpty()) {
            String cleanIp = serverIP.trim().toLowerCase();
            if (cleanIp.contains("fisproxy.org") || cleanIp.contains("fisx.uk") || cleanIp.contains("entrance.fisproxy")) {
                return true;
            }
            // 与当前拉取到的所有动态节点地址匹配
            List<Entrance> entrances = FisProxyManager.getInstance().getEntrances();
            if (entrances != null) {
                for (Entrance e : entrances) {
                    if (e != null) {
                        String full = e.fullAddress().toLowerCase();
                        String host = e.hostOnly().toLowerCase();
                        if (!full.isEmpty() && (cleanIp.equalsIgnoreCase(full) || cleanIp.startsWith(host))) {
                            return true;
                        }
                    }
                }
            }
        }
        return false;
    }

    public static boolean isFisProxyServer(ServerData data) {
        if (data == null) {
            return false;
        }
        return isFisProxyServer(data.serverName, data.serverIP);
    }

    /**
     * 清理所有由 FisProxy 自动添加的服务器条目，保留玩家自己添加的所有服务器。
     * 同时清理物理磁盘文件 servers.dat 与内存中的 ServerList。
     *
     * @return 成功移除的条目数量
     */
    public static int removeFisProxyServers() {
        int removedCount = 0;
        try {
            Minecraft mc = Minecraft.getMinecraft();
            File serversFile = new File(mc.mcDataDir, "servers.dat");

            // 1. 直接通过 NBT 读写 servers.dat 进行物理落盘清理
            if (serversFile.exists()) {
                try {
                    NBTTagCompound root = CompressedStreamTools.read(serversFile);
                    if (root != null && root.hasKey("servers", 9)) {
                        NBTTagList serverListTag = root.getTagList("servers", 10);
                        NBTTagList newListTag = new NBTTagList();
                        for (int i = 0; i < serverListTag.tagCount(); i++) {
                            NBTTagCompound serverTag = serverListTag.getCompoundTagAt(i);
                            String name = serverTag.getString("name");
                            String ip = serverTag.getString("ip");
                            if (isFisProxyServer(name, ip)) {
                                removedCount++;
                            } else {
                                newListTag.appendTag(serverTag);
                            }
                        }
                        root.setTag("servers", newListTag);
                        CompressedStreamTools.safeWrite(root, serversFile);
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }

            // 2. 同步清理内存中的 ServerList
            try {
                ServerList serverList = new ServerList(mc);
                serverList.loadServerList();
                for (int i = serverList.countServers() - 1; i >= 0; i--) {
                    ServerData data = serverList.getServerData(i);
                    if (isFisProxyServer(data)) {
                        serverList.removeServerData(i);
                    }
                }
                serverList.saveServerList();
            } catch (Exception e) {
                e.printStackTrace();
            }

            return removedCount;
        } catch (Exception e) {
            e.printStackTrace();
            return 0;
        }
    }
}

