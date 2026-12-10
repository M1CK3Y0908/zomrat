package zomrat.clientmisc.backend;

import com.google.gson.JsonObject;
import net.minecraft.client.Minecraft;
import java.awt.image.BufferedImage;
import java.nio.charset.StandardCharsets;
import java.nio.file.DirectoryStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicLong;

/** Local-only client state and configuration storage. */
public final class WebClient {
    private WebClient() {}
    public static final String API_BASE = "offline://zomrat";
    public static volatile String currentToken = "offline";
    public static volatile boolean isLoggedIn = false;
    public static volatile String currentRole = "User";
    public static volatile String currentUsername = "OfflinePlayer";
    public static volatile int currentUid = 0;
    public static volatile int currentPoints = Integer.MAX_VALUE;
    public static volatile String currentAvatarPath = null;
    public static volatile BufferedImage currentAvatarImage = null;
    public static volatile net.minecraft.util.ResourceLocation currentAvatarLocation = null;
    public static final Map<String, String> userRoles = new HashMap<>();
    private static final AtomicLong validationToken = new AtomicLong();

    public static String getAvatarUrl(String username) { return ""; }
    public static long getValidationToken() { return validationToken.get(); }
    public static boolean isSessionValid() { return isLoggedIn && validationToken.get() != 0L; }
    public static long getProcessId() {
        try { return Long.parseLong(java.lang.management.ManagementFactory.getRuntimeMXBean().getName().split("@")[0]); }
        catch (Exception ignored) { return 0L; }
    }
    public static boolean initSession() {
        Minecraft mc = Minecraft.getMinecraft();
        if (mc != null && mc.getSession() != null && mc.getSession().getUsername() != null && !mc.getSession().getUsername().trim().isEmpty()) {
            currentUsername = mc.getSession().getUsername();
        }
        isLoggedIn = true;
        validationToken.set(0x1337BEEFL);
        return true;
    }
    public static synchronized void startHeartbeat() {}
    public static void fetchAvatarAsync(String avatarPath) {}

    public static boolean uploadConfig(String configName, String configContent) {
        try {
            Path file = configFile(configName);
            Files.createDirectories(file.getParent());
            Files.write(file, configContent.getBytes(StandardCharsets.UTF_8));
            return true;
        } catch (Exception ignored) { return false; }
    }
    public static String downloadConfig(String configName) {
        try {
            Path file = configFile(configName);
            return Files.isRegularFile(file) ? new String(Files.readAllBytes(file), StandardCharsets.UTF_8) : null;
        } catch (Exception ignored) { return null; }
    }
    public static boolean deleteConfig(String configName) {
        try { return Files.deleteIfExists(configFile(configName)); }
        catch (Exception ignored) { return false; }
    }
    public static int getConfigCount() { return getConfigNames().size(); }
    public static List<String> getConfigNames() {
        List<String> names = new ArrayList<>();
        Path directory = configDirectory();
        if (!Files.isDirectory(directory)) return names;
        try (DirectoryStream<Path> files = Files.newDirectoryStream(directory, "*.json")) {
            for (Path file : files) {
                String name = file.getFileName().toString();
                names.add(name.substring(0, name.length() - 5));
            }
        } catch (Exception ignored) {}
        Collections.sort(names);
        return names;
    }
    public static JsonObject getConfigInfo(String configName) {
        try {
            Path file = configFile(configName);
            if (!Files.isRegularFile(file)) return null;
            JsonObject info = new JsonObject();
            info.addProperty("name", normalizedConfigName(configName));
            info.addProperty("size", Files.size(file));
            info.addProperty("updated_at", Files.getLastModifiedTime(file).toMillis());
            return info;
        } catch (Exception ignored) { return null; }
    }
    public static String getConfigTime(String configName) {
        try { return Long.toString(Files.getLastModifiedTime(configFile(configName)).toMillis()); }
        catch (Exception ignored) { return ""; }
    }
    public static String getAnnouncement() { return ""; }
    public static String getRequiredVersion() { return ""; }
    private static Path configDirectory() {
        Minecraft mc = Minecraft.getMinecraft();
        java.io.File directory = mc != null && mc.mcDataDir != null ? mc.mcDataDir : new java.io.File(".");
        return directory.toPath().resolve("config").resolve("zomrat");
    }
    private static String normalizedConfigName(String name) {
        String value = name == null ? "default" : name.trim().replaceAll("[^A-Za-z0-9._-]", "_");
        return value.isEmpty() ? "default" : value;
    }
    private static Path configFile(String name) { return configDirectory().resolve(normalizedConfigName(name) + ".json"); }
}
