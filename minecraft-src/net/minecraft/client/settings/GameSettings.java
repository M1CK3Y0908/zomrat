/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.google.common.collect.ImmutableSet
 *  com.google.common.collect.Lists
 *  com.google.common.collect.Maps
 *  com.google.common.collect.Sets
 *  com.google.gson.Gson
 *  org.apache.commons.lang3.ArrayUtils
 *  org.apache.logging.log4j.LogManager
 *  org.apache.logging.log4j.Logger
 *  org.lwjgl.input.Keyboard
 *  org.lwjgl.input.Mouse
 *  org.lwjgl.opengl.Display
 */
package net.minecraft.client.settings;

import com.google.common.collect.ImmutableSet;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.collect.Sets;
import com.google.gson.Gson;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.PrintWriter;
import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.minecraft.client.Minecraft;
import net.minecraft.client.audio.SoundCategory;
import net.minecraft.client.gui.GuiNewChat;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.client.resources.I18n;
import net.minecraft.client.settings.KeyBinding;
import net.minecraft.client.stream.TwitchStream;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EnumPlayerModelParts;
import net.minecraft.network.play.client.C15PacketClientSettings;
import net.minecraft.util.MathHelper;
import net.minecraft.world.EnumDifficulty;
import org.apache.commons.lang3.ArrayUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.lwjgl.input.Keyboard;
import org.lwjgl.input.Mouse;
import org.lwjgl.opengl.Display;

public class GameSettings {
    private static final Logger logger = LogManager.getLogger();
    private static final Gson gson = new Gson();
    private static final ParameterizedType typeListString = new ParameterizedType(){

        @Override
        public Type[] getActualTypeArguments() {
            return new Type[]{String.class};
        }

        @Override
        public Type getRawType() {
            return List.class;
        }

        @Override
        public Type getOwnerType() {
            return null;
        }
    };
    private static final String[] GUISCALES = new String[]{"options.guiScale.auto", "options.guiScale.small", "options.guiScale.normal", "options.guiScale.large"};
    private static final String[] PARTICLES = new String[]{"options.particles.all", "options.particles.decreased", "options.particles.minimal"};
    private static final String[] AMBIENT_OCCLUSIONS = new String[]{"options.ao.off", "options.ao.min", "options.ao.max"};
    private static final String[] STREAM_COMPRESSIONS = new String[]{"options.stream.compression.low", "options.stream.compression.medium", "options.stream.compression.high"};
    private static final String[] STREAM_CHAT_MODES = new String[]{"options.stream.chat.enabled.streaming", "options.stream.chat.enabled.always", "options.stream.chat.enabled.never"};
    private static final String[] STREAM_CHAT_FILTER_MODES = new String[]{"options.stream.chat.userFilter.all", "options.stream.chat.userFilter.subs", "options.stream.chat.userFilter.mods"};
    private static final String[] STREAM_MIC_MODES = new String[]{"options.stream.mic_toggle.mute", "options.stream.mic_toggle.talk"};
    private static final String[] CLOUDS_TYPES = new String[]{"options.off", "options.graphics.fast", "options.graphics.fancy"};
    public float mouseSensitivity = 0.5f;
    public boolean invertMouse;
    public int renderDistanceChunks = -1;
    public boolean viewBobbing = true;
    public boolean anaglyph;
    public boolean fboEnable = true;
    public int limitFramerate = 120;
    public int clouds = 2;
    public boolean fancyGraphics = true;
    public int ambientOcclusion = 2;
    public List<String> resourcePacks = Lists.newArrayList();
    public List<String> incompatibleResourcePacks = Lists.newArrayList();
    public EntityPlayer.EnumChatVisibility chatVisibility = EntityPlayer.EnumChatVisibility.FULL;
    public boolean chatColours = true;
    public boolean chatLinks = true;
    public boolean chatLinksPrompt = true;
    public float chatOpacity = 1.0f;
    public boolean snooperEnabled = true;
    public boolean fullScreen;
    public boolean enableVsync = true;
    public boolean useVbo = false;
    public boolean allowBlockAlternatives = true;
    public boolean reducedDebugInfo = false;
    public boolean hideServerAddress;
    public boolean advancedItemTooltips;
    public boolean pauseOnLostFocus = true;
    private final Set<EnumPlayerModelParts> setModelParts = Sets.newHashSet((Object[])EnumPlayerModelParts.values());
    public boolean touchscreen;
    public int overrideWidth;
    public int overrideHeight;
    public boolean heldItemTooltips = true;
    public float chatScale = 1.0f;
    public float chatWidth = 1.0f;
    public float chatHeightUnfocused = 0.44366196f;
    public float chatHeightFocused = 1.0f;
    public boolean showInventoryAchievementHint = true;
    public int mipmapLevels = 4;
    private Map<SoundCategory, Float> mapSoundLevels = Maps.newEnumMap(SoundCategory.class);
    public float streamBytesPerPixel = 0.5f;
    public float streamMicVolume = 1.0f;
    public float streamGameVolume = 1.0f;
    public float streamKbps = 0.5412844f;
    public float streamFps = 0.31690142f;
    public int streamCompression = 1;
    public boolean streamSendMetadata = true;
    public String streamPreferredServer = "";
    public int streamChatEnabled = 0;
    public int streamChatUserFilter = 0;
    public int streamMicToggleBehavior = 0;
    public boolean useNativeTransport = true;
    public boolean entityShadows = true;
    public boolean realmsNotifications = true;
    public KeyBinding keyBindForward = new KeyBinding("key.forward", 17, "key.categories.movement");
    public KeyBinding keyBindLeft = new KeyBinding("key.left", 30, "key.categories.movement");
    public KeyBinding keyBindBack = new KeyBinding("key.back", 31, "key.categories.movement");
    public KeyBinding keyBindRight = new KeyBinding("key.right", 32, "key.categories.movement");
    public KeyBinding keyBindJump = new KeyBinding("key.jump", 57, "key.categories.movement");
    public KeyBinding keyBindSneak = new KeyBinding("key.sneak", 42, "key.categories.movement");
    public KeyBinding keyBindSprint = new KeyBinding("key.sprint", 29, "key.categories.movement");
    public KeyBinding keyBindInventory = new KeyBinding("key.inventory", 18, "key.categories.inventory");
    public KeyBinding keyBindUseItem = new KeyBinding("key.use", -99, "key.categories.gameplay");
    public KeyBinding keyBindDrop = new KeyBinding("key.drop", 16, "key.categories.gameplay");
    public KeyBinding keyBindAttack = new KeyBinding("key.attack", -100, "key.categories.gameplay");
    public KeyBinding keyBindPickBlock = new KeyBinding("key.pickItem", -98, "key.categories.gameplay");
    public KeyBinding keyBindChat = new KeyBinding("key.chat", 20, "key.categories.multiplayer");
    public KeyBinding keyBindPlayerList = new KeyBinding("key.playerlist", 15, "key.categories.multiplayer");
    public KeyBinding keyBindCommand = new KeyBinding("key.command", 53, "key.categories.multiplayer");
    public KeyBinding keyBindScreenshot = new KeyBinding("key.screenshot", 60, "key.categories.misc");
    public KeyBinding keyBindTogglePerspective = new KeyBinding("key.togglePerspective", 63, "key.categories.misc");
    public KeyBinding keyBindSmoothCamera = new KeyBinding("key.smoothCamera", 0, "key.categories.misc");
    public KeyBinding keyBindFullscreen = new KeyBinding("key.fullscreen", 87, "key.categories.misc");
    public KeyBinding keyBindSpectatorOutlines = new KeyBinding("key.spectatorOutlines", 0, "key.categories.misc");
    public KeyBinding keyBindStreamStartStop = new KeyBinding("key.streamStartStop", 64, "key.categories.stream");
    public KeyBinding keyBindStreamPauseUnpause = new KeyBinding("key.streamPauseUnpause", 65, "key.categories.stream");
    public KeyBinding keyBindStreamCommercials = new KeyBinding("key.streamCommercial", 0, "key.categories.stream");
    public KeyBinding keyBindStreamToggleMic = new KeyBinding("key.streamToggleMic", 0, "key.categories.stream");
    public KeyBinding[] keyBindsHotbar = new KeyBinding[]{new KeyBinding("key.hotbar.1", 2, "key.categories.inventory"), new KeyBinding("key.hotbar.2", 3, "key.categories.inventory"), new KeyBinding("key.hotbar.3", 4, "key.categories.inventory"), new KeyBinding("key.hotbar.4", 5, "key.categories.inventory"), new KeyBinding("key.hotbar.5", 6, "key.categories.inventory"), new KeyBinding("key.hotbar.6", 7, "key.categories.inventory"), new KeyBinding("key.hotbar.7", 8, "key.categories.inventory"), new KeyBinding("key.hotbar.8", 9, "key.categories.inventory"), new KeyBinding("key.hotbar.9", 10, "key.categories.inventory")};
    public KeyBinding[] keyBindings = (KeyBinding[])ArrayUtils.addAll((Object[])new KeyBinding[]{this.keyBindAttack, this.keyBindUseItem, this.keyBindForward, this.keyBindLeft, this.keyBindBack, this.keyBindRight, this.keyBindJump, this.keyBindSneak, this.keyBindSprint, this.keyBindDrop, this.keyBindInventory, this.keyBindChat, this.keyBindPlayerList, this.keyBindPickBlock, this.keyBindCommand, this.keyBindScreenshot, this.keyBindTogglePerspective, this.keyBindSmoothCamera, this.keyBindStreamStartStop, this.keyBindStreamPauseUnpause, this.keyBindStreamCommercials, this.keyBindStreamToggleMic, this.keyBindFullscreen, this.keyBindSpectatorOutlines}, (Object[])this.keyBindsHotbar);
    protected Minecraft mc;
    private File optionsFile;
    public EnumDifficulty difficulty = EnumDifficulty.NORMAL;
    public boolean hideGUI;
    public int thirdPersonView;
    public boolean showDebugInfo;
    public boolean showDebugProfilerChart;
    public boolean showLagometer;
    public String lastServer = "";
    public boolean smoothCamera;
    public boolean debugCamEnable;
    public float fovSetting = 70.0f;
    public float gammaSetting;
    public float saturation;
    public int guiScale;
    public int particleSetting;
    public String language = "en_US";
    public boolean forceUnicodeFont = false;

