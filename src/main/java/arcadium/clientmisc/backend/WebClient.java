package arcadium.clientmisc.backend;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.minecraft.client.Minecraft;
import net.minecraft.util.Session;
import java.net.HttpURLConnection;
import java.net.URL;
import java.awt.image.BufferedImage;
import javax.imageio.ImageIO;

public class WebClient {
        public static final String API_BASE;
    static {
        API_BASE = "http://156.239.227.107:3000/api";
    }
        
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
    public static volatile BufferedImage currentAvatarImage = null;
    public static volatile net.minecraft.util.ResourceLocation currentAvatarLocation = null;

        
                public static void fetchAvatarAsync(String avatarPath) {
        if (avatarPath == null || avatarPath.isEmpty()) {
            System.out.println("[Arcadium] User has no avatar uploaded.");
            return;
        }
        new Thread(() -> {
            try {
                URL url = new URL("http://156.239.227.107:3000" + avatarPath);
                HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                conn.setRequestProperty("User-Agent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64)");
                conn.setConnectTimeout(5000);
                conn.setReadTimeout(5000);
                
                int code = conn.getResponseCode();
                if (code == 200) {
                    BufferedImage img = ImageIO.read(conn.getInputStream());
                    if (img != null) {
                        currentAvatarImage = img;
                        currentAvatarLocation = null;
                        System.out.println("[Arcadium] Successfully fetched real avatar.");
                    }
                } else {
                    System.out.println("[Arcadium] Avatar HTTP Error: " + code);
                }
            } catch (Exception e) {
                System.out.println("[Arcadium] Failed to fetch real avatar - " + e.getMessage());
            }
        }).start();
    }

    // --- Cloud Configs APIs ---
    
    public static boolean uploadConfig(String configName, String configContent) {
        return arcadium.clientmisc.backend.NativeGuard.uploadConfig(configName, configContent);
    }
    
    public static String downloadConfig(String configName) {
        return arcadium.clientmisc.backend.NativeGuard.downloadConfig(configName);
    }
    
    public static boolean deleteConfig(String configName) {
        return arcadium.clientmisc.backend.NativeGuard.deleteConfig(configName);
    }
    
    public static int getConfigCount() {
        return arcadium.clientmisc.backend.NativeGuard.getConfigCount();
    }
    
    public static java.util.List<String> getConfigNames() {
        java.util.List<String> names = new java.util.ArrayList<>();
        try {
            String jsonStr = arcadium.clientmisc.backend.NativeGuard.getConfigNamesJson();
            if(jsonStr != null && !jsonStr.isEmpty()) {
                JsonObject resObj = new JsonParser().parse(jsonStr).getAsJsonObject();
                if (resObj.has("success") && resObj.get("success").getAsBoolean()) {
                    resObj.getAsJsonArray("names").forEach(e -> names.add(e.getAsString()));
                }
            }
        } catch (Exception e) {}
        return names;
    }
    
    public static JsonObject getConfigInfo(String configName) {
        try {
            String jsonStr = arcadium.clientmisc.backend.NativeGuard.getConfigInfoJson(configName);
            if(jsonStr != null && !jsonStr.isEmpty()) {
                JsonObject resObj = new JsonParser().parse(jsonStr).getAsJsonObject();
                if (resObj.has("success") && resObj.get("success").getAsBoolean()) {
                    return resObj.getAsJsonObject("info");
                }
            }
        } catch (Exception e) {}
        return null;
    }
    
    public static String getConfigTime(String configName) {
        return arcadium.clientmisc.backend.NativeGuard.getConfigTime(configName);
    }

    // --- Public APIs ---
    public static String getAnnouncement() {
        try {
            return arcadium.clientmisc.backend.NativeGuard.getAnnouncement();
        } catch (Exception e) {
            System.out.println("[Arcadium] Failed to get announcement from NativeGuard!");
            e.printStackTrace();
            return "";
        }
    }
    
    public static String getRequiredVersion() {
        try {
            return arcadium.clientmisc.backend.NativeGuard.getRequiredVersion();
        } catch (Exception e) { return ""; }
    }

    public static java.util.Map<String, String> userRoles = new java.util.HashMap<>();


}
