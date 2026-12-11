/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.entity.ai;

import net.minecraft.block.Block;
import net.minecraft.block.BlockDoor;
import net.minecraft.block.material.Material;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.ai.EntityAIBase;
import net.minecraft.pathfinding.PathEntity;
import net.minecraft.pathfinding.PathNavigateGround;
import net.minecraft.pathfinding.PathPoint;
import net.minecraft.util.BlockPos;

public abstract class EntityAIDoorInteract
extends EntityAIBase {
    protected EntityLiving theEntity;
    protected BlockPos doorPosition = BlockPos.ORIGIN;
    protected BlockDoor doorBlock;
    boolean hasStoppedDoorInteraction;
    float entityPositionX;
    float entityPositionZ;

    public EntityAIDoorInteract(EntityLiving entityLiving) {
        this.theEntity = entityLiving;
        if (!(entityLiving.getNavigator() instanceof PathNavigateGround)) {
            throw new IllegalArgumentException("Unsupported mob type for DoorInteractGoal");
        }
    }

    @Override
    public boolean shouldExecute() {
        if (!this.theEntity.isCollidedHorizontally) {
            return false;
        }
        PathNavigateGround pathNavigateGround = (PathNavigateGround)this.theEntity.getNavigator();
        PathEntity \u26032 = pathNavigateGround.getPath();
        if (\u26032 == null || \u26032.isFinished() || !pathNavigateGround.getEnterDoors()) {
            return false;
        }
        for (int i = 0; i < Math.min(\u26032.getCurrentPathIndex() + 2, \u26032.getCurrentPathLength()); ++i) {
            PathPoint pathPoint = \u26032.getPathPointFromIndex(i);
            this.doorPosition = new BlockPos(pathPoint.xCoord, pathPoint.yCoord + 1, pathPoint.zCoord);
            if (this.theEntity.getDistanceSq(this.doorPosition.getX(), this.theEntity.posY, this.doorPosition.getZ()) > 2.25) continue;
            this.doorBlock = this.getBlockDoor(this.doorPosition);
            if (this.doorBlock == null) continue;
            return true;
        }
        this.doorPosition = new BlockPos(this.theEntity).up();
        this.doorBlock = this.getBlockDoor(this.doorPosition);
        return this.doorBlock != null;
    }

    @Override
    public boolean continueExecuting() {
        return !this.hasStoppedDoorInteraction;
    }

    @Override
    public void startExecuting() {
        this.hasStoppedDoorInteraction = false;
        this.entityPositionX = (float)((double)((float)this.doorPosition.getX() + 0.5f) - this.theEntity.posX);
        this.entityPositionZ = (float)((double)((float)this.doorPosition.getZ() + 0.5f) - this.theEntity.posZ);
    }

    @Override
    public void updateTask() {
        float f = (float)((double)((float)this.doorPosition.getX() + 0.5f) - this.theEntity.posX);
        \u2603 = this.entityPositionX * f + this.entityPositionZ * (\u2603 = (float)((double)((float)this.doorPosition.getZ() + 0.5f) - this.theEntity.posZ));
        if (\u2603 < 0.0f) {
            this.hasStoppedDoorInteraction = true;
        }
    }

    private BlockDoor getBlockDoor(BlockPos blockPos) {
        Block block = this.theEntity.worldObj.getBlockState(blockPos).getBlock();
        if (block instanceof BlockDoor && block.getMaterial() == Material.wood) {
            return (BlockDoor)block;
        }
        return null;
    }
}

