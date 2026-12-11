/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.google.common.base.Predicate
 *  com.google.common.base.Predicates
 */
package net.minecraft.entity.ai;

import com.google.common.base.Predicate;
import com.google.common.base.Predicates;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityCreature;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.ai.EntityAITarget;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.EntitySelectors;

public class EntityAINearestAttackableTarget<T extends EntityLivingBase>
extends EntityAITarget {
    protected final Class<T> targetClass;
    private final int targetChance;
    protected final Sorter theNearestAttackableTargetSorter;
    protected Predicate<? super T> targetEntitySelector;
    protected EntityLivingBase targetEntity;

    public EntityAINearestAttackableTarget(EntityCreature entityCreature, Class<T> clazz, boolean bl) {
        this(entityCreature, clazz, bl, false);
    }

    public EntityAINearestAttackableTarget(EntityCreature entityCreature, Class<T> clazz, boolean bl, boolean bl2) {
        this(entityCreature, clazz, 10, bl, bl2, null);
    }

    public EntityAINearestAttackableTarget(EntityCreature entityCreature, Class<T> clazz, int n, boolean bl, boolean bl2, final Predicate<? super T> predicate) {
        super(entityCreature, bl, bl2);
        this.targetClass = clazz;
        this.targetChance = n;
        this.theNearestAttackableTargetSorter = new Sorter(entityCreature);
        this.setMutexBits(1);
        this.targetEntitySelector = new Predicate<T>(){

            public boolean apply(T t2) {
                Object t2;
                if (predicate != null && !predicate.apply(t2)) {
                    return false;
                }
                if (t2 instanceof EntityPlayer) {
                    double d = EntityAINearestAttackableTarget.this.getTargetDistance();
                    if (((Entity)t2).isSneaking()) {
                        d *= (double)0.8f;
                    }
                    if (((Entity)t2).isInvisible()) {
                        float f = ((EntityPlayer)t2).getArmorVisibility();
                        if (f < 0.1f) {
                            f = 0.1f;
                        }
                        d *= (double)(0.7f * f);
                    }
                    if ((double)((Entity)t2).getDistanceToEntity(EntityAINearestAttackableTarget.this.taskOwner) > d) {
                        return false;
                    }
                }
                return EntityAINearestAttackableTarget.this.isSuitableTarget((EntityLivingBase)t2, false);
            }

            public /* synthetic */ boolean apply(Object object) {
                return this.apply((T)((EntityLivingBase)object));
            }
        };
    }

    @Override
    public boolean shouldExecute() {
        if (this.targetChance > 0 && this.taskOwner.getRNG().nextInt(this.targetChance) != 0) {
            return false;
        }
        double d = this.getTargetDistance();
        List<T> \u26032 = this.taskOwner.worldObj.getEntitiesWithinAABB(this.targetClass, this.taskOwner.getEntityBoundingBox().expand(d, 4.0, d), Predicates.and(this.targetEntitySelector, EntitySelectors.NOT_SPECTATING));
        Collections.sort(\u26032, this.theNearestAttackableTargetSorter);
        if (\u26032.isEmpty()) {
            return false;
        }
        this.targetEntity = (EntityLivingBase)\u26032.get(0);
        return true;
    }

    @Override
    public void startExecuting() {
        this.taskOwner.setAttackTarget(this.targetEntity);
        super.startExecuting();
    }

    public static class Sorter
    implements Comparator<Entity> {
        private final Entity theEntity;

        public Sorter(Entity entity) {
            this.theEntity = entity;
        }

        @Override
        public int compare(Entity entity, Entity entity2) {
            double d = this.theEntity.getDistanceSqToEntity(entity);
            if (d < (\u2603 = this.theEntity.getDistanceSqToEntity(entity2))) {
                return -1;
            }
            if (d > \u2603) {
                return 1;
            }
            return 0;
        }

        @Override
        public /* synthetic */ int compare(Object object, Object object2) {
            return this.compare((Entity)object, (Entity)object2);
        }
    }
}

