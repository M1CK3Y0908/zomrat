package zomrat.clientmisc.backend;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;

/** Offline WebSocket compatibility facade. */
public final class WsClient {
    private static final WsClient INSTANCE = new WsClient();
    public final Map<String, ClientSyncData> syncedPlayers = new ConcurrentHashMap<>();
    public final List<IrcMessage> ircMessages = new CopyOnWriteArrayList<>();
    private WsClient() {}
    public static WsClient getInstance() { return INSTANCE; }
    public static void connectToServer() {}
    public boolean isOpen() { return false; }
    public boolean isAuthenticated() { return false; }
    public void sendJoinServer() {}
    public void sendIrcMessage(String text) {}
    public static final class ClientSyncData {
        public String username;
        public String role;
        public ClientSyncData(String username, String role) { this.username = username; this.role = role; }
    }
    public static final class IrcMessage {
        public String username;
        public String role;
        public String message;
        public IrcMessage(String username, String role, String message) {
            this.username = username;
            this.role = role;
            this.message = message;
        }
    }
}