    public GameSettings(Minecraft minecraft, File file) {
        this.mc = minecraft;
        this.optionsFile = new File(file, "options.txt");
        if (minecraft.isJava64bit() && Runtime.getRuntime().maxMemory() >= 1000000000L) {
            Options.RENDER_DISTANCE.setValueMax(32.0f);
        } else {
            Options.RENDER_DISTANCE.setValueMax(16.0f);
        }
        this.renderDistanceChunks = minecraft.isJava64bit() ? 12 : 8;
        this.loadOptions();
    }

    public GameSettings() {
    }

    public static String getKeyDisplayString(int n) {
        if (n < 0) {
            return I18n.format("key.mouseButton", n + 101);
        }
        if (n < 256) {
            return Keyboard.getKeyName((int)n);
        }
        return String.format("%c", Character.valueOf((char)(n - 256))).toUpperCase();
    }

    public static boolean isKeyDown(KeyBinding keyBinding) {
        if (keyBinding.getKeyCode() == 0) {
            return false;
        }
        if (keyBinding.getKeyCode() < 0) {
            return Mouse.isButtonDown((int)(keyBinding.getKeyCode() + 100));
        }
        return Keyboard.isKeyDown((int)keyBinding.getKeyCode());
    }

    public void setOptionKeyBinding(KeyBinding keyBinding, int n) {
        keyBinding.setKeyCode(n);
        this.saveOptions();
    }

