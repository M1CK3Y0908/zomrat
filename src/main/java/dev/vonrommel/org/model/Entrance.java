package dev.vonrommel.org.model;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import dev.vonrommel.org.internal.Json;

/**
 * 代理连接入口数据模型。
 * 纯动态解析来自 FisProxy 官方 API 的节点名称、地区、端口及延迟状态。
 */
public final class Entrance {
    private final String id;
    private final String name;
    private final String host;
    private final String address;
    private final Map<String, Object> raw;

    public Entrance(String id, String name, String host, String address, Map<String, Object> raw) {
        this.id = id;
        this.name = name;
        this.host = host;
        this.address = address;
        this.raw = raw == null ? Collections.<String, Object>emptyMap() : Json.freeze(raw);
    }

    public static Entrance fromMapping(Object value) {
        if (!(value instanceof Map<?, ?>)) {
            return new Entrance("", "", "", "", Collections.<String, Object>emptyMap());
        }
        Map<String, Object> payload = Json.asObject((Map<?, ?>) value);

        // 动态提取节点显示名称（优先使用后端下发的真实名称）
        String name = stringify(payload.get("name"));
        if (name.isEmpty()) name = stringify(payload.get("title"));
        if (name.isEmpty()) name = stringify(payload.get("displayName"));
        if (name.isEmpty()) name = stringify(payload.get("display_name"));
        if (name.isEmpty()) name = stringify(payload.get("label"));
        if (name.isEmpty()) name = stringify(payload.get("region"));
        if (name.isEmpty()) name = stringify(payload.get("regionName"));
        if (name.isEmpty()) name = stringify(payload.get("region_name"));
        if (name.isEmpty()) name = stringify(payload.get("area"));
        if (name.isEmpty()) name = stringify(payload.get("location"));
        if (name.isEmpty()) name = stringify(payload.get("city"));
        if (name.isEmpty()) name = stringify(payload.get("id"));

        String host = stringify(payload.get("host"));
        if (host.isEmpty()) host = stringify(payload.get("ip"));
        if (host.isEmpty()) host = stringify(payload.get("serverIp"));

        String address = stringify(payload.get("address"));
        if (address.isEmpty()) address = stringify(payload.get("entrance"));
        if (address.isEmpty()) address = stringify(payload.get("entranceAddress"));
        if (address.isEmpty() && !host.isEmpty()) {
            Object portObj = payload.get("port");
            if (portObj == null) portObj = payload.get("serverPort");
            if (portObj == null) portObj = payload.get("server_port");
            if (portObj != null) {
                address = host + ":" + portObj;
            } else {
                address = host;
            }
        }

        return new Entrance(
                stringify(payload.get("id")),
                name,
                host,
                address,
                payload);
    }

    public static Entrance fromAddress(String address, String name) {
        if (address == null || address.trim().isEmpty()) {
            return null;
        }
        String clean = address.trim();
        String host = clean;
        int port = 25565;
        if (clean.contains(":")) {
            String[] parts = clean.split(":");
            host = parts[0].trim();
            try {
                port = Integer.parseInt(parts[1].trim());
            } catch (Exception ignored) {
            }
        }
        Map<String, Object> map = new LinkedHashMap<String, Object>();
        map.put("address", clean);
        map.put("host", host);
        map.put("port", port);
        String finalName = name != null && !name.trim().isEmpty() ? name.trim() : "当前节点";
        map.put("name", finalName);
        return new Entrance("active", finalName, host, clean, map);
    }

    public String id() {
        return id;
    }

    public String name() {
        return name;
    }

    public String host() {
        return host;
    }

    public String address() {
        return address;
    }

    public Map<String, Object> raw() {
        return raw;
    }

    /**
     * 为节点注入当前加速会话的个人用户专属识别前缀代码。
     * 例如：us.shtx.fisx.uk -> 2dadbad8c.us.shtx.fisx.uk
     */
    public Entrance withSessionPrefix(String prefix) {
        if (prefix == null || prefix.trim().isEmpty()) {
            return this;
        }
        String p = prefix.trim();
        String currentHost = hostOnly();
        if (currentHost.isEmpty() || currentHost.startsWith(p + ".")) {
            return this;
        }
        String newHost = p + "." + currentHost;
        int port = port();
        String newAddr = newHost + ":" + port;
        Map<String, Object> newMap = new LinkedHashMap<String, Object>(this.raw);
        newMap.put("host", newHost);
        newMap.put("address", newAddr);
        return new Entrance(this.id, this.name, newHost, newAddr, newMap);
    }

