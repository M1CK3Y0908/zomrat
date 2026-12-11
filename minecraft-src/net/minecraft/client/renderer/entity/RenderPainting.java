/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.client.renderer.entity;

import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.WorldRenderer;
import net.minecraft.client.renderer.entity.Render;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.entity.item.EntityPainting;
import net.minecraft.util.BlockPos;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.MathHelper;
import net.minecraft.util.ResourceLocation;

public class RenderPainting
extends Render<EntityPainting> {
    private static final ResourceLocation KRISTOFFER_PAINTING_TEXTURE = new ResourceLocation("textures/painting/paintings_kristoffer_zetterstrand.png");

    public RenderPainting(RenderManager renderManager) {
        super(renderManager);
    }

    @Override
    public void doRender(EntityPainting entityPainting, double d, double d2, double d3, float f, float f2) {
        GlStateManager.pushMatrix();
        GlStateManager.translate(d, d2, d3);
        GlStateManager.rotate(180.0f - f, 0.0f, 1.0f, 0.0f);
        GlStateManager.enableRescaleNormal();
        this.bindEntityTexture(entityPainting);
        EntityPainting.EnumArt enumArt = entityPainting.art;
        float \u26032 = 0.0625f;
        GlStateManager.scale(\u26032, \u26032, \u26032);
        this.renderPainting(entityPainting, enumArt.sizeX, enumArt.sizeY, enumArt.offsetX, enumArt.offsetY);
        GlStateManager.disableRescaleNormal();
        GlStateManager.popMatrix();
        super.doRender(entityPainting, d, d2, d3, f, f2);
    }

    @Override
    protected ResourceLocation getEntityTexture(EntityPainting entityPainting) {
        return KRISTOFFER_PAINTING_TEXTURE;
    }

    private void renderPainting(EntityPainting entityPainting, int n, int n2, int n3, int n4) {
        float f = (float)(-n) / 2.0f;
        \u2603 = (float)(-n2) / 2.0f;
        \u2603 = 0.5f;
        \u2603 = 0.75f;
        \u2603 = 0.8125f;
        \u2603 = 0.0f;
        \u2603 = 0.0625f;
        \u2603 = 0.75f;
        \u2603 = 0.8125f;
        \u2603 = 0.001953125f;
        \u2603 = 0.001953125f;
        \u2603 = 0.7519531f;
        \u2603 = 0.7519531f;
        \u2603 = 0.0f;
        \u2603 = 0.0625f;
        for (int i = 0; i < n / 16; ++i) {
            for (\u2603 = 0; \u2603 < n2 / 16; ++\u2603) {
                float f2 = f + (float)((i + 1) * 16);
                \u2603 = f + (float)(i * 16);
                \u2603 = \u2603 + (float)((\u2603 + 1) * 16);
                \u2603 = \u2603 + (float)(\u2603 * 16);
                this.setLightmap(entityPainting, (f2 + \u2603) / 2.0f, (\u2603 + \u2603) / 2.0f);
                \u2603 = (float)(n3 + n - i * 16) / 256.0f;
                \u2603 = (float)(n3 + n - (i + 1) * 16) / 256.0f;
                \u2603 = (float)(n4 + n2 - \u2603 * 16) / 256.0f;
                \u2603 = (float)(n4 + n2 - (\u2603 + 1) * 16) / 256.0f;
                Tessellator \u26032 = Tessellator.getInstance();
                WorldRenderer \u26033 = \u26032.getWorldRenderer();
                \u26033.begin(7, DefaultVertexFormats.POSITION_TEX_NORMAL);
                \u26033.pos(f2, \u2603, -\u2603).tex(\u2603, \u2603).normal(0.0f, 0.0f, -1.0f).endVertex();
                \u26033.pos(\u2603, \u2603, -\u2603).tex(\u2603, \u2603).normal(0.0f, 0.0f, -1.0f).endVertex();
                \u26033.pos(\u2603, \u2603, -\u2603).tex(\u2603, \u2603).normal(0.0f, 0.0f, -1.0f).endVertex();
                \u26033.pos(f2, \u2603, -\u2603).tex(\u2603, \u2603).normal(0.0f, 0.0f, -1.0f).endVertex();
                \u26033.pos(f2, \u2603, \u2603).tex(\u2603, \u2603).normal(0.0f, 0.0f, 1.0f).endVertex();
                \u26033.pos(\u2603, \u2603, \u2603).tex(\u2603, \u2603).normal(0.0f, 0.0f, 1.0f).endVertex();
                \u26033.pos(\u2603, \u2603, \u2603).tex(\u2603, \u2603).normal(0.0f, 0.0f, 1.0f).endVertex();
                \u26033.pos(f2, \u2603, \u2603).tex(\u2603, \u2603).normal(0.0f, 0.0f, 1.0f).endVertex();
                \u26033.pos(f2, \u2603, -\u2603).tex(\u2603, \u2603).normal(0.0f, 1.0f, 0.0f).endVertex();
                \u26033.pos(\u2603, \u2603, -\u2603).tex(\u2603, \u2603).normal(0.0f, 1.0f, 0.0f).endVertex();
                \u26033.pos(\u2603, \u2603, \u2603).tex(\u2603, \u2603).normal(0.0f, 1.0f, 0.0f).endVertex();
                \u26033.pos(f2, \u2603, \u2603).tex(\u2603, \u2603).normal(0.0f, 1.0f, 0.0f).endVertex();
                \u26033.pos(f2, \u2603, \u2603).tex(\u2603, \u2603).normal(0.0f, -1.0f, 0.0f).endVertex();
                \u26033.pos(\u2603, \u2603, \u2603).tex(\u2603, \u2603).normal(0.0f, -1.0f, 0.0f).endVertex();
                \u26033.pos(\u2603, \u2603, -\u2603).tex(\u2603, \u2603).normal(0.0f, -1.0f, 0.0f).endVertex();
                \u26033.pos(f2, \u2603, -\u2603).tex(\u2603, \u2603).normal(0.0f, -1.0f, 0.0f).endVertex();
                \u26033.pos(f2, \u2603, \u2603).tex(\u2603, \u2603).normal(-1.0f, 0.0f, 0.0f).endVertex();
                \u26033.pos(f2, \u2603, \u2603).tex(\u2603, \u2603).normal(-1.0f, 0.0f, 0.0f).endVertex();
                \u26033.pos(f2, \u2603, -\u2603).tex(\u2603, \u2603).normal(-1.0f, 0.0f, 0.0f).endVertex();
                \u26033.pos(f2, \u2603, -\u2603).tex(\u2603, \u2603).normal(-1.0f, 0.0f, 0.0f).endVertex();
                \u26033.pos(\u2603, \u2603, -\u2603).tex(\u2603, \u2603).normal(1.0f, 0.0f, 0.0f).endVertex();
                \u26033.pos(\u2603, \u2603, -\u2603).tex(\u2603, \u2603).normal(1.0f, 0.0f, 0.0f).endVertex();
                \u26033.pos(\u2603, \u2603, \u2603).tex(\u2603, \u2603).normal(1.0f, 0.0f, 0.0f).endVertex();
                \u26033.pos(\u2603, \u2603, \u2603).tex(\u2603, \u2603).normal(1.0f, 0.0f, 0.0f).endVertex();
                \u26032.draw();
            }
        }
    }

    private void setLightmap(EntityPainting entityPainting, float f, float f2) {
        int n = MathHelper.floor_double(entityPainting.posX);
        \u2603 = MathHelper.floor_double(entityPainting.posY + (double)(f2 / 16.0f));
        \u2603 = MathHelper.floor_double(entityPainting.posZ);
        EnumFacing \u26032 = entityPainting.facingDirection;
        if (\u26032 == EnumFacing.NORTH) {
            n = MathHelper.floor_double(entityPainting.posX + (double)(f / 16.0f));
        }
        if (\u26032 == EnumFacing.WEST) {
            \u2603 = MathHelper.floor_double(entityPainting.posZ - (double)(f / 16.0f));
        }
        if (\u26032 == EnumFacing.SOUTH) {
            n = MathHelper.floor_double(entityPainting.posX - (double)(f / 16.0f));
        }
        if (\u26032 == EnumFacing.EAST) {
            \u2603 = MathHelper.floor_double(entityPainting.posZ + (double)(f / 16.0f));
        }
        \u2603 = this.renderManager.worldObj.getCombinedLight(new BlockPos(n, \u2603, \u2603), 0);
        \u2603 = \u2603 % 65536;
        \u2603 = \u2603 / 65536;
        OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, \u2603, \u2603);
        GlStateManager.color(1.0f, 1.0f, 1.0f);
    }
}

