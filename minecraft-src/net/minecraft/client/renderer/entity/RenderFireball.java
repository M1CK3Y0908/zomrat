/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.client.renderer.entity;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.WorldRenderer;
import net.minecraft.client.renderer.entity.Render;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.entity.projectile.EntityFireball;
import net.minecraft.init.Items;
import net.minecraft.util.ResourceLocation;

public class RenderFireball
extends Render<EntityFireball> {
    private float scale;

    public RenderFireball(RenderManager renderManager, float f) {
        super(renderManager);
        this.scale = f;
    }

    @Override
    public void doRender(EntityFireball entityFireball, double d, double d2, double d3, float f, float f2) {
        GlStateManager.pushMatrix();
        this.bindEntityTexture(entityFireball);
        GlStateManager.translate((float)d, (float)d2, (float)d3);
        GlStateManager.enableRescaleNormal();
        GlStateManager.scale(this.scale, this.scale, this.scale);
        TextureAtlasSprite textureAtlasSprite = Minecraft.getMinecraft().getRenderItem().getItemModelMesher().getParticleIcon(Items.fire_charge);
        Tessellator \u26032 = Tessellator.getInstance();
        WorldRenderer \u26033 = \u26032.getWorldRenderer();
        float \u26034 = textureAtlasSprite.getMinU();
        float \u26035 = textureAtlasSprite.getMaxU();
        float \u26036 = textureAtlasSprite.getMinV();
        float \u26037 = textureAtlasSprite.getMaxV();
        float \u26038 = 1.0f;
        float \u26039 = 0.5f;
        float \u260310 = 0.25f;
        GlStateManager.rotate(180.0f - this.renderManager.playerViewY, 0.0f, 1.0f, 0.0f);
        GlStateManager.rotate(-this.renderManager.playerViewX, 1.0f, 0.0f, 0.0f);
        \u26033.begin(7, DefaultVertexFormats.POSITION_TEX_NORMAL);
        \u26033.pos(-0.5, -0.25, 0.0).tex(\u26034, \u26037).normal(0.0f, 1.0f, 0.0f).endVertex();
        \u26033.pos(0.5, -0.25, 0.0).tex(\u26035, \u26037).normal(0.0f, 1.0f, 0.0f).endVertex();
        \u26033.pos(0.5, 0.75, 0.0).tex(\u26035, \u26036).normal(0.0f, 1.0f, 0.0f).endVertex();
        \u26033.pos(-0.5, 0.75, 0.0).tex(\u26034, \u26036).normal(0.0f, 1.0f, 0.0f).endVertex();
        \u26032.draw();
        GlStateManager.disableRescaleNormal();
        GlStateManager.popMatrix();
        super.doRender(entityFireball, d, d2, d3, f, f2);
    }

    @Override
    protected ResourceLocation getEntityTexture(EntityFireball entityFireball) {
        return TextureMap.locationBlocksTexture;
    }
}

