package dev.vonrommel.org.exception;

import java.util.Map;

/**
 * 底层网络 I/O 中断或 HTTP 连接失败异常。
 */
public class TransportException extends FisProxyException {
    public TransportException(int status, Map<String, ?> payload) {
        super(status, payload);
    }
}
