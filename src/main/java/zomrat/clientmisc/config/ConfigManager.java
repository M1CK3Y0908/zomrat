package zomrat.clientmisc.config;

import zomrat.Zomrat;
import zomrat.clientother.util.text.ChatUtil;
import java.util.List;

public class ConfigManager {
    public static List<String> getConfigs() {
        return zomrat.clientmisc.backend.WebClient.getConfigNames();
    }

    public static void saveConfig(String name) {
        Config config = new Config(name, true);
        config.save();
    }

    public static void loadConfig(String name) {
        Config config = new Config(name, false);
        config.load();
    }

    public static void deleteConfig(String name) {
        boolean success = zomrat.clientmisc.backend.WebClient.deleteConfig(name);
        if (success) {
            ChatUtil.sendFormatted(String.format("%sDeleted local config &c&o%s&r&r", Zomrat.clientName, name));
        } else {
            ChatUtil.sendFormatted(String.format("%sFailed to delete local config &c&o%s&r&r", Zomrat.clientName, name));
        }
    }

    private static final java.util.Map<String, com.google.gson.JsonObject> CACHED_SCRIPT_PRESETS = new java.util.concurrent.ConcurrentHashMap<>();

    public static void cacheScriptPreset(String scriptName, com.google.gson.JsonObject data) {
        if (scriptName != null && data != null) {
            CACHED_SCRIPT_PRESETS.put(scriptName.toLowerCase(), data);
        }
    }

    public static void applyCachedPresetIfExists(zomrat.clientlua.LuaScript script) {
        if (script == null) return;
        com.google.gson.JsonObject data = CACHED_SCRIPT_PRESETS.get(script.getName().toLowerCase());
        if (data == null && script.getFile() != null) {
            data = CACHED_SCRIPT_PRESETS.get(script.getFile().getName().replace(".lua", "").toLowerCase());
        }
        if (data != null) {
            for (zomrat.clientother.property.Property<?> prop : script.getProperties()) {
                if (data.has(prop.getName())) {
                    try {
                        prop.read(data);
                    } catch (Exception ignored) {}
                }
            }
            if (data.has("enabled")) {
                script.setEnabled(data.get("enabled").getAsBoolean());
            }
        }
    }
}
