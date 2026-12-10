package dev.vonrommel.org.exception;

import java.util.LinkedHashMap;
import java.util.Map;
import dev.vonrommel.org.model.Operation;

/**
 * 轮询等待异步操作完成超时时抛出的异常。
 */
public class OperationTimeoutException extends FisProxyException {
    private final String operationId;
    private final Operation last;

    public OperationTimeoutException(String operationId, Operation last) {
        super(408, payloadOf(operationId));
        this.operationId = operationId;
        this.last = last;
    }

    public String operationId() {
        return operationId;
    }

    public Operation last() {
        return last;
    }

    private static Map<String, Object> payloadOf(String operationId) {
        Map<String, Object> payload = new LinkedHashMap<String, Object>();
        payload.put("errorCode", "OPERATION_TIMEOUT");
        payload.put("message", "operation " + operationId + " did not finish in time");
        return payload;
    }
}
