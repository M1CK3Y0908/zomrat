/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.pathfinder;

import net.minecraft.block.Block;
import net.minecraft.block.BlockDoor;
import net.minecraft.block.BlockFence;
import net.minecraft.block.BlockFenceGate;
import net.minecraft.block.BlockRailBase;
import net.minecraft.block.BlockWall;
import net.minecraft.block.material.Material;
import net.minecraft.entity.Entity;
import net.minecraft.init.Blocks;
import net.minecraft.pathfinding.PathPoint;
import net.minecraft.util.BlockPos;
import net.minecraft.util.MathHelper;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.pathfinder.NodeProcessor;

public class WalkNodeProcessor
extends NodeProcessor {
    private boolean canEnterDoors;
    private boolean canBreakDoors;
    private boolean avoidsWater;
    private boolean canSwim;
    private boolean shouldAvoidWater;

    @Override
    public void initProcessor(IBlockAccess iBlockAccess, Entity entity) {
        super.initProcessor(iBlockAccess, entity);
        this.shouldAvoidWater = this.avoidsWater;
    }

    @Override
    public void postProcess() {
        super.postProcess();
        this.avoidsWater = this.shouldAvoidWater;
    }

    @Override
    public PathPoint getPathPointTo(Entity entity) {
        if (this.canSwim && entity.isInWater()) {
            int n = (int)entity.getEntityBoundingBox().minY;
            BlockPos.MutableBlockPos \u26032 = new BlockPos.MutableBlockPos(MathHelper.floor_double(entity.posX), n, MathHelper.floor_double(entity.posZ));
            Block \u26033 = this.blockaccess.getBlockState(\u26032).getBlock();
            while (\u26033 == Blocks.flowing_water || \u26033 == Blocks.water) {
                \u26032.set(MathHelper.floor_double(entity.posX), ++n, MathHelper.floor_double(entity.posZ));
                \u26033 = this.blockaccess.getBlockState(\u26032).getBlock();
            }
            this.avoidsWater = false;
        } else {
            n = MathHelper.floor_double(entity.getEntityBoundingBox().minY + 0.5);
        }
        return this.openPoint(MathHelper.floor_double(entity.getEntityBoundingBox().minX), n, MathHelper.floor_double(entity.getEntityBoundingBox().minZ));
    }

    @Override
    public PathPoint getPathPointToCoords(Entity entity, double d, double d2, double d3) {
        return this.openPoint(MathHelper.floor_double(d - (double)(entity.width / 2.0f)), MathHelper.floor_double(d2), MathHelper.floor_double(d3 - (double)(entity.width / 2.0f)));
    }

    @Override
    public int findPathOptions(PathPoint[] pathPointArray, Entity entity, PathPoint pathPoint, PathPoint pathPoint2, float f) {
        int n = 0;
        \u2603 = 0;
        if (this.getVerticalOffset(entity, pathPoint.xCoord, pathPoint.yCoord + 1, pathPoint.zCoord) == 1) {
            \u2603 = 1;
        }
        PathPoint \u26032 = this.getSafePoint(entity, pathPoint.xCoord, pathPoint.yCoord, pathPoint.zCoord + 1, \u2603);
        PathPoint \u26033 = this.getSafePoint(entity, pathPoint.xCoord - 1, pathPoint.yCoord, pathPoint.zCoord, \u2603);
        PathPoint \u26034 = this.getSafePoint(entity, pathPoint.xCoord + 1, pathPoint.yCoord, pathPoint.zCoord, \u2603);
        PathPoint \u26035 = this.getSafePoint(entity, pathPoint.xCoord, pathPoint.yCoord, pathPoint.zCoord - 1, \u2603);
        if (\u26032 != null && !\u26032.visited && \u26032.distanceTo(pathPoint2) < f) {
            pathPointArray[n++] = \u26032;
        }
        if (\u26033 != null && !\u26033.visited && \u26033.distanceTo(pathPoint2) < f) {
            pathPointArray[n++] = \u26033;
        }
        if (\u26034 != null && !\u26034.visited && \u26034.distanceTo(pathPoint2) < f) {
            pathPointArray[n++] = \u26034;
        }
        if (\u26035 != null && !\u26035.visited && \u26035.distanceTo(pathPoint2) < f) {
            pathPointArray[n++] = \u26035;
        }
        return n;
    }

    private PathPoint getSafePoint(Entity entity, int n, int n2, int n3, int n4) {
        PathPoint pathPoint = null;
        int \u26032 = this.getVerticalOffset(entity, n, n2, n3);
        if (\u26032 == 2) {
            return this.openPoint(n, n2, n3);
        }
        if (\u26032 == 1) {
            pathPoint = this.openPoint(n, n2, n3);
        }
        if (pathPoint == null && n4 > 0 && \u26032 != -3 && \u26032 != -4 && this.getVerticalOffset(entity, n, n2 + n4, n3) == 1) {
            pathPoint = this.openPoint(n, n2 + n4, n3);
            n2 += n4;
        }
        if (pathPoint != null) {
            int n5;
            int n6 = 0;
            n5 = 0;
            while (n2 > 0) {
                n5 = this.getVerticalOffset(entity, n, n2 - 1, n3);
                if (this.avoidsWater && n5 == -1) {
                    return null;
                }
                if (n5 != 1) break;
                if (n6++ >= entity.getMaxFallHeight()) {
                    return null;
                }
                if (--n2 > 0) {
                    pathPoint = this.openPoint(n, n2, n3);
                    continue;
                }
                return null;
            }
            if (n5 == -2) {
                return null;
            }
        }
        return pathPoint;
    }

    private int getVerticalOffset(Entity entity, int n, int n2, int n3) {
        return WalkNodeProcessor.func_176170_a(this.blockaccess, entity, n, n2, n3, this.entitySizeX, this.entitySizeY, this.entitySizeZ, this.avoidsWater, this.canBreakDoors, this.canEnterDoors);
    }

    public static int func_176170_a(IBlockAccess iBlockAccess, Entity entity, int n, int n2, int n3, int n4, int n5, int n6, boolean bl, boolean bl2, boolean bl32) {
        bl4 = false;
        BlockPos blockPos = new BlockPos(entity);
        BlockPos.MutableBlockPos \u26032 = new BlockPos.MutableBlockPos();
        for (int i = n; i < n + n4; ++i) {
            for (\u2603 = n2; \u2603 < n2 + n5; ++\u2603) {
                for (\u2603 = n3; \u2603 < n3 + n6; ++\u2603) {
                    boolean bl32;
                    boolean bl4;
                    \u26032.set(i, \u2603, \u2603);
                    Block block = iBlockAccess.getBlockState(\u26032).getBlock();
                    if (block.getMaterial() == Material.air) continue;
                    if (block == Blocks.trapdoor || block == Blocks.iron_trapdoor) {
                        bl4 = true;
                    } else if (block == Blocks.flowing_water || block == Blocks.water) {
                        if (bl) {
                            return -1;
                        }
                        bl4 = true;
                    } else if (!bl32 && block instanceof BlockDoor && block.getMaterial() == Material.wood) {
                        return 0;
                    }
                    if (entity.worldObj.getBlockState(\u26032).getBlock() instanceof BlockRailBase) {
                        if (entity.worldObj.getBlockState(blockPos).getBlock() instanceof BlockRailBase || entity.worldObj.getBlockState(blockPos.down()).getBlock() instanceof BlockRailBase) continue;
                        return -3;
                    }
                    if (block.isPassable(iBlockAccess, \u26032) || bl2 && block instanceof BlockDoor && block.getMaterial() == Material.wood) continue;
                    if (block instanceof BlockFence || block instanceof BlockFenceGate || block instanceof BlockWall) {
                        return -3;
                    }
                    if (block == Blocks.trapdoor || block == Blocks.iron_trapdoor) {
                        return -4;
                    }
                    Material \u26033 = block.getMaterial();
                    if (\u26033 == Material.lava) {
                        if (entity.isInLava()) continue;
                        return -2;
                    }
                    return 0;
                }
            }
        }
        return bl4 ? 2 : 1;
    }

    public void setEnterDoors(boolean bl) {
        this.canEnterDoors = bl;
    }

    public void setBreakDoors(boolean bl) {
        this.canBreakDoors = bl;
    }

    public void setAvoidsWater(boolean bl) {
        this.avoidsWater = bl;
    }

    public void setCanSwim(boolean bl) {
        this.canSwim = bl;
    }

    public boolean getEnterDoors() {
        return this.canEnterDoors;
    }

    public boolean getCanSwim() {
        return this.canSwim;
    }

    public boolean getAvoidsWater() {
        return this.avoidsWater;
    }
}

