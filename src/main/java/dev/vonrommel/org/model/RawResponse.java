package dev.vonrommel.org.model;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * 传输层原始 HTTP 响应模型。
 */
public final class RawResponse {
    private final int status;
    private final Map<String, String> headers;
    private final byte[] body;

    public RawResponse(int status, Map<String, String> headers, byte[] body) {
        this.status = status;
        this.headers = headers == null
                ? Collections.<String, String>emptyMap()
                : Collections.unmodifiableMap(new LinkedHashMap<String, String>(headers));
        this.body = body == null ? new byte[0] : body.clone();
    }

    public int status() {
        return status;
    }

    public Map<String, String> headers() {
        return headers;
    }

    public byte[] bodyRaw() {
        return body.clone();
    }
}
