/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.client.gui;

import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiListExtended;
import net.minecraft.client.gui.GuiOptionsRowList;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.resources.I18n;
import net.minecraft.client.settings.GameSettings;

public class GuiVideoSettings
extends GuiScreen {
    private GuiScreen parentGuiScreen;
    protected String screenTitle = "Video Settings";
    private GameSettings guiGameSettings;
    private GuiListExtended optionsRowList;
    private static final GameSettings.Options[] videoOptions = new GameSettings.Options[]{GameSettings.Options.GRAPHICS, GameSettings.Options.RENDER_DISTANCE, GameSettings.Options.AMBIENT_OCCLUSION, GameSettings.Options.FRAMERATE_LIMIT, GameSettings.Options.ANAGLYPH, GameSettings.Options.VIEW_BOBBING, GameSettings.Options.GUI_SCALE, GameSettings.Options.GAMMA, GameSettings.Options.RENDER_CLOUDS, GameSettings.Options.PARTICLES, GameSettings.Options.USE_FULLSCREEN, GameSettings.Options.ENABLE_VSYNC, GameSettings.Options.MIPMAP_LEVELS, GameSettings.Options.BLOCK_ALTERNATIVES, GameSettings.Options.USE_VBO, GameSettings.Options.ENTITY_SHADOWS};

    public GuiVideoSettings(GuiScreen guiScreen, GameSettings gameSettings) {
        this.parentGuiScreen = guiScreen;
        this.guiGameSettings = gameSettings;
    }

    @Override
    public void initGui() {
        this.screenTitle = I18n.format("options.videoTitle", new Object[0]);
        this.buttonList.clear();
        this.buttonList.add(new GuiButton(200, this.width / 2 - 100, this.height - 27, I18n.format("gui.done", new Object[0])));
        if (!OpenGlHelper.vboSupported) {
            GameSettings.Options[] optionsArray = new GameSettings.Options[videoOptions.length - 1];
            int \u26032 = 0;
            for (GameSettings.Options options : videoOptions) {
                if (options == GameSettings.Options.USE_VBO) break;
                optionsArray[\u26032] = options;
                ++\u26032;
            }
            this.optionsRowList = new GuiOptionsRowList(this.mc, this.width, this.height, 32, this.height - 32, 25, optionsArray);
        } else {
            this.optionsRowList = new GuiOptionsRowList(this.mc, this.width, this.height, 32, this.height - 32, 25, videoOptions);
        }
    }

    @Override
    public void handleMouseInput() {
        super.handleMouseInput();
        this.optionsRowList.handleMouseInput();
    }

    @Override
    protected void actionPerformed(GuiButton guiButton) {
        if (!guiButton.enabled) {
            return;
        }
        if (guiButton.id == 200) {
            this.mc.gameSettings.saveOptions();
            this.mc.displayGuiScreen(this.parentGuiScreen);
        }
    }

    @Override
    protected void mouseClicked(int n, int n2, int n3) {
        \u2603 = this.guiGameSettings.guiScale;
        super.mouseClicked(n, n2, n3);
        this.optionsRowList.mouseClicked(n, n2, n3);
        if (this.guiGameSettings.guiScale != \u2603) {
            ScaledResolution scaledResolution = new ScaledResolution(this.mc);
            int \u26032 = scaledResolution.getScaledWidth();
            int \u26033 = scaledResolution.getScaledHeight();
            this.setWorldAndResolution(this.mc, \u26032, \u26033);
        }
    }

    @Override
    protected void mouseReleased(int n, int n2, int n3) {
        \u2603 = this.guiGameSettings.guiScale;
        super.mouseReleased(n, n2, n3);
        this.optionsRowList.mouseReleased(n, n2, n3);
        if (this.guiGameSettings.guiScale != \u2603) {
            ScaledResolution scaledResolution = new ScaledResolution(this.mc);
            int \u26032 = scaledResolution.getScaledWidth();
            int \u26033 = scaledResolution.getScaledHeight();
            this.setWorldAndResolution(this.mc, \u26032, \u26033);
        }
    }

    @Override
    public void drawScreen(int n, int n2, float f) {
        this.drawDefaultBackground();
        this.optionsRowList.drawScreen(n, n2, f);
        this.drawCenteredString(this.fontRendererObj, this.screenTitle, this.width / 2, 5, 0xFFFFFF);
        super.drawScreen(n, n2, f);
    }
}

