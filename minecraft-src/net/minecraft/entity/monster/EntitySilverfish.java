/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.entity.monster;

import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.block.BlockSilverfish;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.EntityCreature;
import net.minecraft.entity.EnumCreatureAttribute;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.EntityAIAttackOnCollide;
import net.minecraft.entity.ai.EntityAIBase;
import net.minecraft.entity.ai.EntityAIHurtByTarget;
import net.minecraft.entity.ai.EntityAINearestAttackableTarget;
import net.minecraft.entity.ai.EntityAISwimming;
import net.minecraft.entity.ai.EntityAIWander;
import net.minecraft.entity.monster.EntityMob;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.item.Item;
import net.minecraft.util.BlockPos;
import net.minecraft.util.DamageSource;
import net.minecraft.util.EntityDamageSource;
import net.minecraft.util.EnumFacing;
import net.minecraft.world.World;

public class EntitySilverfish
extends EntityMob {
    private AISummonSilverfish summonSilverfish;

    public EntitySilverfish(World world) {
        super(world);
        this.setSize(0.4f, 0.3f);
        this.tasks.addTask(1, new EntityAISwimming(this));
        this.summonSilverfish = new AISummonSilverfish(this);
        this.tasks.addTask(3, this.summonSilverfish);
        this.tasks.addTask(4, new EntityAIAttackOnCollide(this, EntityPlayer.class, 1.0, false));
        this.tasks.addTask(5, new AIHideInStone(this));
        this.targetTasks.addTask(1, new EntityAIHurtByTarget((EntityCreature)this, true, new Class[0]));
        this.targetTasks.addTask(2, new EntityAINearestAttackableTarget<EntityPlayer>((EntityCreature)this, EntityPlayer.class, true));
    }

    @Override
    public double getYOffset() {
        return 0.2;
    }

    @Override
    public float getEyeHeight() {
        return 0.1f;
    }

    @Override
    protected void applyEntityAttributes() {
        super.applyEntityAttributes();
        this.getEntityAttribute(SharedMonsterAttributes.maxHealth).setBaseValue(8.0);
        this.getEntityAttribute(SharedMonsterAttributes.movementSpeed).setBaseValue(0.25);
        this.getEntityAttribute(SharedMonsterAttributes.attackDamage).setBaseValue(1.0);
    }

    @Override
    protected boolean canTriggerWalking() {
        return false;
    }

    @Override
    protected String getLivingSound() {
        return "mob.silverfish.say";
    }

    @Override
    protected String getHurtSound() {
        return "mob.silverfish.hit";
    }

    @Override
    protected String getDeathSound() {
        return "mob.silverfish.kill";
    }

    @Override
    public boolean attackEntityFrom(DamageSource damageSource, float f) {
        if (this.isEntityInvulnerable(damageSource)) {
            return false;
        }
        if (damageSource instanceof EntityDamageSource || damageSource == DamageSource.magic) {
            this.summonSilverfish.func_179462_f();
        }
        return super.attackEntityFrom(damageSource, f);
    }

    @Override
    protected void playStepSound(BlockPos blockPos, Block block) {
        this.playSound("mob.silverfish.step", 0.15f, 1.0f);
    }

    @Override
    protected Item getDropItem() {
        return null;
    }

    @Override
    public void onUpdate() {
        this.renderYawOffset = this.rotationYaw;
        super.onUpdate();
    }

    @Override
    public float getBlockPathWeight(BlockPos blockPos) {
        if (this.worldObj.getBlockState(blockPos.down()).getBlock() == Blocks.stone) {
            return 10.0f;
        }
        return super.getBlockPathWeight(blockPos);
    }

    @Override
    protected boolean isValidLightLevel() {
        return true;
    }

    @Override
    public boolean getCanSpawnHere() {
        if (super.getCanSpawnHere()) {
            EntityPlayer entityPlayer = this.worldObj.getClosestPlayerToEntity(this, 5.0);
            return entityPlayer == null;
        }
        return false;
    }

    @Override
    public EnumCreatureAttribute getCreatureAttribute() {
        return EnumCreatureAttribute.ARTHROPOD;
    }

    static class AIHideInStone
    extends EntityAIWander {
        private final EntitySilverfish silverfish;
        private EnumFacing facing;
        private boolean field_179484_c;

        public AIHideInStone(EntitySilverfish entitySilverfish) {
            super(entitySilverfish, 1.0, 10);
            this.silverfish = entitySilverfish;
            this.setMutexBits(1);
        }

        @Override
        public boolean shouldExecute() {
            if (this.silverfish.getAttackTarget() != null) {
                return false;
            }
            if (!this.silverfish.getNavigator().noPath()) {
                return false;
            }
            Random random = this.silverfish.getRNG();
            if (random.nextInt(10) == 0) {
                this.facing = EnumFacing.random(random);
                BlockPos blockPos = new BlockPos(this.silverfish.posX, this.silverfish.posY + 0.5, this.silverfish.posZ).offset(this.facing);
                IBlockState \u26032 = this.silverfish.worldObj.getBlockState(blockPos);
                if (BlockSilverfish.canContainSilverfish(\u26032)) {
                    this.field_179484_c = true;
                    return true;
                }
            }
            this.field_179484_c = false;
            return super.shouldExecute();
        }

        @Override
        public boolean continueExecuting() {
            if (this.field_179484_c) {
                return false;
            }
            return super.continueExecuting();
        }

        @Override
        public void startExecuting() {
            if (!this.field_179484_c) {
                super.startExecuting();
                return;
            }
            World world = this.silverfish.worldObj;
            BlockPos \u26032 = new BlockPos(this.silverfish.posX, this.silverfish.posY + 0.5, this.silverfish.posZ).offset(this.facing);
            IBlockState \u26033 = world.getBlockState(\u26032);
            if (BlockSilverfish.canContainSilverfish(\u26033)) {
                world.setBlockState(\u26032, Blocks.monster_egg.getDefaultState().withProperty(BlockSilverfish.VARIANT, BlockSilverfish.EnumType.forModelBlock(\u26033)), 3);
                this.silverfish.spawnExplosionParticle();
                this.silverfish.setDead();
            }
        }
    }

    static class AISummonSilverfish
    extends EntityAIBase {
        private EntitySilverfish silverfish;
        private int field_179463_b;

        public AISummonSilverfish(EntitySilverfish entitySilverfish) {
            this.silverfish = entitySilverfish;
        }

        public void func_179462_f() {
            if (this.field_179463_b == 0) {
                this.field_179463_b = 20;
            }
        }

        @Override
        public boolean shouldExecute() {
            return this.field_179463_b > 0;
        }

        @Override
        public void updateTask() {
            --this.field_179463_b;
            if (this.field_179463_b <= 0) {
                World world = this.silverfish.worldObj;
                Random \u26032 = this.silverfish.getRNG();
                BlockPos \u26033 = new BlockPos(this.silverfish);
                int \u26034 = 0;
                block0: while (\u26034 <= 5 && \u26034 >= -5) {
                    int n = 0;
                    while (n <= 10 && n >= -10) {
                        \u26036 = 0;
                        while (\u26036 <= 10 && \u26036 >= -10) {
                            BlockPos blockPos = \u26033.add(n, \u26034, \u26036);
                            IBlockState \u26035 = world.getBlockState(blockPos);
                            if (\u26035.getBlock() == Blocks.monster_egg) {
                                if (world.getGameRules().getBoolean("mobGriefing")) {
                                    world.destroyBlock(blockPos, true);
                                } else {
                                    world.setBlockState(blockPos, \u26035.getValue(BlockSilverfish.VARIANT).getModelBlock(), 3);
                                }
                                if (\u26032.nextBoolean()) break block0;
                            }
                            int \u26036 = \u26036 <= 0 ? 1 - \u26036 : 0 - \u26036;
                        }
                        n = n <= 0 ? 1 - n : 0 - n;
                    }
                    \u26034 = \u26034 <= 0 ? 1 - \u26034 : 0 - \u26034;
                }
            }
        }
    }
}

