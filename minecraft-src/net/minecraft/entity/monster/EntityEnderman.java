/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.google.common.base.Predicate
 *  com.google.common.collect.Sets
 */
package net.minecraft.entity.monster;

import com.google.common.base.Predicate;
import com.google.common.collect.Sets;
import java.util.Collections;
import java.util.List;
import java.util.Random;
import java.util.Set;
import java.util.UUID;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityCreature;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.EntityAIAttackOnCollide;
import net.minecraft.entity.ai.EntityAIBase;
import net.minecraft.entity.ai.EntityAIHurtByTarget;
import net.minecraft.entity.ai.EntityAILookIdle;
import net.minecraft.entity.ai.EntityAINearestAttackableTarget;
import net.minecraft.entity.ai.EntityAISwimming;
import net.minecraft.entity.ai.EntityAIWander;
import net.minecraft.entity.ai.EntityAIWatchClosest;
import net.minecraft.entity.ai.attributes.AttributeModifier;
import net.minecraft.entity.ai.attributes.IAttributeInstance;
import net.minecraft.entity.monster.EntityEndermite;
import net.minecraft.entity.monster.EntityMob;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.BlockPos;
import net.minecraft.util.DamageSource;
import net.minecraft.util.EntityDamageSource;
import net.minecraft.util.EntityDamageSourceIndirect;
import net.minecraft.util.EnumParticleTypes;
import net.minecraft.util.MathHelper;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;

