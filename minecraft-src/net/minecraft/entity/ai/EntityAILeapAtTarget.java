/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.entity.ai;

import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.ai.EntityAIBase;
import net.minecraft.util.MathHelper;

public class EntityAILeapAtTarget
extends EntityAIBase {
    EntityLiving leaper;
    EntityLivingBase leapTarget;
    float leapMotionY;

    public EntityAILeapAtTarget(EntityLiving entityLiving, float f) {
        this.leaper = entityLiving;
        this.leapMotionY = f;
        this.setMutexBits(5);
    }

    @Override
    public boolean shouldExecute() {
        this.leapTarget = this.leaper.getAttackTarget();
        if (this.leapTarget == null) {
            return false;
        }
        double d = this.leaper.getDistanceSqToEntity(this.leapTarget);
        if (d < 4.0 || d > 16.0) {
            return false;
        }
        if (!this.leaper.onGround) {
            return false;
        }
        return this.leaper.getRNG().nextInt(5) == 0;
    }

    @Override
    public boolean continueExecuting() {
        return !this.leaper.onGround;
    }

    @Override
    public void startExecuting() {
        double d = this.leapTarget.posX - this.leaper.posX;
        \u2603 = this.leapTarget.posZ - this.leaper.posZ;
        float \u26032 = MathHelper.sqrt_double(d * d + \u2603 * \u2603);
        this.leaper.motionX += d / (double)\u26032 * 0.5 * (double)0.8f + this.leaper.motionX * (double)0.2f;
        this.leaper.motionZ += \u2603 / (double)\u26032 * 0.5 * (double)0.8f + this.leaper.motionZ * (double)0.2f;
        this.leaper.motionY = this.leapMotionY;
    }
}

