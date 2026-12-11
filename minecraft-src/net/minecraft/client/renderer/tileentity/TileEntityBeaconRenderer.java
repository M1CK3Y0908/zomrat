/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.lwjgl.opengl.GL11
 */
package net.minecraft.client.renderer.tileentity;

import java.util.List;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.WorldRenderer;
import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.tileentity.TileEntityBeacon;
import net.minecraft.util.MathHelper;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

public class TileEntityBeaconRenderer
extends TileEntitySpecialRenderer<TileEntityBeacon> {
    private static final ResourceLocation beaconBeam = new ResourceLocation("textures/entity/beacon_beam.png");

    @Override
    public void renderTileEntityAt(TileEntityBeacon tileEntityBeacon, double d, double d2, double d3, float f, int n) {
        float f2 = tileEntityBeacon.shouldBeamRender();
        GlStateManager.alphaFunc(516, 0.1f);
        if (f2 > 0.0f) {
            Tessellator tessellator = Tessellator.getInstance();
            WorldRenderer \u26032 = tessellator.getWorldRenderer();
            GlStateManager.disableFog();
            List<TileEntityBeacon.BeamSegment> \u26033 = tileEntityBeacon.getBeamSegments();
            int \u26034 = 0;
            for (int i = 0; i < \u26033.size(); ++i) {
                TileEntityBeacon.BeamSegment beamSegment = \u26033.get(i);
                int \u26035 = \u26034 + beamSegment.getHeight();
                this.bindTexture(beaconBeam);
                GL11.glTexParameterf((int)3553, (int)10242, (float)10497.0f);
                GL11.glTexParameterf((int)3553, (int)10243, (float)10497.0f);
                GlStateManager.disableLighting();
                GlStateManager.disableCull();
                GlStateManager.disableBlend();
                GlStateManager.depthMask(true);
                GlStateManager.tryBlendFuncSeparate(770, 1, 1, 0);
                double \u26036 = (double)tileEntityBeacon.getWorld().getTotalWorldTime() + (double)f;
                double \u26037 = MathHelper.func_181162_h(-\u26036 * 0.2 - (double)MathHelper.floor_double(-\u26036 * 0.1));
                float \u26038 = beamSegment.getColors()[0];
                float \u26039 = beamSegment.getColors()[1];
                float \u260310 = beamSegment.getColors()[2];
                double \u260311 = \u26036 * 0.025 * -1.5;
                double \u260312 = 0.2;
                double \u260313 = 0.5 + Math.cos(\u260311 + 2.356194490192345) * 0.2;
                double \u260314 = 0.5 + Math.sin(\u260311 + 2.356194490192345) * 0.2;
                double \u260315 = 0.5 + Math.cos(\u260311 + 0.7853981633974483) * 0.2;
                double \u260316 = 0.5 + Math.sin(\u260311 + 0.7853981633974483) * 0.2;
                double \u260317 = 0.5 + Math.cos(\u260311 + 3.9269908169872414) * 0.2;
                double \u260318 = 0.5 + Math.sin(\u260311 + 3.9269908169872414) * 0.2;
                double \u260319 = 0.5 + Math.cos(\u260311 + 5.497787143782138) * 0.2;
                double \u260320 = 0.5 + Math.sin(\u260311 + 5.497787143782138) * 0.2;
                double \u260321 = 0.0;
                double \u260322 = 1.0;
                double \u260323 = -1.0 + \u26037;
                double \u260324 = (double)((float)beamSegment.getHeight() * f2) * 2.5 + \u260323;
                \u26032.begin(7, DefaultVertexFormats.POSITION_TEX_COLOR);
                \u26032.pos(d + \u260313, d2 + (double)\u26035, d3 + \u260314).tex(1.0, \u260324).color(\u26038, \u26039, \u260310, 1.0f).endVertex();
                \u26032.pos(d + \u260313, d2 + (double)\u26034, d3 + \u260314).tex(1.0, \u260323).color(\u26038, \u26039, \u260310, 1.0f).endVertex();
                \u26032.pos(d + \u260315, d2 + (double)\u26034, d3 + \u260316).tex(0.0, \u260323).color(\u26038, \u26039, \u260310, 1.0f).endVertex();
                \u26032.pos(d + \u260315, d2 + (double)\u26035, d3 + \u260316).tex(0.0, \u260324).color(\u26038, \u26039, \u260310, 1.0f).endVertex();
                \u26032.pos(d + \u260319, d2 + (double)\u26035, d3 + \u260320).tex(1.0, \u260324).color(\u26038, \u26039, \u260310, 1.0f).endVertex();
                \u26032.pos(d + \u260319, d2 + (double)\u26034, d3 + \u260320).tex(1.0, \u260323).color(\u26038, \u26039, \u260310, 1.0f).endVertex();
                \u26032.pos(d + \u260317, d2 + (double)\u26034, d3 + \u260318).tex(0.0, \u260323).color(\u26038, \u26039, \u260310, 1.0f).endVertex();
                \u26032.pos(d + \u260317, d2 + (double)\u26035, d3 + \u260318).tex(0.0, \u260324).color(\u26038, \u26039, \u260310, 1.0f).endVertex();
                \u26032.pos(d + \u260315, d2 + (double)\u26035, d3 + \u260316).tex(1.0, \u260324).color(\u26038, \u26039, \u260310, 1.0f).endVertex();
                \u26032.pos(d + \u260315, d2 + (double)\u26034, d3 + \u260316).tex(1.0, \u260323).color(\u26038, \u26039, \u260310, 1.0f).endVertex();
                \u26032.pos(d + \u260319, d2 + (double)\u26034, d3 + \u260320).tex(0.0, \u260323).color(\u26038, \u26039, \u260310, 1.0f).endVertex();
                \u26032.pos(d + \u260319, d2 + (double)\u26035, d3 + \u260320).tex(0.0, \u260324).color(\u26038, \u26039, \u260310, 1.0f).endVertex();
                \u26032.pos(d + \u260317, d2 + (double)\u26035, d3 + \u260318).tex(1.0, \u260324).color(\u26038, \u26039, \u260310, 1.0f).endVertex();
                \u26032.pos(d + \u260317, d2 + (double)\u26034, d3 + \u260318).tex(1.0, \u260323).color(\u26038, \u26039, \u260310, 1.0f).endVertex();
                \u26032.pos(d + \u260313, d2 + (double)\u26034, d3 + \u260314).tex(0.0, \u260323).color(\u26038, \u26039, \u260310, 1.0f).endVertex();
                \u26032.pos(d + \u260313, d2 + (double)\u26035, d3 + \u260314).tex(0.0, \u260324).color(\u26038, \u26039, \u260310, 1.0f).endVertex();
                tessellator.draw();
                GlStateManager.enableBlend();
                GlStateManager.tryBlendFuncSeparate(770, 771, 1, 0);
                GlStateManager.depthMask(false);
                \u260311 = 0.2;
                \u260312 = 0.2;
                \u260313 = 0.8;
                \u260314 = 0.2;
                \u260315 = 0.2;
                \u260316 = 0.8;
                \u260317 = 0.8;
                \u260318 = 0.8;
                \u260319 = 0.0;
                \u260320 = 1.0;
                \u260321 = -1.0 + \u26037;
                \u260322 = (double)((float)beamSegment.getHeight() * f2) + \u260321;
                \u26032.begin(7, DefaultVertexFormats.POSITION_TEX_COLOR);
                \u26032.pos(d + 0.2, d2 + (double)\u26035, d3 + 0.2).tex(1.0, \u260322).color(\u26038, \u26039, \u260310, 0.125f).endVertex();
                \u26032.pos(d + 0.2, d2 + (double)\u26034, d3 + 0.2).tex(1.0, \u260321).color(\u26038, \u26039, \u260310, 0.125f).endVertex();
                \u26032.pos(d + 0.8, d2 + (double)\u26034, d3 + 0.2).tex(0.0, \u260321).color(\u26038, \u26039, \u260310, 0.125f).endVertex();
                \u26032.pos(d + 0.8, d2 + (double)\u26035, d3 + 0.2).tex(0.0, \u260322).color(\u26038, \u26039, \u260310, 0.125f).endVertex();
                \u26032.pos(d + 0.8, d2 + (double)\u26035, d3 + 0.8).tex(1.0, \u260322).color(\u26038, \u26039, \u260310, 0.125f).endVertex();
                \u26032.pos(d + 0.8, d2 + (double)\u26034, d3 + 0.8).tex(1.0, \u260321).color(\u26038, \u26039, \u260310, 0.125f).endVertex();
                \u26032.pos(d + 0.2, d2 + (double)\u26034, d3 + 0.8).tex(0.0, \u260321).color(\u26038, \u26039, \u260310, 0.125f).endVertex();
                \u26032.pos(d + 0.2, d2 + (double)\u26035, d3 + 0.8).tex(0.0, \u260322).color(\u26038, \u26039, \u260310, 0.125f).endVertex();
                \u26032.pos(d + 0.8, d2 + (double)\u26035, d3 + 0.2).tex(1.0, \u260322).color(\u26038, \u26039, \u260310, 0.125f).endVertex();
                \u26032.pos(d + 0.8, d2 + (double)\u26034, d3 + 0.2).tex(1.0, \u260321).color(\u26038, \u26039, \u260310, 0.125f).endVertex();
                \u26032.pos(d + 0.8, d2 + (double)\u26034, d3 + 0.8).tex(0.0, \u260321).color(\u26038, \u26039, \u260310, 0.125f).endVertex();
                \u26032.pos(d + 0.8, d2 + (double)\u26035, d3 + 0.8).tex(0.0, \u260322).color(\u26038, \u26039, \u260310, 0.125f).endVertex();
                \u26032.pos(d + 0.2, d2 + (double)\u26035, d3 + 0.8).tex(1.0, \u260322).color(\u26038, \u26039, \u260310, 0.125f).endVertex();
                \u26032.pos(d + 0.2, d2 + (double)\u26034, d3 + 0.8).tex(1.0, \u260321).color(\u26038, \u26039, \u260310, 0.125f).endVertex();
                \u26032.pos(d + 0.2, d2 + (double)\u26034, d3 + 0.2).tex(0.0, \u260321).color(\u26038, \u26039, \u260310, 0.125f).endVertex();
                \u26032.pos(d + 0.2, d2 + (double)\u26035, d3 + 0.2).tex(0.0, \u260322).color(\u26038, \u26039, \u260310, 0.125f).endVertex();
                tessellator.draw();
                GlStateManager.enableLighting();
                GlStateManager.enableTexture2D();
                GlStateManager.depthMask(true);
                \u26034 = \u26035;
            }
            GlStateManager.enableFog();
        }
    }

    @Override
    public boolean forceTileEntityRender() {
        return true;
    }
}