    public void setOptionFloatValue(Options options2, float f) {
        Options options2;
        if (options2 == Options.SENSITIVITY) {
            this.mouseSensitivity = f;
        }
        if (options2 == Options.FOV) {
            this.fovSetting = f;
        }
        if (options2 == Options.GAMMA) {
            this.gammaSetting = f;
        }
        if (options2 == Options.FRAMERATE_LIMIT) {
            this.limitFramerate = (int)f;
        }
        if (options2 == Options.CHAT_OPACITY) {
            this.chatOpacity = f;
            this.mc.ingameGUI.getChatGUI().refreshChat();
        }
        if (options2 == Options.CHAT_HEIGHT_FOCUSED) {
            this.chatHeightFocused = f;
            this.mc.ingameGUI.getChatGUI().refreshChat();
        }
        if (options2 == Options.CHAT_HEIGHT_UNFOCUSED) {
            this.chatHeightUnfocused = f;
            this.mc.ingameGUI.getChatGUI().refreshChat();
        }
        if (options2 == Options.CHAT_WIDTH) {
            this.chatWidth = f;
            this.mc.ingameGUI.getChatGUI().refreshChat();
        }
        if (options2 == Options.CHAT_SCALE) {
            this.chatScale = f;
            this.mc.ingameGUI.getChatGUI().refreshChat();
        }
        if (options2 == Options.MIPMAP_LEVELS) {
            int n = this.mipmapLevels;
            this.mipmapLevels = (int)f;
            if ((float)n != f) {
                this.mc.getTextureMapBlocks().setMipmapLevels(this.mipmapLevels);
                this.mc.getTextureManager().bindTexture(TextureMap.locationBlocksTexture);
                this.mc.getTextureMapBlocks().setBlurMipmapDirect(false, this.mipmapLevels > 0);
                this.mc.scheduleResourcesRefresh();
            }
        }
        if (options2 == Options.BLOCK_ALTERNATIVES) {
            this.allowBlockAlternatives = !this.allowBlockAlternatives;
            this.mc.renderGlobal.loadRenderers();
        }
        if (options2 == Options.RENDER_DISTANCE) {
            this.renderDistanceChunks = (int)f;
            this.mc.renderGlobal.setDisplayListEntitiesDirty();
        }
        if (options2 == Options.STREAM_BYTES_PER_PIXEL) {
            this.streamBytesPerPixel = f;
        }
        if (options2 == Options.STREAM_VOLUME_MIC) {
            this.streamMicVolume = f;
            this.mc.getTwitchStream().updateStreamVolume();
        }
        if (options2 == Options.STREAM_VOLUME_SYSTEM) {
            this.streamGameVolume = f;
            this.mc.getTwitchStream().updateStreamVolume();
        }
        if (options2 == Options.STREAM_KBPS) {
            this.streamKbps = f;
        }
        if (options2 == Options.STREAM_FPS) {
            this.streamFps = f;
        }
    }

    public void setOptionValue(Options options, int n) {
        if (options == Options.INVERT_MOUSE) {
            boolean bl = this.invertMouse = !this.invertMouse;
        }
        if (options == Options.GUI_SCALE) {
            this.guiScale = this.guiScale + n & 3;
        }
        if (options == Options.PARTICLES) {
            this.particleSetting = (this.particleSetting + n) % 3;
        }
        if (options == Options.VIEW_BOBBING) {
            boolean bl = this.viewBobbing = !this.viewBobbing;
        }
        if (options == Options.RENDER_CLOUDS) {
            this.clouds = (this.clouds + n) % 3;
        }
        if (options == Options.FORCE_UNICODE_FONT) {
            this.forceUnicodeFont = !this.forceUnicodeFont;
            this.mc.fontRendererObj.setUnicodeFlag(this.mc.getLanguageManager().isCurrentLocaleUnicode() || this.forceUnicodeFont);
        }
        if (options == Options.FBO_ENABLE) {
            boolean bl = this.fboEnable = !this.fboEnable;
        }
        if (options == Options.ANAGLYPH) {
            this.anaglyph = !this.anaglyph;
            this.mc.refreshResources();
        }
        if (options == Options.GRAPHICS) {
            this.fancyGraphics = !this.fancyGraphics;
            this.mc.renderGlobal.loadRenderers();
        }
        if (options == Options.AMBIENT_OCCLUSION) {
            this.ambientOcclusion = (this.ambientOcclusion + n) % 3;
            this.mc.renderGlobal.loadRenderers();
        }
        if (options == Options.CHAT_VISIBILITY) {
            this.chatVisibility = EntityPlayer.EnumChatVisibility.getEnumChatVisibility((this.chatVisibility.getChatVisibility() + n) % 3);
        }
        if (options == Options.STREAM_COMPRESSION) {
            this.streamCompression = (this.streamCompression + n) % 3;
        }
        if (options == Options.STREAM_SEND_METADATA) {
            boolean bl = this.streamSendMetadata = !this.streamSendMetadata;
        }
        if (options == Options.STREAM_CHAT_ENABLED) {
            this.streamChatEnabled = (this.streamChatEnabled + n) % 3;
        }
        if (options == Options.STREAM_CHAT_USER_FILTER) {
            this.streamChatUserFilter = (this.streamChatUserFilter + n) % 3;
        }
        if (options == Options.STREAM_MIC_TOGGLE_BEHAVIOR) {
            this.streamMicToggleBehavior = (this.streamMicToggleBehavior + n) % 2;
        }
        if (options == Options.CHAT_COLOR) {
            boolean bl = this.chatColours = !this.chatColours;
        }
        if (options == Options.CHAT_LINKS) {
            boolean bl = this.chatLinks = !this.chatLinks;
        }
        if (options == Options.CHAT_LINKS_PROMPT) {
            boolean bl = this.chatLinksPrompt = !this.chatLinksPrompt;
        }
        if (options == Options.SNOOPER_ENABLED) {
            boolean bl = this.snooperEnabled = !this.snooperEnabled;
        }
        if (options == Options.TOUCHSCREEN) {
            boolean bl = this.touchscreen = !this.touchscreen;
        }
        if (options == Options.USE_FULLSCREEN) {
            boolean bl = this.fullScreen = !this.fullScreen;
            if (this.mc.isFullScreen() != this.fullScreen) {
                this.mc.toggleFullscreen();
            }
        }
        if (options == Options.ENABLE_VSYNC) {
            this.enableVsync = !this.enableVsync;
            Display.setVSyncEnabled((boolean)this.enableVsync);
        }
        if (options == Options.USE_VBO) {
            this.useVbo = !this.useVbo;
            this.mc.renderGlobal.loadRenderers();
        }
        if (options == Options.BLOCK_ALTERNATIVES) {
            this.allowBlockAlternatives = !this.allowBlockAlternatives;
            this.mc.renderGlobal.loadRenderers();
        }
        if (options == Options.REDUCED_DEBUG_INFO) {
            boolean bl = this.reducedDebugInfo = !this.reducedDebugInfo;
        }
        if (options == Options.ENTITY_SHADOWS) {
            boolean bl = this.entityShadows = !this.entityShadows;
        }
        if (options == Options.REALMS_NOTIFICATIONS) {
            this.realmsNotifications = !this.realmsNotifications;
        }
        this.saveOptions();
    }

