package dev.vonrommel.org.model;

import java.util.Collections;
import java.util.Map;
import dev.vonrommel.org.internal.DecimalStrings;
import dev.vonrommel.org.internal.Json;

/**
 * 用户账户余额数据模型。
 * 所有货币与点数字段均为十进制字符串表示，请勿转换为浮点数以防精度丢失。
 */
public final class Balances {
    private final String servicePoint;
    private final String nfaCoin;
    private final String subscriptionPass;
    private final Map<String, Object> raw;

    public Balances(String servicePoint, String nfaCoin, String subscriptionPass, Map<String, Object> raw) {
        this.servicePoint = DecimalStrings.stringify(servicePoint);
        this.nfaCoin = DecimalStrings.stringify(nfaCoin);
        this.subscriptionPass = DecimalStrings.stringify(subscriptionPass);
        this.raw = raw == null ? Collections.<String, Object>emptyMap() : Json.freeze(raw);
    }

    public static Balances fromMapping(Object value) {
        if (!(value instanceof Map<?, ?>)) {
            return new Balances("0", "0", "0", Collections.<String, Object>emptyMap());
        }
        Map<String, Object> payload = Json.asObject((Map<?, ?>) value);
        return new Balances(
                DecimalStrings.stringify(payload.get("service_point")),
                DecimalStrings.stringify(payload.get("nfa_coin")),
                DecimalStrings.stringify(payload.get("subscription_pass")),
                payload);
    }

    public String servicePoint() {
        return servicePoint;
    }

    public String nfaCoin() {
        return nfaCoin;
    }

    public String subscriptionPass() {
        return subscriptionPass;
    }

    public Map<String, Object> raw() {
        return raw;
    }
}
