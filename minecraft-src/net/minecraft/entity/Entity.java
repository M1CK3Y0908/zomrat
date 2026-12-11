/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.entity;

import java.util.List;
import java.util.Random;
import java.util.UUID;
import java.util.concurrent.Callable;
import net.minecraft.block.Block;
import net.minecraft.block.BlockFence;
import net.minecraft.block.BlockFenceGate;
import net.minecraft.block.BlockLiquid;
import net.minecraft.block.BlockWall;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.block.state.pattern.BlockPattern;
import net.minecraft.command.CommandResultStats;
import net.minecraft.command.ICommandSender;
import net.minecraft.crash.CrashReport;
import net.minecraft.crash.CrashReportCategory;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.enchantment.EnchantmentProtection;
import net.minecraft.entity.DataWatcher;
import net.minecraft.entity.EntityList;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.effect.EntityLightningBolt;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.event.HoverEvent;
import net.minecraft.init.Blocks;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagDouble;
import net.minecraft.nbt.NBTTagFloat;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.BlockPos;
import net.minecraft.util.ChatComponentText;
import net.minecraft.util.DamageSource;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumParticleTypes;
import net.minecraft.util.IChatComponent;
import net.minecraft.util.MathHelper;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.ReportedException;
import net.minecraft.util.StatCollector;
import net.minecraft.util.Vec3;
import net.minecraft.world.Explosion;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;

