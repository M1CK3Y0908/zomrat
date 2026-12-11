/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.entity.item;

import java.util.List;
import net.minecraft.block.Block;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.item.EntityMinecart;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.projectile.EntityArrow;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemArmor;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTBase;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.util.BlockPos;
import net.minecraft.util.DamageSource;
import net.minecraft.util.EnumParticleTypes;
import net.minecraft.util.Rotations;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;

public class EntityArmorStand
extends EntityLivingBase {
    private static final Rotations DEFAULT_HEAD_ROTATION = new Rotations(0.0f, 0.0f, 0.0f);
    private static final Rotations DEFAULT_BODY_ROTATION = new Rotations(0.0f, 0.0f, 0.0f);
    private static final Rotations DEFAULT_LEFTARM_ROTATION = new Rotations(-10.0f, 0.0f, -10.0f);
    private static final Rotations DEFAULT_RIGHTARM_ROTATION = new Rotations(-15.0f, 0.0f, 10.0f);
    private static final Rotations DEFAULT_LEFTLEG_ROTATION = new Rotations(-1.0f, 0.0f, -1.0f);
    private static final Rotations DEFAULT_RIGHTLEG_ROTATION = new Rotations(1.0f, 0.0f, 1.0f);
    private final ItemStack[] contents = new ItemStack[5];
    private boolean canInteract;
    private long punchCooldown;
    private int disabledSlots;
    private boolean field_181028_bj;
    private Rotations headRotation = DEFAULT_HEAD_ROTATION;
    private Rotations bodyRotation = DEFAULT_BODY_ROTATION;
    private Rotations leftArmRotation = DEFAULT_LEFTARM_ROTATION;
    private Rotations rightArmRotation = DEFAULT_RIGHTARM_ROTATION;
    private Rotations leftLegRotation = DEFAULT_LEFTLEG_ROTATION;
    private Rotations rightLegRotation = DEFAULT_RIGHTLEG_ROTATION;

    public EntityArmorStand(World world) {
        super(world);
        this.setSilent(true);
        this.noClip = this.hasNoGravity();
        this.setSize(0.5f, 1.975f);
    }

    public EntityArmorStand(World world, double d, double d2, double d3) {
        this(world);
        this.setPosition(d, d2, d3);
    }

    @Override
    public boolean isServerWorld() {
        return super.isServerWorld() && !this.hasNoGravity();
    }

    @Override
    protected void entityInit() {
        super.entityInit();
        this.dataWatcher.addObject(10, (byte)0);
        this.dataWatcher.addObject(11, DEFAULT_HEAD_ROTATION);
        this.dataWatcher.addObject(12, DEFAULT_BODY_ROTATION);
        this.dataWatcher.addObject(13, DEFAULT_LEFTARM_ROTATION);
        this.dataWatcher.addObject(14, DEFAULT_RIGHTARM_ROTATION);
        this.dataWatcher.addObject(15, DEFAULT_LEFTLEG_ROTATION);
        this.dataWatcher.addObject(16, DEFAULT_RIGHTLEG_ROTATION);
    }

    @Override
    public ItemStack getHeldItem() {
        return this.contents[0];
    }

    @Override
    public ItemStack getEquipmentInSlot(int n) {
        return this.contents[n];
    }

    @Override
    public ItemStack getCurrentArmor(int n) {
        return this.contents[n + 1];
    }

    @Override
    public void setCurrentItemOrArmor(int n, ItemStack itemStack) {
        this.contents[n] = itemStack;
    }

    @Override
    public ItemStack[] getInventory() {
        return this.contents;
    }

    @Override
    public boolean replaceItemInInventory(int n3, ItemStack itemStack2) {
        ItemStack itemStack2;
        if (n3 == 99) {
            int n2 = 0;
        } else {
            int n3;
            n2 = n3 - 100 + 1;
            if (n2 < 0 || n2 >= this.contents.length) {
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
    public void writeEntityToNBT(NBTTagCompound nBTTagCompound2) {
        NBTTagCompound nBTTagCompound2;
        super.writeEntityToNBT(nBTTagCompound2);
        NBTTagList nBTTagList = new NBTTagList();
        for (int i = 0; i < this.contents.length; ++i) {
            NBTTagCompound nBTTagCompound3 = new NBTTagCompound();
            if (this.contents[i] != null) {
                this.contents[i].writeToNBT(nBTTagCompound3);
            }
            nBTTagList.appendTag(nBTTagCompound3);
        }
        nBTTagCompound2.setTag("Equipment", nBTTagList);
        if (this.getAlwaysRenderNameTag() && (this.getCustomNameTag() == null || this.getCustomNameTag().length() == 0)) {
            nBTTagCompound2.setBoolean("CustomNameVisible", this.getAlwaysRenderNameTag());
        }
        nBTTagCompound2.setBoolean("Invisible", this.isInvisible());
        nBTTagCompound2.setBoolean("Small", this.isSmall());
        nBTTagCompound2.setBoolean("ShowArms", this.getShowArms());
        nBTTagCompound2.setInteger("DisabledSlots", this.disabledSlots);
        nBTTagCompound2.setBoolean("NoGravity", this.hasNoGravity());
        nBTTagCompound2.setBoolean("NoBasePlate", this.hasNoBasePlate());
        if (this.hasMarker()) {
            nBTTagCompound2.setBoolean("Marker", this.hasMarker());
        }
        nBTTagCompound2.setTag("Pose", this.readPoseFromNBT());
    }

    @Override
    public void readEntityFromNBT(NBTTagCompound nBTTagCompound2) {
        NBTTagCompound nBTTagCompound2;
        NBTBase \u26032;
        super.readEntityFromNBT(nBTTagCompound2);
        if (nBTTagCompound2.hasKey("Equipment", 9)) {
            \u26032 = nBTTagCompound2.getTagList("Equipment", 10);
            for (int i = 0; i < this.contents.length; ++i) {
                this.contents[i] = ItemStack.loadItemStackFromNBT(\u26032.getCompoundTagAt(i));
            }
        }
        this.setInvisible(nBTTagCompound2.getBoolean("Invisible"));
        this.setSmall(nBTTagCompound2.getBoolean("Small"));
        this.setShowArms(nBTTagCompound2.getBoolean("ShowArms"));
        this.disabledSlots = nBTTagCompound2.getInteger("DisabledSlots");
        this.setNoGravity(nBTTagCompound2.getBoolean("NoGravity"));
        this.setNoBasePlate(nBTTagCompound2.getBoolean("NoBasePlate"));
        this.setMarker(nBTTagCompound2.getBoolean("Marker"));
        this.field_181028_bj = !this.hasMarker();
        this.noClip = this.hasNoGravity();
        \u26032 = nBTTagCompound2.getCompoundTag("Pose");
        this.writePoseToNBT((NBTTagCompound)\u26032);
    }

    private void writePoseToNBT(NBTTagCompound nBTTagCompound) {
        NBTTagList nBTTagList = nBTTagCompound.getTagList("Head", 5);
        if (nBTTagList.tagCount() > 0) {
            this.setHeadRotation(new Rotations(nBTTagList));
        } else {
            this.setHeadRotation(DEFAULT_HEAD_ROTATION);
        }
        \u2603 = nBTTagCompound.getTagList("Body", 5);
        if (\u2603.tagCount() > 0) {
            this.setBodyRotation(new Rotations(\u2603));
        } else {
            this.setBodyRotation(DEFAULT_BODY_ROTATION);
        }
        \u2603 = nBTTagCompound.getTagList("LeftArm", 5);
        if (\u2603.tagCount() > 0) {
            this.setLeftArmRotation(new Rotations(\u2603));
        } else {
            this.setLeftArmRotation(DEFAULT_LEFTARM_ROTATION);
        }
        \u2603 = nBTTagCompound.getTagList("RightArm", 5);
        if (\u2603.tagCount() > 0) {
            this.setRightArmRotation(new Rotations(\u2603));
        } else {
            this.setRightArmRotation(DEFAULT_RIGHTARM_ROTATION);
        }
        \u2603 = nBTTagCompound.getTagList("LeftLeg", 5);
        if (\u2603.tagCount() > 0) {
            this.setLeftLegRotation(new Rotations(\u2603));
        } else {
            this.setLeftLegRotation(DEFAULT_LEFTLEG_ROTATION);
        }
        \u2603 = nBTTagCompound.getTagList("RightLeg", 5);
        if (\u2603.tagCount() > 0) {
            this.setRightLegRotation(new Rotations(\u2603));
        } else {
            this.setRightLegRotation(DEFAULT_RIGHTLEG_ROTATION);
        }
    }

    private NBTTagCompound readPoseFromNBT() {
        NBTTagCompound nBTTagCompound = new NBTTagCompound();
        if (!DEFAULT_HEAD_ROTATION.equals(this.headRotation)) {
            nBTTagCompound.setTag("Head", this.headRotation.writeToNBT());
        }
        if (!DEFAULT_BODY_ROTATION.equals(this.bodyRotation)) {
            nBTTagCompound.setTag("Body", this.bodyRotation.writeToNBT());
        }
        if (!DEFAULT_LEFTARM_ROTATION.equals(this.leftArmRotation)) {
            nBTTagCompound.setTag("LeftArm", this.leftArmRotation.writeToNBT());
        }
        if (!DEFAULT_RIGHTARM_ROTATION.equals(this.rightArmRotation)) {
            nBTTagCompound.setTag("RightArm", this.rightArmRotation.writeToNBT());
        }
        if (!DEFAULT_LEFTLEG_ROTATION.equals(this.leftLegRotation)) {
            nBTTagCompound.setTag("LeftLeg", this.leftLegRotation.writeToNBT());
        }
        if (!DEFAULT_RIGHTLEG_ROTATION.equals(this.rightLegRotation)) {
            nBTTagCompound.setTag("RightLeg", this.rightLegRotation.writeToNBT());
        }
        return nBTTagCompound;
    }

    @Override
    public boolean canBePushed() {
        return false;
    }

    @Override
    protected void collideWithEntity(Entity entity) {
    }

    @Override
    protected void collideWithNearbyEntities() {
        List<Entity> list = this.worldObj.getEntitiesWithinAABBExcludingEntity(this, this.getEntityBoundingBox());
        if (list != null && !list.isEmpty()) {
            for (int i = 0; i < list.size(); ++i) {
                Entity entity = list.get(i);
                if (!(entity instanceof EntityMinecart) || ((EntityMinecart)entity).getMinecartType() != EntityMinecart.EnumMinecartType.RIDEABLE || !(this.getDistanceSqToEntity(entity) <= 0.2)) continue;
                entity.applyEntityCollision(this);
            }
        }
    }

    /*
     * Unable to fully structure code
     */
    @Override
    public boolean interactAt(EntityPlayer \u2603, Vec3 \u2603) {
        block21: {
            block22: {
                block20: {
                    if (this.hasMarker()) {
                        return false;
                    }
                    if (this.worldObj.isRemote || \u2603.isSpectator()) {
                        return true;
                    }
                    \u2603 = 0;
                    \u2603 = \u2603.getCurrentEquippedItem();
                    v0 = \u2603 = \u2603 != null;
                    if (\u2603 && \u2603.getItem() instanceof ItemArmor) {
                        \u2603 = (ItemArmor)\u2603.getItem();
                        if (\u2603.armorType == 3) {
                            \u2603 = 1;
                        } else if (\u2603.armorType == 2) {
                            \u2603 = 2;
                        } else if (\u2603.armorType == 1) {
                            \u2603 = 3;
                        } else if (\u2603.armorType == 0) {
                            \u2603 = 4;
                        }
                    }
                    if (\u2603 && (\u2603.getItem() == Items.skull || \u2603.getItem() == Item.getItemFromBlock(Blocks.pumpkin))) {
                        \u2603 = 4;
                    }
                    \u2603 = 0.1;
                    \u2603 = 0.9;
                    \u2603 = 0.4;
                    \u2603 = 1.6;
                    \u2603 = 0;
                    \u2603 = this.isSmall();
                    v1 = \u2603 = \u2603 != false ? \u2603.yCoord * 2.0 : \u2603.yCoord;
                    if (!(\u2603 >= 0.1)) break block20;
                    v2 = \u2603 != false ? 0.8 : 0.45;
                    if (!(\u2603 < 0.1 + v2) || this.contents[1] == null) break block20;
                    \u2603 = 1;
                    break block21;
                }
                v3 = \u2603 != false ? 0.3 : 0.0;
                if (!(\u2603 >= 0.9 + v3)) break block22;
                v4 = \u2603 != false ? 1.0 : 0.7;
                if (!(\u2603 < 0.9 + v4) || this.contents[3] == null) break block22;
                \u2603 = 3;
                break block21;
            }
            if (!(\u2603 >= 0.4)) ** GOTO lbl-1000
            v5 = \u2603 != false ? 1.0 : 0.8;
            if (\u2603 < 0.4 + v5 && this.contents[2] != null) {
                \u2603 = 2;
            } else if (\u2603 >= 1.6 && this.contents[4] != null) {
                \u2603 = 4;
            }
        }
        v6 = \u2603 = this.contents[\u2603] != null;
        if (((this.disabledSlots & 1 << \u2603) != 0 || (this.disabledSlots & 1 << \u2603) != 0) && (this.disabledSlots & 1 << (\u2603 = \u2603)) != 0) {
            if ((this.disabledSlots & 1) != 0) {
                return true;
            }
            \u2603 = 0;
        }
        if (\u2603 && \u2603 == 0 && !this.getShowArms()) {
            return true;
        }
        if (\u2603) {
            this.func_175422_a(\u2603, \u2603);
        } else if (\u2603) {
            this.func_175422_a(\u2603, \u2603);
        }
        return true;
    }

    private void func_175422_a(EntityPlayer entityPlayer, int n) {
        ItemStack itemStack = this.contents[n];
        if (itemStack != null && (this.disabledSlots & 1 << n + 8) != 0) {
            return;
        }
        if (itemStack == null && (this.disabledSlots & 1 << n + 16) != 0) {
            return;
        }
        int \u26032 = entityPlayer.inventory.currentItem;
        \u2603 = entityPlayer.inventory.getStackInSlot(\u26032);
        if (entityPlayer.capabilities.isCreativeMode && (itemStack == null || itemStack.getItem() == Item.getItemFromBlock(Blocks.air)) && \u2603 != null) {
            \u2603 = \u2603.copy();
            \u2603.stackSize = 1;
            this.setCurrentItemOrArmor(n, \u2603);
            return;
        }
        if (\u2603 != null && \u2603.stackSize > 1) {
            if (itemStack != null) {
                return;
            }
            \u2603 = \u2603.copy();
            \u2603.stackSize = 1;
            this.setCurrentItemOrArmor(n, \u2603);
            --\u2603.stackSize;
            return;
        }
        this.setCurrentItemOrArmor(n, \u2603);
        entityPlayer.inventory.setInventorySlotContents(\u26032, itemStack);
    }

    @Override
    public boolean attackEntityFrom(DamageSource damageSource, float f) {
        if (this.worldObj.isRemote) {
            return false;
        }
        if (DamageSource.outOfWorld.equals(damageSource)) {
            this.setDead();
            return false;
        }
        if (this.isEntityInvulnerable(damageSource) || this.canInteract || this.hasMarker()) {
            return false;
        }
        if (damageSource.isExplosion()) {
            this.dropContents();
            this.setDead();
            return false;
        }
        if (DamageSource.inFire.equals(damageSource)) {
            if (!this.isBurning()) {
                this.setFire(5);
            } else {
                this.damageArmorStand(0.15f);
            }
            return false;
        }
        if (DamageSource.onFire.equals(damageSource) && this.getHealth() > 0.5f) {
            this.damageArmorStand(4.0f);
            return false;
        }
        boolean bl = "arrow".equals(damageSource.getDamageType());
        \u2603 = "player".equals(damageSource.getDamageType());
        if (!\u2603 && !bl) {
            return false;
        }
        if (damageSource.getSourceOfDamage() instanceof EntityArrow) {
            damageSource.getSourceOfDamage().setDead();
        }
        if (damageSource.getEntity() instanceof EntityPlayer && !((EntityPlayer)damageSource.getEntity()).capabilities.allowEdit) {
            return false;
        }
        if (damageSource.isCreativePlayer()) {
            this.playParticles();
            this.setDead();
            return false;
        }
        long \u26032 = this.worldObj.getTotalWorldTime();
        if (\u26032 - this.punchCooldown <= 5L || bl) {
            this.dropBlock();
            this.playParticles();
            this.setDead();
        } else {
            this.punchCooldown = \u26032;
        }
        return false;
    }

    @Override
    public boolean isInRangeToRenderDist(double d) {
        \u2603 = this.getEntityBoundingBox().getAverageEdgeLength() * 4.0;
        if (Double.isNaN(\u2603) || \u2603 == 0.0) {
            \u2603 = 4.0;
        }
        return d < (\u2603 *= 64.0) * \u2603;
    }

    private void playParticles() {
        if (this.worldObj instanceof WorldServer) {
            ((WorldServer)this.worldObj).spawnParticle(EnumParticleTypes.BLOCK_DUST, this.posX, this.posY + (double)this.height / 1.5, this.posZ, 10, (double)(this.width / 4.0f), (double)(this.height / 4.0f), (double)(this.width / 4.0f), 0.05, Block.getStateId(Blocks.planks.getDefaultState()));
        }
    }

    private void damageArmorStand(float f) {
        \u2603 = this.getHealth();
        if ((\u2603 -= f) <= 0.5f) {
            this.dropContents();
            this.setDead();
        } else {
            this.setHealth(\u2603);
        }
    }

    private void dropBlock() {
        Block.spawnAsEntity(this.worldObj, new BlockPos(this), new ItemStack(Items.armor_stand));
        this.dropContents();
    }

    private void dropContents() {
        for (int i = 0; i < this.contents.length; ++i) {
            if (this.contents[i] == null || this.contents[i].stackSize <= 0) continue;
            if (this.contents[i] != null) {
                Block.spawnAsEntity(this.worldObj, new BlockPos(this).up(), this.contents[i]);
            }
            this.contents[i] = null;
        }
    }

    @Override
    protected float updateDistance(float f, float f2) {
        this.prevRenderYawOffset = this.prevRotationYaw;
        this.renderYawOffset = this.rotationYaw;
        return 0.0f;
    }

    @Override
    public float getEyeHeight() {
        return this.isChild() ? this.height * 0.5f : this.height * 0.9f;
    }

    @Override
    public void moveEntityWithHeading(float f, float f2) {
        if (this.hasNoGravity()) {
            return;
        }
        super.moveEntityWithHeading(f, f2);
    }

    @Override
    public void onUpdate() {
        super.onUpdate();
        Rotations rotations = this.dataWatcher.getWatchableObjectRotations(11);
        if (!this.headRotation.equals(rotations)) {
            this.setHeadRotation(rotations);
        }
        if (!this.bodyRotation.equals(\u2603 = this.dataWatcher.getWatchableObjectRotations(12))) {
            this.setBodyRotation(\u2603);
        }
        if (!this.leftArmRotation.equals(\u2603 = this.dataWatcher.getWatchableObjectRotations(13))) {
            this.setLeftArmRotation(\u2603);
        }
        if (!this.rightArmRotation.equals(\u2603 = this.dataWatcher.getWatchableObjectRotations(14))) {
            this.setRightArmRotation(\u2603);
        }
        if (!this.leftLegRotation.equals(\u2603 = this.dataWatcher.getWatchableObjectRotations(15))) {
            this.setLeftLegRotation(\u2603);
        }
        if (!this.rightLegRotation.equals(\u2603 = this.dataWatcher.getWatchableObjectRotations(16))) {
            this.setRightLegRotation(\u2603);
        }
        boolean \u26032 = this.hasMarker();
        if (!this.field_181028_bj && \u26032) {
            this.func_181550_a(false);
        } else if (this.field_181028_bj && !\u26032) {
            this.func_181550_a(true);
        } else {
            return;
        }
        this.field_181028_bj = \u26032;
    }

    private void func_181550_a(boolean bl) {
        double d = this.posX;
        \u2603 = this.posY;
        \u2603 = this.posZ;
        if (bl) {
            this.setSize(0.5f, 1.975f);
        } else {
            this.setSize(0.0f, 0.0f);
        }
        this.setPosition(d, \u2603, \u2603);
    }

    @Override
    protected void updatePotionMetadata() {
        this.setInvisible(this.canInteract);
    }

    @Override
    public void setInvisible(boolean bl) {
        this.canInteract = bl;
        super.setInvisible(bl);
    }

    @Override
    public boolean isChild() {
        return this.isSmall();
    }

    @Override
    public void onKillCommand() {
        this.setDead();
    }

    @Override
    public boolean isImmuneToExplosions() {
        return this.isInvisible();
    }

    private void setSmall(boolean bl) {
        byte by = this.dataWatcher.getWatchableObjectByte(10);
        by = bl ? (byte)(by | 1) : (byte)(by & 0xFFFFFFFE);
        this.dataWatcher.updateObject(10, by);
    }

    public boolean isSmall() {
        return (this.dataWatcher.getWatchableObjectByte(10) & 1) != 0;
    }

    private void setNoGravity(boolean bl) {
        byte by = this.dataWatcher.getWatchableObjectByte(10);
        by = bl ? (byte)(by | 2) : (byte)(by & 0xFFFFFFFD);
        this.dataWatcher.updateObject(10, by);
    }

    public boolean hasNoGravity() {
        return (this.dataWatcher.getWatchableObjectByte(10) & 2) != 0;
    }

    private void setShowArms(boolean bl) {
        byte by = this.dataWatcher.getWatchableObjectByte(10);
        by = bl ? (byte)(by | 4) : (byte)(by & 0xFFFFFFFB);
        this.dataWatcher.updateObject(10, by);
    }

    public boolean getShowArms() {
        return (this.dataWatcher.getWatchableObjectByte(10) & 4) != 0;
    }

    private void setNoBasePlate(boolean bl) {
        byte by = this.dataWatcher.getWatchableObjectByte(10);
        by = bl ? (byte)(by | 8) : (byte)(by & 0xFFFFFFF7);
        this.dataWatcher.updateObject(10, by);
    }

    public boolean hasNoBasePlate() {
        return (this.dataWatcher.getWatchableObjectByte(10) & 8) != 0;
    }

    private void setMarker(boolean bl) {
        byte by = this.dataWatcher.getWatchableObjectByte(10);
        by = bl ? (byte)(by | 0x10) : (byte)(by & 0xFFFFFFEF);
        this.dataWatcher.updateObject(10, by);
    }

    public boolean hasMarker() {
        return (this.dataWatcher.getWatchableObjectByte(10) & 0x10) != 0;
    }

    public void setHeadRotation(Rotations rotations) {
        this.headRotation = rotations;
        this.dataWatcher.updateObject(11, rotations);
    }

    public void setBodyRotation(Rotations rotations) {
        this.bodyRotation = rotations;
        this.dataWatcher.updateObject(12, rotations);
    }

    public void setLeftArmRotation(Rotations rotations) {
        this.leftArmRotation = rotations;
        this.dataWatcher.updateObject(13, rotations);
    }

    public void setRightArmRotation(Rotations rotations) {
        this.rightArmRotation = rotations;
        this.dataWatcher.updateObject(14, rotations);
    }

    public void setLeftLegRotation(Rotations rotations) {
        this.leftLegRotation = rotations;
        this.dataWatcher.updateObject(15, rotations);
    }

    public void setRightLegRotation(Rotations rotations) {
        this.rightLegRotation = rotations;
        this.dataWatcher.updateObject(16, rotations);
    }

    public Rotations getHeadRotation() {
        return this.headRotation;
    }

    public Rotations getBodyRotation() {
        return this.bodyRotation;
    }

    public Rotations getLeftArmRotation() {
        return this.leftArmRotation;
    }

    public Rotations getRightArmRotation() {
        return this.rightArmRotation;
    }

    public Rotations getLeftLegRotation() {
        return this.leftLegRotation;
    }

    public Rotations getRightLegRotation() {
        return this.rightLegRotation;
    }

    @Override
    public boolean canBeCollidedWith() {
        return super.canBeCollidedWith() && !this.hasMarker();
    }
}

