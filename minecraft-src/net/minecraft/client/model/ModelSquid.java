/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.client.model;

import net.minecraft.client.model.ModelBase;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.entity.Entity;

public class ModelSquid
extends ModelBase {
    ModelRenderer squidBody;
    ModelRenderer[] squidTentacles = new ModelRenderer[8];

    public ModelSquid() {
        int n = -16;
        this.squidBody = new ModelRenderer(this, 0, 0);
        this.squidBody.addBox(-6.0f, -8.0f, -6.0f, 12, 16, 12);
        this.squidBody.rotationPointY += (float)(24 + n);
        for (\u2603 = 0; \u2603 < this.squidTentacles.length; ++\u2603) {
            this.squidTentacles[\u2603] = new ModelRenderer(this, 48, 0);
            double d = (double)\u2603 * Math.PI * 2.0 / (double)this.squidTentacles.length;
            float \u26032 = (float)Math.cos(d) * 5.0f;
            float \u26033 = (float)Math.sin(d) * 5.0f;
            this.squidTentacles[\u2603].addBox(-1.0f, 0.0f, -1.0f, 2, 18, 2);
            this.squidTentacles[\u2603].rotationPointX = \u26032;
            this.squidTentacles[\u2603].rotationPointZ = \u26033;
            this.squidTentacles[\u2603].rotationPointY = 31 + n;
            d = (double)\u2603 * Math.PI * -2.0 / (double)this.squidTentacles.length + 1.5707963267948966;
            this.squidTentacles[\u2603].rotateAngleY = (float)d;
        }
    }

    @Override
    public void setRotationAngles(float f, float f2, float f3, float f4, float f5, float f6, Entity entity) {
        for (ModelRenderer modelRenderer : this.squidTentacles) {
            modelRenderer.rotateAngleX = f3;
        }
    }

    @Override
    public void render(Entity entity, float f, float f2, float f3, float f4, float f5, float f6) {
        this.setRotationAngles(f, f2, f3, f4, f5, f6, entity);
        this.squidBody.render(f6);
        for (int i = 0; i < this.squidTentacles.length; ++i) {
            this.squidTentacles[i].render(f6);
        }
    }
}

