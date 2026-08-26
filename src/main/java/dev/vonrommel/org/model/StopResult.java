package dev.vonrommel.org.model;

import java.util.Collections;
import java.util.Map;
import dev.vonrommel.org.internal.DecimalStrings;
import dev.vonrommel.org.internal.Json;

/**
 * 停止计费与结算结果数据模型。
 */
public final class StopResult {
    private final int duration;
    private final String deduction;
    private final Map<String, Object> session;
    private final int canceledOperations;
    private final Map<String, Object> raw;

    public StopResult(
            int duration,
            String deduction,
            Map<String, Object> session,
            int canceledOperations,
            Map<String, Object> raw) {
        this.duration = duration;
        this.deduction = DecimalStrings.stringify(deduction);
        this.session = session == null ? null : Json.freeze(session);
        this.canceledOperations = canceledOperations;
        this.raw = raw == null ? Collections.<String, Object>emptyMap() : Json.freeze(raw);
    }

    public static StopResult fromResponse(Map<String, Object> payload) {
        int duration = 0;
        Object durVal = payload.get("duration");
        if (durVal instanceof Number) {
            duration = ((Number) durVal).intValue();
        }
        int canceled = 0;
        Object cancVal = payload.get("canceledOperations");
        if (cancVal instanceof Number) {
            canceled = ((Number) cancVal).intValue();
        }
        Object sessionValue = payload.get("session");
        Map<String, Object> session = sessionValue instanceof Map<?, ?> ? Json.asObject((Map<?, ?>) sessionValue) : null;
        return new StopResult(
                duration,
                DecimalStrings.stringify(payload.get("deduction")),
                session,
                canceled,
                payload);
    }

    public int duration() {
        return duration;
    }

    public String deduction() {
        return deduction;
    }

    public Map<String, Object> session() {
        return session;
    }

    public int canceledOperations() {
        return canceledOperations;
    }

    public Map<String, Object> raw() {
        return raw;
    }
}
