package arcadium.clientmisc.auth;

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
    private boolean authenticated = false;
    private boolean needsJoinSync = false;
    
    // Map of InGameName -> ClientSyncData
    public final Map<String, ClientSyncData> syncedPlayers = new ConcurrentHashMap<>();
    public final List<IrcMessage> ircMessages = new ArrayList<>();
    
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
            // Using /api/ws for consistency with backend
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
                needsJoinSync = true; // Send initial server join if already in-game
            } else if ("SYNC_PLAYERS".equals(type)) {
                syncedPlayers.clear();
                if (json.has("players")) {
                    JsonArray players = json.getAsJsonArray("players");
                    for (JsonElement elem : players) {
                        JsonObject p = elem.getAsJsonObject();
                        String ign = p.get("inGameName").getAsString();
                        String uname = p.get("username").getAsString();
                        String role = p.get("role").getAsString();
                        syncedPlayers.put(ign, new ClientSyncData(uname, role));
                    }
                }
            } else if ("IRC_BROADCAST".equals(type)) {
                String uname = json.get("username").getAsString();
                String role = json.get("role").getAsString();
                String msg = json.get("message").getAsString();
                ircMessages.add(new IrcMessage(uname, role, msg));
                if (ircMessages.size() > 100) {
                    ircMessages.remove(0); // keep last 100 messages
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
        // Optional: attempt reconnect after a delay
    }

    @Override
    public void onError(Exception ex) {
        ex.printStackTrace();
    }
    
    @EventTarget
    public void onWorldLoad(LoadWorldEvent event) {
        needsJoinSync = true;
    }
    
    @EventTarget
    public void onTick(TickEvent event) {
        if (needsJoinSync && Minecraft.getMinecraft().thePlayer != null) {
            sendJoinServer();
            needsJoinSync = false;
        }
    }
    
    public void sendJoinServer() {
        if (!authenticated || !isOpen()) return;
        
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.theWorld == null || mc.thePlayer == null) return;
        
        String serverIp = "singleplayer";
        if (mc.getCurrentServerData() != null) {
            serverIp = mc.getCurrentServerData().serverIP;
        }
        
        String ign = mc.getSession().getUsername();
        
        JsonObject packet = new JsonObject();
        packet.addProperty("type", "JOIN_SERVER");
        packet.addProperty("serverIp", serverIp);
        packet.addProperty("inGameName", ign);
        send(packet.toString());
    }
    
    public void sendIrcMessage(String text) {
        if (!authenticated || !isOpen() || text == null || text.trim().isEmpty()) return;
        
        JsonObject packet = new JsonObject();
        packet.addProperty("type", "IRC_MESSAGE");
        packet.addProperty("message", text);
        send(packet.toString());
    }
}
