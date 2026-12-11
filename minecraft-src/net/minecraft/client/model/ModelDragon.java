/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.client.model;

import net.minecraft.client.model.ModelBase;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.boss.EntityDragon;

public class ModelDragon
extends ModelBase {
    private ModelRenderer head;
    private ModelRenderer spine;
    private ModelRenderer jaw;
    private ModelRenderer body;
    private ModelRenderer rearLeg;
    private ModelRenderer frontLeg;
    private ModelRenderer rearLegTip;
    private ModelRenderer frontLegTip;
    private ModelRenderer rearFoot;
    private ModelRenderer frontFoot;
    private ModelRenderer wing;
    private ModelRenderer wingTip;
    private float partialTicks;

    public ModelDragon(float f) {
        this.textureWidth = 256;
        this.textureHeight = 256;
        this.setTextureOffset("body.body", 0, 0);
        this.setTextureOffset("wing.skin", -56, 88);
        this.setTextureOffset("wingtip.skin", -56, 144);
        this.setTextureOffset("rearleg.main", 0, 0);
        this.setTextureOffset("rearfoot.main", 112, 0);
        this.setTextureOffset("rearlegtip.main", 196, 0);
        this.setTextureOffset("head.upperhead", 112, 30);
        this.setTextureOffset("wing.bone", 112, 88);
        this.setTextureOffset("head.upperlip", 176, 44);
        this.setTextureOffset("jaw.jaw", 176, 65);
        this.setTextureOffset("frontleg.main", 112, 104);
        this.setTextureOffset("wingtip.bone", 112, 136);
        this.setTextureOffset("frontfoot.main", 144, 104);
        this.setTextureOffset("neck.box", 192, 104);
        this.setTextureOffset("frontlegtip.main", 226, 138);
        this.setTextureOffset("body.scale", 220, 53);
        this.setTextureOffset("head.scale", 0, 0);
        this.setTextureOffset("neck.scale", 48, 0);
        this.setTextureOffset("head.nostril", 112, 0);
        \u2603 = -16.0f;
        this.head = new ModelRenderer(this, "head");
        this.head.addBox("upperlip", -6.0f, -1.0f, -8.0f + \u2603, 12, 5, 16);
        this.head.addBox("upperhead", -8.0f, -8.0f, 6.0f + \u2603, 16, 16, 16);
        this.head.mirror = true;
        this.head.addBox("scale", -5.0f, -12.0f, 12.0f + \u2603, 2, 4, 6);
        this.head.addBox("nostril", -5.0f, -3.0f, -6.0f + \u2603, 2, 2, 4);
        this.head.mirror = false;
        this.head.addBox("scale", 3.0f, -12.0f, 12.0f + \u2603, 2, 4, 6);
        this.head.addBox("nostril", 3.0f, -3.0f, -6.0f + \u2603, 2, 2, 4);
        this.jaw = new ModelRenderer(this, "jaw");
        this.jaw.setRotationPoint(0.0f, 4.0f, 8.0f + \u2603);
        this.jaw.addBox("jaw", -6.0f, 0.0f, -16.0f, 12, 4, 16);
        this.head.addChild(this.jaw);
        this.spine = new ModelRenderer(this, "neck");
        this.spine.addBox("box", -5.0f, -5.0f, -5.0f, 10, 10, 10);
        this.spine.addBox("scale", -1.0f, -9.0f, -3.0f, 2, 4, 6);
        this.body = new ModelRenderer(this, "body");
        this.body.setRotationPoint(0.0f, 4.0f, 8.0f);
        this.body.addBox("body", -12.0f, 0.0f, -16.0f, 24, 24, 64);
        this.body.addBox("scale", -1.0f, -6.0f, -10.0f, 2, 6, 12);
        this.body.addBox("scale", -1.0f, -6.0f, 10.0f, 2, 6, 12);
        this.body.addBox("scale", -1.0f, -6.0f, 30.0f, 2, 6, 12);
        this.wing = new ModelRenderer(this, "wing");
        this.wing.setRotationPoint(-12.0f, 5.0f, 2.0f);
        this.wing.addBox("bone", -56.0f, -4.0f, -4.0f, 56, 8, 8);
        this.wing.addBox("skin", -56.0f, 0.0f, 2.0f, 56, 0, 56);
        this.wingTip = new ModelRenderer(this, "wingtip");
        this.wingTip.setRotationPoint(-56.0f, 0.0f, 0.0f);
        this.wingTip.addBox("bone", -56.0f, -2.0f, -2.0f, 56, 4, 4);
        this.wingTip.addBox("skin", -56.0f, 0.0f, 2.0f, 56, 0, 56);
        this.wing.addChild(this.wingTip);
        this.frontLeg = new ModelRenderer(this, "frontleg");
        this.frontLeg.setRotationPoint(-12.0f, 20.0f, 2.0f);
        this.frontLeg.addBox("main", -4.0f, -4.0f, -4.0f, 8, 24, 8);
        this.frontLegTip = new ModelRenderer(this, "frontlegtip");
        this.frontLegTip.setRotationPoint(0.0f, 20.0f, -1.0f);
        this.frontLegTip.addBox("main", -3.0f, -1.0f, -3.0f, 6, 24, 6);
        this.frontLeg.addChild(this.frontLegTip);
        this.frontFoot = new ModelRenderer(this, "frontfoot");
        this.frontFoot.setRotationPoint(0.0f, 23.0f, 0.0f);
        this.frontFoot.addBox("main", -4.0f, 0.0f, -12.0f, 8, 4, 16);
        this.frontLegTip.addChild(this.frontFoot);
        this.rearLeg = new ModelRenderer(this, "rearleg");
        this.rearLeg.setRotationPoint(-16.0f, 16.0f, 42.0f);
        this.rearLeg.addBox("main", -8.0f, -4.0f, -8.0f, 16, 32, 16);
        this.rearLegTip = new ModelRenderer(this, "rearlegtip");
        this.rearLegTip.setRotationPoint(0.0f, 32.0f, -4.0f);
        this.rearLegTip.addBox("main", -6.0f, -2.0f, 0.0f, 12, 32, 12);
        this.rearLeg.addChild(this.rearLegTip);
        this.rearFoot = new ModelRenderer(this, "rearfoot");
        this.rearFoot.setRotationPoint(0.0f, 31.0f, 4.0f);
        this.rearFoot.addBox("main", -9.0f, 0.0f, -20.0f, 18, 6, 24);
        this.rearLegTip.addChild(this.rearFoot);
    }

    @Override
    public void setLivingAnimations(EntityLivingBase entityLivingBase, float f, float f2, float f3) {
        this.partialTicks = f3;
    }

    @Override
    public void render(Entity entity, float f, float f2, float f3, float f4, float f5, float f6) {
        float \u260312;
        GlStateManager.pushMatrix();
        EntityDragon entityDragon = (EntityDragon)entity;
        float \u26032 = entityDragon.prevAnimTime + (entityDragon.animTime - entityDragon.prevAnimTime) * this.partialTicks;
        this.jaw.rotateAngleX = (float)(Math.sin(\u26032 * (float)Math.PI * 2.0f) + 1.0) * 0.2f;
        float \u26033 = (float)(Math.sin(\u26032 * (float)Math.PI * 2.0f - 1.0f) + 1.0);
        \u26033 = (\u26033 * \u26033 * 1.0f + \u26033 * 2.0f) * 0.05f;
        GlStateManager.translate(0.0f, \u26033 - 2.0f, -3.0f);
        GlStateManager.rotate(\u26033 * 2.0f, 1.0f, 0.0f, 0.0f);
        float \u26034 = -30.0f;
        float \u26035 = 0.0f;
        float \u26036 = 1.5f;
        double[] \u26037 = entityDragon.getMovementOffsets(6, this.partialTicks);
        float \u26038 = this.updateRotations(entityDragon.getMovementOffsets(5, this.partialTicks)[0] - entityDragon.getMovementOffsets(10, this.partialTicks)[0]);
        float \u26039 = this.updateRotations(entityDragon.getMovementOffsets(5, this.partialTicks)[0] + (double)(\u26038 / 2.0f));
        \u26034 += 2.0f;
        float \u260310 = \u26032 * (float)Math.PI * 2.0f;
        \u26034 = 20.0f;
        float \u260311 = -12.0f;
        for (int i = 0; i < 5; ++i) {
            double[] dArray = entityDragon.getMovementOffsets(5 - i, this.partialTicks);
            \u260312 = (float)Math.cos((float)i * 0.45f + \u260310) * 0.15f;
            this.spine.rotateAngleY = this.updateRotations(dArray[0] - \u26037[0]) * (float)Math.PI / 180.0f * \u26036;
            this.spine.rotateAngleX = \u260312 + (float)(dArray[1] - \u26037[1]) * (float)Math.PI / 180.0f * \u26036 * 5.0f;
            this.spine.rotateAngleZ = -this.updateRotations(dArray[0] - (double)\u26039) * (float)Math.PI / 180.0f * \u26036;
            this.spine.rotationPointY = \u26034;
            this.spine.rotationPointZ = \u260311;
            this.spine.rotationPointX = \u26035;
            \u26034 = (float)((double)\u26034 + Math.sin(this.spine.rotateAngleX) * 10.0);
            \u260311 = (float)((double)\u260311 - Math.cos(this.spine.rotateAngleY) * Math.cos(this.spine.rotateAngleX) * 10.0);
            \u26035 = (float)((double)\u26035 - Math.sin(this.spine.rotateAngleY) * Math.cos(this.spine.rotateAngleX) * 10.0);
            this.spine.render(f6);
        }
        this.head.rotationPointY = \u26034;
        this.head.rotationPointZ = \u260311;
        this.head.rotationPointX = \u26035;
        dArray = entityDragon.getMovementOffsets(0, this.partialTicks);
        this.head.rotateAngleY = this.updateRotations(dArray[0] - \u26037[0]) * (float)Math.PI / 180.0f * 1.0f;
        this.head.rotateAngleZ = -this.updateRotations(dArray[0] - (double)\u26039) * (float)Math.PI / 180.0f * 1.0f;
        this.head.render(f6);
        GlStateManager.pushMatrix();
        GlStateManager.translate(0.0f, 1.0f, 0.0f);
        GlStateManager.rotate(-\u26038 * \u26036 * 1.0f, 0.0f, 0.0f, 1.0f);
        GlStateManager.translate(0.0f, -1.0f, 0.0f);
        this.body.rotateAngleZ = 0.0f;
        this.body.render(f6);
        for (int i = 0; i < 2; ++i) {
            GlStateManager.enableCull();
            \u260312 = \u26032 * (float)Math.PI * 2.0f;
            this.wing.rotateAngleX = 0.125f - (float)Math.cos(\u260312) * 0.2f;
            this.wing.rotateAngleY = 0.25f;
            this.wing.rotateAngleZ = (float)(Math.sin(\u260312) + 0.125) * 0.8f;
            this.wingTip.rotateAngleZ = -((float)(Math.sin(\u260312 + 2.0f) + 0.5)) * 0.75f;
            this.rearLeg.rotateAngleX = 1.0f + \u26033 * 0.1f;
            this.rearLegTip.rotateAngleX = 0.5f + \u26033 * 0.1f;
            this.rearFoot.rotateAngleX = 0.75f + \u26033 * 0.1f;
            this.frontLeg.rotateAngleX = 1.3f + \u26033 * 0.1f;
            this.frontLegTip.rotateAngleX = -0.5f - \u26033 * 0.1f;
            this.frontFoot.rotateAngleX = 0.75f + \u26033 * 0.1f;
            this.wing.render(f6);
            this.frontLeg.render(f6);
            this.rearLeg.render(f6);
            GlStateManager.scale(-1.0f, 1.0f, 1.0f);
            if (i != 0) continue;
            GlStateManager.cullFace(1028);
        }
        GlStateManager.popMatrix();
        GlStateManager.cullFace(1029);
        GlStateManager.disableCull();
        float \u260313 = -((float)Math.sin(\u26032 * (float)Math.PI * 2.0f)) * 0.0f;
        \u260310 = \u26032 * (float)Math.PI * 2.0f;
        \u26034 = 10.0f;
        \u260311 = 60.0f;
        \u26035 = 0.0f;
        \u26037 = entityDragon.getMovementOffsets(11, this.partialTicks);
        for (int i = 0; i < 12; ++i) {
            double[] dArray = entityDragon.getMovementOffsets(12 + i, this.partialTicks);
            \u260313 = (float)((double)\u260313 + Math.sin((float)i * 0.45f + \u260310) * (double)0.05f);
            this.spine.rotateAngleY = (this.updateRotations(dArray[0] - \u26037[0]) * \u26036 + 180.0f) * (float)Math.PI / 180.0f;
            this.spine.rotateAngleX = \u260313 + (float)(dArray[1] - \u26037[1]) * (float)Math.PI / 180.0f * \u26036 * 5.0f;
            this.spine.rotateAngleZ = this.updateRotations(dArray[0] - (double)\u26039) * (float)Math.PI / 180.0f * \u26036;
            this.spine.rotationPointY = \u26034;
            this.spine.rotationPointZ = \u260311;
            this.spine.rotationPointX = \u26035;
            \u26034 = (float)((double)\u26034 + Math.sin(this.spine.rotateAngleX) * 10.0);
            \u260311 = (float)((double)\u260311 - Math.cos(this.spine.rotateAngleY) * Math.cos(this.spine.rotateAngleX) * 10.0);
            \u26035 = (float)((double)\u26035 - Math.sin(this.spine.rotateAngleY) * Math.cos(this.spine.rotateAngleX) * 10.0);
            this.spine.render(f6);
        }
        GlStateManager.popMatrix();
    }

    private float updateRotations(double d) {
        while (d >= 180.0) {
            d -= 360.0;
        }
        while (d < -180.0) {
            d += 360.0;
        }
        return (float)d;
    }
}

