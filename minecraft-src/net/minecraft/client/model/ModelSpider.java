/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.client.model;

import net.minecraft.client.model.ModelBase;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.entity.Entity;
import net.minecraft.util.MathHelper;

public class ModelSpider
extends ModelBase {
    public ModelRenderer spiderHead;
    public ModelRenderer spiderNeck;
    public ModelRenderer spiderBody;
    public ModelRenderer spiderLeg1;
    public ModelRenderer spiderLeg2;
    public ModelRenderer spiderLeg3;
    public ModelRenderer spiderLeg4;
    public ModelRenderer spiderLeg5;
    public ModelRenderer spiderLeg6;
    public ModelRenderer spiderLeg7;
    public ModelRenderer spiderLeg8;

    public ModelSpider() {
        float f = 0.0f;
        int \u26032 = 15;
        this.spiderHead = new ModelRenderer(this, 32, 4);
        this.spiderHead.addBox(-4.0f, -4.0f, -8.0f, 8, 8, 8, f);
        this.spiderHead.setRotationPoint(0.0f, \u26032, -3.0f);
        this.spiderNeck = new ModelRenderer(this, 0, 0);
        this.spiderNeck.addBox(-3.0f, -3.0f, -3.0f, 6, 6, 6, f);
        this.spiderNeck.setRotationPoint(0.0f, \u26032, 0.0f);
        this.spiderBody = new ModelRenderer(this, 0, 12);
        this.spiderBody.addBox(-5.0f, -4.0f, -6.0f, 10, 8, 12, f);
        this.spiderBody.setRotationPoint(0.0f, \u26032, 9.0f);
        this.spiderLeg1 = new ModelRenderer(this, 18, 0);
        this.spiderLeg1.addBox(-15.0f, -1.0f, -1.0f, 16, 2, 2, f);
        this.spiderLeg1.setRotationPoint(-4.0f, \u26032, 2.0f);
        this.spiderLeg2 = new ModelRenderer(this, 18, 0);
        this.spiderLeg2.addBox(-1.0f, -1.0f, -1.0f, 16, 2, 2, f);
        this.spiderLeg2.setRotationPoint(4.0f, \u26032, 2.0f);
        this.spiderLeg3 = new ModelRenderer(this, 18, 0);
        this.spiderLeg3.addBox(-15.0f, -1.0f, -1.0f, 16, 2, 2, f);
        this.spiderLeg3.setRotationPoint(-4.0f, \u26032, 1.0f);
        this.spiderLeg4 = new ModelRenderer(this, 18, 0);
        this.spiderLeg4.addBox(-1.0f, -1.0f, -1.0f, 16, 2, 2, f);
        this.spiderLeg4.setRotationPoint(4.0f, \u26032, 1.0f);
        this.spiderLeg5 = new ModelRenderer(this, 18, 0);
        this.spiderLeg5.addBox(-15.0f, -1.0f, -1.0f, 16, 2, 2, f);
        this.spiderLeg5.setRotationPoint(-4.0f, \u26032, 0.0f);
        this.spiderLeg6 = new ModelRenderer(this, 18, 0);
        this.spiderLeg6.addBox(-1.0f, -1.0f, -1.0f, 16, 2, 2, f);
        this.spiderLeg6.setRotationPoint(4.0f, \u26032, 0.0f);
        this.spiderLeg7 = new ModelRenderer(this, 18, 0);
        this.spiderLeg7.addBox(-15.0f, -1.0f, -1.0f, 16, 2, 2, f);
        this.spiderLeg7.setRotationPoint(-4.0f, \u26032, -1.0f);
        this.spiderLeg8 = new ModelRenderer(this, 18, 0);
        this.spiderLeg8.addBox(-1.0f, -1.0f, -1.0f, 16, 2, 2, f);
        this.spiderLeg8.setRotationPoint(4.0f, \u26032, -1.0f);
    }

    @Override
    public void render(Entity entity, float f, float f2, float f3, float f4, float f5, float f6) {
        this.setRotationAngles(f, f2, f3, f4, f5, f6, entity);
        this.spiderHead.render(f6);
        this.spiderNeck.render(f6);
        this.spiderBody.render(f6);
        this.spiderLeg1.render(f6);
        this.spiderLeg2.render(f6);
        this.spiderLeg3.render(f6);
        this.spiderLeg4.render(f6);
        this.spiderLeg5.render(f6);
        this.spiderLeg6.render(f6);
        this.spiderLeg7.render(f6);
        this.spiderLeg8.render(f6);
    }

    @Override
    public void setRotationAngles(float f, float f2, float f3, float f4, float f5, float f6, Entity entity) {
        this.spiderHead.rotateAngleY = f4 / 57.295776f;
        this.spiderHead.rotateAngleX = f5 / 57.295776f;
        float f7 = 0.7853982f;
        this.spiderLeg1.rotateAngleZ = -f7;
        this.spiderLeg2.rotateAngleZ = f7;
        this.spiderLeg3.rotateAngleZ = -f7 * 0.74f;
        this.spiderLeg4.rotateAngleZ = f7 * 0.74f;
        this.spiderLeg5.rotateAngleZ = -f7 * 0.74f;
        this.spiderLeg6.rotateAngleZ = f7 * 0.74f;
        this.spiderLeg7.rotateAngleZ = -f7;
        this.spiderLeg8.rotateAngleZ = f7;
        \u2603 = -0.0f;
        \u2603 = 0.3926991f;
        this.spiderLeg1.rotateAngleY = \u2603 * 2.0f + \u2603;
        this.spiderLeg2.rotateAngleY = -\u2603 * 2.0f - \u2603;
        this.spiderLeg3.rotateAngleY = \u2603 * 1.0f + \u2603;
        this.spiderLeg4.rotateAngleY = -\u2603 * 1.0f - \u2603;
        this.spiderLeg5.rotateAngleY = -\u2603 * 1.0f + \u2603;
        this.spiderLeg6.rotateAngleY = \u2603 * 1.0f - \u2603;
        this.spiderLeg7.rotateAngleY = -\u2603 * 2.0f + \u2603;
        this.spiderLeg8.rotateAngleY = \u2603 * 2.0f - \u2603;
        \u2603 = -(MathHelper.cos(f * 0.6662f * 2.0f + 0.0f) * 0.4f) * f2;
        \u2603 = -(MathHelper.cos(f * 0.6662f * 2.0f + (float)Math.PI) * 0.4f) * f2;
        \u2603 = -(MathHelper.cos(f * 0.6662f * 2.0f + 1.5707964f) * 0.4f) * f2;
        \u2603 = -(MathHelper.cos(f * 0.6662f * 2.0f + 4.712389f) * 0.4f) * f2;
        \u2603 = Math.abs(MathHelper.sin(f * 0.6662f + 0.0f) * 0.4f) * f2;
        \u2603 = Math.abs(MathHelper.sin(f * 0.6662f + (float)Math.PI) * 0.4f) * f2;
        \u2603 = Math.abs(MathHelper.sin(f * 0.6662f + 1.5707964f) * 0.4f) * f2;
        \u2603 = Math.abs(MathHelper.sin(f * 0.6662f + 4.712389f) * 0.4f) * f2;
        this.spiderLeg1.rotateAngleY += \u2603;
        this.spiderLeg2.rotateAngleY += -\u2603;
        this.spiderLeg3.rotateAngleY += \u2603;
        this.spiderLeg4.rotateAngleY += -\u2603;
        this.spiderLeg5.rotateAngleY += \u2603;
        this.spiderLeg6.rotateAngleY += -\u2603;
        this.spiderLeg7.rotateAngleY += \u2603;
        this.spiderLeg8.rotateAngleY += -\u2603;
        this.spiderLeg1.rotateAngleZ += \u2603;
        this.spiderLeg2.rotateAngleZ += -\u2603;
        this.spiderLeg3.rotateAngleZ += \u2603;
        this.spiderLeg4.rotateAngleZ += -\u2603;
        this.spiderLeg5.rotateAngleZ += \u2603;
        this.spiderLeg6.rotateAngleZ += -\u2603;
        this.spiderLeg7.rotateAngleZ += \u2603;
        this.spiderLeg8.rotateAngleZ += -\u2603;
    }
}

