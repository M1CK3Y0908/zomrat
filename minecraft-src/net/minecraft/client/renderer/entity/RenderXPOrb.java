/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.client.renderer.entity;

import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.WorldRenderer;
import net.minecraft.client.renderer.entity.Render;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.entity.item.EntityXPOrb;
import net.minecraft.util.MathHelper;
import net.minecraft.util.ResourceLocation;

public class RenderXPOrb
extends Render<EntityXPOrb> {
    private static final ResourceLocation experienceOrbTextures = new ResourceLocation("textures/entity/experience_orb.png");

    public RenderXPOrb(RenderManager renderManager) {
        super(renderManager);
        this.shadowSize = 0.15f;
        this.shadowOpaque = 0.75f;
    }

    @Override
    public void doRender(EntityXPOrb entityXPOrb, double d, double d2, double d3, float f, float f2) {
        GlStateManager.pushMatrix();
        GlStateManager.translate((float)d, (float)d2, (float)d3);
        this.bindEntityTexture(entityXPOrb);
        int n = entityXPOrb.getTextureByXP();
        float \u26032 = (float)(n % 4 * 16 + 0) / 64.0f;
        float \u26033 = (float)(n % 4 * 16 + 16) / 64.0f;
        float \u26034 = (float)(n / 4 * 16 + 0) / 64.0f;
        float \u26035 = (float)(n / 4 * 16 + 16) / 64.0f;
        float \u26036 = 1.0f;
        float \u26037 = 0.5f;
        float \u26038 = 0.25f;
        \u2603 = entityXPOrb.getBrightnessForRender(f2);
        \u2603 = \u2603 % 65536;
        \u2603 = \u2603 / 65536;
        OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, (float)\u2603 / 1.0f, (float)\u2603 / 1.0f);
        GlStateManager.color(1.0f, 1.0f, 1.0f, 1.0f);
        float \u26039 = 255.0f;
        float \u260310 = ((float)entityXPOrb.xpColor + f2) / 2.0f;
        \u2603 = (int)((MathHelper.sin(\u260310 + 0.0f) + 1.0f) * 0.5f * 255.0f);
        \u2603 = 255;
        \u2603 = (int)((MathHelper.sin(\u260310 + 4.1887903f) + 1.0f) * 0.1f * 255.0f);
        GlStateManager.rotate(180.0f - this.renderManager.playerViewY, 0.0f, 1.0f, 0.0f);
        GlStateManager.rotate(-this.renderManager.playerViewX, 1.0f, 0.0f, 0.0f);
        float \u260311 = 0.3f;
        GlStateManager.scale(0.3f, 0.3f, 0.3f);
        Tessellator \u260312 = Tessellator.getInstance();
        WorldRenderer \u260313 = \u260312.getWorldRenderer();
        \u260313.begin(7, DefaultVertexFormats.POSITION_TEX_COLOR_NORMAL);
        \u260313.pos(0.0f - \u26037, 0.0f - \u26038, 0.0).tex(\u26032, \u26035).color(\u2603, 255, \u2603, 128).normal(0.0f, 1.0f, 0.0f).endVertex();
        \u260313.pos(\u26036 - \u26037, 0.0f - \u26038, 0.0).tex(\u26033, \u26035).color(\u2603, 255, \u2603, 128).normal(0.0f, 1.0f, 0.0f).endVertex();
        \u260313.pos(\u26036 - \u26037, 1.0f - \u26038, 0.0).tex(\u26033, \u26034).color(\u2603, 255, \u2603, 128).normal(0.0f, 1.0f, 0.0f).endVertex();
        \u260313.pos(0.0f - \u26037, 1.0f - \u26038, 0.0).tex(\u26032, \u26034).color(\u2603, 255, \u2603, 128).normal(0.0f, 1.0f, 0.0f).endVertex();
        \u260312.draw();
        GlStateManager.disableBlend();
        GlStateManager.disableRescaleNormal();
        GlStateManager.popMatrix();
        super.doRender(entityXPOrb, d, d2, d3, f, f2);
    }

    @Override
    protected ResourceLocation getEntityTexture(EntityXPOrb entityXPOrb) {
        return experienceOrbTextures;
    }
}

