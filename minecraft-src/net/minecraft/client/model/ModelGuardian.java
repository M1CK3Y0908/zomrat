/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.client.model;

import net.minecraft.client.Minecraft;
import net.minecraft.client.model.ModelBase;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.entity.Entity;
import net.minecraft.entity.monster.EntityGuardian;
import net.minecraft.util.MathHelper;
import net.minecraft.util.Vec3;

public class ModelGuardian
extends ModelBase {
    private ModelRenderer guardianBody;
    private ModelRenderer guardianEye;
    private ModelRenderer[] guardianSpines;
    private ModelRenderer[] guardianTail;

    public ModelGuardian() {
        this.textureWidth = 64;
        this.textureHeight = 64;
        this.guardianSpines = new ModelRenderer[12];
        this.guardianBody = new ModelRenderer(this);
        this.guardianBody.setTextureOffset(0, 0).addBox(-6.0f, 10.0f, -8.0f, 12, 12, 16);
        this.guardianBody.setTextureOffset(0, 28).addBox(-8.0f, 10.0f, -6.0f, 2, 12, 12);
        this.guardianBody.setTextureOffset(0, 28).addBox(6.0f, 10.0f, -6.0f, 2, 12, 12, true);
        this.guardianBody.setTextureOffset(16, 40).addBox(-6.0f, 8.0f, -6.0f, 12, 2, 12);
        this.guardianBody.setTextureOffset(16, 40).addBox(-6.0f, 22.0f, -6.0f, 12, 2, 12);
        for (int i = 0; i < this.guardianSpines.length; ++i) {
            this.guardianSpines[i] = new ModelRenderer(this, 0, 0);
            this.guardianSpines[i].addBox(-1.0f, -4.5f, -1.0f, 2, 9, 2);
            this.guardianBody.addChild(this.guardianSpines[i]);
        }
        this.guardianEye = new ModelRenderer(this, 8, 0);
        this.guardianEye.addBox(-1.0f, 15.0f, 0.0f, 2, 2, 1);
        this.guardianBody.addChild(this.guardianEye);
        this.guardianTail = new ModelRenderer[3];
        this.guardianTail[0] = new ModelRenderer(this, 40, 0);
        this.guardianTail[0].addBox(-2.0f, 14.0f, 7.0f, 4, 4, 8);
        this.guardianTail[1] = new ModelRenderer(this, 0, 54);
        this.guardianTail[1].addBox(0.0f, 14.0f, 0.0f, 3, 3, 7);
        this.guardianTail[2] = new ModelRenderer(this);
        this.guardianTail[2].setTextureOffset(41, 32).addBox(0.0f, 14.0f, 0.0f, 2, 2, 6);
        this.guardianTail[2].setTextureOffset(25, 19).addBox(1.0f, 10.5f, 3.0f, 1, 9, 9);
        this.guardianBody.addChild(this.guardianTail[0]);
        this.guardianTail[0].addChild(this.guardianTail[1]);
        this.guardianTail[1].addChild(this.guardianTail[2]);
    }

    public int func_178706_a() {
        return 54;
    }

    @Override
    public void render(Entity entity, float f, float f2, float f3, float f4, float f5, float f6) {
        this.setRotationAngles(f, f2, f3, f4, f5, f6, entity);
        this.guardianBody.render(f6);
    }

    @Override
    public void setRotationAngles(float f, float f2, float f3, float f4, float f5, float f6, Entity entity) {
        EntityGuardian entityGuardian = (EntityGuardian)entity;
        float \u26032 = f3 - (float)entityGuardian.ticksExisted;
        this.guardianBody.rotateAngleY = f4 / 57.295776f;
        this.guardianBody.rotateAngleX = f5 / 57.295776f;
        float[] \u26033 = new float[]{1.75f, 0.25f, 0.0f, 0.0f, 0.5f, 0.5f, 0.5f, 0.5f, 1.25f, 0.75f, 0.0f, 0.0f};
        float[] \u26034 = new float[]{0.0f, 0.0f, 0.0f, 0.0f, 0.25f, 1.75f, 1.25f, 0.75f, 0.0f, 0.0f, 0.0f, 0.0f};
        float[] \u26035 = new float[]{0.0f, 0.0f, 0.25f, 1.75f, 0.0f, 0.0f, 0.0f, 0.0f, 0.0f, 0.0f, 0.75f, 1.25f};
        float[] \u26036 = new float[]{0.0f, 0.0f, 8.0f, -8.0f, -8.0f, 8.0f, 8.0f, -8.0f, 0.0f, 0.0f, 8.0f, -8.0f};
        float[] \u26037 = new float[]{-8.0f, -8.0f, -8.0f, -8.0f, 0.0f, 0.0f, 0.0f, 0.0f, 8.0f, 8.0f, 8.0f, 8.0f};
        float[] \u26038 = new float[]{8.0f, -8.0f, 0.0f, 0.0f, -8.0f, -8.0f, 8.0f, 8.0f, 8.0f, -8.0f, 0.0f, 0.0f};
        float \u26039 = (1.0f - entityGuardian.func_175469_o(\u26032)) * 0.55f;
        for (int i = 0; i < 12; ++i) {
            this.guardianSpines[i].rotateAngleX = (float)Math.PI * \u26033[i];
            this.guardianSpines[i].rotateAngleY = (float)Math.PI * \u26034[i];
            this.guardianSpines[i].rotateAngleZ = (float)Math.PI * \u26035[i];
            this.guardianSpines[i].rotationPointX = \u26036[i] * (1.0f + MathHelper.cos(f3 * 1.5f + (float)i) * 0.01f - \u26039);
            this.guardianSpines[i].rotationPointY = 16.0f + \u26037[i] * (1.0f + MathHelper.cos(f3 * 1.5f + (float)i) * 0.01f - \u26039);
            this.guardianSpines[i].rotationPointZ = \u26038[i] * (1.0f + MathHelper.cos(f3 * 1.5f + (float)i) * 0.01f - \u26039);
        }
        this.guardianEye.rotationPointZ = -8.25f;
        Entity entity2 = Minecraft.getMinecraft().getRenderViewEntity();
        if (entityGuardian.hasTargetedEntity()) {
            entity2 = entityGuardian.getTargetedEntity();
        }
        if (entity2 != null) {
            Vec3 vec3 = entity2.getPositionEyes(0.0f);
            \u2603 = entity.getPositionEyes(0.0f);
            double \u260310 = vec3.yCoord - \u2603.yCoord;
            this.guardianEye.rotationPointY = \u260310 > 0.0 ? 0.0f : 1.0f;
            \u2603 = entity.getLook(0.0f);
            \u2603 = new Vec3(\u2603.xCoord, 0.0, \u2603.zCoord);
            \u2603 = new Vec3(\u2603.xCoord - vec3.xCoord, 0.0, \u2603.zCoord - vec3.zCoord).normalize().rotateYaw(1.5707964f);
            double \u260311 = \u2603.dotProduct(\u2603);
            this.guardianEye.rotationPointX = MathHelper.sqrt_float((float)Math.abs(\u260311)) * 2.0f * (float)Math.signum(\u260311);
        }
        this.guardianEye.showModel = true;
        float f7 = entityGuardian.func_175471_a(\u26032);
        this.guardianTail[0].rotateAngleY = MathHelper.sin(f7) * (float)Math.PI * 0.05f;
        this.guardianTail[1].rotateAngleY = MathHelper.sin(f7) * (float)Math.PI * 0.1f;
        this.guardianTail[1].rotationPointX = -1.5f;
        this.guardianTail[1].rotationPointY = 0.5f;
        this.guardianTail[1].rotationPointZ = 14.0f;
        this.guardianTail[2].rotateAngleY = MathHelper.sin(f7) * (float)Math.PI * 0.15f;
        this.guardianTail[2].rotationPointX = 0.5f;
        this.guardianTail[2].rotationPointY = 0.5f;
        this.guardianTail[2].rotationPointZ = 6.0f;
    }
}

