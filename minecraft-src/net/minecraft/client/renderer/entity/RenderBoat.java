/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.client.renderer.entity;

import net.minecraft.client.model.ModelBase;
import net.minecraft.client.model.ModelBoat;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.entity.Render;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.entity.item.EntityBoat;
import net.minecraft.util.MathHelper;
import net.minecraft.util.ResourceLocation;

public class RenderBoat
extends Render<EntityBoat> {
    private static final ResourceLocation boatTextures = new ResourceLocation("textures/entity/boat.png");
    protected ModelBase modelBoat = new ModelBoat();

    public RenderBoat(RenderManager renderManager) {
        super(renderManager);
        this.shadowSize = 0.5f;
    }

    @Override
    public void doRender(EntityBoat entityBoat, double d, double d2, double d3, float f, float f2) {
        GlStateManager.pushMatrix();
        GlStateManager.translate((float)d, (float)d2 + 0.25f, (float)d3);
        GlStateManager.rotate(180.0f - f, 0.0f, 1.0f, 0.0f);
        \u2603 = (float)entityBoat.getTimeSinceHit() - f2;
        \u2603 = entityBoat.getDamageTaken() - f2;
        if (\u2603 < 0.0f) {
            \u2603 = 0.0f;
        }
        if (\u2603 > 0.0f) {
            GlStateManager.rotate(MathHelper.sin(\u2603) * \u2603 * \u2603 / 10.0f * (float)entityBoat.getForwardDirection(), 1.0f, 0.0f, 0.0f);
        }
        \u2603 = 0.75f;
        GlStateManager.scale(\u2603, \u2603, \u2603);
        GlStateManager.scale(1.0f / \u2603, 1.0f / \u2603, 1.0f / \u2603);
        this.bindEntityTexture(entityBoat);
        GlStateManager.scale(-1.0f, -1.0f, 1.0f);
        this.modelBoat.render(entityBoat, 0.0f, 0.0f, -0.1f, 0.0f, 0.0f, 0.0625f);
        GlStateManager.popMatrix();
        super.doRender(entityBoat, d, d2, d3, f, f2);
    }

    @Override
    protected ResourceLocation getEntityTexture(EntityBoat entityBoat) {
        return boatTextures;
    }
}