    public float getOptionFloatValue(Options options) {
        if (options == Options.FOV) {
            return this.fovSetting;
        }
        if (options == Options.GAMMA) {
            return this.gammaSetting;
        }
        if (options == Options.SATURATION) {
            return this.saturation;
        }
        if (options == Options.SENSITIVITY) {
            return this.mouseSensitivity;
        }
        if (options == Options.CHAT_OPACITY) {
            return this.chatOpacity;
        }
        if (options == Options.CHAT_HEIGHT_FOCUSED) {
            return this.chatHeightFocused;
        }
        if (options == Options.CHAT_HEIGHT_UNFOCUSED) {
            return this.chatHeightUnfocused;
        }
        if (options == Options.CHAT_SCALE) {
            return this.chatScale;
        }
        if (options == Options.CHAT_WIDTH) {
            return this.chatWidth;
        }
        if (options == Options.FRAMERATE_LIMIT) {
            return this.limitFramerate;
        }
        if (options == Options.MIPMAP_LEVELS) {
            return this.mipmapLevels;
        }
        if (options == Options.RENDER_DISTANCE) {
            return this.renderDistanceChunks;
        }
        if (options == Options.STREAM_BYTES_PER_PIXEL) {
            return this.streamBytesPerPixel;
        }
        if (options == Options.STREAM_VOLUME_MIC) {
            return this.streamMicVolume;
        }
        if (options == Options.STREAM_VOLUME_SYSTEM) {
            return this.streamGameVolume;
        }
        if (options == Options.STREAM_KBPS) {
            return this.streamKbps;
        }
        if (options == Options.STREAM_FPS) {
            return this.streamFps;
        }
        return 0.0f;
    }

    public boolean getOptionOrdinalValue(Options options) {
        switch (options) {
            case INVERT_MOUSE: {
                return this.invertMouse;
            }
            case VIEW_BOBBING: {
                return this.viewBobbing;
            }
            case ANAGLYPH: {
                return this.anaglyph;
            }
            case FBO_ENABLE: {
                return this.fboEnable;
            }
            case CHAT_COLOR: {
                return this.chatColours;
            }
            case CHAT_LINKS: {
                return this.chatLinks;
            }
            case CHAT_LINKS_PROMPT: {
                return this.chatLinksPrompt;
            }
            case SNOOPER_ENABLED: {
                return this.snooperEnabled;
            }
            case USE_FULLSCREEN: {
                return this.fullScreen;
            }
            case ENABLE_VSYNC: {
                return this.enableVsync;
            }
            case USE_VBO: {
                return this.useVbo;
            }
            case TOUCHSCREEN: {
                return this.touchscreen;
            }
            case STREAM_SEND_METADATA: {
                return this.streamSendMetadata;
            }
            case FORCE_UNICODE_FONT: {
                return this.forceUnicodeFont;
            }
            case BLOCK_ALTERNATIVES: {
                return this.allowBlockAlternatives;
            }
            case REDUCED_DEBUG_INFO: {
                return this.reducedDebugInfo;
            }
            case ENTITY_SHADOWS: {
                return this.entityShadows;
            }
            case REALMS_NOTIFICATIONS: {
                return this.realmsNotifications;
            }
        }
        return false;
    }

    private static String getTranslation(String[] stringArray, int n) {
        if (n < 0 || n >= stringArray.length) {
            n = 0;
        }
        return I18n.format(stringArray[n], new Object[0]);
    }

    public String getKeyBinding(Options options2) {
        Options options2;
        String string = I18n.format(options2.getEnumString(), new Object[0]) + ": ";
        if (options2.getEnumFloat()) {
            float f = this.getOptionFloatValue(options2);
            \u2603 = options2.normalizeValue(f);
            if (options2 == Options.SENSITIVITY) {
                if (\u2603 == 0.0f) {
                    return string + I18n.format("options.sensitivity.min", new Object[0]);
                }
                if (\u2603 == 1.0f) {
                    return string + I18n.format("options.sensitivity.max", new Object[0]);
                }
                return string + (int)(\u2603 * 200.0f) + "%";
            }
            if (options2 == Options.FOV) {
                if (f == 70.0f) {
                    return string + I18n.format("options.fov.min", new Object[0]);
                }
                if (f == 110.0f) {
                    return string + I18n.format("options.fov.max", new Object[0]);
                }
                return string + (int)f;
            }
            if (options2 == Options.FRAMERATE_LIMIT) {
                if (f == options2.valueMax) {
                    return string + I18n.format("options.framerateLimit.max", new Object[0]);
                }
                return string + (int)f + " fps";
            }
            if (options2 == Options.RENDER_CLOUDS) {
                if (f == options2.valueMin) {
                    return string + I18n.format("options.cloudHeight.min", new Object[0]);
                }
                return string + ((int)f + 128);
            }
            if (options2 == Options.GAMMA) {
                if (\u2603 == 0.0f) {
                    return string + I18n.format("options.gamma.min", new Object[0]);
                }
                if (\u2603 == 1.0f) {
                    return string + I18n.format("options.gamma.max", new Object[0]);
                }
                return string + "+" + (int)(\u2603 * 100.0f) + "%";
            }
            if (options2 == Options.SATURATION) {
                return string + (int)(\u2603 * 400.0f) + "%";
            }
            if (options2 == Options.CHAT_OPACITY) {
                return string + (int)(\u2603 * 90.0f + 10.0f) + "%";
            }
            if (options2 == Options.CHAT_HEIGHT_UNFOCUSED) {
                return string + GuiNewChat.calculateChatboxHeight(\u2603) + "px";
            }
            if (options2 == Options.CHAT_HEIGHT_FOCUSED) {
                return string + GuiNewChat.calculateChatboxHeight(\u2603) + "px";
            }
            if (options2 == Options.CHAT_WIDTH) {
                return string + GuiNewChat.calculateChatboxWidth(\u2603) + "px";
            }
            if (options2 == Options.RENDER_DISTANCE) {
                return string + (int)f + " chunks";
            }
            if (options2 == Options.MIPMAP_LEVELS) {
                if (f == 0.0f) {
                    return string + I18n.format("options.off", new Object[0]);
                }
                return string + (int)f;
            }
            if (options2 == Options.STREAM_FPS) {
                return string + TwitchStream.formatStreamFps(\u2603) + " fps";
            }
            if (options2 == Options.STREAM_KBPS) {
                return string + TwitchStream.formatStreamKbps(\u2603) + " Kbps";
            }
            if (options2 == Options.STREAM_BYTES_PER_PIXEL) {
                return string + String.format("%.3f bpp", Float.valueOf(TwitchStream.formatStreamBps(\u2603)));
            }
            if (\u2603 == 0.0f) {
                return string + I18n.format("options.off", new Object[0]);
            }
            return string + (int)(\u2603 * 100.0f) + "%";
        }
        if (options2.getEnumBoolean()) {
            boolean bl = this.getOptionOrdinalValue(options2);
            if (bl) {
                return string + I18n.format("options.on", new Object[0]);
            }
            return string + I18n.format("options.off", new Object[0]);
        }
        if (options2 == Options.GUI_SCALE) {
            return string + GameSettings.getTranslation(GUISCALES, this.guiScale);
        }
        if (options2 == Options.CHAT_VISIBILITY) {
            return string + I18n.format(this.chatVisibility.getResourceKey(), new Object[0]);
        }
        if (options2 == Options.PARTICLES) {
            return string + GameSettings.getTranslation(PARTICLES, this.particleSetting);
        }
        if (options2 == Options.AMBIENT_OCCLUSION) {
            return string + GameSettings.getTranslation(AMBIENT_OCCLUSIONS, this.ambientOcclusion);
        }
        if (options2 == Options.STREAM_COMPRESSION) {
            return string + GameSettings.getTranslation(STREAM_COMPRESSIONS, this.streamCompression);
        }
        if (options2 == Options.STREAM_CHAT_ENABLED) {
            return string + GameSettings.getTranslation(STREAM_CHAT_MODES, this.streamChatEnabled);
        }
        if (options2 == Options.STREAM_CHAT_USER_FILTER) {
            return string + GameSettings.getTranslation(STREAM_CHAT_FILTER_MODES, this.streamChatUserFilter);
        }
        if (options2 == Options.STREAM_MIC_TOGGLE_BEHAVIOR) {
            return string + GameSettings.getTranslation(STREAM_MIC_MODES, this.streamMicToggleBehavior);
        }
        if (options2 == Options.RENDER_CLOUDS) {
            return string + GameSettings.getTranslation(CLOUDS_TYPES, this.clouds);
        }
        if (options2 == Options.GRAPHICS) {
            if (this.fancyGraphics) {
                return string + I18n.format("options.graphics.fancy", new Object[0]);
            }
            String string2 = "options.graphics.fast";
            return string + I18n.format("options.graphics.fast", new Object[0]);
        }
        return string;
    }

