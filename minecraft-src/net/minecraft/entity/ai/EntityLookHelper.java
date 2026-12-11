/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.entity.ai;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.MathHelper;

public class EntityLookHelper {
    private EntityLiving entity;
    private float deltaLookYaw;
    private float deltaLookPitch;
    private boolean isLooking;
    private double posX;
    private double posY;
    private double posZ;

    public EntityLookHelper(EntityLiving entityLiving) {
        this.entity = entityLiving;
    }

    public void setLookPositionWithEntity(Entity entity, float f, float f2) {
        this.posX = entity.posX;
        this.posY = entity instanceof EntityLivingBase ? entity.posY + (double)entity.getEyeHeight() : (entity.getEntityBoundingBox().minY + entity.getEntityBoundingBox().maxY) / 2.0;
        this.posZ = entity.posZ;
        this.deltaLookYaw = f;
        this.deltaLookPitch = f2;
        this.isLooking = true;
    }

    public void setLookPosition(double d, double d2, double d3, float f, float f2) {
        this.posX = d;
        this.posY = d2;
        this.posZ = d3;
        this.deltaLookYaw = f;
        this.deltaLookPitch = f2;
        this.isLooking = true;
    }

    public void onUpdateLook() {
        this.entity.rotationPitch = 0.0f;
        if (this.isLooking) {
            this.isLooking = false;
            double d = this.posX - this.entity.posX;
            \u2603 = this.posY - (this.entity.posY + (double)this.entity.getEyeHeight());
            \u2603 = this.posZ - this.entity.posZ;
            \u2603 = MathHelper.sqrt_double(d * d + \u2603 * \u2603);
            float \u26032 = (float)(MathHelper.atan2(\u2603, d) * 180.0 / 3.1415927410125732) - 90.0f;
            float \u26033 = (float)(-(MathHelper.atan2(\u2603, \u2603) * 180.0 / 3.1415927410125732));
            this.entity.rotationPitch = this.updateRotation(this.entity.rotationPitch, \u26033, this.deltaLookPitch);
            this.entity.rotationYawHead = this.updateRotation(this.entity.rotationYawHead, \u26032, this.deltaLookYaw);
        } else {
            this.entity.rotationYawHead = this.updateRotation(this.entity.rotationYawHead, this.entity.renderYawOffset, 10.0f);
        }
        float f = MathHelper.wrapAngleTo180_float(this.entity.rotationYawHead - this.entity.renderYawOffset);
        if (!this.entity.getNavigator().noPath()) {
            if (f < -75.0f) {
                this.entity.rotationYawHead = this.entity.renderYawOffset - 75.0f;
            }
            if (f > 75.0f) {
                this.entity.rotationYawHead = this.entity.renderYawOffset + 75.0f;
            }
        }
    }

    private float updateRotation(float f, float f2, float f3) {
        \u2603 = MathHelper.wrapAngleTo180_float(f2 - f);
        if (\u2603 > f3) {
            \u2603 = f3;
        }
        if (\u2603 < -f3) {
            \u2603 = -f3;
        }
        return f + \u2603;
    }

    public boolean getIsLooking() {
        return this.isLooking;
    }

    public double getLookPosX() {
        return this.posX;
    }

    public double getLookPosY() {
        return this.posY;
    }

    public double getLookPosZ() {
        return this.posZ;
    }
}

