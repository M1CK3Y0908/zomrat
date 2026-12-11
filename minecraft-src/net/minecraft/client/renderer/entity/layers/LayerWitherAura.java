/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.client.renderer.entity.layers;

import net.minecraft.client.model.ModelWither;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.entity.RenderWither;
import net.minecraft.client.renderer.entity.layers.LayerRenderer;
import net.minecraft.entity.boss.EntityWither;
import net.minecraft.util.MathHelper;
import net.minecraft.util.ResourceLocation;

public class LayerWitherAura
implements LayerRenderer<EntityWither> {
    private static final ResourceLocation WITHER_ARMOR = new ResourceLocation("textures/entity/wither/wither_armor.png");
    private final RenderWither witherRenderer;
    private final ModelWither witherModel = new ModelWither(0.5f);

    public LayerWitherAura(RenderWither renderWither) {
        this.witherRenderer = renderWither;
    }

    @Override
    public void doRenderLayer(EntityWither entityWither, float f, float f2, float f3, float f4, float f5, float f6, float f7) {
        if (!entityWither.isArmored()) {
            return;
        }
        GlStateManager.depthMask(!entityWither.isInvisible());
        this.witherRenderer.bindTexture(WITHER_ARMOR);
        GlStateManager.matrixMode(5890);
        GlStateManager.loadIdentity();
        \u2603 = (float)entityWither.ticksExisted + f3;
        \u2603 = MathHelper.cos(\u2603 * 0.02f) * 3.0f;
        \u2603 = \u2603 * 0.01f;
        GlStateManager.translate(\u2603, \u2603, 0.0f);
        GlStateManager.matrixMode(5888);
        GlStateManager.enableBlend();
        \u2603 = 0.5f;
        GlStateManager.color(\u2603, \u2603, \u2603, 1.0f);
        GlStateManager.disableLighting();
        GlStateManager.blendFunc(1, 1);
        this.witherModel.setLivingAnimations(entityWither, f, f2, f3);
        this.witherModel.setModelAttributes(this.witherRenderer.getMainModel());
        this.witherModel.render(entityWither, f, f2, f4, f5, f6, f7);
        GlStateManager.matrixMode(5890);
        GlStateManager.loadIdentity();
        GlStateManager.matrixMode(5888);
        GlStateManager.enableLighting();
        GlStateManager.disableBlend();
    }

    @Override
    public boolean shouldCombineTextures() {
        return false;
    }
}

