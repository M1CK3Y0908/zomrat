package zomrat.clientvisual.ui.accountmanager.utils;

import javax.net.ssl.SSLContext;

/** SSL configuration is unused in offline builds. */
public final class SSLUtils {
    private SSLUtils() {}
    public static SSLContext getSSLContext() {
        try { return SSLContext.getDefault(); }
        catch (Exception e) { return null; }
    }
}
