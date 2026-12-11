/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.google.common.base.Charsets
 *  com.google.common.collect.Lists
 *  com.mojang.authlib.GameProfile
 */
package net.minecraft.entity.player;

import com.google.common.base.Charsets;
import com.google.common.collect.Lists;
import com.mojang.authlib.GameProfile;
import java.util.Collection;
import java.util.List;
import java.util.UUID;
import net.minecraft.block.Block;
import net.minecraft.block.BlockBed;
import net.minecraft.block.BlockDirectional;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.command.server.CommandBlockLogic;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityList;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.EnumCreatureAttribute;
import net.minecraft.entity.IMerchant;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.attributes.IAttributeInstance;
import net.minecraft.entity.boss.EntityDragonPart;
import net.minecraft.entity.item.EntityBoat;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.item.EntityMinecart;
import net.minecraft.entity.monster.EntityMob;
import net.minecraft.entity.monster.IMob;
import net.minecraft.entity.passive.EntityHorse;
import net.minecraft.entity.passive.EntityPig;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.entity.player.EnumPlayerModelParts;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.entity.player.PlayerCapabilities;
import net.minecraft.entity.projectile.EntityArrow;
import net.minecraft.entity.projectile.EntityFishHook;
import net.minecraft.event.ClickEvent;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.ContainerPlayer;
import net.minecraft.inventory.IInventory;
import net.minecraft.inventory.InventoryEnderChest;
import net.minecraft.item.EnumAction;
import net.minecraft.item.Item;
import net.minecraft.item.ItemArmor;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.network.play.server.S12PacketEntityVelocity;
import net.minecraft.potion.Potion;
import net.minecraft.scoreboard.IScoreObjectiveCriteria;
import net.minecraft.scoreboard.Score;
import net.minecraft.scoreboard.ScoreObjective;
import net.minecraft.scoreboard.ScorePlayerTeam;
import net.minecraft.scoreboard.Scoreboard;
import net.minecraft.scoreboard.Team;
import net.minecraft.server.MinecraftServer;
import net.minecraft.stats.AchievementList;
import net.minecraft.stats.StatBase;
import net.minecraft.stats.StatList;
import net.minecraft.tileentity.TileEntitySign;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.BlockPos;
import net.minecraft.util.ChatComponentText;
import net.minecraft.util.DamageSource;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumParticleTypes;
import net.minecraft.util.FoodStats;
import net.minecraft.util.IChatComponent;
import net.minecraft.util.MathHelper;
import net.minecraft.util.Vec3;
import net.minecraft.world.EnumDifficulty;
import net.minecraft.world.IInteractionObject;
import net.minecraft.world.LockCode;
import net.minecraft.world.World;
import net.minecraft.world.WorldSettings;

