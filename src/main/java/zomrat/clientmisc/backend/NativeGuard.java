package zomrat.clientmisc.backend;

/** Offline compatibility facade retained for modules that use the legacy API. */
public final class NativeGuard {
    private NativeGuard() {}
    public static void showNativeLoginAndAuth(String localVersion) { WebClient.initSession(); }
    public static int initializeAndAuth(String username, String password) { return WebClient.isLoggedIn ? 1 : 0; }
    public static String getMOTD() { return ""; }
    public static String getUserRole() { return WebClient.currentRole; }
    public static String getCurrentAvatarPath() { return null; }
    public static String getAnnouncement() { return ""; }
    public static String getRequiredVersion() { return ""; }
    public static boolean uploadConfig(String name, String content) { return WebClient.uploadConfig(name, content); }
    public static String downloadConfig(String name) { return WebClient.downloadConfig(name); }
    public static boolean deleteConfig(String name) { return WebClient.deleteConfig(name); }
    public static int getConfigCount() { return WebClient.getConfigCount(); }
    public static String getConfigNamesJson() { return "{\"success\":true,\"names\":[]}"; }
    public static String getConfigInfoJson(String name) { return "{\"success\":false}"; }
    public static String getConfigTime(String name) { return WebClient.getConfigTime(name); }
    public static int getCurrentUid() { return WebClient.currentUid; }
    public static int getCurrentPoints() { return WebClient.currentPoints; }
    public static String getCurrentUsername() { return WebClient.currentUsername; }
    public static String getAuthToken() { return WebClient.currentToken; }
    public static void sendIrcMessage(String msg) {}
    public static String getSyncedPlayersJson() { return "{}"; }
    public static long getValidationToken() { return WebClient.getValidationToken(); }
    public static boolean isLoaded() { return true; }
}
