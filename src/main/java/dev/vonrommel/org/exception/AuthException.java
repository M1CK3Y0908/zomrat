package dev.vonrommel.org.exception;

import java.util.Map;

/**
 * 令牌无效、过期或用户被封禁时抛出的认证异常（对应 HTTP 401）。
 */
public class AuthException extends FisProxyException {
    public AuthException(int status, Map<String, ?> payload) {
        super(status, payload);
    }
}
