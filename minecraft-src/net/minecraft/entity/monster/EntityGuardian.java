/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.google.common.base.Predicate
 */
package net.minecraft.entity.monster;

import com.google.common.base.Predicate;
import java.util.List;
import net.minecraft.block.material.Material;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.EntityAIBase;
import net.minecraft.entity.ai.EntityAILookIdle;
import net.minecraft.entity.ai.EntityAIMoveTowardsRestriction;
import net.minecraft.entity.ai.EntityAINearestAttackableTarget;
import net.minecraft.entity.ai.EntityAIWander;
import net.minecraft.entity.ai.EntityAIWatchClosest;
import net.minecraft.entity.ai.EntityLookHelper;
import net.minecraft.entity.ai.EntityMoveHelper;
import net.minecraft.entity.monster.EntityMob;
import net.minecraft.entity.passive.EntitySquid;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.entity.projectile.EntityFishHook;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.ItemFishFood;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.network.play.server.S2BPacketChangeGameState;
import net.minecraft.pathfinding.PathNavigate;
import net.minecraft.pathfinding.PathNavigateSwimmer;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.BlockPos;
import net.minecraft.util.DamageSource;
import net.minecraft.util.EnumParticleTypes;
import net.minecraft.util.MathHelper;
import net.minecraft.util.Vec3;
import net.minecraft.util.WeightedRandom;
import net.minecraft.world.EnumDifficulty;
import net.minecraft.world.World;

