package zomrat.clientvisual.ui.accountmanager.auth;

import net.minecraft.util.Session;
import java.net.URI;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;

/** Microsoft authentication is unavailable in offline builds. */
public final class MicrosoftAuth {
    private MicrosoftAuth() {}
    public static String CLIENT_ID = "";
    public static String SCOPE = "";
    public static URI getMSAuthLink(String state) { return URI.create("offline://disabled"); }
    public static CompletableFuture<String> acquireMSAuthCode(String state, Executor executor) { return unavailable(); }
    public static CompletableFuture<Map<String, String>> acquireMSAccessTokens(String authCode, Executor executor) { return unavailable(); }
    public static CompletableFuture<Map<String, String>> refreshMSAccessTokens(String msToken, Executor executor) { return unavailable(); }
    public static CompletableFuture<String> acquireXboxAccessToken(String accessToken, Executor executor) { return unavailable(); }
    public static CompletableFuture<Map<String, String>> acquireXboxXstsToken(String accessToken, Executor executor) { return unavailable(); }
    public static CompletableFuture<String> acquireMCAccessToken(String xstsToken, String userHash, Executor executor) { return unavailable(); }
    public static CompletableFuture<Session> login(String mcToken, Executor executor) { return unavailable(); }
    private static <T> CompletableFuture<T> unavailable() {
        CompletableFuture<T> future = new CompletableFuture<>();
        future.completeExceptionally(new IllegalStateException("Microsoft authentication is disabled in offline mode"));
        return future;
    }
}
