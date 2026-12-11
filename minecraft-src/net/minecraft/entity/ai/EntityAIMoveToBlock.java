/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.entity.ai;

import net.minecraft.entity.EntityCreature;
import net.minecraft.entity.ai.EntityAIBase;
import net.minecraft.util.BlockPos;
import net.minecraft.world.World;

public abstract class EntityAIMoveToBlock
extends EntityAIBase {
    private final EntityCreature theEntity;
    private final double movementSpeed;
    protected int runDelay;
    private int timeoutCounter;
    private int field_179490_f;
    protected BlockPos destinationBlock = BlockPos.ORIGIN;
    private boolean isAboveDestination;
    private int searchLength;

    public EntityAIMoveToBlock(EntityCreature entityCreature, double d, int n) {
        this.theEntity = entityCreature;
        this.movementSpeed = d;
        this.searchLength = n;
        this.setMutexBits(5);
    }

    @Override
    public boolean shouldExecute() {
        if (this.runDelay > 0) {
            --this.runDelay;
            return false;
        }
        this.runDelay = 200 + this.theEntity.getRNG().nextInt(200);
        return this.searchForDestination();
    }

    @Override
    public boolean continueExecuting() {
        return this.timeoutCounter >= -this.field_179490_f && this.timeoutCounter <= 1200 && this.shouldMoveTo(this.theEntity.worldObj, this.destinationBlock);
    }

    @Override
    public void startExecuting() {
        this.theEntity.getNavigator().tryMoveToXYZ((double)this.destinationBlock.getX() + 0.5, this.destinationBlock.getY() + 1, (double)this.destinationBlock.getZ() + 0.5, this.movementSpeed);
        this.timeoutCounter = 0;
        this.field_179490_f = this.theEntity.getRNG().nextInt(this.theEntity.getRNG().nextInt(1200) + 1200) + 1200;
    }

    @Override
    public void resetTask() {
    }

    @Override
    public void updateTask() {
        if (this.theEntity.getDistanceSqToCenter(this.destinationBlock.up()) > 1.0) {
            this.isAboveDestination = false;
            ++this.timeoutCounter;
            if (this.timeoutCounter % 40 == 0) {
                this.theEntity.getNavigator().tryMoveToXYZ((double)this.destinationBlock.getX() + 0.5, this.destinationBlock.getY() + 1, (double)this.destinationBlock.getZ() + 0.5, this.movementSpeed);
            }
        } else {
            this.isAboveDestination = true;
            --this.timeoutCounter;
        }
    }

    protected boolean getIsAboveDestination() {
        return this.isAboveDestination;
    }

    private boolean searchForDestination() {
        int n = this.searchLength;
        boolean \u26032 = true;
        BlockPos \u26033 = new BlockPos(this.theEntity);
        n2 = 0;
        while (n2 <= 1) {
            int n2;
            for (\u2603 = 0; \u2603 < n; ++\u2603) {
                n4 = 0;
                while (n4 <= \u2603) {
                    int n3 = \u26034 = n4 < \u2603 && n4 > -\u2603 ? \u2603 : 0;
                    while (\u26034 <= \u2603) {
                        BlockPos blockPos = \u26033.add(n4, n2 - 1, \u26034);
                        if (this.theEntity.isWithinHomeDistanceFromPosition(blockPos) && this.shouldMoveTo(this.theEntity.worldObj, blockPos)) {
                            this.destinationBlock = blockPos;
                            return true;
                        }
                        int \u26034 = \u26034 > 0 ? -\u26034 : 1 - \u26034;
                    }
                    int n4 = n4 > 0 ? -n4 : 1 - n4;
                }
            }
            n2 = n2 > 0 ? -n2 : 1 - n2;
        }
        return false;
    }

    protected abstract boolean shouldMoveTo(World var1, BlockPos var2);
}