    public void loadOptions() {
        try {
            if (!this.optionsFile.exists()) {
                return;
            }
            BufferedReader bufferedReader = new BufferedReader(new FileReader(this.optionsFile));
            String \u26032 = "";
            this.mapSoundLevels.clear();
            while ((\u26032 = bufferedReader.readLine()) != null) {
                try {
                    String[] stringArray = \u26032.split(":");
                    if (stringArray[0].equals("mouseSensitivity")) {
                        this.mouseSensitivity = this.parseFloat(stringArray[1]);
                    }
                    if (stringArray[0].equals("fov")) {
                        this.fovSetting = this.parseFloat(stringArray[1]) * 40.0f + 70.0f;
                    }
                    if (stringArray[0].equals("gamma")) {
                        this.gammaSetting = this.parseFloat(stringArray[1]);
                    }
                    if (stringArray[0].equals("saturation")) {
                        this.saturation = this.parseFloat(stringArray[1]);
                    }
                    if (stringArray[0].equals("invertYMouse")) {
                        this.invertMouse = stringArray[1].equals("true");
                    }
                    if (stringArray[0].equals("renderDistance")) {
                        this.renderDistanceChunks = Integer.parseInt(stringArray[1]);
                    }
                    if (stringArray[0].equals("guiScale")) {
                        this.guiScale = Integer.parseInt(stringArray[1]);
                    }
                    if (stringArray[0].equals("particles")) {
                        this.particleSetting = Integer.parseInt(stringArray[1]);
                    }
                    if (stringArray[0].equals("bobView")) {
                        this.viewBobbing = stringArray[1].equals("true");
                    }
                    if (stringArray[0].equals("anaglyph3d")) {
                        this.anaglyph = stringArray[1].equals("true");
                    }
                    if (stringArray[0].equals("maxFps")) {
                        this.limitFramerate = Integer.parseInt(stringArray[1]);
                    }
                    if (stringArray[0].equals("fboEnable")) {
                        this.fboEnable = stringArray[1].equals("true");
                    }
                    if (stringArray[0].equals("difficulty")) {
                        this.difficulty = EnumDifficulty.getDifficultyEnum(Integer.parseInt(stringArray[1]));
                    }
                    if (stringArray[0].equals("fancyGraphics")) {
                        this.fancyGraphics = stringArray[1].equals("true");
                    }
                    if (stringArray[0].equals("ao")) {
                        this.ambientOcclusion = stringArray[1].equals("true") ? 2 : (stringArray[1].equals("false") ? 0 : Integer.parseInt(stringArray[1]));
                    }
                    if (stringArray[0].equals("renderClouds")) {
                        if (stringArray[1].equals("true")) {
                            this.clouds = 2;
                        } else if (stringArray[1].equals("false")) {
                            this.clouds = 0;
                        } else if (stringArray[1].equals("fast")) {
                            this.clouds = 1;
                        }
                    }
                    if (stringArray[0].equals("resourcePacks")) {
                        this.resourcePacks = (List)gson.fromJson(\u26032.substring(\u26032.indexOf(58) + 1), (Type)typeListString);
                        if (this.resourcePacks == null) {
                            this.resourcePacks = Lists.newArrayList();
                        }
                    }
                    if (stringArray[0].equals("incompatibleResourcePacks")) {
                        this.incompatibleResourcePacks = (List)gson.fromJson(\u26032.substring(\u26032.indexOf(58) + 1), (Type)typeListString);
                        if (this.incompatibleResourcePacks == null) {
                            this.incompatibleResourcePacks = Lists.newArrayList();
                        }
                    }
                    if (stringArray[0].equals("lastServer") && stringArray.length >= 2) {
                        this.lastServer = \u26032.substring(\u26032.indexOf(58) + 1);
                    }
                    if (stringArray[0].equals("lang") && stringArray.length >= 2) {
                        this.language = stringArray[1];
                    }
                    if (stringArray[0].equals("chatVisibility")) {
                        this.chatVisibility = EntityPlayer.EnumChatVisibility.getEnumChatVisibility(Integer.parseInt(stringArray[1]));
                    }
                    if (stringArray[0].equals("chatColors")) {
                        this.chatColours = stringArray[1].equals("true");
                    }
                    if (stringArray[0].equals("chatLinks")) {
                        this.chatLinks = stringArray[1].equals("true");
                    }
                    if (stringArray[0].equals("chatLinksPrompt")) {
                        this.chatLinksPrompt = stringArray[1].equals("true");
                    }
                    if (stringArray[0].equals("chatOpacity")) {
                        this.chatOpacity = this.parseFloat(stringArray[1]);
                    }
                    if (stringArray[0].equals("snooperEnabled")) {
                        this.snooperEnabled = stringArray[1].equals("true");
                    }
                    if (stringArray[0].equals("fullscreen")) {
                        this.fullScreen = stringArray[1].equals("true");
                    }
                    if (stringArray[0].equals("enableVsync")) {
                        this.enableVsync = stringArray[1].equals("true");
                    }
                    if (stringArray[0].equals("useVbo")) {
                        this.useVbo = stringArray[1].equals("true");
                    }
                    if (stringArray[0].equals("hideServerAddress")) {
                        this.hideServerAddress = stringArray[1].equals("true");
                    }
                    if (stringArray[0].equals("advancedItemTooltips")) {
                        this.advancedItemTooltips = stringArray[1].equals("true");
                    }
                    if (stringArray[0].equals("pauseOnLostFocus")) {
                        this.pauseOnLostFocus = stringArray[1].equals("true");
                    }
                    if (stringArray[0].equals("touchscreen")) {
                        this.touchscreen = stringArray[1].equals("true");
                    }
                    if (stringArray[0].equals("overrideHeight")) {
                        this.overrideHeight = Integer.parseInt(stringArray[1]);
                    }
                    if (stringArray[0].equals("overrideWidth")) {
                        this.overrideWidth = Integer.parseInt(stringArray[1]);
                    }
                    if (stringArray[0].equals("heldItemTooltips")) {
                        this.heldItemTooltips = stringArray[1].equals("true");
                    }
                    if (stringArray[0].equals("chatHeightFocused")) {
                        this.chatHeightFocused = this.parseFloat(stringArray[1]);
                    }
                    if (stringArray[0].equals("chatHeightUnfocused")) {
                        this.chatHeightUnfocused = this.parseFloat(stringArray[1]);
                    }
                    if (stringArray[0].equals("chatScale")) {
                        this.chatScale = this.parseFloat(stringArray[1]);
                    }
                    if (stringArray[0].equals("chatWidth")) {
                        this.chatWidth = this.parseFloat(stringArray[1]);
                    }
                    if (stringArray[0].equals("showInventoryAchievementHint")) {
                        this.showInventoryAchievementHint = stringArray[1].equals("true");
                    }
                    if (stringArray[0].equals("mipmapLevels")) {
                        this.mipmapLevels = Integer.parseInt(stringArray[1]);
                    }
                    if (stringArray[0].equals("streamBytesPerPixel")) {
                        this.streamBytesPerPixel = this.parseFloat(stringArray[1]);
                    }
                    if (stringArray[0].equals("streamMicVolume")) {
                        this.streamMicVolume = this.parseFloat(stringArray[1]);
                    }
                    if (stringArray[0].equals("streamSystemVolume")) {
                        this.streamGameVolume = this.parseFloat(stringArray[1]);
                    }
                    if (stringArray[0].equals("streamKbps")) {
                        this.streamKbps = this.parseFloat(stringArray[1]);
                    }
                    if (stringArray[0].equals("streamFps")) {
                        this.streamFps = this.parseFloat(stringArray[1]);
                    }
                    if (stringArray[0].equals("streamCompression")) {
                        this.streamCompression = Integer.parseInt(stringArray[1]);
                    }
                    if (stringArray[0].equals("streamSendMetadata")) {
                        this.streamSendMetadata = stringArray[1].equals("true");
                    }
                    if (stringArray[0].equals("streamPreferredServer") && stringArray.length >= 2) {
                        this.streamPreferredServer = \u26032.substring(\u26032.indexOf(58) + 1);
                    }
                    if (stringArray[0].equals("streamChatEnabled")) {
                        this.streamChatEnabled = Integer.parseInt(stringArray[1]);
                    }
                    if (stringArray[0].equals("streamChatUserFilter")) {
                        this.streamChatUserFilter = Integer.parseInt(stringArray[1]);
                    }
                    if (stringArray[0].equals("streamMicToggleBehavior")) {
                        this.streamMicToggleBehavior = Integer.parseInt(stringArray[1]);
                    }
                    if (stringArray[0].equals("forceUnicodeFont")) {
                        this.forceUnicodeFont = stringArray[1].equals("true");
                    }
                    if (stringArray[0].equals("allowBlockAlternatives")) {
                        this.allowBlockAlternatives = stringArray[1].equals("true");
                    }
                    if (stringArray[0].equals("reducedDebugInfo")) {
                        this.reducedDebugInfo = stringArray[1].equals("true");
                    }
                    if (stringArray[0].equals("useNativeTransport")) {
                        this.useNativeTransport = stringArray[1].equals("true");
                    }
                    if (stringArray[0].equals("entityShadows")) {
                        this.entityShadows = stringArray[1].equals("true");
                    }
                    if (stringArray[0].equals("realmsNotifications")) {
                        this.realmsNotifications = stringArray[1].equals("true");
                    }
                    for (KeyBinding keyBinding : this.keyBindings) {
                        if (!stringArray[0].equals("key_" + keyBinding.getKeyDescription())) continue;
                        keyBinding.setKeyCode(Integer.parseInt(stringArray[1]));
                    }
                    for (SoundCategory soundCategory : SoundCategory.values()) {
                        if (!stringArray[0].equals("soundCategory_" + soundCategory.getCategoryName())) continue;
                        this.mapSoundLevels.put(soundCategory, Float.valueOf(this.parseFloat(stringArray[1])));
                    }
                    for (EnumPlayerModelParts enumPlayerModelParts : EnumPlayerModelParts.values()) {
                        if (!stringArray[0].equals("modelPart_" + enumPlayerModelParts.getPartName())) continue;
                        this.setModelPartEnabled(enumPlayerModelParts, stringArray[1].equals("true"));
                    }
                }
                catch (Exception exception) {
                    logger.warn("Skipping bad option: " + \u26032);
                }
            }
            KeyBinding.resetKeyBindingArrayAndHash();
            bufferedReader.close();
        }
        catch (Exception exception) {
            logger.error("Failed to load options", (Throwable)exception);
        }
    }

