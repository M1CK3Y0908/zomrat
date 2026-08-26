package arcadium.clientvisual.ui.accountmanager.utils;

import javax.net.ssl.HttpsURLConnection;
import javax.net.ssl.SSLContext;
import javax.net.ssl.TrustManagerFactory;
import java.io.InputStream;
import java.security.KeyStore;

/*
 * This file is derived from https://github.com/ksyzov/AccountManager.
 * Originally licensed under the GNU LGPL.
 *
 * This modified version is licensed under the GNU GPL v3.
 */
public class SSLUtils {
    private static SSLContext ctx;

    public static SSLContext getSSLContext() {
        return ctx;
    }

    static {
        try {
            // Load keystore from external Assets folder
            KeyStore jks = KeyStore.getInstance("JKS");
            java.io.File sslFile = new java.io.File("C:\\arc.yuzaki.xyz\\Assets\\ssl.jks");
            if (!sslFile.exists()) {
                System.err.println("ssl.jks not found in Assets, falling back to default SSLContext");
                ctx = SSLContext.getDefault();
            } else {
                InputStream stream = new java.io.FileInputStream(sslFile);
                jks.load(stream, "changeit".toCharArray());
                stream.close();

                // Initialize TrustManagerFactory with the keystore
                TrustManagerFactory tmf = TrustManagerFactory.getInstance(TrustManagerFactory.getDefaultAlgorithm());
                tmf.init(jks);

                // Set up the SSL context with the trust managers from the keystore
                ctx = SSLContext.getInstance("TLS");
                ctx.init(null, tmf.getTrustManagers(), null);

                // Set as the default SSL socket factory
                HttpsURLConnection.setDefaultSSLSocketFactory(ctx.getSocketFactory());
            }
        } catch (Exception e) {
            System.err.println("Failed to initialize custom SSLContext, falling back to default: " + e.getMessage());
            try {
                ctx = SSLContext.getDefault();
            } catch (Exception ex) {
                throw new RuntimeException(ex);
            }
        }
    }
}