public class EntityEnderman
extends EntityMob {
    private static final UUID attackingSpeedBoostModifierUUID = UUID.fromString("020E0DFB-87AE-4653-9556-831010E291A0");
    private static final AttributeModifier attackingSpeedBoostModifier = new AttributeModifier(attackingSpeedBoostModifierUUID, "Attacking speed boost", 0.15f, 0).setSaved(false);
    private static final Set<Block> carriableBlocks = Sets.newIdentityHashSet();
    private boolean isAggressive;

    public EntityEnderman(World world) {
        super(world);
        this.setSize(0.6f, 2.9f);
        this.stepHeight = 1.0f;
        this.tasks.addTask(0, new EntityAISwimming(this));
        this.tasks.addTask(2, new EntityAIAttackOnCollide(this, 1.0, false));
        this.tasks.addTask(7, new EntityAIWander(this, 1.0));
        this.tasks.addTask(8, new EntityAIWatchClosest(this, EntityPlayer.class, 8.0f));
        this.tasks.addTask(8, new EntityAILookIdle(this));
        this.tasks.addTask(10, new AIPlaceBlock(this));
        this.tasks.addTask(11, new AITakeBlock(this));
        this.targetTasks.addTask(1, new EntityAIHurtByTarget((EntityCreature)this, false, new Class[0]));
        this.targetTasks.addTask(2, new AIFindPlayer(this));
        this.targetTasks.addTask(3, new EntityAINearestAttackableTarget<EntityEndermite>(this, EntityEndermite.class, 10, true, false, new Predicate<EntityEndermite>(){

            public boolean apply(EntityEndermite entityEndermite) {
                return entityEndermite.isSpawnedByPlayer();
            }

            public /* synthetic */ boolean apply(Object object) {
                return this.apply((EntityEndermite)object);
            }
        }));
    }

    @Override
    protected void applyEntityAttributes() {
        super.applyEntityAttributes();
        this.getEntityAttribute(SharedMonsterAttributes.maxHealth).setBaseValue(40.0);
        this.getEntityAttribute(SharedMonsterAttributes.movementSpeed).setBaseValue(0.3f);
        this.getEntityAttribute(SharedMonsterAttributes.attackDamage).setBaseValue(7.0);
        this.getEntityAttribute(SharedMonsterAttributes.followRange).setBaseValue(64.0);
    }

    @Override
    protected void entityInit() {
        super.entityInit();
        this.dataWatcher.addObject(16, new Short(0));
        this.dataWatcher.addObject(17, new Byte(0));
        this.dataWatcher.addObject(18, new Byte(0));
    }

    @Override
    public void writeEntityToNBT(NBTTagCompound nBTTagCompound) {
        super.writeEntityToNBT(nBTTagCompound);
        IBlockState iBlockState = this.getHeldBlockState();
        nBTTagCompound.setShort("carried", (short)Block.getIdFromBlock(iBlockState.getBlock()));
        nBTTagCompound.setShort("carriedData", (short)iBlockState.getBlock().getMetaFromState(iBlockState));
    }

    @Override
    public void readEntityFromNBT(NBTTagCompound nBTTagCompound) {
        super.readEntityFromNBT(nBTTagCompound);
        IBlockState iBlockState = nBTTagCompound.hasKey("carried", 8) ? Block.getBlockFromName(nBTTagCompound.getString("carried")).getStateFromMeta(nBTTagCompound.getShort("carriedData") & 0xFFFF) : Block.getBlockById(nBTTagCompound.getShort("carried")).getStateFromMeta(nBTTagCompound.getShort("carriedData") & 0xFFFF);
        this.setHeldBlockState(iBlockState);
    }

    private boolean shouldAttackPlayer(EntityPlayer entityPlayer) {
        ItemStack itemStack = entityPlayer.inventory.armorInventory[3];
        if (itemStack != null && itemStack.getItem() == Item.getItemFromBlock(Blocks.pumpkin)) {
            return false;
        }
        Vec3 \u26032 = entityPlayer.getLook(1.0f).normalize();
        Vec3 \u26033 = new Vec3(this.posX - entityPlayer.posX, this.getEntityBoundingBox().minY + (double)(this.height / 2.0f) - (entityPlayer.posY + (double)entityPlayer.getEyeHeight()), this.posZ - entityPlayer.posZ);
        double \u26034 = \u26033.lengthVector();
        double \u26035 = \u26032.dotProduct(\u26033 = \u26033.normalize());
        if (\u26035 > 1.0 - 0.025 / \u26034) {
            return entityPlayer.canEntityBeSeen(this);
        }
        return false;
    }

    @Override
    public float getEyeHeight() {
        return 2.55f;
    }

    @Override
    public void onLivingUpdate() {
        if (this.worldObj.isRemote) {
            for (int i = 0; i < 2; ++i) {
                this.worldObj.spawnParticle(EnumParticleTypes.PORTAL, this.posX + (this.rand.nextDouble() - 0.5) * (double)this.width, this.posY + this.rand.nextDouble() * (double)this.height - 0.25, this.posZ + (this.rand.nextDouble() - 0.5) * (double)this.width, (this.rand.nextDouble() - 0.5) * 2.0, -this.rand.nextDouble(), (this.rand.nextDouble() - 0.5) * 2.0, new int[0]);
            }
        }
        this.isJumping = false;
        super.onLivingUpdate();
    }

    @Override
    protected void updateAITasks() {
        float f;
        if (this.isWet()) {
            this.attackEntityFrom(DamageSource.drown, 1.0f);
        }
        if (this.isScreaming() && !this.isAggressive && this.rand.nextInt(100) == 0) {
            this.setScreaming(false);
        }
        if (this.worldObj.isDaytime() && (f = this.getBrightness(1.0f)) > 0.5f && this.worldObj.canSeeSky(new BlockPos(this)) && this.rand.nextFloat() * 30.0f < (f - 0.4f) * 2.0f) {
            this.setAttackTarget(null);
            this.setScreaming(false);
            this.isAggressive = false;
            this.teleportRandomly();
        }
        super.updateAITasks();
    }

    protected boolean teleportRandomly() {
        double d = this.posX + (this.rand.nextDouble() - 0.5) * 64.0;
        \u2603 = this.posY + (double)(this.rand.nextInt(64) - 32);
        \u2603 = this.posZ + (this.rand.nextDouble() - 0.5) * 64.0;
        return this.teleportTo(d, \u2603, \u2603);
    }

    protected boolean teleportToEntity(Entity entity) {
        Vec3 vec3 = new Vec3(this.posX - entity.posX, this.getEntityBoundingBox().minY + (double)(this.height / 2.0f) - entity.posY + (double)entity.getEyeHeight(), this.posZ - entity.posZ);
        vec3 = vec3.normalize();
        double \u26032 = 16.0;
        double \u26033 = this.posX + (this.rand.nextDouble() - 0.5) * 8.0 - vec3.xCoord * \u26032;
        double \u26034 = this.posY + (double)(this.rand.nextInt(16) - 8) - vec3.yCoord * \u26032;
        double \u26035 = this.posZ + (this.rand.nextDouble() - 0.5) * 8.0 - vec3.zCoord * \u26032;
        return this.teleportTo(\u26033, \u26034, \u26035);
    }

    protected boolean teleportTo(double d, double d2, double d3) {
        int n;
        \u2603 = this.posX;
        \u2603 = this.posY;
        \u2603 = this.posZ;
        this.posX = d;
        this.posY = d2;
        this.posZ = d3;
        boolean bl = false;
        BlockPos \u26032 = new BlockPos(this.posX, this.posY, this.posZ);
        if (this.worldObj.isBlockLoaded(\u26032)) {
            n = 0;
            while (n == 0 && \u26032.getY() > 0) {
                BlockPos blockPos = \u26032.down();
                Block \u26033 = this.worldObj.getBlockState(blockPos).getBlock();
                if (\u26033.getMaterial().blocksMovement()) {
                    n = 1;
                    continue;
                }
                this.posY -= 1.0;
                \u26032 = blockPos;
            }
            if (n != 0) {
                super.setPositionAndUpdate(this.posX, this.posY, this.posZ);
                if (this.worldObj.getCollidingBoundingBoxes(this, this.getEntityBoundingBox()).isEmpty() && !this.worldObj.isAnyLiquid(this.getEntityBoundingBox())) {
                    bl = true;
                }
            }
        }
        if (bl) {
            n = 128;
            for (\u2603 = 0; \u2603 < n; ++\u2603) {
                double d4 = (double)\u2603 / ((double)n - 1.0);
                float \u26034 = (this.rand.nextFloat() - 0.5f) * 0.2f;
                float \u26035 = (this.rand.nextFloat() - 0.5f) * 0.2f;
                float \u26036 = (this.rand.nextFloat() - 0.5f) * 0.2f;
                \u2603 = \u2603 + (this.posX - \u2603) * d4 + (this.rand.nextDouble() - 0.5) * (double)this.width * 2.0;
                \u2603 = \u2603 + (this.posY - \u2603) * d4 + this.rand.nextDouble() * (double)this.height;
                \u2603 = \u2603 + (this.posZ - \u2603) * d4 + (this.rand.nextDouble() - 0.5) * (double)this.width * 2.0;
                this.worldObj.spawnParticle(EnumParticleTypes.PORTAL, \u2603, \u2603, \u2603, (double)\u26034, (double)\u26035, (double)\u26036, new int[0]);
            }
            this.worldObj.playSoundEffect(\u2603, \u2603, \u2603, "mob.endermen.portal", 1.0f, 1.0f);
            this.playSound("mob.endermen.portal", 1.0f, 1.0f);
            return true;
        }
        this.setPosition(\u2603, \u2603, \u2603);
        return false;
    }

    @Override
    protected String getLivingSound() {
        return this.isScreaming() ? "mob.endermen.scream" : "mob.endermen.idle";
    }

    @Override
    protected String getHurtSound() {
        return "mob.endermen.hit";
    }

    @Override
    protected String getDeathSound() {
        return "mob.endermen.death";
    }

    @Override
    protected Item getDropItem() {
        return Items.ender_pearl;
    }

    @Override
    protected void dropFewItems(boolean bl, int n) {
        Item item = this.getDropItem();
        if (item != null) {
            int n2 = this.rand.nextInt(2 + n);
            for (\u2603 = 0; \u2603 < n2; ++\u2603) {
                this.dropItem(item, 1);
            }
        }
    }

    public void setHeldBlockState(IBlockState iBlockState) {
        this.dataWatcher.updateObject(16, (short)(Block.getStateId(iBlockState) & 0xFFFF));
    }

    public IBlockState getHeldBlockState() {
        return Block.getStateById(this.dataWatcher.getWatchableObjectShort(16) & 0xFFFF);
    }

    @Override
    public boolean attackEntityFrom(DamageSource damageSource2, float f) {
        DamageSource damageSource2;
        if (this.isEntityInvulnerable(damageSource2)) {
            return false;
        }
        if (damageSource2.getEntity() == null || !(damageSource2.getEntity() instanceof EntityEndermite)) {
            if (!this.worldObj.isRemote) {
                this.setScreaming(true);
            }
            if (damageSource2 instanceof EntityDamageSource && damageSource2.getEntity() instanceof EntityPlayer) {
                if (damageSource2.getEntity() instanceof EntityPlayerMP && ((EntityPlayerMP)damageSource2.getEntity()).theItemInWorldManager.isCreative()) {
                    this.setScreaming(false);
                } else {
                    this.isAggressive = true;
                }
            }
            if (damageSource2 instanceof EntityDamageSourceIndirect) {
                this.isAggressive = false;
                for (int i = 0; i < 64; ++i) {
                    if (!this.teleportRandomly()) continue;
                    return true;
                }
                return false;
            }
        }
        boolean \u26032 = super.attackEntityFrom(damageSource2, f);
        if (damageSource2.isUnblockable() && this.rand.nextInt(10) != 0) {
            this.teleportRandomly();
        }
        return \u26032;
    }

    public boolean isScreaming() {
        return this.dataWatcher.getWatchableObjectByte(18) > 0;
    }

    public void setScreaming(boolean bl) {
        this.dataWatcher.updateObject(18, (byte)(bl ? (char)'\u0001' : '\u0000'));
    }

    static {
        carriableBlocks.add(Blocks.grass);
        carriableBlocks.add(Blocks.dirt);
        carriableBlocks.add(Blocks.sand);
        carriableBlocks.add(Blocks.gravel);
        carriableBlocks.add(Blocks.yellow_flower);
        carriableBlocks.add(Blocks.red_flower);
        carriableBlocks.add(Blocks.brown_mushroom);
        carriableBlocks.add(Blocks.red_mushroom);
        carriableBlocks.add(Blocks.tnt);
        carriableBlocks.add(Blocks.cactus);
        carriableBlocks.add(Blocks.clay);
        carriableBlocks.add(Blocks.pumpkin);
        carriableBlocks.add(Blocks.melon_block);
        carriableBlocks.add(Blocks.mycelium);
    }

    static class AITakeBlock
    extends EntityAIBase {
        private EntityEnderman enderman;

        public AITakeBlock(EntityEnderman entityEnderman) {
            this.enderman = entityEnderman;
        }

        @Override
        public boolean shouldExecute() {
            if (!this.enderman.worldObj.getGameRules().getBoolean("mobGriefing")) {
                return false;
            }
            if (this.enderman.getHeldBlockState().getBlock().getMaterial() != Material.air) {
                return false;
            }
            return this.enderman.getRNG().nextInt(20) == 0;
        }

        @Override
        public void updateTask() {
            Random random = this.enderman.getRNG();
            World \u26032 = this.enderman.worldObj;
            int \u26033 = MathHelper.floor_double(this.enderman.posX - 2.0 + random.nextDouble() * 4.0);
            int \u26034 = MathHelper.floor_double(this.enderman.posY + random.nextDouble() * 3.0);
            int \u26035 = MathHelper.floor_double(this.enderman.posZ - 2.0 + random.nextDouble() * 4.0);
            BlockPos \u26036 = new BlockPos(\u26033, \u26034, \u26035);
            IBlockState \u26037 = \u26032.getBlockState(\u26036);
            Block \u26038 = \u26037.getBlock();
            if (carriableBlocks.contains(\u26038)) {
                this.enderman.setHeldBlockState(\u26037);
                \u26032.setBlockState(\u26036, Blocks.air.getDefaultState());
            }
        }
    }

    static class AIPlaceBlock
    extends EntityAIBase {
        private EntityEnderman enderman;

        public AIPlaceBlock(EntityEnderman entityEnderman) {
            this.enderman = entityEnderman;
        }

        @Override
        public boolean shouldExecute() {
            if (!this.enderman.worldObj.getGameRules().getBoolean("mobGriefing")) {
                return false;
            }
            if (this.enderman.getHeldBlockState().getBlock().getMaterial() == Material.air) {
                return false;
            }
            return this.enderman.getRNG().nextInt(2000) == 0;
        }

        @Override
        public void updateTask() {
            Random random = this.enderman.getRNG();
            World \u26032 = this.enderman.worldObj;
            int \u26033 = MathHelper.floor_double(this.enderman.posX - 1.0 + random.nextDouble() * 2.0);
            int \u26034 = MathHelper.floor_double(this.enderman.posY + random.nextDouble() * 2.0);
            int \u26035 = MathHelper.floor_double(this.enderman.posZ - 1.0 + random.nextDouble() * 2.0);
            BlockPos \u26036 = new BlockPos(\u26033, \u26034, \u26035);
            Block \u26037 = \u26032.getBlockState(\u26036).getBlock();
            Block \u26038 = \u26032.getBlockState(\u26036.down()).getBlock();
            if (this.func_179474_a(\u26032, \u26036, this.enderman.getHeldBlockState().getBlock(), \u26037, \u26038)) {
                \u26032.setBlockState(\u26036, this.enderman.getHeldBlockState(), 3);
                this.enderman.setHeldBlockState(Blocks.air.getDefaultState());
            }
        }

        private boolean func_179474_a(World world, BlockPos blockPos, Block block, Block block2, Block block3) {
            if (!block.canPlaceBlockAt(world, blockPos)) {
                return false;
            }
            if (block2.getMaterial() != Material.air) {
                return false;
            }
            if (block3.getMaterial() == Material.air) {
                return false;
            }
            return block3.isFullCube();
        }
    }

    static class AIFindPlayer
    extends EntityAINearestAttackableTarget {
        private EntityPlayer player;
        private int field_179450_h;
        private int field_179451_i;
        private EntityEnderman enderman;

        public AIFindPlayer(EntityEnderman entityEnderman) {
            super((EntityCreature)entityEnderman, EntityPlayer.class, true);
            this.enderman = entityEnderman;
        }

        @Override
        public boolean shouldExecute() {
            double d = this.getTargetDistance();
            List<EntityPlayer> \u26032 = this.taskOwner.worldObj.getEntitiesWithinAABB(EntityPlayer.class, this.taskOwner.getEntityBoundingBox().expand(d, 4.0, d), this.targetEntitySelector);
            Collections.sort(\u26032, this.theNearestAttackableTargetSorter);
            if (\u26032.isEmpty()) {
                return false;
            }
            this.player = \u26032.get(0);
            return true;
        }

        @Override
        public void startExecuting() {
            this.field_179450_h = 5;
            this.field_179451_i = 0;
        }

        @Override
        public void resetTask() {
            this.player = null;
            this.enderman.setScreaming(false);
            IAttributeInstance iAttributeInstance = this.enderman.getEntityAttribute(SharedMonsterAttributes.movementSpeed);
            iAttributeInstance.removeModifier(attackingSpeedBoostModifier);
            super.resetTask();
        }

        @Override
        public boolean continueExecuting() {
            if (this.player != null) {
                if (!this.enderman.shouldAttackPlayer(this.player)) {
                    return false;
                }
                this.enderman.isAggressive = true;
                this.enderman.faceEntity(this.player, 10.0f, 10.0f);
                return true;
            }
            return super.continueExecuting();
        }

        @Override
        public void updateTask() {
            if (this.player != null) {
                if (--this.field_179450_h <= 0) {
                    this.targetEntity = this.player;
                    this.player = null;
                    super.startExecuting();
                    this.enderman.playSound("mob.endermen.stare", 1.0f, 1.0f);
                    this.enderman.setScreaming(true);
                    IAttributeInstance iAttributeInstance = this.enderman.getEntityAttribute(SharedMonsterAttributes.movementSpeed);
                    iAttributeInstance.applyModifier(attackingSpeedBoostModifier);
                }
            } else {
                if (this.targetEntity != null) {
                    if (this.targetEntity instanceof EntityPlayer && this.enderman.shouldAttackPlayer((EntityPlayer)this.targetEntity)) {
                        if (this.targetEntity.getDistanceSqToEntity(this.enderman) < 16.0) {
                            this.enderman.teleportRandomly();
                        }
                        this.field_179451_i = 0;
                    } else if (this.targetEntity.getDistanceSqToEntity(this.enderman) > 256.0 && this.field_179451_i++ >= 30 && this.enderman.teleportToEntity(this.targetEntity)) {
                        this.field_179451_i = 0;
                    }
                }
                super.updateTask();
            }
        }
    }
}