    private float parseFloat(String string) {
        if (string.equals("true")) {
            return 1.0f;
        }
        if (string.equals("false")) {
            return 0.0f;
        }
        return Float.parseFloat(string);
    }

    public void saveOptions() {
        try {
            PrintWriter printWriter = new PrintWriter(new FileWriter(this.optionsFile));
            printWriter.println("invertYMouse:" + this.invertMouse);
            printWriter.println("mouseSensitivity:" + this.mouseSensitivity);
            printWriter.println("fov:" + (this.fovSetting - 70.0f) / 40.0f);
            printWriter.println("gamma:" + this.gammaSetting);
            printWriter.println("saturation:" + this.saturation);
            printWriter.println("renderDistance:" + this.renderDistanceChunks);
            printWriter.println("guiScale:" + this.guiScale);
            printWriter.println("particles:" + this.particleSetting);
            printWriter.println("bobView:" + this.viewBobbing);
            printWriter.println("anaglyph3d:" + this.anaglyph);
            printWriter.println("maxFps:" + this.limitFramerate);
            printWriter.println("fboEnable:" + this.fboEnable);
            printWriter.println("difficulty:" + this.difficulty.getDifficultyId());
            printWriter.println("fancyGraphics:" + this.fancyGraphics);
            printWriter.println("ao:" + this.ambientOcclusion);
            switch (this.clouds) {
                case 2: {
                    printWriter.println("renderClouds:true");
                    break;
                }
                case 1: {
                    printWriter.println("renderClouds:fast");
                    break;
                }
                case 0: {
                    printWriter.println("renderClouds:false");
                }
            }
            printWriter.println("resourcePacks:" + gson.toJson(this.resourcePacks));
            printWriter.println("incompatibleResourcePacks:" + gson.toJson(this.incompatibleResourcePacks));
            printWriter.println("lastServer:" + this.lastServer);
            printWriter.println("lang:" + this.language);
            printWriter.println("chatVisibility:" + this.chatVisibility.getChatVisibility());
            printWriter.println("chatColors:" + this.chatColours);
            printWriter.println("chatLinks:" + this.chatLinks);
            printWriter.println("chatLinksPrompt:" + this.chatLinksPrompt);
            printWriter.println("chatOpacity:" + this.chatOpacity);
            printWriter.println("snooperEnabled:" + this.snooperEnabled);
            printWriter.println("fullscreen:" + this.fullScreen);
            printWriter.println("enableVsync:" + this.enableVsync);
            printWriter.println("useVbo:" + this.useVbo);
            printWriter.println("hideServerAddress:" + this.hideServerAddress);
            printWriter.println("advancedItemTooltips:" + this.advancedItemTooltips);
            printWriter.println("pauseOnLostFocus:" + this.pauseOnLostFocus);
            printWriter.println("touchscreen:" + this.touchscreen);
            printWriter.println("overrideWidth:" + this.overrideWidth);
            printWriter.println("overrideHeight:" + this.overrideHeight);
            printWriter.println("heldItemTooltips:" + this.heldItemTooltips);
            printWriter.println("chatHeightFocused:" + this.chatHeightFocused);
            printWriter.println("chatHeightUnfocused:" + this.chatHeightUnfocused);
            printWriter.println("chatScale:" + this.chatScale);
            printWriter.println("chatWidth:" + this.chatWidth);
            printWriter.println("showInventoryAchievementHint:" + this.showInventoryAchievementHint);
            printWriter.println("mipmapLevels:" + this.mipmapLevels);
            printWriter.println("streamBytesPerPixel:" + this.streamBytesPerPixel);
            printWriter.println("streamMicVolume:" + this.streamMicVolume);
            printWriter.println("streamSystemVolume:" + this.streamGameVolume);
            printWriter.println("streamKbps:" + this.streamKbps);
            printWriter.println("streamFps:" + this.streamFps);
            printWriter.println("streamCompression:" + this.streamCompression);
            printWriter.println("streamSendMetadata:" + this.streamSendMetadata);
            printWriter.println("streamPreferredServer:" + this.streamPreferredServer);
            printWriter.println("streamChatEnabled:" + this.streamChatEnabled);
            printWriter.println("streamChatUserFilter:" + this.streamChatUserFilter);
            printWriter.println("streamMicToggleBehavior:" + this.streamMicToggleBehavior);
            printWriter.println("forceUnicodeFont:" + this.forceUnicodeFont);
            printWriter.println("allowBlockAlternatives:" + this.allowBlockAlternatives);
            printWriter.println("reducedDebugInfo:" + this.reducedDebugInfo);
            printWriter.println("useNativeTransport:" + this.useNativeTransport);
            printWriter.println("entityShadows:" + this.entityShadows);
            printWriter.println("realmsNotifications:" + this.realmsNotifications);
            for (KeyBinding keyBinding : this.keyBindings) {
                printWriter.println("key_" + keyBinding.getKeyDescription() + ":" + keyBinding.getKeyCode());
            }
            for (SoundCategory soundCategory : SoundCategory.values()) {
                printWriter.println("soundCategory_" + soundCategory.getCategoryName() + ":" + this.getSoundLevel(soundCategory));
            }
            for (EnumPlayerModelParts enumPlayerModelParts : EnumPlayerModelParts.values()) {
                printWriter.println("modelPart_" + enumPlayerModelParts.getPartName() + ":" + this.setModelParts.contains((Object)enumPlayerModelParts));
            }
            printWriter.close();
        }
        catch (Exception exception) {
            logger.error("Failed to save options", (Throwable)exception);
        }
        this.sendSettingsToServer();
    }

