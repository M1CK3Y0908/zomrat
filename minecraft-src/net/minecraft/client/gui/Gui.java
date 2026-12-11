/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.client.gui;

import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.WorldRenderer;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.util.ResourceLocation;

public class Gui {
    public static final ResourceLocation optionsBackground = new ResourceLocation("textures/gui/options_background.png");
    public static final ResourceLocation statIcons = new ResourceLocation("textures/gui/container/stats_icons.png");
    public static final ResourceLocation icons = new ResourceLocation("textures/gui/icons.png");
    protected float zLevel;

    protected void drawHorizontalLine(int n, int n2, int n3, int n4) {
        if (n2 < n) {
            \u2603 = n;
            n = n2;
            n2 = \u2603;
        }
        Gui.drawRect(n, n3, n2 + 1, n3 + 1, n4);
    }

    protected void drawVerticalLine(int n, int n2, int n3, int n4) {
        if (n3 < n2) {
            \u2603 = n2;
            n2 = n3;
            n3 = \u2603;
        }
        Gui.drawRect(n, n2 + 1, n + 1, n3, n4);
    }

    public static void drawRect(int n, int n2, int n3, int n4, int n5) {
        if (n < n3) {
            \u2603 = n;
            n = n3;
            n3 = \u2603;
        }
        if (n2 < n4) {
            \u2603 = n2;
            n2 = n4;
            n4 = \u2603;
        }
        float f = (float)(n5 >> 24 & 0xFF) / 255.0f;
        \u2603 = (float)(n5 >> 16 & 0xFF) / 255.0f;
        \u2603 = (float)(n5 >> 8 & 0xFF) / 255.0f;
        \u2603 = (float)(n5 & 0xFF) / 255.0f;
        Tessellator \u26032 = Tessellator.getInstance();
        WorldRenderer \u26033 = \u26032.getWorldRenderer();
        GlStateManager.enableBlend();
        GlStateManager.disableTexture2D();
        GlStateManager.tryBlendFuncSeparate(770, 771, 1, 0);
        GlStateManager.color(\u2603, \u2603, \u2603, f);
        \u26033.begin(7, DefaultVertexFormats.POSITION);
        \u26033.pos(n, n4, 0.0).endVertex();
        \u26033.pos(n3, n4, 0.0).endVertex();
        \u26033.pos(n3, n2, 0.0).endVertex();
        \u26033.pos(n, n2, 0.0).endVertex();
        \u26032.draw();
        GlStateManager.enableTexture2D();
        GlStateManager.disableBlend();
    }

    protected void drawGradientRect(int n, int n2, int n3, int n4, int n5, int n6) {
        float f = (float)(n5 >> 24 & 0xFF) / 255.0f;
        \u2603 = (float)(n5 >> 16 & 0xFF) / 255.0f;
        \u2603 = (float)(n5 >> 8 & 0xFF) / 255.0f;
        \u2603 = (float)(n5 & 0xFF) / 255.0f;
        \u2603 = (float)(n6 >> 24 & 0xFF) / 255.0f;
        \u2603 = (float)(n6 >> 16 & 0xFF) / 255.0f;
        \u2603 = (float)(n6 >> 8 & 0xFF) / 255.0f;
        \u2603 = (float)(n6 & 0xFF) / 255.0f;
        GlStateManager.disableTexture2D();
        GlStateManager.enableBlend();
        GlStateManager.disableAlpha();
        GlStateManager.tryBlendFuncSeparate(770, 771, 1, 0);
        GlStateManager.shadeModel(7425);
        Tessellator \u26032 = Tessellator.getInstance();
        WorldRenderer \u26033 = \u26032.getWorldRenderer();
        \u26033.begin(7, DefaultVertexFormats.POSITION_COLOR);
        \u26033.pos(n3, n2, this.zLevel).color(\u2603, \u2603, \u2603, f).endVertex();
        \u26033.pos(n, n2, this.zLevel).color(\u2603, \u2603, \u2603, f).endVertex();
        \u26033.pos(n, n4, this.zLevel).color(\u2603, \u2603, \u2603, \u2603).endVertex();
        \u26033.pos(n3, n4, this.zLevel).color(\u2603, \u2603, \u2603, \u2603).endVertex();
        \u26032.draw();
        GlStateManager.shadeModel(7424);
        GlStateManager.disableBlend();
        GlStateManager.enableAlpha();
        GlStateManager.enableTexture2D();
    }

    public void drawCenteredString(FontRenderer fontRenderer, String string, int n, int n2, int n3) {
        fontRenderer.drawStringWithShadow(string, n - fontRenderer.getStringWidth(string) / 2, n2, n3);
    }

    public void drawString(FontRenderer fontRenderer, String string, int n, int n2, int n3) {
        fontRenderer.drawStringWithShadow(string, n, n2, n3);
    }

