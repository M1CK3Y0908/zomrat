/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.google.common.base.Predicate
 *  com.google.common.base.Predicates
 */
package net.minecraft.entity.boss;

import com.google.common.base.Predicate;
import com.google.common.base.Predicates;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityCreature;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.EnumCreatureAttribute;
import net.minecraft.entity.IRangedAttackMob;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.EntityAIArrowAttack;
import net.minecraft.entity.ai.EntityAIHurtByTarget;
import net.minecraft.entity.ai.EntityAILookIdle;
import net.minecraft.entity.ai.EntityAINearestAttackableTarget;
import net.minecraft.entity.ai.EntityAISwimming;
import net.minecraft.entity.ai.EntityAIWander;
import net.minecraft.entity.ai.EntityAIWatchClosest;
import net.minecraft.entity.boss.IBossDisplayData;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.monster.EntityMob;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.projectile.EntityArrow;
import net.minecraft.entity.projectile.EntityWitherSkull;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.pathfinding.PathNavigateGround;
import net.minecraft.potion.PotionEffect;
import net.minecraft.stats.AchievementList;
import net.minecraft.util.BlockPos;
import net.minecraft.util.DamageSource;
import net.minecraft.util.EntitySelectors;
import net.minecraft.util.EnumParticleTypes;
import net.minecraft.util.MathHelper;
import net.minecraft.world.EnumDifficulty;
import net.minecraft.world.World;

