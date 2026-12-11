/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.client.renderer.entity;

import net.minecraft.client.model.ModelIronGolem;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.entity.RenderLiving;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.client.renderer.entity.layers.LayerIronGolemFlower;
import net.minecraft.entity.monster.EntityIronGolem;
import net.minecraft.util.ResourceLocation;

public class RenderIronGolem
extends RenderLiving<EntityIronGolem> {
    private static final ResourceLocation ironGolemTextures = new ResourceLocation("textures/entity/iron_golem.png");

    public RenderIronGolem(RenderManager renderManager) {
        super(renderManager, new ModelIronGolem(), 0.5f);
        this.addLayer(new LayerIronGolemFlower(this));
    }

    @Override
    protected ResourceLocation getEntityTexture(EntityIronGolem entityIronGolem) {
        return ironGolemTextures;
    }

    @Override
    protected void rotateCorpse(EntityIronGolem entityIronGolem, float f, float f2, float f3) {
        super.rotateCorpse(entityIronGolem, f, f2, f3);
        if ((double)entityIronGolem.limbSwingAmount < 0.01) {
            return;
        }
        \u2603 = 13.0f;
        \u2603 = entityIronGolem.limbSwing - entityIronGolem.limbSwingAmount * (1.0f - f3) + 6.0f;
        \u2603 = (Math.abs(\u2603 % \u2603 - \u2603 * 0.5f) - \u2603 * 0.25f) / (\u2603 * 0.25f);
        GlStateManager.rotate(6.5f * \u2603, 0.0f, 0.0f, 1.0f);
    }
}

