package arcadium.clientmisc.backend;

import java.io.File;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;

public class NativeGuard {
    
    private static boolean isLoaded = false;
    
    static {
        try {
            // Extract and load the native DLL
            String os = System.getProperty("os.name").toLowerCase();
            if (os.contains("win")) {
                InputStream in = NativeGuard.class.getResourceAsStream("/arcadium_guard.dll");
                if (in != null) {
                    File tempFile = File.createTempFile("arc_guard_", ".dll");
                    tempFile.deleteOnExit();
                    Files.copy(in, tempFile.toPath(), StandardCopyOption.REPLACE_EXISTING);
                    in.close();
                    System.load(tempFile.getAbsolutePath());
                    isLoaded = true;
                    System.out.println("[Arcadium] NativeGuard loaded successfully.");
                    
                    try {
                        File arcDir = new File("C:\\arc.yuzaki.xyz");
                        if (!arcDir.exists()) arcDir.mkdirs();
                        
                        InputStream fontIn = NativeGuard.class.getResourceAsStream("/assets/arcadium/fonts/fontawesome.ttf");
                        if (fontIn != null) {
                            File fontFile = new File(arcDir, "fontawesome.ttf");
                            Files.copy(fontIn, fontFile.toPath(), StandardCopyOption.REPLACE_EXISTING);
                            fontIn.close();
                            System.out.println("[Arcadium] fontawesome.ttf extracted to C:\\arc.yuzaki.xyz");
                        }
                    } catch (Exception ex) {
                        System.out.println("[Arcadium] Warning: Could not extract fontawesome.ttf - " + ex.getMessage());
                    }
                } else {
                    System.err.println("[Arcadium] arcadium_guard.dll not found in resources!");
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    
    // GUI and Authentication
    public static native void showNativeLoginAndAuth(String localVersion);
    public static native int initializeAndAuth(String username, String password);
    
    // Information fetching
    public static native String getMOTD();
    public static native String getUserRole();
    public static native String getCurrentAvatarPath();
    public static native String getAnnouncement();
    public static native String getRequiredVersion();

    // Config APIs
    public static native boolean uploadConfig(String name, String content);
    public static native String downloadConfig(String name);
    public static native boolean deleteConfig(String name);
    public static native int getConfigCount();
    public static native String getConfigNamesJson();
    public static native String getConfigInfoJson(String name);
    public static native String getConfigTime(String name);

    
    // User info fetching
    public static native int getCurrentUid();
    public static native int getCurrentPoints();
    public static native String getCurrentUsername();
    public static native String getAuthToken();
    
    // IRC & Sync sending
    public static native void sendIrcMessage(String msg);
    
    // Sync System access (JSON string returned to Java, or specific data)
    // Returns serialized JSON of the synced players map, Java can parse it easily
    public static native String getSyncedPlayersJson();
    
    // Deep Integration Token (for Mixins/Modules to verify heartbeat is still alive)
    // If heartbeat fails, this returns 0 or throws an error.
    public static native long getValidationToken();
    
    public static boolean isLoaded() {
        return isLoaded;
    }
}
