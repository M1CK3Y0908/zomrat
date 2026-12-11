/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.client.renderer.entity;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.WorldRenderer;
import net.minecraft.client.renderer.entity.Render;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.entity.projectile.EntityFishHook;
import net.minecraft.util.MathHelper;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.Vec3;

public class RenderFish
extends Render<EntityFishHook> {
    private static final ResourceLocation FISH_PARTICLES = new ResourceLocation("textures/particle/particles.png");

    public RenderFish(RenderManager renderManager) {
        super(renderManager);
    }

    @Override
    public void doRender(EntityFishHook entityFishHook2, double d, double d2, double d3, float f, float f2) {
        GlStateManager.pushMatrix();
        GlStateManager.translate((float)d, (float)d2, (float)d3);
        GlStateManager.enableRescaleNormal();
        GlStateManager.scale(0.5f, 0.5f, 0.5f);
        this.bindEntityTexture(entityFishHook2);
        Tessellator tessellator = Tessellator.getInstance();
        WorldRenderer \u26032 = tessellator.getWorldRenderer();
        boolean \u26033 = true;
        int \u26034 = 2;
        float \u26035 = 0.0625f;
        float \u26036 = 0.125f;
        float \u26037 = 0.125f;
        float \u26038 = 0.1875f;
        float \u26039 = 1.0f;
        float \u260310 = 0.5f;
        float \u260311 = 0.5f;
        GlStateManager.rotate(180.0f - this.renderManager.playerViewY, 0.0f, 1.0f, 0.0f);
        GlStateManager.rotate(-this.renderManager.playerViewX, 1.0f, 0.0f, 0.0f);
        \u26032.begin(7, DefaultVertexFormats.POSITION_TEX_NORMAL);
        \u26032.pos(-0.5, -0.5, 0.0).tex(0.0625, 0.1875).normal(0.0f, 1.0f, 0.0f).endVertex();
        \u26032.pos(0.5, -0.5, 0.0).tex(0.125, 0.1875).normal(0.0f, 1.0f, 0.0f).endVertex();
        \u26032.pos(0.5, 0.5, 0.0).tex(0.125, 0.125).normal(0.0f, 1.0f, 0.0f).endVertex();
        \u26032.pos(-0.5, 0.5, 0.0).tex(0.0625, 0.125).normal(0.0f, 1.0f, 0.0f).endVertex();
        tessellator.draw();
        GlStateManager.disableRescaleNormal();
        GlStateManager.popMatrix();
        if (entityFishHook2.angler != null) {
            EntityFishHook entityFishHook2;
            float f3 = entityFishHook2.angler.getSwingProgress(f2);
            \u2603 = MathHelper.sin(MathHelper.sqrt_float(f3) * (float)Math.PI);
            Vec3 \u260312 = new Vec3(-0.36, 0.03, 0.35);
            \u260312 = \u260312.rotatePitch(-(entityFishHook2.angler.prevRotationPitch + (entityFishHook2.angler.rotationPitch - entityFishHook2.angler.prevRotationPitch) * f2) * (float)Math.PI / 180.0f);
            \u260312 = \u260312.rotateYaw(-(entityFishHook2.angler.prevRotationYaw + (entityFishHook2.angler.rotationYaw - entityFishHook2.angler.prevRotationYaw) * f2) * (float)Math.PI / 180.0f);
            \u260312 = \u260312.rotateYaw(\u2603 * 0.5f);
            \u260312 = \u260312.rotatePitch(-\u2603 * 0.7f);
            double \u260313 = entityFishHook2.angler.prevPosX + (entityFishHook2.angler.posX - entityFishHook2.angler.prevPosX) * (double)f2 + \u260312.xCoord;
            double \u260314 = entityFishHook2.angler.prevPosY + (entityFishHook2.angler.posY - entityFishHook2.angler.prevPosY) * (double)f2 + \u260312.yCoord;
            double \u260315 = entityFishHook2.angler.prevPosZ + (entityFishHook2.angler.posZ - entityFishHook2.angler.prevPosZ) * (double)f2 + \u260312.zCoord;
            double \u260316 = entityFishHook2.angler.getEyeHeight();
            if (this.renderManager.options != null && this.renderManager.options.thirdPersonView > 0 || entityFishHook2.angler != Minecraft.getMinecraft().thePlayer) {
                \u2603 = (entityFishHook2.angler.prevRenderYawOffset + (entityFishHook2.angler.renderYawOffset - entityFishHook2.angler.prevRenderYawOffset) * f2) * (float)Math.PI / 180.0f;
                double d4 = MathHelper.sin(\u2603);
                \u2603 = MathHelper.cos(\u2603);
                \u2603 = 0.35;
                \u2603 = 0.8;
                \u260313 = entityFishHook2.angler.prevPosX + (entityFishHook2.angler.posX - entityFishHook2.angler.prevPosX) * (double)f2 - \u2603 * 0.35 - d4 * 0.8;
                \u260314 = entityFishHook2.angler.prevPosY + \u260316 + (entityFishHook2.angler.posY - entityFishHook2.angler.prevPosY) * (double)f2 - 0.45;
                \u260315 = entityFishHook2.angler.prevPosZ + (entityFishHook2.angler.posZ - entityFishHook2.angler.prevPosZ) * (double)f2 - d4 * 0.35 + \u2603 * 0.8;
                \u260316 = entityFishHook2.angler.isSneaking() ? -0.1875 : 0.0;
            }
            double \u260317 = entityFishHook2.prevPosX + (entityFishHook2.posX - entityFishHook2.prevPosX) * (double)f2;
            double \u260318 = entityFishHook2.prevPosY + (entityFishHook2.posY - entityFishHook2.prevPosY) * (double)f2 + 0.25;
            double \u260319 = entityFishHook2.prevPosZ + (entityFishHook2.posZ - entityFishHook2.prevPosZ) * (double)f2;
            double \u260320 = (float)(\u260313 - \u260317);
            double \u260321 = (double)((float)(\u260314 - \u260318)) + \u260316;
            double \u260322 = (float)(\u260315 - \u260319);
            GlStateManager.disableTexture2D();
            GlStateManager.disableLighting();
            \u26032.begin(3, DefaultVertexFormats.POSITION_COLOR);
            int \u260323 = 16;
            for (int i = 0; i <= 16; ++i) {
                float f4 = (float)i / 16.0f;
                \u26032.pos(d + \u260320 * (double)f4, d2 + \u260321 * (double)(f4 * f4 + f4) * 0.5 + 0.25, d3 + \u260322 * (double)f4).color(0, 0, 0, 255).endVertex();
            }
            tessellator.draw();
            GlStateManager.enableLighting();
            GlStateManager.enableTexture2D();
            super.doRender(entityFishHook2, d, d2, d3, f, f2);
        }
    }

    @Override
    protected ResourceLocation getEntityTexture(EntityFishHook entityFishHook) {
        return FISH_PARTICLES;
    }
}

