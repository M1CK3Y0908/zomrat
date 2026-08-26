package dev.vonrommel.org.mod.config;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.Reader;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.Map;
import dev.vonrommel.org.internal.Json;

/**
 * FisProxy 本地配置文件管理器。
 * 存储路径: config/fisproxy.json
 */
public class FisProxyConfig {
    private static final String CONFIG_DIR = "C:\\arc.yuzaki.xyz\\Porxy";
    private static final String CONFIG_FILE = "C:\\arc.yuzaki.xyz\\Porxy\\Porxy.json";
    private static final String FALLBACK_FILE = "config/fisproxy.json";

    private static final Object LOCK = new Object();
    private static volatile FisProxyConfig instance;

    private String apiToken = "";
    private String serviceId = "default";
    private String target = "mc.hypixel.net";
    private boolean autoNfa = false;
    private boolean saveToDisk = true;
    private String lastProxyAddress = "";

    private FisProxyConfig() {
    }

    public static FisProxyConfig getInstance() {
        if (instance == null) {
            synchronized (LOCK) {
                if (instance == null) {
                    FisProxyConfig cfg = new FisProxyConfig();
                    cfg.load();
                    instance = cfg;
                }
            }
        }
        return instance;
    }

    public synchronized void load() {
        File file = new File(CONFIG_FILE);
        if (!file.exists()) {
            file = new File(FALLBACK_FILE);
        }
        if (!file.exists()) {
            String envToken = System.getenv("FISPROXY_API_TOKEN");
            if (envToken != null && !envToken.trim().isEmpty()) {
                this.apiToken = envToken.trim();
            }
            return;
        }

        try (Reader reader = new InputStreamReader(new FileInputStream(file), StandardCharsets.UTF_8)) {
            StringBuilder sb = new StringBuilder();
            char[] buf = new char[1024];
            int read;
            while ((read = reader.read(buf)) != -1) {
                sb.append(buf, 0, read);
            }
            String content = sb.toString().trim();
            if (content.isEmpty()) {
                return;
            }
            Map<String, Object> map = Json.parseObject(content);
            if (map.containsKey("apiToken")) {
                this.apiToken = String.valueOf(map.get("apiToken")).trim();
            } else if (map.containsKey("apiKey")) {
                this.apiToken = String.valueOf(map.get("apiKey")).trim();
            }
            if (map.containsKey("serviceId")) {
                this.serviceId = String.valueOf(map.get("serviceId")).trim();
            } else if (map.containsKey("lastServiceId")) {
                this.serviceId = String.valueOf(map.get("lastServiceId")).trim();
            }
            if (map.containsKey("target")) {
                this.target = String.valueOf(map.get("target")).trim();
            }
            if (map.containsKey("autoNfa")) {
                this.autoNfa = Boolean.TRUE.equals(map.get("autoNfa"));
            }
            if (map.containsKey("lastProxyAddress")) {
                this.lastProxyAddress = String.valueOf(map.get("lastProxyAddress")).trim();
            }
            this.saveToDisk = true;
        } catch (Exception ignored) {
        }
    }

    public synchronized void save() {
        if (!saveToDisk) {
            try {
                File file = new File(CONFIG_FILE);
                if (file.exists()) {
                    file.delete();
                }
            } catch (Exception ignored) {
            }
            return;
        }
        try {
            File dir = new File(CONFIG_DIR);
            if (!dir.exists()) {
                dir.mkdirs();
            }
            File file = new File(CONFIG_FILE);
            Map<String, Object> map = new LinkedHashMap<String, Object>();
            map.put("apiToken", apiToken != null ? apiToken : "");
            map.put("apiKey", apiToken != null ? apiToken : "");
            map.put("serviceId", (serviceId == null || serviceId.trim().isEmpty()) ? "default" : serviceId.trim());
            map.put("lastServiceId", (serviceId == null || serviceId.trim().isEmpty()) ? "default" : serviceId.trim());
            map.put("target", (target == null || target.trim().isEmpty()) ? "mc.hypixel.net" : target.trim());
            map.put("autoNfa", autoNfa);
            map.put("lastProxyAddress", lastProxyAddress != null ? lastProxyAddress : "");

            String json = Json.stringify(map);
            try (Writer writer = new OutputStreamWriter(new FileOutputStream(file), StandardCharsets.UTF_8)) {
                writer.write(json);
            }
        } catch (Exception ignored) {
        }
    }

    public synchronized boolean hasApiToken() {
        return apiToken != null && !apiToken.trim().isEmpty();
    }

    public synchronized boolean isSaveToDisk() {
        return saveToDisk;
    }

    public synchronized void setSaveToDisk(boolean saveToDisk) {
        this.saveToDisk = saveToDisk;
    }

    public synchronized String getApiToken() {
        return apiToken != null ? apiToken : "";
    }

    public synchronized void setApiToken(String apiToken) {
        this.apiToken = apiToken != null ? apiToken.trim() : "";
    }

    public synchronized String getServiceId() {
        return (serviceId == null || serviceId.trim().isEmpty()) ? "default" : serviceId.trim();
    }

    public synchronized void setServiceId(String serviceId) {
        this.serviceId = (serviceId != null && !serviceId.trim().isEmpty()) ? serviceId.trim() : "default";
    }

    public synchronized String getTarget() {
        return (target == null || target.trim().isEmpty()) ? "mc.hypixel.net" : target.trim();
    }

    public synchronized void setTarget(String target) {
        this.target = (target != null && !target.trim().isEmpty()) ? target.trim() : "mc.hypixel.net";
    }

    public synchronized boolean isAutoNfa() {
        return autoNfa;
    }

    public synchronized void setAutoNfa(boolean autoNfa) {
        this.autoNfa = autoNfa;
    }

    public synchronized String getLastProxyAddress() {
        return lastProxyAddress != null ? lastProxyAddress : "";
    }

    public synchronized void setLastProxyAddress(String lastProxyAddress) {
        this.lastProxyAddress = lastProxyAddress != null ? lastProxyAddress.trim() : "";
    }
}
