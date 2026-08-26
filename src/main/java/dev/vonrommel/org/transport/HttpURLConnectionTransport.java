package dev.vonrommel.org.transport;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import dev.vonrommel.org.exception.TransportException;
import dev.vonrommel.org.model.RawResponse;

/**
 * 基于标准 Java HttpURLConnection 的默认轻量网络传输实现（零第三方依赖，兼容 Java 8+）。
 */
public class HttpURLConnectionTransport implements Transport {
    private final int connectTimeoutMs;
    private final int readTimeoutMs;

    public HttpURLConnectionTransport() {
        this(30000, 30000);
    }

    public HttpURLConnectionTransport(int connectTimeoutMs, int readTimeoutMs) {
        this.connectTimeoutMs = connectTimeoutMs;
        this.readTimeoutMs = readTimeoutMs;
    }

    @Override
    public RawResponse exchange(String method, String urlString, Map<String, String> headers, byte[] body) {
        HttpURLConnection conn = null;
        try {
            URL url = new URL(urlString);
            conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod(method);
            conn.setConnectTimeout(connectTimeoutMs);
            conn.setReadTimeout(readTimeoutMs);
            conn.setInstanceFollowRedirects(false);
            conn.setUseCaches(false);

            if (headers != null) {
                for (Map.Entry<String, String> entry : headers.entrySet()) {
                    conn.setRequestProperty(entry.getKey(), entry.getValue());
                }
            }

            if (body != null && body.length > 0) {
                conn.setDoOutput(true);
                OutputStream out = conn.getOutputStream();
                out.write(body);
                out.flush();
                out.close();
            }

            int status = conn.getResponseCode();
            Map<String, String> respHeaders = new LinkedHashMap<String, String>();
            for (Map.Entry<String, List<String>> entry : conn.getHeaderFields().entrySet()) {
                if (entry.getKey() != null && entry.getValue() != null && !entry.getValue().isEmpty()) {
                    respHeaders.put(entry.getKey(), entry.getValue().get(0));
                }
            }

            InputStream is;
            if (status >= 400) {
                is = conn.getErrorStream();
            } else {
                is = conn.getInputStream();
            }

            byte[] respBody;
            if (is != null) {
                ByteArrayOutputStream buffer = new ByteArrayOutputStream();
                byte[] temp = new byte[4096];
                int read;
                while ((read = is.read(temp)) != -1) {
                    buffer.write(temp, 0, read);
                }
                respBody = buffer.toByteArray();
                is.close();
            } else {
                respBody = new byte[0];
            }

            return new RawResponse(status, respHeaders, respBody);
        } catch (IOException e) {
            String msg = e.getMessage() == null ? e.toString() : e.getMessage();
            Map<String, Object> errData = new LinkedHashMap<String, Object>();
            errData.put("errorCode", "TRANSPORT_ERROR");
            errData.put("message", msg);
            throw new TransportException(0, errData);
        } finally {
            if (conn != null) {
                conn.disconnect();
            }
        }
    }
}
