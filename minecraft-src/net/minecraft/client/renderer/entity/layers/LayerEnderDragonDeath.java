/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.client.renderer.entity.layers;

import java.util.Random;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.WorldRenderer;
import net.minecraft.client.renderer.entity.layers.LayerRenderer;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.entity.boss.EntityDragon;

public class LayerEnderDragonDeath
implements LayerRenderer<EntityDragon> {
    @Override
    public void doRenderLayer(EntityDragon entityDragon, float f, float f2, float f3, float f4, float f5, float f6, float f7) {
        if (entityDragon.deathTicks <= 0) {
            return;
        }
        Tessellator tessellator = Tessellator.getInstance();
        WorldRenderer \u26032 = tessellator.getWorldRenderer();
        RenderHelper.disableStandardItemLighting();
        float \u26033 = ((float)entityDragon.deathTicks + f3) / 200.0f;
        float \u26034 = 0.0f;
        if (\u26033 > 0.8f) {
            \u26034 = (\u26033 - 0.8f) / 0.2f;
        }
        Random \u26035 = new Random(432L);
        GlStateManager.disableTexture2D();
        GlStateManager.shadeModel(7425);
        GlStateManager.enableBlend();
        GlStateManager.blendFunc(770, 1);
        GlStateManager.disableAlpha();
        GlStateManager.enableCull();
        GlStateManager.depthMask(false);
        GlStateManager.pushMatrix();
        GlStateManager.translate(0.0f, -1.0f, -2.0f);
        int \u26036 = 0;
        while ((float)\u26036 < (\u26033 + \u26033 * \u26033) / 2.0f * 60.0f) {
            GlStateManager.rotate(\u26035.nextFloat() * 360.0f, 1.0f, 0.0f, 0.0f);
            GlStateManager.rotate(\u26035.nextFloat() * 360.0f, 0.0f, 1.0f, 0.0f);
            GlStateManager.rotate(\u26035.nextFloat() * 360.0f, 0.0f, 0.0f, 1.0f);
            GlStateManager.rotate(\u26035.nextFloat() * 360.0f, 1.0f, 0.0f, 0.0f);
            GlStateManager.rotate(\u26035.nextFloat() * 360.0f, 0.0f, 1.0f, 0.0f);
            GlStateManager.rotate(\u26035.nextFloat() * 360.0f + \u26033 * 90.0f, 0.0f, 0.0f, 1.0f);
            float f8 = \u26035.nextFloat() * 20.0f + 5.0f + \u26034 * 10.0f;
            \u2603 = \u26035.nextFloat() * 2.0f + 1.0f + \u26034 * 2.0f;
            \u26032.begin(6, DefaultVertexFormats.POSITION_COLOR);
            \u26032.pos(0.0, 0.0, 0.0).color(255, 255, 255, (int)(255.0f * (1.0f - \u26034))).endVertex();
            \u26032.pos(-0.866 * (double)\u2603, f8, -0.5f * \u2603).color(255, 0, 255, 0).endVertex();
            \u26032.pos(0.866 * (double)\u2603, f8, -0.5f * \u2603).color(255, 0, 255, 0).endVertex();
            \u26032.pos(0.0, f8, 1.0f * \u2603).color(255, 0, 255, 0).endVertex();
            \u26032.pos(-0.866 * (double)\u2603, f8, -0.5f * \u2603).color(255, 0, 255, 0).endVertex();
            tessellator.draw();
            ++\u26036;
        }
        GlStateManager.popMatrix();
        GlStateManager.depthMask(true);
        GlStateManager.disableCull();
        GlStateManager.disableBlend();
        GlStateManager.shadeModel(7424);
        GlStateManager.color(1.0f, 1.0f, 1.0f, 1.0f);
        GlStateManager.enableTexture2D();
        GlStateManager.enableAlpha();
        RenderHelper.enableStandardItemLighting();
    }

    @Override
    public boolean shouldCombineTextures() {
        return false;
    }
}