    public void drawTexturedModalRect(int n, int n2, int n3, int n4, int n5, int n6) {
        float f = 0.00390625f;
        \u2603 = 0.00390625f;
        Tessellator \u26032 = Tessellator.getInstance();
        WorldRenderer \u26033 = \u26032.getWorldRenderer();
        \u26033.begin(7, DefaultVertexFormats.POSITION_TEX);
        \u26033.pos(n + 0, n2 + n6, this.zLevel).tex((float)(n3 + 0) * f, (float)(n4 + n6) * \u2603).endVertex();
        \u26033.pos(n + n5, n2 + n6, this.zLevel).tex((float)(n3 + n5) * f, (float)(n4 + n6) * \u2603).endVertex();
        \u26033.pos(n + n5, n2 + 0, this.zLevel).tex((float)(n3 + n5) * f, (float)(n4 + 0) * \u2603).endVertex();
        \u26033.pos(n + 0, n2 + 0, this.zLevel).tex((float)(n3 + 0) * f, (float)(n4 + 0) * \u2603).endVertex();
        \u26032.draw();
    }

    public void drawTexturedModalRect(float f, float f2, int n, int n2, int n3, int n4) {
        float f3 = 0.00390625f;
        \u2603 = 0.00390625f;
        Tessellator \u26032 = Tessellator.getInstance();
        WorldRenderer \u26033 = \u26032.getWorldRenderer();
        \u26033.begin(7, DefaultVertexFormats.POSITION_TEX);
        \u26033.pos(f + 0.0f, f2 + (float)n4, this.zLevel).tex((float)(n + 0) * f3, (float)(n2 + n4) * \u2603).endVertex();
        \u26033.pos(f + (float)n3, f2 + (float)n4, this.zLevel).tex((float)(n + n3) * f3, (float)(n2 + n4) * \u2603).endVertex();
        \u26033.pos(f + (float)n3, f2 + 0.0f, this.zLevel).tex((float)(n + n3) * f3, (float)(n2 + 0) * \u2603).endVertex();
        \u26033.pos(f + 0.0f, f2 + 0.0f, this.zLevel).tex((float)(n + 0) * f3, (float)(n2 + 0) * \u2603).endVertex();
        \u26032.draw();
    }

    public void drawTexturedModalRect(int n, int n2, TextureAtlasSprite textureAtlasSprite, int n3, int n4) {
        Tessellator tessellator = Tessellator.getInstance();
        WorldRenderer \u26032 = tessellator.getWorldRenderer();
        \u26032.begin(7, DefaultVertexFormats.POSITION_TEX);
        \u26032.pos(n + 0, n2 + n4, this.zLevel).tex(textureAtlasSprite.getMinU(), textureAtlasSprite.getMaxV()).endVertex();
        \u26032.pos(n + n3, n2 + n4, this.zLevel).tex(textureAtlasSprite.getMaxU(), textureAtlasSprite.getMaxV()).endVertex();
        \u26032.pos(n + n3, n2 + 0, this.zLevel).tex(textureAtlasSprite.getMaxU(), textureAtlasSprite.getMinV()).endVertex();
        \u26032.pos(n + 0, n2 + 0, this.zLevel).tex(textureAtlasSprite.getMinU(), textureAtlasSprite.getMinV()).endVertex();
        tessellator.draw();
    }

    public static void drawModalRectWithCustomSizedTexture(int n, int n2, float f, float f2, int n3, int n4, float f3, float f4) {
        \u2603 = 1.0f / f3;
        \u2603 = 1.0f / f4;
        Tessellator tessellator = Tessellator.getInstance();
        WorldRenderer \u26032 = tessellator.getWorldRenderer();
        \u26032.begin(7, DefaultVertexFormats.POSITION_TEX);
        \u26032.pos(n, n2 + n4, 0.0).tex(f * \u2603, (f2 + (float)n4) * \u2603).endVertex();
        \u26032.pos(n + n3, n2 + n4, 0.0).tex((f + (float)n3) * \u2603, (f2 + (float)n4) * \u2603).endVertex();
        \u26032.pos(n + n3, n2, 0.0).tex((f + (float)n3) * \u2603, f2 * \u2603).endVertex();
        \u26032.pos(n, n2, 0.0).tex(f * \u2603, f2 * \u2603).endVertex();
        tessellator.draw();
    }

    public static void drawScaledCustomSizeModalRect(int n, int n2, float f, float f2, int n3, int n4, int n5, int n6, float f3, float f4) {
        \u2603 = 1.0f / f3;
        \u2603 = 1.0f / f4;
        Tessellator tessellator = Tessellator.getInstance();
        WorldRenderer \u26032 = tessellator.getWorldRenderer();
        \u26032.begin(7, DefaultVertexFormats.POSITION_TEX);
        \u26032.pos(n, n2 + n6, 0.0).tex(f * \u2603, (f2 + (float)n4) * \u2603).endVertex();
        \u26032.pos(n + n5, n2 + n6, 0.0).tex((f + (float)n3) * \u2603, (f2 + (float)n4) * \u2603).endVertex();
        \u26032.pos(n + n5, n2, 0.0).tex((f + (float)n3) * \u2603, f2 * \u2603).endVertex();
        \u26032.pos(n, n2, 0.0).tex(f * \u2603, f2 * \u2603).endVertex();
        tessellator.draw();
    }
}

