package dev.vonrommel.org.transport;

import java.util.LinkedHashMap;
import java.util.Map;
import dev.vonrommel.org.exception.TransportException;
import dev.vonrommel.org.model.RawResponse;

/** Offline transport. FisProxy network operations fail locally without opening sockets. */
public class HttpURLConnectionTransport implements Transport {
    public HttpURLConnectionTransport() {}
    public HttpURLConnectionTransport(int connectTimeoutMs, int readTimeoutMs) {}
    @Override
    public RawResponse exchange(String method, String urlString, Map<String, String> headers, byte[] body) {
        Map<String, Object> payload = new LinkedHashMap<String, Object>();
        payload.put("errorCode", "OFFLINE_MODE");
        payload.put("message", "network disabled in offline mode");
        throw new TransportException(0, payload);
    }
}