public abstract class Entity
implements ICommandSender {
    private static final AxisAlignedBB ZERO_AABB = new AxisAlignedBB(0.0, 0.0, 0.0, 0.0, 0.0, 0.0);
    private static int nextEntityID;
    private int entityId = nextEntityID++;
    public double renderDistanceWeight = 1.0;
    public boolean preventEntitySpawning;
    public Entity riddenByEntity;
    public Entity ridingEntity;
    public boolean forceSpawn;
    public World worldObj;
    public double prevPosX;
    public double prevPosY;
    public double prevPosZ;
    public double posX;
    public double posY;
    public double posZ;
    public double motionX;
    public double motionY;
    public double motionZ;
    public float rotationYaw;
    public float rotationPitch;
    public float prevRotationYaw;
    public float prevRotationPitch;
    private AxisAlignedBB boundingBox = ZERO_AABB;
    public boolean onGround;
    public boolean isCollidedHorizontally;
    public boolean isCollidedVertically;
    public boolean isCollided;
    public boolean velocityChanged;
    protected boolean isInWeb;
    private boolean isOutsideBorder;
    public boolean isDead;
    public float width = 0.6f;
    public float height = 1.8f;
    public float prevDistanceWalkedModified;
    public float distanceWalkedModified;
    public float distanceWalkedOnStepModified;
    public float fallDistance;
    private int nextStepDistance = 1;
    public double lastTickPosX;
    public double lastTickPosY;
    public double lastTickPosZ;
    public float stepHeight;
    public boolean noClip;
    public float entityCollisionReduction;
    protected Random rand = new Random();
    public int ticksExisted;
    public int fireResistance = 1;
    private int fire;
    protected boolean inWater;
    public int hurtResistantTime;
    protected boolean firstUpdate = true;
    protected boolean isImmuneToFire;
    protected DataWatcher dataWatcher;
    private double entityRiderPitchDelta;
    private double entityRiderYawDelta;
    public boolean addedToChunk;
    public int chunkCoordX;
    public int chunkCoordY;
    public int chunkCoordZ;
    public int serverPosX;
    public int serverPosY;
    public int serverPosZ;
    public boolean ignoreFrustumCheck;
    public boolean isAirBorne;
    public int timeUntilPortal;
    protected boolean inPortal;
    protected int portalCounter;
    public int dimension;
    protected BlockPos lastPortalPos;
    protected Vec3 lastPortalVec;
    protected EnumFacing teleportDirection;
    private boolean invulnerable;
    protected UUID entityUniqueID = MathHelper.getRandomUuid(this.rand);
    private final CommandResultStats cmdResultStats = new CommandResultStats();

    public int getEntityId() {
        return this.entityId;
    }

    public void setEntityId(int n) {
        this.entityId = n;
    }

    public void onKillCommand() {
        this.setDead();
    }

    public Entity(World world) {
        this.worldObj = world;
        this.setPosition(0.0, 0.0, 0.0);
        if (world != null) {
            this.dimension = world.provider.getDimensionId();
        }
        this.dataWatcher = new DataWatcher(this);
        this.dataWatcher.addObject(0, (byte)0);
        this.dataWatcher.addObject(1, (short)300);
        this.dataWatcher.addObject(3, (byte)0);
        this.dataWatcher.addObject(2, "");
        this.dataWatcher.addObject(4, (byte)0);
        this.entityInit();
    }

    protected abstract void entityInit();

    public DataWatcher getDataWatcher() {
        return this.dataWatcher;
    }

    public boolean equals(Object object) {
        if (object instanceof Entity) {
            return ((Entity)object).entityId == this.entityId;
        }
        return false;
    }

    public int hashCode() {
        return this.entityId;
    }

    protected void preparePlayerToSpawn() {
        if (this.worldObj == null) {
            return;
        }
        while (this.posY > 0.0 && this.posY < 256.0) {
            this.setPosition(this.posX, this.posY, this.posZ);
            if (this.worldObj.getCollidingBoundingBoxes(this, this.getEntityBoundingBox()).isEmpty()) break;
            this.posY += 1.0;
        }
        this.motionZ = 0.0;
        this.motionY = 0.0;
        this.motionX = 0.0;
        this.rotationPitch = 0.0f;
    }

    public void setDead() {
        this.isDead = true;
    }

    protected void setSize(float f, float f2) {
        if (f != this.width || f2 != this.height) {
            \u2603 = this.width;
            this.width = f;
            this.height = f2;
            this.setEntityBoundingBox(new AxisAlignedBB(this.getEntityBoundingBox().minX, this.getEntityBoundingBox().minY, this.getEntityBoundingBox().minZ, this.getEntityBoundingBox().minX + (double)this.width, this.getEntityBoundingBox().minY + (double)this.height, this.getEntityBoundingBox().minZ + (double)this.width));
            if (this.width > \u2603 && !this.firstUpdate && !this.worldObj.isRemote) {
                this.moveEntity(\u2603 - this.width, 0.0, \u2603 - this.width);
            }
        }
    }

    protected void setRotation(float f, float f2) {
        this.rotationYaw = f % 360.0f;
        this.rotationPitch = f2 % 360.0f;
    }

    public void setPosition(double d, double d2, double d3) {
        this.posX = d;
        this.posY = d2;
        this.posZ = d3;
        float f = this.width / 2.0f;
        \u2603 = this.height;
        this.setEntityBoundingBox(new AxisAlignedBB(d - (double)f, d2, d3 - (double)f, d + (double)f, d2 + (double)\u2603, d3 + (double)f));
    }

    public void setAngles(float f, float f2) {
        \u2603 = this.rotationPitch;
        \u2603 = this.rotationYaw;
        this.rotationYaw = (float)((double)this.rotationYaw + (double)f * 0.15);
        this.rotationPitch = (float)((double)this.rotationPitch - (double)f2 * 0.15);
        this.rotationPitch = MathHelper.clamp_float(this.rotationPitch, -90.0f, 90.0f);
        this.prevRotationPitch += this.rotationPitch - \u2603;
        this.prevRotationYaw += this.rotationYaw - \u2603;
    }

    public void onUpdate() {
        this.onEntityUpdate();
    }

    public void onEntityUpdate() {
        this.worldObj.theProfiler.startSection("entityBaseTick");
        if (this.ridingEntity != null && this.ridingEntity.isDead) {
            this.ridingEntity = null;
        }
        this.prevDistanceWalkedModified = this.distanceWalkedModified;
        this.prevPosX = this.posX;
        this.prevPosY = this.posY;
        this.prevPosZ = this.posZ;
        this.prevRotationPitch = this.rotationPitch;
        this.prevRotationYaw = this.rotationYaw;
        if (!this.worldObj.isRemote && this.worldObj instanceof WorldServer) {
            this.worldObj.theProfiler.startSection("portal");
            MinecraftServer minecraftServer = ((WorldServer)this.worldObj).getMinecraftServer();
            int \u26032 = this.getMaxInPortalTime();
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
        this.spawnRunningParticles();
        this.handleWaterMovement();
        if (this.worldObj.isRemote) {
            this.fire = 0;
        } else if (this.fire > 0) {
            if (this.isImmuneToFire) {
                this.fire -= 4;
                if (this.fire < 0) {
                    this.fire = 0;
                }
            } else {
                if (this.fire % 20 == 0) {
                    this.attackEntityFrom(DamageSource.onFire, 1.0f);
                }
                --this.fire;
            }
        }
        if (this.isInLava()) {
            this.setOnFireFromLava();
            this.fallDistance *= 0.5f;
        }
        if (this.posY < -64.0) {
            this.kill();
        }
        if (!this.worldObj.isRemote) {
            this.setFlag(0, this.fire > 0);
        }
        this.firstUpdate = false;
        this.worldObj.theProfiler.endSection();
    }

    public int getMaxInPortalTime() {
        return 0;
    }

    protected void setOnFireFromLava() {
        if (this.isImmuneToFire) {
            return;
        }
        this.attackEntityFrom(DamageSource.lava, 4.0f);
        this.setFire(15);
    }

    public void setFire(int n) {
        \u2603 = n * 20;
        if (this.fire < (\u2603 = EnchantmentProtection.getFireTimeForEntity(this, \u2603))) {
            this.fire = \u2603;
        }
    }

    public void extinguish() {
        this.fire = 0;
    }

    protected void kill() {
        this.setDead();
    }

    public boolean isOffsetPositionInLiquid(double d, double d2, double d3) {
        AxisAlignedBB axisAlignedBB = this.getEntityBoundingBox().offset(d, d2, d3);
        return this.isLiquidPresentInAABB(axisAlignedBB);
    }

    private boolean isLiquidPresentInAABB(AxisAlignedBB axisAlignedBB) {
        return this.worldObj.getCollidingBoundingBoxes(this, axisAlignedBB).isEmpty() && !this.worldObj.isAnyLiquid(axisAlignedBB);
    }

    public void moveEntity(double \u260342, double \u260352, double \u260362) {
        double d;
        if (this.noClip) {
            this.setEntityBoundingBox(this.getEntityBoundingBox().offset(\u260342, \u260352, \u260362));
            this.resetPositionToBB();
            return;
        }
        this.worldObj.theProfiler.startSection("move");
        double d2 = this.posX;
        \u2603 = this.posY;
        \u2603 = this.posZ;
        if (this.isInWeb) {
            this.isInWeb = false;
            \u260342 *= 0.25;
            \u260352 *= (double)0.05f;
            \u260362 *= 0.25;
            this.motionX = 0.0;
            this.motionY = 0.0;
            this.motionZ = 0.0;
        }
        double d3 = \u260342;
        \u2603 = \u260352;
        d = \u260362;
        boolean bl = \u2603 = this.onGround && this.isSneaking() && this instanceof EntityPlayer;
        if (\u2603) {
            \u2603 = 0.05;
            while (\u260342 != 0.0 && this.worldObj.getCollidingBoundingBoxes(this, this.getEntityBoundingBox().offset(\u260342, -1.0, 0.0)).isEmpty()) {
                \u260342 = \u260342 < \u2603 && \u260342 >= -\u2603 ? 0.0 : (\u260342 > 0.0 ? (\u260342 -= \u2603) : (\u260342 += \u2603));
                d3 = \u260342;
            }
            while (\u260362 != 0.0 && this.worldObj.getCollidingBoundingBoxes(this, this.getEntityBoundingBox().offset(0.0, -1.0, \u260362)).isEmpty()) {
                \u260362 = \u260362 < \u2603 && \u260362 >= -\u2603 ? 0.0 : (\u260362 > 0.0 ? (\u260362 -= \u2603) : (\u260362 += \u2603));
                d = \u260362;
            }
            while (\u260342 != 0.0 && \u260362 != 0.0 && this.worldObj.getCollidingBoundingBoxes(this, this.getEntityBoundingBox().offset(\u260342, -1.0, \u260362)).isEmpty()) {
                \u260342 = \u260342 < \u2603 && \u260342 >= -\u2603 ? 0.0 : (\u260342 > 0.0 ? (\u260342 -= \u2603) : (\u260342 += \u2603));
                d3 = \u260342;
                \u260362 = \u260362 < \u2603 && \u260362 >= -\u2603 ? 0.0 : (\u260362 > 0.0 ? (\u260362 -= \u2603) : (\u260362 += \u2603));
                d = \u260362;
            }
        }
        List<AxisAlignedBB> list = this.worldObj.getCollidingBoundingBoxes(this, this.getEntityBoundingBox().addCoord(\u260342, \u260352, \u260362));
        AxisAlignedBB \u26032 = this.getEntityBoundingBox();
        for (AxisAlignedBB axisAlignedBB : list) {
            \u260352 = axisAlignedBB.calculateYOffset(this.getEntityBoundingBox(), \u260352);
        }
        this.setEntityBoundingBox(this.getEntityBoundingBox().offset(0.0, \u260352, 0.0));
        boolean \u26033 = this.onGround || \u2603 != \u260352 && \u2603 < 0.0;
        for (AxisAlignedBB axisAlignedBB : list) {
            \u260342 = axisAlignedBB.calculateXOffset(this.getEntityBoundingBox(), \u260342);
        }
        this.setEntityBoundingBox(this.getEntityBoundingBox().offset(\u260342, 0.0, 0.0));
        for (AxisAlignedBB axisAlignedBB : list) {
            \u260362 = axisAlignedBB.calculateZOffset(this.getEntityBoundingBox(), \u260362);
        }
        this.setEntityBoundingBox(this.getEntityBoundingBox().offset(0.0, 0.0, \u260362));
        if (this.stepHeight > 0.0f && \u26033 && (d3 != \u260342 || d != \u260362)) {
            double d4 = \u260342;
            \u2603 = \u260352;
            \u2603 = \u260362;
            AxisAlignedBB object = this.getEntityBoundingBox();
            this.setEntityBoundingBox(\u26032);
            \u260342 = d3;
            \u260352 = this.stepHeight;
            \u260362 = d;
            List<AxisAlignedBB> object2 = this.worldObj.getCollidingBoundingBoxes(this, this.getEntityBoundingBox().addCoord(\u260342, \u260352, \u260362));
            AxisAlignedBB \u26037 = this.getEntityBoundingBox();
            AxisAlignedBB \u26038 = \u26037.addCoord(\u260342, 0.0, \u260362);
            double \u26039 = \u260352;
            for (AxisAlignedBB axisAlignedBB : object2) {
                \u26039 = axisAlignedBB.calculateYOffset(\u26038, \u26039);
            }
            \u26037 = \u26037.offset(0.0, \u26039, 0.0);
            double \u260312 = \u260342;
            for (AxisAlignedBB axisAlignedBB : object2) {
                \u260312 = axisAlignedBB.calculateXOffset(\u26037, \u260312);
            }
            \u26037 = \u26037.offset(\u260312, 0.0, 0.0);
            double \u260314 = \u260362;
            for (AxisAlignedBB axisAlignedBB : object2) {
                \u260314 = axisAlignedBB.calculateZOffset(\u26037, \u260314);
            }
            \u26037 = \u26037.offset(0.0, 0.0, \u260314);
            AxisAlignedBB axisAlignedBB = this.getEntityBoundingBox();
            double \u260316 = \u260352;
            for (AxisAlignedBB axisAlignedBB2 : object2) {
                \u260316 = axisAlignedBB2.calculateYOffset(axisAlignedBB, \u260316);
            }
            axisAlignedBB = axisAlignedBB.offset(0.0, \u260316, 0.0);
            double \u260318 = \u260342;
            for (AxisAlignedBB axisAlignedBB3 : object2) {
                \u260318 = axisAlignedBB3.calculateXOffset(axisAlignedBB, \u260318);
            }
            axisAlignedBB = axisAlignedBB.offset(\u260318, 0.0, 0.0);
            double \u260320 = \u260362;
            for (AxisAlignedBB axisAlignedBB4 : object2) {
                \u260320 = axisAlignedBB4.calculateZOffset(axisAlignedBB, \u260320);
            }
            axisAlignedBB = axisAlignedBB.offset(0.0, 0.0, \u260320);
            double d32 = \u260312 * \u260312 + \u260314 * \u260314;
            double \u26034 = \u260318 * \u260318 + \u260320 * \u260320;
            if (d32 > \u26034) {
                \u260342 = \u260312;
                \u260362 = \u260314;
                \u260352 = -\u26039;
                this.setEntityBoundingBox(\u26037);
            } else {
                \u260342 = \u260318;
                \u260362 = \u260320;
                \u260352 = -\u260316;
                this.setEntityBoundingBox(axisAlignedBB);
            }
            for (AxisAlignedBB axisAlignedBB5 : object2) {
                \u260352 = axisAlignedBB5.calculateYOffset(this.getEntityBoundingBox(), \u260352);
            }
            this.setEntityBoundingBox(this.getEntityBoundingBox().offset(0.0, \u260352, 0.0));
            if (d4 * d4 + \u2603 * \u2603 >= \u260342 * \u260342 + \u260362 * \u260362) {
                \u260342 = d4;
                \u260352 = \u2603;
                \u260362 = \u2603;
                this.setEntityBoundingBox(object);
            }
        }
        this.worldObj.theProfiler.endSection();
        this.worldObj.theProfiler.startSection("rest");
        this.resetPositionToBB();
        this.isCollidedHorizontally = d3 != \u260342 || d != \u260362;
        this.isCollidedVertically = \u2603 != \u260352;
        this.onGround = this.isCollidedVertically && \u2603 < 0.0;
        this.isCollided = this.isCollidedHorizontally || this.isCollidedVertically;
        int n = MathHelper.floor_double(this.posX);
        int \u260323 = MathHelper.floor_double(this.posY - (double)0.2f);
        int \u260324 = MathHelper.floor_double(this.posZ);
        BlockPos \u260325 = new BlockPos(n, \u260323, \u260324);
        Block \u260326 = this.worldObj.getBlockState(\u260325).getBlock();
        if (\u260326.getMaterial() == Material.air && ((\u2603 = this.worldObj.getBlockState(\u260325.down()).getBlock()) instanceof BlockFence || \u2603 instanceof BlockWall || \u2603 instanceof BlockFenceGate)) {
            \u260326 = \u2603;
            \u260325 = \u260325.down();
        }
        this.updateFallState(\u260352, this.onGround, \u260326, \u260325);
        if (d3 != \u260342) {
            this.motionX = 0.0;
        }
        if (d != \u260362) {
            this.motionZ = 0.0;
        }
        if (\u2603 != \u260352) {
            \u260326.onLanded(this.worldObj, this);
        }
        if (this.canTriggerWalking() && !\u2603 && this.ridingEntity == null) {
            double \u26035 = this.posX - d2;
            double \u26036 = this.posY - \u2603;
            double \u260327 = this.posZ - \u2603;
            if (\u260326 != Blocks.ladder) {
                \u26036 = 0.0;
            }
            if (\u260326 != null && this.onGround) {
                \u260326.onEntityCollidedWithBlock(this.worldObj, \u260325, this);
            }
            this.distanceWalkedModified = (float)((double)this.distanceWalkedModified + (double)MathHelper.sqrt_double(\u26035 * \u26035 + \u260327 * \u260327) * 0.6);
            this.distanceWalkedOnStepModified = (float)((double)this.distanceWalkedOnStepModified + (double)MathHelper.sqrt_double(\u26035 * \u26035 + \u26036 * \u26036 + \u260327 * \u260327) * 0.6);
            if (this.distanceWalkedOnStepModified > (float)this.nextStepDistance && \u260326.getMaterial() != Material.air) {
                this.nextStepDistance = (int)this.distanceWalkedOnStepModified + 1;
                if (this.isInWater()) {
                    float f = MathHelper.sqrt_double(this.motionX * this.motionX * (double)0.2f + this.motionY * this.motionY + this.motionZ * this.motionZ * (double)0.2f) * 0.35f;
                    if (f > 1.0f) {
                        f = 1.0f;
                    }
                    this.playSound(this.getSwimSound(), f, 1.0f + (this.rand.nextFloat() - this.rand.nextFloat()) * 0.4f);
                }
                this.playStepSound(\u260325, \u260326);
            }
        }
        try {
            this.doBlockCollisions();
        }
        catch (Throwable throwable) {
            CrashReport \u260328 = CrashReport.makeCrashReport(throwable, "Checking entity block collision");
            CrashReportCategory \u260329 = \u260328.makeCategory("Entity being checked for collision");
            this.addEntityCrashInfo(\u260329);
            throw new ReportedException(\u260328);
        }
        boolean bl2 = this.isWet();
        if (this.worldObj.isFlammableWithin(this.getEntityBoundingBox().contract(0.001, 0.001, 0.001))) {
            this.dealFireDamage(1);
            if (!bl2) {
                ++this.fire;
                if (this.fire == 0) {
                    this.setFire(8);
                }
            }
        } else if (this.fire <= 0) {
            this.fire = -this.fireResistance;
        }
        if (bl2 && this.fire > 0) {
            this.playSound("random.fizz", 0.7f, 1.6f + (this.rand.nextFloat() - this.rand.nextFloat()) * 0.4f);
            this.fire = -this.fireResistance;
        }
        this.worldObj.theProfiler.endSection();
    }

    private void resetPositionToBB() {
        this.posX = (this.getEntityBoundingBox().minX + this.getEntityBoundingBox().maxX) / 2.0;
        this.posY = this.getEntityBoundingBox().minY;
        this.posZ = (this.getEntityBoundingBox().minZ + this.getEntityBoundingBox().maxZ) / 2.0;
    }

    protected String getSwimSound() {
        return "game.neutral.swim";
    }

    protected void doBlockCollisions() {
        BlockPos blockPos = new BlockPos(this.getEntityBoundingBox().minX + 0.001, this.getEntityBoundingBox().minY + 0.001, this.getEntityBoundingBox().minZ + 0.001);
        \u2603 = new BlockPos(this.getEntityBoundingBox().maxX - 0.001, this.getEntityBoundingBox().maxY - 0.001, this.getEntityBoundingBox().maxZ - 0.001);
        if (this.worldObj.isAreaLoaded(blockPos, \u2603)) {
            for (int i = blockPos.getX(); i <= \u2603.getX(); ++i) {
                for (\u2603 = blockPos.getY(); \u2603 <= \u2603.getY(); ++\u2603) {
                    for (\u2603 = blockPos.getZ(); \u2603 <= \u2603.getZ(); ++\u2603) {
                        BlockPos blockPos2 = new BlockPos(i, \u2603, \u2603);
                        IBlockState \u26032 = this.worldObj.getBlockState(blockPos2);
                        try {
                            \u26032.getBlock().onEntityCollidedWithBlock(this.worldObj, blockPos2, \u26032, this);
                            continue;
                        }
                        catch (Throwable \u26033) {
                            CrashReport crashReport = CrashReport.makeCrashReport(\u26033, "Colliding entity with block");
                            CrashReportCategory \u26034 = crashReport.makeCategory("Block being collided with");
                            CrashReportCategory.addBlockInfo(\u26034, blockPos2, \u26032);
                            throw new ReportedException(crashReport);
                        }
                    }
                }
            }
        }
    }

    protected void playStepSound(BlockPos blockPos, Block block) {
        Block.SoundType soundType = block.stepSound;
        if (this.worldObj.getBlockState(blockPos.up()).getBlock() == Blocks.snow_layer) {
            soundType = Blocks.snow_layer.stepSound;
            this.playSound(soundType.getStepSound(), soundType.getVolume() * 0.15f, soundType.getFrequency());
        } else if (!block.getMaterial().isLiquid()) {
            this.playSound(soundType.getStepSound(), soundType.getVolume() * 0.15f, soundType.getFrequency());
        }
    }

    public void playSound(String string, float f, float f2) {
        if (!this.isSilent()) {
            this.worldObj.playSoundAtEntity(this, string, f, f2);
        }
    }

    public boolean isSilent() {
        return this.dataWatcher.getWatchableObjectByte(4) == 1;
    }

    public void setSilent(boolean bl) {
        this.dataWatcher.updateObject(4, bl ? (byte)1 : 0);
    }

    protected boolean canTriggerWalking() {
        return true;
    }

    protected void updateFallState(double d, boolean bl, Block block, BlockPos blockPos) {
        if (bl) {
            if (this.fallDistance > 0.0f) {
                if (block != null) {
                    block.onFallenUpon(this.worldObj, blockPos, this, this.fallDistance);
                } else {
                    this.fall(this.fallDistance, 1.0f);
                }
                this.fallDistance = 0.0f;
            }
        } else if (d < 0.0) {
            this.fallDistance = (float)((double)this.fallDistance - d);
        }
    }

    public AxisAlignedBB getCollisionBoundingBox() {
        return null;
    }

    protected void dealFireDamage(int n) {
        if (!this.isImmuneToFire) {
            this.attackEntityFrom(DamageSource.inFire, n);
        }
    }

    public final boolean isImmuneToFire() {
        return this.isImmuneToFire;
    }

    public void fall(float f, float f2) {
        if (this.riddenByEntity != null) {
            this.riddenByEntity.fall(f, f2);
        }
    }

    public boolean isWet() {
        return this.inWater || this.worldObj.isRainingAt(new BlockPos(this.posX, this.posY, this.posZ)) || this.worldObj.isRainingAt(new BlockPos(this.posX, this.posY + (double)this.height, this.posZ));
    }

    public boolean isInWater() {
        return this.inWater;
    }

    public boolean handleWaterMovement() {
        if (this.worldObj.handleMaterialAcceleration(this.getEntityBoundingBox().expand(0.0, -0.4f, 0.0).contract(0.001, 0.001, 0.001), Material.water, this)) {
            if (!this.inWater && !this.firstUpdate) {
                this.resetHeight();
            }
            this.fallDistance = 0.0f;
            this.inWater = true;
            this.fire = 0;
        } else {
            this.inWater = false;
        }
        return this.inWater;
    }

    protected void resetHeight() {
        float f = MathHelper.sqrt_double(this.motionX * this.motionX * (double)0.2f + this.motionY * this.motionY + this.motionZ * this.motionZ * (double)0.2f) * 0.2f;
        if (f > 1.0f) {
            f = 1.0f;
        }
        this.playSound(this.getSplashSound(), f, 1.0f + (this.rand.nextFloat() - this.rand.nextFloat()) * 0.4f);
        \u2603 = MathHelper.floor_double(this.getEntityBoundingBox().minY);
        int \u26032 = 0;
        while ((float)\u26032 < 1.0f + this.width * 20.0f) {
            \u2603 = (this.rand.nextFloat() * 2.0f - 1.0f) * this.width;
            \u2603 = (this.rand.nextFloat() * 2.0f - 1.0f) * this.width;
            this.worldObj.spawnParticle(EnumParticleTypes.WATER_BUBBLE, this.posX + (double)\u2603, (double)(\u2603 + 1.0f), this.posZ + (double)\u2603, this.motionX, this.motionY - (double)(this.rand.nextFloat() * 0.2f), this.motionZ, new int[0]);
            ++\u26032;
        }
        \u26032 = 0;
        while ((float)\u26032 < 1.0f + this.width * 20.0f) {
            \u2603 = (this.rand.nextFloat() * 2.0f - 1.0f) * this.width;
            \u2603 = (this.rand.nextFloat() * 2.0f - 1.0f) * this.width;
            this.worldObj.spawnParticle(EnumParticleTypes.WATER_SPLASH, this.posX + (double)\u2603, (double)(\u2603 + 1.0f), this.posZ + (double)\u2603, this.motionX, this.motionY, this.motionZ, new int[0]);
            ++\u26032;
        }
    }

    public void spawnRunningParticles() {
        if (this.isSprinting() && !this.isInWater()) {
            this.createRunningParticles();
        }
    }

    protected void createRunningParticles() {
        int n = MathHelper.floor_double(this.posX);
        BlockPos \u26032 = new BlockPos(n, \u2603 = MathHelper.floor_double(this.posY - (double)0.2f), \u2603 = MathHelper.floor_double(this.posZ));
        IBlockState \u26033 = this.worldObj.getBlockState(\u26032);
        Block \u26034 = \u26033.getBlock();
        if (\u26034.getRenderType() != -1) {
            this.worldObj.spawnParticle(EnumParticleTypes.BLOCK_CRACK, this.posX + ((double)this.rand.nextFloat() - 0.5) * (double)this.width, this.getEntityBoundingBox().minY + 0.1, this.posZ + ((double)this.rand.nextFloat() - 0.5) * (double)this.width, -this.motionX * 4.0, 1.5, -this.motionZ * 4.0, Block.getStateId(\u26033));
        }
    }

    protected String getSplashSound() {
        return "game.neutral.swim.splash";
    }

    public boolean isInsideOfMaterial(Material material) {
        double d = this.posY + (double)this.getEyeHeight();
        BlockPos \u26032 = new BlockPos(this.posX, d, this.posZ);
        IBlockState \u26033 = this.worldObj.getBlockState(\u26032);
        Block \u26034 = \u26033.getBlock();
        if (\u26034.getMaterial() == material) {
            float f = BlockLiquid.getLiquidHeightPercent(\u26033.getBlock().getMetaFromState(\u26033)) - 0.11111111f;
            \u2603 = (float)(\u26032.getY() + 1) - f;
            boolean bl = \u2603 = d < (double)\u2603;
            if (!\u2603 && this instanceof EntityPlayer) {
                return false;
            }
            return \u2603;
        }
        return false;
    }

    public boolean isInLava() {
        return this.worldObj.isMaterialInBB(this.getEntityBoundingBox().expand(-0.1f, -0.4f, -0.1f), Material.lava);
    }

    public void moveFlying(float f, float f2, float f3) {
        \u2603 = f * f + f2 * f2;
        if (\u2603 < 1.0E-4f) {
            return;
        }
        if ((\u2603 = MathHelper.sqrt_float(\u2603)) < 1.0f) {
            \u2603 = 1.0f;
        }
        \u2603 = f3 / \u2603;
        \u2603 = MathHelper.sin(this.rotationYaw * (float)Math.PI / 180.0f);
        \u2603 = MathHelper.cos(this.rotationYaw * (float)Math.PI / 180.0f);
        this.motionX += (double)((f *= \u2603) * \u2603 - (f2 *= \u2603) * \u2603);
        this.motionZ += (double)(f2 * \u2603 + f * \u2603);
    }

    public int getBrightnessForRender(float f) {
        BlockPos blockPos = new BlockPos(this.posX, this.posY + (double)this.getEyeHeight(), this.posZ);
        if (this.worldObj.isBlockLoaded(blockPos)) {
            return this.worldObj.getCombinedLight(blockPos, 0);
        }
        return 0;
    }

    public float getBrightness(float f) {
        BlockPos blockPos = new BlockPos(this.posX, this.posY + (double)this.getEyeHeight(), this.posZ);
        if (this.worldObj.isBlockLoaded(blockPos)) {
            return this.worldObj.getLightBrightness(blockPos);
        }
        return 0.0f;
    }

    public void setWorld(World world) {
        this.worldObj = world;
    }

    public void setPositionAndRotation(double d, double d2, double d3, float f, float f2) {
        this.prevPosX = this.posX = d;
        this.prevPosY = this.posY = d2;
        this.prevPosZ = this.posZ = d3;
        this.prevRotationYaw = this.rotationYaw = f;
        this.prevRotationPitch = this.rotationPitch = f2;
        double d4 = this.prevRotationYaw - f;
        if (d4 < -180.0) {
            this.prevRotationYaw += 360.0f;
        }
        if (d4 >= 180.0) {
            this.prevRotationYaw -= 360.0f;
        }
        this.setPosition(this.posX, this.posY, this.posZ);
        this.setRotation(f, f2);
    }

    public void moveToBlockPosAndAngles(BlockPos blockPos, float f, float f2) {
        this.setLocationAndAngles((double)blockPos.getX() + 0.5, blockPos.getY(), (double)blockPos.getZ() + 0.5, f, f2);
    }

    public void setLocationAndAngles(double d, double d2, double d3, float f, float f2) {
        this.prevPosX = this.posX = d;
        this.lastTickPosX = this.posX;
        this.prevPosY = this.posY = d2;
        this.lastTickPosY = this.posY;
        this.prevPosZ = this.posZ = d3;
        this.lastTickPosZ = this.posZ;
        this.rotationYaw = f;
        this.rotationPitch = f2;
        this.setPosition(this.posX, this.posY, this.posZ);
    }

    public float getDistanceToEntity(Entity entity) {
        float f = (float)(this.posX - entity.posX);
        \u2603 = (float)(this.posY - entity.posY);
        \u2603 = (float)(this.posZ - entity.posZ);
        return MathHelper.sqrt_float(f * f + \u2603 * \u2603 + \u2603 * \u2603);
    }

    public double getDistanceSq(double d, double d2, double d3) {
        \u2603 = this.posX - d;
        \u2603 = this.posY - d2;
        \u2603 = this.posZ - d3;
        return \u2603 * \u2603 + \u2603 * \u2603 + \u2603 * \u2603;
    }

    public double getDistanceSq(BlockPos blockPos) {
        return blockPos.distanceSq(this.posX, this.posY, this.posZ);
    }

    public double getDistanceSqToCenter(BlockPos blockPos) {
        return blockPos.distanceSqToCenter(this.posX, this.posY, this.posZ);
    }

    public double getDistance(double d, double d2, double d3) {
        \u2603 = this.posX - d;
        \u2603 = this.posY - d2;
        \u2603 = this.posZ - d3;
        return MathHelper.sqrt_double(\u2603 * \u2603 + \u2603 * \u2603 + \u2603 * \u2603);
    }

    public double getDistanceSqToEntity(Entity entity) {
        double d = this.posX - entity.posX;
        \u2603 = this.posY - entity.posY;
        \u2603 = this.posZ - entity.posZ;
        return d * d + \u2603 * \u2603 + \u2603 * \u2603;
    }

    public void onCollideWithPlayer(EntityPlayer entityPlayer) {
    }

    public void applyEntityCollision(Entity entity) {
        if (entity.riddenByEntity == this || entity.ridingEntity == this) {
            return;
        }
        if (entity.noClip || this.noClip) {
            return;
        }
        double d = entity.posX - this.posX;
        \u2603 = entity.posZ - this.posZ;
        \u2603 = MathHelper.abs_max(d, \u2603);
        if (\u2603 >= (double)0.01f) {
            \u2603 = MathHelper.sqrt_double(\u2603);
            d /= \u2603;
            \u2603 /= \u2603;
            \u2603 = 1.0 / \u2603;
            if (\u2603 > 1.0) {
                \u2603 = 1.0;
            }
            d *= \u2603;
            \u2603 *= \u2603;
            d *= (double)0.05f;
            \u2603 *= (double)0.05f;
            d *= (double)(1.0f - this.entityCollisionReduction);
            \u2603 *= (double)(1.0f - this.entityCollisionReduction);
            if (this.riddenByEntity == null) {
                this.addVelocity(-d, 0.0, -\u2603);
            }
            if (entity.riddenByEntity == null) {
                entity.addVelocity(d, 0.0, \u2603);
            }
        }
    }

    public void addVelocity(double d, double d2, double d3) {
        this.motionX += d;
        this.motionY += d2;
        this.motionZ += d3;
        this.isAirBorne = true;
    }

    protected void setBeenAttacked() {
        this.velocityChanged = true;
    }

    public boolean attackEntityFrom(DamageSource damageSource, float f) {
        if (this.isEntityInvulnerable(damageSource)) {
            return false;
        }
        this.setBeenAttacked();
        return false;
    }

    public Vec3 getLook(float f) {
        if (f == 1.0f) {
            return this.getVectorForRotation(this.rotationPitch, this.rotationYaw);
        }
        \u2603 = this.prevRotationPitch + (this.rotationPitch - this.prevRotationPitch) * f;
        \u2603 = this.prevRotationYaw + (this.rotationYaw - this.prevRotationYaw) * f;
        return this.getVectorForRotation(\u2603, \u2603);
    }

    protected final Vec3 getVectorForRotation(float f, float f2) {
        \u2603 = MathHelper.cos(-f2 * ((float)Math.PI / 180) - (float)Math.PI);
        \u2603 = MathHelper.sin(-f2 * ((float)Math.PI / 180) - (float)Math.PI);
        \u2603 = -MathHelper.cos(-f * ((float)Math.PI / 180));
        \u2603 = MathHelper.sin(-f * ((float)Math.PI / 180));
        return new Vec3(\u2603 * \u2603, \u2603, \u2603 * \u2603);
    }

    public Vec3 getPositionEyes(float f) {
        if (f == 1.0f) {
            return new Vec3(this.posX, this.posY + (double)this.getEyeHeight(), this.posZ);
        }
        double d = this.prevPosX + (this.posX - this.prevPosX) * (double)f;
        \u2603 = this.prevPosY + (this.posY - this.prevPosY) * (double)f + (double)this.getEyeHeight();
        \u2603 = this.prevPosZ + (this.posZ - this.prevPosZ) * (double)f;
        return new Vec3(d, \u2603, \u2603);
    }

    public MovingObjectPosition rayTrace(double d, float f) {
        Vec3 vec3 = this.getPositionEyes(f);
        \u2603 = this.getLook(f);
        \u2603 = vec3.addVector(\u2603.xCoord * d, \u2603.yCoord * d, \u2603.zCoord * d);
        return this.worldObj.rayTraceBlocks(vec3, \u2603, false, false, true);
    }

    public boolean canBeCollidedWith() {
        return false;
    }

    public boolean canBePushed() {
        return false;
    }

    public void addToPlayerScore(Entity entity, int n) {
    }

    public boolean isInRangeToRender3d(double d, double d2, double d3) {
        \u2603 = this.posX - d;
        \u2603 = this.posY - d2;
        \u2603 = this.posZ - d3;
        \u2603 = \u2603 * \u2603 + \u2603 * \u2603 + \u2603 * \u2603;
        return this.isInRangeToRenderDist(\u2603);
    }

    public boolean isInRangeToRenderDist(double d) {
        \u2603 = this.getEntityBoundingBox().getAverageEdgeLength();
        if (Double.isNaN(\u2603)) {
            \u2603 = 1.0;
        }
        return d < (\u2603 *= 64.0 * this.renderDistanceWeight) * \u2603;
    }

    public boolean writeMountToNBT(NBTTagCompound nBTTagCompound) {
        String string = this.getEntityString();
        if (this.isDead || string == null) {
            return false;
        }
        nBTTagCompound.setString("id", string);
        this.writeToNBT(nBTTagCompound);
        return true;
    }

    public boolean writeToNBTOptional(NBTTagCompound nBTTagCompound) {
        String string = this.getEntityString();
        if (this.isDead || string == null || this.riddenByEntity != null) {
            return false;
        }
        nBTTagCompound.setString("id", string);
        this.writeToNBT(nBTTagCompound);
        return true;
    }

    public void writeToNBT(NBTTagCompound nBTTagCompound) {
        try {
            nBTTagCompound.setTag("Pos", this.newDoubleNBTList(this.posX, this.posY, this.posZ));
            nBTTagCompound.setTag("Motion", this.newDoubleNBTList(this.motionX, this.motionY, this.motionZ));
            nBTTagCompound.setTag("Rotation", this.newFloatNBTList(this.rotationYaw, this.rotationPitch));
            nBTTagCompound.setFloat("FallDistance", this.fallDistance);
            nBTTagCompound.setShort("Fire", (short)this.fire);
            nBTTagCompound.setShort("Air", (short)this.getAir());
            nBTTagCompound.setBoolean("OnGround", this.onGround);
            nBTTagCompound.setInteger("Dimension", this.dimension);
            nBTTagCompound.setBoolean("Invulnerable", this.invulnerable);
            nBTTagCompound.setInteger("PortalCooldown", this.timeUntilPortal);
            nBTTagCompound.setLong("UUIDMost", this.getUniqueID().getMostSignificantBits());
            nBTTagCompound.setLong("UUIDLeast", this.getUniqueID().getLeastSignificantBits());
            if (this.getCustomNameTag() != null && this.getCustomNameTag().length() > 0) {
                nBTTagCompound.setString("CustomName", this.getCustomNameTag());
                nBTTagCompound.setBoolean("CustomNameVisible", this.getAlwaysRenderNameTag());
            }
            this.cmdResultStats.writeStatsToNBT(nBTTagCompound);
            if (this.isSilent()) {
                nBTTagCompound.setBoolean("Silent", this.isSilent());
            }
            this.writeEntityToNBT(nBTTagCompound);
            if (this.ridingEntity != null && this.ridingEntity.writeMountToNBT(\u2603 = new NBTTagCompound())) {
                nBTTagCompound.setTag("Riding", \u2603);
            }
        }
        catch (Throwable throwable) {
            CrashReport crashReport = CrashReport.makeCrashReport(throwable, "Saving entity NBT");
            CrashReportCategory \u26032 = crashReport.makeCategory("Entity being saved");
            this.addEntityCrashInfo(\u26032);
            throw new ReportedException(crashReport);
        }
    }

    public void readFromNBT(NBTTagCompound nBTTagCompound) {
        try {
            NBTTagList nBTTagList = nBTTagCompound.getTagList("Pos", 6);
            \u2603 = nBTTagCompound.getTagList("Motion", 6);
            \u2603 = nBTTagCompound.getTagList("Rotation", 5);
            this.motionX = \u2603.getDoubleAt(0);
            this.motionY = \u2603.getDoubleAt(1);
            this.motionZ = \u2603.getDoubleAt(2);
            if (Math.abs(this.motionX) > 10.0) {
                this.motionX = 0.0;
            }
            if (Math.abs(this.motionY) > 10.0) {
                this.motionY = 0.0;
            }
            if (Math.abs(this.motionZ) > 10.0) {
                this.motionZ = 0.0;
            }
            this.lastTickPosX = this.posX = nBTTagList.getDoubleAt(0);
            this.prevPosX = this.posX;
            this.lastTickPosY = this.posY = nBTTagList.getDoubleAt(1);
            this.prevPosY = this.posY;
            this.lastTickPosZ = this.posZ = nBTTagList.getDoubleAt(2);
            this.prevPosZ = this.posZ;
            this.prevRotationYaw = this.rotationYaw = \u2603.getFloatAt(0);
            this.prevRotationPitch = this.rotationPitch = \u2603.getFloatAt(1);
            this.setRotationYawHead(this.rotationYaw);
            this.setRenderYawOffset(this.rotationYaw);
            this.fallDistance = nBTTagCompound.getFloat("FallDistance");
            this.fire = nBTTagCompound.getShort("Fire");
            this.setAir(nBTTagCompound.getShort("Air"));
            this.onGround = nBTTagCompound.getBoolean("OnGround");
            this.dimension = nBTTagCompound.getInteger("Dimension");
            this.invulnerable = nBTTagCompound.getBoolean("Invulnerable");
            this.timeUntilPortal = nBTTagCompound.getInteger("PortalCooldown");
            if (nBTTagCompound.hasKey("UUIDMost", 4) && nBTTagCompound.hasKey("UUIDLeast", 4)) {
                this.entityUniqueID = new UUID(nBTTagCompound.getLong("UUIDMost"), nBTTagCompound.getLong("UUIDLeast"));
            } else if (nBTTagCompound.hasKey("UUID", 8)) {
                this.entityUniqueID = UUID.fromString(nBTTagCompound.getString("UUID"));
            }
            this.setPosition(this.posX, this.posY, this.posZ);
            this.setRotation(this.rotationYaw, this.rotationPitch);
            if (nBTTagCompound.hasKey("CustomName", 8) && nBTTagCompound.getString("CustomName").length() > 0) {
                this.setCustomNameTag(nBTTagCompound.getString("CustomName"));
            }
            this.setAlwaysRenderNameTag(nBTTagCompound.getBoolean("CustomNameVisible"));
            this.cmdResultStats.readStatsFromNBT(nBTTagCompound);
            this.setSilent(nBTTagCompound.getBoolean("Silent"));
            this.readEntityFromNBT(nBTTagCompound);
            if (this.shouldSetPosAfterLoading()) {
                this.setPosition(this.posX, this.posY, this.posZ);
            }
        }
        catch (Throwable throwable) {
            CrashReport crashReport = CrashReport.makeCrashReport(throwable, "Loading entity NBT");
            CrashReportCategory \u26032 = crashReport.makeCategory("Entity being loaded");
            this.addEntityCrashInfo(\u26032);
            throw new ReportedException(crashReport);
        }
    }

    protected boolean shouldSetPosAfterLoading() {
        return true;
    }

    protected final String getEntityString() {
        return EntityList.getEntityString(this);
    }

    protected abstract void readEntityFromNBT(NBTTagCompound var1);

    protected abstract void writeEntityToNBT(NBTTagCompound var1);

    public void onChunkLoad() {
    }

    protected NBTTagList newDoubleNBTList(double ... dArray) {
        NBTTagList nBTTagList = new NBTTagList();
        for (double d : dArray) {
            nBTTagList.appendTag(new NBTTagDouble(d));
        }
        return nBTTagList;
    }

    protected NBTTagList newFloatNBTList(float ... fArray) {
        NBTTagList nBTTagList = new NBTTagList();
        for (float f : fArray) {
            nBTTagList.appendTag(new NBTTagFloat(f));
        }
        return nBTTagList;
    }

    public EntityItem dropItem(Item item, int n) {
        return this.dropItemWithOffset(item, n, 0.0f);
    }

    public EntityItem dropItemWithOffset(Item item, int n, float f) {
        return this.entityDropItem(new ItemStack(item, n, 0), f);
    }

    public EntityItem entityDropItem(ItemStack itemStack, float f) {
        if (itemStack.stackSize == 0 || itemStack.getItem() == null) {
            return null;
        }
        EntityItem entityItem = new EntityItem(this.worldObj, this.posX, this.posY + (double)f, this.posZ, itemStack);
        entityItem.setDefaultPickupDelay();
        this.worldObj.spawnEntityInWorld(entityItem);
        return entityItem;
    }

    public boolean isEntityAlive() {
        return !this.isDead;
    }

    public boolean isEntityInsideOpaqueBlock() {
        if (this.noClip) {
            return false;
        }
        BlockPos.MutableBlockPos mutableBlockPos = new BlockPos.MutableBlockPos(Integer.MIN_VALUE, Integer.MIN_VALUE, Integer.MIN_VALUE);
        for (int i = 0; i < 8; ++i) {
            \u2603 = MathHelper.floor_double(this.posY + (double)(((float)((i >> 0) % 2) - 0.5f) * 0.1f) + (double)this.getEyeHeight());
            \u2603 = MathHelper.floor_double(this.posX + (double)(((float)((i >> 1) % 2) - 0.5f) * this.width * 0.8f));
            \u2603 = MathHelper.floor_double(this.posZ + (double)(((float)((i >> 2) % 2) - 0.5f) * this.width * 0.8f));
            if (mutableBlockPos.getX() == \u2603 && mutableBlockPos.getY() == \u2603 && mutableBlockPos.getZ() == \u2603) continue;
            mutableBlockPos.set(\u2603, \u2603, \u2603);
            if (!this.worldObj.getBlockState(mutableBlockPos).getBlock().isVisuallyOpaque()) continue;
            return true;
        }
        return false;
    }

    public boolean interactFirst(EntityPlayer entityPlayer) {
        return false;
    }

    public AxisAlignedBB getCollisionBox(Entity entity) {
        return null;
    }

    public void updateRidden() {
        if (this.ridingEntity.isDead) {
            this.ridingEntity = null;
            return;
        }
        this.motionX = 0.0;
        this.motionY = 0.0;
        this.motionZ = 0.0;
        this.onUpdate();
        if (this.ridingEntity == null) {
            return;
        }
        this.ridingEntity.updateRiderPosition();
        this.entityRiderYawDelta += (double)(this.ridingEntity.rotationYaw - this.ridingEntity.prevRotationYaw);
        this.entityRiderPitchDelta += (double)(this.ridingEntity.rotationPitch - this.ridingEntity.prevRotationPitch);
        while (this.entityRiderYawDelta >= 180.0) {
            this.entityRiderYawDelta -= 360.0;
        }
        while (this.entityRiderYawDelta < -180.0) {
            this.entityRiderYawDelta += 360.0;
        }
        while (this.entityRiderPitchDelta >= 180.0) {
            this.entityRiderPitchDelta -= 360.0;
        }
        while (this.entityRiderPitchDelta < -180.0) {
            this.entityRiderPitchDelta += 360.0;
        }
        double d = this.entityRiderYawDelta * 0.5;
        \u2603 = this.entityRiderPitchDelta * 0.5;
        float \u26032 = 10.0f;
        if (d > (double)\u26032) {
            d = \u26032;
        }
        if (d < (double)(-\u26032)) {
            d = -\u26032;
        }
        if (\u2603 > (double)\u26032) {
            \u2603 = \u26032;
        }
        if (\u2603 < (double)(-\u26032)) {
            \u2603 = -\u26032;
        }
        this.entityRiderYawDelta -= d;
        this.entityRiderPitchDelta -= \u2603;
    }

    public void updateRiderPosition() {
        if (this.riddenByEntity == null) {
            return;
        }
        this.riddenByEntity.setPosition(this.posX, this.posY + this.getMountedYOffset() + this.riddenByEntity.getYOffset(), this.posZ);
    }

    public double getYOffset() {
        return 0.0;
    }

    public double getMountedYOffset() {
        return (double)this.height * 0.75;
    }

    public void mountEntity(Entity entity) {
        this.entityRiderPitchDelta = 0.0;
        this.entityRiderYawDelta = 0.0;
        if (entity == null) {
            if (this.ridingEntity != null) {
                this.setLocationAndAngles(this.ridingEntity.posX, this.ridingEntity.getEntityBoundingBox().minY + (double)this.ridingEntity.height, this.ridingEntity.posZ, this.rotationYaw, this.rotationPitch);
                this.ridingEntity.riddenByEntity = null;
            }
            this.ridingEntity = null;
            return;
        }
        if (this.ridingEntity != null) {
            this.ridingEntity.riddenByEntity = null;
        }
        if (entity != null) {
            \u2603 = entity.ridingEntity;
            while (\u2603 != null) {
                if (\u2603 == this) {
                    return;
                }
                \u2603 = \u2603.ridingEntity;
            }
        }
        this.ridingEntity = entity;
        entity.riddenByEntity = this;
    }

    public void setPositionAndRotation2(double d4, double d2, double d3, float f, float f2, int n, boolean bl) {
        this.setPosition(d4, d2, d3);
        this.setRotation(f, f2);
        List<AxisAlignedBB> list = this.worldObj.getCollidingBoundingBoxes(this, this.getEntityBoundingBox().contract(0.03125, 0.0, 0.03125));
        if (!list.isEmpty()) {
            double d4;
            double d5 = 0.0;
            for (AxisAlignedBB axisAlignedBB : list) {
                if (!(axisAlignedBB.maxY > d5)) continue;
                d5 = axisAlignedBB.maxY;
            }
            this.setPosition(d4, d2 += d5 - this.getEntityBoundingBox().minY, d3);
        }
    }

    public float getCollisionBorderSize() {
        return 0.1f;
    }

    public Vec3 getLookVec() {
        return null;
    }

    public void setPortal(BlockPos blockPos) {
        if (this.timeUntilPortal > 0) {
            this.timeUntilPortal = this.getPortalCooldown();
            return;
        }
        if (!this.worldObj.isRemote && !blockPos.equals(this.lastPortalPos)) {
            this.lastPortalPos = blockPos;
            BlockPattern.PatternHelper patternHelper = Blocks.portal.func_181089_f(this.worldObj, blockPos);
            double \u26032 = patternHelper.getFinger().getAxis() == EnumFacing.Axis.X ? (double)patternHelper.getPos().getZ() : (double)patternHelper.getPos().getX();
            double \u26033 = patternHelper.getFinger().getAxis() == EnumFacing.Axis.X ? this.posZ : this.posX;
            \u26033 = Math.abs(MathHelper.func_181160_c(\u26033 - (double)(patternHelper.getFinger().rotateY().getAxisDirection() == EnumFacing.AxisDirection.NEGATIVE ? (char)'\u0001' : '\u0000'), \u26032, \u26032 - (double)patternHelper.func_181118_d()));
            double \u26034 = MathHelper.func_181160_c(this.posY - 1.0, patternHelper.getPos().getY(), patternHelper.getPos().getY() - patternHelper.func_181119_e());
            this.lastPortalVec = new Vec3(\u26033, \u26034, 0.0);
            this.teleportDirection = patternHelper.getFinger();
        }
        this.inPortal = true;
    }

    public int getPortalCooldown() {
        return 300;
    }

    public void setVelocity(double d, double d2, double d3) {
        this.motionX = d;
        this.motionY = d2;
        this.motionZ = d3;
    }

    public void handleStatusUpdate(byte by) {
    }

    public void performHurtAnimation() {
    }

    public ItemStack[] getInventory() {
        return null;
    }

    public void setCurrentItemOrArmor(int n, ItemStack itemStack) {
    }

    public boolean isBurning() {
        boolean bl = this.worldObj != null && this.worldObj.isRemote;
        return !this.isImmuneToFire && (this.fire > 0 || bl && this.getFlag(0));
    }

    public boolean isRiding() {
        return this.ridingEntity != null;
    }

    public boolean isSneaking() {
        return this.getFlag(1);
    }

    public void setSneaking(boolean bl) {
        this.setFlag(1, bl);
    }

    public boolean isSprinting() {
        return this.getFlag(3);
    }

    public void setSprinting(boolean bl) {
        this.setFlag(3, bl);
    }

    public boolean isInvisible() {
        return this.getFlag(5);
    }

    public boolean isInvisibleToPlayer(EntityPlayer entityPlayer) {
        if (entityPlayer.isSpectator()) {
            return false;
        }
        return this.isInvisible();
    }

    public void setInvisible(boolean bl) {
        this.setFlag(5, bl);
    }

    public boolean isEating() {
        return this.getFlag(4);
    }

    public void setEating(boolean bl) {
        this.setFlag(4, bl);
    }

    protected boolean getFlag(int n) {
        return (this.dataWatcher.getWatchableObjectByte(0) & 1 << n) != 0;
    }

    protected void setFlag(int n, boolean bl) {
        byte by = this.dataWatcher.getWatchableObjectByte(0);
        if (bl) {
            this.dataWatcher.updateObject(0, (byte)(by | 1 << n));
        } else {
            this.dataWatcher.updateObject(0, (byte)(by & ~(1 << n)));
        }
    }

    public int getAir() {
        return this.dataWatcher.getWatchableObjectShort(1);
    }

    public void setAir(int n) {
        this.dataWatcher.updateObject(1, (short)n);
    }

    public void onStruckByLightning(EntityLightningBolt entityLightningBolt) {
        this.attackEntityFrom(DamageSource.lightningBolt, 5.0f);
        ++this.fire;
        if (this.fire == 0) {
            this.setFire(8);
        }
    }

    public void onKillEntity(EntityLivingBase entityLivingBase) {
    }

    protected boolean pushOutOfBlocks(double d, double d2, double d3) {
        BlockPos blockPos = new BlockPos(d, d2, d3);
        double \u26032 = d - (double)blockPos.getX();
        double \u26033 = d2 - (double)blockPos.getY();
        double \u26034 = d3 - (double)blockPos.getZ();
        List<AxisAlignedBB> \u26035 = this.worldObj.getCollisionBoxes(this.getEntityBoundingBox());
        if (!\u26035.isEmpty() || this.worldObj.isBlockFullCube(blockPos)) {
            int n = 3;
            double \u26036 = 9999.0;
            if (!this.worldObj.isBlockFullCube(blockPos.west()) && \u26032 < \u26036) {
                \u26036 = \u26032;
                n = 0;
            }
            if (!this.worldObj.isBlockFullCube(blockPos.east()) && 1.0 - \u26032 < \u26036) {
                \u26036 = 1.0 - \u26032;
                n = 1;
            }
            if (!this.worldObj.isBlockFullCube(blockPos.up()) && 1.0 - \u26033 < \u26036) {
                \u26036 = 1.0 - \u26033;
                n = 3;
            }
            if (!this.worldObj.isBlockFullCube(blockPos.north()) && \u26034 < \u26036) {
                \u26036 = \u26034;
                n = 4;
            }
            if (!this.worldObj.isBlockFullCube(blockPos.south()) && 1.0 - \u26034 < \u26036) {
                \u26036 = 1.0 - \u26034;
                n = 5;
            }
            float \u26037 = this.rand.nextFloat() * 0.2f + 0.1f;
            if (n == 0) {
                this.motionX = -\u26037;
            }
            if (n == 1) {
                this.motionX = \u26037;
            }
            if (n == 3) {
                this.motionY = \u26037;
            }
            if (n == 4) {
                this.motionZ = -\u26037;
            }
            if (n == 5) {
                this.motionZ = \u26037;
            }
            return true;
        }
        return false;
    }

    public void setInWeb() {
        this.isInWeb = true;
        this.fallDistance = 0.0f;
    }

    @Override
    public String getName() {
        if (this.hasCustomName()) {
            return this.getCustomNameTag();
        }
        String string = EntityList.getEntityString(this);
        if (string == null) {
            string = "generic";
        }
        return StatCollector.translateToLocal("entity." + string + ".name");
    }

    public Entity[] getParts() {
        return null;
    }

    public boolean isEntityEqual(Entity entity) {
        return this == entity;
    }

    public float getRotationYawHead() {
        return 0.0f;
    }

    public void setRotationYawHead(float f) {
    }

    public void setRenderYawOffset(float f) {
    }

    public boolean canAttackWithItem() {
        return true;
    }

    public boolean hitByEntity(Entity entity) {
        return false;
    }

    public String toString() {
        return String.format("%s['%s'/%d, l='%s', x=%.2f, y=%.2f, z=%.2f]", this.getClass().getSimpleName(), this.getName(), this.entityId, this.worldObj == null ? "~NULL~" : this.worldObj.getWorldInfo().getWorldName(), this.posX, this.posY, this.posZ);
    }

    public boolean isEntityInvulnerable(DamageSource damageSource) {
        return this.invulnerable && damageSource != DamageSource.outOfWorld && !damageSource.isCreativePlayer();
    }

    public void copyLocationAndAnglesFrom(Entity entity) {
        this.setLocationAndAngles(entity.posX, entity.posY, entity.posZ, entity.rotationYaw, entity.rotationPitch);
    }

    public void copyDataFromOld(Entity entity) {
        NBTTagCompound nBTTagCompound = new NBTTagCompound();
        entity.writeToNBT(nBTTagCompound);
        this.readFromNBT(nBTTagCompound);
        this.timeUntilPortal = entity.timeUntilPortal;
        this.lastPortalPos = entity.lastPortalPos;
        this.lastPortalVec = entity.lastPortalVec;
        this.teleportDirection = entity.teleportDirection;
    }

    public void travelToDimension(int n) {
        if (this.worldObj.isRemote || this.isDead) {
            return;
        }
        this.worldObj.theProfiler.startSection("changeDimension");
        MinecraftServer minecraftServer = MinecraftServer.getServer();
        int \u26032 = this.dimension;
        WorldServer \u26033 = minecraftServer.worldServerForDimension(\u26032);
        WorldServer \u26034 = minecraftServer.worldServerForDimension(n);
        this.dimension = n;
        if (\u26032 == 1 && n == 1) {
            \u26034 = minecraftServer.worldServerForDimension(0);
            this.dimension = 0;
        }
        this.worldObj.removeEntity(this);
        this.isDead = false;
        this.worldObj.theProfiler.startSection("reposition");
        minecraftServer.getConfigurationManager().transferEntityToWorld(this, \u26032, \u26033, \u26034);
        this.worldObj.theProfiler.endStartSection("reloading");
        Entity \u26035 = EntityList.createEntityByName(EntityList.getEntityString(this), \u26034);
        if (\u26035 != null) {
            \u26035.copyDataFromOld(this);
            if (\u26032 == 1 && n == 1) {
                BlockPos blockPos = this.worldObj.getTopSolidOrLiquidBlock(\u26034.getSpawnPoint());
                \u26035.moveToBlockPosAndAngles(blockPos, \u26035.rotationYaw, \u26035.rotationPitch);
            }
            \u26034.spawnEntityInWorld(\u26035);
        }
        this.isDead = true;
        this.worldObj.theProfiler.endSection();
        \u26033.resetUpdateEntityTick();
        \u26034.resetUpdateEntityTick();
        this.worldObj.theProfiler.endSection();
    }

    public float getExplosionResistance(Explosion explosion, World world, BlockPos blockPos, IBlockState iBlockState) {
        return iBlockState.getBlock().getExplosionResistance(this);
    }

    public boolean verifyExplosion(Explosion explosion, World world, BlockPos blockPos, IBlockState iBlockState, float f) {
        return true;
    }

    public int getMaxFallHeight() {
        return 3;
    }

    public Vec3 func_181014_aG() {
        return this.lastPortalVec;
    }

    public EnumFacing getTeleportDirection() {
        return this.teleportDirection;
    }

    public boolean doesEntityNotTriggerPressurePlate() {
        return false;
    }

    public void addEntityCrashInfo(CrashReportCategory crashReportCategory) {
        crashReportCategory.addCrashSectionCallable("Entity Type", new Callable<String>(){

            @Override
            public String call() throws Exception {
                return EntityList.getEntityString(Entity.this) + " (" + Entity.this.getClass().getCanonicalName() + ")";
            }

            @Override
            public /* synthetic */ Object call() throws Exception {
                return this.call();
            }
        });
        crashReportCategory.addCrashSection("Entity ID", this.entityId);
        crashReportCategory.addCrashSectionCallable("Entity Name", new Callable<String>(){

            @Override
            public String call() throws Exception {
                return Entity.this.getName();
            }

            @Override
            public /* synthetic */ Object call() throws Exception {
                return this.call();
            }
        });
        crashReportCategory.addCrashSection("Entity's Exact location", String.format("%.2f, %.2f, %.2f", this.posX, this.posY, this.posZ));
        crashReportCategory.addCrashSection("Entity's Block location", CrashReportCategory.getCoordinateInfo(MathHelper.floor_double(this.posX), MathHelper.floor_double(this.posY), MathHelper.floor_double(this.posZ)));
        crashReportCategory.addCrashSection("Entity's Momentum", String.format("%.2f, %.2f, %.2f", this.motionX, this.motionY, this.motionZ));
        crashReportCategory.addCrashSectionCallable("Entity's Rider", new Callable<String>(){

            @Override
            public String call() throws Exception {
                return Entity.this.riddenByEntity.toString();
            }

            @Override
            public /* synthetic */ Object call() throws Exception {
                return this.call();
            }
        });
        crashReportCategory.addCrashSectionCallable("Entity's Vehicle", new Callable<String>(){

            @Override
            public String call() throws Exception {
                return Entity.this.ridingEntity.toString();
            }

            @Override
            public /* synthetic */ Object call() throws Exception {
                return this.call();
            }
        });
    }

    public boolean canRenderOnFire() {
        return this.isBurning();
    }

    public UUID getUniqueID() {
        return this.entityUniqueID;
    }

    public boolean isPushedByWater() {
        return true;
    }

    @Override
    public IChatComponent getDisplayName() {
        ChatComponentText chatComponentText = new ChatComponentText(this.getName());
        chatComponentText.getChatStyle().setChatHoverEvent(this.getHoverEvent());
        chatComponentText.getChatStyle().setInsertion(this.getUniqueID().toString());
        return chatComponentText;
    }

    public void setCustomNameTag(String string) {
        this.dataWatcher.updateObject(2, string);
    }

    public String getCustomNameTag() {
        return this.dataWatcher.getWatchableObjectString(2);
    }

    public boolean hasCustomName() {
        return this.dataWatcher.getWatchableObjectString(2).length() > 0;
    }

    public void setAlwaysRenderNameTag(boolean bl) {
        this.dataWatcher.updateObject(3, bl ? (byte)1 : 0);
    }

    public boolean getAlwaysRenderNameTag() {
        return this.dataWatcher.getWatchableObjectByte(3) == 1;
    }

    public void setPositionAndUpdate(double d, double d2, double d3) {
        this.setLocationAndAngles(d, d2, d3, this.rotationYaw, this.rotationPitch);
    }

    public boolean getAlwaysRenderNameTagForRender() {
        return this.getAlwaysRenderNameTag();
    }

    public void onDataWatcherUpdate(int n) {
    }

    public EnumFacing getHorizontalFacing() {
        return EnumFacing.getHorizontal(MathHelper.floor_double((double)(this.rotationYaw * 4.0f / 360.0f) + 0.5) & 3);
    }

    protected HoverEvent getHoverEvent() {
        NBTTagCompound nBTTagCompound = new NBTTagCompound();
        String \u26032 = EntityList.getEntityString(this);
        nBTTagCompound.setString("id", this.getUniqueID().toString());
        if (\u26032 != null) {
            nBTTagCompound.setString("type", \u26032);
        }
        nBTTagCompound.setString("name", this.getName());
        return new HoverEvent(HoverEvent.Action.SHOW_ENTITY, new ChatComponentText(nBTTagCompound.toString()));
    }

    public boolean isSpectatedByPlayer(EntityPlayerMP entityPlayerMP) {
        return true;
    }

    public AxisAlignedBB getEntityBoundingBox() {
        return this.boundingBox;
    }

    public void setEntityBoundingBox(AxisAlignedBB axisAlignedBB) {
        this.boundingBox = axisAlignedBB;
    }

    public float getEyeHeight() {
        return this.height * 0.85f;
    }

    public boolean isOutsideBorder() {
        return this.isOutsideBorder;
    }

    public void setOutsideBorder(boolean bl) {
        this.isOutsideBorder = bl;
    }

    public boolean replaceItemInInventory(int n, ItemStack itemStack) {
        return false;
    }

    @Override
    public void addChatMessage(IChatComponent iChatComponent) {
    }

    @Override
    public boolean canCommandSenderUseCommand(int n, String string) {
        return true;
    }

    @Override
    public BlockPos getPosition() {
        return new BlockPos(this.posX, this.posY + 0.5, this.posZ);
    }

    @Override
    public Vec3 getPositionVector() {
        return new Vec3(this.posX, this.posY, this.posZ);
    }

    @Override
    public World getEntityWorld() {
        return this.worldObj;
    }

    @Override
    public Entity getCommandSenderEntity() {
        return this;
    }

    @Override
    public boolean sendCommandFeedback() {
        return false;
    }

    @Override
    public void setCommandStat(CommandResultStats.Type type, int n) {
        this.cmdResultStats.setCommandStatScore(this, type, n);
    }

    public CommandResultStats getCommandStats() {
        return this.cmdResultStats;
    }

    public void setCommandStats(Entity entity) {
        this.cmdResultStats.addAllStats(entity.getCommandStats());
    }

    public NBTTagCompound getNBTTagCompound() {
        return null;
    }

    public void clientUpdateEntityNBT(NBTTagCompound nBTTagCompound) {
    }

    public boolean interactAt(EntityPlayer entityPlayer, Vec3 vec3) {
        return false;
    }

    public boolean isImmuneToExplosions() {
        return false;
    }

    protected void applyEnchantments(EntityLivingBase entityLivingBase, Entity entity) {
        if (entity instanceof EntityLivingBase) {
            EnchantmentHelper.applyThornEnchantments((EntityLivingBase)entity, entityLivingBase);
        }
        EnchantmentHelper.applyArthropodEnchantments(entityLivingBase, entity);
    }
}

