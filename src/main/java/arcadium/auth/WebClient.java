package arcadium.auth;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.minecraft.client.Minecraft;
import net.minecraft.util.Session;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.awt.image.BufferedImage;
import javax.imageio.ImageIO;

public class WebClient {
    public static final String API_BASE = "https://arc.yuzaki.xyz/api";
    
    // --- API Endpoints ---
    public static final String EP_AUTH_REGISTER = API_BASE + "/auth/register";
    public static final String EP_AUTH_LOGIN = API_BASE + "/auth/login";
    public static final String EP_CLIENT_HEARTBEAT = API_BASE + "/client/heartbeat";
    public static final String EP_CLIENT_SYNC = API_BASE + "/client/sync";
    public static final String EP_USER_ME = API_BASE + "/user/me";
    public static final String EP_USER_UPDATE = API_BASE + "/user/update";
    public static final String EP_USER_AVATAR = API_BASE + "/user/avatar";
    
    public static String getAvatarUrl(String username) {
        return API_BASE + "/user/avatar/" + username;
    }
    // ----------------------
    public static String currentToken = null;
    public static boolean isLoggedIn = false;
    public static String currentRole = "User";
    public static String currentUsername = "";
    public static int currentUid = -1;
    public static int currentPoints = 0;
    public static String currentAvatarPath = null;
    public static BufferedImage currentAvatarImage = null;
    public static net.minecraft.util.ResourceLocation currentAvatarLocation = null;

    public static String login(String username, String password) {
        try {
            URL url = new URL(API_BASE + "/auth/login");
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("POST");
            conn.setRequestProperty("Content-Type", "application/json");
            conn.setDoOutput(true);

            JsonObject json = new JsonObject();
            json.addProperty("username", username);
            json.addProperty("password", password);
            json.addProperty("hwid", HWIDUtil.getHWID());
            // Simplification: We don't have an easy way to get public IP in Java without another service, 
            // so we send a placeholder or let backend infer from request.
            json.addProperty("ip", "127.0.0.1"); 

            try (OutputStream os = conn.getOutputStream()) {
                byte[] input = json.toString().getBytes("utf-8");
                os.write(input, 0, input.length);
            }

            int code = conn.getResponseCode();
            BufferedReader br;
            if (200 <= code && code <= 299) {
                br = new BufferedReader(new InputStreamReader(conn.getInputStream(), "utf-8"));
            } else {
                br = new BufferedReader(new InputStreamReader(conn.getErrorStream(), "utf-8"));
            }
            
            StringBuilder response = new StringBuilder();
            String responseLine;
            while ((responseLine = br.readLine()) != null) {
                response.append(responseLine.trim());
            }
            
            JsonObject res = new JsonParser().parse(response.toString()).getAsJsonObject();
            
            if (res.has("success") && res.get("success").getAsBoolean()) {
                currentToken = res.get("token").getAsString();
                isLoggedIn = true;
                currentUsername = username;
                
                // Fetch other details via fine-grained API
                fetchUserInfo();
                
                // Start heartbeat thread
                startHeartbeat();
                
                return "SUCCESS";
            } else {
                String message = res.has("message") ? res.get("message").getAsString() : "Login failed";
                if (message.contains("banned") || message.contains("deleted") || message.contains("not found")) {
                    // Force crash for banned/deleted accounts
                    try {
                        Class<?> fmlClass = Class.forName("net.minecraftforge.fml.common.FMLCommonHandler");
                        Object instance = fmlClass.getMethod("instance").invoke(null);
                        fmlClass.getMethod("exitJava", int.class, boolean.class).invoke(instance, 0, true);
                    } catch (Exception e) {
                        try {
                            java.lang.reflect.Field f = sun.misc.Unsafe.class.getDeclaredField("theUnsafe");
                            f.setAccessible(true);
                            sun.misc.Unsafe unsafe = (sun.misc.Unsafe) f.get(null);
                            unsafe.putAddress(0, 0); // Segfault
                        } catch (Exception ex) {}
                    }
                }
                return message;
            }

        } catch (Exception e) {
            e.printStackTrace();
            return "Connection error";
        }
    }
    
    // --- Helper Request Methods ---
    private static String readResponse(HttpURLConnection conn) throws Exception {
        int code = conn.getResponseCode();
        BufferedReader br;
        if (200 <= code && code <= 299) {
            br = new BufferedReader(new InputStreamReader(conn.getInputStream(), "utf-8"));
        } else {
            br = new BufferedReader(new InputStreamReader(conn.getErrorStream(), "utf-8"));
        }
        StringBuilder response = new StringBuilder();
        String responseLine;
        while ((responseLine = br.readLine()) != null) {
            response.append(responseLine.trim());
        }
        return response.toString();
    }

    public static String sendGet(String endpoint) throws Exception {
        URL url = new URL(API_BASE + endpoint);
        HttpURLConnection conn = (HttpURLConnection) url.openConnection();
        conn.setRequestMethod("GET");
        return readResponse(conn);
    }
    
