/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.client.renderer.entity;

import net.minecraft.client.model.ModelCreeper;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.entity.RenderLiving;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.client.renderer.entity.layers.LayerCreeperCharge;
import net.minecraft.entity.monster.EntityCreeper;
import net.minecraft.util.MathHelper;
import net.minecraft.util.ResourceLocation;

public class RenderCreeper
extends RenderLiving<EntityCreeper> {
    private static final ResourceLocation creeperTextures = new ResourceLocation("textures/entity/creeper/creeper.png");

    public RenderCreeper(RenderManager renderManager) {
        super(renderManager, new ModelCreeper(), 0.5f);
        this.addLayer(new LayerCreeperCharge(this));
    }

    @Override
    protected void preRenderCallback(EntityCreeper entityCreeper, float f) {
        \u2603 = entityCreeper.getCreeperFlashIntensity(f);
        \u2603 = 1.0f + MathHelper.sin(\u2603 * 100.0f) * \u2603 * 0.01f;
        \u2603 = MathHelper.clamp_float(\u2603, 0.0f, 1.0f);
        \u2603 *= \u2603;
        \u2603 *= \u2603;
        \u2603 = (1.0f + \u2603 * 0.4f) * \u2603;
        \u2603 = (1.0f + \u2603 * 0.1f) / \u2603;
        GlStateManager.scale(\u2603, \u2603, \u2603);
    }

    @Override
    protected int getColorMultiplier(EntityCreeper entityCreeper, float f, float f2) {
        \u2603 = entityCreeper.getCreeperFlashIntensity(f2);
        if ((int)(\u2603 * 10.0f) % 2 == 0) {
            return 0;
        }
        int n = (int)(\u2603 * 0.2f * 255.0f);
        n = MathHelper.clamp_int(n, 0, 255);
        return n << 24 | 0xFFFFFF;
    }

    @Override
    protected ResourceLocation getEntityTexture(EntityCreeper entityCreeper) {
        return creeperTextures;
    }
}

