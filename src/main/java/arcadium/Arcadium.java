package arcadium;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import arcadium.clientmisc.config.Config;
import arcadium.clientmisc.config.GuiConfig;
import arcadium.clientmisc.event.EventManager;
import arcadium.clientother.management.*;
import arcadium.clientother.module.Module;
import arcadium.clientother.module.ModuleManager;
import arcadium.clientother.module.modules.*;

import arcadium.clientother.property.Property;
import arcadium.clientother.property.PropertyManager;


import java.io.InputStreamReader;
import java.lang.reflect.Field;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Objects;

public class Arcadium {
    public static String name = "Arcadium";
    public static String clientName = "&7[&cArcadium&7]&r ";
    public static String version = "0.0.2";
    public static String CL_DEV = "xing_diao|M1CK3Y";
    public static String FD_DEV = "M1CK3Y|Hans";
    public static String BK_DEV = "xing_diao";
    public static arcadium.clientmisc.backend.WebClient webClient;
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
    public static arcadium.clientvisual.font.FontManager fontManager;
    public static arcadium.clientlua.ScriptManager scriptManager;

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
        fontManager = new arcadium.clientvisual.font.FontManager();
        fontManager.init();
        scriptManager = arcadium.clientlua.ScriptManager.getInstance();
        scriptManager.init();
        EventManager.register(rotationManager);
        EventManager.register(floatManager);
        EventManager.register(blinkManager);
        EventManager.register(delayManager);
        EventManager.register(lagManager);
        EventManager.register(moduleManager);
        EventManager.register(new arcadium.clientmisc.aiassistant.AiGameTracker());
        EventManager.register(arcadium.clientother.zombies.engine.ZombiesDetectionEngine.getInstance());
        moduleManager.modules.put(Rage.class, new Rage());
        moduleManager.modules.put(Chams.class, new Chams());
        moduleManager.modules.put(ESP.class, new ESP());
        moduleManager.modules.put(TeamESP.class, new TeamESP());
        moduleManager.modules.put(DownedESP.class, new DownedESP());
        moduleManager.modules.put(FullBright.class, new FullBright());
        moduleManager.modules.put(GuiModule.class, new GuiModule());
        moduleManager.modules.put(HUD.class, new HUD());
        moduleManager.modules.put(BabyZombieWarning.class, new BabyZombieWarning());
        // moduleManager.modules.put(XRay.class, new XRay());

        moduleManager.modules.put(AutoRevive.class, new AutoRevive());
        moduleManager.modules.put(ItemESP.class, new ItemESP());
        moduleManager.modules.put(DroppedPowerUpESP.class, new DroppedPowerUpESP());
        moduleManager.modules.put(PowerupMobESP.class, new PowerupMobESP());
        moduleManager.modules.put(LastMobWarning.class, new LastMobWarning());
        moduleManager.modules.put(NameTags.class, new NameTags());
        moduleManager.modules.put(NoHurtCam.class, new NoHurtCam());
        moduleManager.modules.put(Radar.class, new Radar());
        moduleManager.modules.put(Tracers.class, new Tracers());
        moduleManager.modules.put(ViewClip.class, new ViewClip());
        moduleManager.modules.put(BulletTrails.class, new BulletTrails());
        moduleManager.modules.put(ClientTheme.class, new ClientTheme());
        moduleManager.modules.put(FlameTrail.class, new FlameTrail());
        moduleManager.modules.put(PerspectiveFollowing.class, new PerspectiveFollowing());
        moduleManager.modules.put(FreeLook.class, new FreeLook());
        moduleManager.modules.put(FreeCam.class, new FreeCam());
        moduleManager.modules.put(GhostTeammates.class, new GhostTeammates());
        moduleManager.modules.put(HologramFixer.class, new HologramFixer());
        moduleManager.modules.put(AiAssistant.class, new AiAssistant());
        moduleManager.modules.put(NameHider.class, new NameHider());
        moduleManager.modules.put(ChatBypass.class, new ChatBypass());
        moduleManager.modules.put(VisualAntiAim.class, new VisualAntiAim());
        moduleManager.modules.put(SkinLayers3D.class, new SkinLayers3D());
        moduleManager.modules.put(ItemPhysics.class, new ItemPhysics());
        moduleManager.modules.put(JumpCircles.class, new JumpCircles());
        moduleManager.modules.put(KillEffect.class, new KillEffect());
        moduleManager.modules.put(TargetMarker.class, new TargetMarker());
        moduleManager.modules.put(BreadCrumbs.class, new BreadCrumbs());
        moduleManager.modules.put(HurtColor.class, new HurtColor());
        moduleManager.modules.put(Ambience.class, new Ambience());
        moduleManager.modules.put(HighLight.class, new HighLight());
        moduleManager.modules.put(Crosshair.class, new Crosshair());
        moduleManager.modules.put(ViewModel.class, new ViewModel());
        moduleManager.modules.put(MotionCamera.class, new MotionCamera());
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
        