    public static String sendAuthGet(String endpoint) throws Exception {
        URL url = new URL(API_BASE + endpoint);
        HttpURLConnection conn = (HttpURLConnection) url.openConnection();
        conn.setRequestMethod("GET");
        if (currentToken != null) {
            conn.setRequestProperty("Authorization", "Bearer " + currentToken);
        }
        return readResponse(conn);
    }
    
    public static String sendAuthPost(String endpoint, JsonObject payload) throws Exception {
        URL url = new URL(API_BASE + endpoint);
        HttpURLConnection conn = (HttpURLConnection) url.openConnection();
        conn.setRequestMethod("POST");
        if (currentToken != null) {
            conn.setRequestProperty("Authorization", "Bearer " + currentToken);
        }
        if (payload != null) {
            conn.setRequestProperty("Content-Type", "application/json");
            conn.setDoOutput(true);
            try (OutputStream os = conn.getOutputStream()) {
                byte[] input = payload.toString().getBytes("utf-8");
                os.write(input, 0, input.length);
            }
        }
        return readResponse(conn);
    }

    // --- User Info APIs ---
    private static void fetchUserInfo() {
        try {
            String roleStr = getUserField("role");
            if (roleStr != null) currentRole = roleStr;
            
            String uidStr = getUserField("id");
            if (uidStr != null) currentUid = Integer.parseInt(uidStr);
            
            String pointsStr = getUserField("points");
            if (pointsStr != null) currentPoints = Integer.parseInt(pointsStr);
            
            String avatarStr = getUserField("avatar", "avatar_path");
            if (avatarStr != null) {
                currentAvatarPath = avatarStr;
                try {
                    String fullUrl = API_BASE.replace("/api", "") + currentAvatarPath;
                    URL imgUrl = new URL(fullUrl);
                    currentAvatarImage = ImageIO.read(imgUrl);
                } catch (Exception ex) {
                    ex.printStackTrace();
                }
            }
            
            String usernameStr = getUserField("username");
            if (usernameStr != null) currentUsername = usernameStr;
            
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    
    public static String getUserField(String endpoint, String field) {
        try {
            String responseBody = sendAuthGet("/user/" + endpoint);
            JsonObject resObj = new JsonParser().parse(responseBody).getAsJsonObject();
            if (resObj.has("success") && resObj.get("success").getAsBoolean() && resObj.has(field)) {
                return resObj.get(field).getAsString();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }
    
    public static String getUserField(String field) {
        return getUserField(field, field);
    }

    // --- Cloud Configs APIs ---
    public static boolean uploadConfig(String configName, String configContent) {
        try {
            JsonObject json = new JsonObject();
            json.addProperty("name", configName);
            json.addProperty("content", configContent);
            String body = sendAuthPost("/client/configs/upload", json);
            return new JsonParser().parse(body).getAsJsonObject().get("success").getAsBoolean();
        } catch (Exception e) { return false; }
    }
    
    public static String downloadConfig(String configName) {
        try {
            String body = sendAuthGet("/client/configs/download?name=" + configName);
            JsonObject resObj = new JsonParser().parse(body).getAsJsonObject();
            if (resObj.get("success").getAsBoolean()) {
                return resObj.get("content").getAsString();
            }
        } catch (Exception e) {}
        return null;
    }
    
    public static boolean deleteConfig(String configName) {
        try {
            JsonObject json = new JsonObject();
            json.addProperty("name", configName);
            String body = sendAuthPost("/client/configs/delete", json);
            return new JsonParser().parse(body).getAsJsonObject().get("success").getAsBoolean();
        } catch (Exception e) { return false; }
    }
    
    public static int getConfigCount() {
        try {
            String body = sendAuthGet("/client/configs/count");
            JsonObject resObj = new JsonParser().parse(body).getAsJsonObject();
            if (resObj.get("success").getAsBoolean()) {
                return resObj.get("count").getAsInt();
            }
        } catch (Exception e) {}
        return 0;
    }
    
    public static java.util.List<String> getConfigNames() {
        java.util.List<String> names = new java.util.ArrayList<>();
        try {
            String body = sendAuthGet("/client/configs/names");
            JsonObject resObj = new JsonParser().parse(body).getAsJsonObject();
            if (resObj.get("success").getAsBoolean()) {
                resObj.getAsJsonArray("names").forEach(e -> names.add(e.getAsString()));
            }
        } catch (Exception e) {}
        return names;
    }
    
    public static JsonObject getConfigInfo(String configName) {
        try {
            String body = sendAuthGet("/client/configs/info?name=" + configName);
            JsonObject resObj = new JsonParser().parse(body).getAsJsonObject();
            if (resObj.get("success").getAsBoolean()) {
                return resObj.getAsJsonObject("info");
            }
        } catch (Exception e) {}
        return null;
    }
    
    public static String getConfigTime(String configName) {
        try {
            String body = sendAuthGet("/client/configs/time?name=" + configName);
            JsonObject resObj = new JsonParser().parse(body).getAsJsonObject();
            if (resObj.get("success").getAsBoolean()) {
                return resObj.get("time").getAsString();
            }
        } catch (Exception e) {}
        return null;
    }

    // --- Public APIs ---
    public static String getAnnouncement() {
        try {
            String body = sendGet("/public/announcement");
            JsonObject res = new JsonParser().parse(body).getAsJsonObject();
            return res.get("success").getAsBoolean() ? res.get("announcement").getAsString() : "";
        } catch (Exception e) { return ""; }
    }
    
    public static String getRequiredVersion() {
        try {
            String body = sendGet("/public/version");
            JsonObject res = new JsonParser().parse(body).getAsJsonObject();
            return res.get("success").getAsBoolean() ? res.get("client_version").getAsString() : "";
        } catch (Exception e) { return ""; }
    }

    public static java.util.Map<String, String> userRoles = new java.util.HashMap<>();

    public static void startHeartbeat() {
        Thread t = new Thread(() -> {
            while (isLoggedIn) {
                try {
                    Thread.sleep(60000); // 1 minute
                    
                    // 1. Heartbeat
                    URL url = new URL(API_BASE + "/client/heartbeat");
                    HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                    conn.setRequestMethod("POST");
                    conn.setRequestProperty("Authorization", "Bearer " + currentToken);
                    conn.setDoOutput(true);

                    int code = conn.getResponseCode();
                    if (code == 403 || code == 401) {
                        isLoggedIn = false;
                        currentToken = null;
                        
                        try {
                            BufferedReader br = new BufferedReader(new InputStreamReader(conn.getErrorStream(), "utf-8"));
                            StringBuilder response = new StringBuilder();
                            String responseLine;
                            while ((responseLine = br.readLine()) != null) {
                                response.append(responseLine.trim());
                            }
                            JsonObject res = new JsonParser().parse(response.toString()).getAsJsonObject();
                            if (res.has("success") && res.get("success").getAsBoolean()) {
                                // success, valid token
                            } else {
                                if (res.has("action") && res.get("action").getAsString().equals("crash")) {
                                    // Force crash!
                                    try {
                                        Class<?> fmlClass = Class.forName("net.minecraftforge.fml.common.FMLCommonHandler");
                                        Object instance = fmlClass.getMethod("instance").invoke(null);
                                        fmlClass.getMethod("exitJava", int.class, boolean.class).invoke(instance, 0, true);
                                    } catch (Exception e) {
                                        try {
                                            java.lang.reflect.Field f = sun.misc.Unsafe.class.getDeclaredField("theUnsafe");
                                            f.setAccessible(true);
                                            sun.misc.Unsafe unsafe = (sun.misc.Unsafe) f.get(null);
                                            unsafe.putAddress(0, 0); // Segfault
                                        } catch (Exception ex) {}
                                    }
                                }
                            }
                        } catch (Exception e) {}

                        Minecraft.getMinecraft().shutdown();
                        return;
                    }

                    // 2. Sync Users if in game
                    if (Minecraft.getMinecraft().theWorld != null && Minecraft.getMinecraft().thePlayer != null) {
                        String ign = Minecraft.getMinecraft().thePlayer.getName();
                        String serverIp = "Singleplayer";
                        if (!Minecraft.getMinecraft().isSingleplayer() && Minecraft.getMinecraft().getCurrentServerData() != null) {
                            serverIp = Minecraft.getMinecraft().getCurrentServerData().serverIP;
                        }

                        URL syncUrl = new URL(API_BASE + "/client/sync");
                        HttpURLConnection syncConn = (HttpURLConnection) syncUrl.openConnection();
                        syncConn.setRequestMethod("POST");
                        syncConn.setRequestProperty("Authorization", "Bearer " + currentToken);
                        syncConn.setRequestProperty("Content-Type", "application/json");
                        syncConn.setDoOutput(true);

                        JsonObject syncJson = new JsonObject();
                        syncJson.addProperty("mc_ign", ign);
                        syncJson.addProperty("current_server", serverIp);

                        try (OutputStream os = syncConn.getOutputStream()) {
                            byte[] input = syncJson.toString().getBytes("utf-8");
                            os.write(input, 0, input.length);
                        }

                        if (syncConn.getResponseCode() == 200) {
                            BufferedReader br = new BufferedReader(new InputStreamReader(syncConn.getInputStream(), "utf-8"));
                            StringBuilder response = new StringBuilder();
                            String responseLine;
                            while ((responseLine = br.readLine()) != null) {
                                response.append(responseLine.trim());
                            }
                            
                            JsonObject res = new JsonParser().parse(response.toString()).getAsJsonObject();
                            if (res.has("success") && res.get("success").getAsBoolean()) {
                                userRoles.clear();
                                res.getAsJsonArray("users").forEach(element -> {
                                    JsonObject userObj = element.getAsJsonObject();
                                    userRoles.put(userObj.get("mc_ign").getAsString(), userObj.get("role").getAsString());
                                });
                            }
                        }
                    }

                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        });
        t.setDaemon(true);
        t.start();
    }
}
