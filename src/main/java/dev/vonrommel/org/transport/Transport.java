package dev.vonrommel.org.transport;

import java.util.Map;
import dev.vonrommel.org.model.RawResponse;

/**
 * FisProxy API HTTP 网络通信传输接口。
 */
public interface Transport {
    RawResponse exchange(String method, String url, Map<String, String> headers, byte[] body);
}
