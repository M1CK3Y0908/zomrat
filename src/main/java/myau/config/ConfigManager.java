package myau.config;

import myau.Myau;
import myau.util.ChatUtil;
import java.util.List;

public class ConfigManager {
    public static List<String> getConfigs() {
        return myau.auth.WebClient.getConfigNames();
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
        boolean success = myau.auth.WebClient.deleteConfig(name);
        if (success) {
            ChatUtil.sendFormatted(String.format("%sDeleted cloud config &c&o%s&r&r", Myau.clientName, name));
        } else {
            ChatUtil.sendFormatted(String.format("%sFailed to delete cloud config &c&o%s&r&r", Myau.clientName, name));
        }
    }
}
