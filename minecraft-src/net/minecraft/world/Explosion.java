/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.google.common.collect.Lists
 *  com.google.common.collect.Maps
 *  com.google.common.collect.Sets
 */
package net.minecraft.world;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.collect.Sets;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.enchantment.EnchantmentProtection;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.item.EntityTNTPrimed;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.BlockPos;
import net.minecraft.util.DamageSource;
import net.minecraft.util.EnumParticleTypes;
import net.minecraft.util.MathHelper;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;

public class Explosion {
    private final boolean isFlaming;
    private final boolean isSmoking;
    private final Random explosionRNG = new Random();
    private final World worldObj;
    private final double explosionX;
    private final double explosionY;
    private final double explosionZ;
    private final Entity exploder;
    private final float explosionSize;
    private final List<BlockPos> affectedBlockPositions = Lists.newArrayList();
    private final Map<EntityPlayer, Vec3> playerKnockbackMap = Maps.newHashMap();

    public Explosion(World world, Entity entity, double d, double d2, double d3, float f, List<BlockPos> list) {
        this(world, entity, d, d2, d3, f, false, true, list);
    }

    public Explosion(World world, Entity entity, double d, double d2, double d3, float f, boolean bl, boolean bl2, List<BlockPos> list) {
        this(world, entity, d, d2, d3, f, bl, bl2);
        this.affectedBlockPositions.addAll(list);
    }

    public Explosion(World world, Entity entity, double d, double d2, double d3, float f, boolean bl, boolean bl2) {
        this.worldObj = world;
        this.exploder = entity;
        this.explosionSize = f;
        this.explosionX = d;
        this.explosionY = d2;
        this.explosionZ = d3;
        this.isFlaming = bl;
        this.isSmoking = bl2;
    }

    public void doExplosionA() {
        HashSet hashSet = Sets.newHashSet();
        int \u26032 = 16;
        for (int i = 0; i < 16; ++i) {
            for (\u26036 = 0; \u26036 < 16; ++\u26036) {
                for (\u26037 = 0; \u26037 < 16; ++\u26037) {
                    if (i != 0 && i != 15 && \u26036 != 0 && \u26036 != 15 && \u26037 != 0 && \u26037 != 15) continue;
                    double d = (float)i / 15.0f * 2.0f - 1.0f;
                    \u2603 = (float)\u26036 / 15.0f * 2.0f - 1.0f;
                    \u2603 = (float)\u26037 / 15.0f * 2.0f - 1.0f;
                    \u2603 = Math.sqrt(d * d + \u2603 * \u2603 + \u2603 * \u2603);
                    d /= \u2603;
                    \u2603 /= \u2603;
                    \u2603 /= \u2603;
                    \u2603 = this.explosionX;
                    \u2603 = this.explosionY;
                    \u2603 = this.explosionZ;
                    float \u26033 = 0.3f;
                    for (float f = this.explosionSize * (0.7f + this.worldObj.rand.nextFloat() * 0.6f); f > 0.0f; f -= 0.22500001f) {
                        BlockPos blockPos = new BlockPos(\u2603, \u2603, \u2603);
                        IBlockState \u26034 = this.worldObj.getBlockState(blockPos);
                        if (\u26034.getBlock().getMaterial() != Material.air) {
                            float f2 = this.exploder != null ? this.exploder.getExplosionResistance(this, this.worldObj, blockPos, \u26034) : \u26034.getBlock().getExplosionResistance(null);
                            f -= (f2 + 0.3f) * 0.3f;
                        }
                        if (f > 0.0f && (this.exploder == null || this.exploder.verifyExplosion(this, this.worldObj, blockPos, \u26034, f))) {
                            hashSet.add(blockPos);
                        }
                        \u2603 += d * (double)0.3f;
                        \u2603 += \u2603 * (double)0.3f;
                        \u2603 += \u2603 * (double)0.3f;
                    }
                }
            }
        }
        this.affectedBlockPositions.addAll(hashSet);
        float \u26035 = this.explosionSize * 2.0f;
        int \u26036 = MathHelper.floor_double(this.explosionX - (double)\u26035 - 1.0);
        int \u26037 = MathHelper.floor_double(this.explosionX + (double)\u26035 + 1.0);
        int \u26038 = MathHelper.floor_double(this.explosionY - (double)\u26035 - 1.0);
        int \u26039 = MathHelper.floor_double(this.explosionY + (double)\u26035 + 1.0);
        int \u260310 = MathHelper.floor_double(this.explosionZ - (double)\u26035 - 1.0);
        int \u260311 = MathHelper.floor_double(this.explosionZ + (double)\u26035 + 1.0);
        List<Entity> \u260312 = this.worldObj.getEntitiesWithinAABBExcludingEntity(this.exploder, new AxisAlignedBB(\u26036, \u26038, \u260310, \u26037, \u26039, \u260311));
        Vec3 \u260313 = new Vec3(this.explosionX, this.explosionY, this.explosionZ);
        for (int i = 0; i < \u260312.size(); ++i) {
            Entity entity = \u260312.get(i);
            if (entity.isImmuneToExplosions() || !((\u2603 = entity.getDistance(this.explosionX, this.explosionY, this.explosionZ) / (double)\u26035) <= 1.0) || (\u2603 = (double)MathHelper.sqrt_double((\u2603 = entity.posX - this.explosionX) * \u2603 + (\u2603 = entity.posY + (double)entity.getEyeHeight() - this.explosionY) * \u2603 + (\u2603 = entity.posZ - this.explosionZ) * \u2603)) == 0.0) continue;
            \u2603 /= \u2603;
            \u2603 /= \u2603;
            \u2603 /= \u2603;
            double \u260314 = this.worldObj.getBlockDensity(\u260313, entity.getEntityBoundingBox());
            double \u260315 = (1.0 - \u2603) * \u260314;
            entity.attackEntityFrom(DamageSource.setExplosionSource(this), (int)((\u260315 * \u260315 + \u260315) / 2.0 * 8.0 * (double)\u26035 + 1.0));
            double \u260316 = EnchantmentProtection.func_92092_a(entity, \u260315);
            entity.motionX += \u2603 * \u260316;
            entity.motionY += \u2603 * \u260316;
            entity.motionZ += \u2603 * \u260316;
            if (!(entity instanceof EntityPlayer) || ((EntityPlayer)entity).capabilities.disableDamage) continue;
            this.playerKnockbackMap.put((EntityPlayer)entity, new Vec3(\u2603 * \u260315, \u2603 * \u260315, \u2603 * \u260315));
        }
    }

