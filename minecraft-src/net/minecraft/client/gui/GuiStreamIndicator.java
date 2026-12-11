/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.client.gui;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.WorldRenderer;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.util.ResourceLocation;

public class GuiStreamIndicator {
    private static final ResourceLocation locationStreamIndicator = new ResourceLocation("textures/gui/stream_indicator.png");
    private final Minecraft mc;
    private float streamAlpha = 1.0f;
    private int streamAlphaDelta = 1;

    public GuiStreamIndicator(Minecraft minecraft) {
        this.mc = minecraft;
    }

    public void render(int n, int n2) {
        if (this.mc.getTwitchStream().isBroadcasting()) {
            GlStateManager.enableBlend();
            \u2603 = this.mc.getTwitchStream().func_152920_A();
            if (\u2603 > 0) {
                String string = "" + \u2603;
                int \u26032 = this.mc.fontRendererObj.getStringWidth(string);
                int \u26033 = 20;
                int \u26034 = n - \u26032 - 1;
                int \u26035 = n2 + 20 - 1;
                int \u26036 = n;
                int \u26037 = n2 + 20 + this.mc.fontRendererObj.FONT_HEIGHT - 1;
                GlStateManager.disableTexture2D();
                Tessellator \u26038 = Tessellator.getInstance();
                WorldRenderer \u26039 = \u26038.getWorldRenderer();
                GlStateManager.color(0.0f, 0.0f, 0.0f, (0.65f + 0.35000002f * this.streamAlpha) / 2.0f);
                \u26039.begin(7, DefaultVertexFormats.POSITION);
                \u26039.pos(\u26034, \u26037, 0.0).endVertex();
                \u26039.pos(\u26036, \u26037, 0.0).endVertex();
                \u26039.pos(\u26036, \u26035, 0.0).endVertex();
                \u26039.pos(\u26034, \u26035, 0.0).endVertex();
                \u26038.draw();
                GlStateManager.enableTexture2D();
                this.mc.fontRendererObj.drawString(string, n - \u26032, n2 + 20, 0xFFFFFF);
            }
            this.render(n, n2, this.func_152440_b(), 0);
            this.render(n, n2, this.func_152438_c(), 17);
        }
    }

    private void render(int n, int n2, int n3, int n4) {
        GlStateManager.color(1.0f, 1.0f, 1.0f, 0.65f + 0.35000002f * this.streamAlpha);
        this.mc.getTextureManager().bindTexture(locationStreamIndicator);
        float f = 150.0f;
        \u2603 = 0.0f;
        \u2603 = (float)n3 * 0.015625f;
        \u2603 = 1.0f;
        \u2603 = (float)(n3 + 16) * 0.015625f;
        Tessellator \u26032 = Tessellator.getInstance();
        WorldRenderer \u26033 = \u26032.getWorldRenderer();
        \u26033.begin(7, DefaultVertexFormats.POSITION_TEX);
        \u26033.pos(n - 16 - n4, n2 + 16, f).tex(\u2603, \u2603).endVertex();
        \u26033.pos(n - n4, n2 + 16, f).tex(\u2603, \u2603).endVertex();
        \u26033.pos(n - n4, n2 + 0, f).tex(\u2603, \u2603).endVertex();
        \u26033.pos(n - 16 - n4, n2 + 0, f).tex(\u2603, \u2603).endVertex();
        \u26032.draw();
        GlStateManager.color(1.0f, 1.0f, 1.0f, 1.0f);
    }

    private int func_152440_b() {
        return this.mc.getTwitchStream().isPaused() ? 16 : 0;
    }

    private int func_152438_c() {
        return this.mc.getTwitchStream().func_152929_G() ? 48 : 32;
    }

    public void updateStreamAlpha() {
        if (this.mc.getTwitchStream().isBroadcasting()) {
            this.streamAlpha += 0.025f * (float)this.streamAlphaDelta;
            if (this.streamAlpha < 0.0f) {
                this.streamAlphaDelta *= -1;
                this.streamAlpha = 0.0f;
            } else if (this.streamAlpha > 1.0f) {
                this.streamAlphaDelta *= -1;
                this.streamAlpha = 1.0f;
            }
        } else {
            this.streamAlpha = 1.0f;
            this.streamAlphaDelta = 1;
        }
    }
}

