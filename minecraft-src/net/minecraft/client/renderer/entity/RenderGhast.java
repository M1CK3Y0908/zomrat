/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.client.renderer.entity;

import net.minecraft.client.model.ModelGhast;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.entity.RenderLiving;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.entity.monster.EntityGhast;
import net.minecraft.util.ResourceLocation;

public class RenderGhast
extends RenderLiving<EntityGhast> {
    private static final ResourceLocation ghastTextures = new ResourceLocation("textures/entity/ghast/ghast.png");
    private static final ResourceLocation ghastShootingTextures = new ResourceLocation("textures/entity/ghast/ghast_shooting.png");

    public RenderGhast(RenderManager renderManager) {
        super(renderManager, new ModelGhast(), 0.5f);
    }

    @Override
    protected ResourceLocation getEntityTexture(EntityGhast entityGhast) {
        if (entityGhast.isAttacking()) {
            return ghastShootingTextures;
        }
        return ghastTextures;
    }

    @Override
    protected void preRenderCallback(EntityGhast entityGhast, float f) {
        \u2603 = 1.0f;
        \u2603 = (8.0f + \u2603) / 2.0f;
        \u2603 = (8.0f + 1.0f / \u2603) / 2.0f;
        GlStateManager.scale(\u2603, \u2603, \u2603);
        GlStateManager.color(1.0f, 1.0f, 1.0f, 1.0f);
    }
}

