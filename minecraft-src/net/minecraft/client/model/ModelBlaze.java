/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.client.model;

import net.minecraft.client.model.ModelBase;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.entity.Entity;
import net.minecraft.util.MathHelper;

public class ModelBlaze
extends ModelBase {
    private ModelRenderer[] blazeSticks = new ModelRenderer[12];
    private ModelRenderer blazeHead;

    public ModelBlaze() {
        for (int i = 0; i < this.blazeSticks.length; ++i) {
            this.blazeSticks[i] = new ModelRenderer(this, 0, 16);
            this.blazeSticks[i].addBox(0.0f, 0.0f, 0.0f, 2, 8, 2);
        }
        this.blazeHead = new ModelRenderer(this, 0, 0);
        this.blazeHead.addBox(-4.0f, -4.0f, -4.0f, 8, 8, 8);
    }

    @Override
    public void render(Entity entity, float f, float f2, float f3, float f4, float f5, float f6) {
        this.setRotationAngles(f, f2, f3, f4, f5, f6, entity);
        this.blazeHead.render(f6);
        for (int i = 0; i < this.blazeSticks.length; ++i) {
            this.blazeSticks[i].render(f6);
        }
    }

    @Override
    public void setRotationAngles(float f, float f2, float f32, float f42, float f5, float f6, Entity entity) {
        float f42;
        float f32;
        int n;
        float f7 = f32 * (float)Math.PI * -0.1f;
        for (n = 0; n < 4; ++n) {
            this.blazeSticks[n].rotationPointY = -2.0f + MathHelper.cos(((float)(n * 2) + f32) * 0.25f);
            this.blazeSticks[n].rotationPointX = MathHelper.cos(f7) * 9.0f;
            this.blazeSticks[n].rotationPointZ = MathHelper.sin(f7) * 9.0f;
            f7 += 1.5707964f;
        }
        f7 = 0.7853982f + f32 * (float)Math.PI * 0.03f;
        for (n = 4; n < 8; ++n) {
            this.blazeSticks[n].rotationPointY = 2.0f + MathHelper.cos(((float)(n * 2) + f32) * 0.25f);
            this.blazeSticks[n].rotationPointX = MathHelper.cos(f7) * 7.0f;
            this.blazeSticks[n].rotationPointZ = MathHelper.sin(f7) * 7.0f;
            f7 += 1.5707964f;
        }
        f7 = 0.47123894f + f32 * (float)Math.PI * -0.05f;
        for (n = 8; n < 12; ++n) {
            this.blazeSticks[n].rotationPointY = 11.0f + MathHelper.cos(((float)n * 1.5f + f32) * 0.5f);
            this.blazeSticks[n].rotationPointX = MathHelper.cos(f7) * 5.0f;
            this.blazeSticks[n].rotationPointZ = MathHelper.sin(f7) * 5.0f;
            f7 += 1.5707964f;
        }
        this.blazeHead.rotateAngleY = f42 / 57.295776f;
        this.blazeHead.rotateAngleX = f5 / 57.295776f;
    }
}

