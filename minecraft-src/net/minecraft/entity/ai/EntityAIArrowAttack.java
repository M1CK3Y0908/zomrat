/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.entity.ai;

import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.IRangedAttackMob;
import net.minecraft.entity.ai.EntityAIBase;
import net.minecraft.util.MathHelper;

public class EntityAIArrowAttack
extends EntityAIBase {
    private final EntityLiving entityHost;
    private final IRangedAttackMob rangedAttackEntityHost;
    private EntityLivingBase attackTarget;
    private int rangedAttackTime = -1;
    private double entityMoveSpeed;
    private int field_75318_f;
    private int field_96561_g;
    private int maxRangedAttackTime;
    private float field_96562_i;
    private float maxAttackDistance;

    public EntityAIArrowAttack(IRangedAttackMob iRangedAttackMob, double d, int n, float f) {
        this(iRangedAttackMob, d, n, n, f);
    }

    public EntityAIArrowAttack(IRangedAttackMob iRangedAttackMob, double d, int n, int n2, float f) {
        if (!(iRangedAttackMob instanceof EntityLivingBase)) {
            throw new IllegalArgumentException("ArrowAttackGoal requires Mob implements RangedAttackMob");
        }
        this.rangedAttackEntityHost = iRangedAttackMob;
        this.entityHost = (EntityLiving)((Object)iRangedAttackMob);
        this.entityMoveSpeed = d;
        this.field_96561_g = n;
        this.maxRangedAttackTime = n2;
        this.field_96562_i = f;
        this.maxAttackDistance = f * f;
        this.setMutexBits(3);
    }

    @Override
    public boolean shouldExecute() {
        EntityLivingBase entityLivingBase = this.entityHost.getAttackTarget();
        if (entityLivingBase == null) {
            return false;
        }
        this.attackTarget = entityLivingBase;
        return true;
    }

    @Override
    public boolean continueExecuting() {
        return this.shouldExecute() || !this.entityHost.getNavigator().noPath();
    }

    @Override
    public void resetTask() {
        this.attackTarget = null;
        this.field_75318_f = 0;
        this.rangedAttackTime = -1;
    }

    @Override
    public void updateTask() {
        double d = this.entityHost.getDistanceSq(this.attackTarget.posX, this.attackTarget.getEntityBoundingBox().minY, this.attackTarget.posZ);
        boolean \u26032 = this.entityHost.getEntitySenses().canSee(this.attackTarget);
        this.field_75318_f = \u26032 ? ++this.field_75318_f : 0;
        if (d > (double)this.maxAttackDistance || this.field_75318_f < 20) {
            this.entityHost.getNavigator().tryMoveToEntityLiving(this.attackTarget, this.entityMoveSpeed);
        } else {
            this.entityHost.getNavigator().clearPathEntity();
        }
        this.entityHost.getLookHelper().setLookPositionWithEntity(this.attackTarget, 30.0f, 30.0f);
        if (--this.rangedAttackTime == 0) {
            if (d > (double)this.maxAttackDistance || !\u26032) {
                return;
            }
            float f = \u2603 = MathHelper.sqrt_double(d) / this.field_96562_i;
            f = MathHelper.clamp_float(f, 0.1f, 1.0f);
            this.rangedAttackEntityHost.attackEntityWithRangedAttack(this.attackTarget, f);
            this.rangedAttackTime = MathHelper.floor_float(\u2603 * (float)(this.maxRangedAttackTime - this.field_96561_g) + (float)this.field_96561_g);
        } else if (this.rangedAttackTime < 0) {
            float \u26033 = MathHelper.sqrt_double(d) / this.field_96562_i;
            this.rangedAttackTime = MathHelper.floor_float(\u26033 * (float)(this.maxRangedAttackTime - this.field_96561_g) + (float)this.field_96561_g);
        }
    }
}

