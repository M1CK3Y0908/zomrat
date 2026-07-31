package arcadium;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import arcadium.config.Config;
import arcadium.config.GuiConfig;
import arcadium.event.EventManager;
import arcadium.management.*;
import arcadium.module.Module;
import arcadium.module.ModuleManager;
import arcadium.module.modules.*;

import arcadium.property.Property;
import arcadium.property.PropertyManager;


import java.io.InputStreamReader;
import java.lang.reflect.Field;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Objects;

public class Arcadium {
    public static String name = "Arcadium";
    public static String clientName = "&7[&cArcadium&7]&r ";
    public static String version = "0.0.1";
    public static arcadium.auth.WebClient webClient;
    public static RotationManager rotationManager;
    public static FloatManager floatManager;
    public static BlinkManager blinkManager;
    public static DelayManager delayManager;
    public static LagManager lagManager;
    public static PlayerStateManager playerStateManager;
    public static FriendManager friendManager;
    public static TargetManager targetManager;
    public static PropertyManager propertyManager;
    public static ModuleManager moduleManager;
    public static arcadium.font.FontManager fontManager;

    public Arcadium() {
        this.init();
    }

    public void init() {
        rotationManager = new RotationManager();
        floatManager = new FloatManager();
        blinkManager = new BlinkManager();
        delayManager = new DelayManager();
        lagManager = new LagManager();
        playerStateManager = new PlayerStateManager();
        friendManager = new FriendManager();
        targetManager = new TargetManager();
        propertyManager = new PropertyManager();
        moduleManager = new ModuleManager();
        fontManager = new arcadium.font.FontManager();
        fontManager.init();
        EventManager.register(rotationManager);
        EventManager.register(floatManager);
        EventManager.register(blinkManager);
        EventManager.register(delayManager);
        EventManager.register(lagManager);
        EventManager.register(moduleManager);
        moduleManager.modules.put(RageBot.class, new RageBot());
        moduleManager.modules.put(Chams.class, new Chams());
        moduleManager.modules.put(ESP.class, new ESP());
        moduleManager.modules.put(TeamESP.class, new TeamESP());
        moduleManager.modules.put(DownedESP.class, new DownedESP());
        moduleManager.modules.put(FullBright.class, new FullBright());
        moduleManager.modules.put(GuiModule.class, new GuiModule());
        moduleManager.modules.put(HUD.class, new HUD());
        moduleManager.modules.put(BabyZombieWarning.class, new BabyZombieWarning());

        moduleManager.modules.put(AutoRevive.class, new AutoRevive());
        moduleManager.modules.put(ItemESP.class, new ItemESP());
        moduleManager.modules.put(NameTags.class, new NameTags());
        moduleManager.modules.put(NoHurtCam.class, new NoHurtCam());
        moduleManager.modules.put(Radar.class, new Radar());
        moduleManager.modules.put(Tracers.class, new Tracers());
        moduleManager.modules.put(ViewClip.class, new ViewClip());
        moduleManager.modules.put(BulletTrails.class, new BulletTrails());
        moduleManager.modules.put(ClientTheme.class, new ClientTheme());
        for (Module module : moduleManager.modules.values()) {
            ArrayList<Property<?>> properties = new ArrayList<>();
            for (final Field field : module.getClass().getDeclaredFields()) {
                field.setAccessible(true);
                final Object obj;
                try {
                    obj = field.get(module);
                } catch (IllegalAccessException e) {
                    throw new RuntimeException(e);
                }
                if (obj instanceof Property<?>) {
                    ((Property<?>) obj).setOwner(module);
                    properties.add((Property<?>) obj);
                }
            }
            propertyManager.properties.put(module.getClass(), properties);
            EventManager.register(module);
        }
        Config config = new Config("default", true);
        config.load();
        if (friendManager.file.exists()) {
            friendManager.load();
        }
        if (targetManager.file.exists()) {
            targetManager.load();
        }
        GuiConfig.init();
        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            config.save();
            GuiConfig.save();
        }));

        // Check version
        new Thread(() -> {
            try {
                java.net.URL url = new java.net.URL(arcadium.auth.WebClient.API_BASE + "/client/status");
                java.net.HttpURLConnection conn = (java.net.HttpURLConnection) url.openConnection();
                conn.setRequestMethod("GET");
                if (conn.getResponseCode() == 200) {
                    java.io.BufferedReader br = new java.io.BufferedReader(new java.io.InputStreamReader(conn.getInputStream(), "utf-8"));
                    StringBuilder response = new StringBuilder();
                    String line;
                    while ((line = br.readLine()) != null) response.append(line.trim());
                    com.google.gson.JsonObject res = new com.google.gson.JsonParser().parse(response.toString()).getAsJsonObject();
                    if (res.has("success") && res.get("success").getAsBoolean()) {
                        com.google.gson.JsonObject settings = res.getAsJsonObject("settings");
                        if (settings.has("client_version")) {
                            String cloudVersion = settings.get("client_version").getAsString();
                            if (!version.equals(cloudVersion)) {
                                try {
                                    if (java.awt.SystemTray.isSupported()) {
                                        java.awt.SystemTray tray = java.awt.SystemTray.getSystemTray();
                                        java.awt.Image image = new java.awt.image.BufferedImage(1, 1, java.awt.image.BufferedImage.TYPE_INT_ARGB);
                                        java.awt.TrayIcon trayIcon = new java.awt.TrayIcon(image, "Arcadium");
                                        trayIcon.setImageAutoSize(true);
                                        tray.add(trayIcon);
                                        trayIcon.displayMessage("Arcadium 更新提示", "发现新版本 " + cloudVersion + "！\n请前往官网下载最新版本！", java.awt.TrayIcon.MessageType.WARNING);
                                        // 延迟 3 秒，让系统通知有时间显示，然后直接崩溃
                                        Thread.sleep(3000);
                                    }
                                } catch (Exception ex) {}
                                
                                try {
                                    Class<?> fmlClass = Class.forName("net.minecraftforge.fml.common.FMLCommonHandler");
                                    Object instance = fmlClass.getMethod("instance").invoke(null);
                                    fmlClass.getMethod("exitJava", int.class, boolean.class).invoke(instance, 0, true);
                                } catch (Exception e) {
                                    // Fallback to Unsafe crash if FML reflection fails
                                    try {
                                        java.lang.reflect.Field f = sun.misc.Unsafe.class.getDeclaredField("theUnsafe");
                                        f.setAccessible(true);
                                        sun.misc.Unsafe unsafe = (sun.misc.Unsafe) f.get(null);
                                        unsafe.putAddress(0, 0); // Segfault
                                    } catch (Exception ex) {}
                                }
                            }
                        }
                    }
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }).start();
    }
}
