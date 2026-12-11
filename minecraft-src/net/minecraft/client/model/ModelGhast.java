/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.client.model;

import java.util.Random;
import net.minecraft.client.model.ModelBase;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.entity.Entity;
import net.minecraft.util.MathHelper;

public class ModelGhast
extends ModelBase {
    ModelRenderer body;
    ModelRenderer[] tentacles = new ModelRenderer[9];

    public ModelGhast() {
        int n = -16;
        this.body = new ModelRenderer(this, 0, 0);
        this.body.addBox(-8.0f, -8.0f, -8.0f, 16, 16, 16);
        this.body.rotationPointY += (float)(24 + n);
        Random \u26032 = new Random(1660L);
        for (\u2603 = 0; \u2603 < this.tentacles.length; ++\u2603) {
            this.tentacles[\u2603] = new ModelRenderer(this, 0, 0);
            float f = (((float)(\u2603 % 3) - (float)(\u2603 / 3 % 2) * 0.5f + 0.25f) / 2.0f * 2.0f - 1.0f) * 5.0f;
            \u2603 = ((float)(\u2603 / 3) / 2.0f * 2.0f - 1.0f) * 5.0f;
            int \u26033 = \u26032.nextInt(7) + 8;
            this.tentacles[\u2603].addBox(-1.0f, 0.0f, -1.0f, 2, \u26033, 2);
            this.tentacles[\u2603].rotationPointX = f;
            this.tentacles[\u2603].rotationPointZ = \u2603;
            this.tentacles[\u2603].rotationPointY = 31 + n;
        }
    }

    @Override
    public void setRotationAngles(float f, float f2, float f3, float f4, float f5, float f6, Entity entity) {
        for (int i = 0; i < this.tentacles.length; ++i) {
            this.tentacles[i].rotateAngleX = 0.2f * MathHelper.sin(f3 * 0.3f + (float)i) + 0.4f;
        }
    }

    @Override
    public void render(Entity entity, float f, float f2, float f3, float f4, float f5, float f6) {
        this.setRotationAngles(f, f2, f3, f4, f5, f6, entity);
        GlStateManager.pushMatrix();
        GlStateManager.translate(0.0f, 0.6f, 0.0f);
        this.body.render(f6);
        for (ModelRenderer modelRenderer : this.tentacles) {
            modelRenderer.render(f6);
        }
        GlStateManager.popMatrix();
    }
}

