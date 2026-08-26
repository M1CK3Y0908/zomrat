package dev.vonrommel.org.exception;

import java.util.Map;

/**
 * 请求准入签名验证失败或过期时抛出的异常。
 */
public class AdmissionException extends FisProxyException {
    public AdmissionException(int status, Map<String, ?> payload) {
        super(status, payload);
    }
}