    public void doExplosionB(boolean bl) {
        this.worldObj.playSoundEffect(this.explosionX, this.explosionY, this.explosionZ, "random.explode", 4.0f, (1.0f + (this.worldObj.rand.nextFloat() - this.worldObj.rand.nextFloat()) * 0.2f) * 0.7f);
        if (this.explosionSize < 2.0f || !this.isSmoking) {
            this.worldObj.spawnParticle(EnumParticleTypes.EXPLOSION_LARGE, this.explosionX, this.explosionY, this.explosionZ, 1.0, 0.0, 0.0, new int[0]);
        } else {
            this.worldObj.spawnParticle(EnumParticleTypes.EXPLOSION_HUGE, this.explosionX, this.explosionY, this.explosionZ, 1.0, 0.0, 0.0, new int[0]);
        }
        if (this.isSmoking) {
            for (BlockPos blockPos : this.affectedBlockPositions) {
                Block block = this.worldObj.getBlockState(blockPos).getBlock();
                if (bl) {
                    double d = (float)blockPos.getX() + this.worldObj.rand.nextFloat();
                    \u2603 = (float)blockPos.getY() + this.worldObj.rand.nextFloat();
                    \u2603 = (float)blockPos.getZ() + this.worldObj.rand.nextFloat();
                    \u2603 = d - this.explosionX;
                    \u2603 = \u2603 - this.explosionY;
                    \u2603 = \u2603 - this.explosionZ;
                    \u2603 = MathHelper.sqrt_double(\u2603 * \u2603 + \u2603 * \u2603 + \u2603 * \u2603);
                    \u2603 /= \u2603;
                    \u2603 /= \u2603;
                    \u2603 /= \u2603;
                    \u2603 = 0.5 / (\u2603 / (double)this.explosionSize + 0.1);
                    this.worldObj.spawnParticle(EnumParticleTypes.EXPLOSION_NORMAL, (d + this.explosionX * 1.0) / 2.0, (\u2603 + this.explosionY * 1.0) / 2.0, (\u2603 + this.explosionZ * 1.0) / 2.0, \u2603 *= (\u2603 *= (double)(this.worldObj.rand.nextFloat() * this.worldObj.rand.nextFloat() + 0.3f)), \u2603 *= \u2603, \u2603 *= \u2603, new int[0]);
                    this.worldObj.spawnParticle(EnumParticleTypes.SMOKE_NORMAL, d, \u2603, \u2603, \u2603, \u2603, \u2603, new int[0]);
                }
                if (block.getMaterial() == Material.air) continue;
                if (block.canDropFromExplosion(this)) {
                    block.dropBlockAsItemWithChance(this.worldObj, blockPos, this.worldObj.getBlockState(blockPos), 1.0f / this.explosionSize, 0);
                }
                this.worldObj.setBlockState(blockPos, Blocks.air.getDefaultState(), 3);
                block.onBlockDestroyedByExplosion(this.worldObj, blockPos, this);
            }
        }
        if (this.isFlaming) {
            for (BlockPos blockPos : this.affectedBlockPositions) {
                if (this.worldObj.getBlockState(blockPos).getBlock().getMaterial() != Material.air || !this.worldObj.getBlockState(blockPos.down()).getBlock().isFullBlock() || this.explosionRNG.nextInt(3) != 0) continue;
                this.worldObj.setBlockState(blockPos, Blocks.fire.getDefaultState());
            }
        }
    }

    public Map<EntityPlayer, Vec3> getPlayerKnockbackMap() {
        return this.playerKnockbackMap;
    }

    public EntityLivingBase getExplosivePlacedBy() {
        if (this.exploder == null) {
            return null;
        }
        if (this.exploder instanceof EntityTNTPrimed) {
            return ((EntityTNTPrimed)this.exploder).getTntPlacedBy();
        }
        if (this.exploder instanceof EntityLivingBase) {
            return (EntityLivingBase)this.exploder;
        }
        return null;
    }

    public void clearAffectedBlockPositions() {
        this.affectedBlockPositions.clear();
    }

    public List<BlockPos> getAffectedBlockPositions() {
        return this.affectedBlockPositions;
    }
}

