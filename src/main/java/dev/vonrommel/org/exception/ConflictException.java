package dev.vonrommel.org.exception;

import java.util.Map;
import dev.vonrommel.org.internal.Json;

/**
 * 当存在冲突操作正在执行时抛出的异常（对应 HTTP 409）。
 */
public class ConflictException extends FisProxyException {
    private final Map<String, Object> existingOperation;

    public ConflictException(int status, Map<String, ?> payload) {
        super(status, payload);
        Object existing = this.payload().get("existingOperation");
        this.existingOperation = (existing instanceof Map<?, ?>) ? Json.freeze(Json.asObject((Map<?, ?>) existing)) : null;
    }

    public Map<String, Object> existingOperation() {
        return existingOperation;
    }
}
