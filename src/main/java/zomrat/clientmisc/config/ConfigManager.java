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




}

