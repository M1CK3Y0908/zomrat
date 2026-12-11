/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.entity.ai;

import java.util.List;
import net.minecraft.entity.ai.EntityAIBase;
import net.minecraft.entity.passive.EntityAnimal;

public class EntityAIFollowParent
extends EntityAIBase {
    EntityAnimal childAnimal;
    EntityAnimal parentAnimal;
    double moveSpeed;
    private int delayCounter;

    public EntityAIFollowParent(EntityAnimal entityAnimal, double d) {
        this.childAnimal = entityAnimal;
        this.moveSpeed = d;
    }

    @Override
    public boolean shouldExecute() {
        if (this.childAnimal.getGrowingAge() >= 0) {
            return false;
        }
        List<?> list = this.childAnimal.worldObj.getEntitiesWithinAABB(this.childAnimal.getClass(), this.childAnimal.getEntityBoundingBox().expand(8.0, 4.0, 8.0));
        EntityAnimal \u26032 = null;
        double \u26033 = Double.MAX_VALUE;
        for (EntityAnimal entityAnimal : list) {
            if (entityAnimal.getGrowingAge() < 0 || (\u2603 = this.childAnimal.getDistanceSqToEntity(entityAnimal)) > \u26033) continue;
            \u26033 = \u2603;
            \u26032 = entityAnimal;
        }
        if (\u26032 == null) {
            return false;
        }
        if (\u26033 < 9.0) {
            return false;
        }
        this.parentAnimal = \u26032;
        return true;
    }

    @Override
    public boolean continueExecuting() {
        if (this.childAnimal.getGrowingAge() >= 0) {
            return false;
        }
        if (!this.parentAnimal.isEntityAlive()) {
            return false;
        }
        double d = this.childAnimal.getDistanceSqToEntity(this.parentAnimal);
        return !(d < 9.0) && !(d > 256.0);
    }

    @Override
    public void startExecuting() {
        this.delayCounter = 0;
    }

    @Override
    public void resetTask() {
        this.parentAnimal = null;
    }

    @Override
    public void updateTask() {
        if (--this.delayCounter > 0) {
            return;
        }
        this.delayCounter = 10;
        this.childAnimal.getNavigator().tryMoveToEntityLiving(this.parentAnimal, this.moveSpeed);
    }
}

