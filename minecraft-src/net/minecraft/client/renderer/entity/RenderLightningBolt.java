/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.client.renderer.entity;

import java.util.Random;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.WorldRenderer;
import net.minecraft.client.renderer.entity.Render;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.entity.effect.EntityLightningBolt;
import net.minecraft.util.ResourceLocation;

public class RenderLightningBolt
extends Render<EntityLightningBolt> {
    public RenderLightningBolt(RenderManager renderManager) {
        super(renderManager);
    }

    @Override
    public void doRender(EntityLightningBolt entityLightningBolt, double d, double d2, double d3, float f, float f2) {
        Tessellator tessellator = Tessellator.getInstance();
        WorldRenderer \u26032 = tessellator.getWorldRenderer();
        GlStateManager.disableTexture2D();
        GlStateManager.disableLighting();
        GlStateManager.enableBlend();
        GlStateManager.blendFunc(770, 1);
        double[] \u26033 = new double[8];
        double[] \u26034 = new double[8];
        double \u26035 = 0.0;
        double \u26036 = 0.0;
        Random \u26037 = new Random(entityLightningBolt.boltVertex);
        for (int i = 7; i >= 0; --i) {
            \u26033[i] = \u26035;
            \u26034[i] = \u26036;
            \u26035 += (double)(\u26037.nextInt(11) - 5);
            \u26036 += (double)(\u26037.nextInt(11) - 5);
        }
        for (int i = 0; i < 4; ++i) {
            Random random = new Random(entityLightningBolt.boltVertex);
            for (int j = 0; j < 3; ++j) {
                \u2603 = 7;
                \u2603 = 0;
                if (j > 0) {
                    \u2603 = 7 - j;
                }
                if (j > 0) {
                    \u2603 = \u2603 - 2;
                }
                double d4 = \u26033[\u2603] - \u26035;
                \u2603 = \u26034[\u2603] - \u26036;
                for (int k = \u2603; k >= \u2603; --k) {
                    double d5 = d4;
                    \u2603 = \u2603;
                    if (j == 0) {
                        d4 += (double)(random.nextInt(11) - 5);
                        \u2603 += (double)(random.nextInt(11) - 5);
                    } else {
                        d4 += (double)(random.nextInt(31) - 15);
                        \u2603 += (double)(random.nextInt(31) - 15);
                    }
                    \u26032.begin(5, DefaultVertexFormats.POSITION_COLOR);
                    float \u26038 = 0.5f;
                    float \u26039 = 0.45f;
                    float \u260310 = 0.45f;
                    float \u260311 = 0.5f;
                    \u2603 = 0.1 + (double)i * 0.2;
                    if (j == 0) {
                        \u2603 *= (double)k * 0.1 + 1.0;
                    }
                    \u2603 = 0.1 + (double)i * 0.2;
                    if (j == 0) {
                        \u2603 *= (double)(k - 1) * 0.1 + 1.0;
                    }
                    for (int i2 = 0; i2 < 5; ++i2) {
                        double d6 = d + 0.5 - \u2603;
                        \u2603 = d3 + 0.5 - \u2603;
                        if (i2 == 1 || i2 == 2) {
                            d6 += \u2603 * 2.0;
                        }
                        if (i2 == 2 || i2 == 3) {
                            \u2603 += \u2603 * 2.0;
                        }
                        \u2603 = d + 0.5 - \u2603;
                        \u2603 = d3 + 0.5 - \u2603;
                        if (i2 == 1 || i2 == 2) {
                            \u2603 += \u2603 * 2.0;
                        }
                        if (i2 == 2 || i2 == 3) {
                            \u2603 += \u2603 * 2.0;
                        }
                        \u26032.pos(\u2603 + d4, d2 + (double)(k * 16), \u2603 + \u2603).color(0.45f, 0.45f, 0.5f, 0.3f).endVertex();
                        \u26032.pos(d6 + d5, d2 + (double)((k + 1) * 16), \u2603 + \u2603).color(0.45f, 0.45f, 0.5f, 0.3f).endVertex();
                    }
                    tessellator.draw();
                }
            }
        }
        GlStateManager.disableBlend();
        GlStateManager.enableLighting();
        GlStateManager.enableTexture2D();
    }

    @Override
    protected ResourceLocation getEntityTexture(EntityLightningBolt entityLightningBolt) {
        return null;
    }
}