public class EntityGuardian
extends EntityMob {
    private float field_175482_b;
    private float field_175484_c;
    private float field_175483_bk;
    private float field_175485_bl;
    private float field_175486_bm;
    private EntityLivingBase targetedEntity;
    private int field_175479_bo;
    private boolean field_175480_bp;
    private EntityAIWander wander;

    public EntityGuardian(World world) {
        super(world);
        this.experienceValue = 10;
        this.setSize(0.85f, 0.85f);
        this.tasks.addTask(4, new AIGuardianAttack(this));
        EntityAIMoveTowardsRestriction entityAIMoveTowardsRestriction = new EntityAIMoveTowardsRestriction(this, 1.0);
        this.tasks.addTask(5, entityAIMoveTowardsRestriction);
        this.wander = new EntityAIWander(this, 1.0, 80);
        this.tasks.addTask(7, this.wander);
        this.tasks.addTask(8, new EntityAIWatchClosest(this, EntityPlayer.class, 8.0f));
        this.tasks.addTask(8, new EntityAIWatchClosest(this, EntityGuardian.class, 12.0f, 0.01f));
        this.tasks.addTask(9, new EntityAILookIdle(this));
        this.wander.setMutexBits(3);
        entityAIMoveTowardsRestriction.setMutexBits(3);
        this.targetTasks.addTask(1, new EntityAINearestAttackableTarget<EntityLivingBase>(this, EntityLivingBase.class, 10, true, false, new GuardianTargetSelector(this)));
        this.moveHelper = new GuardianMoveHelper(this);
        this.field_175484_c = this.field_175482_b = this.rand.nextFloat();
    }

    @Override
    protected void applyEntityAttributes() {
        super.applyEntityAttributes();
        this.getEntityAttribute(SharedMonsterAttributes.attackDamage).setBaseValue(6.0);
        this.getEntityAttribute(SharedMonsterAttributes.movementSpeed).setBaseValue(0.5);
        this.getEntityAttribute(SharedMonsterAttributes.followRange).setBaseValue(16.0);
        this.getEntityAttribute(SharedMonsterAttributes.maxHealth).setBaseValue(30.0);
    }

    @Override
    public void readEntityFromNBT(NBTTagCompound nBTTagCompound) {
        super.readEntityFromNBT(nBTTagCompound);
        this.setElder(nBTTagCompound.getBoolean("Elder"));
    }

    @Override
    public void writeEntityToNBT(NBTTagCompound nBTTagCompound) {
        super.writeEntityToNBT(nBTTagCompound);
        nBTTagCompound.setBoolean("Elder", this.isElder());
    }

    @Override
    protected PathNavigate getNewNavigator(World world) {
        return new PathNavigateSwimmer(this, world);
    }

    @Override
    protected void entityInit() {
        super.entityInit();
        this.dataWatcher.addObject(16, 0);
        this.dataWatcher.addObject(17, 0);
    }

    private boolean isSyncedFlagSet(int n) {
        return (this.dataWatcher.getWatchableObjectInt(16) & n) != 0;
    }

    private void setSyncedFlag(int n, boolean bl) {
        int n2 = this.dataWatcher.getWatchableObjectInt(16);
        if (bl) {
            this.dataWatcher.updateObject(16, n2 | n);
        } else {
            this.dataWatcher.updateObject(16, n2 & ~n);
        }
    }

    public boolean func_175472_n() {
        return this.isSyncedFlagSet(2);
    }

    private void func_175476_l(boolean bl) {
        this.setSyncedFlag(2, bl);
    }

    public int func_175464_ck() {
        if (this.isElder()) {
            return 60;
        }
        return 80;
    }

    public boolean isElder() {
        return this.isSyncedFlagSet(4);
    }

    public void setElder(boolean bl) {
        this.setSyncedFlag(4, bl);
        if (bl) {
            this.setSize(1.9975f, 1.9975f);
            this.getEntityAttribute(SharedMonsterAttributes.movementSpeed).setBaseValue(0.3f);
            this.getEntityAttribute(SharedMonsterAttributes.attackDamage).setBaseValue(8.0);
            this.getEntityAttribute(SharedMonsterAttributes.maxHealth).setBaseValue(80.0);
            this.enablePersistence();
            this.wander.setExecutionChance(400);
        }
    }

    public void setElder() {
        this.setElder(true);
        this.field_175485_bl = 1.0f;
        this.field_175486_bm = 1.0f;
    }

    private void setTargetedEntity(int n) {
        this.dataWatcher.updateObject(17, n);
    }

    public boolean hasTargetedEntity() {
        return this.dataWatcher.getWatchableObjectInt(17) != 0;
    }

    public EntityLivingBase getTargetedEntity() {
        if (!this.hasTargetedEntity()) {
            return null;
        }
        if (this.worldObj.isRemote) {
            if (this.targetedEntity != null) {
                return this.targetedEntity;
            }
            Entity entity = this.worldObj.getEntityByID(this.dataWatcher.getWatchableObjectInt(17));
            if (entity instanceof EntityLivingBase) {
                this.targetedEntity = (EntityLivingBase)entity;
                return this.targetedEntity;
            }
            return null;
        }
        return this.getAttackTarget();
    }

    @Override
    public void onDataWatcherUpdate(int n) {
        super.onDataWatcherUpdate(n);
        if (n == 16) {
            if (this.isElder() && this.width < 1.0f) {
                this.setSize(1.9975f, 1.9975f);
            }
        } else if (n == 17) {
            this.field_175479_bo = 0;
            this.targetedEntity = null;
        }
    }

    @Override
    public int getTalkInterval() {
        return 160;
    }

    @Override
    protected String getLivingSound() {
        if (!this.isInWater()) {
            return "mob.guardian.land.idle";
        }
        if (this.isElder()) {
            return "mob.guardian.elder.idle";
        }
        return "mob.guardian.idle";
    }

    @Override
    protected String getHurtSound() {
        if (!this.isInWater()) {
            return "mob.guardian.land.hit";
        }
        if (this.isElder()) {
            return "mob.guardian.elder.hit";
        }
        return "mob.guardian.hit";
    }

    @Override
    protected String getDeathSound() {
        if (!this.isInWater()) {
            return "mob.guardian.land.death";
        }
        if (this.isElder()) {
            return "mob.guardian.elder.death";
        }
        return "mob.guardian.death";
    }

    @Override
    protected boolean canTriggerWalking() {
        return false;
    }

    @Override
    public float getEyeHeight() {
        return this.height * 0.5f;
    }

    @Override
    public float getBlockPathWeight(BlockPos blockPos) {
        if (this.worldObj.getBlockState(blockPos).getBlock().getMaterial() == Material.water) {
            return 10.0f + this.worldObj.getLightBrightness(blockPos) - 0.5f;
        }
        return super.getBlockPathWeight(blockPos);
    }

    @Override
    public void onLivingUpdate() {
        if (this.worldObj.isRemote) {
            Object object;
            this.field_175484_c = this.field_175482_b;
            if (!this.isInWater()) {
                this.field_175483_bk = 2.0f;
                if (this.motionY > 0.0 && this.field_175480_bp && !this.isSilent()) {
                    this.worldObj.playSound(this.posX, this.posY, this.posZ, "mob.guardian.flop", 1.0f, 1.0f, false);
                }
                this.field_175480_bp = this.motionY < 0.0 && this.worldObj.isBlockNormalCube(new BlockPos(this).down(), false);
            } else {
                this.field_175483_bk = this.func_175472_n() ? (this.field_175483_bk < 0.5f ? 4.0f : (this.field_175483_bk += (0.5f - this.field_175483_bk) * 0.1f)) : (this.field_175483_bk += (0.125f - this.field_175483_bk) * 0.2f);
            }
            this.field_175482_b += this.field_175483_bk;
            this.field_175486_bm = this.field_175485_bl;
            this.field_175485_bl = !this.isInWater() ? this.rand.nextFloat() : (this.func_175472_n() ? (this.field_175485_bl += (0.0f - this.field_175485_bl) * 0.25f) : (this.field_175485_bl += (1.0f - this.field_175485_bl) * 0.06f));
            if (this.func_175472_n() && this.isInWater()) {
                object = this.getLook(0.0f);
                for (int i = 0; i < 2; ++i) {
                    this.worldObj.spawnParticle(EnumParticleTypes.WATER_BUBBLE, this.posX + (this.rand.nextDouble() - 0.5) * (double)this.width - ((Vec3)object).xCoord * 1.5, this.posY + this.rand.nextDouble() * (double)this.height - ((Vec3)object).yCoord * 1.5, this.posZ + (this.rand.nextDouble() - 0.5) * (double)this.width - ((Vec3)object).zCoord * 1.5, 0.0, 0.0, 0.0, new int[0]);
                }
            }
            if (this.hasTargetedEntity()) {
                if (this.field_175479_bo < this.func_175464_ck()) {
                    ++this.field_175479_bo;
                }
                if ((object = this.getTargetedEntity()) != null) {
                    this.getLookHelper().setLookPositionWithEntity((Entity)object, 90.0f, 90.0f);
                    this.getLookHelper().onUpdateLook();
                    double d = this.func_175477_p(0.0f);
                    \u2603 = ((EntityLivingBase)object).posX - this.posX;
                    \u2603 = ((EntityLivingBase)object).posY + (double)(((EntityLivingBase)object).height * 0.5f) - (this.posY + (double)this.getEyeHeight());
                    \u2603 = ((EntityLivingBase)object).posZ - this.posZ;
                    \u2603 = Math.sqrt(\u2603 * \u2603 + \u2603 * \u2603 + \u2603 * \u2603);
                    \u2603 /= \u2603;
                    \u2603 /= \u2603;
                    \u2603 /= \u2603;
                    \u2603 = this.rand.nextDouble();
                    while (\u2603 < \u2603) {
                        this.worldObj.spawnParticle(EnumParticleTypes.WATER_BUBBLE, this.posX + \u2603 * (\u2603 += 1.8 - d + this.rand.nextDouble() * (1.7 - d)), this.posY + \u2603 * \u2603 + (double)this.getEyeHeight(), this.posZ + \u2603 * \u2603, 0.0, 0.0, 0.0, new int[0]);
                    }
                }
            }
        }
        if (this.inWater) {
            this.setAir(300);
        } else if (this.onGround) {
            this.motionY += 0.5;
            this.motionX += (double)((this.rand.nextFloat() * 2.0f - 1.0f) * 0.4f);
            this.motionZ += (double)((this.rand.nextFloat() * 2.0f - 1.0f) * 0.4f);
            this.rotationYaw = this.rand.nextFloat() * 360.0f;
            this.onGround = false;
            this.isAirBorne = true;
        }
        if (this.hasTargetedEntity()) {
            this.rotationYaw = this.rotationYawHead;
        }
        super.onLivingUpdate();
    }

    public float func_175471_a(float f) {
        return this.field_175484_c + (this.field_175482_b - this.field_175484_c) * f;
    }

    public float func_175469_o(float f) {
        return this.field_175486_bm + (this.field_175485_bl - this.field_175486_bm) * f;
    }

    public float func_175477_p(float f) {
        return ((float)this.field_175479_bo + f) / (float)this.func_175464_ck();
    }

    @Override
    protected void updateAITasks() {
        super.updateAITasks();
        if (this.isElder()) {
            int n = 1200;
            \u2603 = 1200;
            \u2603 = 6000;
            \u2603 = 2;
            if ((this.ticksExisted + this.getEntityId()) % 1200 == 0) {
                Potion potion = Potion.digSlowdown;
                List<EntityPlayerMP> \u26032 = this.worldObj.getPlayers(EntityPlayerMP.class, new Predicate<EntityPlayerMP>(){

                    public boolean apply(EntityPlayerMP entityPlayerMP) {
                        return EntityGuardian.this.getDistanceSqToEntity(entityPlayerMP) < 2500.0 && entityPlayerMP.theItemInWorldManager.survivalOrAdventure();
                    }

                    public /* synthetic */ boolean apply(Object object) {
                        return this.apply((EntityPlayerMP)object);
                    }
                });
                for (EntityPlayerMP entityPlayerMP : \u26032) {
                    if (entityPlayerMP.isPotionActive(potion) && entityPlayerMP.getActivePotionEffect(potion).getAmplifier() >= 2 && entityPlayerMP.getActivePotionEffect(potion).getDuration() >= 1200) continue;
                    entityPlayerMP.playerNetServerHandler.sendPacket(new S2BPacketChangeGameState(10, 0.0f));
                    entityPlayerMP.addPotionEffect(new PotionEffect(potion.id, 6000, 2));
                }
            }
            if (!this.hasHome()) {
                this.setHomePosAndDistance(new BlockPos(this), 16);
            }
        }
    }

    @Override
    protected void dropFewItems(boolean bl, int n) {
        \u2603 = this.rand.nextInt(3) + this.rand.nextInt(n + 1);
        if (\u2603 > 0) {
            this.entityDropItem(new ItemStack(Items.prismarine_shard, \u2603, 0), 1.0f);
        }
        if (this.rand.nextInt(3 + n) > 1) {
            this.entityDropItem(new ItemStack(Items.fish, 1, ItemFishFood.FishType.COD.getMetadata()), 1.0f);
        } else if (this.rand.nextInt(3 + n) > 1) {
            this.entityDropItem(new ItemStack(Items.prismarine_crystals, 1, 0), 1.0f);
        }
        if (bl && this.isElder()) {
            this.entityDropItem(new ItemStack(Blocks.sponge, 1, 1), 1.0f);
        }
    }

    @Override
    protected void addRandomDrop() {
        ItemStack itemStack = WeightedRandom.getRandomItem(this.rand, EntityFishHook.func_174855_j()).getItemStack(this.rand);
        this.entityDropItem(itemStack, 1.0f);
    }

    @Override
    protected boolean isValidLightLevel() {
        return true;
    }

    @Override
    public boolean isNotColliding() {
        return this.worldObj.checkNoEntityCollision(this.getEntityBoundingBox(), this) && this.worldObj.getCollidingBoundingBoxes(this, this.getEntityBoundingBox()).isEmpty();
    }

    @Override
    public boolean getCanSpawnHere() {
        return (this.rand.nextInt(20) == 0 || !this.worldObj.canBlockSeeSky(new BlockPos(this))) && super.getCanSpawnHere();
    }

    @Override
    public boolean attackEntityFrom(DamageSource damageSource2, float f) {
        DamageSource damageSource2;
        if (!this.func_175472_n() && !damageSource2.isMagicDamage() && damageSource2.getSourceOfDamage() instanceof EntityLivingBase) {
            EntityLivingBase entityLivingBase = (EntityLivingBase)damageSource2.getSourceOfDamage();
            if (!damageSource2.isExplosion()) {
                entityLivingBase.attackEntityFrom(DamageSource.causeThornsDamage(this), 2.0f);
                entityLivingBase.playSound("damage.thorns", 0.5f, 1.0f);
            }
        }
        this.wander.makeUpdate();
        return super.attackEntityFrom(damageSource2, f);
    }

    @Override
    public int getVerticalFaceSpeed() {
        return 180;
    }

    @Override
    public void moveEntityWithHeading(float f, float f2) {
        if (this.isServerWorld()) {
            if (this.isInWater()) {
                this.moveFlying(f, f2, 0.1f);
                this.moveEntity(this.motionX, this.motionY, this.motionZ);
                this.motionX *= (double)0.9f;
                this.motionY *= (double)0.9f;
                this.motionZ *= (double)0.9f;
                if (!this.func_175472_n() && this.getAttackTarget() == null) {
                    this.motionY -= 0.005;
                }
            } else {
                super.moveEntityWithHeading(f, f2);
            }
        } else {
            super.moveEntityWithHeading(f, f2);
        }
    }

    static class GuardianMoveHelper
    extends EntityMoveHelper {
        private EntityGuardian entityGuardian;

        public GuardianMoveHelper(EntityGuardian entityGuardian) {
            super(entityGuardian);
            this.entityGuardian = entityGuardian;
        }

        @Override
        public void onUpdateMoveHelper() {
            if (!this.update || this.entityGuardian.getNavigator().noPath()) {
                this.entityGuardian.setAIMoveSpeed(0.0f);
                this.entityGuardian.func_175476_l(false);
                return;
            }
            double d = this.posX - this.entityGuardian.posX;
            \u2603 = this.posY - this.entityGuardian.posY;
            \u2603 = this.posZ - this.entityGuardian.posZ;
            \u2603 = d * d + \u2603 * \u2603 + \u2603 * \u2603;
            \u2603 = MathHelper.sqrt_double(\u2603);
            \u2603 /= \u2603;
            float \u26032 = (float)(MathHelper.atan2(\u2603, d) * 180.0 / 3.1415927410125732) - 90.0f;
            this.entityGuardian.renderYawOffset = this.entityGuardian.rotationYaw = this.limitAngle(this.entityGuardian.rotationYaw, \u26032, 30.0f);
            float \u26033 = (float)(this.speed * this.entityGuardian.getEntityAttribute(SharedMonsterAttributes.movementSpeed).getAttributeValue());
            this.entityGuardian.setAIMoveSpeed(this.entityGuardian.getAIMoveSpeed() + (\u26033 - this.entityGuardian.getAIMoveSpeed()) * 0.125f);
            \u2603 = Math.sin((double)(this.entityGuardian.ticksExisted + this.entityGuardian.getEntityId()) * 0.5) * 0.05;
            \u2603 = Math.cos(this.entityGuardian.rotationYaw * (float)Math.PI / 180.0f);
            \u2603 = Math.sin(this.entityGuardian.rotationYaw * (float)Math.PI / 180.0f);
            this.entityGuardian.motionX += \u2603 * \u2603;
            this.entityGuardian.motionZ += \u2603 * \u2603;
            \u2603 = Math.sin((double)(this.entityGuardian.ticksExisted + this.entityGuardian.getEntityId()) * 0.75) * 0.05;
            this.entityGuardian.motionY += \u2603 * (\u2603 + \u2603) * 0.25;
            this.entityGuardian.motionY += (double)this.entityGuardian.getAIMoveSpeed() * \u2603 * 0.1;
            EntityLookHelper \u26034 = this.entityGuardian.getLookHelper();
            \u2603 = this.entityGuardian.posX + d / \u2603 * 2.0;
            \u2603 = (double)this.entityGuardian.getEyeHeight() + this.entityGuardian.posY + \u2603 / \u2603 * 1.0;
            \u2603 = this.entityGuardian.posZ + \u2603 / \u2603 * 2.0;
            \u2603 = \u26034.getLookPosX();
            \u2603 = \u26034.getLookPosY();
            \u2603 = \u26034.getLookPosZ();
            if (!\u26034.getIsLooking()) {
                \u2603 = \u2603;
                \u2603 = \u2603;
                \u2603 = \u2603;
            }
            this.entityGuardian.getLookHelper().setLookPosition(\u2603 + (\u2603 - \u2603) * 0.125, \u2603 + (\u2603 - \u2603) * 0.125, \u2603 + (\u2603 - \u2603) * 0.125, 10.0f, 40.0f);
            this.entityGuardian.func_175476_l(true);
        }
    }

    static class AIGuardianAttack
    extends EntityAIBase {
        private EntityGuardian theEntity;
        private int tickCounter;

        public AIGuardianAttack(EntityGuardian entityGuardian) {
            this.theEntity = entityGuardian;
            this.setMutexBits(3);
        }

        @Override
        public boolean shouldExecute() {
            EntityLivingBase entityLivingBase = this.theEntity.getAttackTarget();
            return entityLivingBase != null && entityLivingBase.isEntityAlive();
        }

        @Override
        public boolean continueExecuting() {
            return super.continueExecuting() && (this.theEntity.isElder() || this.theEntity.getDistanceSqToEntity(this.theEntity.getAttackTarget()) > 9.0);
        }

        @Override
        public void startExecuting() {
            this.tickCounter = -10;
            this.theEntity.getNavigator().clearPathEntity();
            this.theEntity.getLookHelper().setLookPositionWithEntity(this.theEntity.getAttackTarget(), 90.0f, 90.0f);
            this.theEntity.isAirBorne = true;
        }

        @Override
        public void resetTask() {
            this.theEntity.setTargetedEntity(0);
            this.theEntity.setAttackTarget(null);
            this.theEntity.wander.makeUpdate();
        }

        @Override
        public void updateTask() {
            EntityLivingBase entityLivingBase = this.theEntity.getAttackTarget();
            this.theEntity.getNavigator().clearPathEntity();
            this.theEntity.getLookHelper().setLookPositionWithEntity(entityLivingBase, 90.0f, 90.0f);
            if (!this.theEntity.canEntityBeSeen(entityLivingBase)) {
                this.theEntity.setAttackTarget(null);
                return;
            }
            ++this.tickCounter;
            if (this.tickCounter == 0) {
                this.theEntity.setTargetedEntity(this.theEntity.getAttackTarget().getEntityId());
                this.theEntity.worldObj.setEntityState(this.theEntity, (byte)21);
            } else if (this.tickCounter >= this.theEntity.func_175464_ck()) {
                float f = 1.0f;
                if (this.theEntity.worldObj.getDifficulty() == EnumDifficulty.HARD) {
                    f += 2.0f;
                }
                if (this.theEntity.isElder()) {
                    f += 2.0f;
                }
                entityLivingBase.attackEntityFrom(DamageSource.causeIndirectMagicDamage(this.theEntity, this.theEntity), f);
                entityLivingBase.attackEntityFrom(DamageSource.causeMobDamage(this.theEntity), (float)this.theEntity.getEntityAttribute(SharedMonsterAttributes.attackDamage).getAttributeValue());
                this.theEntity.setAttackTarget(null);
            } else if (this.tickCounter < 60 || this.tickCounter % 20 == 0) {
                // empty if block
            }
            super.updateTask();
        }
    }

    static class GuardianTargetSelector
    implements Predicate<EntityLivingBase> {
        private EntityGuardian parentEntity;

        public GuardianTargetSelector(EntityGuardian entityGuardian) {
            this.parentEntity = entityGuardian;
        }

        public boolean apply(EntityLivingBase entityLivingBase) {
            return (entityLivingBase instanceof EntityPlayer || entityLivingBase instanceof EntitySquid) && entityLivingBase.getDistanceSqToEntity(this.parentEntity) > 9.0;
        }

        public /* synthetic */ boolean apply(Object object) {
            return this.apply((EntityLivingBase)object);
        }
    }
}