    /**
     * 动态获取节点地区/名称（纯动态读取 API 数据，不写死任何静态地区）
     */
    public String region() {
        if (name != null && !name.trim().isEmpty()) {
            return name.trim();
        }
        if (raw.containsKey("region") && raw.get("region") != null) {
            String r = String.valueOf(raw.get("region")).trim();
            if (!r.isEmpty()) return r;
        }
        if (raw.containsKey("regionName") && raw.get("regionName") != null) {
            String r = String.valueOf(raw.get("regionName")).trim();
            if (!r.isEmpty()) return r;
        }
        if (raw.containsKey("region_name") && raw.get("region_name") != null) {
            String r = String.valueOf(raw.get("region_name")).trim();
            if (!r.isEmpty()) return r;
        }
        if (raw.containsKey("area") && raw.get("area") != null) {
            String r = String.valueOf(raw.get("area")).trim();
            if (!r.isEmpty()) return r;
        }
        if (raw.containsKey("location") && raw.get("location") != null) {
            String r = String.valueOf(raw.get("location")).trim();
            if (!r.isEmpty()) return r;
        }
        if (raw.containsKey("city") && raw.get("city") != null) {
            String r = String.valueOf(raw.get("city")).trim();
            if (!r.isEmpty()) return r;
        }
        if (raw.containsKey("province") && raw.get("province") != null) {
            String r = String.valueOf(raw.get("province")).trim();
            if (!r.isEmpty()) return r;
        }
        if (raw.containsKey("country") && raw.get("country") != null) {
            String r = String.valueOf(raw.get("country")).trim();
            if (!r.isEmpty()) return r;
        }
        if (id != null && !id.trim().isEmpty()) {
            return id.trim();
        }
        return "节点";
    }

    /**
     * 动态获取节点端口号（支持非 25565 的自定义业务端口）
     */
    public int port() {
        if (raw.containsKey("port") && raw.get("port") != null) {
            try {
                return Integer.parseInt(String.valueOf(raw.get("port")).trim());
            } catch (Exception ignored) {
            }
        }
        if (raw.containsKey("serverPort") && raw.get("serverPort") != null) {
            try {
                return Integer.parseInt(String.valueOf(raw.get("serverPort")).trim());
            } catch (Exception ignored) {
            }
        }
        if (raw.containsKey("server_port") && raw.get("server_port") != null) {
            try {
                return Integer.parseInt(String.valueOf(raw.get("server_port")).trim());
            } catch (Exception ignored) {
            }
        }
        if (raw.containsKey("entrancePort") && raw.get("entrancePort") != null) {
            try {
                return Integer.parseInt(String.valueOf(raw.get("entrancePort")).trim());
            } catch (Exception ignored) {
            }
        }
        if (address != null && address.contains(":")) {
            try {
                String[] parts = address.split(":");
                return Integer.parseInt(parts[1].trim());
            } catch (Exception ignored) {
            }
        }
        if (host != null && host.contains(":")) {
            try {
                String[] parts = host.split(":");
                return Integer.parseInt(parts[1].trim());
            } catch (Exception ignored) {
            }
        }
        return 25565;
    }

    public String hostOnly() {
        if (host != null && !host.trim().isEmpty()) {
            if (host.contains(":")) {
                return host.split(":")[0].trim();
            }
            return host.trim();
        }
        if (address != null && !address.trim().isEmpty()) {
            if (address.contains(":")) {
                return address.split(":")[0].trim();
            }
            return address.trim();
        }
        return "";
    }

    public String fullAddress() {
        String h = hostOnly();
        if (h.isEmpty()) {
            return address != null ? address : "";
        }
        int p = port();
        return h + ":" + p;
    }

    public String displayLabel() {
        return "[" + region() + "] " + fullAddress();
    }

    /**
     * 动态获取节点延迟与状态描述 (如: 延迟 17ms · 稳定 / 延迟暂无数据)
     */
    public String statusText() {
        Object pingVal = raw.get("ping");
        if (pingVal == null) pingVal = raw.get("latency");
        if (pingVal == null) pingVal = raw.get("delay");
        if (pingVal == null) pingVal = raw.get("delayMs");

        Object qualityVal = raw.get("quality");
        if (qualityVal == null) qualityVal = raw.get("status");
        if (qualityVal == null) qualityVal = raw.get("state");

        if (pingVal != null && !String.valueOf(pingVal).trim().isEmpty()) {
            String pStr = String.valueOf(pingVal).trim();
            String qStr = qualityVal != null && !String.valueOf(qualityVal).trim().isEmpty() ? " · " + qualityVal : "";
            return "延迟 " + pStr + (pStr.endsWith("ms") ? "" : "ms") + qStr;
        }
        if (qualityVal != null && !String.valueOf(qualityVal).trim().isEmpty()) {
            return String.valueOf(qualityVal).trim();
        }
        return "延迟暂无数据";
    }

    private static String stringify(Object value) {
        return value == null ? "" : String.valueOf(value);
    }
}