    public float getSoundLevel(SoundCategory soundCategory) {
        if (this.mapSoundLevels.containsKey((Object)soundCategory)) {
            return this.mapSoundLevels.get((Object)soundCategory).floatValue();
        }
        return 1.0f;
    }

    public void setSoundLevel(SoundCategory soundCategory, float f) {
        this.mc.getSoundHandler().setSoundLevel(soundCategory, f);
        this.mapSoundLevels.put(soundCategory, Float.valueOf(f));
    }

    public void sendSettingsToServer() {
        if (this.mc.thePlayer != null) {
            int n = 0;
            for (EnumPlayerModelParts enumPlayerModelParts : this.setModelParts) {
                n |= enumPlayerModelParts.getPartMask();
            }
            this.mc.thePlayer.sendQueue.addToSendQueue(new C15PacketClientSettings(this.language, this.renderDistanceChunks, this.chatVisibility, this.chatColours, n));
        }
    }

    public Set<EnumPlayerModelParts> getModelParts() {
        return ImmutableSet.copyOf(this.setModelParts);
    }

    public void setModelPartEnabled(EnumPlayerModelParts enumPlayerModelParts, boolean bl) {
        if (bl) {
            this.setModelParts.add(enumPlayerModelParts);
        } else {
            this.setModelParts.remove((Object)enumPlayerModelParts);
        }
        this.sendSettingsToServer();
    }