public class EntityWither
extends EntityMob
implements IBossDisplayData,
IRangedAttackMob {
    private float[] field_82220_d = new float[2];
    private float[] field_82221_e = new float[2];
    private float[] field_82217_f = new float[2];
    private float[] field_82218_g = new float[2];
    private int[] field_82223_h = new int[2];
    private int[] field_82224_i = new int[2];
    private int blockBreakCounter;
    private static final Predicate<Entity> attackEntitySelector = new Predicate<Entity>(){

        public boolean apply(Entity entity) {
            return entity instanceof EntityLivingBase && ((EntityLivingBase)entity).getCreatureAttribute() != EnumCreatureAttribute.UNDEAD;
        }

        public /* synthetic */ boolean apply(Object object) {
            return this.apply((Entity)object);
        }
    };

    public EntityWither(World world) {
        super(world);
        this.setHealth(this.getMaxHealth());
        this.setSize(0.9f, 3.5f);
        this.isImmuneToFire = true;
        ((PathNavigateGround)this.getNavigator()).setCanSwim(true);
        this.tasks.addTask(0, new EntityAISwimming(this));
        this.tasks.addTask(2, new EntityAIArrowAttack(this, 1.0, 40, 20.0f));
        this.tasks.addTask(5, new EntityAIWander(this, 1.0));
        this.tasks.addTask(6, new EntityAIWatchClosest(this, EntityPlayer.class, 8.0f));
        this.tasks.addTask(7, new EntityAILookIdle(this));
        this.targetTasks.addTask(1, new EntityAIHurtByTarget((EntityCreature)this, false, new Class[0]));
        this.targetTasks.addTask(2, new EntityAINearestAttackableTarget<Entity>(this, EntityLiving.class, 0, false, false, attackEntitySelector));
        this.experienceValue = 50;
    }

    @Override
    protected void entityInit() {
        super.entityInit();
        this.dataWatcher.addObject(17, new Integer(0));
        this.dataWatcher.addObject(18, new Integer(0));
        this.dataWatcher.addObject(19, new Integer(0));
        this.dataWatcher.addObject(20, new Integer(0));
    }

    @Override
    public void writeEntityToNBT(NBTTagCompound nBTTagCompound) {
        super.writeEntityToNBT(nBTTagCompound);
        nBTTagCompound.setInteger("Invul", this.getInvulTime());
    }

    @Override
    public void readEntityFromNBT(NBTTagCompound nBTTagCompound) {
        super.readEntityFromNBT(nBTTagCompound);
        this.setInvulTime(nBTTagCompound.getInteger("Invul"));
    }

    @Override
    protected String getLivingSound() {
        return "mob.wither.idle";
    }

    @Override
    protected String getHurtSound() {
        return "mob.wither.hurt";
    }

    @Override
    protected String getDeathSound() {
        return "mob.wither.death";
    }

    @Override
    public void onLivingUpdate() {
        int n;
        Entity entity;
        this.motionY *= (double)0.6f;
        if (!this.worldObj.isRemote && this.getWatchedTargetId(0) > 0 && (entity = this.worldObj.getEntityByID(this.getWatchedTargetId(0))) != null) {
            if (this.posY < entity.posY || !this.isArmored() && this.posY < entity.posY + 5.0) {
                if (this.motionY < 0.0) {
                    this.motionY = 0.0;
                }
                this.motionY += (0.5 - this.motionY) * (double)0.6f;
            }
            if ((\u2603 = (\u2603 = entity.posX - this.posX) * \u2603 + (d = entity.posZ - this.posZ) * d) > 9.0) {
                double d = MathHelper.sqrt_double(\u2603);
                this.motionX += (\u2603 / d * 0.5 - this.motionX) * (double)0.6f;
                this.motionZ += (d / d * 0.5 - this.motionZ) * (double)0.6f;
            }
        }
        if (this.motionX * this.motionX + this.motionZ * this.motionZ > (double)0.05f) {
            this.rotationYaw = (float)MathHelper.atan2(this.motionZ, this.motionX) * 57.295776f - 90.0f;
        }
        super.onLivingUpdate();
        for (n = 0; n < 2; ++n) {
            this.field_82218_g[n] = this.field_82221_e[n];
            this.field_82217_f[n] = this.field_82220_d[n];
        }
        for (n = 0; n < 2; ++n) {
            \u2603 = this.getWatchedTargetId(n + 1);
            Entity entity2 = null;
            if (\u2603 > 0) {
                entity2 = this.worldObj.getEntityByID(\u2603);
            }
            if (entity2 != null) {
                double d = this.func_82214_u(n + 1);
                \u2603 = this.func_82208_v(n + 1);
                d = this.func_82213_w(n + 1);
                \u2603 = entity2.posX - d;
                \u2603 = entity2.posY + (double)entity2.getEyeHeight() - \u2603;
                \u2603 = entity2.posZ - d;
                \u2603 = MathHelper.sqrt_double(\u2603 * \u2603 + \u2603 * \u2603);
                float \u26032 = (float)(MathHelper.atan2(\u2603, \u2603) * 180.0 / 3.1415927410125732) - 90.0f;
                float \u26033 = (float)(-(MathHelper.atan2(\u2603, \u2603) * 180.0 / 3.1415927410125732));
                this.field_82220_d[n] = this.func_82204_b(this.field_82220_d[n], \u26033, 40.0f);
                this.field_82221_e[n] = this.func_82204_b(this.field_82221_e[n], \u26032, 10.0f);
                continue;
            }
            this.field_82221_e[n] = this.func_82204_b(this.field_82221_e[n], this.renderYawOffset, 10.0f);
        }
        n = this.isArmored() ? '\u0001' : '\u0000';
        for (i = 0; i < 3; ++i) {
            double d = this.func_82214_u(i);
            \u2603 = this.func_82208_v(i);
            \u2603 = this.func_82213_w(i);
            this.worldObj.spawnParticle(EnumParticleTypes.SMOKE_NORMAL, d + this.rand.nextGaussian() * (double)0.3f, \u2603 + this.rand.nextGaussian() * (double)0.3f, \u2603 + this.rand.nextGaussian() * (double)0.3f, 0.0, 0.0, 0.0, new int[0]);
            if (n == 0 || this.worldObj.rand.nextInt(4) != 0) continue;
            this.worldObj.spawnParticle(EnumParticleTypes.SPELL_MOB, d + this.rand.nextGaussian() * (double)0.3f, \u2603 + this.rand.nextGaussian() * (double)0.3f, \u2603 + this.rand.nextGaussian() * (double)0.3f, (double)0.7f, (double)0.7f, 0.5, new int[0]);
        }
        if (this.getInvulTime() > 0) {
            for (int i = 0; i < 3; ++i) {
                this.worldObj.spawnParticle(EnumParticleTypes.SPELL_MOB, this.posX + this.rand.nextGaussian() * 1.0, this.posY + (double)(this.rand.nextFloat() * 3.3f), this.posZ + this.rand.nextGaussian() * 1.0, (double)0.7f, (double)0.7f, (double)0.9f, new int[0]);
            }
        }
    }

    @Override
    protected void updateAITasks() {
        int n;
        if (this.getInvulTime() > 0) {
            int n2 = this.getInvulTime() - 1;
            if (n2 <= 0) {
                this.worldObj.newExplosion(this, this.posX, this.posY + (double)this.getEyeHeight(), this.posZ, 7.0f, false, this.worldObj.getGameRules().getBoolean("mobGriefing"));
                this.worldObj.playBroadcastSound(1013, new BlockPos(this), 0);
            }
            this.setInvulTime(n2);
            if (this.ticksExisted % 10 == 0) {
                this.heal(10.0f);
            }
            return;
        }
        super.updateAITasks();
        block0: for (n = 1; n < 3; ++n) {
            Object object;
            if (this.ticksExisted < this.field_82223_h[n - 1]) continue;
            this.field_82223_h[n - 1] = this.ticksExisted + 10 + this.rand.nextInt(10);
            if (this.worldObj.getDifficulty() == EnumDifficulty.NORMAL || this.worldObj.getDifficulty() == EnumDifficulty.HARD) {
                int n3 = n - 1;
                int n4 = this.field_82224_i[n3];
                this.field_82224_i[n3] = n4 + 1;
                if (n4 > 15) {
                    float f = 10.0f;
                    \u2603 = 5.0f;
                    double \u26032 = MathHelper.getRandomDoubleInRange(this.rand, this.posX - (double)f, this.posX + (double)f);
                    double \u26033 = MathHelper.getRandomDoubleInRange(this.rand, this.posY - (double)\u2603, this.posY + (double)\u2603);
                    double \u26034 = MathHelper.getRandomDoubleInRange(this.rand, this.posZ - (double)f, this.posZ + (double)f);
                    this.launchWitherSkullToCoords(n + 1, \u26032, \u26033, \u26034, true);
                    this.field_82224_i[n - 1] = 0;
                }
            }
            if ((\u2603 = this.getWatchedTargetId(n)) > 0) {
                object = this.worldObj.getEntityByID(\u2603);
                if (object == null || !((Entity)object).isEntityAlive() || this.getDistanceSqToEntity((Entity)object) > 900.0 || !this.canEntityBeSeen((Entity)object)) {
                    this.updateWatchedTargetId(n, 0);
                    continue;
                }
                if (object instanceof EntityPlayer && ((EntityPlayer)object).capabilities.disableDamage) {
                    this.updateWatchedTargetId(n, 0);
                    continue;
                }
                this.launchWitherSkullToEntity(n + 1, (EntityLivingBase)object);
                this.field_82223_h[n - 1] = this.ticksExisted + 40 + this.rand.nextInt(20);
                this.field_82224_i[n - 1] = 0;
                continue;
            }
            object = this.worldObj.getEntitiesWithinAABB(EntityLivingBase.class, this.getEntityBoundingBox().expand(20.0, 8.0, 20.0), Predicates.and(attackEntitySelector, EntitySelectors.NOT_SPECTATING));
            for (int i = 0; i < 10 && !object.isEmpty(); ++i) {
                EntityLivingBase entityLivingBase = (EntityLivingBase)object.get(this.rand.nextInt(object.size()));
                if (entityLivingBase != this && entityLivingBase.isEntityAlive() && this.canEntityBeSeen(entityLivingBase)) {
                    if (entityLivingBase instanceof EntityPlayer) {
                        if (((EntityPlayer)entityLivingBase).capabilities.disableDamage) continue block0;
                        this.updateWatchedTargetId(n, entityLivingBase.getEntityId());
                        continue block0;
                    }
                    this.updateWatchedTargetId(n, entityLivingBase.getEntityId());
                    continue block0;
                }
                object.remove(entityLivingBase);
            }
        }
        if (this.getAttackTarget() != null) {
            this.updateWatchedTargetId(0, this.getAttackTarget().getEntityId());
        } else {
            this.updateWatchedTargetId(0, 0);
        }
        if (this.blockBreakCounter > 0) {
            --this.blockBreakCounter;
            if (this.blockBreakCounter == 0 && this.worldObj.getGameRules().getBoolean("mobGriefing")) {
                n = MathHelper.floor_double(this.posY);
                \u2603 = MathHelper.floor_double(this.posX);
                \u2603 = MathHelper.floor_double(this.posZ);
                boolean \u26035 = false;
                for (\u2603 = -1; \u2603 <= 1; ++\u2603) {
                    for (\u2603 = -1; \u2603 <= 1; ++\u2603) {
                        for (\u2603 = 0; \u2603 <= 3; ++\u2603) {
                            \u2603 = \u2603 + \u2603;
                            \u2603 = n + \u2603;
                            \u2603 = \u2603 + \u2603;
                            BlockPos blockPos = new BlockPos(\u2603, \u2603, \u2603);
                            Block \u26036 = this.worldObj.getBlockState(blockPos).getBlock();
                            if (\u26036.getMaterial() == Material.air || !EntityWither.canDestroyBlock(\u26036)) continue;
                            \u26035 = this.worldObj.destroyBlock(blockPos, true) || \u26035;
                        }
                    }
                }
                if (\u26035) {
                    this.worldObj.playAuxSFXAtEntity(null, 1012, new BlockPos(this), 0);
                }
            }
        }
        if (this.ticksExisted % 20 == 0) {
            this.heal(1.0f);
        }
    }

    public static boolean canDestroyBlock(Block block) {
        return block != Blocks.bedrock && block != Blocks.end_portal && block != Blocks.end_portal_frame && block != Blocks.command_block && block != Blocks.barrier;
    }

    public void func_82206_m() {
        this.setInvulTime(220);
        this.setHealth(this.getMaxHealth() / 3.0f);
    }

    @Override
    public void setInWeb() {
    }

    @Override
    public int getTotalArmorValue() {
        return 4;
    }

    private double func_82214_u(int n) {
        if (n <= 0) {
            return this.posX;
        }
        float f = (this.renderYawOffset + (float)(180 * (n - 1))) / 180.0f * (float)Math.PI;
        \u2603 = MathHelper.cos(f);
        return this.posX + (double)\u2603 * 1.3;
    }

    private double func_82208_v(int n) {
        if (n <= 0) {
            return this.posY + 3.0;
        }
        return this.posY + 2.2;
    }

    private double func_82213_w(int n) {
        if (n <= 0) {
            return this.posZ;
        }
        float f = (this.renderYawOffset + (float)(180 * (n - 1))) / 180.0f * (float)Math.PI;
        \u2603 = MathHelper.sin(f);
        return this.posZ + (double)\u2603 * 1.3;
    }

    private float func_82204_b(float f, float f2, float f3) {
        \u2603 = MathHelper.wrapAngleTo180_float(f2 - f);
        if (\u2603 > f3) {
            \u2603 = f3;
        }
        if (\u2603 < -f3) {
            \u2603 = -f3;
        }
        return f + \u2603;
    }

    private void launchWitherSkullToEntity(int n, EntityLivingBase entityLivingBase) {
        this.launchWitherSkullToCoords(n, entityLivingBase.posX, entityLivingBase.posY + (double)entityLivingBase.getEyeHeight() * 0.5, entityLivingBase.posZ, n == 0 && this.rand.nextFloat() < 0.001f);
    }

    private void launchWitherSkullToCoords(int n, double d, double d2, double d3, boolean bl) {
        this.worldObj.playAuxSFXAtEntity(null, 1014, new BlockPos(this), 0);
        double d4 = this.func_82214_u(n);
        \u2603 = this.func_82208_v(n);
        \u2603 = this.func_82213_w(n);
        \u2603 = d - d4;
        \u2603 = d2 - \u2603;
        \u2603 = d3 - \u2603;
        EntityWitherSkull \u26032 = new EntityWitherSkull(this.worldObj, this, \u2603, \u2603, \u2603);
        if (bl) {
            \u26032.setInvulnerable(true);
        }
        \u26032.posY = \u2603;
        \u26032.posX = d4;
        \u26032.posZ = \u2603;
        this.worldObj.spawnEntityInWorld(\u26032);
    }

    @Override
    public void attackEntityWithRangedAttack(EntityLivingBase entityLivingBase, float f) {
        this.launchWitherSkullToEntity(0, entityLivingBase);
    }

    @Override
    public boolean attackEntityFrom(DamageSource damageSource, float f) {
        if (this.isEntityInvulnerable(damageSource)) {
            return false;
        }
        if (damageSource == DamageSource.drown || damageSource.getEntity() instanceof EntityWither) {
            return false;
        }
        if (this.getInvulTime() > 0 && damageSource != DamageSource.outOfWorld) {
            return false;
        }
        if (this.isArmored() && (entity = damageSource.getSourceOfDamage()) instanceof EntityArrow) {
            return false;
        }
        Entity entity = damageSource.getEntity();
        if (entity != null && !(entity instanceof EntityPlayer) && entity instanceof EntityLivingBase && ((EntityLivingBase)entity).getCreatureAttribute() == this.getCreatureAttribute()) {
            return false;
        }
        if (this.blockBreakCounter <= 0) {
            this.blockBreakCounter = 20;
        }
        int \u26032 = 0;
        while (\u26032 < this.field_82224_i.length) {
            int n = \u26032++;
            this.field_82224_i[n] = this.field_82224_i[n] + 3;
        }
        return super.attackEntityFrom(damageSource, f);
    }

    @Override
    protected void dropFewItems(boolean bl, int n) {
        EntityItem entityItem = this.dropItem(Items.nether_star, 1);
        if (entityItem != null) {
            entityItem.setNoDespawn();
        }
        if (!this.worldObj.isRemote) {
            for (EntityPlayer entityPlayer : this.worldObj.getEntitiesWithinAABB(EntityPlayer.class, this.getEntityBoundingBox().expand(50.0, 100.0, 50.0))) {
                entityPlayer.triggerAchievement(AchievementList.killWither);
            }
        }
    }

    @Override
    protected void despawnEntity() {
        this.entityAge = 0;
    }

    @Override
    public int getBrightnessForRender(float f) {
        return 0xF000F0;
    }

    @Override
    public void fall(float f, float f2) {
    }

    @Override
    public void addPotionEffect(PotionEffect potionEffect) {
    }

    @Override
    protected void applyEntityAttributes() {
        super.applyEntityAttributes();
        this.getEntityAttribute(SharedMonsterAttributes.maxHealth).setBaseValue(300.0);
        this.getEntityAttribute(SharedMonsterAttributes.movementSpeed).setBaseValue(0.6f);
        this.getEntityAttribute(SharedMonsterAttributes.followRange).setBaseValue(40.0);
    }

    public float func_82207_a(int n) {
        return this.field_82221_e[n];
    }

    public float func_82210_r(int n) {
        return this.field_82220_d[n];
    }

    public int getInvulTime() {
        return this.dataWatcher.getWatchableObjectInt(20);
    }

    public void setInvulTime(int n) {
        this.dataWatcher.updateObject(20, n);
    }

    public int getWatchedTargetId(int n) {
        return this.dataWatcher.getWatchableObjectInt(17 + n);
    }

    public void updateWatchedTargetId(int n, int n2) {
        this.dataWatcher.updateObject(17 + n, n2);
    }

    public boolean isArmored() {
        return this.getHealth() <= this.getMaxHealth() / 2.0f;
    }

    @Override
    public EnumCreatureAttribute getCreatureAttribute() {
        return EnumCreatureAttribute.UNDEAD;
    }

    @Override
    public void mountEntity(Entity entity) {
        this.ridingEntity = null;
    }
}

