/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.apache.logging.log4j.LogManager
 *  org.apache.logging.log4j.Logger
 */
package net.minecraft.client.gui;

import java.net.URI;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.resources.I18n;
import net.minecraft.client.settings.GameSettings;
import net.minecraft.util.ResourceLocation;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class GuiScreenDemo
extends GuiScreen {
    private static final Logger logger = LogManager.getLogger();
    private static final ResourceLocation field_146348_f = new ResourceLocation("textures/gui/demo_background.png");

    @Override
    public void initGui() {
        this.buttonList.clear();
        int n = -16;
        this.buttonList.add(new GuiButton(1, this.width / 2 - 116, this.height / 2 + 62 + n, 114, 20, I18n.format("demo.help.buy", new Object[0])));
        this.buttonList.add(new GuiButton(2, this.width / 2 + 2, this.height / 2 + 62 + n, 114, 20, I18n.format("demo.help.later", new Object[0])));
    }

    @Override
    protected void actionPerformed(GuiButton guiButton) {
        switch (guiButton.id) {
            case 2: {
                this.mc.displayGuiScreen(null);
                this.mc.setIngameFocus();
                break;
            }
            case 1: {
                guiButton.enabled = false;
                try {
                    Class<?> clazz = Class.forName("java.awt.Desktop");
                    Object \u26032 = clazz.getMethod("getDesktop", new Class[0]).invoke(null, new Object[0]);
                    clazz.getMethod("browse", URI.class).invoke(\u26032, new URI("http://www.minecraft.net/store?source=demo"));
                    break;
                }
                catch (Throwable throwable) {
                    logger.error("Couldn't open link", throwable);
                }
            }
        }
    }

    @Override
    public void updateScreen() {
        super.updateScreen();
    }

    @Override
    public void drawDefaultBackground() {
        super.drawDefaultBackground();
        GlStateManager.color(1.0f, 1.0f, 1.0f, 1.0f);
        this.mc.getTextureManager().bindTexture(field_146348_f);
        int n = (this.width - 248) / 2;
        \u2603 = (this.height - 166) / 2;
        this.drawTexturedModalRect(n, \u2603, 0, 0, 248, 166);
    }

    @Override
    public void drawScreen(int n, int n2, float f) {
        this.drawDefaultBackground();
        int n3 = (this.width - 248) / 2 + 10;
        \u2603 = (this.height - 166) / 2 + 8;
        this.fontRendererObj.drawString(I18n.format("demo.help.title", new Object[0]), n3, \u2603, 0x1F1F1F);
        GameSettings \u26032 = this.mc.gameSettings;
        this.fontRendererObj.drawString(I18n.format("demo.help.movementShort", GameSettings.getKeyDisplayString(\u26032.keyBindForward.getKeyCode()), GameSettings.getKeyDisplayString(\u26032.keyBindLeft.getKeyCode()), GameSettings.getKeyDisplayString(\u26032.keyBindBack.getKeyCode()), GameSettings.getKeyDisplayString(\u26032.keyBindRight.getKeyCode())), n3, \u2603 += 12, 0x4F4F4F);
        this.fontRendererObj.drawString(I18n.format("demo.help.movementMouse", new Object[0]), n3, \u2603 + 12, 0x4F4F4F);
        this.fontRendererObj.drawString(I18n.format("demo.help.jump", GameSettings.getKeyDisplayString(\u26032.keyBindJump.getKeyCode())), n3, \u2603 + 24, 0x4F4F4F);
        this.fontRendererObj.drawString(I18n.format("demo.help.inventory", GameSettings.getKeyDisplayString(\u26032.keyBindInventory.getKeyCode())), n3, \u2603 + 36, 0x4F4F4F);
        this.fontRendererObj.drawSplitString(I18n.format("demo.help.fullWrapped", new Object[0]), n3, \u2603 + 68, 218, 0x1F1F1F);
        super.drawScreen(n, n2, f);
    }
}