public abstract class EntityPlayer
extends EntityLivingBase {
    public InventoryPlayer inventory = new InventoryPlayer(this);
    private InventoryEnderChest theInventoryEnderChest = new InventoryEnderChest();
    public Container inventoryContainer;
    public Container openContainer;
    protected FoodStats foodStats = new FoodStats();
    protected int flyToggleTimer;
    public float prevCameraYaw;
    public float cameraYaw;
    public int xpCooldown;
    public double prevChasingPosX;
    public double prevChasingPosY;
    public double prevChasingPosZ;
    public double chasingPosX;
    public double chasingPosY;
    public double chasingPosZ;
    protected boolean sleeping;
    public BlockPos playerLocation;
    private int sleepTimer;
    public float renderOffsetX;
    public float renderOffsetY;
    public float renderOffsetZ;
    private BlockPos spawnChunk;
    private boolean spawnForced;
    private BlockPos startMinecartRidingCoordinate;
    public PlayerCapabilities capabilities = new PlayerCapabilities();
    public int experienceLevel;
    public int experienceTotal;
    public float experience;
    private int xpSeed;
    private ItemStack itemInUse;
    private int itemInUseCount;
    protected float speedOnGround = 0.1f;
    protected float speedInAir = 0.02f;
    private int lastXPSound;
    private final GameProfile gameProfile;
    private boolean hasReducedDebug = false;
    public EntityFishHook fishEntity;

    public EntityPlayer(World world, GameProfile gameProfile) {
        super(world);
        this.entityUniqueID = EntityPlayer.getUUID(gameProfile);
        this.gameProfile = gameProfile;
        this.openContainer = this.inventoryContainer = new ContainerPlayer(this.inventory, !world.isRemote, this);
        BlockPos blockPos = world.getSpawnPoint();
        this.setLocationAndAngles((double)blockPos.getX() + 0.5, blockPos.getY() + 1, (double)blockPos.getZ() + 0.5, 0.0f, 0.0f);
        this.unused180 = 180.0f;
        this.fireResistance = 20;
    }

    @Override
    protected void applyEntityAttributes() {
        super.applyEntityAttributes();
        this.getAttributeMap().registerAttribute(SharedMonsterAttributes.attackDamage).setBaseValue(1.0);
        this.getEntityAttribute(SharedMonsterAttributes.movementSpeed).setBaseValue(0.1f);
    }

    @Override
    protected void entityInit() {
        super.entityInit();
        this.dataWatcher.addObject(16, (byte)0);
        this.dataWatcher.addObject(17, Float.valueOf(0.0f));
        this.dataWatcher.addObject(18, 0);
        this.dataWatcher.addObject(10, (byte)0);
    }

    public ItemStack getItemInUse() {
        return this.itemInUse;
    }

    public int getItemInUseCount() {
        return this.itemInUseCount;
    }

    public boolean isUsingItem() {
        return this.itemInUse != null;
    }

    public int getItemInUseDuration() {
        if (this.isUsingItem()) {
            return this.itemInUse.getMaxItemUseDuration() - this.itemInUseCount;
        }
        return 0;
    }

    public void stopUsingItem() {
        if (this.itemInUse != null) {
            this.itemInUse.onPlayerStoppedUsing(this.worldObj, this, this.itemInUseCount);
        }
        this.clearItemInUse();
    }

    public void clearItemInUse() {
        this.itemInUse = null;
        this.itemInUseCount = 0;
        if (!this.worldObj.isRemote) {
            this.setEating(false);
        }
    }

    public boolean isBlocking() {
        return this.isUsingItem() && this.itemInUse.getItem().getItemUseAction(this.itemInUse) == EnumAction.BLOCK;
    }

    @Override
    public void onUpdate() {
        this.noClip = this.isSpectator();
        if (this.isSpectator()) {
            this.onGround = false;
        }
        if (this.itemInUse != null) {
            ItemStack itemStack = this.inventory.getCurrentItem();
            if (itemStack == this.itemInUse) {
                if (this.itemInUseCount <= 25 && this.itemInUseCount % 4 == 0) {
                    this.updateItemUse(itemStack, 5);
                }
                if (--this.itemInUseCount == 0 && !this.worldObj.isRemote) {
                    this.onItemUseFinish();
                }
            } else {
                this.clearItemInUse();
            }
        }
        if (this.xpCooldown > 0) {
            --this.xpCooldown;
        }
        if (this.isPlayerSleeping()) {
            ++this.sleepTimer;
            if (this.sleepTimer > 100) {
                this.sleepTimer = 100;
            }
            if (!this.worldObj.isRemote) {
                if (!this.isInBed()) {
                    this.wakeUpPlayer(true, true, false);
                } else if (this.worldObj.isDaytime()) {
                    this.wakeUpPlayer(false, true, true);
                }
            }
        } else if (this.sleepTimer > 0) {
            ++this.sleepTimer;
            if (this.sleepTimer >= 110) {
                this.sleepTimer = 0;
            }
        }
        super.onUpdate();
        if (!this.worldObj.isRemote && this.openContainer != null && !this.openContainer.canInteractWith(this)) {
            this.closeScreen();
            this.openContainer = this.inventoryContainer;
        }
        if (this.isBurning() && this.capabilities.disableDamage) {
            this.extinguish();
        }
        this.prevChasingPosX = this.chasingPosX;
        this.prevChasingPosY = this.chasingPosY;
        this.prevChasingPosZ = this.chasingPosZ;
        double d = this.posX - this.chasingPosX;
        \u2603 = this.posY - this.chasingPosY;
        \u2603 = this.posZ - this.chasingPosZ;
        \u2603 = 10.0;
        if (d > \u2603) {
            this.prevChasingPosX = this.chasingPosX = this.posX;
        }
        if (\u2603 > \u2603) {
            this.prevChasingPosZ = this.chasingPosZ = this.posZ;
        }
        if (\u2603 > \u2603) {
            this.prevChasingPosY = this.chasingPosY = this.posY;
        }
        if (d < -\u2603) {
            this.prevChasingPosX = this.chasingPosX = this.posX;
        }
        if (\u2603 < -\u2603) {
            this.prevChasingPosZ = this.chasingPosZ = this.posZ;
        }
        if (\u2603 < -\u2603) {
            this.prevChasingPosY = this.chasingPosY = this.posY;
        }
        this.chasingPosX += d * 0.25;
        this.chasingPosZ += \u2603 * 0.25;
        this.chasingPosY += \u2603 * 0.25;
        if (this.ridingEntity == null) {
            this.startMinecartRidingCoordinate = null;
        }
        if (!this.worldObj.isRemote) {
            this.foodStats.onUpdate(this);
            this.triggerAchievement(StatList.minutesPlayedStat);
            if (this.isEntityAlive()) {
                this.triggerAchievement(StatList.timeSinceDeathStat);
            }
        }
        int \u26032 = 29999999;
        \u2603 = MathHelper.clamp_double(this.posX, -2.9999999E7, 2.9999999E7);
        \u2603 = MathHelper.clamp_double(this.posZ, -2.9999999E7, 2.9999999E7);
        if (\u2603 != this.posX || \u2603 != this.posZ) {
            this.setPosition(\u2603, this.posY, \u2603);
        }
    }

    @Override
    public int getMaxInPortalTime() {
        return this.capabilities.disableDamage ? 0 : 80;
    }

    @Override
    protected String getSwimSound() {
        return "game.player.swim";
    }

    @Override
    protected String getSplashSound() {
        return "game.player.swim.splash";
    }

    @Override
    public int getPortalCooldown() {
        return 10;
    }

    @Override
    public void playSound(String string, float f, float f2) {
        this.worldObj.playSoundToNearExcept(this, string, f, f2);
    }

    protected void updateItemUse(ItemStack itemStack, int n) {
        if (itemStack.getItemUseAction() == EnumAction.DRINK) {
            this.playSound("random.drink", 0.5f, this.worldObj.rand.nextFloat() * 0.1f + 0.9f);
        }
        if (itemStack.getItemUseAction() == EnumAction.EAT) {
            for (\u2603 = 0; \u2603 < n; ++\u2603) {
                Vec3 vec3 = new Vec3(((double)this.rand.nextFloat() - 0.5) * 0.1, Math.random() * 0.1 + 0.1, 0.0);
                vec3 = vec3.rotatePitch(-this.rotationPitch * (float)Math.PI / 180.0f);
                vec3 = vec3.rotateYaw(-this.rotationYaw * (float)Math.PI / 180.0f);
                double \u26032 = (double)(-this.rand.nextFloat()) * 0.6 - 0.3;
                \u2603 = new Vec3(((double)this.rand.nextFloat() - 0.5) * 0.3, \u26032, 0.6);
                \u2603 = \u2603.rotatePitch(-this.rotationPitch * (float)Math.PI / 180.0f);
                \u2603 = \u2603.rotateYaw(-this.rotationYaw * (float)Math.PI / 180.0f);
                \u2603 = \u2603.addVector(this.posX, this.posY + (double)this.getEyeHeight(), this.posZ);
                if (itemStack.getHasSubtypes()) {
                    this.worldObj.spawnParticle(EnumParticleTypes.ITEM_CRACK, \u2603.xCoord, \u2603.yCoord, \u2603.zCoord, vec3.xCoord, vec3.yCoord + 0.05, vec3.zCoord, Item.getIdFromItem(itemStack.getItem()), itemStack.getMetadata());
                    continue;
                }
                this.worldObj.spawnParticle(EnumParticleTypes.ITEM_CRACK, \u2603.xCoord, \u2603.yCoord, \u2603.zCoord, vec3.xCoord, vec3.yCoord + 0.05, vec3.zCoord, Item.getIdFromItem(itemStack.getItem()));
            }
            this.playSound("random.eat", 0.5f + 0.5f * (float)this.rand.nextInt(2), (this.rand.nextFloat() - this.rand.nextFloat()) * 0.2f + 1.0f);
        }
    }

    protected void onItemUseFinish() {
        if (this.itemInUse != null) {
            this.updateItemUse(this.itemInUse, 16);
            int n = this.itemInUse.stackSize;
            ItemStack \u26032 = this.itemInUse.onItemUseFinish(this.worldObj, this);
            if (\u26032 != this.itemInUse || \u26032 != null && \u26032.stackSize != n) {
                this.inventory.mainInventory[this.inventory.currentItem] = \u26032;
                if (\u26032.stackSize == 0) {
                    this.inventory.mainInventory[this.inventory.currentItem] = null;
                }
            }
            this.clearItemInUse();
        }
    }

    @Override
    public void handleStatusUpdate(byte by) {
        if (by == 9) {
            this.onItemUseFinish();
        } else if (by == 23) {
            this.hasReducedDebug = false;
        } else if (by == 22) {
            this.hasReducedDebug = true;
        } else {
            super.handleStatusUpdate(by);
        }
    }

    @Override
    protected boolean isMovementBlocked() {
        return this.getHealth() <= 0.0f || this.isPlayerSleeping();
    }

    protected void closeScreen() {
        this.openContainer = this.inventoryContainer;
    }

    @Override
    public void updateRidden() {
        if (!this.worldObj.isRemote && this.isSneaking()) {
            this.mountEntity(null);
            this.setSneaking(false);
            return;
        }
        double d = this.posX;
        \u2603 = this.posY;
        \u2603 = this.posZ;
        float \u26032 = this.rotationYaw;
        float \u26033 = this.rotationPitch;
        super.updateRidden();
        this.prevCameraYaw = this.cameraYaw;
        this.cameraYaw = 0.0f;
        this.addMountedMovementStat(this.posX - d, this.posY - \u2603, this.posZ - \u2603);
        if (this.ridingEntity instanceof EntityPig) {
            this.rotationPitch = \u26033;
            this.rotationYaw = \u26032;
            this.renderYawOffset = ((EntityPig)this.ridingEntity).renderYawOffset;
        }
    }

    @Override
    public void preparePlayerToSpawn() {
        this.setSize(0.6f, 1.8f);
        super.preparePlayerToSpawn();
        this.setHealth(this.getMaxHealth());
        this.deathTime = 0;
    }

    @Override
    protected void updateEntityActionState() {
        super.updateEntityActionState();
        this.updateArmSwingProgress();
        this.rotationYawHead = this.rotationYaw;
    }

    @Override
    public void onLivingUpdate() {
        if (this.flyToggleTimer > 0) {
            --this.flyToggleTimer;
        }
        if (this.worldObj.getDifficulty() == EnumDifficulty.PEACEFUL && this.worldObj.getGameRules().getBoolean("naturalRegeneration")) {
            if (this.getHealth() < this.getMaxHealth() && this.ticksExisted % 20 == 0) {
                this.heal(1.0f);
            }
            if (this.foodStats.needFood() && this.ticksExisted % 10 == 0) {
                this.foodStats.setFoodLevel(this.foodStats.getFoodLevel() + 1);
            }
        }
        this.inventory.decrementAnimations();
        this.prevCameraYaw = this.cameraYaw;
        super.onLivingUpdate();
        IAttributeInstance iAttributeInstance = this.getEntityAttribute(SharedMonsterAttributes.movementSpeed);
        if (!this.worldObj.isRemote) {
            iAttributeInstance.setBaseValue(this.capabilities.getWalkSpeed());
        }
        this.jumpMovementFactor = this.speedInAir;
        if (this.isSprinting()) {
            this.jumpMovementFactor = (float)((double)this.jumpMovementFactor + (double)this.speedInAir * 0.3);
        }
        this.setAIMoveSpeed((float)iAttributeInstance.getAttributeValue());
        float \u26032 = MathHelper.sqrt_double(this.motionX * this.motionX + this.motionZ * this.motionZ);
        float \u26033 = (float)(Math.atan(-this.motionY * (double)0.2f) * 15.0);
        if (\u26032 > 0.1f) {
            \u26032 = 0.1f;
        }
        if (!this.onGround || this.getHealth() <= 0.0f) {
            \u26032 = 0.0f;
        }
        if (this.onGround || this.getHealth() <= 0.0f) {
            \u26033 = 0.0f;
        }
        this.cameraYaw += (\u26032 - this.cameraYaw) * 0.4f;
        this.cameraPitch += (\u26033 - this.cameraPitch) * 0.8f;
        if (this.getHealth() > 0.0f && !this.isSpectator()) {
            AxisAlignedBB axisAlignedBB = null;
            axisAlignedBB = this.ridingEntity != null && !this.ridingEntity.isDead ? this.getEntityBoundingBox().union(this.ridingEntity.getEntityBoundingBox()).expand(1.0, 0.0, 1.0) : this.getEntityBoundingBox().expand(1.0, 0.5, 1.0);
            List<Entity> \u26034 = this.worldObj.getEntitiesWithinAABBExcludingEntity(this, axisAlignedBB);
            for (int i = 0; i < \u26034.size(); ++i) {
                Entity entity = \u26034.get(i);
                if (entity.isDead) continue;
                this.collideWithPlayer(entity);
            }
        }
    }

    private void collideWithPlayer(Entity entity) {
        entity.onCollideWithPlayer(this);
    }

    public int getScore() {
        return this.dataWatcher.getWatchableObjectInt(18);
    }

    public void setScore(int n) {
        this.dataWatcher.updateObject(18, n);
    }

    public void addScore(int n) {
        \u2603 = this.getScore();
        this.dataWatcher.updateObject(18, \u2603 + n);
    }

    @Override
    public void onDeath(DamageSource damageSource) {
        super.onDeath(damageSource);
        this.setSize(0.2f, 0.2f);
        this.setPosition(this.posX, this.posY, this.posZ);
        this.motionY = 0.1f;
        if (this.getName().equals("Notch")) {
            this.dropItem(new ItemStack(Items.apple, 1), true, false);
        }
        if (!this.worldObj.getGameRules().getBoolean("keepInventory")) {
            this.inventory.dropAllItems();
        }
        if (damageSource != null) {
            this.motionX = -MathHelper.cos((this.attackedAtYaw + this.rotationYaw) * (float)Math.PI / 180.0f) * 0.1f;
            this.motionZ = -MathHelper.sin((this.attackedAtYaw + this.rotationYaw) * (float)Math.PI / 180.0f) * 0.1f;
        } else {
            this.motionZ = 0.0;
            this.motionX = 0.0;
        }
        this.triggerAchievement(StatList.deathsStat);
        this.func_175145_a(StatList.timeSinceDeathStat);
    }

    @Override
    protected String getHurtSound() {
        return "game.player.hurt";
    }

    @Override
    protected String getDeathSound() {
        return "game.player.die";
    }

    @Override
    public void addToPlayerScore(Entity entity, int n) {
        this.addScore(n);
        Collection<ScoreObjective> collection = this.getWorldScoreboard().getObjectivesFromCriteria(IScoreObjectiveCriteria.totalKillCount);
        if (entity instanceof EntityPlayer) {
            this.triggerAchievement(StatList.playerKillsStat);
            collection.addAll(this.getWorldScoreboard().getObjectivesFromCriteria(IScoreObjectiveCriteria.playerKillCount));
            collection.addAll(this.func_175137_e(entity));
        } else {
            this.triggerAchievement(StatList.mobKillsStat);
        }
        for (ScoreObjective scoreObjective : collection) {
            Score score = this.getWorldScoreboard().getValueFromObjective(this.getName(), scoreObjective);
            score.func_96648_a();
        }
    }

    private Collection<ScoreObjective> func_175137_e(Entity entity) {
        ScorePlayerTeam scorePlayerTeam;
        ScorePlayerTeam scorePlayerTeam2 = this.getWorldScoreboard().getPlayersTeam(this.getName());
        if (scorePlayerTeam2 != null && (\u2603 = scorePlayerTeam2.getChatFormat().getColorIndex()) >= 0 && \u2603 < IScoreObjectiveCriteria.field_178793_i.length) {
            for (ScoreObjective scoreObjective : this.getWorldScoreboard().getObjectivesFromCriteria(IScoreObjectiveCriteria.field_178793_i[\u2603])) {
                Score score = this.getWorldScoreboard().getValueFromObjective(entity.getName(), scoreObjective);
                score.func_96648_a();
            }
        }
        if ((scorePlayerTeam = this.getWorldScoreboard().getPlayersTeam(entity.getName())) != null && (\u2603 = scorePlayerTeam.getChatFormat().getColorIndex()) >= 0 && \u2603 < IScoreObjectiveCriteria.field_178792_h.length) {
            return this.getWorldScoreboard().getObjectivesFromCriteria(IScoreObjectiveCriteria.field_178792_h[\u2603]);
        }
        return Lists.newArrayList();
    }

    public EntityItem dropOneItem(boolean bl) {
        return this.dropItem(this.inventory.decrStackSize(this.inventory.currentItem, bl && this.inventory.getCurrentItem() != null ? this.inventory.getCurrentItem().stackSize : 1), false, true);
    }

    public EntityItem dropPlayerItemWithRandomChoice(ItemStack itemStack, boolean bl) {
        return this.dropItem(itemStack, false, false);
    }

    public EntityItem dropItem(ItemStack itemStack, boolean bl, boolean bl22) {
        boolean bl22;
        if (itemStack == null) {
            return null;
        }
        if (itemStack.stackSize == 0) {
            return null;
        }
        double d = this.posY - (double)0.3f + (double)this.getEyeHeight();
        EntityItem \u26032 = new EntityItem(this.worldObj, this.posX, d, this.posZ, itemStack);
        \u26032.setPickupDelay(40);
        if (bl22) {
            \u26032.setThrower(this.getName());
        }
        if (bl) {
            float f = this.rand.nextFloat() * 0.5f;
            \u2603 = this.rand.nextFloat() * (float)Math.PI * 2.0f;
            \u26032.motionX = -MathHelper.sin(\u2603) * f;
            \u26032.motionZ = MathHelper.cos(\u2603) * f;
            \u26032.motionY = 0.2f;
        } else {
            float f = 0.3f;
            \u26032.motionX = -MathHelper.sin(this.rotationYaw / 180.0f * (float)Math.PI) * MathHelper.cos(this.rotationPitch / 180.0f * (float)Math.PI) * f;
            \u26032.motionZ = MathHelper.cos(this.rotationYaw / 180.0f * (float)Math.PI) * MathHelper.cos(this.rotationPitch / 180.0f * (float)Math.PI) * f;
            \u26032.motionY = -MathHelper.sin(this.rotationPitch / 180.0f * (float)Math.PI) * f + 0.1f;
            \u2603 = this.rand.nextFloat() * (float)Math.PI * 2.0f;
            f = 0.02f * this.rand.nextFloat();
            \u26032.motionX += Math.cos(\u2603) * (double)f;
            \u26032.motionY += (double)((this.rand.nextFloat() - this.rand.nextFloat()) * 0.1f);
            \u26032.motionZ += Math.sin(\u2603) * (double)f;
        }
        this.joinEntityItemWithWorld(\u26032);
        if (bl22) {
            this.triggerAchievement(StatList.dropStat);
        }
        return \u26032;
    }

    protected void joinEntityItemWithWorld(EntityItem entityItem) {
        this.worldObj.spawnEntityInWorld(entityItem);
    }

    public float getToolDigEfficiency(Block block) {
        float f = this.inventory.getStrVsBlock(block);
        if (f > 1.0f) {
            int n = EnchantmentHelper.getEfficiencyModifier(this);
            ItemStack \u26032 = this.inventory.getCurrentItem();
            if (n > 0 && \u26032 != null) {
                f += (float)(n * n + 1);
            }
        }
        if (this.isPotionActive(Potion.digSpeed)) {
            f *= 1.0f + (float)(this.getActivePotionEffect(Potion.digSpeed).getAmplifier() + 1) * 0.2f;
        }
        if (this.isPotionActive(Potion.digSlowdown)) {
            float \u26033 = 1.0f;
            switch (this.getActivePotionEffect(Potion.digSlowdown).getAmplifier()) {
                case 0: {
                    \u26033 = 0.3f;
                    break;
                }
                case 1: {
                    \u26033 = 0.09f;
                    break;
                }
                case 2: {
                    \u26033 = 0.0027f;
                    break;
                }
                default: {
                    \u26033 = 8.1E-4f;
                }
            }
            f *= \u26033;
        }
        if (this.isInsideOfMaterial(Material.water) && !EnchantmentHelper.getAquaAffinityModifier(this)) {
            f /= 5.0f;
        }
        if (!this.onGround) {
            f /= 5.0f;
        }
        return f;
    }

    public boolean canHarvestBlock(Block block) {
        return this.inventory.canHeldItemHarvest(block);
    }

    @Override
    public void readEntityFromNBT(NBTTagCompound nBTTagCompound) {
        super.readEntityFromNBT(nBTTagCompound);
        this.entityUniqueID = EntityPlayer.getUUID(this.gameProfile);
        NBTTagList nBTTagList = nBTTagCompound.getTagList("Inventory", 10);
        this.inventory.readFromNBT(nBTTagList);
        this.inventory.currentItem = nBTTagCompound.getInteger("SelectedItemSlot");
        this.sleeping = nBTTagCompound.getBoolean("Sleeping");
        this.sleepTimer = nBTTagCompound.getShort("SleepTimer");
        this.experience = nBTTagCompound.getFloat("XpP");
        this.experienceLevel = nBTTagCompound.getInteger("XpLevel");
        this.experienceTotal = nBTTagCompound.getInteger("XpTotal");
        this.xpSeed = nBTTagCompound.getInteger("XpSeed");
        if (this.xpSeed == 0) {
            this.xpSeed = this.rand.nextInt();
        }
        this.setScore(nBTTagCompound.getInteger("Score"));
        if (this.sleeping) {
            this.playerLocation = new BlockPos(this);
            this.wakeUpPlayer(true, true, false);
        }
        if (nBTTagCompound.hasKey("SpawnX", 99) && nBTTagCompound.hasKey("SpawnY", 99) && nBTTagCompound.hasKey("SpawnZ", 99)) {
            this.spawnChunk = new BlockPos(nBTTagCompound.getInteger("SpawnX"), nBTTagCompound.getInteger("SpawnY"), nBTTagCompound.getInteger("SpawnZ"));
            this.spawnForced = nBTTagCompound.getBoolean("SpawnForced");
        }
        this.foodStats.readNBT(nBTTagCompound);
        this.capabilities.readCapabilitiesFromNBT(nBTTagCompound);
        if (nBTTagCompound.hasKey("EnderItems", 9)) {
            \u2603 = nBTTagCompound.getTagList("EnderItems", 10);
            this.theInventoryEnderChest.loadInventoryFromNBT(\u2603);
        }
    }

    @Override
    public void writeEntityToNBT(NBTTagCompound nBTTagCompound) {
        super.writeEntityToNBT(nBTTagCompound);
        nBTTagCompound.setTag("Inventory", this.inventory.writeToNBT(new NBTTagList()));
        nBTTagCompound.setInteger("SelectedItemSlot", this.inventory.currentItem);
        nBTTagCompound.setBoolean("Sleeping", this.sleeping);
        nBTTagCompound.setShort("SleepTimer", (short)this.sleepTimer);
        nBTTagCompound.setFloat("XpP", this.experience);
        nBTTagCompound.setInteger("XpLevel", this.experienceLevel);
        nBTTagCompound.setInteger("XpTotal", this.experienceTotal);
        nBTTagCompound.setInteger("XpSeed", this.xpSeed);
        nBTTagCompound.setInteger("Score", this.getScore());
        if (this.spawnChunk != null) {
            nBTTagCompound.setInteger("SpawnX", this.spawnChunk.getX());
            nBTTagCompound.setInteger("SpawnY", this.spawnChunk.getY());
            nBTTagCompound.setInteger("SpawnZ", this.spawnChunk.getZ());
            nBTTagCompound.setBoolean("SpawnForced", this.spawnForced);
        }
        this.foodStats.writeNBT(nBTTagCompound);
        this.capabilities.writeCapabilitiesToNBT(nBTTagCompound);
        nBTTagCompound.setTag("EnderItems", this.theInventoryEnderChest.saveInventoryToNBT());
        ItemStack itemStack = this.inventory.getCurrentItem();
        if (itemStack != null && itemStack.getItem() != null) {
            nBTTagCompound.setTag("SelectedItem", itemStack.writeToNBT(new NBTTagCompound()));
        }
    }

    @Override
    public boolean attackEntityFrom(DamageSource damageSource, float f) {
        if (this.isEntityInvulnerable(damageSource)) {
            return false;
        }
        if (this.capabilities.disableDamage && !damageSource.canHarmInCreative()) {
            return false;
        }
        this.entityAge = 0;
        if (this.getHealth() <= 0.0f) {
            return false;
        }
        if (this.isPlayerSleeping() && !this.worldObj.isRemote) {
            this.wakeUpPlayer(true, true, false);
        }
        if (damageSource.isDifficultyScaled()) {
            if (this.worldObj.getDifficulty() == EnumDifficulty.PEACEFUL) {
                f = 0.0f;
            }
            if (this.worldObj.getDifficulty() == EnumDifficulty.EASY) {
                f = f / 2.0f + 1.0f;
            }
            if (this.worldObj.getDifficulty() == EnumDifficulty.HARD) {
                f = f * 3.0f / 2.0f;
            }
        }
        if (f == 0.0f) {
            return false;
        }
        Entity entity = damageSource.getEntity();
        if (entity instanceof EntityArrow && ((EntityArrow)entity).shootingEntity != null) {
            entity = ((EntityArrow)entity).shootingEntity;
        }
        return super.attackEntityFrom(damageSource, f);
    }

    public boolean canAttackPlayer(EntityPlayer entityPlayer) {
        Team team = this.getTeam();
        \u2603 = entityPlayer.getTeam();
        if (team == null) {
            return true;
        }
        if (!team.isSameTeam(\u2603)) {
            return true;
        }
        return team.getAllowFriendlyFire();
    }

    @Override
    protected void damageArmor(float f) {
        this.inventory.damageArmor(f);
    }

    @Override
    public int getTotalArmorValue() {
        return this.inventory.getTotalArmorValue();
    }

    public float getArmorVisibility() {
        int n = 0;
        for (ItemStack itemStack : this.inventory.armorInventory) {
            if (itemStack == null) continue;
            ++n;
        }
        return (float)n / (float)this.inventory.armorInventory.length;
    }

    @Override
    protected void damageEntity(DamageSource damageSource, float f) {
        if (this.isEntityInvulnerable(damageSource)) {
            return;
        }
        if (!damageSource.isUnblockable() && this.isBlocking() && f > 0.0f) {
            f = (1.0f + f) * 0.5f;
        }
        f = this.applyArmorCalculations(damageSource, f);
        \u2603 = f = this.applyPotionDamageCalculations(damageSource, f);
        f = Math.max(f - this.getAbsorptionAmount(), 0.0f);
        this.setAbsorptionAmount(this.getAbsorptionAmount() - (\u2603 - f));
        if (f == 0.0f) {
            return;
        }
        this.addExhaustion(damageSource.getHungerDamage());
        \u2603 = this.getHealth();
        this.setHealth(this.getHealth() - f);
        this.getCombatTracker().trackDamage(damageSource, \u2603, f);
        if (f < 3.4028235E37f) {
            this.addStat(StatList.damageTakenStat, Math.round(f * 10.0f));
        }
    }

    public void openEditSign(TileEntitySign tileEntitySign) {
    }

    public void openEditCommandBlock(CommandBlockLogic commandBlockLogic) {
    }

    public void displayVillagerTradeGui(IMerchant iMerchant) {
    }

    public void displayGUIChest(IInventory iInventory) {
    }

    public void displayGUIHorse(EntityHorse entityHorse, IInventory iInventory) {
    }

    public void displayGui(IInteractionObject iInteractionObject) {
    }

    public void displayGUIBook(ItemStack itemStack) {
    }

    public boolean interactWith(Entity entity) {
        if (this.isSpectator()) {
            if (entity instanceof IInventory) {
                this.displayGUIChest((IInventory)((Object)entity));
            }
            return false;
        }
        ItemStack itemStack = this.getCurrentEquippedItem();
        ItemStack itemStack2 = \u2603 = itemStack != null ? itemStack.copy() : null;
        if (entity.interactFirst(this)) {
            if (itemStack != null && itemStack == this.getCurrentEquippedItem()) {
                if (itemStack.stackSize <= 0 && !this.capabilities.isCreativeMode) {
                    this.destroyCurrentEquippedItem();
                } else if (itemStack.stackSize < \u2603.stackSize && this.capabilities.isCreativeMode) {
                    itemStack.stackSize = \u2603.stackSize;
                }
            }
            return true;
        }
        if (itemStack != null && entity instanceof EntityLivingBase) {
            if (this.capabilities.isCreativeMode) {
                itemStack = \u2603;
            }
            if (itemStack.interactWithEntity(this, (EntityLivingBase)entity)) {
                if (itemStack.stackSize <= 0 && !this.capabilities.isCreativeMode) {
                    this.destroyCurrentEquippedItem();
                }
                return true;
            }
        }
        return false;
    }

    public ItemStack getCurrentEquippedItem() {
        return this.inventory.getCurrentItem();
    }

    public void destroyCurrentEquippedItem() {
        this.inventory.setInventorySlotContents(this.inventory.currentItem, null);
    }

    @Override
    public double getYOffset() {
        return -0.35;
    }

    public void attackTargetEntityWithCurrentItem(Entity entity) {
        if (!entity.canAttackWithItem()) {
            return;
        }
        if (entity.hitByEntity(this)) {
            return;
        }
        float f = (float)this.getEntityAttribute(SharedMonsterAttributes.attackDamage).getAttributeValue();
        int \u26032 = 0;
        \u2603 = 0.0f;
        \u2603 = entity instanceof EntityLivingBase ? EnchantmentHelper.getModifierForCreature(this.getHeldItem(), ((EntityLivingBase)entity).getCreatureAttribute()) : EnchantmentHelper.getModifierForCreature(this.getHeldItem(), EnumCreatureAttribute.UNDEFINED);
        \u26032 += EnchantmentHelper.getKnockbackModifier(this);
        if (this.isSprinting()) {
            ++\u26032;
        }
        if (f > 0.0f || \u2603 > 0.0f) {
            boolean bl = \u2603 = this.fallDistance > 0.0f && !this.onGround && !this.isOnLadder() && !this.isInWater() && !this.isPotionActive(Potion.blindness) && this.ridingEntity == null && entity instanceof EntityLivingBase;
            if (\u2603 && f > 0.0f) {
                f *= 1.5f;
            }
            f += \u2603;
            boolean bl2 = false;
            int \u26033 = EnchantmentHelper.getFireAspectModifier(this);
            if (entity instanceof EntityLivingBase && \u26033 > 0 && !entity.isBurning()) {
                bl2 = true;
                entity.setFire(1);
            }
            double \u26034 = entity.motionX;
            double \u26035 = entity.motionY;
            double \u26036 = entity.motionZ;
            \u2603 = entity.attackEntityFrom(DamageSource.causePlayerDamage(this), f);
            if (\u2603) {
                if (\u26032 > 0) {
                    entity.addVelocity(-MathHelper.sin(this.rotationYaw * (float)Math.PI / 180.0f) * (float)\u26032 * 0.5f, 0.1, MathHelper.cos(this.rotationYaw * (float)Math.PI / 180.0f) * (float)\u26032 * 0.5f);
                    this.motionX *= 0.6;
                    this.motionZ *= 0.6;
                    this.setSprinting(false);
                }
                if (entity instanceof EntityPlayerMP && entity.velocityChanged) {
                    ((EntityPlayerMP)entity).playerNetServerHandler.sendPacket(new S12PacketEntityVelocity(entity));
                    entity.velocityChanged = false;
                    entity.motionX = \u26034;
                    entity.motionY = \u26035;
                    entity.motionZ = \u26036;
                }
                if (\u2603) {
                    this.onCriticalHit(entity);
                }
                if (\u2603 > 0.0f) {
                    this.onEnchantmentCritical(entity);
                }
                if (f >= 18.0f) {
                    this.triggerAchievement(AchievementList.overkill);
                }
                this.setLastAttacker(entity);
                if (entity instanceof EntityLivingBase) {
                    EnchantmentHelper.applyThornEnchantments((EntityLivingBase)entity, this);
                }
                EnchantmentHelper.applyArthropodEnchantments(this, entity);
                ItemStack itemStack = this.getCurrentEquippedItem();
                Entity \u26037 = entity;
                if (entity instanceof EntityDragonPart && (\u2603 = ((EntityDragonPart)entity).entityDragonObj) instanceof EntityLivingBase) {
                    \u26037 = (EntityLivingBase)((Object)\u2603);
                }
                if (itemStack != null && \u26037 instanceof EntityLivingBase) {
                    itemStack.hitEntity((EntityLivingBase)\u26037, this);
                    if (itemStack.stackSize <= 0) {
                        this.destroyCurrentEquippedItem();
                    }
                }
                if (entity instanceof EntityLivingBase) {
                    this.addStat(StatList.damageDealtStat, Math.round(f * 10.0f));
                    if (\u26033 > 0) {
                        entity.setFire(\u26033 * 4);
                    }
                }
                this.addExhaustion(0.3f);
            } else if (bl2) {
                entity.extinguish();
            }
        }
    }

    public void onCriticalHit(Entity entity) {
    }

    public void onEnchantmentCritical(Entity entity) {
    }

    public void respawnPlayer() {
    }

    @Override
    public void setDead() {
        super.setDead();
        this.inventoryContainer.onContainerClosed(this);
        if (this.openContainer != null) {
            this.openContainer.onContainerClosed(this);
        }
    }

    @Override
    public boolean isEntityInsideOpaqueBlock() {
        return !this.sleeping && super.isEntityInsideOpaqueBlock();
    }

    public boolean isUser() {
        return false;
    }

    public GameProfile getGameProfile() {
        return this.gameProfile;
    }

    public EnumStatus trySleep(BlockPos blockPos) {
        if (!this.worldObj.isRemote) {
            if (this.isPlayerSleeping() || !this.isEntityAlive()) {
                return EnumStatus.OTHER_PROBLEM;
            }
            if (!this.worldObj.provider.isSurfaceWorld()) {
                return EnumStatus.NOT_POSSIBLE_HERE;
            }
            if (this.worldObj.isDaytime()) {
                return EnumStatus.NOT_POSSIBLE_NOW;
            }
            if (Math.abs(this.posX - (double)blockPos.getX()) > 3.0 || Math.abs(this.posY - (double)blockPos.getY()) > 2.0 || Math.abs(this.posZ - (double)blockPos.getZ()) > 3.0) {
                return EnumStatus.TOO_FAR_AWAY;
            }
            double d = 8.0;
            \u2603 = 5.0;
            List<EntityMob> \u26032 = this.worldObj.getEntitiesWithinAABB(EntityMob.class, new AxisAlignedBB((double)blockPos.getX() - d, (double)blockPos.getY() - \u2603, (double)blockPos.getZ() - d, (double)blockPos.getX() + d, (double)blockPos.getY() + \u2603, (double)blockPos.getZ() + d));
            if (!\u26032.isEmpty()) {
                return EnumStatus.NOT_SAFE;
            }
        }
        if (this.isRiding()) {
            this.mountEntity(null);
        }
        this.setSize(0.2f, 0.2f);
        if (this.worldObj.isBlockLoaded(blockPos)) {
            EnumFacing \u26033 = this.worldObj.getBlockState(blockPos).getValue(BlockDirectional.FACING);
            float \u26034 = 0.5f;
            float \u26035 = 0.5f;
            switch (\u26033) {
                case SOUTH: {
                    \u26035 = 0.9f;
                    break;
                }
                case NORTH: {
                    \u26035 = 0.1f;
                    break;
                }
                case WEST: {
                    \u26034 = 0.1f;
                    break;
                }
                case EAST: {
                    \u26034 = 0.9f;
                }
            }
            this.func_175139_a(\u26033);
            this.setPosition((float)blockPos.getX() + \u26034, (float)blockPos.getY() + 0.6875f, (float)blockPos.getZ() + \u26035);
        } else {
            this.setPosition((float)blockPos.getX() + 0.5f, (float)blockPos.getY() + 0.6875f, (float)blockPos.getZ() + 0.5f);
        }
        this.sleeping = true;
        this.sleepTimer = 0;
        this.playerLocation = blockPos;
        this.motionY = 0.0;
        this.motionZ = 0.0;
        this.motionX = 0.0;
        if (!this.worldObj.isRemote) {
            this.worldObj.updateAllPlayersSleepingFlag();
        }
        return EnumStatus.OK;
    }

    private void func_175139_a(EnumFacing enumFacing) {
        this.renderOffsetX = 0.0f;
        this.renderOffsetZ = 0.0f;
        switch (enumFacing) {
            case SOUTH: {
                this.renderOffsetZ = -1.8f;
                break;
            }
            case NORTH: {
                this.renderOffsetZ = 1.8f;
                break;
            }
            case WEST: {
                this.renderOffsetX = 1.8f;
                break;
            }
            case EAST: {
                this.renderOffsetX = -1.8f;
            }
        }
    }

    public void wakeUpPlayer(boolean bl, boolean bl22, boolean bl3) {
        boolean bl22;
        this.setSize(0.6f, 1.8f);
        IBlockState iBlockState = this.worldObj.getBlockState(this.playerLocation);
        if (this.playerLocation != null && iBlockState.getBlock() == Blocks.bed) {
            this.worldObj.setBlockState(this.playerLocation, iBlockState.withProperty(BlockBed.OCCUPIED, false), 4);
            BlockPos blockPos = BlockBed.getSafeExitLocation(this.worldObj, this.playerLocation, 0);
            if (blockPos == null) {
                blockPos = this.playerLocation.up();
            }
            this.setPosition((float)blockPos.getX() + 0.5f, (float)blockPos.getY() + 0.1f, (float)blockPos.getZ() + 0.5f);
        }
        this.sleeping = false;
        if (!this.worldObj.isRemote && bl22) {
            this.worldObj.updateAllPlayersSleepingFlag();
        }
        int n = this.sleepTimer = bl ? 0 : 100;
        if (bl3) {
            this.setSpawnPoint(this.playerLocation, false);
        }
    }

    private boolean isInBed() {
        return this.worldObj.getBlockState(this.playerLocation).getBlock() == Blocks.bed;
    }

    public static BlockPos getBedSpawnLocation(World world2, BlockPos blockPos, boolean bl) {
        World world2;
        Block block = world2.getBlockState(blockPos).getBlock();
        if (block != Blocks.bed) {
            if (!bl) {
                return null;
            }
            boolean bl2 = block.canSpawnInBlock();
            \u2603 = world2.getBlockState(blockPos.up()).getBlock().canSpawnInBlock();
            if (bl2 && \u2603) {
                return blockPos;
            }
            return null;
        }
        return BlockBed.getSafeExitLocation(world2, blockPos, 0);
    }

    public float getBedOrientationInDegrees() {
        if (this.playerLocation != null) {
            EnumFacing enumFacing = this.worldObj.getBlockState(this.playerLocation).getValue(BlockDirectional.FACING);
            switch (enumFacing) {
                case SOUTH: {
                    return 90.0f;
                }
                case WEST: {
                    return 0.0f;
                }
                case NORTH: {
                    return 270.0f;
                }
                case EAST: {
                    return 180.0f;
                }
            }
        }
        return 0.0f;
    }

    @Override
    public boolean isPlayerSleeping() {
        return this.sleeping;
    }

    public boolean isPlayerFullyAsleep() {
        return this.sleeping && this.sleepTimer >= 100;
    }

    public int getSleepTimer() {
        return this.sleepTimer;
    }

    public void addChatComponentMessage(IChatComponent iChatComponent) {
    }

    public BlockPos getBedLocation() {
        return this.spawnChunk;
    }

    public boolean isSpawnForced() {
        return this.spawnForced;
    }

    public void setSpawnPoint(BlockPos blockPos, boolean bl) {
        if (blockPos != null) {
            this.spawnChunk = blockPos;
            this.spawnForced = bl;
        } else {
            this.spawnChunk = null;
            this.spawnForced = false;
        }
    }

    public void triggerAchievement(StatBase statBase) {
        this.addStat(statBase, 1);
    }

    public void addStat(StatBase statBase, int n) {
    }

    public void func_175145_a(StatBase statBase) {
    }

    @Override
    public void jump() {
        super.jump();
        this.triggerAchievement(StatList.jumpStat);
        if (this.isSprinting()) {
            this.addExhaustion(0.8f);
        } else {
            this.addExhaustion(0.2f);
        }
    }

    @Override
    public void moveEntityWithHeading(float f4, float f2) {
        double d = this.posX;
        \u2603 = this.posY;
        \u2603 = this.posZ;
        if (this.capabilities.isFlying && this.ridingEntity == null) {
            \u2603 = this.motionY;
            float f3 = this.jumpMovementFactor;
            this.jumpMovementFactor = this.capabilities.getFlySpeed() * (float)(this.isSprinting() ? 2 : 1);
            super.moveEntityWithHeading(f4, f2);
            this.motionY = \u2603 * 0.6;
            this.jumpMovementFactor = f3;
        } else {
            float f4;
            super.moveEntityWithHeading(f4, f2);
        }
        this.addMovementStat(this.posX - d, this.posY - \u2603, this.posZ - \u2603);
    }

    @Override
    public float getAIMoveSpeed() {
        return (float)this.getEntityAttribute(SharedMonsterAttributes.movementSpeed).getAttributeValue();
    }

    public void addMovementStat(double d4, double d2, double d3) {
        if (this.ridingEntity != null) {
            return;
        }
        if (this.isInsideOfMaterial(Material.water)) {
            int n = Math.round(MathHelper.sqrt_double(d4 * d4 + d2 * d2 + d3 * d3) * 100.0f);
            if (n > 0) {
                this.addStat(StatList.distanceDoveStat, n);
                this.addExhaustion(0.015f * (float)n * 0.01f);
            }
        } else if (this.isInWater()) {
            double d4;
            int \u26032 = Math.round(MathHelper.sqrt_double(d4 * d4 + d3 * d3) * 100.0f);
            if (\u26032 > 0) {
                this.addStat(StatList.distanceSwumStat, \u26032);
                this.addExhaustion(0.015f * (float)\u26032 * 0.01f);
            }
        } else if (this.isOnLadder()) {
            if (d2 > 0.0) {
                this.addStat(StatList.distanceClimbedStat, (int)Math.round(d2 * 100.0));
            }
        } else if (this.onGround) {
            int \u26033 = Math.round(MathHelper.sqrt_double(d4 * d4 + d3 * d3) * 100.0f);
            if (\u26033 > 0) {
                this.addStat(StatList.distanceWalkedStat, \u26033);
                if (this.isSprinting()) {
                    this.addStat(StatList.distanceSprintedStat, \u26033);
                    this.addExhaustion(0.099999994f * (float)\u26033 * 0.01f);
                } else {
                    if (this.isSneaking()) {
                        this.addStat(StatList.distanceCrouchedStat, \u26033);
                    }
                    this.addExhaustion(0.01f * (float)\u26033 * 0.01f);
                }
            }
        } else {
            int \u26034 = Math.round(MathHelper.sqrt_double(d4 * d4 + d3 * d3) * 100.0f);
            if (\u26034 > 25) {
                this.addStat(StatList.distanceFlownStat, \u26034);
            }
        }
    }

    private void addMountedMovementStat(double d, double d2, double d3) {
        if (this.ridingEntity != null && (\u2603 = Math.round(MathHelper.sqrt_double(d * d + d2 * d2 + d3 * d3) * 100.0f)) > 0) {
            if (this.ridingEntity instanceof EntityMinecart) {
                this.addStat(StatList.distanceByMinecartStat, \u2603);
                if (this.startMinecartRidingCoordinate == null) {
                    this.startMinecartRidingCoordinate = new BlockPos(this);
                } else if (this.startMinecartRidingCoordinate.distanceSq(MathHelper.floor_double(this.posX), MathHelper.floor_double(this.posY), MathHelper.floor_double(this.posZ)) >= 1000000.0) {
                    this.triggerAchievement(AchievementList.onARail);
                }
            } else if (this.ridingEntity instanceof EntityBoat) {
                this.addStat(StatList.distanceByBoatStat, \u2603);
            } else if (this.ridingEntity instanceof EntityPig) {
                this.addStat(StatList.distanceByPigStat, \u2603);
            } else if (this.ridingEntity instanceof EntityHorse) {
                this.addStat(StatList.distanceByHorseStat, \u2603);
            }
        }
    }

    @Override
    public void fall(float f, float f2) {
        if (this.capabilities.allowFlying) {
            return;
        }
        if (f >= 2.0f) {
            this.addStat(StatList.distanceFallenStat, (int)Math.round((double)f * 100.0));
        }
        super.fall(f, f2);
    }

    @Override
    protected void resetHeight() {
        if (!this.isSpectator()) {
            super.resetHeight();
        }
    }

    @Override
    protected String getFallSoundString(int n) {
        if (n > 4) {
            return "game.player.hurt.fall.big";
        }
        return "game.player.hurt.fall.small";
    }

    @Override
    public void onKillEntity(EntityLivingBase entityLivingBase) {
        if (entityLivingBase instanceof IMob) {
            this.triggerAchievement(AchievementList.killEnemy);
        }
        if ((\u2603 = EntityList.entityEggs.get(EntityList.getEntityID(entityLivingBase))) != null) {
            this.triggerAchievement(\u2603.field_151512_d);
        }
    }

    @Override
    public void setInWeb() {
        if (!this.capabilities.isFlying) {
            super.setInWeb();
        }
    }

    @Override
    public ItemStack getCurrentArmor(int n) {
        return this.inventory.armorItemInSlot(n);
    }

    public void addExperience(int n) {
        this.addScore(n);
        \u2603 = Integer.MAX_VALUE - this.experienceTotal;
        if (n > \u2603) {
            n = \u2603;
        }
        this.experience += (float)n / (float)this.xpBarCap();
        this.experienceTotal += n;
        while (this.experience >= 1.0f) {
            this.experience = (this.experience - 1.0f) * (float)this.xpBarCap();
            this.addExperienceLevel(1);
            this.experience /= (float)this.xpBarCap();
        }
    }

    public int getXPSeed() {
        return this.xpSeed;
    }

    public void removeExperienceLevel(int n) {
        this.experienceLevel -= n;
        if (this.experienceLevel < 0) {
            this.experienceLevel = 0;
            this.experience = 0.0f;
            this.experienceTotal = 0;
        }
        this.xpSeed = this.rand.nextInt();
    }

    public void addExperienceLevel(int n) {
        this.experienceLevel += n;
        if (this.experienceLevel < 0) {
            this.experienceLevel = 0;
            this.experience = 0.0f;
            this.experienceTotal = 0;
        }
        if (n > 0 && this.experienceLevel % 5 == 0 && (float)this.lastXPSound < (float)this.ticksExisted - 100.0f) {
            float f = this.experienceLevel > 30 ? 1.0f : (float)this.experienceLevel / 30.0f;
            this.worldObj.playSoundAtEntity(this, "random.levelup", f * 0.75f, 1.0f);
            this.lastXPSound = this.ticksExisted;
        }
    }

    public int xpBarCap() {
        if (this.experienceLevel >= 30) {
            return 112 + (this.experienceLevel - 30) * 9;
        }
        if (this.experienceLevel >= 15) {
            return 37 + (this.experienceLevel - 15) * 5;
        }
        return 7 + this.experienceLevel * 2;
    }

    public void addExhaustion(float f) {
        if (this.capabilities.disableDamage) {
            return;
        }
        if (!this.worldObj.isRemote) {
            this.foodStats.addExhaustion(f);
        }
    }

    public FoodStats getFoodStats() {
        return this.foodStats;
    }

    public boolean canEat(boolean bl) {
        return (bl || this.foodStats.needFood()) && !this.capabilities.disableDamage;
    }

    public boolean shouldHeal() {
        return this.getHealth() > 0.0f && this.getHealth() < this.getMaxHealth();
    }

    public void setItemInUse(ItemStack itemStack, int n) {
        if (itemStack == this.itemInUse) {
            return;
        }
        this.itemInUse = itemStack;
        this.itemInUseCount = n;
        if (!this.worldObj.isRemote) {
            this.setEating(true);
        }
    }

    public boolean isAllowEdit() {
        return this.capabilities.allowEdit;
    }

    public boolean canPlayerEdit(BlockPos blockPos, EnumFacing enumFacing, ItemStack itemStack) {
        if (this.capabilities.allowEdit) {
            return true;
        }
        if (itemStack == null) {
            return false;
        }
        BlockPos blockPos2 = blockPos.offset(enumFacing.getOpposite());
        Block \u26032 = this.worldObj.getBlockState(blockPos2).getBlock();
        return itemStack.canPlaceOn(\u26032) || itemStack.canEditBlocks();
    }

    @Override
    protected int getExperiencePoints(EntityPlayer entityPlayer) {
        if (this.worldObj.getGameRules().getBoolean("keepInventory")) {
            return 0;
        }
        int n = this.experienceLevel * 7;
        if (n > 100) {
            return 100;
        }
        return n;
    }

    @Override
    protected boolean isPlayer() {
        return true;
    }

    @Override
    public boolean getAlwaysRenderNameTagForRender() {
        return true;
    }

    public void clonePlayer(EntityPlayer entityPlayer, boolean bl) {
        if (bl) {
            this.inventory.copyInventory(entityPlayer.inventory);
            this.setHealth(entityPlayer.getHealth());
            this.foodStats = entityPlayer.foodStats;
            this.experienceLevel = entityPlayer.experienceLevel;
            this.experienceTotal = entityPlayer.experienceTotal;
            this.experience = entityPlayer.experience;
            this.setScore(entityPlayer.getScore());
            this.lastPortalPos = entityPlayer.lastPortalPos;
            this.lastPortalVec = entityPlayer.lastPortalVec;
            this.teleportDirection = entityPlayer.teleportDirection;
        } else if (this.worldObj.getGameRules().getBoolean("keepInventory")) {
            this.inventory.copyInventory(entityPlayer.inventory);
            this.experienceLevel = entityPlayer.experienceLevel;
            this.experienceTotal = entityPlayer.experienceTotal;
            this.experience = entityPlayer.experience;
            this.setScore(entityPlayer.getScore());
        }
        this.xpSeed = entityPlayer.xpSeed;
        this.theInventoryEnderChest = entityPlayer.theInventoryEnderChest;
        this.getDataWatcher().updateObject(10, entityPlayer.getDataWatcher().getWatchableObjectByte(10));
    }

    @Override
    protected boolean canTriggerWalking() {
        return !this.capabilities.isFlying;
    }

    public void sendPlayerAbilities() {
    }

    public void setGameType(WorldSettings.GameType gameType) {
    }

    @Override
    public String getName() {
        return this.gameProfile.getName();
    }

    public InventoryEnderChest getInventoryEnderChest() {
        return this.theInventoryEnderChest;
    }

    @Override
    public ItemStack getEquipmentInSlot(int n) {
        if (n == 0) {
            return this.inventory.getCurrentItem();
        }
        return this.inventory.armorInventory[n - 1];
    }

    @Override
    public ItemStack getHeldItem() {
        return this.inventory.getCurrentItem();
    }

    @Override
    public void setCurrentItemOrArmor(int n, ItemStack itemStack) {
        this.inventory.armorInventory[n] = itemStack;
    }

    @Override
    public boolean isInvisibleToPlayer(EntityPlayer entityPlayer) {
        if (!this.isInvisible()) {
            return false;
        }
        if (entityPlayer.isSpectator()) {
            return false;
        }
        Team team = this.getTeam();
        return team == null || entityPlayer == null || entityPlayer.getTeam() != team || !team.getSeeFriendlyInvisiblesEnabled();
    }

    public abstract boolean isSpectator();

    @Override
    public ItemStack[] getInventory() {
        return this.inventory.armorInventory;
    }

    @Override
    public boolean isPushedByWater() {
        return !this.capabilities.isFlying;
    }

    public Scoreboard getWorldScoreboard() {
        return this.worldObj.getScoreboard();
    }

    @Override
    public Team getTeam() {
        return this.getWorldScoreboard().getPlayersTeam(this.getName());
    }

    @Override
    public IChatComponent getDisplayName() {
        ChatComponentText chatComponentText = new ChatComponentText(ScorePlayerTeam.formatPlayerName(this.getTeam(), this.getName()));
        chatComponentText.getChatStyle().setChatClickEvent(new ClickEvent(ClickEvent.Action.SUGGEST_COMMAND, "/msg " + this.getName() + " "));
        chatComponentText.getChatStyle().setChatHoverEvent(this.getHoverEvent());
        chatComponentText.getChatStyle().setInsertion(this.getName());
        return chatComponentText;
    }

    @Override
    public float getEyeHeight() {
        float f = 1.62f;
        if (this.isPlayerSleeping()) {
            f = 0.2f;
        }
        if (this.isSneaking()) {
            f -= 0.08f;
        }
        return f;
    }

    @Override
    public void setAbsorptionAmount(float f) {
        if (f < 0.0f) {
            f = 0.0f;
        }
        this.getDataWatcher().updateObject(17, Float.valueOf(f));
    }

    @Override
    public float getAbsorptionAmount() {
        return this.getDataWatcher().getWatchableObjectFloat(17);
    }

    public static UUID getUUID(GameProfile gameProfile) {
        UUID uUID = gameProfile.getId();
        if (uUID == null) {
            uUID = EntityPlayer.getOfflineUUID(gameProfile.getName());
        }
        return uUID;
    }

    public static UUID getOfflineUUID(String string) {
        return UUID.nameUUIDFromBytes(("OfflinePlayer:" + string).getBytes(Charsets.UTF_8));
    }

    public boolean canOpen(LockCode lockCode) {
        if (lockCode.isEmpty()) {
            return true;
        }
        ItemStack itemStack = this.getCurrentEquippedItem();
        if (itemStack != null && itemStack.hasDisplayName()) {
            return itemStack.getDisplayName().equals(lockCode.getLock());
        }
        return false;
    }

    public boolean isWearing(EnumPlayerModelParts enumPlayerModelParts) {
        return (this.getDataWatcher().getWatchableObjectByte(10) & enumPlayerModelParts.getPartMask()) == enumPlayerModelParts.getPartMask();
    }

    @Override
    public boolean sendCommandFeedback() {
        return MinecraftServer.getServer().worldServers[0].getGameRules().getBoolean("sendCommandFeedback");
    }

    @Override
    public boolean replaceItemInInventory(int n, ItemStack itemStack) {
        if (n >= 0 && n < this.inventory.mainInventory.length) {
            this.inventory.setInventorySlotContents(n, itemStack);
            return true;
        }
        int n2 = n - 100;
        if (n2 >= 0 && n2 < this.inventory.armorInventory.length) {
            \u2603 = n2 + 1;
            if (itemStack != null && itemStack.getItem() != null && (itemStack.getItem() instanceof ItemArmor ? EntityLiving.getArmorPosition(itemStack) != \u2603 : \u2603 != 4 || itemStack.getItem() != Items.skull && !(itemStack.getItem() instanceof ItemBlock))) {
                return false;
            }
            this.inventory.setInventorySlotContents(n2 + this.inventory.mainInventory.length, itemStack);
            return true;
        }
        \u2603 = n - 200;
        if (\u2603 >= 0 && \u2603 < this.theInventoryEnderChest.getSizeInventory()) {
            this.theInventoryEnderChest.setInventorySlotContents(\u2603, itemStack);
            return true;
        }
        return false;
    }

    public boolean hasReducedDebug() {
        return this.hasReducedDebug;
    }

    public void setReducedDebug(boolean bl) {
        this.hasReducedDebug = bl;
    }

    public static enum EnumStatus {
        OK,
        NOT_POSSIBLE_HERE,
        NOT_POSSIBLE_NOW,
        TOO_FAR_AWAY,
        OTHER_PROBLEM,
        NOT_SAFE;

    }

    public static enum EnumChatVisibility {
        FULL(0, "options.chat.visibility.full"),
        SYSTEM(1, "options.chat.visibility.system"),
        HIDDEN(2, "options.chat.visibility.hidden");

        private static final EnumChatVisibility[] ID_LOOKUP;
        private final int chatVisibility;
        private final String resourceKey;

        private EnumChatVisibility(int n2, String string2) {
            this.chatVisibility = n2;
            this.resourceKey = string2;
        }

        public int getChatVisibility() {
            return this.chatVisibility;
        }

        public static EnumChatVisibility getEnumChatVisibility(int n) {
            return ID_LOOKUP[n % ID_LOOKUP.length];
        }

        public String getResourceKey() {
            return this.resourceKey;
        }

        static {
            ID_LOOKUP = new EnumChatVisibility[EnumChatVisibility.values().length];
            EnumChatVisibility[] enumChatVisibilityArray = EnumChatVisibility.values();
            int \u26032 = enumChatVisibilityArray.length;
            for (int i = 0; i < \u26032; ++i) {
                EnumChatVisibility.ID_LOOKUP[\u2603.chatVisibility] = \u2603 = enumChatVisibilityArray[i];
            }
        }
    }
}

