/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.client.renderer.entity;

import net.minecraft.client.model.ModelMagmaCube;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.entity.RenderLiving;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.entity.monster.EntityMagmaCube;
import net.minecraft.util.ResourceLocation;

public class RenderMagmaCube
extends RenderLiving<EntityMagmaCube> {
    private static final ResourceLocation magmaCubeTextures = new ResourceLocation("textures/entity/slime/magmacube.png");

    public RenderMagmaCube(RenderManager renderManager) {
        super(renderManager, new ModelMagmaCube(), 0.25f);
    }

    @Override
    protected ResourceLocation getEntityTexture(EntityMagmaCube entityMagmaCube) {
        return magmaCubeTextures;
    }

    @Override
    protected void preRenderCallback(EntityMagmaCube entityMagmaCube, float f) {
        int n = entityMagmaCube.getSlimeSize();
        float \u26032 = (entityMagmaCube.prevSquishFactor + (entityMagmaCube.squishFactor - entityMagmaCube.prevSquishFactor) * f) / ((float)n * 0.5f + 1.0f);
        float \u26033 = 1.0f / (\u26032 + 1.0f);
        float \u26034 = n;
        GlStateManager.scale(\u26033 * \u26034, 1.0f / \u26033 * \u26034, \u26033 * \u26034);
    }
}

