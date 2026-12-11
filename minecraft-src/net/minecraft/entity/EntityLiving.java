/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.entity;

import java.util.List;
import java.util.UUID;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityBodyHelper;
import net.minecraft.entity.EntityHanging;
import net.minecraft.entity.EntityLeashKnot;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.IEntityLivingData;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.EntityAITasks;
import net.minecraft.entity.ai.EntityJumpHelper;
import net.minecraft.entity.ai.EntityLookHelper;
import net.minecraft.entity.ai.EntityMoveHelper;
import net.minecraft.entity.ai.EntitySenses;
import net.minecraft.entity.ai.attributes.AttributeModifier;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.monster.EntityGhast;
import net.minecraft.entity.monster.IMob;
import net.minecraft.entity.passive.EntityTameable;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemArmor;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemBow;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemSword;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagFloat;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.network.play.server.S1BPacketEntityAttach;
import net.minecraft.pathfinding.PathNavigate;
import net.minecraft.pathfinding.PathNavigateGround;
import net.minecraft.stats.AchievementList;
import net.minecraft.util.BlockPos;
import net.minecraft.util.EnumParticleTypes;
import net.minecraft.util.MathHelper;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.EnumDifficulty;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;

public abstract class EntityLiving
extends EntityLivingBase {
    public int livingSoundTime;
    protected int experienceValue;
    private EntityLookHelper lookHelper;
    protected EntityMoveHelper moveHelper;
    protected EntityJumpHelper jumpHelper;
    private EntityBodyHelper bodyHelper;
    protected PathNavigate navigator;
    protected final EntityAITasks tasks;
    protected final EntityAITasks targetTasks;
    private EntityLivingBase attackTarget;
    private EntitySenses senses;
    private ItemStack[] equipment = new ItemStack[5];
    protected float[] equipmentDropChances = new float[5];
    private boolean canPickUpLoot;
    private boolean persistenceRequired;
    private boolean isLeashed;
    private Entity leashedToEntity;
    private NBTTagCompound leashNBTTag;

    public EntityLiving(World world) {
        super(world);
        this.tasks = new EntityAITasks(world == null || world.theProfiler == null ? null : world.theProfiler);
        this.targetTasks = new EntityAITasks(world == null || world.theProfiler == null ? null : world.theProfiler);
        this.lookHelper = new EntityLookHelper(this);
        this.moveHelper = new EntityMoveHelper(this);
        this.jumpHelper = new EntityJumpHelper(this);
        this.bodyHelper = new EntityBodyHelper(this);
        this.navigator = this.getNewNavigator(world);
        this.senses = new EntitySenses(this);
        for (int i = 0; i < this.equipmentDropChances.length; ++i) {
            this.equipmentDropChances[i] = 0.085f;
        }
    }

    @Override
    protected void applyEntityAttributes() {
        super.applyEntityAttributes();
        this.getAttributeMap().registerAttribute(SharedMonsterAttributes.followRange).setBaseValue(16.0);
    }

    protected PathNavigate getNewNavigator(World world) {
        return new PathNavigateGround(this, world);
    }

    public EntityLookHelper getLookHelper() {
        return this.lookHelper;
    }

    public EntityMoveHelper getMoveHelper() {
        return this.moveHelper;
    }

    public EntityJumpHelper getJumpHelper() {
        return this.jumpHelper;
    }

    public PathNavigate getNavigator() {
        return this.navigator;
    }

    public EntitySenses getEntitySenses() {
        return this.senses;
    }

    public EntityLivingBase getAttackTarget() {
        return this.attackTarget;
    }

    public void setAttackTarget(EntityLivingBase entityLivingBase) {
        this.attackTarget = entityLivingBase;
    }

    public boolean canAttackClass(Class<? extends EntityLivingBase> clazz) {
        return clazz != EntityGhast.class;
    }

    public void eatGrassBonus() {
    }

    @Override
    protected void entityInit() {
        super.entityInit();
        this.dataWatcher.addObject(15, (byte)0);
    }

    public int getTalkInterval() {
        return 80;
    }

    public void playLivingSound() {
        String string = this.getLivingSound();
        if (string != null) {
            this.playSound(string, this.getSoundVolume(), this.getSoundPitch());
        }
    }

    @Override
    public void onEntityUpdate() {
        super.onEntityUpdate();
        this.worldObj.theProfiler.startSection("mobBaseTick");
        if (this.isEntityAlive() && this.rand.nextInt(1000) < this.livingSoundTime++) {
            this.livingSoundTime = -this.getTalkInterval();
            this.playLivingSound();
        }
        this.worldObj.theProfiler.endSection();
    }

    @Override
    protected int getExperiencePoints(EntityPlayer entityPlayer) {
        if (this.experienceValue > 0) {
            int n = this.experienceValue;
            ItemStack[] \u26032 = this.getInventory();
            for (\u2603 = 0; \u2603 < \u26032.length; ++\u2603) {
                if (\u26032[\u2603] == null || !(this.equipmentDropChances[\u2603] <= 1.0f)) continue;
                n += 1 + this.rand.nextInt(3);
            }
            return n;
        }
        return this.experienceValue;
    }

    public void spawnExplosionParticle() {
        if (this.worldObj.isRemote) {
            for (int i = 0; i < 20; ++i) {
                double d = this.rand.nextGaussian() * 0.02;
                \u2603 = this.rand.nextGaussian() * 0.02;
                \u2603 = this.rand.nextGaussian() * 0.02;
                \u2603 = 10.0;
                this.worldObj.spawnParticle(EnumParticleTypes.EXPLOSION_NORMAL, this.posX + (double)(this.rand.nextFloat() * this.width * 2.0f) - (double)this.width - d * \u2603, this.posY + (double)(this.rand.nextFloat() * this.height) - \u2603 * \u2603, this.posZ + (double)(this.rand.nextFloat() * this.width * 2.0f) - (double)this.width - \u2603 * \u2603, d, \u2603, \u2603, new int[0]);
            }
        } else {
            this.worldObj.setEntityState(this, (byte)20);
        }
    }

    @Override
    public void handleStatusUpdate(byte by) {
        if (by == 20) {
            this.spawnExplosionParticle();
        } else {
            super.handleStatusUpdate(by);
        }
    }

    @Override
    public void onUpdate() {
        super.onUpdate();
        if (!this.worldObj.isRemote) {
            this.updateLeashedState();
        }
    }

    @Override
    protected float updateDistance(float f, float f2) {
        this.bodyHelper.updateRenderAngles();
        return f2;
    }

    protected String getLivingSound() {
        return null;
    }

    protected Item getDropItem() {
        return null;
    }

    @Override
    protected void dropFewItems(boolean bl, int n) {
        Item item = this.getDropItem();
        if (item != null) {
            int n2 = this.rand.nextInt(3);
            if (n > 0) {
                n2 += this.rand.nextInt(n + 1);
            }
            for (\u2603 = 0; \u2603 < n2; ++\u2603) {
                this.dropItem(item, 1);
            }
        }
    }

    @Override
    public void writeEntityToNBT(NBTTagCompound nBTTagCompound2) {
        NBTTagCompound nBTTagCompound2;
        super.writeEntityToNBT(nBTTagCompound2);
        nBTTagCompound2.setBoolean("CanPickUpLoot", this.canPickUpLoot());
        nBTTagCompound2.setBoolean("PersistenceRequired", this.persistenceRequired);
        NBTTagList nBTTagList = new NBTTagList();
        for (int i = 0; i < this.equipment.length; ++i) {
            NBTTagCompound nBTTagCompound3 = new NBTTagCompound();
            if (this.equipment[i] != null) {
                this.equipment[i].writeToNBT(nBTTagCompound3);
            }
            nBTTagList.appendTag(nBTTagCompound3);
        }
        nBTTagCompound2.setTag("Equipment", nBTTagList);
        NBTTagList \u26032 = new NBTTagList();
        for (int i = 0; i < this.equipmentDropChances.length; ++i) {
            \u26032.appendTag(new NBTTagFloat(this.equipmentDropChances[i]));
        }
        nBTTagCompound2.setTag("DropChances", \u26032);
        nBTTagCompound2.setBoolean("Leashed", this.isLeashed);
        if (this.leashedToEntity != null) {
            \u2603 = new NBTTagCompound();
            if (this.leashedToEntity instanceof EntityLivingBase) {
                \u2603.setLong("UUIDMost", this.leashedToEntity.getUniqueID().getMostSignificantBits());
                \u2603.setLong("UUIDLeast", this.leashedToEntity.getUniqueID().getLeastSignificantBits());
            } else if (this.leashedToEntity instanceof EntityHanging) {
                BlockPos blockPos = ((EntityHanging)this.leashedToEntity).getHangingPosition();
                \u2603.setInteger("X", blockPos.getX());
                \u2603.setInteger("Y", blockPos.getY());
                \u2603.setInteger("Z", blockPos.getZ());
            }
            nBTTagCompound2.setTag("Leash", \u2603);
        }
        if (this.isAIDisabled()) {
            nBTTagCompound2.setBoolean("NoAI", this.isAIDisabled());
        }
    }

    @Override
    public void readEntityFromNBT(NBTTagCompound nBTTagCompound2) {
        NBTTagCompound nBTTagCompound2;
        int n;
        NBTTagList nBTTagList;
        super.readEntityFromNBT(nBTTagCompound2);
        if (nBTTagCompound2.hasKey("CanPickUpLoot", 1)) {
            this.setCanPickUpLoot(nBTTagCompound2.getBoolean("CanPickUpLoot"));
        }
        this.persistenceRequired = nBTTagCompound2.getBoolean("PersistenceRequired");
        if (nBTTagCompound2.hasKey("Equipment", 9)) {
            nBTTagList = nBTTagCompound2.getTagList("Equipment", 10);
            for (n = 0; n < this.equipment.length; ++n) {
                this.equipment[n] = ItemStack.loadItemStackFromNBT(nBTTagList.getCompoundTagAt(n));
            }
        }
        if (nBTTagCompound2.hasKey("DropChances", 9)) {
            nBTTagList = nBTTagCompound2.getTagList("DropChances", 5);
            for (n = 0; n < nBTTagList.tagCount(); ++n) {
                this.equipmentDropChances[n] = nBTTagList.getFloatAt(n);
            }
        }
        this.isLeashed = nBTTagCompound2.getBoolean("Leashed");
        if (this.isLeashed && nBTTagCompound2.hasKey("Leash", 10)) {
            this.leashNBTTag = nBTTagCompound2.getCompoundTag("Leash");
        }
        this.setNoAI(nBTTagCompound2.getBoolean("NoAI"));
    }

    public void setMoveForward(float f) {
        this.moveForward = f;
    }

    @Override
    public void setAIMoveSpeed(float f) {
        super.setAIMoveSpeed(f);
        this.setMoveForward(f);
    }

    @Override
    public void onLivingUpdate() {
        super.onLivingUpdate();
        this.worldObj.theProfiler.startSection("looting");
        if (!this.worldObj.isRemote && this.canPickUpLoot() && !this.dead && this.worldObj.getGameRules().getBoolean("mobGriefing")) {
            List<EntityItem> list = this.worldObj.getEntitiesWithinAABB(EntityItem.class, this.getEntityBoundingBox().expand(1.0, 0.0, 1.0));
            for (EntityItem entityItem : list) {
                if (entityItem.isDead || entityItem.getEntityItem() == null || entityItem.cannotPickup()) continue;
                this.updateEquipmentIfNeeded(entityItem);
            }
        }
        this.worldObj.theProfiler.endSection();
    }

    protected void updateEquipmentIfNeeded(EntityItem entityItem) {
        ItemStack itemStack = entityItem.getEntityItem();
        int \u26032 = EntityLiving.getArmorPosition(itemStack);
        if (\u26032 > -1) {
            boolean \u26035 = true;
            ItemStack \u26033 = this.getEquipmentInSlot(\u26032);
            if (\u26033 != null) {
                if (\u26032 == 0) {
                    if (itemStack.getItem() instanceof ItemSword && !(\u26033.getItem() instanceof ItemSword)) {
                        \u26035 = true;
                    } else if (itemStack.getItem() instanceof ItemSword && \u26033.getItem() instanceof ItemSword) {
                        Object object = (ItemSword)itemStack.getItem();
                        ItemSword \u26034 = (ItemSword)\u26033.getItem();
                        \u26035 = ((ItemSword)object).getDamageVsEntity() == \u26034.getDamageVsEntity() ? itemStack.getMetadata() > \u26033.getMetadata() || itemStack.hasTagCompound() && !\u26033.hasTagCompound() : ((ItemSword)object).getDamageVsEntity() > \u26034.getDamageVsEntity();
                    } else {
                        \u26035 = itemStack.getItem() instanceof ItemBow && \u26033.getItem() instanceof ItemBow ? itemStack.hasTagCompound() && !\u26033.hasTagCompound() : false;
                    }
                } else if (itemStack.getItem() instanceof ItemArmor && !(\u26033.getItem() instanceof ItemArmor)) {
                    \u26035 = true;
                } else if (itemStack.getItem() instanceof ItemArmor && \u26033.getItem() instanceof ItemArmor) {
                    object = (ItemArmor)itemStack.getItem();
                    ItemArmor itemArmor = (ItemArmor)\u26033.getItem();
                    \u26035 = ((ItemArmor)object).damageReduceAmount == itemArmor.damageReduceAmount ? itemStack.getMetadata() > \u26033.getMetadata() || itemStack.hasTagCompound() && !\u26033.hasTagCompound() : ((ItemArmor)object).damageReduceAmount > itemArmor.damageReduceAmount;
                } else {
                    \u26035 = false;
                }
            }
            if (\u26035 && this.func_175448_a(itemStack)) {
                if (\u26033 != null && this.rand.nextFloat() - 0.1f < this.equipmentDropChances[\u26032]) {
                    this.entityDropItem(\u26033, 0.0f);
                }
                if (itemStack.getItem() == Items.diamond && entityItem.getThrower() != null && (object = this.worldObj.getPlayerEntityByName(entityItem.getThrower())) != null) {
                    ((EntityPlayer)object).triggerAchievement(AchievementList.diamondsToYou);
                }
                this.setCurrentItemOrArmor(\u26032, itemStack);
                this.equipmentDropChances[\u26032] = 2.0f;
                this.persistenceRequired = true;
                this.onItemPickup(entityItem, 1);
                entityItem.setDead();
            }
        }
    }

    protected boolean func_175448_a(ItemStack itemStack) {
        return true;
    }

    protected boolean canDespawn() {
        return true;
    }

    protected void despawnEntity() {
        if (this.persistenceRequired) {
            this.entityAge = 0;
            return;
        }
        EntityPlayer entityPlayer = this.worldObj.getClosestPlayerToEntity(this, -1.0);
        if (entityPlayer != null) {
            double d = entityPlayer.posX - this.posX;
            \u2603 = entityPlayer.posY - this.posY;
            \u2603 = entityPlayer.posZ - this.posZ;
            \u2603 = d * d + \u2603 * \u2603 + \u2603 * \u2603;
            if (this.canDespawn() && \u2603 > 16384.0) {
                this.setDead();
            }
            if (this.entityAge > 600 && this.rand.nextInt(800) == 0 && \u2603 > 1024.0 && this.canDespawn()) {
                this.setDead();
            } else if (\u2603 < 1024.0) {
                this.entityAge = 0;
            }
        }
    }

    @Override
    protected final void updateEntityActionState() {
        ++this.entityAge;
        this.worldObj.theProfiler.startSection("checkDespawn");
        this.despawnEntity();
        this.worldObj.theProfiler.endSection();
        this.worldObj.theProfiler.startSection("sensing");
        this.senses.clearSensingCache();
        this.worldObj.theProfiler.endSection();
        this.worldObj.theProfiler.startSection("targetSelector");
        this.targetTasks.onUpdateTasks();
        this.worldObj.theProfiler.endSection();
        this.worldObj.theProfiler.startSection("goalSelector");
        this.tasks.onUpdateTasks();
        this.worldObj.theProfiler.endSection();
        this.worldObj.theProfiler.startSection("navigation");
        this.navigator.onUpdateNavigation();
        this.worldObj.theProfiler.endSection();
        this.worldObj.theProfiler.startSection("mob tick");
        this.updateAITasks();
        this.worldObj.theProfiler.endSection();
        this.worldObj.theProfiler.startSection("controls");
        this.worldObj.theProfiler.startSection("move");
        this.moveHelper.onUpdateMoveHelper();
        this.worldObj.theProfiler.endStartSection("look");
        this.lookHelper.onUpdateLook();
        this.worldObj.theProfiler.endStartSection("jump");
        this.jumpHelper.doJump();
        this.worldObj.theProfiler.endSection();
        this.worldObj.theProfiler.endSection();
    }

    protected void updateAITasks() {
    }

    public int getVerticalFaceSpeed() {
        return 40;
    }

    public void faceEntity(Entity entity, float f, float f2) {
        double \u26032;
        double d = entity.posX - this.posX;
        \u2603 = entity.posZ - this.posZ;
        if (entity instanceof EntityLivingBase) {
            EntityLivingBase entityLivingBase = (EntityLivingBase)entity;
            \u26032 = entityLivingBase.posY + (double)entityLivingBase.getEyeHeight() - (this.posY + (double)this.getEyeHeight());
        } else {
            \u26032 = (entity.getEntityBoundingBox().minY + entity.getEntityBoundingBox().maxY) / 2.0 - (this.posY + (double)this.getEyeHeight());
        }
        double d2 = MathHelper.sqrt_double(d * d + \u2603 * \u2603);
        float \u26033 = (float)(MathHelper.atan2(\u2603, d) * 180.0 / 3.1415927410125732) - 90.0f;
        float \u26034 = (float)(-(MathHelper.atan2(\u26032, d2) * 180.0 / 3.1415927410125732));
        this.rotationPitch = this.updateRotation(this.rotationPitch, \u26034, f2);
        this.rotationYaw = this.updateRotation(this.rotationYaw, \u26033, f);
    }

    private float updateRotation(float f, float f2, float f3) {
        \u2603 = MathHelper.wrapAngleTo180_float(f2 - f);
        if (\u2603 > f3) {
            \u2603 = f3;
        }
        if (\u2603 < -f3) {
            \u2603 = -f3;
        }
        return f + \u2603;
    }

    public boolean getCanSpawnHere() {
        return true;
    }

    public boolean isNotColliding() {
        return this.worldObj.checkNoEntityCollision(this.getEntityBoundingBox(), this) && this.worldObj.getCollidingBoundingBoxes(this, this.getEntityBoundingBox()).isEmpty() && !this.worldObj.isAnyLiquid(this.getEntityBoundingBox());
    }

    public float getRenderSizeModifier() {
        return 1.0f;
    }

    public int getMaxSpawnedInChunk() {
        return 4;
    }

    @Override
    public int getMaxFallHeight() {
        if (this.getAttackTarget() == null) {
            return 3;
        }
        int n = (int)(this.getHealth() - this.getMaxHealth() * 0.33f);
        if ((n -= (3 - this.worldObj.getDifficulty().getDifficultyId()) * 4) < 0) {
            n = 0;
        }
        return n + 3;
    }

    @Override
    public ItemStack getHeldItem() {
        return this.equipment[0];
    }

    @Override
    public ItemStack getEquipmentInSlot(int n) {
        return this.equipment[n];
    }

    @Override
    public ItemStack getCurrentArmor(int n) {
        return this.equipment[n + 1];
    }

    @Override
    public void setCurrentItemOrArmor(int n, ItemStack itemStack) {
        this.equipment[n] = itemStack;
    }

    @Override
    public ItemStack[] getInventory() {
        return this.equipment;
    }

    @Override
    protected void dropEquipment(boolean bl, int n) {
        for (\u2603 = 0; \u2603 < this.getInventory().length; ++\u2603) {
            ItemStack itemStack = this.getEquipmentInSlot(\u2603);
            boolean bl2 = \u2603 = this.equipmentDropChances[\u2603] > 1.0f;
            if (itemStack == null || !bl && !\u2603 || !(this.rand.nextFloat() - (float)n * 0.01f < this.equipmentDropChances[\u2603])) continue;
            if (!\u2603 && itemStack.isItemStackDamageable()) {
                int n2 = Math.max(itemStack.getMaxDamage() - 25, 1);
                \u2603 = itemStack.getMaxDamage() - this.rand.nextInt(this.rand.nextInt(n2) + 1);
                if (\u2603 > n2) {
                    \u2603 = n2;
                }
                if (\u2603 < 1) {
                    \u2603 = 1;
                }
                itemStack.setItemDamage(\u2603);
            }
            this.entityDropItem(itemStack, 0.0f);
        }
    }

    protected void setEquipmentBasedOnDifficulty(DifficultyInstance difficultyInstance) {
        if (this.rand.nextFloat() < 0.15f * difficultyInstance.getClampedAdditionalDifficulty()) {
            int n = this.rand.nextInt(2);
            float f = \u2603 = this.worldObj.getDifficulty() == EnumDifficulty.HARD ? 0.1f : 0.25f;
            if (this.rand.nextFloat() < 0.095f) {
                ++n;
            }
            if (this.rand.nextFloat() < 0.095f) {
                ++n;
            }
            if (this.rand.nextFloat() < 0.095f) {
                ++n;
            }
            for (\u2603 = 3; \u2603 >= 0; --\u2603) {
                ItemStack itemStack = this.getCurrentArmor(\u2603);
                if (\u2603 < 3 && this.rand.nextFloat() < \u2603) break;
                if (itemStack != null || (\u2603 = EntityLiving.getArmorItemForSlot(\u2603 + 1, n)) == null) continue;
                this.setCurrentItemOrArmor(\u2603 + 1, new ItemStack(\u2603));
            }
        }
    }

    public static int getArmorPosition(ItemStack itemStack) {
        if (itemStack.getItem() == Item.getItemFromBlock(Blocks.pumpkin) || itemStack.getItem() == Items.skull) {
            return 4;
        }
        if (itemStack.getItem() instanceof ItemArmor) {
            switch (((ItemArmor)itemStack.getItem()).armorType) {
                case 3: {
                    return 1;
                }
                case 2: {
                    return 2;
                }
                case 1: {
                    return 3;
                }
                case 0: {
                    return 4;
                }
            }
        }
        return 0;
    }

    public static Item getArmorItemForSlot(int n, int n2) {
        switch (n) {
            case 4: {
                if (n2 == 0) {
                    return Items.leather_helmet;
                }
                if (n2 == 1) {
                    return Items.golden_helmet;
                }
                if (n2 == 2) {
                    return Items.chainmail_helmet;
                }
                if (n2 == 3) {
                    return Items.iron_helmet;
                }
                if (n2 == 4) {
                    return Items.diamond_helmet;
                }
            }
            case 3: {
                if (n2 == 0) {
                    return Items.leather_chestplate;
                }
                if (n2 == 1) {
                    return Items.golden_chestplate;
                }
                if (n2 == 2) {
                    return Items.chainmail_chestplate;
                }
                if (n2 == 3) {
                    return Items.iron_chestplate;
                }
                if (n2 == 4) {
                    return Items.diamond_chestplate;
                }
            }
            case 2: {
                if (n2 == 0) {
                    return Items.leather_leggings;
                }
                if (n2 == 1) {
                    return Items.golden_leggings;
                }
                if (n2 == 2) {
                    return Items.chainmail_leggings;
                }
                if (n2 == 3) {
                    return Items.iron_leggings;
                }
                if (n2 == 4) {
                    return Items.diamond_leggings;
                }
            }
            case 1: {
                if (n2 == 0) {
                    return Items.leather_boots;
                }
                if (n2 == 1) {
                    return Items.golden_boots;
                }
                if (n2 == 2) {
                    return Items.chainmail_boots;
                }
                if (n2 == 3) {
                    return Items.iron_boots;
                }
                if (n2 != 4) break;
                return Items.diamond_boots;
            }
        }
        return null;
    }

    protected void setEnchantmentBasedOnDifficulty(DifficultyInstance difficultyInstance) {
        float f = difficultyInstance.getClampedAdditionalDifficulty();
        if (this.getHeldItem() != null && this.rand.nextFloat() < 0.25f * f) {
            EnchantmentHelper.addRandomEnchantment(this.rand, this.getHeldItem(), (int)(5.0f + f * (float)this.rand.nextInt(18)));
        }
        for (int i = 0; i < 4; ++i) {
            ItemStack itemStack = this.getCurrentArmor(i);
            if (itemStack == null || !(this.rand.nextFloat() < 0.5f * f)) continue;
            EnchantmentHelper.addRandomEnchantment(this.rand, itemStack, (int)(5.0f + f * (float)this.rand.nextInt(18)));
        }
    }

    public IEntityLivingData onInitialSpawn(DifficultyInstance difficultyInstance, IEntityLivingData iEntityLivingData) {
        this.getEntityAttribute(SharedMonsterAttributes.followRange).applyModifier(new AttributeModifier("Random spawn bonus", this.rand.nextGaussian() * 0.05, 1));
        return iEntityLivingData;
    }

    public boolean canBeSteered() {
        return false;
    }

    public void enablePersistence() {
        this.persistenceRequired = true;
    }

    public void setEquipmentDropChance(int n, float f) {
        this.equipmentDropChances[n] = f;
    }

    public boolean canPickUpLoot() {
        return this.canPickUpLoot;
    }

    public void setCanPickUpLoot(boolean bl) {
        this.canPickUpLoot = bl;
    }

    public boolean isNoDespawnRequired() {
        return this.persistenceRequired;
    }

    @Override
    public final boolean interactFirst(EntityPlayer entityPlayer) {
        if (this.getLeashed() && this.getLeashedToEntity() == entityPlayer) {
            this.clearLeashed(true, !entityPlayer.capabilities.isCreativeMode);
            return true;
        }
        ItemStack itemStack = entityPlayer.inventory.getCurrentItem();
        if (itemStack != null && itemStack.getItem() == Items.lead && this.allowLeashing()) {
            if (this instanceof EntityTameable && ((EntityTameable)this).isTamed()) {
                if (((EntityTameable)this).isOwner(entityPlayer)) {
                    this.setLeashedToEntity(entityPlayer, true);
                    --itemStack.stackSize;
                    return true;
                }
            } else {
                this.setLeashedToEntity(entityPlayer, true);
                --itemStack.stackSize;
                return true;
            }
        }
        if (this.interact(entityPlayer)) {
            return true;
        }
        return super.interactFirst(entityPlayer);
    }

    protected boolean interact(EntityPlayer entityPlayer) {
        return false;
    }

    protected void updateLeashedState() {
        if (this.leashNBTTag != null) {
            this.recreateLeash();
        }
        if (!this.isLeashed) {
            return;
        }
        if (!this.isEntityAlive()) {
            this.clearLeashed(true, true);
        }
        if (this.leashedToEntity == null || this.leashedToEntity.isDead) {
            this.clearLeashed(true, true);
            return;
        }
    }

    public void clearLeashed(boolean bl, boolean bl2) {
        if (this.isLeashed) {
            this.isLeashed = false;
            this.leashedToEntity = null;
            if (!this.worldObj.isRemote && bl2) {
                this.dropItem(Items.lead, 1);
            }
            if (!this.worldObj.isRemote && bl && this.worldObj instanceof WorldServer) {
                ((WorldServer)this.worldObj).getEntityTracker().sendToAllTrackingEntity(this, new S1BPacketEntityAttach(1, this, null));
            }
        }
    }

    public boolean allowLeashing() {
        return !this.getLeashed() && !(this instanceof IMob);
    }

    public boolean getLeashed() {
        return this.isLeashed;
    }

    public Entity getLeashedToEntity() {
        return this.leashedToEntity;
    }

    public void setLeashedToEntity(Entity entity, boolean bl) {
        this.isLeashed = true;
        this.leashedToEntity = entity;
        if (!this.worldObj.isRemote && bl && this.worldObj instanceof WorldServer) {
            ((WorldServer)this.worldObj).getEntityTracker().sendToAllTrackingEntity(this, new S1BPacketEntityAttach(1, this, this.leashedToEntity));
        }
    }

    private void recreateLeash() {
        if (this.isLeashed && this.leashNBTTag != null) {
            if (this.leashNBTTag.hasKey("UUIDMost", 4) && this.leashNBTTag.hasKey("UUIDLeast", 4)) {
                UUID uUID = new UUID(this.leashNBTTag.getLong("UUIDMost"), this.leashNBTTag.getLong("UUIDLeast"));
                List<EntityLivingBase> \u26032 = this.worldObj.getEntitiesWithinAABB(EntityLivingBase.class, this.getEntityBoundingBox().expand(10.0, 10.0, 10.0));
                for (EntityLivingBase entityLivingBase : \u26032) {
                    if (!entityLivingBase.getUniqueID().equals(uUID)) continue;
                    this.leashedToEntity = entityLivingBase;
                    break;
                }
            } else if (this.leashNBTTag.hasKey("X", 99) && this.leashNBTTag.hasKey("Y", 99) && this.leashNBTTag.hasKey("Z", 99)) {
                BlockPos blockPos = new BlockPos(this.leashNBTTag.getInteger("X"), this.leashNBTTag.getInteger("Y"), this.leashNBTTag.getInteger("Z"));
                EntityLeashKnot \u26033 = EntityLeashKnot.getKnotForPosition(this.worldObj, blockPos);
                if (\u26033 == null) {
                    \u26033 = EntityLeashKnot.createKnot(this.worldObj, blockPos);
                }
                this.leashedToEntity = \u26033;
            } else {
                this.clearLeashed(false, true);
            }
        }
        this.leashNBTTag = null;
    }

    @Override
    public boolean replaceItemInInventory(int n3, ItemStack itemStack2) {
        ItemStack itemStack2;
        if (n3 == 99) {
            int n2 = 0;
        } else {
            int n3;
            n2 = n3 - 100 + 1;
            if (n2 < 0 || n2 >= this.equipment.length) {
                return false;
            }
        }
        if (itemStack2 == null || EntityLiving.getArmorPosition(itemStack2) == n2 || n2 == 4 && itemStack2.getItem() instanceof ItemBlock) {
            this.setCurrentItemOrArmor(n2, itemStack2);
            return true;
        }
        return false;
    }

    @Override
    public boolean isServerWorld() {
        return super.isServerWorld() && !this.isAIDisabled();
    }

    public void setNoAI(boolean bl) {
        this.dataWatcher.updateObject(15, bl ? (byte)1 : 0);
    }

    public boolean isAIDisabled() {
        return this.dataWatcher.getWatchableObjectByte(15) != 0;
    }

    public static enum SpawnPlacementType {
        ON_GROUND,
        IN_AIR,
        IN_WATER;

    }
}

