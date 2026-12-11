/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.apache.logging.log4j.LogManager
 *  org.apache.logging.log4j.Logger
 */
package net.minecraft.entity.item;

import net.minecraft.block.material.Material;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.stats.AchievementList;
import net.minecraft.util.BlockPos;
import net.minecraft.util.DamageSource;
import net.minecraft.util.MathHelper;
import net.minecraft.util.StatCollector;
import net.minecraft.world.World;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class EntityItem
extends Entity {
    private static final Logger logger = LogManager.getLogger();
    private int age;
    private int delayBeforeCanPickup;
    private int health = 5;
    private String thrower;
    private String owner;
    public float hoverStart = (float)(Math.random() * Math.PI * 2.0);

    public EntityItem(World world, double d, double d2, double d3) {
        super(world);
        this.setSize(0.25f, 0.25f);
        this.setPosition(d, d2, d3);
        this.rotationYaw = (float)(Math.random() * 360.0);
        this.motionX = (float)(Math.random() * (double)0.2f - (double)0.1f);
        this.motionY = 0.2f;
        this.motionZ = (float)(Math.random() * (double)0.2f - (double)0.1f);
    }

    public EntityItem(World world, double d, double d2, double d3, ItemStack itemStack) {
        this(world, d, d2, d3);
        this.setEntityItemStack(itemStack);
    }

    @Override
    protected boolean canTriggerWalking() {
        return false;
    }

    public EntityItem(World world) {
        super(world);
        this.setSize(0.25f, 0.25f);
        this.setEntityItemStack(new ItemStack(Blocks.air, 0));
    }

    @Override
    protected void entityInit() {
        this.getDataWatcher().addObjectByDataType(10, 5);
    }

    @Override
    public void onUpdate() {
        boolean bl;
        if (this.getEntityItem() == null) {
            this.setDead();
            return;
        }
        super.onUpdate();
        if (this.delayBeforeCanPickup > 0 && this.delayBeforeCanPickup != Short.MAX_VALUE) {
            --this.delayBeforeCanPickup;
        }
        this.prevPosX = this.posX;
        this.prevPosY = this.posY;
        this.prevPosZ = this.posZ;
        this.motionY -= (double)0.04f;
        this.noClip = this.pushOutOfBlocks(this.posX, (this.getEntityBoundingBox().minY + this.getEntityBoundingBox().maxY) / 2.0, this.posZ);
        this.moveEntity(this.motionX, this.motionY, this.motionZ);
        boolean bl2 = bl = (int)this.prevPosX != (int)this.posX || (int)this.prevPosY != (int)this.posY || (int)this.prevPosZ != (int)this.posZ;
        if (bl || this.ticksExisted % 25 == 0) {
            if (this.worldObj.getBlockState(new BlockPos(this)).getBlock().getMaterial() == Material.lava) {
                this.motionY = 0.2f;
                this.motionX = (this.rand.nextFloat() - this.rand.nextFloat()) * 0.2f;
                this.motionZ = (this.rand.nextFloat() - this.rand.nextFloat()) * 0.2f;
                this.playSound("random.fizz", 0.4f, 2.0f + this.rand.nextFloat() * 0.4f);
            }
            if (!this.worldObj.isRemote) {
                this.searchForOtherItemsNearby();
            }
        }
        float \u26032 = 0.98f;
        if (this.onGround) {
            \u26032 = this.worldObj.getBlockState((BlockPos)new BlockPos((int)MathHelper.floor_double((double)this.posX), (int)(MathHelper.floor_double((double)this.getEntityBoundingBox().minY) - 1), (int)MathHelper.floor_double((double)this.posZ))).getBlock().slipperiness * 0.98f;
        }
        this.motionX *= (double)\u26032;
        this.motionY *= (double)0.98f;
        this.motionZ *= (double)\u26032;
        if (this.onGround) {
            this.motionY *= -0.5;
        }
        if (this.age != Short.MIN_VALUE) {
            ++this.age;
        }
        this.handleWaterMovement();
        if (!this.worldObj.isRemote && this.age >= 6000) {
            this.setDead();
        }
    }

    private void searchForOtherItemsNearby() {
        for (EntityItem entityItem : this.worldObj.getEntitiesWithinAABB(EntityItem.class, this.getEntityBoundingBox().expand(0.5, 0.0, 0.5))) {
            this.combineItems(entityItem);
        }
    }

    private boolean combineItems(EntityItem entityItem) {
        if (entityItem == this) {
            return false;
        }
        if (!entityItem.isEntityAlive() || !this.isEntityAlive()) {
            return false;
        }
        ItemStack itemStack = this.getEntityItem();
        \u2603 = entityItem.getEntityItem();
        if (this.delayBeforeCanPickup == Short.MAX_VALUE || entityItem.delayBeforeCanPickup == Short.MAX_VALUE) {
            return false;
        }
        if (this.age == Short.MIN_VALUE || entityItem.age == Short.MIN_VALUE) {
            return false;
        }
        if (\u2603.getItem() != itemStack.getItem()) {
            return false;
        }
        if (\u2603.hasTagCompound() ^ itemStack.hasTagCompound()) {
            return false;
        }
        if (\u2603.hasTagCompound() && !\u2603.getTagCompound().equals(itemStack.getTagCompound())) {
            return false;
        }
        if (\u2603.getItem() == null) {
            return false;
        }
        if (\u2603.getItem().getHasSubtypes() && \u2603.getMetadata() != itemStack.getMetadata()) {
            return false;
        }
        if (\u2603.stackSize < itemStack.stackSize) {
            return entityItem.combineItems(this);
        }
        if (\u2603.stackSize + itemStack.stackSize > \u2603.getMaxStackSize()) {
            return false;
        }
        \u2603.stackSize += itemStack.stackSize;
        entityItem.delayBeforeCanPickup = Math.max(entityItem.delayBeforeCanPickup, this.delayBeforeCanPickup);
        entityItem.age = Math.min(entityItem.age, this.age);
        entityItem.setEntityItemStack(\u2603);
        this.setDead();
        return true;
    }

    public void setAgeToCreativeDespawnTime() {
        this.age = 4800;
    }

    @Override
    public boolean handleWaterMovement() {
        if (this.worldObj.handleMaterialAcceleration(this.getEntityBoundingBox(), Material.water, this)) {
            if (!this.inWater && !this.firstUpdate) {
                this.resetHeight();
            }
            this.inWater = true;
        } else {
            this.inWater = false;
        }
        return this.inWater;
    }

    @Override
    protected void dealFireDamage(int n) {
        this.attackEntityFrom(DamageSource.inFire, n);
    }

    @Override
    public boolean attackEntityFrom(DamageSource damageSource, float f) {
        if (this.isEntityInvulnerable(damageSource)) {
            return false;
        }
        if (this.getEntityItem() != null && this.getEntityItem().getItem() == Items.nether_star && damageSource.isExplosion()) {
            return false;
        }
        this.setBeenAttacked();
        this.health = (int)((float)this.health - f);
        if (this.health <= 0) {
            this.setDead();
        }
        return false;
    }

    @Override
    public void writeEntityToNBT(NBTTagCompound nBTTagCompound) {
        nBTTagCompound.setShort("Health", (byte)this.health);
        nBTTagCompound.setShort("Age", (short)this.age);
        nBTTagCompound.setShort("PickupDelay", (short)this.delayBeforeCanPickup);
        if (this.getThrower() != null) {
            nBTTagCompound.setString("Thrower", this.thrower);
        }
        if (this.getOwner() != null) {
            nBTTagCompound.setString("Owner", this.owner);
        }
        if (this.getEntityItem() != null) {
            nBTTagCompound.setTag("Item", this.getEntityItem().writeToNBT(new NBTTagCompound()));
        }
    }

    @Override
    public void readEntityFromNBT(NBTTagCompound nBTTagCompound) {
        this.health = nBTTagCompound.getShort("Health") & 0xFF;
        this.age = nBTTagCompound.getShort("Age");
        if (nBTTagCompound.hasKey("PickupDelay")) {
            this.delayBeforeCanPickup = nBTTagCompound.getShort("PickupDelay");
        }
        if (nBTTagCompound.hasKey("Owner")) {
            this.owner = nBTTagCompound.getString("Owner");
        }
        if (nBTTagCompound.hasKey("Thrower")) {
            this.thrower = nBTTagCompound.getString("Thrower");
        }
        \u2603 = nBTTagCompound.getCompoundTag("Item");
        this.setEntityItemStack(ItemStack.loadItemStackFromNBT(\u2603));
        if (this.getEntityItem() == null) {
            this.setDead();
        }
    }

    @Override
    public void onCollideWithPlayer(EntityPlayer entityPlayer) {
        if (this.worldObj.isRemote) {
            return;
        }
        ItemStack itemStack = this.getEntityItem();
        int \u26032 = itemStack.stackSize;
        if (this.delayBeforeCanPickup == 0 && (this.owner == null || 6000 - this.age <= 200 || this.owner.equals(entityPlayer.getName())) && entityPlayer.inventory.addItemStackToInventory(itemStack)) {
            if (itemStack.getItem() == Item.getItemFromBlock(Blocks.log)) {
                entityPlayer.triggerAchievement(AchievementList.mineWood);
            }
            if (itemStack.getItem() == Item.getItemFromBlock(Blocks.log2)) {
                entityPlayer.triggerAchievement(AchievementList.mineWood);
            }
            if (itemStack.getItem() == Items.leather) {
                entityPlayer.triggerAchievement(AchievementList.killCow);
            }
            if (itemStack.getItem() == Items.diamond) {
                entityPlayer.triggerAchievement(AchievementList.diamonds);
            }
            if (itemStack.getItem() == Items.blaze_rod) {
                entityPlayer.triggerAchievement(AchievementList.blazeRod);
            }
            if (itemStack.getItem() == Items.diamond && this.getThrower() != null && (\u2603 = this.worldObj.getPlayerEntityByName(this.getThrower())) != null && \u2603 != entityPlayer) {
                \u2603.triggerAchievement(AchievementList.diamondsToYou);
            }
            if (!this.isSilent()) {
                this.worldObj.playSoundAtEntity(entityPlayer, "random.pop", 0.2f, ((this.rand.nextFloat() - this.rand.nextFloat()) * 0.7f + 1.0f) * 2.0f);
            }
            entityPlayer.onItemPickup(this, \u26032);
            if (itemStack.stackSize <= 0) {
                this.setDead();
            }
        }
    }

    @Override
    public String getName() {
        if (this.hasCustomName()) {
            return this.getCustomNameTag();
        }
        return StatCollector.translateToLocal("item." + this.getEntityItem().getUnlocalizedName());
    }

    @Override
    public boolean canAttackWithItem() {
        return false;
    }

    @Override
    public void travelToDimension(int n) {
        super.travelToDimension(n);
        if (!this.worldObj.isRemote) {
            this.searchForOtherItemsNearby();
        }
    }

    public ItemStack getEntityItem() {
        ItemStack itemStack = this.getDataWatcher().getWatchableObjectItemStack(10);
        if (itemStack == null) {
            if (this.worldObj != null) {
                logger.error("Item entity " + this.getEntityId() + " has no item?!");
            }
            return new ItemStack(Blocks.stone);
        }
        return itemStack;
    }

    public void setEntityItemStack(ItemStack itemStack) {
        this.getDataWatcher().updateObject(10, itemStack);
        this.getDataWatcher().setObjectWatched(10);
    }

    public String getOwner() {
        return this.owner;
    }

    public void setOwner(String string) {
        this.owner = string;
    }

    public String getThrower() {
        return this.thrower;
    }

    public void setThrower(String string) {
        this.thrower = string;
    }

    public int getAge() {
        return this.age;
    }

    public void setDefaultPickupDelay() {
        this.delayBeforeCanPickup = 10;
    }

    public void setNoPickupDelay() {
        this.delayBeforeCanPickup = 0;
    }

    public void setInfinitePickupDelay() {
        this.delayBeforeCanPickup = Short.MAX_VALUE;
    }

    public void setPickupDelay(int n) {
        this.delayBeforeCanPickup = n;
    }

    public boolean cannotPickup() {
        return this.delayBeforeCanPickup > 0;
    }

    public void setNoDespawn() {
        this.age = -6000;
    }

    public void func_174870_v() {
        this.setInfinitePickupDelay();
        this.age = 5999;
    }
}

