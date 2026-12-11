/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.google.common.collect.Lists
 *  org.apache.commons.io.Charsets
 *  org.apache.logging.log4j.LogManager
 *  org.apache.logging.log4j.Logger
 *  org.lwjgl.opengl.GL11
 *  org.lwjgl.opengl.GLContext
 *  org.lwjgl.util.glu.Project
 */
package net.minecraft.client.gui;

import com.google.common.collect.Lists;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.URI;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.Random;
import java.util.concurrent.atomic.AtomicInteger;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiButtonLanguage;
import net.minecraft.client.gui.GuiConfirmOpenLink;
import net.minecraft.client.gui.GuiLanguage;
import net.minecraft.client.gui.GuiMultiplayer;
import net.minecraft.client.gui.GuiOptions;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.GuiSelectWorld;
import net.minecraft.client.gui.GuiYesNo;
import net.minecraft.client.gui.GuiYesNoCallback;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.WorldRenderer;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.client.resources.I18n;
import net.minecraft.client.settings.GameSettings;
import net.minecraft.realms.RealmsBridge;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.MathHelper;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.demo.DemoWorldServer;
import net.minecraft.world.storage.ISaveFormat;
import net.minecraft.world.storage.WorldInfo;
import org.apache.commons.io.Charsets;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GLContext;
import org.lwjgl.util.glu.Project;

