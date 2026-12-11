/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.lwjgl.opengl.GL11
 */
package net.minecraft.client.renderer.entity;

import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.WorldRenderer;
import net.minecraft.client.renderer.entity.Render;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.entity.projectile.EntityArrow;
import net.minecraft.util.MathHelper;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

public class RenderArrow
extends Render<EntityArrow> {
    private static final ResourceLocation arrowTextures = new ResourceLocation("textures/entity/arrow.png");

    public RenderArrow(RenderManager renderManager) {
        super(renderManager);
    }

    @Override
    public void doRender(EntityArrow entityArrow2, double d, double d2, double d3, float f, float f2) {
        EntityArrow entityArrow2;
        this.bindEntityTexture(entityArrow2);
        GlStateManager.color(1.0f, 1.0f, 1.0f, 1.0f);
        GlStateManager.pushMatrix();
        GlStateManager.translate((float)d, (float)d2, (float)d3);
        GlStateManager.rotate(entityArrow2.prevRotationYaw + (entityArrow2.rotationYaw - entityArrow2.prevRotationYaw) * f2 - 90.0f, 0.0f, 1.0f, 0.0f);
        GlStateManager.rotate(entityArrow2.prevRotationPitch + (entityArrow2.rotationPitch - entityArrow2.prevRotationPitch) * f2, 0.0f, 0.0f, 1.0f);
        Tessellator tessellator = Tessellator.getInstance();
        WorldRenderer \u26032 = tessellator.getWorldRenderer();
        int \u26033 = 0;
        float \u26034 = 0.0f;
        float \u26035 = 0.5f;
        float \u26036 = (float)(0 + \u26033 * 10) / 32.0f;
        float \u26037 = (float)(5 + \u26033 * 10) / 32.0f;
        float \u26038 = 0.0f;
        float \u26039 = 0.15625f;
        float \u260310 = (float)(5 + \u26033 * 10) / 32.0f;
        float \u260311 = (float)(10 + \u26033 * 10) / 32.0f;
        float \u260312 = 0.05625f;
        GlStateManager.enableRescaleNormal();
        float \u260313 = (float)entityArrow2.arrowShake - f2;
        if (\u260313 > 0.0f) {
            float f3 = -MathHelper.sin(\u260313 * 3.0f) * \u260313;
            GlStateManager.rotate(f3, 0.0f, 0.0f, 1.0f);
        }
        GlStateManager.rotate(45.0f, 1.0f, 0.0f, 0.0f);
        GlStateManager.scale(\u260312, \u260312, \u260312);
        GlStateManager.translate(-4.0f, 0.0f, 0.0f);
        GL11.glNormal3f((float)\u260312, (float)0.0f, (float)0.0f);
        \u26032.begin(7, DefaultVertexFormats.POSITION_TEX);
        \u26032.pos(-7.0, -2.0, -2.0).tex(\u26038, \u260310).endVertex();
        \u26032.pos(-7.0, -2.0, 2.0).tex(\u26039, \u260310).endVertex();
        \u26032.pos(-7.0, 2.0, 2.0).tex(\u26039, \u260311).endVertex();
        \u26032.pos(-7.0, 2.0, -2.0).tex(\u26038, \u260311).endVertex();
        tessellator.draw();
        GL11.glNormal3f((float)(-\u260312), (float)0.0f, (float)0.0f);
        \u26032.begin(7, DefaultVertexFormats.POSITION_TEX);
        \u26032.pos(-7.0, 2.0, -2.0).tex(\u26038, \u260310).endVertex();
        \u26032.pos(-7.0, 2.0, 2.0).tex(\u26039, \u260310).endVertex();
        \u26032.pos(-7.0, -2.0, 2.0).tex(\u26039, \u260311).endVertex();
        \u26032.pos(-7.0, -2.0, -2.0).tex(\u26038, \u260311).endVertex();
        tessellator.draw();
        for (int i = 0; i < 4; ++i) {
            GlStateManager.rotate(90.0f, 1.0f, 0.0f, 0.0f);
            GL11.glNormal3f((float)0.0f, (float)0.0f, (float)\u260312);
            \u26032.begin(7, DefaultVertexFormats.POSITION_TEX);
            \u26032.pos(-8.0, -2.0, 0.0).tex(\u26034, \u26036).endVertex();
            \u26032.pos(8.0, -2.0, 0.0).tex(\u26035, \u26036).endVertex();
            \u26032.pos(8.0, 2.0, 0.0).tex(\u26035, \u26037).endVertex();
            \u26032.pos(-8.0, 2.0, 0.0).tex(\u26034, \u26037).endVertex();
            tessellator.draw();
        }
        GlStateManager.disableRescaleNormal();
        GlStateManager.popMatrix();
        super.doRender(entityArrow2, d, d2, d3, f, f2);
    }

    @Override
    protected ResourceLocation getEntityTexture(EntityArrow entityArrow) {
        return arrowTextures;
    }
}

