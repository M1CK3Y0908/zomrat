/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.google.common.base.Predicate
 *  org.apache.logging.log4j.LogManager
 *  org.apache.logging.log4j.Logger
 */
package net.minecraft.entity.ai;

import com.google.common.base.Predicate;
import java.util.Collections;
import java.util.List;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityCreature;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.EntityAIBase;
import net.minecraft.entity.ai.EntityAINearestAttackableTarget;
import net.minecraft.entity.ai.EntityAITarget;
import net.minecraft.entity.ai.attributes.IAttributeInstance;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.scoreboard.Team;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class EntityAIFindEntityNearestPlayer
extends EntityAIBase {
    private static final Logger LOGGER = LogManager.getLogger();
    private EntityLiving entityLiving;
    private final Predicate<Entity> predicate;
    private final EntityAINearestAttackableTarget.Sorter sorter;
    private EntityLivingBase entityTarget;

    public EntityAIFindEntityNearestPlayer(EntityLiving entityLiving) {
        this.entityLiving = entityLiving;
        if (entityLiving instanceof EntityCreature) {
            LOGGER.warn("Use NearestAttackableTargetGoal.class for PathfinerMob mobs!");
        }
        this.predicate = new Predicate<Entity>(){

            public boolean apply(Entity entity2) {
                Entity entity2;
                if (!(entity2 instanceof EntityPlayer)) {
                    return false;
                }
                if (((EntityPlayer)entity2).capabilities.disableDamage) {
                    return false;
                }
                double d = EntityAIFindEntityNearestPlayer.this.maxTargetRange();
                if (entity2.isSneaking()) {
                    d *= (double)0.8f;
                }
                if (entity2.isInvisible()) {
                    float f = ((EntityPlayer)entity2).getArmorVisibility();
                    if (f < 0.1f) {
                        f = 0.1f;
                    }
                    d *= (double)(0.7f * f);
                }
                if ((double)entity2.getDistanceToEntity(EntityAIFindEntityNearestPlayer.this.entityLiving) > d) {
                    return false;
                }
                return EntityAITarget.isSuitableTarget(EntityAIFindEntityNearestPlayer.this.entityLiving, (EntityLivingBase)entity2, false, true);
            }

            public /* synthetic */ boolean apply(Object object) {
                return this.apply((Entity)object);
            }
        };
        this.sorter = new EntityAINearestAttackableTarget.Sorter(entityLiving);
    }

    @Override
    public boolean shouldExecute() {
        double d = this.maxTargetRange();
        List<Entity> \u26032 = this.entityLiving.worldObj.getEntitiesWithinAABB(EntityPlayer.class, this.entityLiving.getEntityBoundingBox().expand(d, 4.0, d), this.predicate);
        Collections.sort(\u26032, this.sorter);
        if (\u26032.isEmpty()) {
            return false;
        }
        this.entityTarget = (EntityLivingBase)\u26032.get(0);
        return true;
    }

    @Override
    public boolean continueExecuting() {
        EntityLivingBase entityLivingBase = this.entityLiving.getAttackTarget();
        if (entityLivingBase == null) {
            return false;
        }
        if (!entityLivingBase.isEntityAlive()) {
            return false;
        }
        if (entityLivingBase instanceof EntityPlayer && ((EntityPlayer)entityLivingBase).capabilities.disableDamage) {
            return false;
        }
        Team \u26032 = this.entityLiving.getTeam();
        Team \u26033 = entityLivingBase.getTeam();
        if (\u26032 != null && \u26033 == \u26032) {
            return false;
        }
        double \u26034 = this.maxTargetRange();
        if (this.entityLiving.getDistanceSqToEntity(entityLivingBase) > \u26034 * \u26034) {
            return false;
        }
        return !(entityLivingBase instanceof EntityPlayerMP) || !((EntityPlayerMP)entityLivingBase).theItemInWorldManager.isCreative();
    }

    @Override
    public void startExecuting() {
        this.entityLiving.setAttackTarget(this.entityTarget);
        super.startExecuting();
    }

    @Override
    public void resetTask() {
        this.entityLiving.setAttackTarget(null);
        super.startExecuting();
    }

    protected double maxTargetRange() {
        IAttributeInstance iAttributeInstance = this.entityLiving.getEntityAttribute(SharedMonsterAttributes.followRange);
        return iAttributeInstance == null ? 16.0 : iAttributeInstance.getAttributeValue();
    }
}

