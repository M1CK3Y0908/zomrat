/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.client.renderer.entity;

import net.minecraft.client.model.ModelDragon;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.WorldRenderer;
import net.minecraft.client.renderer.entity.RenderLiving;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.client.renderer.entity.layers.LayerEnderDragonDeath;
import net.minecraft.client.renderer.entity.layers.LayerEnderDragonEyes;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.entity.boss.BossStatus;
import net.minecraft.entity.boss.EntityDragon;
import net.minecraft.util.MathHelper;
import net.minecraft.util.ResourceLocation;

public class RenderDragon
extends RenderLiving<EntityDragon> {
    private static final ResourceLocation enderDragonCrystalBeamTextures = new ResourceLocation("textures/entity/endercrystal/endercrystal_beam.png");
    private static final ResourceLocation enderDragonExplodingTextures = new ResourceLocation("textures/entity/enderdragon/dragon_exploding.png");
    private static final ResourceLocation enderDragonTextures = new ResourceLocation("textures/entity/enderdragon/dragon.png");
    protected ModelDragon modelDragon;

    public RenderDragon(RenderManager renderManager) {
        super(renderManager, new ModelDragon(0.0f), 0.5f);
        this.modelDragon = (ModelDragon)this.mainModel;
        this.addLayer(new LayerEnderDragonEyes(this));
        this.addLayer(new LayerEnderDragonDeath());
    }

    @Override
    protected void rotateCorpse(EntityDragon entityDragon, float f, float f2, float f3) {
        \u2603 = (float)entityDragon.getMovementOffsets(7, f3)[0];
        \u2603 = (float)(entityDragon.getMovementOffsets(5, f3)[1] - entityDragon.getMovementOffsets(10, f3)[1]);
        GlStateManager.rotate(-\u2603, 0.0f, 1.0f, 0.0f);
        GlStateManager.rotate(\u2603 * 10.0f, 1.0f, 0.0f, 0.0f);
        GlStateManager.translate(0.0f, 0.0f, 1.0f);
        if (entityDragon.deathTime > 0) {
            \u2603 = ((float)entityDragon.deathTime + f3 - 1.0f) / 20.0f * 1.6f;
            if ((\u2603 = MathHelper.sqrt_float(\u2603)) > 1.0f) {
                \u2603 = 1.0f;
            }
            GlStateManager.rotate(\u2603 * this.getDeathMaxRotation(entityDragon), 0.0f, 0.0f, 1.0f);
        }
    }

    @Override
    protected void renderModel(EntityDragon entityDragon, float f, float f2, float f3, float f4, float f5, float f6) {
        if (entityDragon.deathTicks > 0) {
            \u2603 = (float)entityDragon.deathTicks / 200.0f;
            GlStateManager.depthFunc(515);
            GlStateManager.enableAlpha();
            GlStateManager.alphaFunc(516, \u2603);
            this.bindTexture(enderDragonExplodingTextures);
            this.mainModel.render(entityDragon, f, f2, f3, f4, f5, f6);
            GlStateManager.alphaFunc(516, 0.1f);
            GlStateManager.depthFunc(514);
        }
        this.bindEntityTexture(entityDragon);
        this.mainModel.render(entityDragon, f, f2, f3, f4, f5, f6);
        if (entityDragon.hurtTime > 0) {
            GlStateManager.depthFunc(514);
            GlStateManager.disableTexture2D();
            GlStateManager.enableBlend();
            GlStateManager.blendFunc(770, 771);
            GlStateManager.color(1.0f, 0.0f, 0.0f, 0.5f);
            this.mainModel.render(entityDragon, f, f2, f3, f4, f5, f6);
            GlStateManager.enableTexture2D();
            GlStateManager.disableBlend();
            GlStateManager.depthFunc(515);
        }
    }

    @Override
    public void doRender(EntityDragon entityDragon, double d, double d2, double d3, float f, float f2) {
        BossStatus.setBossStatus(entityDragon, false);
        super.doRender(entityDragon, d, d2, d3, f, f2);
        if (entityDragon.healingEnderCrystal != null) {
            this.drawRechargeRay(entityDragon, d, d2, d3, f2);
        }
    }

    protected void drawRechargeRay(EntityDragon entityDragon, double d, double d2, double d3, float f) {
        \u2603 = (float)entityDragon.healingEnderCrystal.innerRotation + f;
        \u2603 = MathHelper.sin(\u2603 * 0.2f) / 2.0f + 0.5f;
        \u2603 = (\u2603 * \u2603 + \u2603) * 0.2f;
        \u2603 = (float)(entityDragon.healingEnderCrystal.posX - entityDragon.posX - (entityDragon.prevPosX - entityDragon.posX) * (double)(1.0f - f));
        \u2603 = (float)((double)\u2603 + entityDragon.healingEnderCrystal.posY - 1.0 - entityDragon.posY - (entityDragon.prevPosY - entityDragon.posY) * (double)(1.0f - f));
        \u2603 = (float)(entityDragon.healingEnderCrystal.posZ - entityDragon.posZ - (entityDragon.prevPosZ - entityDragon.posZ) * (double)(1.0f - f));
        \u2603 = MathHelper.sqrt_float(\u2603 * \u2603 + \u2603 * \u2603);
        \u2603 = MathHelper.sqrt_float(\u2603 * \u2603 + \u2603 * \u2603 + \u2603 * \u2603);
        GlStateManager.pushMatrix();
        GlStateManager.translate((float)d, (float)d2 + 2.0f, (float)d3);
        GlStateManager.rotate((float)(-Math.atan2(\u2603, \u2603)) * 180.0f / (float)Math.PI - 90.0f, 0.0f, 1.0f, 0.0f);
        GlStateManager.rotate((float)(-Math.atan2(\u2603, \u2603)) * 180.0f / (float)Math.PI - 90.0f, 1.0f, 0.0f, 0.0f);
        Tessellator tessellator = Tessellator.getInstance();
        WorldRenderer \u26032 = tessellator.getWorldRenderer();
        RenderHelper.disableStandardItemLighting();
        GlStateManager.disableCull();
        this.bindTexture(enderDragonCrystalBeamTextures);
        GlStateManager.shadeModel(7425);
        float \u26033 = 0.0f - ((float)entityDragon.ticksExisted + f) * 0.01f;
        float \u26034 = MathHelper.sqrt_float(\u2603 * \u2603 + \u2603 * \u2603 + \u2603 * \u2603) / 32.0f - ((float)entityDragon.ticksExisted + f) * 0.01f;
        \u26032.begin(5, DefaultVertexFormats.POSITION_TEX_COLOR);
        int \u26035 = 8;
        for (int i = 0; i <= 8; ++i) {
            float f2 = MathHelper.sin((float)(i % 8) * (float)Math.PI * 2.0f / 8.0f) * 0.75f;
            \u2603 = MathHelper.cos((float)(i % 8) * (float)Math.PI * 2.0f / 8.0f) * 0.75f;
            \u2603 = (float)(i % 8) * 1.0f / 8.0f;
            \u26032.pos(f2 * 0.2f, \u2603 * 0.2f, 0.0).tex(\u2603, \u26034).color(0, 0, 0, 255).endVertex();
            \u26032.pos(f2, \u2603, \u2603).tex(\u2603, \u26033).color(255, 255, 255, 255).endVertex();
        }
        tessellator.draw();
        GlStateManager.enableCull();
        GlStateManager.shadeModel(7424);
        RenderHelper.enableStandardItemLighting();
        GlStateManager.popMatrix();
    }

    @Override
    protected ResourceLocation getEntityTexture(EntityDragon entityDragon) {
        return enderDragonTextures;
    }
}

