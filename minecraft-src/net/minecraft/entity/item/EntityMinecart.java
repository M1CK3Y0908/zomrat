/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.google.common.collect.Maps
 */
package net.minecraft.entity.item;

import com.google.common.collect.Maps;
import java.util.Map;
import net.minecraft.block.Block;
import net.minecraft.block.BlockRailBase;
import net.minecraft.block.BlockRailPowered;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.EntityMinecartCommandBlock;
import net.minecraft.entity.ai.EntityMinecartMobSpawner;
import net.minecraft.entity.item.EntityMinecartChest;
import net.minecraft.entity.item.EntityMinecartEmpty;
import net.minecraft.entity.item.EntityMinecartFurnace;
import net.minecraft.entity.item.EntityMinecartHopper;
import net.minecraft.entity.item.EntityMinecartTNT;
import net.minecraft.entity.monster.EntityIronGolem;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.BlockPos;
import net.minecraft.util.ChatComponentText;
import net.minecraft.util.ChatComponentTranslation;
import net.minecraft.util.DamageSource;
import net.minecraft.util.IChatComponent;
import net.minecraft.util.MathHelper;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.Vec3;
import net.minecraft.world.IWorldNameable;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;

public abstract class EntityMinecart
extends Entity
implements IWorldNameable {
    private boolean isInReverse;
    private String entityName;
    private static final int[][][] matrix = new int[][][]{new int[][]{{0, 0, -1}, {0, 0, 1}}, new int[][]{{-1, 0, 0}, {1, 0, 0}}, new int[][]{{-1, -1, 0}, {1, 0, 0}}, new int[][]{{-1, 0, 0}, {1, -1, 0}}, new int[][]{{0, 0, -1}, {0, -1, 1}}, new int[][]{{0, -1, -1}, {0, 0, 1}}, new int[][]{{0, 0, 1}, {1, 0, 0}}, new int[][]{{0, 0, 1}, {-1, 0, 0}}, new int[][]{{0, 0, -1}, {-1, 0, 0}}, new int[][]{{0, 0, -1}, {1, 0, 0}}};
    private int turnProgress;
    private double minecartX;
    private double minecartY;
    private double minecartZ;
    private double minecartYaw;
    private double minecartPitch;
    private double velocityX;
    private double velocityY;
    private double velocityZ;

    public EntityMinecart(World world) {
        super(world);
        this.preventEntitySpawning = true;
        this.setSize(0.98f, 0.7f);
    }

    public static EntityMinecart getMinecart(World world, double d, double d2, double d3, EnumMinecartType enumMinecartType) {
        switch (enumMinecartType) {
            case CHEST: {
                return new EntityMinecartChest(world, d, d2, d3);
            }
            case FURNACE: {
                return new EntityMinecartFurnace(world, d, d2, d3);
            }
            case TNT: {
                return new EntityMinecartTNT(world, d, d2, d3);
            }
            case SPAWNER: {
                return new EntityMinecartMobSpawner(world, d, d2, d3);
            }
            case HOPPER: {
                return new EntityMinecartHopper(world, d, d2, d3);
            }
            case COMMAND_BLOCK: {
                return new EntityMinecartCommandBlock(world, d, d2, d3);
            }
        }
        return new EntityMinecartEmpty(world, d, d2, d3);
    }

    @Override
    protected boolean canTriggerWalking() {
        return false;
    }

    @Override
    protected void entityInit() {
        this.dataWatcher.addObject(17, new Integer(0));
        this.dataWatcher.addObject(18, new Integer(1));
        this.dataWatcher.addObject(19, new Float(0.0f));
        this.dataWatcher.addObject(20, new Integer(0));
        this.dataWatcher.addObject(21, new Integer(6));
        this.dataWatcher.addObject(22, (byte)0);
    }

    @Override
    public AxisAlignedBB getCollisionBox(Entity entity) {
        if (entity.canBePushed()) {
            return entity.getEntityBoundingBox();
        }
        return null;
    }

    @Override
    public AxisAlignedBB getCollisionBoundingBox() {
        return null;
    }

    @Override
    public boolean canBePushed() {
        return true;
    }

    public EntityMinecart(World world, double d, double d2, double d3) {
        this(world);
        this.setPosition(d, d2, d3);
        this.motionX = 0.0;
        this.motionY = 0.0;
        this.motionZ = 0.0;
        this.prevPosX = d;
        this.prevPosY = d2;
        this.prevPosZ = d3;
    }

    @Override
    public double getMountedYOffset() {
        return 0.0;
    }

    @Override
    public boolean attackEntityFrom(DamageSource damageSource, float f) {
        if (this.worldObj.isRemote || this.isDead) {
            return true;
        }
        if (this.isEntityInvulnerable(damageSource)) {
            return false;
        }
        this.setRollingDirection(-this.getRollingDirection());
        this.setRollingAmplitude(10);
        this.setBeenAttacked();
        this.setDamage(this.getDamage() + f * 10.0f);
        boolean bl = \u2603 = damageSource.getEntity() instanceof EntityPlayer && ((EntityPlayer)damageSource.getEntity()).capabilities.isCreativeMode;
        if (\u2603 || this.getDamage() > 40.0f) {
            if (this.riddenByEntity != null) {
                this.riddenByEntity.mountEntity(null);
            }
            if (!\u2603 || this.hasCustomName()) {
                this.killMinecart(damageSource);
            } else {
                this.setDead();
            }
        }
        return true;
    }

    public void killMinecart(DamageSource damageSource) {
        this.setDead();
        if (this.worldObj.getGameRules().getBoolean("doEntityDrops")) {
            ItemStack itemStack = new ItemStack(Items.minecart, 1);
            if (this.entityName != null) {
                itemStack.setStackDisplayName(this.entityName);
            }
            this.entityDropItem(itemStack, 0.0f);
        }
    }

    @Override
    public void performHurtAnimation() {
        this.setRollingDirection(-this.getRollingDirection());
        this.setRollingAmplitude(10);
        this.setDamage(this.getDamage() + this.getDamage() * 10.0f);
    }

    @Override
    public boolean canBeCollidedWith() {
        return !this.isDead;
    }

    @Override
    public void setDead() {
        super.setDead();
    }

    @Override
    public void onUpdate() {
        int \u26032;
        if (this.getRollingAmplitude() > 0) {
            this.setRollingAmplitude(this.getRollingAmplitude() - 1);
        }
        if (this.getDamage() > 0.0f) {
            this.setDamage(this.getDamage() - 1.0f);
        }
        if (this.posY < -64.0) {
            this.kill();
        }
        if (!this.worldObj.isRemote && this.worldObj instanceof WorldServer) {
            this.worldObj.theProfiler.startSection("portal");
            MinecraftServer minecraftServer = ((WorldServer)this.worldObj).getMinecraftServer();
            \u26032 = this.getMaxInPortalTime();
            if (this.inPortal) {
                if (minecraftServer.getAllowNether()) {
                    if (this.ridingEntity == null && this.portalCounter++ >= \u26032) {
                        this.portalCounter = \u26032;
                        this.timeUntilPortal = this.getPortalCooldown();
                        int n = this.worldObj.provider.getDimensionId() == -1 ? 0 : -1;
                        this.travelToDimension(n);
                    }
                    this.inPortal = false;
                }
            } else {
                if (this.portalCounter > 0) {
                    this.portalCounter -= 4;
                }
                if (this.portalCounter < 0) {
                    this.portalCounter = 0;
                }
            }
            if (this.timeUntilPortal > 0) {
                --this.timeUntilPortal;
            }
            this.worldObj.theProfiler.endSection();
        }
        if (this.worldObj.isRemote) {
            if (this.turnProgress > 0) {
                double d = this.posX + (this.minecartX - this.posX) / (double)this.turnProgress;
                \u2603 = this.posY + (this.minecartY - this.posY) / (double)this.turnProgress;
                \u2603 = this.posZ + (this.minecartZ - this.posZ) / (double)this.turnProgress;
                \u2603 = MathHelper.wrapAngleTo180_double(this.minecartYaw - (double)this.rotationYaw);
                this.rotationYaw = (float)((double)this.rotationYaw + \u2603 / (double)this.turnProgress);
                this.rotationPitch = (float)((double)this.rotationPitch + (this.minecartPitch - (double)this.rotationPitch) / (double)this.turnProgress);
                --this.turnProgress;
                this.setPosition(d, \u2603, \u2603);
                this.setRotation(this.rotationYaw, this.rotationPitch);
            } else {
                this.setPosition(this.posX, this.posY, this.posZ);
                this.setRotation(this.rotationYaw, this.rotationPitch);
            }
            return;
        }
        this.prevPosX = this.posX;
        this.prevPosY = this.posY;
        this.prevPosZ = this.posZ;
        this.motionY -= (double)0.04f;
        int n = MathHelper.floor_double(this.posX);
        if (BlockRailBase.isRailBlock(this.worldObj, new BlockPos(n, (\u26032 = MathHelper.floor_double(this.posY)) - 1, n = MathHelper.floor_double(this.posZ)))) {
            --\u26032;
        }
        if (BlockRailBase.isRailBlock(\u2603 = this.worldObj.getBlockState(\u2603 = new BlockPos(n, \u26032, n)))) {
            this.func_180460_a(\u2603, \u2603);
            if (\u2603.getBlock() == Blocks.activator_rail) {
                this.onActivatorRailPass(n, \u26032, n, \u2603.getValue(BlockRailPowered.POWERED));
            }
        } else {
            this.moveDerailedMinecart();
        }
        this.doBlockCollisions();
        this.rotationPitch = 0.0f;
        double \u26033 = this.prevPosX - this.posX;
        double \u26034 = this.prevPosZ - this.posZ;
        if (\u26033 * \u26033 + \u26034 * \u26034 > 0.001) {
            this.rotationYaw = (float)(MathHelper.atan2(\u26034, \u26033) * 180.0 / Math.PI);
            if (this.isInReverse) {
                this.rotationYaw += 180.0f;
            }
        }
        if ((\u2603 = (double)MathHelper.wrapAngleTo180_float(this.rotationYaw - this.prevRotationYaw)) < -170.0 || \u2603 >= 170.0) {
            this.rotationYaw += 180.0f;
            this.isInReverse = !this.isInReverse;
        }
        this.setRotation(this.rotationYaw, this.rotationPitch);
        for (Entity entity : this.worldObj.getEntitiesWithinAABBExcludingEntity(this, this.getEntityBoundingBox().expand(0.2f, 0.0, 0.2f))) {
            if (entity == this.riddenByEntity || !entity.canBePushed() || !(entity instanceof EntityMinecart)) continue;
            entity.applyEntityCollision(this);
        }
        if (this.riddenByEntity != null && this.riddenByEntity.isDead) {
            if (this.riddenByEntity.ridingEntity == this) {
                this.riddenByEntity.ridingEntity = null;
            }
            this.riddenByEntity = null;
        }
        this.handleWaterMovement();
    }

    protected double getMaximumSpeed() {
        return 0.4;
    }

    public void onActivatorRailPass(int n, int n2, int n3, boolean bl) {
    }

    protected void moveDerailedMinecart() {
        double d = this.getMaximumSpeed();
        this.motionX = MathHelper.clamp_double(this.motionX, -d, d);
        this.motionZ = MathHelper.clamp_double(this.motionZ, -d, d);
        if (this.onGround) {
            this.motionX *= 0.5;
            this.motionY *= 0.5;
            this.motionZ *= 0.5;
        }
        this.moveEntity(this.motionX, this.motionY, this.motionZ);
        if (!this.onGround) {
            this.motionX *= (double)0.95f;
            this.motionY *= (double)0.95f;
            this.motionZ *= (double)0.95f;
        }
    }

    protected void func_180460_a(BlockPos blockPos, IBlockState iBlockState) {
        double d;
        this.fallDistance = 0.0f;
        Vec3 vec3 = this.func_70489_a(this.posX, this.posY, this.posZ);
        this.posY = blockPos.getY();
        boolean \u26032 = false;
        boolean \u26033 = false;
        BlockRailBase \u26034 = (BlockRailBase)iBlockState.getBlock();
        if (\u26034 == Blocks.golden_rail) {
            \u26032 = iBlockState.getValue(BlockRailPowered.POWERED);
            \u26033 = !\u26032;
        }
        double \u26035 = 0.0078125;
        BlockRailBase.EnumRailDirection \u26036 = iBlockState.getValue(\u26034.getShapeProperty());
        switch (\u26036) {
            case ASCENDING_EAST: {
                this.motionX -= 0.0078125;
                this.posY += 1.0;
                break;
            }
            case ASCENDING_WEST: {
                this.motionX += 0.0078125;
                this.posY += 1.0;
                break;
            }
            case ASCENDING_NORTH: {
                this.motionZ += 0.0078125;
                this.posY += 1.0;
                break;
            }
            case ASCENDING_SOUTH: {
                this.motionZ -= 0.0078125;
                this.posY += 1.0;
            }
        }
        int[][] \u26037 = matrix[\u26036.getMetadata()];
        double \u26038 = \u26037[1][0] - \u26037[0][0];
        double \u26039 = \u26037[1][2] - \u26037[0][2];
        double \u260310 = Math.sqrt(\u26038 * \u26038 + \u26039 * \u26039);
        double \u260311 = this.motionX * \u26038 + this.motionZ * \u26039;
        if (\u260311 < 0.0) {
            \u26038 = -\u26038;
            \u26039 = -\u26039;
        }
        if ((d = Math.sqrt(this.motionX * this.motionX + this.motionZ * this.motionZ)) > 2.0) {
            d = 2.0;
        }
        this.motionX = d * \u26038 / \u260310;
        this.motionZ = d * \u26039 / \u260310;
        if (this.riddenByEntity instanceof EntityLivingBase && (\u2603 = (double)((EntityLivingBase)this.riddenByEntity).moveForward) > 0.0) {
            \u2603 = -Math.sin(this.riddenByEntity.rotationYaw * (float)Math.PI / 180.0f);
            \u2603 = Math.cos(this.riddenByEntity.rotationYaw * (float)Math.PI / 180.0f);
            \u2603 = this.motionX * this.motionX + this.motionZ * this.motionZ;
            if (\u2603 < 0.01) {
                this.motionX += \u2603 * 0.1;
                this.motionZ += \u2603 * 0.1;
                \u26033 = false;
            }
        }
        if (\u26033) {
            \u2603 = Math.sqrt(this.motionX * this.motionX + this.motionZ * this.motionZ);
            if (\u2603 < 0.03) {
                this.motionX *= 0.0;
                this.motionY *= 0.0;
                this.motionZ *= 0.0;
            } else {
                this.motionX *= 0.5;
                this.motionY *= 0.0;
                this.motionZ *= 0.5;
            }
        }
        \u2603 = 0.0;
        \u2603 = (double)blockPos.getX() + 0.5 + (double)\u26037[0][0] * 0.5;
        \u2603 = (double)blockPos.getZ() + 0.5 + (double)\u26037[0][2] * 0.5;
        \u2603 = (double)blockPos.getX() + 0.5 + (double)\u26037[1][0] * 0.5;
        \u2603 = (double)blockPos.getZ() + 0.5 + (double)\u26037[1][2] * 0.5;
        \u26038 = \u2603 - \u2603;
        \u26039 = \u2603 - \u2603;
        if (\u26038 == 0.0) {
            this.posX = (double)blockPos.getX() + 0.5;
            \u2603 = this.posZ - (double)blockPos.getZ();
        } else if (\u26039 == 0.0) {
            this.posZ = (double)blockPos.getZ() + 0.5;
            \u2603 = this.posX - (double)blockPos.getX();
        } else {
            \u2603 = this.posX - \u2603;
            \u2603 = this.posZ - \u2603;
            \u2603 = (\u2603 * \u26038 + \u2603 * \u26039) * 2.0;
        }
        this.posX = \u2603 + \u26038 * \u2603;
        this.posZ = \u2603 + \u26039 * \u2603;
        this.setPosition(this.posX, this.posY, this.posZ);
        \u2603 = this.motionX;
        \u2603 = this.motionZ;
        if (this.riddenByEntity != null) {
            \u2603 *= 0.75;
            \u2603 *= 0.75;
        }
        \u2603 = this.getMaximumSpeed();
        \u2603 = MathHelper.clamp_double(\u2603, -\u2603, \u2603);
        \u2603 = MathHelper.clamp_double(\u2603, -\u2603, \u2603);
        this.moveEntity(\u2603, 0.0, \u2603);
        if (\u26037[0][1] != 0 && MathHelper.floor_double(this.posX) - blockPos.getX() == \u26037[0][0] && MathHelper.floor_double(this.posZ) - blockPos.getZ() == \u26037[0][2]) {
            this.setPosition(this.posX, this.posY + (double)\u26037[0][1], this.posZ);
        } else if (\u26037[1][1] != 0 && MathHelper.floor_double(this.posX) - blockPos.getX() == \u26037[1][0] && MathHelper.floor_double(this.posZ) - blockPos.getZ() == \u26037[1][2]) {
            this.setPosition(this.posX, this.posY + (double)\u26037[1][1], this.posZ);
        }
        this.applyDrag();
        Vec3 \u260312 = this.func_70489_a(this.posX, this.posY, this.posZ);
        if (\u260312 != null && vec3 != null) {
            \u2603 = (vec3.yCoord - \u260312.yCoord) * 0.05;
            d = Math.sqrt(this.motionX * this.motionX + this.motionZ * this.motionZ);
            if (d > 0.0) {
                this.motionX = this.motionX / d * (d + \u2603);
                this.motionZ = this.motionZ / d * (d + \u2603);
            }
            this.setPosition(this.posX, \u260312.yCoord, this.posZ);
        }
        int \u260313 = MathHelper.floor_double(this.posX);
        int \u260314 = MathHelper.floor_double(this.posZ);
        if (\u260313 != blockPos.getX() || \u260314 != blockPos.getZ()) {
            d = Math.sqrt(this.motionX * this.motionX + this.motionZ * this.motionZ);
            this.motionX = d * (double)(\u260313 - blockPos.getX());
            this.motionZ = d * (double)(\u260314 - blockPos.getZ());
        }
        if (\u26032) {
            \u2603 = Math.sqrt(this.motionX * this.motionX + this.motionZ * this.motionZ);
            if (\u2603 > 0.01) {
                \u2603 = 0.06;
                this.motionX += this.motionX / \u2603 * \u2603;
                this.motionZ += this.motionZ / \u2603 * \u2603;
            } else if (\u26036 == BlockRailBase.EnumRailDirection.EAST_WEST) {
                if (this.worldObj.getBlockState(blockPos.west()).getBlock().isNormalCube()) {
                    this.motionX = 0.02;
                } else if (this.worldObj.getBlockState(blockPos.east()).getBlock().isNormalCube()) {
                    this.motionX = -0.02;
                }
            } else if (\u26036 == BlockRailBase.EnumRailDirection.NORTH_SOUTH) {
                if (this.worldObj.getBlockState(blockPos.north()).getBlock().isNormalCube()) {
                    this.motionZ = 0.02;
                } else if (this.worldObj.getBlockState(blockPos.south()).getBlock().isNormalCube()) {
                    this.motionZ = -0.02;
                }
            }
        }
    }

    protected void applyDrag() {
        if (this.riddenByEntity != null) {
            this.motionX *= (double)0.997f;
            this.motionY *= 0.0;
            this.motionZ *= (double)0.997f;
        } else {
            this.motionX *= (double)0.96f;
            this.motionY *= 0.0;
            this.motionZ *= (double)0.96f;
        }
    }

    @Override
    public void setPosition(double d, double d2, double d3) {
        this.posX = d;
        this.posY = d2;
        this.posZ = d3;
        float f = this.width / 2.0f;
        \u2603 = this.height;
        this.setEntityBoundingBox(new AxisAlignedBB(d - (double)f, d2, d3 - (double)f, d + (double)f, d2 + (double)\u2603, d3 + (double)f));
    }

    public Vec3 func_70495_a(double d, double \u260322, double d2, double d3) {
        int n = MathHelper.floor_double(d);
        if (BlockRailBase.isRailBlock(this.worldObj, new BlockPos(n, (\u2603 = MathHelper.floor_double(\u260322)) - 1, \u2603 = MathHelper.floor_double(d2)))) {
            --\u2603;
        }
        if (BlockRailBase.isRailBlock(\u2603 = this.worldObj.getBlockState(new BlockPos(n, \u2603, \u2603)))) {
            BlockRailBase.EnumRailDirection enumRailDirection = \u2603.getValue(((BlockRailBase)\u2603.getBlock()).getShapeProperty());
            double \u260322 = \u2603;
            if (enumRailDirection.isAscending()) {
                \u260322 = \u2603 + 1;
            }
            int[][] \u26033 = matrix[enumRailDirection.getMetadata()];
            double \u26034 = \u26033[1][0] - \u26033[0][0];
            double \u26035 = \u26033[1][2] - \u26033[0][2];
            double \u26036 = Math.sqrt(\u26034 * \u26034 + \u26035 * \u26035);
            if (\u26033[0][1] != 0 && MathHelper.floor_double(d += (\u26034 /= \u26036) * d3) - n == \u26033[0][0] && MathHelper.floor_double(d2 += (\u26035 /= \u26036) * d3) - \u2603 == \u26033[0][2]) {
                \u260322 += (double)\u26033[0][1];
            } else if (\u26033[1][1] != 0 && MathHelper.floor_double(d) - n == \u26033[1][0] && MathHelper.floor_double(d2) - \u2603 == \u26033[1][2]) {
                \u260322 += (double)\u26033[1][1];
            }
            return this.func_70489_a(d, \u260322, d2);
        }
        return null;
    }

    public Vec3 func_70489_a(double d3, double d2, double \u2603132) {
        int n = MathHelper.floor_double(d3);
        if (BlockRailBase.isRailBlock(this.worldObj, new BlockPos(n, (\u2603 = MathHelper.floor_double(d2)) - 1, n2 = MathHelper.floor_double(\u2603132)))) {
            --\u2603;
        }
        if (BlockRailBase.isRailBlock(\u2603 = this.worldObj.getBlockState(new BlockPos(n, \u2603, n2)))) {
            double \u2603132;
            double d3;
            BlockRailBase.EnumRailDirection enumRailDirection = \u2603.getValue(((BlockRailBase)\u2603.getBlock()).getShapeProperty());
            int[][] \u26032 = matrix[enumRailDirection.getMetadata()];
            double \u26033 = 0.0;
            double \u26034 = (double)n + 0.5 + (double)\u26032[0][0] * 0.5;
            double \u26035 = (double)\u2603 + 0.0625 + (double)\u26032[0][1] * 0.5;
            double \u26036 = (double)n2 + 0.5 + (double)\u26032[0][2] * 0.5;
            double \u26037 = (double)n + 0.5 + (double)\u26032[1][0] * 0.5;
            double \u26038 = (double)\u2603 + 0.0625 + (double)\u26032[1][1] * 0.5;
            double \u26039 = (double)n2 + 0.5 + (double)\u26032[1][2] * 0.5;
            double \u260310 = \u26037 - \u26034;
            double \u260311 = (\u26038 - \u26035) * 2.0;
            double \u260312 = \u26039 - \u26036;
            if (\u260310 == 0.0) {
                d3 = (double)n + 0.5;
                \u26033 = \u2603132 - (double)n2;
            } else if (\u260312 == 0.0) {
                int n2;
                \u2603132 = (double)n2 + 0.5;
                \u26033 = d3 - (double)n;
            } else {
                double \u260314 = d3 - \u26034;
                double \u260315 = \u2603132 - \u26036;
                \u26033 = (\u260314 * \u260310 + \u260315 * \u260312) * 2.0;
            }
            d3 = \u26034 + \u260310 * \u26033;
            d2 = \u26035 + \u260311 * \u26033;
            \u2603132 = \u26036 + \u260312 * \u26033;
            if (\u260311 < 0.0) {
                d2 += 1.0;
            }
            if (\u260311 > 0.0) {
                d2 += 0.5;
            }
            return new Vec3(d3, d2, \u2603132);
        }
        return null;
    }

    @Override
    protected void readEntityFromNBT(NBTTagCompound nBTTagCompound2) {
        if (nBTTagCompound2.getBoolean("CustomDisplayTile")) {
            int n = nBTTagCompound2.getInteger("DisplayData");
            if (nBTTagCompound2.hasKey("DisplayTile", 8)) {
                Block block = Block.getBlockFromName(nBTTagCompound2.getString("DisplayTile"));
                if (block == null) {
                    this.func_174899_a(Blocks.air.getDefaultState());
                } else {
                    this.func_174899_a(block.getStateFromMeta(n));
                }
            } else {
                NBTTagCompound nBTTagCompound2;
                Block \u26032 = Block.getBlockById(nBTTagCompound2.getInteger("DisplayTile"));
                if (\u26032 == null) {
                    this.func_174899_a(Blocks.air.getDefaultState());
                } else {
                    this.func_174899_a(\u26032.getStateFromMeta(n));
                }
            }
            this.setDisplayTileOffset(nBTTagCompound2.getInteger("DisplayOffset"));
        }
        if (nBTTagCompound2.hasKey("CustomName", 8) && nBTTagCompound2.getString("CustomName").length() > 0) {
            this.entityName = nBTTagCompound2.getString("CustomName");
        }
    }

    @Override
    protected void writeEntityToNBT(NBTTagCompound nBTTagCompound) {
        if (this.hasDisplayTile()) {
            nBTTagCompound.setBoolean("CustomDisplayTile", true);
            IBlockState iBlockState = this.getDisplayTile();
            ResourceLocation \u26032 = (ResourceLocation)Block.blockRegistry.getNameForObject(iBlockState.getBlock());
            nBTTagCompound.setString("DisplayTile", \u26032 == null ? "" : \u26032.toString());
            nBTTagCompound.setInteger("DisplayData", iBlockState.getBlock().getMetaFromState(iBlockState));
            nBTTagCompound.setInteger("DisplayOffset", this.getDisplayTileOffset());
        }
        if (this.entityName != null && this.entityName.length() > 0) {
            nBTTagCompound.setString("CustomName", this.entityName);
        }
    }

    @Override
    public void applyEntityCollision(Entity entity) {
        if (this.worldObj.isRemote) {
            return;
        }
        if (entity.noClip || this.noClip) {
            return;
        }
        if (entity == this.riddenByEntity) {
            return;
        }
        if (entity instanceof EntityLivingBase && !(entity instanceof EntityPlayer) && !(entity instanceof EntityIronGolem) && this.getMinecartType() == EnumMinecartType.RIDEABLE && this.motionX * this.motionX + this.motionZ * this.motionZ > 0.01 && this.riddenByEntity == null && entity.ridingEntity == null) {
            entity.mountEntity(this);
        }
        if ((d = (\u2603 = entity.posX - this.posX) * \u2603 + (\u2603 = entity.posZ - this.posZ) * \u2603) >= (double)1.0E-4f) {
            double d = MathHelper.sqrt_double(d);
            \u2603 /= d;
            \u2603 /= d;
            \u2603 = 1.0 / d;
            if (\u2603 > 1.0) {
                \u2603 = 1.0;
            }
            \u2603 *= \u2603;
            \u2603 *= \u2603;
            \u2603 *= (double)0.1f;
            \u2603 *= (double)0.1f;
            \u2603 *= (double)(1.0f - this.entityCollisionReduction);
            \u2603 *= (double)(1.0f - this.entityCollisionReduction);
            \u2603 *= 0.5;
            \u2603 *= 0.5;
            if (entity instanceof EntityMinecart) {
                \u2603 = entity.posX - this.posX;
                \u2603 = entity.posZ - this.posZ;
                Vec3 vec3 = new Vec3(\u2603, 0.0, \u2603).normalize();
                double \u26032 = Math.abs(vec3.dotProduct(\u2603 = new Vec3(MathHelper.cos(this.rotationYaw * (float)Math.PI / 180.0f), 0.0, MathHelper.sin(this.rotationYaw * (float)Math.PI / 180.0f)).normalize()));
                if (\u26032 < (double)0.8f) {
                    return;
                }
                double \u26033 = entity.motionX + this.motionX;
                double \u26034 = entity.motionZ + this.motionZ;
                if (((EntityMinecart)entity).getMinecartType() == EnumMinecartType.FURNACE && this.getMinecartType() != EnumMinecartType.FURNACE) {
                    this.motionX *= (double)0.2f;
                    this.motionZ *= (double)0.2f;
                    this.addVelocity(entity.motionX - \u2603, 0.0, entity.motionZ - \u2603);
                    entity.motionX *= (double)0.95f;
                    entity.motionZ *= (double)0.95f;
                } else if (((EntityMinecart)entity).getMinecartType() != EnumMinecartType.FURNACE && this.getMinecartType() == EnumMinecartType.FURNACE) {
                    entity.motionX *= (double)0.2f;
                    entity.motionZ *= (double)0.2f;
                    entity.addVelocity(this.motionX + \u2603, 0.0, this.motionZ + \u2603);
                    this.motionX *= (double)0.95f;
                    this.motionZ *= (double)0.95f;
                } else {
                    this.motionX *= (double)0.2f;
                    this.motionZ *= (double)0.2f;
                    this.addVelocity((\u26033 /= 2.0) - \u2603, 0.0, (\u26034 /= 2.0) - \u2603);
                    entity.motionX *= (double)0.2f;
                    entity.motionZ *= (double)0.2f;
                    entity.addVelocity(\u26033 + \u2603, 0.0, \u26034 + \u2603);
                }
            } else {
                this.addVelocity(-\u2603, 0.0, -\u2603);
                entity.addVelocity(\u2603 / 4.0, 0.0, \u2603 / 4.0);
            }
        }
    }

    @Override
    public void setPositionAndRotation2(double d, double d2, double d3, float f, float f2, int n, boolean bl) {
        this.minecartX = d;
        this.minecartY = d2;
        this.minecartZ = d3;
        this.minecartYaw = f;
        this.minecartPitch = f2;
        this.turnProgress = n + 2;
        this.motionX = this.velocityX;
        this.motionY = this.velocityY;
        this.motionZ = this.velocityZ;
    }

    @Override
    public void setVelocity(double d, double d2, double d3) {
        this.velocityX = this.motionX = d;
        this.velocityY = this.motionY = d2;
        this.velocityZ = this.motionZ = d3;
    }

    public void setDamage(float f) {
        this.dataWatcher.updateObject(19, Float.valueOf(f));
    }

    public float getDamage() {
        return this.dataWatcher.getWatchableObjectFloat(19);
    }

    public void setRollingAmplitude(int n) {
        this.dataWatcher.updateObject(17, n);
    }

    public int getRollingAmplitude() {
        return this.dataWatcher.getWatchableObjectInt(17);
    }

    public void setRollingDirection(int n) {
        this.dataWatcher.updateObject(18, n);
    }

    public int getRollingDirection() {
        return this.dataWatcher.getWatchableObjectInt(18);
    }

    public abstract EnumMinecartType getMinecartType();

    public IBlockState getDisplayTile() {
        if (!this.hasDisplayTile()) {
            return this.getDefaultDisplayTile();
        }
        return Block.getStateById(this.getDataWatcher().getWatchableObjectInt(20));
    }

    public IBlockState getDefaultDisplayTile() {
        return Blocks.air.getDefaultState();
    }

    public int getDisplayTileOffset() {
        if (!this.hasDisplayTile()) {
            return this.getDefaultDisplayTileOffset();
        }
        return this.getDataWatcher().getWatchableObjectInt(21);
    }

    public int getDefaultDisplayTileOffset() {
        return 6;
    }

    public void func_174899_a(IBlockState iBlockState) {
        this.getDataWatcher().updateObject(20, Block.getStateId(iBlockState));
        this.setHasDisplayTile(true);
    }

    public void setDisplayTileOffset(int n) {
        this.getDataWatcher().updateObject(21, n);
        this.setHasDisplayTile(true);
    }

    public boolean hasDisplayTile() {
        return this.getDataWatcher().getWatchableObjectByte(22) == 1;
    }

    public void setHasDisplayTile(boolean bl) {
        this.getDataWatcher().updateObject(22, (byte)(bl ? (char)'\u0001' : '\u0000'));
    }

    @Override
    public void setCustomNameTag(String string) {
        this.entityName = string;
    }

    @Override
    public String getName() {
        if (this.entityName != null) {
            return this.entityName;
        }
        return super.getName();
    }

    @Override
    public boolean hasCustomName() {
        return this.entityName != null;
    }

    @Override
    public String getCustomNameTag() {
        return this.entityName;
    }

    @Override
    public IChatComponent getDisplayName() {
        if (this.hasCustomName()) {
            ChatComponentText chatComponentText = new ChatComponentText(this.entityName);
            chatComponentText.getChatStyle().setChatHoverEvent(this.getHoverEvent());
            chatComponentText.getChatStyle().setInsertion(this.getUniqueID().toString());
            return chatComponentText;
        }
        ChatComponentTranslation chatComponentTranslation = new ChatComponentTranslation(this.getName(), new Object[0]);
        chatComponentTranslation.getChatStyle().setChatHoverEvent(this.getHoverEvent());
        chatComponentTranslation.getChatStyle().setInsertion(this.getUniqueID().toString());
        return chatComponentTranslation;
    }

    public static enum EnumMinecartType {
        RIDEABLE(0, "MinecartRideable"),
        CHEST(1, "MinecartChest"),
        FURNACE(2, "MinecartFurnace"),
        TNT(3, "MinecartTNT"),
        SPAWNER(4, "MinecartSpawner"),
        HOPPER(5, "MinecartHopper"),
        COMMAND_BLOCK(6, "MinecartCommandBlock");

        private static final Map<Integer, EnumMinecartType> ID_LOOKUP;
        private final int networkID;
        private final String name;

        private EnumMinecartType(int n2, String string2) {
            this.networkID = n2;
            this.name = string2;
        }

        public int getNetworkID() {
            return this.networkID;
        }

        public String getName() {
            return this.name;
        }

        public static EnumMinecartType byNetworkID(int n) {
            EnumMinecartType enumMinecartType = ID_LOOKUP.get(n);
            return enumMinecartType == null ? RIDEABLE : enumMinecartType;
        }

        static {
            ID_LOOKUP = Maps.newHashMap();
            for (EnumMinecartType enumMinecartType : EnumMinecartType.values()) {
                ID_LOOKUP.put(enumMinecartType.getNetworkID(), enumMinecartType);
            }
        }
    }
}

