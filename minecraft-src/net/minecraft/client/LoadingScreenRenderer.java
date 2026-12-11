/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.WorldRenderer;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.client.shader.Framebuffer;
import net.minecraft.util.IProgressUpdate;
import net.minecraft.util.MinecraftError;

public class LoadingScreenRenderer
implements IProgressUpdate {
    private String message = "";
    private Minecraft mc;
    private String currentlyDisplayedText = "";
    private long systemTime = Minecraft.getSystemTime();
    private boolean loadingSuccess;
    private ScaledResolution scaledResolution;
    private Framebuffer framebuffer;

    public LoadingScreenRenderer(Minecraft minecraft) {
        this.mc = minecraft;
        this.scaledResolution = new ScaledResolution(minecraft);
        this.framebuffer = new Framebuffer(minecraft.displayWidth, minecraft.displayHeight, false);
        this.framebuffer.setFramebufferFilter(9728);
    }

    @Override
    public void resetProgressAndMessage(String string) {
        this.loadingSuccess = false;
        this.displayString(string);
    }

    @Override
    public void displaySavingString(String string) {
        this.loadingSuccess = true;
        this.displayString(string);
    }

    private void displayString(String string) {
        this.currentlyDisplayedText = string;
        if (!this.mc.running) {
            if (this.loadingSuccess) {
                return;
            }
            throw new MinecraftError();
        }
        GlStateManager.clear(256);
        GlStateManager.matrixMode(5889);
        GlStateManager.loadIdentity();
        if (OpenGlHelper.isFramebufferEnabled()) {
            int n = this.scaledResolution.getScaleFactor();
            GlStateManager.ortho(0.0, this.scaledResolution.getScaledWidth() * n, this.scaledResolution.getScaledHeight() * n, 0.0, 100.0, 300.0);
        } else {
            ScaledResolution scaledResolution = new ScaledResolution(this.mc);
            GlStateManager.ortho(0.0, scaledResolution.getScaledWidth_double(), scaledResolution.getScaledHeight_double(), 0.0, 100.0, 300.0);
        }
        GlStateManager.matrixMode(5888);
        GlStateManager.loadIdentity();
        GlStateManager.translate(0.0f, 0.0f, -200.0f);
    }

    @Override
    public void displayLoadingString(String string) {
        if (!this.mc.running) {
            if (this.loadingSuccess) {
                return;
            }
            throw new MinecraftError();
        }
        this.systemTime = 0L;
        this.message = string;
        this.setLoadingProgress(-1);
        this.systemTime = 0L;
    }

    @Override
    public void setLoadingProgress(int n) {
        if (!this.mc.running) {
            if (this.loadingSuccess) {
                return;
            }
            throw new MinecraftError();
        }
        long l = Minecraft.getSystemTime();
        if (l - this.systemTime < 100L) {
            return;
        }
        this.systemTime = l;
        ScaledResolution \u26032 = new ScaledResolution(this.mc);
        int \u26033 = \u26032.getScaleFactor();
        int \u26034 = \u26032.getScaledWidth();
        int \u26035 = \u26032.getScaledHeight();
        if (OpenGlHelper.isFramebufferEnabled()) {
            this.framebuffer.framebufferClear();
        } else {
            GlStateManager.clear(256);
        }
        this.framebuffer.bindFramebuffer(false);
        GlStateManager.matrixMode(5889);
        GlStateManager.loadIdentity();
        GlStateManager.ortho(0.0, \u26032.getScaledWidth_double(), \u26032.getScaledHeight_double(), 0.0, 100.0, 300.0);
        GlStateManager.matrixMode(5888);
        GlStateManager.loadIdentity();
        GlStateManager.translate(0.0f, 0.0f, -200.0f);
        if (!OpenGlHelper.isFramebufferEnabled()) {
            GlStateManager.clear(16640);
        }
        Tessellator \u26036 = Tessellator.getInstance();
        WorldRenderer \u26037 = \u26036.getWorldRenderer();
        this.mc.getTextureManager().bindTexture(Gui.optionsBackground);
        float \u26038 = 32.0f;
        \u26037.begin(7, DefaultVertexFormats.POSITION_TEX_COLOR);
        \u26037.pos(0.0, \u26035, 0.0).tex(0.0, (float)\u26035 / \u26038).color(64, 64, 64, 255).endVertex();
        \u26037.pos(\u26034, \u26035, 0.0).tex((float)\u26034 / \u26038, (float)\u26035 / \u26038).color(64, 64, 64, 255).endVertex();
        \u26037.pos(\u26034, 0.0, 0.0).tex((float)\u26034 / \u26038, 0.0).color(64, 64, 64, 255).endVertex();
        \u26037.pos(0.0, 0.0, 0.0).tex(0.0, 0.0).color(64, 64, 64, 255).endVertex();
        \u26036.draw();
        if (n >= 0) {
            int n2 = 100;
            \u2603 = 2;
            \u2603 = \u26034 / 2 - n2 / 2;
            \u2603 = \u26035 / 2 + 16;
            GlStateManager.disableTexture2D();
            \u26037.begin(7, DefaultVertexFormats.POSITION_COLOR);
            \u26037.pos(\u2603, \u2603, 0.0).color(128, 128, 128, 255).endVertex();
            \u26037.pos(\u2603, \u2603 + \u2603, 0.0).color(128, 128, 128, 255).endVertex();
            \u26037.pos(\u2603 + n2, \u2603 + \u2603, 0.0).color(128, 128, 128, 255).endVertex();
            \u26037.pos(\u2603 + n2, \u2603, 0.0).color(128, 128, 128, 255).endVertex();
            \u26037.pos(\u2603, \u2603, 0.0).color(128, 255, 128, 255).endVertex();
            \u26037.pos(\u2603, \u2603 + \u2603, 0.0).color(128, 255, 128, 255).endVertex();
            \u26037.pos(\u2603 + n, \u2603 + \u2603, 0.0).color(128, 255, 128, 255).endVertex();
            \u26037.pos(\u2603 + n, \u2603, 0.0).color(128, 255, 128, 255).endVertex();
            \u26036.draw();
            GlStateManager.enableTexture2D();
        }
        GlStateManager.enableBlend();
        GlStateManager.tryBlendFuncSeparate(770, 771, 1, 0);
        this.mc.fontRendererObj.drawStringWithShadow(this.currentlyDisplayedText, (\u26034 - this.mc.fontRendererObj.getStringWidth(this.currentlyDisplayedText)) / 2, \u26035 / 2 - 4 - 16, 0xFFFFFF);
        this.mc.fontRendererObj.drawStringWithShadow(this.message, (\u26034 - this.mc.fontRendererObj.getStringWidth(this.message)) / 2, \u26035 / 2 - 4 + 8, 0xFFFFFF);
        this.framebuffer.unbindFramebuffer();
        if (OpenGlHelper.isFramebufferEnabled()) {
            this.framebuffer.framebufferRender(\u26034 * \u26033, \u26035 * \u26033);
        }
        this.mc.updateDisplay();
        try {
            Thread.yield();
        }
        catch (Exception exception) {
            // empty catch block
        }
    }

    @Override
    public void setDoneWorking() {
    }
}

