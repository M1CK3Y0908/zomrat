package dev.vonrommel.org.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import dev.vonrommel.org.internal.Json;

/**
 * 会话运行状态与连接入口数据模型。
 */
public final class SessionStatus {
    private final boolean running;
    private final Map<String, Object> session;
    private final String address;
    private final List<Entrance> entrances;
    private final Map<String, Object> raw;

    public SessionStatus(
            boolean running,
            Map<String, Object> session,
            String address,
            List<Entrance> entrances,
            Map<String, Object> raw) {
        this.running = running;
        this.session = session == null ? null : Json.freeze(session);
        this.address = address == null ? "" : address;
        this.entrances = entrances == null ? Collections.<Entrance>emptyList() : Collections.unmodifiableList(new ArrayList<Entrance>(entrances));
        this.raw = raw == null ? Collections.<String, Object>emptyMap() : Json.freeze(raw);
    }

    public static SessionStatus fromResponse(Map<String, Object> payload) {
        boolean running = Boolean.TRUE.equals(payload.get("running"));
        Object sessionValue = payload.get("session");
        Map<String, Object> session = sessionValue instanceof Map<?, ?> ? Json.asObject((Map<?, ?>) sessionValue) : null;
        String address = stringify(payload.get("address"));
        if (address.isEmpty()) {
            address = stringify(payload.get("entrance"));
        }
        List<Entrance> entrances = new ArrayList<Entrance>();
        Object entrancesValue = payload.get("entrances");
        if (entrancesValue instanceof List<?>) {
            for (Object item : (List<?>) entrancesValue) {
                if (item instanceof Map<?, ?>) {
                    entrances.add(Entrance.fromMapping(item));
                }
            }
        }
        return new SessionStatus(running, session, address, entrances, payload);
    }

    public boolean running() {
        return running;
    }

    public Map<String, Object> session() {
        return session;
    }

    public String address() {
        return address;
    }

    public String entrance() {
        return address;
    }

    public List<Entrance> entrances() {
        return entrances;
    }

    public Map<String, Object> raw() {
        return raw;
    }

    private static String stringify(Object value) {
        return value == null ? "" : String.valueOf(value);
    }
}
