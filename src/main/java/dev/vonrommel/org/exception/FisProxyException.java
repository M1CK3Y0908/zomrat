package dev.vonrommel.org.exception;

import java.util.Arrays;
import java.util.List;
import java.util.Map;
import dev.vonrommel.org.internal.Json;

/**
 * FisProxy API、网络传输与操作异常基类。
 */
public class FisProxyException extends RuntimeException {
    private final int status;
    private final Map<String, Object> payload;
    private final String errorCode;
    private final String detail;

    public FisProxyException(int status, Map<String, ?> payload) {
        this(status, payload, null);
    }

    public FisProxyException(int status, Map<String, ?> payload, String message) {
        super(combined(errorCodeOf(payload), message != null ? message : errorMessageOf(payload, "HTTP " + status)));
        this.status = status;
        this.payload = Json.freeze(payload);
        this.errorCode = errorCodeOf(this.payload);
        this.detail = message != null ? message : errorMessageOf(this.payload, "HTTP " + status);
    }

    public int status() {
        return status;
    }

    public Map<String, Object> payload() {
        return payload;
    }

    public String errorCode() {
        return errorCode;
    }

    /**
     * 获取纯 API 错误详细信息，不带 {@code errorCode:} 前缀。
     */
    public String detail() {
        return detail;
    }

    public static String errorCodeOf(Object payload) {
        if (!(payload instanceof Map<?, ?>)) {
            return "";
        }
        Map<?, ?> map = (Map<?, ?>) payload;
        Object code = map.get("errorCode");
        if (code instanceof String && !((String) code).isEmpty()) {
            return (String) code;
        }
        code = map.get("code");
        if (code instanceof String && !((String) code).isEmpty()) {
            return (String) code;
        }
        Object nested = map.get("error");
        if (nested instanceof Map<?, ?>) {
            Object inner = ((Map<?, ?>) nested).get("code");
            if (inner instanceof String && !((String) inner).isEmpty()) {
                return (String) inner;
            }
        }
        return "";
    }

    public static String errorMessageOf(Object payload, String fallback) {
        if (!(payload instanceof Map<?, ?>)) {
            return fallback;
        }
        Map<?, ?> map = (Map<?, ?>) payload;
        List<String> keys = Arrays.asList("message", "msg", "error");
        for (String key : keys) {
            Object value = map.get(key);
            if (value instanceof String && !((String) value).isEmpty()) {
                return (String) value;
            }
        }
        return fallback;
    }

    private static String combined(String code, String message) {
        return (code != null && !code.isEmpty()) ? code + ": " + message : message;
    }
}
