package zomrat;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import zomrat.clientmisc.config.Config;
import zomrat.clientmisc.config.GuiConfig;
import zomrat.clientmisc.event.EventManager;
import zomrat.clientother.management.*;
import zomrat.clientother.module.Module;
import zomrat.clientother.module.ModuleManager;
import zomrat.clientother.module.modules.*;

import zomrat.clientother.property.Property;
import zomrat.clientother.property.PropertyManager;


import java.io.InputStreamReader;
import java.lang.reflect.Field;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Objects;

public class Zomrat {
    public static String name = "Zomrat";
    public static String clientName = "&7[&cZomrat&7]&r ";
    public static String version = "0.0.3";
    public static String CL_DEV = "xing_diao|M1CK3Y";
    public static String FD_DEV = "M1CK3Y|Hans";
    public static String BK_DEV = "xing_diao";
    public static zomrat.clientmisc.backend.WebClient webClient;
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
    public static zomrat.clientvisual.font.FontManager fontManager;
    public static zomrat.clientlua.ScriptManager scriptManager;

    public Zomrat() {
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
        fontManager = new zomrat.clientvisual.font.FontManager();
        fontManager.init();
        scriptManager = zomrat.clientlua.ScriptManager.getInstance();
        scriptManager.init();
        EventManager.register(rotationManager);
        EventManager.register(floatManager);
        EventManager.register(blinkManager);
        EventManager.register(delayManager);
        EventManager.register(lagManager);
        EventManager.register(moduleManager);
        EventManager.register(new zomrat.clientmisc.aiassistant.AiGameTracker());
        EventManager.register(zomrat.clientother.zombies.engine.ZombiesDetectionEngine.getInstance());
        moduleManager.modules.put(Rage.class, new Rage());
        moduleManager.modules.put(Chams.class, new Chams());
        moduleManager.modules.put(ESP.class, new ESP());
                moduleManager.modules.put(DownedESP.class, new DownedESP());
        moduleManager.modules.put(FullBright.class, new FullBright());
        moduleManager.modules.put(GuiModule.class, new GuiModule());
        moduleManager.modules.put(HUD.class, new HUD());
        moduleManager.modules.put(BabyZombieWarning.class, new BabyZombieWarning());
        // moduleManager.modules.put(XRay.class, new XRay());

        moduleManager.modules.put(AutoRevive.class, new AutoRevive());
                moduleManager.modules.put(DroppedPowerUpESP.class, new DroppedPowerUpESP());
                moduleManager.modules.put(LastMobWarning.class, new LastMobWarning());
        moduleManager.modules.put(NameTags.class, new NameTags());
        moduleManager.modules.put(NoHurtCam.class, new NoHurtCam());
        moduleManager.modules.put(Radar.class, new Radar());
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
        
        net.minecraftforge.common.MinecraftForge.EVENT_BUS.register(new zomrat.clientvisual.ui.accountmanager.Events());
        
        try {
            org.lwjgl.opengl.Display.setTitle(Zomrat.name + " v" + Zomrat.version);
            
            java.io.InputStream is16 = net.minecraft.client.Minecraft.getMinecraft().getResourceManager().getResource(new net.minecraft.util.ResourceLocation("zomrat/icon_16x16.png")).getInputStream();
            java.io.InputStream is32 = net.minecraft.client.Minecraft.getMinecraft().getResourceManager().getResource(new net.minecraft.util.ResourceLocation("zomrat/icon_32x32.png")).getInputStream();
            
            if (is16 != null && is32 != null) {
                java.nio.ByteBuffer[] icons = new java.nio.ByteBuffer[]{readImageToBuffer(is16), readImageToBuffer(is32)};
                org.lwjgl.opengl.Display.setIcon(icons);
            }
        } catch (Exception e) {
            System.out.println("[Zomrat] Failed to set window icon or title: " + e.getMessage());
        }

        // Offline build: remote version checks are disabled.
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
