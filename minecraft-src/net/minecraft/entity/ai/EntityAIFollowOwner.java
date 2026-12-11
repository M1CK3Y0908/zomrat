/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.entity.ai;

import net.minecraft.block.Block;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.ai.EntityAIBase;
import net.minecraft.entity.passive.EntityTameable;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.pathfinding.PathNavigate;
import net.minecraft.pathfinding.PathNavigateGround;
import net.minecraft.util.BlockPos;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

public class EntityAIFollowOwner
extends EntityAIBase {
    private EntityTameable thePet;
    private EntityLivingBase theOwner;
    World theWorld;
    private double followSpeed;
    private PathNavigate petPathfinder;
    private int field_75343_h;
    float maxDist;
    float minDist;
    private boolean field_75344_i;

    public EntityAIFollowOwner(EntityTameable entityTameable, double d, float f, float f2) {
        this.thePet = entityTameable;
        this.theWorld = entityTameable.worldObj;
        this.followSpeed = d;
        this.petPathfinder = entityTameable.getNavigator();
        this.minDist = f;
        this.maxDist = f2;
        this.setMutexBits(3);
        if (!(entityTameable.getNavigator() instanceof PathNavigateGround)) {
            throw new IllegalArgumentException("Unsupported mob type for FollowOwnerGoal");
        }
    }

    @Override
    public boolean shouldExecute() {
        EntityLivingBase entityLivingBase = this.thePet.getOwner();
        if (entityLivingBase == null) {
            return false;
        }
        if (entityLivingBase instanceof EntityPlayer && ((EntityPlayer)entityLivingBase).isSpectator()) {
            return false;
        }
        if (this.thePet.isSitting()) {
            return false;
        }
        if (this.thePet.getDistanceSqToEntity(entityLivingBase) < (double)(this.minDist * this.minDist)) {
            return false;
        }
        this.theOwner = entityLivingBase;
        return true;
    }

    @Override
    public boolean continueExecuting() {
        return !this.petPathfinder.noPath() && this.thePet.getDistanceSqToEntity(this.theOwner) > (double)(this.maxDist * this.maxDist) && !this.thePet.isSitting();
    }

    @Override
    public void startExecuting() {
        this.field_75343_h = 0;
        this.field_75344_i = ((PathNavigateGround)this.thePet.getNavigator()).getAvoidsWater();
        ((PathNavigateGround)this.thePet.getNavigator()).setAvoidsWater(false);
    }

    @Override
    public void resetTask() {
        this.theOwner = null;
        this.petPathfinder.clearPathEntity();
        ((PathNavigateGround)this.thePet.getNavigator()).setAvoidsWater(true);
    }

    private boolean func_181065_a(BlockPos blockPos) {
        IBlockState iBlockState = this.theWorld.getBlockState(blockPos);
        Block \u26032 = iBlockState.getBlock();
        if (\u26032 == Blocks.air) {
            return true;
        }
        return !\u26032.isFullCube();
    }

    @Override
    public void updateTask() {
        this.thePet.getLookHelper().setLookPositionWithEntity(this.theOwner, 10.0f, this.thePet.getVerticalFaceSpeed());
        if (this.thePet.isSitting()) {
            return;
        }
        if (--this.field_75343_h > 0) {
            return;
        }
        this.field_75343_h = 10;
        if (this.petPathfinder.tryMoveToEntityLiving(this.theOwner, this.followSpeed)) {
            return;
        }
        if (this.thePet.getLeashed()) {
            return;
        }
        if (this.thePet.getDistanceSqToEntity(this.theOwner) < 144.0) {
            return;
        }
        int n = MathHelper.floor_double(this.theOwner.posX) - 2;
        \u2603 = MathHelper.floor_double(this.theOwner.posZ) - 2;
        \u2603 = MathHelper.floor_double(this.theOwner.getEntityBoundingBox().minY);
        for (\u2603 = 0; \u2603 <= 4; ++\u2603) {
            for (\u2603 = 0; \u2603 <= 4; ++\u2603) {
                if (\u2603 >= 1 && \u2603 >= 1 && \u2603 <= 3 && \u2603 <= 3 || !World.doesBlockHaveSolidTopSurface(this.theWorld, new BlockPos(n + \u2603, \u2603 - 1, \u2603 + \u2603)) || !this.func_181065_a(new BlockPos(n + \u2603, \u2603, \u2603 + \u2603)) || !this.func_181065_a(new BlockPos(n + \u2603, \u2603 + 1, \u2603 + \u2603))) continue;
                this.thePet.setLocationAndAngles((float)(n + \u2603) + 0.5f, \u2603, (float)(\u2603 + \u2603) + 0.5f, this.thePet.rotationYaw, this.thePet.rotationPitch);
                this.petPathfinder.clearPathEntity();
                return;
            }
        }
    }
}