        net.minecraftforge.common.MinecraftForge.EVENT_BUS.register(new arcadium.clientvisual.ui.accountmanager.Events());
        
        try {
            org.lwjgl.opengl.Display.setTitle(Arcadium.name + " v" + Arcadium.version);
            
            java.io.InputStream is16 = net.minecraft.client.Minecraft.getMinecraft().getResourceManager().getResource(new net.minecraft.util.ResourceLocation("arcadium/icon_16x16.png")).getInputStream();
            java.io.InputStream is32 = net.minecraft.client.Minecraft.getMinecraft().getResourceManager().getResource(new net.minecraft.util.ResourceLocation("arcadium/icon_32x32.png")).getInputStream();
            
            if (is16 != null && is32 != null) {
                java.nio.ByteBuffer[] icons = new java.nio.ByteBuffer[]{readImageToBuffer(is16), readImageToBuffer(is32)};
                org.lwjgl.opengl.Display.setIcon(icons);
            }
        } catch (Exception e) {
            System.out.println("[Arcadium] Failed to set window icon or title: " + e.getMessage());
        }

        // Check version
        new Thread(() -> {
            try {
                java.net.URL url = new java.net.URL(arcadium.clientmisc.backend.WebClient.API_BASE + "/public/version");
                java.net.HttpURLConnection conn = (java.net.HttpURLConnection) url.openConnection();
                conn.setRequestMethod("GET");
                conn.setConnectTimeout(5000);
                conn.setReadTimeout(5000);
                
                if (conn.getResponseCode() == 200) {
                    java.io.BufferedReader br = new java.io.BufferedReader(new java.io.InputStreamReader(conn.getInputStream(), "utf-8"));
                    StringBuilder response = new StringBuilder();
                    String line;
                    while ((line = br.readLine()) != null) response.append(line.trim());
                    
                    com.google.gson.JsonObject res = new com.google.gson.JsonParser().parse(response.toString()).getAsJsonObject();
                    if (res.has("success") && res.get("success").getAsBoolean()) {
                        if (res.has("version")) {
                            String cloudVersion = res.get("version").getAsString();
                            // If cloud version is empty or matches current version, do nothing
                            if (!cloudVersion.isEmpty() && !version.equals(cloudVersion)) {
                                try {
                                    if (java.awt.SystemTray.isSupported()) {
                                        java.awt.SystemTray tray = java.awt.SystemTray.getSystemTray();
                                        java.awt.Image image = new java.awt.image.BufferedImage(1, 1, java.awt.image.BufferedImage.TYPE_INT_ARGB);
                                        java.awt.TrayIcon trayIcon = new java.awt.TrayIcon(image, "Arcadium");
                                        trayIcon.setImageAutoSize(true);
                                        tray.add(trayIcon);
                                        trayIcon.displayMessage("Arcadium 更新提示", "发现新版本 " + cloudVersion + "！\n请前往官网下载最新版本！", java.awt.TrayIcon.MessageType.WARNING);
                                    }
                                } catch (Exception ex) {}
                                System.out.println("[Arcadium] Version mismatch! Client: " + version + " Cloud: " + cloudVersion + ". Ignoring for development.");
                            }
                        }
                    }
                } else {
                    System.out.println("[Arcadium] Version check returned HTTP " + conn.getResponseCode());
                }
            } catch (Exception e) {
                System.out.println("[Arcadium] Failed to check version.");
                e.printStackTrace();
            }
        }).start();
    }
    
    private java.nio.ByteBuffer readImageToBuffer(java.io.InputStream imageStream) throws java.io.IOException {
        java.awt.image.BufferedImage bufferedimage = javax.imageio.ImageIO.read(imageStream);
        int[] aint = bufferedimage.getRGB(0, 0, bufferedimage.getWidth(), bufferedimage.getHeight(), null, 0, bufferedimage.getWidth());
        java.nio.ByteBuffer bytebuffer = java.nio.ByteBuffer.allocateDirect(4 * aint.length);
        for (int i : aint) {
            bytebuffer.putInt(i << 8 | i >> 24 & 255);
        }
        bytebuffer.flip();
        return bytebuffer;
    }
}
