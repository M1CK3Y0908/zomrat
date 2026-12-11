/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.client.renderer.entity;

import net.minecraft.client.model.ModelBase;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.entity.RenderLiving;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.client.renderer.entity.layers.LayerWolfCollar;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.passive.EntityWolf;
import net.minecraft.util.ResourceLocation;

public class RenderWolf
extends RenderLiving<EntityWolf> {
    private static final ResourceLocation wolfTextures = new ResourceLocation("textures/entity/wolf/wolf.png");
    private static final ResourceLocation tamedWolfTextures = new ResourceLocation("textures/entity/wolf/wolf_tame.png");
    private static final ResourceLocation anrgyWolfTextures = new ResourceLocation("textures/entity/wolf/wolf_angry.png");

    public RenderWolf(RenderManager renderManager, ModelBase modelBase, float f) {
        super(renderManager, modelBase, f);
        this.addLayer(new LayerWolfCollar(this));
    }

    @Override
    protected float handleRotationFloat(EntityWolf entityWolf, float f) {
        return entityWolf.getTailRotation();
    }

    @Override
    public void doRender(EntityWolf entityWolf, double d, double d2, double d3, float f, float f2) {
        if (entityWolf.isWolfWet()) {
            \u2603 = entityWolf.getBrightness(f2) * entityWolf.getShadingWhileWet(f2);
            GlStateManager.color(\u2603, \u2603, \u2603);
        }
        super.doRender(entityWolf, d, d2, d3, f, f2);
    }

    @Override
    protected ResourceLocation getEntityTexture(EntityWolf entityWolf) {
        if (entityWolf.isTamed()) {
            return tamedWolfTextures;
        }
        if (entityWolf.isAngry()) {
            return anrgyWolfTextures;
        }
        return wolfTextures;
    }

    @Override
    protected /* synthetic */ float handleRotationFloat(EntityLivingBase entityLivingBase, float f) {
        return this.handleRotationFloat((EntityWolf)entityLivingBase, f);
    }
}