    public void switchModelPartEnabled(EnumPlayerModelParts enumPlayerModelParts) {
        if (!this.getModelParts().contains((Object)enumPlayerModelParts)) {
            this.setModelParts.add(enumPlayerModelParts);
        } else {
            this.setModelParts.remove((Object)enumPlayerModelParts);
        }
        this.sendSettingsToServer();
    }

    public int shouldRenderClouds() {
        if (this.renderDistanceChunks >= 4) {
            return this.clouds;
        }
        return 0;
    }

    public boolean isUsingNativeTransport() {
        return this.useNativeTransport;
    }

    public static enum Options {
        INVERT_MOUSE("options.invertMouse", false, true),
        SENSITIVITY("options.sensitivity", true, false),
        FOV("options.fov", true, false, 30.0f, 110.0f, 1.0f),
        GAMMA("options.gamma", true, false),
        SATURATION("options.saturation", true, false),
        RENDER_DISTANCE("options.renderDistance", true, false, 2.0f, 16.0f, 1.0f),
        VIEW_BOBBING("options.viewBobbing", false, true),
        ANAGLYPH("options.anaglyph", false, true),
        FRAMERATE_LIMIT("options.framerateLimit", true, false, 10.0f, 260.0f, 10.0f),
        FBO_ENABLE("options.fboEnable", false, true),
        RENDER_CLOUDS("options.renderClouds", false, false),
        GRAPHICS("options.graphics", false, false),
        AMBIENT_OCCLUSION("options.ao", false, false),
        GUI_SCALE("options.guiScale", false, false),
        PARTICLES("options.particles", false, false),
        CHAT_VISIBILITY("options.chat.visibility", false, false),
        CHAT_COLOR("options.chat.color", false, true),
        CHAT_LINKS("options.chat.links", false, true),
        CHAT_OPACITY("options.chat.opacity", true, false),
        CHAT_LINKS_PROMPT("options.chat.links.prompt", false, true),
        SNOOPER_ENABLED("options.snooper", false, true),
        USE_FULLSCREEN("options.fullscreen", false, true),
        ENABLE_VSYNC("options.vsync", false, true),
        USE_VBO("options.vbo", false, true),
        TOUCHSCREEN("options.touchscreen", false, true),
        CHAT_SCALE("options.chat.scale", true, false),
        CHAT_WIDTH("options.chat.width", true, false),
        CHAT_HEIGHT_FOCUSED("options.chat.height.focused", true, false),
        CHAT_HEIGHT_UNFOCUSED("options.chat.height.unfocused", true, false),
        MIPMAP_LEVELS("options.mipmapLevels", true, false, 0.0f, 4.0f, 1.0f),
        FORCE_UNICODE_FONT("options.forceUnicodeFont", false, true),
        STREAM_BYTES_PER_PIXEL("options.stream.bytesPerPixel", true, false),
        STREAM_VOLUME_MIC("options.stream.micVolumne", true, false),
        STREAM_VOLUME_SYSTEM("options.stream.systemVolume", true, false),
        STREAM_KBPS("options.stream.kbps", true, false),
        STREAM_FPS("options.stream.fps", true, false),
        STREAM_COMPRESSION("options.stream.compression", false, false),
        STREAM_SEND_METADATA("options.stream.sendMetadata", false, true),
        STREAM_CHAT_ENABLED("options.stream.chat.enabled", false, false),
        STREAM_CHAT_USER_FILTER("options.stream.chat.userFilter", false, false),
        STREAM_MIC_TOGGLE_BEHAVIOR("options.stream.micToggleBehavior", false, false),
        BLOCK_ALTERNATIVES("options.blockAlternatives", false, true),
        REDUCED_DEBUG_INFO("options.reducedDebugInfo", false, true),
        ENTITY_SHADOWS("options.entityShadows", false, true),
        REALMS_NOTIFICATIONS("options.realmsNotifications", false, true);

        private final boolean enumFloat;
        private final boolean enumBoolean;
        private final String enumString;
        private final float valueStep;
        private float valueMin;
        private float valueMax;

        public static Options getEnumOptions(int n) {
            for (Options options : Options.values()) {
                if (options.returnEnumOrdinal() != n) continue;
                return options;
            }
            return null;
        }

        private Options(String string2, boolean bl, boolean bl2) {
            this(string2, bl, bl2, 0.0f, 1.0f, 0.0f);
        }

        private Options(String string2, boolean bl, boolean bl2, float f, float f2, float f3) {
            this.enumString = string2;
            this.enumFloat = bl;
            this.enumBoolean = bl2;
            this.valueMin = f;
            this.valueMax = f2;
            this.valueStep = f3;
        }

        public boolean getEnumFloat() {
            return this.enumFloat;
        }

        public boolean getEnumBoolean() {
            return this.enumBoolean;
        }

        public int returnEnumOrdinal() {
            return this.ordinal();
        }

        public String getEnumString() {
            return this.enumString;
        }

        public float getValueMax() {
            return this.valueMax;
        }

        public void setValueMax(float f) {
            this.valueMax = f;
        }

        public float normalizeValue(float f) {
            return MathHelper.clamp_float((this.snapToStepClamp(f) - this.valueMin) / (this.valueMax - this.valueMin), 0.0f, 1.0f);
        }

        public float denormalizeValue(float f) {
            return this.snapToStepClamp(this.valueMin + (this.valueMax - this.valueMin) * MathHelper.clamp_float(f, 0.0f, 1.0f));
        }

        public float snapToStepClamp(float f) {
            f = this.snapToStep(f);
            return MathHelper.clamp_float(f, this.valueMin, this.valueMax);
        }

        protected float snapToStep(float f) {
            if (this.valueStep > 0.0f) {
                f = this.valueStep * (float)Math.round(f / this.valueStep);
            }
            return f;
        }
    }
}

