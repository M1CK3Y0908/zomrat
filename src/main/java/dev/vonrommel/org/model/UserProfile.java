package dev.vonrommel.org.model;

import java.util.Collections;
import java.util.Map;
import dev.vonrommel.org.internal.Json;

/**
 * 用户个人中心与资产信息数据模型。
 * 对应接口 GET /api/v1/me。
 */
public final class UserProfile {
    private final String id;
    private final String username;
    private final Balances balances;
    private final Map<String, Object> session;
    private final Map<String, Object> raw;

    public UserProfile(
            String id,
            String username,
            Balances balances,
            Map<String, Object> session,
            Map<String, Object> raw) {
        this.id = id;
        this.username = username;
        this.balances = balances;
        this.session = session == null ? null : Json.freeze(session);
        this.raw = raw == null ? Collections.<String, Object>emptyMap() : Json.freeze(raw);
    }

    public static UserProfile fromResponse(Map<String, Object> payload) {
        Object userValue = payload.get("user");
        if (!(userValue instanceof Map<?, ?>)) {
            throw new IllegalArgumentException("missing user object");
        }
        Map<String, Object> user = Json.asObject((Map<?, ?>) userValue);
        Object sessionValue = user.get("session");
        if (!(sessionValue instanceof Map<?, ?>)) {
            sessionValue = user.get("currentSession");
        }
        Map<String, Object> session = sessionValue instanceof Map<?, ?> ? Json.asObject((Map<?, ?>) sessionValue) : null;
        Object usernameValue = user.get("username");
        return new UserProfile(
                stringify(user.get("id")),
                usernameValue instanceof String ? (String) usernameValue : null,
                Balances.fromMapping(user.get("balances")),
                session,
                payload);
    }

    public String id() {
        return id;
    }

    public String username() {
        return username;
    }

    public Balances balances() {
        return balances;
    }

    public Map<String, Object> session() {
        return session;
    }

    public Map<String, Object> raw() {
        return raw;
    }

    private static String stringify(Object value) {
        return value == null ? "" : String.valueOf(value);
    }
}
