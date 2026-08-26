package arcadium.clientmisc.backend;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.minecraft.client.Minecraft;
import org.java_websocket.client.WebSocketClient;
import org.java_websocket.handshake.ServerHandshake;
import arcadium.clientmisc.event.impl.LoadWorldEvent;
import arcadium.clientmisc.event.impl.TickEvent;
import arcadium.clientmisc.event.EventTarget;
import arcadium.clientmisc.event.EventManager;

import java.net.URI;
import java.net.URISyntaxException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class WsClient extends WebSocketClient {
    private static WsClient instance;
    private volatile boolean authenticated = false;
    private volatile int syncDelayTicks = -1;
    
    // Map of InGameName -> ClientSyncData
    public final Map<String, ClientSyncData> syncedPlayers = new ConcurrentHashMap<>();
    public final List<IrcMessage> ircMessages = new java.util.concurrent.CopyOnWriteArrayList<>();
    
    public static class ClientSyncData {
        public String username;
        public String role;
        
        public ClientSyncData(String username, String role) {
            this.username = username;
            this.role = role;
        }
    }
    
    public static class IrcMessage {
        public String username;
        public String role;
        public String message;
        
        public IrcMessage(String username, String role, String message) {
            this.username = username;
            this.role = role;
            this.message = message;
        }
    }

    private WsClient(URI serverUri) {
        super(serverUri);
    }
    
    public static WsClient getInstance() {
        return instance;
    }
    
    public static void connectToServer() {
        if (instance != null && instance.isOpen()) {
            return;
        }
        if (WebClient.currentToken == null) {
            return;
        }
        
        String wsBase = WebClient.API_BASE.replace("http://", "ws://").replace("https://", "wss://").replace("/api", "");
        try {
            if (instance != null) {
                EventManager.unregister(instance);
            }
            instance = new WsClient(new URI(wsBase + "/api/ws"));
            EventManager.register(instance);
            instance.connect();
        } catch (URISyntaxException e) {
            e.printStackTrace();
        }
    }

    @Override
    public void onOpen(ServerHandshake handshakedata) {
        // Send AUTH
        JsonObject auth = new JsonObject();
        auth.addProperty("type", "AUTH");
        auth.addProperty("token", WebClient.currentToken);
        send(auth.toString());
    }

    @Override
    public void onMessage(String message) {
        try {
            JsonObject json = new JsonParser().parse(message).getAsJsonObject();
            String type = json.has("type") ? json.get("type").getAsString() : "";
            
            if ("AUTH_SUCCESS".equals(type)) {
                authenticated = true;
                syncDelayTicks = 5; // 快速同步：认证成功后 5 ticks (0.25s) 立即发送加入同步
                
                String uname = json.has("username") ? json.get("username").getAsString() : WebClient.currentUsername;
                String skinUrl = json.has("skinUrl") && !json.get("skinUrl").isJsonNull() ? json.get("skinUrl").getAsString() : null;
                String skinModel = json.has("skinModel") ? json.get("skinModel").getAsString() : "classic";
                String capeUrl = json.has("capeUrl") && !json.get("capeUrl").isJsonNull() ? json.get("capeUrl").getAsString() : null;
                long updatedAt = json.has("cosmeticsUpdatedAt") ? json.get("cosmeticsUpdatedAt").getAsLong() : 0L;
                if (uname != null) {
                    Minecraft mc = Minecraft.getMinecraft();
                    String ign = (mc != null && mc.thePlayer != null) ? mc.thePlayer.getName() : uname;
                    arcadium.clientmisc.cosmetics.CosmeticsManager.getInstance().updatePlayerCosmetics(ign, uname, skinUrl, skinModel, capeUrl, updatedAt);
                }

                Minecraft mc = Minecraft.getMinecraft();
                if (mc != null) {
                    mc.addScheduledTask(() -> arcadium.clientother.util.text.ChatUtil.sendFormatted("&7[&cArcadium&7] &a云端同步与 IRC 服务器已连接。"));
                }
            } else if ("SYNC_PLAYERS".equals(type)) {
                if (json.has("players")) {
                    Map<String, ClientSyncData> newMap = new ConcurrentHashMap<>();
                    JsonArray players = json.getAsJsonArray("players");
                    for (JsonElement elem : players) {
                        JsonObject p = elem.getAsJsonObject();
                        String ign = p.has("inGameName") ? p.get("inGameName").getAsString() : "";
                        String uname = p.has("username") ? p.get("username").getAsString() : "";
                        String role = p.has("role") ? p.get("role").getAsString() : "User";
                        String skinUrl = p.has("skinUrl") && !p.get("skinUrl").isJsonNull() ? p.get("skinUrl").getAsString() : null;
                        String skinModel = p.has("skinModel") ? p.get("skinModel").getAsString() : "classic";
                        String capeUrl = p.has("capeUrl") && !p.get("capeUrl").isJsonNull() ? p.get("capeUrl").getAsString() : null;
                        long updatedAt = p.has("cosmeticsUpdatedAt") ? p.get("cosmeticsUpdatedAt").getAsLong() : 0L;
                        if (!ign.isEmpty()) {
                            newMap.put(ign, new ClientSyncData(uname, role));
                            arcadium.clientmisc.cosmetics.CosmeticsManager.getInstance().updatePlayerCosmetics(ign, uname, skinUrl, skinModel, capeUrl, updatedAt);
                        }
                    }
                    syncedPlayers.clear();
                    syncedPlayers.putAll(newMap);
                }
            } else if ("COSMETICS_UPDATE".equals(type)) {
                String uname = json.has("username") ? json.get("username").getAsString() : "";
                String skinUrl = json.has("skinUrl") && !json.get("skinUrl").isJsonNull() ? json.get("skinUrl").getAsString() : null;
                String skinModel = json.has("skinModel") ? json.get("skinModel").getAsString() : "classic";
                String capeUrl = json.has("capeUrl") && !json.get("capeUrl").isJsonNull() ? json.get("capeUrl").getAsString() : null;
                long updatedAt = json.has("cosmeticsUpdatedAt") ? json.get("cosmeticsUpdatedAt").getAsLong() : 0L;
                if (!uname.isEmpty()) {
                    arcadium.clientmisc.cosmetics.CosmeticsManager.getInstance().updatePlayerCosmeticsByUsername(uname, skinUrl, skinModel, capeUrl, updatedAt);
                }
            } else if ("IRC_BROADCAST".equals(type)) {
                String uname = json.has("username") ? json.get("username").getAsString() : "Unknown";
                String role = json.has("role") ? json.get("role").getAsString() : "User";
                String msg = json.has("message") ? json.get("message").getAsString() : "";
                ircMessages.add(new IrcMessage(uname, role, msg));
                if (ircMessages.size() > 100) {
                    ircMessages.remove(0); // keep last 100 messages
                }
                
                String roleColor = "&a";
                if ("Admin".equalsIgnoreCase(role) || "Administrator".equalsIgnoreCase(role)) {
                    roleColor = "&9";
                } else if ("Dev".equalsIgnoreCase(role) || "Developer".equalsIgnoreCase(role)) {
                    roleColor = "&c";
                }
                
                String formatted = String.format("&7[IRC] %s(%s) &r&f%s&7: &f%s", roleColor, role, uname, msg);
                Minecraft mc = Minecraft.getMinecraft();
                if (mc != null) {
                    mc.addScheduledTask(() -> arcadium.clientother.util.text.ChatUtil.sendFormatted(formatted));
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @Override
    public void onClose(int code, String reason, boolean remote) {
        authenticated = false;
        syncedPlayers.clear();
        scheduleReconnect();
    }

    @Override
    public void onError(Exception ex) {
        ex.printStackTrace();
        scheduleReconnect();
    }
    
    private void scheduleReconnect() {
        if (!WebClient.isLoggedIn) return;
        new Thread(() -> {
            try {
                Thread.sleep(5000); // 5 seconds delay
                if (instance != null && !instance.isOpen()) {
                    System.out.println("[Arcadium] Attempting to reconnect WebSocket...");
                    connectToServer();
                }
            } catch (InterruptedException ignored) {}
        }).start();
    }
    
    @EventTarget
    public void onWorldLoad(LoadWorldEvent event) {
        syncDelayTicks = 10; // 切换世界后 0.5 秒立即重新触发服务器同步
    }
    
    @EventTarget
    public void onTick(TickEvent event) {
        if (syncDelayTicks > 0 && Minecraft.getMinecraft().thePlayer != null) {
            syncDelayTicks--;
            if (syncDelayTicks == 0) {
                sendJoinServer();
            }
        }
    }
    
    public void sendJoinServer() {
        if (!authenticated || !isOpen()) return;
        
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.theWorld == null || mc.thePlayer == null) return;
        
        String serverIp = "global";
        String ign = mc.thePlayer.getName();
        
        JsonObject packet = new JsonObject();
        packet.addProperty("type", "JOIN_SERVER");
        packet.addProperty("serverIp", serverIp);
        packet.addProperty("inGameName", ign);
        send(packet.toString());
    }
    
    public boolean isAuthenticated() {
        return authenticated;
    }
    
    public void sendIrcMessage(String text) {
        if (!authenticated || !isOpen() || text == null || text.trim().isEmpty()) return;
        
        JsonObject packet = new JsonObject();
        packet.addProperty("type", "IRC_MESSAGE");
        packet.addProperty("message", text);
        send(packet.toString());
    }
}
