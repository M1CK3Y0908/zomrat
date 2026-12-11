/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.client.renderer.tileentity;

import java.nio.FloatBuffer;
import java.util.Random;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.ActiveRenderInfo;
import net.minecraft.client.renderer.GLAllocation;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.WorldRenderer;
import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.tileentity.TileEntityEndPortal;
import net.minecraft.util.ResourceLocation;

public class TileEntityEndPortalRenderer
extends TileEntitySpecialRenderer<TileEntityEndPortal> {
    private static final ResourceLocation END_SKY_TEXTURE = new ResourceLocation("textures/environment/end_sky.png");
    private static final ResourceLocation END_PORTAL_TEXTURE = new ResourceLocation("textures/entity/end_portal.png");
    private static final Random field_147527_e = new Random(31100L);
    FloatBuffer field_147528_b = GLAllocation.createDirectFloatBuffer(16);

    @Override
    public void renderTileEntityAt(TileEntityEndPortal tileEntityEndPortal, double d, double d2, double d3, float f, int n) {
        float f2 = (float)this.rendererDispatcher.entityX;
        \u2603 = (float)this.rendererDispatcher.entityY;
        \u2603 = (float)this.rendererDispatcher.entityZ;
        GlStateManager.disableLighting();
        field_147527_e.setSeed(31100L);
        \u2603 = 0.75f;
        for (int i = 0; i < 16; ++i) {
            GlStateManager.pushMatrix();
            float f3 = 16 - i;
            \u2603 = 0.0625f;
            \u2603 = 1.0f / (f3 + 1.0f);
            if (i == 0) {
                this.bindTexture(END_SKY_TEXTURE);
                \u2603 = 0.1f;
                f3 = 65.0f;
                \u2603 = 0.125f;
                GlStateManager.enableBlend();
                GlStateManager.blendFunc(770, 771);
            }
            if (i >= 1) {
                this.bindTexture(END_PORTAL_TEXTURE);
            }
            if (i == 1) {
                GlStateManager.enableBlend();
                GlStateManager.blendFunc(1, 1);
                \u2603 = 0.5f;
            }
            \u2603 = (float)(-(d2 + (double)\u2603));
            \u2603 = \u2603 + (float)ActiveRenderInfo.getPosition().yCoord;
            \u2603 = \u2603 + f3 + (float)ActiveRenderInfo.getPosition().yCoord;
            \u2603 = \u2603 / \u2603;
            \u2603 = (float)(d2 + (double)\u2603) + \u2603;
            GlStateManager.translate(f2, \u2603, \u2603);
            GlStateManager.texGen(GlStateManager.TexGen.S, 9217);
            GlStateManager.texGen(GlStateManager.TexGen.T, 9217);
            GlStateManager.texGen(GlStateManager.TexGen.R, 9217);
            GlStateManager.texGen(GlStateManager.TexGen.Q, 9216);
            GlStateManager.texGen(GlStateManager.TexGen.S, 9473, this.func_147525_a(1.0f, 0.0f, 0.0f, 0.0f));
            GlStateManager.texGen(GlStateManager.TexGen.T, 9473, this.func_147525_a(0.0f, 0.0f, 1.0f, 0.0f));
            GlStateManager.texGen(GlStateManager.TexGen.R, 9473, this.func_147525_a(0.0f, 0.0f, 0.0f, 1.0f));
            GlStateManager.texGen(GlStateManager.TexGen.Q, 9474, this.func_147525_a(0.0f, 1.0f, 0.0f, 0.0f));
            GlStateManager.enableTexGenCoord(GlStateManager.TexGen.S);
            GlStateManager.enableTexGenCoord(GlStateManager.TexGen.T);
            GlStateManager.enableTexGenCoord(GlStateManager.TexGen.R);
            GlStateManager.enableTexGenCoord(GlStateManager.TexGen.Q);
            GlStateManager.popMatrix();
            GlStateManager.matrixMode(5890);
            GlStateManager.pushMatrix();
            GlStateManager.loadIdentity();
            GlStateManager.translate(0.0f, (float)(Minecraft.getSystemTime() % 700000L) / 700000.0f, 0.0f);
            GlStateManager.scale(\u2603, \u2603, \u2603);
            GlStateManager.translate(0.5f, 0.5f, 0.0f);
            GlStateManager.rotate((float)(i * i * 4321 + i * 9) * 2.0f, 0.0f, 0.0f, 1.0f);
            GlStateManager.translate(-0.5f, -0.5f, 0.0f);
            GlStateManager.translate(-f2, -\u2603, -\u2603);
            \u2603 = \u2603 + (float)ActiveRenderInfo.getPosition().yCoord;
            GlStateManager.translate((float)ActiveRenderInfo.getPosition().xCoord * f3 / \u2603, (float)ActiveRenderInfo.getPosition().zCoord * f3 / \u2603, -\u2603);
            Tessellator \u26032 = Tessellator.getInstance();
            WorldRenderer \u26033 = \u26032.getWorldRenderer();
            \u26033.begin(7, DefaultVertexFormats.POSITION_COLOR);
            \u2603 = (field_147527_e.nextFloat() * 0.5f + 0.1f) * \u2603;
            \u2603 = (field_147527_e.nextFloat() * 0.5f + 0.4f) * \u2603;
            \u2603 = (field_147527_e.nextFloat() * 0.5f + 0.5f) * \u2603;
            if (i == 0) {
                \u2603 = \u2603 = 1.0f * \u2603;
                \u2603 = \u2603;
            }
            \u26033.pos(d, d2 + (double)\u2603, d3).color(\u2603, \u2603, \u2603, 1.0f).endVertex();
            \u26033.pos(d, d2 + (double)\u2603, d3 + 1.0).color(\u2603, \u2603, \u2603, 1.0f).endVertex();
            \u26033.pos(d + 1.0, d2 + (double)\u2603, d3 + 1.0).color(\u2603, \u2603, \u2603, 1.0f).endVertex();
            \u26033.pos(d + 1.0, d2 + (double)\u2603, d3).color(\u2603, \u2603, \u2603, 1.0f).endVertex();
            \u26032.draw();
            GlStateManager.popMatrix();
            GlStateManager.matrixMode(5888);
            this.bindTexture(END_SKY_TEXTURE);
        }
        GlStateManager.disableBlend();
        GlStateManager.disableTexGenCoord(GlStateManager.TexGen.S);
        GlStateManager.disableTexGenCoord(GlStateManager.TexGen.T);
        GlStateManager.disableTexGenCoord(GlStateManager.TexGen.R);
        GlStateManager.disableTexGenCoord(GlStateManager.TexGen.Q);
        GlStateManager.enableLighting();
    }

    private FloatBuffer func_147525_a(float f, float f2, float f3, float f4) {
        this.field_147528_b.clear();
        this.field_147528_b.put(f).put(f2).put(f3).put(f4);
        this.field_147528_b.flip();
        return this.field_147528_b;
    }
}

