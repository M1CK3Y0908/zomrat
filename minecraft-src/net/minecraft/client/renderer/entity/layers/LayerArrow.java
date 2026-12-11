/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.client.renderer.entity.layers;

import java.util.Random;
import net.minecraft.client.model.ModelBox;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.client.renderer.entity.RendererLivingEntity;
import net.minecraft.client.renderer.entity.layers.LayerRenderer;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.projectile.EntityArrow;
import net.minecraft.util.MathHelper;

public class LayerArrow
implements LayerRenderer<EntityLivingBase> {
    private final RendererLivingEntity field_177168_a;

    public LayerArrow(RendererLivingEntity rendererLivingEntity) {
        this.field_177168_a = rendererLivingEntity;
    }

    @Override
    public void doRenderLayer(EntityLivingBase entityLivingBase, float f, float f2, float f3, float f4, float f5, float f6, float f7) {
        int n = entityLivingBase.getArrowCountInEntity();
        if (n <= 0) {
            return;
        }
        EntityArrow \u26032 = new EntityArrow(entityLivingBase.worldObj, entityLivingBase.posX, entityLivingBase.posY, entityLivingBase.posZ);
        Random \u26033 = new Random(entityLivingBase.getEntityId());
        RenderHelper.disableStandardItemLighting();
        for (\u2603 = 0; \u2603 < n; ++\u2603) {
            GlStateManager.pushMatrix();
            ModelRenderer modelRenderer = this.field_177168_a.getMainModel().getRandomModelBox(\u26033);
            ModelBox \u26034 = modelRenderer.cubeList.get(\u26033.nextInt(modelRenderer.cubeList.size()));
            modelRenderer.postRender(0.0625f);
            float \u26035 = \u26033.nextFloat();
            float \u26036 = \u26033.nextFloat();
            float \u26037 = \u26033.nextFloat();
            float \u26038 = (\u26034.posX1 + (\u26034.posX2 - \u26034.posX1) * \u26035) / 16.0f;
            float \u26039 = (\u26034.posY1 + (\u26034.posY2 - \u26034.posY1) * \u26036) / 16.0f;
            float \u260310 = (\u26034.posZ1 + (\u26034.posZ2 - \u26034.posZ1) * \u26037) / 16.0f;
            GlStateManager.translate(\u26038, \u26039, \u260310);
            \u26035 = \u26035 * 2.0f - 1.0f;
            \u26036 = \u26036 * 2.0f - 1.0f;
            \u26037 = \u26037 * 2.0f - 1.0f;
            float \u260311 = MathHelper.sqrt_float((\u26035 *= -1.0f) * \u26035 + (\u26037 *= -1.0f) * \u26037);
            \u26032.prevRotationYaw = \u26032.rotationYaw = (float)(Math.atan2(\u26035, \u26037) * 180.0 / 3.1415927410125732);
            \u26032.prevRotationPitch = \u26032.rotationPitch = (float)(Math.atan2(\u26036 *= -1.0f, \u260311) * 180.0 / 3.1415927410125732);
            double \u260312 = 0.0;
            double \u260313 = 0.0;
            double \u260314 = 0.0;
            this.field_177168_a.getRenderManager().renderEntityWithPosYaw(\u26032, \u260312, \u260313, \u260314, 0.0f, f3);
            GlStateManager.popMatrix();
        }
        RenderHelper.enableStandardItemLighting();
    }

    @Override
    public boolean shouldCombineTextures() {
        return false;
    }
}

