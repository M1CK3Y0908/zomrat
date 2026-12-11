/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.entity.projectile;

import java.util.Arrays;
import java.util.List;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.Entity;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.item.EntityXPOrb;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.EnumDyeColor;
import net.minecraft.item.ItemFishFood;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.stats.StatList;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.BlockPos;
import net.minecraft.util.DamageSource;
import net.minecraft.util.EnumParticleTypes;
import net.minecraft.util.MathHelper;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.Vec3;
import net.minecraft.util.WeightedRandom;
import net.minecraft.util.WeightedRandomFishable;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;

public class EntityFishHook
extends Entity {
    private static final List<WeightedRandomFishable> JUNK = Arrays.asList(new WeightedRandomFishable(new ItemStack(Items.leather_boots), 10).setMaxDamagePercent(0.9f), new WeightedRandomFishable(new ItemStack(Items.leather), 10), new WeightedRandomFishable(new ItemStack(Items.bone), 10), new WeightedRandomFishable(new ItemStack(Items.potionitem), 10), new WeightedRandomFishable(new ItemStack(Items.string), 5), new WeightedRandomFishable(new ItemStack(Items.fishing_rod), 2).setMaxDamagePercent(0.9f), new WeightedRandomFishable(new ItemStack(Items.bowl), 10), new WeightedRandomFishable(new ItemStack(Items.stick), 5), new WeightedRandomFishable(new ItemStack(Items.dye, 10, EnumDyeColor.BLACK.getDyeDamage()), 1), new WeightedRandomFishable(new ItemStack(Blocks.tripwire_hook), 10), new WeightedRandomFishable(new ItemStack(Items.rotten_flesh), 10));
    private static final List<WeightedRandomFishable> TREASURE = Arrays.asList(new WeightedRandomFishable(new ItemStack(Blocks.waterlily), 1), new WeightedRandomFishable(new ItemStack(Items.name_tag), 1), new WeightedRandomFishable(new ItemStack(Items.saddle), 1), new WeightedRandomFishable(new ItemStack(Items.bow), 1).setMaxDamagePercent(0.25f).setEnchantable(), new WeightedRandomFishable(new ItemStack(Items.fishing_rod), 1).setMaxDamagePercent(0.25f).setEnchantable(), new WeightedRandomFishable(new ItemStack(Items.book), 1).setEnchantable());
    private static final List<WeightedRandomFishable> FISH = Arrays.asList(new WeightedRandomFishable(new ItemStack(Items.fish, 1, ItemFishFood.FishType.COD.getMetadata()), 60), new WeightedRandomFishable(new ItemStack(Items.fish, 1, ItemFishFood.FishType.SALMON.getMetadata()), 25), new WeightedRandomFishable(new ItemStack(Items.fish, 1, ItemFishFood.FishType.CLOWNFISH.getMetadata()), 2), new WeightedRandomFishable(new ItemStack(Items.fish, 1, ItemFishFood.FishType.PUFFERFISH.getMetadata()), 13));
    private int xTile = -1;
    private int yTile = -1;
    private int zTile = -1;
    private Block inTile;
    private boolean inGround;
    public int shake;
    public EntityPlayer angler;
    private int ticksInGround;
    private int ticksInAir;
    private int ticksCatchable;
    private int ticksCaughtDelay;
    private int ticksCatchableDelay;
    private float fishApproachAngle;
    public Entity caughtEntity;
    private int fishPosRotationIncrements;
    private double fishX;
    private double fishY;
    private double fishZ;
    private double fishYaw;
    private double fishPitch;
    private double clientMotionX;
    private double clientMotionY;
    private double clientMotionZ;

    public static List<WeightedRandomFishable> func_174855_j() {
        return FISH;
    }

    public EntityFishHook(World world) {
        super(world);
        this.setSize(0.25f, 0.25f);
        this.ignoreFrustumCheck = true;
    }

    public EntityFishHook(World world, double d, double d2, double d3, EntityPlayer entityPlayer) {
        this(world);
        this.setPosition(d, d2, d3);
        this.ignoreFrustumCheck = true;
        this.angler = entityPlayer;
        entityPlayer.fishEntity = this;
    }

    public EntityFishHook(World world, EntityPlayer entityPlayer) {
        super(world);
        this.ignoreFrustumCheck = true;
        this.angler = entityPlayer;
        this.angler.fishEntity = this;
        this.setSize(0.25f, 0.25f);
        this.setLocationAndAngles(entityPlayer.posX, entityPlayer.posY + (double)entityPlayer.getEyeHeight(), entityPlayer.posZ, entityPlayer.rotationYaw, entityPlayer.rotationPitch);
        this.posX -= (double)(MathHelper.cos(this.rotationYaw / 180.0f * (float)Math.PI) * 0.16f);
        this.posY -= (double)0.1f;
        this.posZ -= (double)(MathHelper.sin(this.rotationYaw / 180.0f * (float)Math.PI) * 0.16f);
        this.setPosition(this.posX, this.posY, this.posZ);
        float f = 0.4f;
        this.motionX = -MathHelper.sin(this.rotationYaw / 180.0f * (float)Math.PI) * MathHelper.cos(this.rotationPitch / 180.0f * (float)Math.PI) * f;
        this.motionZ = MathHelper.cos(this.rotationYaw / 180.0f * (float)Math.PI) * MathHelper.cos(this.rotationPitch / 180.0f * (float)Math.PI) * f;
        this.motionY = -MathHelper.sin(this.rotationPitch / 180.0f * (float)Math.PI) * f;
        this.handleHookCasting(this.motionX, this.motionY, this.motionZ, 1.5f, 1.0f);
    }

    @Override
    protected void entityInit() {
    }

    @Override
    public boolean isInRangeToRenderDist(double d) {
        \u2603 = this.getEntityBoundingBox().getAverageEdgeLength() * 4.0;
        if (Double.isNaN(\u2603)) {
            \u2603 = 4.0;
        }
        return d < (\u2603 *= 64.0) * \u2603;
    }

    public void handleHookCasting(double d, double d2, double d3, float f, float f2) {
        \u2603 = MathHelper.sqrt_double(d * d + d2 * d2 + d3 * d3);
        d /= (double)\u2603;
        d2 /= (double)\u2603;
        d3 /= (double)\u2603;
        d += this.rand.nextGaussian() * (double)0.0075f * (double)f2;
        d2 += this.rand.nextGaussian() * (double)0.0075f * (double)f2;
        d3 += this.rand.nextGaussian() * (double)0.0075f * (double)f2;
        this.motionX = d *= (double)f;
        this.motionY = d2 *= (double)f;
        this.motionZ = d3 *= (double)f;
        \u2603 = MathHelper.sqrt_double(d * d + d3 * d3);
        this.prevRotationYaw = this.rotationYaw = (float)(MathHelper.atan2(d, d3) * 180.0 / 3.1415927410125732);
        this.prevRotationPitch = this.rotationPitch = (float)(MathHelper.atan2(d2, \u2603) * 180.0 / 3.1415927410125732);
        this.ticksInGround = 0;
    }

    @Override
    public void setPositionAndRotation2(double d, double d2, double d3, float f, float f2, int n, boolean bl) {
        this.fishX = d;
        this.fishY = d2;
        this.fishZ = d3;
        this.fishYaw = f;
        this.fishPitch = f2;
        this.fishPosRotationIncrements = n;
        this.motionX = this.clientMotionX;
        this.motionY = this.clientMotionY;
        this.motionZ = this.clientMotionZ;
    }

    @Override
    public void setVelocity(double d, double d2, double d3) {
        this.clientMotionX = this.motionX = d;
        this.clientMotionY = this.motionY = d2;
        this.clientMotionZ = this.motionZ = d3;
    }

    @Override
    public void onUpdate() {
        float f;
        double \u260314;
        Object object;
        super.onUpdate();
        if (this.fishPosRotationIncrements > 0) {
            double d = this.posX + (this.fishX - this.posX) / (double)this.fishPosRotationIncrements;
            \u2603 = this.posY + (this.fishY - this.posY) / (double)this.fishPosRotationIncrements;
            \u2603 = this.posZ + (this.fishZ - this.posZ) / (double)this.fishPosRotationIncrements;
            \u2603 = MathHelper.wrapAngleTo180_double(this.fishYaw - (double)this.rotationYaw);
            this.rotationYaw = (float)((double)this.rotationYaw + \u2603 / (double)this.fishPosRotationIncrements);
            this.rotationPitch = (float)((double)this.rotationPitch + (this.fishPitch - (double)this.rotationPitch) / (double)this.fishPosRotationIncrements);
            --this.fishPosRotationIncrements;
            this.setPosition(d, \u2603, \u2603);
            this.setRotation(this.rotationYaw, this.rotationPitch);
            return;
        }
        if (!this.worldObj.isRemote) {
            object = this.angler.getCurrentEquippedItem();
            if (this.angler.isDead || !this.angler.isEntityAlive() || object == null || ((ItemStack)object).getItem() != Items.fishing_rod || this.getDistanceSqToEntity(this.angler) > 1024.0) {
                this.setDead();
                this.angler.fishEntity = null;
                return;
            }
            if (this.caughtEntity != null) {
                if (this.caughtEntity.isDead) {
                    this.caughtEntity = null;
                } else {
                    this.posX = this.caughtEntity.posX;
                    this.posY = this.caughtEntity.getEntityBoundingBox().minY + (double)this.caughtEntity.height * 0.8;
                    this.posZ = this.caughtEntity.posZ;
                    return;
                }
            }
        }
        if (this.shake > 0) {
            --this.shake;
        }
        if (this.inGround) {
            if (this.worldObj.getBlockState(new BlockPos(this.xTile, this.yTile, this.zTile)).getBlock() == this.inTile) {
                ++this.ticksInGround;
                if (this.ticksInGround == 1200) {
                    this.setDead();
                }
                return;
            }
            this.inGround = false;
            this.motionX *= (double)(this.rand.nextFloat() * 0.2f);
            this.motionY *= (double)(this.rand.nextFloat() * 0.2f);
            this.motionZ *= (double)(this.rand.nextFloat() * 0.2f);
            this.ticksInGround = 0;
            this.ticksInAir = 0;
        } else {
            ++this.ticksInAir;
        }
        object = new Vec3(this.posX, this.posY, this.posZ);
        Vec3 \u26032 = new Vec3(this.posX + this.motionX, this.posY + this.motionY, this.posZ + this.motionZ);
        MovingObjectPosition \u26033 = this.worldObj.rayTraceBlocks((Vec3)object, \u26032);
        object = new Vec3(this.posX, this.posY, this.posZ);
        \u26032 = new Vec3(this.posX + this.motionX, this.posY + this.motionY, this.posZ + this.motionZ);
        if (\u26033 != null) {
            \u26032 = new Vec3(\u26033.hitVec.xCoord, \u26033.hitVec.yCoord, \u26033.hitVec.zCoord);
        }
        Entity \u26034 = null;
        List<Entity> \u26035 = this.worldObj.getEntitiesWithinAABBExcludingEntity(this, this.getEntityBoundingBox().addCoord(this.motionX, this.motionY, this.motionZ).expand(1.0, 1.0, 1.0));
        double \u26036 = 0.0;
        for (int i = 0; i < \u26035.size(); ++i) {
            Entity entity = \u26035.get(i);
            if (!entity.canBeCollidedWith() || entity == this.angler && this.ticksInAir < 5) continue;
            float \u26037 = 0.3f;
            AxisAlignedBB \u26038 = entity.getEntityBoundingBox().expand(\u26037, \u26037, \u26037);
            MovingObjectPosition \u26039 = \u26038.calculateIntercept((Vec3)object, \u26032);
            if (\u26039 == null || !((\u2603 = ((Vec3)object).squareDistanceTo(\u26039.hitVec)) < \u26036) && \u26036 != 0.0) continue;
            \u26034 = entity;
            \u26036 = \u2603;
        }
        if (\u26034 != null) {
            \u26033 = new MovingObjectPosition(\u26034);
        }
        if (\u26033 != null) {
            if (\u26033.entityHit != null) {
                if (\u26033.entityHit.attackEntityFrom(DamageSource.causeThrownDamage(this, this.angler), 0.0f)) {
                    this.caughtEntity = \u26033.entityHit;
                }
            } else {
                this.inGround = true;
            }
        }
        if (this.inGround) {
            return;
        }
        this.moveEntity(this.motionX, this.motionY, this.motionZ);
        float f2 = MathHelper.sqrt_double(this.motionX * this.motionX + this.motionZ * this.motionZ);
        this.rotationYaw = (float)(MathHelper.atan2(this.motionX, this.motionZ) * 180.0 / 3.1415927410125732);
        this.rotationPitch = (float)(MathHelper.atan2(this.motionY, f2) * 180.0 / 3.1415927410125732);
        while (this.rotationPitch - this.prevRotationPitch < -180.0f) {
            this.prevRotationPitch -= 360.0f;
        }
        while (this.rotationPitch - this.prevRotationPitch >= 180.0f) {
            this.prevRotationPitch += 360.0f;
        }
        while (this.rotationYaw - this.prevRotationYaw < -180.0f) {
            this.prevRotationYaw -= 360.0f;
        }
        while (this.rotationYaw - this.prevRotationYaw >= 180.0f) {
            this.prevRotationYaw += 360.0f;
        }
        this.rotationPitch = this.prevRotationPitch + (this.rotationPitch - this.prevRotationPitch) * 0.2f;
        this.rotationYaw = this.prevRotationYaw + (this.rotationYaw - this.prevRotationYaw) * 0.2f;
        f = 0.92f;
        if (this.onGround || this.isCollidedHorizontally) {
            f = 0.5f;
        }
        int \u260310 = 5;
        double \u260311 = 0.0;
        for (int i = 0; i < \u260310; ++i) {
            AxisAlignedBB axisAlignedBB = this.getEntityBoundingBox();
            double \u260312 = axisAlignedBB.maxY - axisAlignedBB.minY;
            double \u260313 = axisAlignedBB.minY + \u260312 * (double)i / (double)\u260310;
            \u260314 = axisAlignedBB.minY + \u260312 * (double)(i + 1) / (double)\u260310;
            \u2603 = new AxisAlignedBB(axisAlignedBB.minX, \u260313, axisAlignedBB.minZ, axisAlignedBB.maxX, \u260314, axisAlignedBB.maxZ);
            if (!this.worldObj.isAABBInMaterial(\u2603, Material.water)) continue;
            \u260311 += 1.0 / (double)\u260310;
        }
        if (!this.worldObj.isRemote && \u260311 > 0.0) {
            WorldServer worldServer = (WorldServer)this.worldObj;
            int \u260315 = 1;
            BlockPos \u260316 = new BlockPos(this).up();
            if (this.rand.nextFloat() < 0.25f && this.worldObj.isRainingAt(\u260316)) {
                \u260315 = 2;
            }
            if (this.rand.nextFloat() < 0.5f && !this.worldObj.canSeeSky(\u260316)) {
                --\u260315;
            }
            if (this.ticksCatchable > 0) {
                --this.ticksCatchable;
                if (this.ticksCatchable <= 0) {
                    this.ticksCaughtDelay = 0;
                    this.ticksCatchableDelay = 0;
                }
            } else if (this.ticksCatchableDelay > 0) {
                this.ticksCatchableDelay -= \u260315;
                if (this.ticksCatchableDelay <= 0) {
                    this.motionY -= (double)0.2f;
                    this.playSound("random.splash", 0.25f, 1.0f + (this.rand.nextFloat() - this.rand.nextFloat()) * 0.4f);
                    float f3 = MathHelper.floor_double(this.getEntityBoundingBox().minY);
                    worldServer.spawnParticle(EnumParticleTypes.WATER_BUBBLE, this.posX, (double)(f3 + 1.0f), this.posZ, (int)(1.0f + this.width * 20.0f), (double)this.width, 0.0, (double)this.width, (double)0.2f, new int[0]);
                    worldServer.spawnParticle(EnumParticleTypes.WATER_WAKE, this.posX, (double)(f3 + 1.0f), this.posZ, (int)(1.0f + this.width * 20.0f), (double)this.width, 0.0, (double)this.width, (double)0.2f, new int[0]);
                    this.ticksCatchable = MathHelper.getRandomIntegerInRange(this.rand, 10, 30);
                } else {
                    this.fishApproachAngle = (float)((double)this.fishApproachAngle + this.rand.nextGaussian() * 4.0);
                    float f4 = this.fishApproachAngle * ((float)Math.PI / 180);
                    \u2603 = MathHelper.sin(f4);
                    \u2603 = MathHelper.cos(f4);
                    \u260314 = this.posX + (double)(\u2603 * (float)this.ticksCatchableDelay * 0.1f);
                    double \u260317 = (float)MathHelper.floor_double(this.getEntityBoundingBox().minY) + 1.0f;
                    Block \u260318 = worldServer.getBlockState(new BlockPos((int)\u260314, (int)\u260317 - 1, (int)(\u2603 = this.posZ + (double)(\u2603 * (float)this.ticksCatchableDelay * 0.1f)))).getBlock();
                    if (\u260318 == Blocks.water || \u260318 == Blocks.flowing_water) {
                        if (this.rand.nextFloat() < 0.15f) {
                            worldServer.spawnParticle(EnumParticleTypes.WATER_BUBBLE, \u260314, \u260317 - (double)0.1f, \u2603, 1, (double)\u2603, 0.1, (double)\u2603, 0.0, new int[0]);
                        }
                        \u2603 = \u2603 * 0.04f;
                        \u2603 = \u2603 * 0.04f;
                        worldServer.spawnParticle(EnumParticleTypes.WATER_WAKE, \u260314, \u260317, \u2603, 0, (double)\u2603, 0.01, (double)(-\u2603), 1.0, new int[0]);
                        worldServer.spawnParticle(EnumParticleTypes.WATER_WAKE, \u260314, \u260317, \u2603, 0, (double)(-\u2603), 0.01, (double)\u2603, 1.0, new int[0]);
                    }
                }
            } else if (this.ticksCaughtDelay > 0) {
                this.ticksCaughtDelay -= \u260315;
                \u2603 = 0.15f;
                if (this.ticksCaughtDelay < 20) {
                    \u2603 = (float)((double)\u2603 + (double)(20 - this.ticksCaughtDelay) * 0.05);
                } else if (this.ticksCaughtDelay < 40) {
                    \u2603 = (float)((double)\u2603 + (double)(40 - this.ticksCaughtDelay) * 0.02);
                } else if (this.ticksCaughtDelay < 60) {
                    \u2603 = (float)((double)\u2603 + (double)(60 - this.ticksCaughtDelay) * 0.01);
                }
                if (this.rand.nextFloat() < \u2603) {
                    \u2603 = MathHelper.randomFloatClamp(this.rand, 0.0f, 360.0f) * ((float)Math.PI / 180);
                    \u2603 = MathHelper.randomFloatClamp(this.rand, 25.0f, 60.0f);
                    \u260314 = this.posX + (double)(MathHelper.sin(\u2603) * \u2603 * 0.1f);
                    Block \u260319 = worldServer.getBlockState(new BlockPos((int)\u260314, (int)(\u2603 = (double)((float)MathHelper.floor_double(this.getEntityBoundingBox().minY) + 1.0f)) - 1, (int)(\u2603 = this.posZ + (double)(MathHelper.cos(\u2603) * \u2603 * 0.1f)))).getBlock();
                    if (\u260319 == Blocks.water || \u260319 == Blocks.flowing_water) {
                        worldServer.spawnParticle(EnumParticleTypes.WATER_SPLASH, \u260314, \u2603, \u2603, 2 + this.rand.nextInt(2), (double)0.1f, 0.0, (double)0.1f, 0.0, new int[0]);
                    }
                }
                if (this.ticksCaughtDelay <= 0) {
                    this.fishApproachAngle = MathHelper.randomFloatClamp(this.rand, 0.0f, 360.0f);
                    this.ticksCatchableDelay = MathHelper.getRandomIntegerInRange(this.rand, 20, 80);
                }
            } else {
                this.ticksCaughtDelay = MathHelper.getRandomIntegerInRange(this.rand, 100, 900);
                this.ticksCaughtDelay -= EnchantmentHelper.getLureModifier(this.angler) * 20 * 5;
            }
            if (this.ticksCatchable > 0) {
                this.motionY -= (double)(this.rand.nextFloat() * this.rand.nextFloat() * this.rand.nextFloat()) * 0.2;
            }
        }
        double d = \u260311 * 2.0 - 1.0;
        this.motionY += (double)0.04f * d;
        if (\u260311 > 0.0) {
            f = (float)((double)f * 0.9);
            this.motionY *= 0.8;
        }
        this.motionX *= (double)f;
        this.motionY *= (double)f;
        this.motionZ *= (double)f;
        this.setPosition(this.posX, this.posY, this.posZ);
    }

    @Override
    public void writeEntityToNBT(NBTTagCompound nBTTagCompound) {
        nBTTagCompound.setShort("xTile", (short)this.xTile);
        nBTTagCompound.setShort("yTile", (short)this.yTile);
        nBTTagCompound.setShort("zTile", (short)this.zTile);
        ResourceLocation resourceLocation = (ResourceLocation)Block.blockRegistry.getNameForObject(this.inTile);
        nBTTagCompound.setString("inTile", resourceLocation == null ? "" : resourceLocation.toString());
        nBTTagCompound.setByte("shake", (byte)this.shake);
        nBTTagCompound.setByte("inGround", (byte)(this.inGround ? (char)'\u0001' : '\u0000'));
    }

    @Override
    public void readEntityFromNBT(NBTTagCompound nBTTagCompound) {
        this.xTile = nBTTagCompound.getShort("xTile");
        this.yTile = nBTTagCompound.getShort("yTile");
        this.zTile = nBTTagCompound.getShort("zTile");
        this.inTile = nBTTagCompound.hasKey("inTile", 8) ? Block.getBlockFromName(nBTTagCompound.getString("inTile")) : Block.getBlockById(nBTTagCompound.getByte("inTile") & 0xFF);
        this.shake = nBTTagCompound.getByte("shake") & 0xFF;
        this.inGround = nBTTagCompound.getByte("inGround") == 1;
    }

    public int handleHookRetraction() {
        if (this.worldObj.isRemote) {
            return 0;
        }
        int \u26032 = 0;
        if (this.caughtEntity != null) {
            double d = this.angler.posX - this.posX;
            \u2603 = this.angler.posY - this.posY;
            \u2603 = this.angler.posZ - this.posZ;
            \u2603 = MathHelper.sqrt_double(d * d + \u2603 * \u2603 + \u2603 * \u2603);
            \u2603 = 0.1;
            this.caughtEntity.motionX += d * \u2603;
            this.caughtEntity.motionY += \u2603 * \u2603 + (double)MathHelper.sqrt_double(\u2603) * 0.08;
            this.caughtEntity.motionZ += \u2603 * \u2603;
            \u26032 = 3;
        } else if (this.ticksCatchable > 0) {
            EntityItem entityItem = new EntityItem(this.worldObj, this.posX, this.posY, this.posZ, this.getFishingResult());
            double \u26033 = this.angler.posX - this.posX;
            double \u26034 = this.angler.posY - this.posY;
            double \u26035 = this.angler.posZ - this.posZ;
            double \u26036 = MathHelper.sqrt_double(\u26033 * \u26033 + \u26034 * \u26034 + \u26035 * \u26035);
            double \u26037 = 0.1;
            entityItem.motionX = \u26033 * \u26037;
            entityItem.motionY = \u26034 * \u26037 + (double)MathHelper.sqrt_double(\u26036) * 0.08;
            entityItem.motionZ = \u26035 * \u26037;
            this.worldObj.spawnEntityInWorld(entityItem);
            this.angler.worldObj.spawnEntityInWorld(new EntityXPOrb(this.angler.worldObj, this.angler.posX, this.angler.posY + 0.5, this.angler.posZ + 0.5, this.rand.nextInt(6) + 1));
            \u26032 = 1;
        }
        if (this.inGround) {
            \u26032 = 2;
        }
        this.setDead();
        this.angler.fishEntity = null;
        return \u26032;
    }

    private ItemStack getFishingResult() {
        float f = this.worldObj.rand.nextFloat();
        int \u26032 = EnchantmentHelper.getLuckOfSeaModifier(this.angler);
        int \u26033 = EnchantmentHelper.getLureModifier(this.angler);
        \u2603 = 0.1f - (float)\u26032 * 0.025f - (float)\u26033 * 0.01f;
        \u2603 = 0.05f + (float)\u26032 * 0.01f - (float)\u26033 * 0.01f;
        \u2603 = MathHelper.clamp_float(\u2603, 0.0f, 1.0f);
        \u2603 = MathHelper.clamp_float(\u2603, 0.0f, 1.0f);
        if (f < \u2603) {
            this.angler.triggerAchievement(StatList.junkFishedStat);
            return WeightedRandom.getRandomItem(this.rand, JUNK).getItemStack(this.rand);
        }
        if ((f -= \u2603) < \u2603) {
            this.angler.triggerAchievement(StatList.treasureFishedStat);
            return WeightedRandom.getRandomItem(this.rand, TREASURE).getItemStack(this.rand);
        }
        f -= \u2603;
        this.angler.triggerAchievement(StatList.fishCaughtStat);
        return WeightedRandom.getRandomItem(this.rand, FISH).getItemStack(this.rand);
    }

    @Override
    public void setDead() {
        super.setDead();
        if (this.angler != null) {
            this.angler.fishEntity = null;
        }
    }
}