public class GuiMainMenu
extends GuiScreen
implements GuiYesNoCallback {
    private static final AtomicInteger field_175373_f = new AtomicInteger(0);
    private static final Logger logger = LogManager.getLogger();
    private static final Random RANDOM = new Random();
    private float updateCounter;
    private String splashText = "missingno";
    private GuiButton buttonResetDemo;
    private int panoramaTimer;
    private DynamicTexture viewportTexture;
    private boolean field_175375_v = true;
    private final Object threadLock = new Object();
    private String openGLWarning1;
    private String openGLWarning2 = field_96138_a;
    private String openGLWarningLink;
    private static final ResourceLocation splashTexts = new ResourceLocation("texts/splashes.txt");
    private static final ResourceLocation minecraftTitleTextures = new ResourceLocation("textures/gui/title/minecraft.png");
    private static final ResourceLocation[] titlePanoramaPaths = new ResourceLocation[]{new ResourceLocation("textures/gui/title/background/panorama_0.png"), new ResourceLocation("textures/gui/title/background/panorama_1.png"), new ResourceLocation("textures/gui/title/background/panorama_2.png"), new ResourceLocation("textures/gui/title/background/panorama_3.png"), new ResourceLocation("textures/gui/title/background/panorama_4.png"), new ResourceLocation("textures/gui/title/background/panorama_5.png")};
    public static final String field_96138_a = "Please click " + (Object)((Object)EnumChatFormatting.UNDERLINE) + "here" + (Object)((Object)EnumChatFormatting.RESET) + " for more information.";
    private int field_92024_r;
    private int field_92023_s;
    private int field_92022_t;
    private int field_92021_u;
    private int field_92020_v;
    private int field_92019_w;
    private ResourceLocation backgroundTexture;
    private GuiButton realmsButton;
    private boolean field_183502_L = false;
    private GuiScreen field_183503_M;

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    public GuiMainMenu() {
        BufferedReader \u26032 = null;
        try {
            String string;
            ArrayList arrayList = Lists.newArrayList();
            \u26032 = new BufferedReader(new InputStreamReader(Minecraft.getMinecraft().getResourceManager().getResource(splashTexts).getInputStream(), Charsets.UTF_8));
            while ((string = \u26032.readLine()) != null) {
                if ((string = string.trim()).isEmpty()) continue;
                arrayList.add(string);
            }
            if (!arrayList.isEmpty()) {
                do {
                    this.splashText = (String)arrayList.get(RANDOM.nextInt(arrayList.size()));
                } while (this.splashText.hashCode() == 125780783);
            }
        }
        catch (IOException iOException) {
        }
        finally {
            if (\u26032 != null) {
                try {
                    \u26032.close();
                }
                catch (IOException iOException) {}
            }
        }
        this.updateCounter = RANDOM.nextFloat();
        this.openGLWarning1 = "";
        if (!GLContext.getCapabilities().OpenGL20 && !OpenGlHelper.areShadersSupported()) {
            this.openGLWarning1 = I18n.format("title.oldgl1", new Object[0]);
            this.openGLWarning2 = I18n.format("title.oldgl2", new Object[0]);
            this.openGLWarningLink = "https://help.mojang.com/customer/portal/articles/325948?ref=game";
        }
    }

    private boolean func_183501_a() {
        return Minecraft.getMinecraft().gameSettings.getOptionOrdinalValue(GameSettings.Options.REALMS_NOTIFICATIONS) && this.field_183503_M != null;
    }

    @Override
    public void updateScreen() {
        ++this.panoramaTimer;
        if (this.func_183501_a()) {
            this.field_183503_M.updateScreen();
        }
    }

    @Override
    public boolean doesGuiPauseGame() {
        return false;
    }

    @Override
    protected void keyTyped(char c, int n) {
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    @Override
    public void initGui() {
        this.viewportTexture = new DynamicTexture(256, 256);
        this.backgroundTexture = this.mc.getTextureManager().getDynamicTextureLocation("background", this.viewportTexture);
        Calendar calendar = Calendar.getInstance();
        calendar.setTime(new Date());
        if (calendar.get(2) + 1 == 12 && calendar.get(5) == 24) {
            this.splashText = "Merry X-mas!";
        } else if (calendar.get(2) + 1 == 1 && calendar.get(5) == 1) {
            this.splashText = "Happy new year!";
        } else if (calendar.get(2) + 1 == 10 && calendar.get(5) == 31) {
            this.splashText = "OOoooOOOoooo! Spooky!";
        }
        int \u26032 = 24;
        int \u26033 = this.height / 4 + 48;
        if (this.mc.isDemo()) {
            this.addDemoButtons(\u26033, 24);
        } else {
            this.addSingleplayerMultiplayerButtons(\u26033, 24);
        }
        this.buttonList.add(new GuiButton(0, this.width / 2 - 100, \u26033 + 72 + 12, 98, 20, I18n.format("menu.options", new Object[0])));
        this.buttonList.add(new GuiButton(4, this.width / 2 + 2, \u26033 + 72 + 12, 98, 20, I18n.format("menu.quit", new Object[0])));
        this.buttonList.add(new GuiButtonLanguage(5, this.width / 2 - 124, \u26033 + 72 + 12));
        Object object = this.threadLock;
        synchronized (object) {
            this.field_92023_s = this.fontRendererObj.getStringWidth(this.openGLWarning1);
            this.field_92024_r = this.fontRendererObj.getStringWidth(this.openGLWarning2);
            int n = Math.max(this.field_92023_s, this.field_92024_r);
            this.field_92022_t = (this.width - n) / 2;
            this.field_92021_u = ((GuiButton)this.buttonList.get((int)0)).yPosition - 24;
            this.field_92020_v = this.field_92022_t + n;
            this.field_92019_w = this.field_92021_u + 24;
        }
        this.mc.setConnectedToRealms(false);
        if (Minecraft.getMinecraft().gameSettings.getOptionOrdinalValue(GameSettings.Options.REALMS_NOTIFICATIONS) && !this.field_183502_L) {
            RealmsBridge realmsBridge = new RealmsBridge();
            this.field_183503_M = realmsBridge.getNotificationScreen(this);
            this.field_183502_L = true;
        }
        if (this.func_183501_a()) {
            this.field_183503_M.setGuiSize(this.width, this.height);
            this.field_183503_M.initGui();
        }
    }

    private void addSingleplayerMultiplayerButtons(int n, int n2) {
        this.buttonList.add(new GuiButton(1, this.width / 2 - 100, n, I18n.format("menu.singleplayer", new Object[0])));
        this.buttonList.add(new GuiButton(2, this.width / 2 - 100, n + n2 * 1, I18n.format("menu.multiplayer", new Object[0])));
        this.realmsButton = new GuiButton(14, this.width / 2 - 100, n + n2 * 2, I18n.format("menu.online", new Object[0]));
        this.buttonList.add(this.realmsButton);
    }

    private void addDemoButtons(int n, int n2) {
        this.buttonList.add(new GuiButton(11, this.width / 2 - 100, n, I18n.format("menu.playdemo", new Object[0])));
        this.buttonResetDemo = new GuiButton(12, this.width / 2 - 100, n + n2 * 1, I18n.format("menu.resetdemo", new Object[0]));
        this.buttonList.add(this.buttonResetDemo);
        ISaveFormat iSaveFormat = this.mc.getSaveLoader();
        WorldInfo \u26032 = iSaveFormat.getWorldInfo("Demo_World");
        if (\u26032 == null) {
            this.buttonResetDemo.enabled = false;
        }
    }

    @Override
    protected void actionPerformed(GuiButton guiButton) {
        if (guiButton.id == 0) {
            this.mc.displayGuiScreen(new GuiOptions(this, this.mc.gameSettings));
        }
        if (guiButton.id == 5) {
            this.mc.displayGuiScreen(new GuiLanguage(this, this.mc.gameSettings, this.mc.getLanguageManager()));
        }
        if (guiButton.id == 1) {
            this.mc.displayGuiScreen(new GuiSelectWorld(this));
        }
        if (guiButton.id == 2) {
            this.mc.displayGuiScreen(new GuiMultiplayer(this));
        }
        if (guiButton.id == 14 && this.realmsButton.visible) {
            this.switchToRealms();
        }
        if (guiButton.id == 4) {
            this.mc.shutdown();
        }
        if (guiButton.id == 11) {
            this.mc.launchIntegratedServer("Demo_World", "Demo_World", DemoWorldServer.demoWorldSettings);
        }
        if (guiButton.id == 12 && (\u2603 = (\u2603 = this.mc.getSaveLoader()).getWorldInfo("Demo_World")) != null) {
            GuiYesNo guiYesNo = GuiSelectWorld.makeDeleteWorldYesNo(this, \u2603.getWorldName(), 12);
            this.mc.displayGuiScreen(guiYesNo);
        }
    }

    private void switchToRealms() {
        RealmsBridge realmsBridge = new RealmsBridge();
        realmsBridge.switchToRealms(this);
    }

    @Override
    public void confirmClicked(boolean bl, int n2) {
        int n2;
        if (bl && n2 == 12) {
            ISaveFormat iSaveFormat = this.mc.getSaveLoader();
            iSaveFormat.flushCache();
            iSaveFormat.deleteWorldDirectory("Demo_World");
            this.mc.displayGuiScreen(this);
        } else if (n2 == 13) {
            if (bl) {
                try {
                    Class<?> clazz = Class.forName("java.awt.Desktop");
                    Object \u26032 = clazz.getMethod("getDesktop", new Class[0]).invoke(null, new Object[0]);
                    clazz.getMethod("browse", URI.class).invoke(\u26032, new URI(this.openGLWarningLink));
                }
                catch (Throwable throwable) {
                    logger.error("Couldn't open link", throwable);
                }
            }
            this.mc.displayGuiScreen(this);
        }
    }

    private void drawPanorama(int n, int n2, float f) {
        Tessellator tessellator = Tessellator.getInstance();
        WorldRenderer \u26032 = tessellator.getWorldRenderer();
        GlStateManager.matrixMode(5889);
        GlStateManager.pushMatrix();
        GlStateManager.loadIdentity();
        Project.gluPerspective((float)120.0f, (float)1.0f, (float)0.05f, (float)10.0f);
        GlStateManager.matrixMode(5888);
        GlStateManager.pushMatrix();
        GlStateManager.loadIdentity();
        GlStateManager.color(1.0f, 1.0f, 1.0f, 1.0f);
        GlStateManager.rotate(180.0f, 1.0f, 0.0f, 0.0f);
        GlStateManager.rotate(90.0f, 0.0f, 0.0f, 1.0f);
        GlStateManager.enableBlend();
        GlStateManager.disableAlpha();
        GlStateManager.disableCull();
        GlStateManager.depthMask(false);
        GlStateManager.tryBlendFuncSeparate(770, 771, 1, 0);
        int \u26033 = 8;
        for (int i = 0; i < \u26033 * \u26033; ++i) {
            GlStateManager.pushMatrix();
            float f2 = ((float)(i % \u26033) / (float)\u26033 - 0.5f) / 64.0f;
            \u2603 = ((float)(i / \u26033) / (float)\u26033 - 0.5f) / 64.0f;
            \u2603 = 0.0f;
            GlStateManager.translate(f2, \u2603, \u2603);
            GlStateManager.rotate(MathHelper.sin(((float)this.panoramaTimer + f) / 400.0f) * 25.0f + 20.0f, 1.0f, 0.0f, 0.0f);
            GlStateManager.rotate(-((float)this.panoramaTimer + f) * 0.1f, 0.0f, 1.0f, 0.0f);
            for (int j = 0; j < 6; ++j) {
                GlStateManager.pushMatrix();
                if (j == 1) {
                    GlStateManager.rotate(90.0f, 0.0f, 1.0f, 0.0f);
                }
                if (j == 2) {
                    GlStateManager.rotate(180.0f, 0.0f, 1.0f, 0.0f);
                }
                if (j == 3) {
                    GlStateManager.rotate(-90.0f, 0.0f, 1.0f, 0.0f);
                }
                if (j == 4) {
                    GlStateManager.rotate(90.0f, 1.0f, 0.0f, 0.0f);
                }
                if (j == 5) {
                    GlStateManager.rotate(-90.0f, 1.0f, 0.0f, 0.0f);
                }
                this.mc.getTextureManager().bindTexture(titlePanoramaPaths[j]);
                \u26032.begin(7, DefaultVertexFormats.POSITION_TEX_COLOR);
                \u2603 = 255 / (i + 1);
                float f3 = 0.0f;
                \u26032.pos(-1.0, -1.0, 1.0).tex(0.0, 0.0).color(255, 255, 255, \u2603).endVertex();
                \u26032.pos(1.0, -1.0, 1.0).tex(1.0, 0.0).color(255, 255, 255, \u2603).endVertex();
                \u26032.pos(1.0, 1.0, 1.0).tex(1.0, 1.0).color(255, 255, 255, \u2603).endVertex();
                \u26032.pos(-1.0, 1.0, 1.0).tex(0.0, 1.0).color(255, 255, 255, \u2603).endVertex();
                tessellator.draw();
                GlStateManager.popMatrix();
            }
            GlStateManager.popMatrix();
            GlStateManager.colorMask(true, true, true, false);
        }
        \u26032.setTranslation(0.0, 0.0, 0.0);
        GlStateManager.colorMask(true, true, true, true);
        GlStateManager.matrixMode(5889);
        GlStateManager.popMatrix();
        GlStateManager.matrixMode(5888);
        GlStateManager.popMatrix();
        GlStateManager.depthMask(true);
        GlStateManager.enableCull();
        GlStateManager.enableDepth();
    }

    private void rotateAndBlurSkybox(float f) {
        this.mc.getTextureManager().bindTexture(this.backgroundTexture);
        GL11.glTexParameteri((int)3553, (int)10241, (int)9729);
        GL11.glTexParameteri((int)3553, (int)10240, (int)9729);
        GL11.glCopyTexSubImage2D((int)3553, (int)0, (int)0, (int)0, (int)0, (int)0, (int)256, (int)256);
        GlStateManager.enableBlend();
        GlStateManager.tryBlendFuncSeparate(770, 771, 1, 0);
        GlStateManager.colorMask(true, true, true, false);
        Tessellator tessellator = Tessellator.getInstance();
        WorldRenderer \u26032 = tessellator.getWorldRenderer();
        \u26032.begin(7, DefaultVertexFormats.POSITION_TEX_COLOR);
        GlStateManager.disableAlpha();
        int \u26033 = 3;
        for (int i = 0; i < \u26033; ++i) {
            float f2 = 1.0f / (float)(i + 1);
            int \u26034 = this.width;
            int \u26035 = this.height;
            \u2603 = (float)(i - \u26033 / 2) / 256.0f;
            \u26032.pos(\u26034, \u26035, this.zLevel).tex(0.0f + \u2603, 1.0).color(1.0f, 1.0f, 1.0f, f2).endVertex();
            \u26032.pos(\u26034, 0.0, this.zLevel).tex(1.0f + \u2603, 1.0).color(1.0f, 1.0f, 1.0f, f2).endVertex();
            \u26032.pos(0.0, 0.0, this.zLevel).tex(1.0f + \u2603, 0.0).color(1.0f, 1.0f, 1.0f, f2).endVertex();
            \u26032.pos(0.0, \u26035, this.zLevel).tex(0.0f + \u2603, 0.0).color(1.0f, 1.0f, 1.0f, f2).endVertex();
        }
        tessellator.draw();
        GlStateManager.enableAlpha();
        GlStateManager.colorMask(true, true, true, true);
    }

    private void renderSkybox(int n, int n2, float f) {
        this.mc.getFramebuffer().unbindFramebuffer();
        GlStateManager.viewport(0, 0, 256, 256);
        this.drawPanorama(n, n2, f);
        this.rotateAndBlurSkybox(f);
        this.rotateAndBlurSkybox(f);
        this.rotateAndBlurSkybox(f);
        this.rotateAndBlurSkybox(f);
        this.rotateAndBlurSkybox(f);
        this.rotateAndBlurSkybox(f);
        this.rotateAndBlurSkybox(f);
        this.mc.getFramebuffer().bindFramebuffer(true);
        GlStateManager.viewport(0, 0, this.mc.displayWidth, this.mc.displayHeight);
        \u2603 = this.width > this.height ? 120.0f / (float)this.width : 120.0f / (float)this.height;
        \u2603 = (float)this.height * \u2603 / 256.0f;
        \u2603 = (float)this.width * \u2603 / 256.0f;
        int n3 = this.width;
        \u2603 = this.height;
        Tessellator \u26032 = Tessellator.getInstance();
        WorldRenderer \u26033 = \u26032.getWorldRenderer();
        \u26033.begin(7, DefaultVertexFormats.POSITION_TEX_COLOR);
        \u26033.pos(0.0, \u2603, this.zLevel).tex(0.5f - \u2603, 0.5f + \u2603).color(1.0f, 1.0f, 1.0f, 1.0f).endVertex();
        \u26033.pos(n3, \u2603, this.zLevel).tex(0.5f - \u2603, 0.5f - \u2603).color(1.0f, 1.0f, 1.0f, 1.0f).endVertex();
        \u26033.pos(n3, 0.0, this.zLevel).tex(0.5f + \u2603, 0.5f - \u2603).color(1.0f, 1.0f, 1.0f, 1.0f).endVertex();
        \u26033.pos(0.0, 0.0, this.zLevel).tex(0.5f + \u2603, 0.5f + \u2603).color(1.0f, 1.0f, 1.0f, 1.0f).endVertex();
        \u26032.draw();
    }

    @Override
    public void drawScreen(int n, int n2, float f) {
        GlStateManager.disableAlpha();
        this.renderSkybox(n, n2, f);
        GlStateManager.enableAlpha();
        Tessellator tessellator = Tessellator.getInstance();
        WorldRenderer \u26032 = tessellator.getWorldRenderer();
        int \u26033 = 274;
        int \u26034 = this.width / 2 - \u26033 / 2;
        int \u26035 = 30;
        this.drawGradientRect(0, 0, this.width, this.height, -2130706433, 0xFFFFFF);
        this.drawGradientRect(0, 0, this.width, this.height, 0, Integer.MIN_VALUE);
        this.mc.getTextureManager().bindTexture(minecraftTitleTextures);
        GlStateManager.color(1.0f, 1.0f, 1.0f, 1.0f);
        if ((double)this.updateCounter < 1.0E-4) {
            this.drawTexturedModalRect(\u26034 + 0, \u26035 + 0, 0, 0, 99, 44);
            this.drawTexturedModalRect(\u26034 + 99, \u26035 + 0, 129, 0, 27, 44);
            this.drawTexturedModalRect(\u26034 + 99 + 26, \u26035 + 0, 126, 0, 3, 44);
            this.drawTexturedModalRect(\u26034 + 99 + 26 + 3, \u26035 + 0, 99, 0, 26, 44);
            this.drawTexturedModalRect(\u26034 + 155, \u26035 + 0, 0, 45, 155, 44);
        } else {
            this.drawTexturedModalRect(\u26034 + 0, \u26035 + 0, 0, 0, 155, 44);
            this.drawTexturedModalRect(\u26034 + 155, \u26035 + 0, 0, 45, 155, 44);
        }
        GlStateManager.pushMatrix();
        GlStateManager.translate(this.width / 2 + 90, 70.0f, 0.0f);
        GlStateManager.rotate(-20.0f, 0.0f, 0.0f, 1.0f);
        float \u26036 = 1.8f - MathHelper.abs(MathHelper.sin((float)(Minecraft.getSystemTime() % 1000L) / 1000.0f * (float)Math.PI * 2.0f) * 0.1f);
        \u26036 = \u26036 * 100.0f / (float)(this.fontRendererObj.getStringWidth(this.splashText) + 32);
        GlStateManager.scale(\u26036, \u26036, \u26036);
        this.drawCenteredString(this.fontRendererObj, this.splashText, 0, -8, -256);
        GlStateManager.popMatrix();
        String \u26037 = "Minecraft 1.8.9";
        if (this.mc.isDemo()) {
            \u26037 = \u26037 + " Demo";
        }
        this.drawString(this.fontRendererObj, \u26037, 2, this.height - 10, -1);
        String \u26038 = "Copyright Mojang AB. Do not distribute!";
        this.drawString(this.fontRendererObj, \u26038, this.width - this.fontRendererObj.getStringWidth(\u26038) - 2, this.height - 10, -1);
        if (this.openGLWarning1 != null && this.openGLWarning1.length() > 0) {
            GuiMainMenu.drawRect(this.field_92022_t - 2, this.field_92021_u - 2, this.field_92020_v + 2, this.field_92019_w - 1, 0x55200000);
            this.drawString(this.fontRendererObj, this.openGLWarning1, this.field_92022_t, this.field_92021_u, -1);
            this.drawString(this.fontRendererObj, this.openGLWarning2, (this.width - this.field_92024_r) / 2, ((GuiButton)this.buttonList.get((int)0)).yPosition - 12, -1);
        }
        super.drawScreen(n, n2, f);
        if (this.func_183501_a()) {
            this.field_183503_M.drawScreen(n, n2, f);
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    @Override
    protected void mouseClicked(int n4, int n2, int n3) {
        super.mouseClicked(n4, n2, n3);
        Object object = this.threadLock;
        synchronized (object) {
            if (this.openGLWarning1.length() > 0 && n4 >= this.field_92022_t && n4 <= this.field_92020_v && n2 >= this.field_92021_u && n2 <= this.field_92019_w) {
                GuiConfirmOpenLink guiConfirmOpenLink = new GuiConfirmOpenLink((GuiYesNoCallback)this, this.openGLWarningLink, 13, true);
                guiConfirmOpenLink.disableSecurityWarning();
                this.mc.displayGuiScreen(guiConfirmOpenLink);
            }
        }
        if (this.func_183501_a()) {
            int n4;
            this.field_183503_M.mouseClicked(n4, n2, n3);
        }
    }

    @Override
    public void onGuiClosed() {
        if (this.field_183503_M != null) {
            this.field_183503_M.onGuiClosed();
        }
    }
}

