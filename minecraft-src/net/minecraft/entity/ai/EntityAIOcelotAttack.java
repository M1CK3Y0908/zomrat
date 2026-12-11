/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.entity.ai;

import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.ai.EntityAIBase;
import net.minecraft.world.World;

public class EntityAIOcelotAttack
extends EntityAIBase {
    World theWorld;
    EntityLiving theEntity;
    EntityLivingBase theVictim;
    int attackCountdown;

    public EntityAIOcelotAttack(EntityLiving entityLiving) {
        this.theEntity = entityLiving;
        this.theWorld = entityLiving.worldObj;
        this.setMutexBits(3);
    }

    @Override
    public boolean shouldExecute() {
        EntityLivingBase entityLivingBase = this.theEntity.getAttackTarget();
        if (entityLivingBase == null) {
            return false;
        }
        this.theVictim = entityLivingBase;
        return true;
    }

    @Override
    public boolean continueExecuting() {
        if (!this.theVictim.isEntityAlive()) {
            return false;
        }
        if (this.theEntity.getDistanceSqToEntity(this.theVictim) > 225.0) {
            return false;
        }
        return !this.theEntity.getNavigator().noPath() || this.shouldExecute();
    }

    @Override
    public void resetTask() {
        this.theVictim = null;
        this.theEntity.getNavigator().clearPathEntity();
    }

    @Override
    public void updateTask() {
        this.theEntity.getLookHelper().setLookPositionWithEntity(this.theVictim, 30.0f, 30.0f);
        double d = this.theEntity.width * 2.0f * (this.theEntity.width * 2.0f);
        \u2603 = this.theEntity.getDistanceSq(this.theVictim.posX, this.theVictim.getEntityBoundingBox().minY, this.theVictim.posZ);
        \u2603 = 0.8;
        if (\u2603 > d && \u2603 < 16.0) {
            \u2603 = 1.33;
        } else if (\u2603 < 225.0) {
            \u2603 = 0.6;
        }
        this.theEntity.getNavigator().tryMoveToEntityLiving(this.theVictim, \u2603);
        this.attackCountdown = Math.max(this.attackCountdown - 1, 0);
        if (\u2603 > d) {
            return;
        }
        if (this.attackCountdown > 0) {
            return;
        }
        this.attackCountdown = 20;
        this.theEntity.attackEntityAsMob(this.theVictim);
    }
}

