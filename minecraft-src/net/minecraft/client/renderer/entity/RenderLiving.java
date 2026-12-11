/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.client.renderer.entity;

import net.minecraft.client.model.ModelBase;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.WorldRenderer;
import net.minecraft.client.renderer.culling.ICamera;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.client.renderer.entity.RendererLivingEntity;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityHanging;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EntityLivingBase;

public abstract class RenderLiving<T extends EntityLiving>
extends RendererLivingEntity<T> {
    public RenderLiving(RenderManager renderManager, ModelBase modelBase, float f) {
        super(renderManager, modelBase, f);
    }

    @Override
    protected boolean canRenderName(T t) {
        return super.canRenderName(t) && (((EntityLivingBase)t).getAlwaysRenderNameTagForRender() || ((Entity)t).hasCustomName() && t == this.renderManager.pointedEntity);
    }

    @Override
    public boolean shouldRender(T t, ICamera iCamera, double d, double d2, double d3) {
        if (super.shouldRender(t, iCamera, d, d2, d3)) {
            return true;
        }
        if (((EntityLiving)t).getLeashed() && ((EntityLiving)t).getLeashedToEntity() != null) {
            Entity entity = ((EntityLiving)t).getLeashedToEntity();
            return iCamera.isBoundingBoxInFrustum(entity.getEntityBoundingBox());
        }
        return false;
    }

    @Override
    public void doRender(T t, double d, double d2, double d3, float f, float f2) {
        super.doRender(t, d, d2, d3, f, f2);
        this.renderLeash(t, d, d2, d3, f, f2);
    }

    public void setLightmap(T t, float f) {
        int n = ((Entity)t).getBrightnessForRender(f);
        \u2603 = n % 65536;
        \u2603 = n / 65536;
        OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, (float)\u2603 / 1.0f, (float)\u2603 / 1.0f);
    }

    private double interpolateValue(double d, double d2, double d3) {
        return d + (d2 - d) * d3;
    }

    protected void renderLeash(T t, double d, double d2, double d3, float f, float f2) {
        Entity entity = ((EntityLiving)t).getLeashedToEntity();
        if (entity != null) {
            float f3;
            int n;
            d2 -= (1.6 - (double)((EntityLiving)t).height) * 0.5;
            Tessellator tessellator = Tessellator.getInstance();
            WorldRenderer \u26032 = tessellator.getWorldRenderer();
            double \u26033 = this.interpolateValue(entity.prevRotationYaw, entity.rotationYaw, f2 * 0.5f) * 0.01745329238474369;
            double \u26034 = this.interpolateValue(entity.prevRotationPitch, entity.rotationPitch, f2 * 0.5f) * 0.01745329238474369;
            double \u26035 = Math.cos(\u26033);
            double \u26036 = Math.sin(\u26033);
            double \u26037 = Math.sin(\u26034);
            if (entity instanceof EntityHanging) {
                \u26035 = 0.0;
                \u26036 = 0.0;
                \u26037 = -1.0;
            }
            double \u26038 = Math.cos(\u26034);
            double \u26039 = this.interpolateValue(entity.prevPosX, entity.posX, f2) - \u26035 * 0.7 - \u26036 * 0.5 * \u26038;
            double \u260310 = this.interpolateValue(entity.prevPosY + (double)entity.getEyeHeight() * 0.7, entity.posY + (double)entity.getEyeHeight() * 0.7, f2) - \u26037 * 0.5 - 0.25;
            double \u260311 = this.interpolateValue(entity.prevPosZ, entity.posZ, f2) - \u26036 * 0.7 + \u26035 * 0.5 * \u26038;
            double \u260312 = this.interpolateValue(((EntityLiving)t).prevRenderYawOffset, ((EntityLiving)t).renderYawOffset, f2) * 0.01745329238474369 + 1.5707963267948966;
            \u26035 = Math.cos(\u260312) * (double)((EntityLiving)t).width * 0.4;
            \u26036 = Math.sin(\u260312) * (double)((EntityLiving)t).width * 0.4;
            double \u260313 = this.interpolateValue(((EntityLiving)t).prevPosX, ((EntityLiving)t).posX, f2) + \u26035;
            double \u260314 = this.interpolateValue(((EntityLiving)t).prevPosY, ((EntityLiving)t).posY, f2);
            double \u260315 = this.interpolateValue(((EntityLiving)t).prevPosZ, ((EntityLiving)t).posZ, f2) + \u26036;
            d += \u26035;
            d3 += \u26036;
            double \u260316 = (float)(\u26039 - \u260313);
            double \u260317 = (float)(\u260310 - \u260314);
            double \u260318 = (float)(\u260311 - \u260315);
            GlStateManager.disableTexture2D();
            GlStateManager.disableLighting();
            GlStateManager.disableCull();
            int \u260319 = 24;
            double \u260320 = 0.025;
            \u26032.begin(5, DefaultVertexFormats.POSITION_COLOR);
            for (n = 0; n <= 24; ++n) {
                f3 = 0.5f;
                \u2603 = 0.4f;
                \u2603 = 0.3f;
                if (n % 2 == 0) {
                    f3 *= 0.7f;
                    \u2603 *= 0.7f;
                    \u2603 *= 0.7f;
                }
                \u2603 = (float)n / 24.0f;
                \u26032.pos(d + \u260316 * (double)\u2603 + 0.0, d2 + \u260317 * (double)(\u2603 * \u2603 + \u2603) * 0.5 + (double)((24.0f - (float)n) / 18.0f + 0.125f), d3 + \u260318 * (double)\u2603).color(f3, \u2603, \u2603, 1.0f).endVertex();
                \u26032.pos(d + \u260316 * (double)\u2603 + 0.025, d2 + \u260317 * (double)(\u2603 * \u2603 + \u2603) * 0.5 + (double)((24.0f - (float)n) / 18.0f + 0.125f) + 0.025, d3 + \u260318 * (double)\u2603).color(f3, \u2603, \u2603, 1.0f).endVertex();
            }
            tessellator.draw();
            \u26032.begin(5, DefaultVertexFormats.POSITION_COLOR);
            for (n = 0; n <= 24; ++n) {
                f3 = 0.5f;
                \u2603 = 0.4f;
                \u2603 = 0.3f;
                if (n % 2 == 0) {
                    f3 *= 0.7f;
                    \u2603 *= 0.7f;
                    \u2603 *= 0.7f;
                }
                \u2603 = (float)n / 24.0f;
                \u26032.pos(d + \u260316 * (double)\u2603 + 0.0, d2 + \u260317 * (double)(\u2603 * \u2603 + \u2603) * 0.5 + (double)((24.0f - (float)n) / 18.0f + 0.125f) + 0.025, d3 + \u260318 * (double)\u2603).color(f3, \u2603, \u2603, 1.0f).endVertex();
                \u26032.pos(d + \u260316 * (double)\u2603 + 0.025, d2 + \u260317 * (double)(\u2603 * \u2603 + \u2603) * 0.5 + (double)((24.0f - (float)n) / 18.0f + 0.125f), d3 + \u260318 * (double)\u2603 + 0.025).color(f3, \u2603, \u2603, 1.0f).endVertex();
            }
            tessellator.draw();
            GlStateManager.enableLighting();
            GlStateManager.enableTexture2D();
            GlStateManager.enableCull();
        }
    }

    @Override
    protected /* synthetic */ boolean canRenderName(EntityLivingBase entityLivingBase) {
        return this.canRenderName((T)((EntityLiving)entityLivingBase));
    }
}

