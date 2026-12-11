/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.pathfinding;

import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.monster.EntityZombie;
import net.minecraft.entity.passive.EntityChicken;
import net.minecraft.init.Blocks;
import net.minecraft.pathfinding.PathFinder;
import net.minecraft.pathfinding.PathNavigate;
import net.minecraft.pathfinding.PathPoint;
import net.minecraft.util.BlockPos;
import net.minecraft.util.MathHelper;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;
import net.minecraft.world.pathfinder.WalkNodeProcessor;

public class PathNavigateGround
extends PathNavigate {
    protected WalkNodeProcessor nodeProcessor;
    private boolean shouldAvoidSun;

    public PathNavigateGround(EntityLiving entityLiving, World world) {
        super(entityLiving, world);
    }

    @Override
    protected PathFinder getPathFinder() {
        this.nodeProcessor = new WalkNodeProcessor();
        this.nodeProcessor.setEnterDoors(true);
        return new PathFinder(this.nodeProcessor);
    }

    @Override
    protected boolean canNavigate() {
        return this.theEntity.onGround || this.getCanSwim() && this.isInLiquid() || this.theEntity.isRiding() && this.theEntity instanceof EntityZombie && this.theEntity.ridingEntity instanceof EntityChicken;
    }

    @Override
    protected Vec3 getEntityPosition() {
        return new Vec3(this.theEntity.posX, this.getPathablePosY(), this.theEntity.posZ);
    }

    private int getPathablePosY() {
        if (!this.theEntity.isInWater() || !this.getCanSwim()) {
            return (int)(this.theEntity.getEntityBoundingBox().minY + 0.5);
        }
        int n = (int)this.theEntity.getEntityBoundingBox().minY;
        Block \u26032 = this.worldObj.getBlockState(new BlockPos(MathHelper.floor_double(this.theEntity.posX), n, MathHelper.floor_double(this.theEntity.posZ))).getBlock();
        \u2603 = 0;
        while (\u26032 == Blocks.flowing_water || \u26032 == Blocks.water) {
            \u26032 = this.worldObj.getBlockState(new BlockPos(MathHelper.floor_double(this.theEntity.posX), ++n, MathHelper.floor_double(this.theEntity.posZ))).getBlock();
            if (++\u2603 <= 16) continue;
            return (int)this.theEntity.getEntityBoundingBox().minY;
        }
        return n;
    }

    @Override
    protected void removeSunnyPath() {
        super.removeSunnyPath();
        if (this.shouldAvoidSun) {
            if (this.worldObj.canSeeSky(new BlockPos(MathHelper.floor_double(this.theEntity.posX), (int)(this.theEntity.getEntityBoundingBox().minY + 0.5), MathHelper.floor_double(this.theEntity.posZ)))) {
                return;
            }
            for (int i = 0; i < this.currentPath.getCurrentPathLength(); ++i) {
                PathPoint pathPoint = this.currentPath.getPathPointFromIndex(i);
                if (!this.worldObj.canSeeSky(new BlockPos(pathPoint.xCoord, pathPoint.yCoord, pathPoint.zCoord))) continue;
                this.currentPath.setCurrentPathLength(i - 1);
                return;
            }
        }
    }

    @Override
    protected boolean isDirectPathBetweenPoints(Vec3 vec3, Vec3 vec32, int n, int n2, int n3) {
        \u2603 = MathHelper.floor_double(vec3.xCoord);
        \u2603 = MathHelper.floor_double(vec3.zCoord);
        double d = vec32.xCoord - vec3.xCoord;
        \u2603 = vec32.zCoord - vec3.zCoord;
        \u2603 = d * d + \u2603 * \u2603;
        if (\u2603 < 1.0E-8) {
            return false;
        }
        \u2603 = 1.0 / Math.sqrt(\u2603);
        if (!this.isSafeToStandAt(\u2603, (int)vec3.yCoord, \u2603, n += 2, n2, n3 += 2, vec3, d *= \u2603, \u2603 *= \u2603)) {
            return false;
        }
        n -= 2;
        n3 -= 2;
        \u2603 = 1.0 / Math.abs(d);
        \u2603 = 1.0 / Math.abs(\u2603);
        \u2603 = (double)(\u2603 * 1) - vec3.xCoord;
        \u2603 = (double)(\u2603 * 1) - vec3.zCoord;
        if (d >= 0.0) {
            \u2603 += 1.0;
        }
        if (\u2603 >= 0.0) {
            \u2603 += 1.0;
        }
        \u2603 /= d;
        \u2603 /= \u2603;
        int \u26032 = d < 0.0 ? -1 : 1;
        int \u26033 = \u2603 < 0.0 ? -1 : 1;
        int \u26034 = MathHelper.floor_double(vec32.xCoord);
        int \u26035 = MathHelper.floor_double(vec32.zCoord);
        int \u26036 = \u26034 - \u2603;
        int \u26037 = \u26035 - \u2603;
        while (\u26036 * \u26032 > 0 || \u26037 * \u26033 > 0) {
            if (\u2603 < \u2603) {
                \u2603 += \u2603;
                \u26036 = \u26034 - (\u2603 += \u26032);
            } else {
                \u2603 += \u2603;
                \u26037 = \u26035 - (\u2603 += \u26033);
            }
            if (this.isSafeToStandAt(\u2603, (int)vec3.yCoord, \u2603, n, n2, n3, vec3, d, \u2603)) continue;
            return false;
        }
        return true;
    }

    private boolean isSafeToStandAt(int n, int n2, int n3, int n4, int n5, int n6, Vec3 vec3, double d, double d2) {
        int n7 = n - n4 / 2;
        \u2603 = n3 - n6 / 2;
        if (!this.isPositionClear(n7, n2, \u2603, n4, n5, n6, vec3, d, d2)) {
            return false;
        }
        for (\u2603 = n7; \u2603 < n7 + n4; ++\u2603) {
            for (\u2603 = \u2603; \u2603 < \u2603 + n6; ++\u2603) {
                double d3 = (double)\u2603 + 0.5 - vec3.xCoord;
                \u2603 = (double)\u2603 + 0.5 - vec3.zCoord;
                if (d3 * d + \u2603 * d2 < 0.0) continue;
                Block \u26032 = this.worldObj.getBlockState(new BlockPos(\u2603, n2 - 1, \u2603)).getBlock();
                Material \u26033 = \u26032.getMaterial();
                if (\u26033 == Material.air) {
                    return false;
                }
                if (\u26033 == Material.water && !this.theEntity.isInWater()) {
                    return false;
                }
                if (\u26033 != Material.lava) continue;
                return false;
            }
        }
        return true;
    }

    private boolean isPositionClear(int n, int n2, int n3, int n4, int n5, int n6, Vec3 vec3, double d, double d2) {
        for (BlockPos blockPos : BlockPos.getAllInBox(new BlockPos(n, n2, n3), new BlockPos(n + n4 - 1, n2 + n5 - 1, n3 + n6 - 1))) {
            double d3 = (double)blockPos.getX() + 0.5 - vec3.xCoord;
            if (d3 * d + (\u2603 = (double)blockPos.getZ() + 0.5 - vec3.zCoord) * d2 < 0.0 || (\u2603 = this.worldObj.getBlockState(blockPos).getBlock()).isPassable(this.worldObj, blockPos)) continue;
            return false;
        }
        return true;
    }

    public void setAvoidsWater(boolean bl) {
        this.nodeProcessor.setAvoidsWater(bl);
    }

    public boolean getAvoidsWater() {
        return this.nodeProcessor.getAvoidsWater();
    }

    public void setBreakDoors(boolean bl) {
        this.nodeProcessor.setBreakDoors(bl);
    }

    public void setEnterDoors(boolean bl) {
        this.nodeProcessor.setEnterDoors(bl);
    }

    public boolean getEnterDoors() {
        return this.nodeProcessor.getEnterDoors();
    }

    public void setCanSwim(boolean bl) {
        this.nodeProcessor.setCanSwim(bl);
    }

    public boolean getCanSwim() {
        return this.nodeProcessor.getCanSwim();
    }

    public void setAvoidSun(boolean bl) {
        this.shouldAvoidSun = bl;
    }
}

