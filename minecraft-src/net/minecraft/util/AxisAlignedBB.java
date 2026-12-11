/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.util;

import net.minecraft.util.BlockPos;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.Vec3;

public class AxisAlignedBB {
    public final double minX;
    public final double minY;
    public final double minZ;
    public final double maxX;
    public final double maxY;
    public final double maxZ;

    public AxisAlignedBB(double d, double d2, double d3, double d4, double d5, double d6) {
        this.minX = Math.min(d, d4);
        this.minY = Math.min(d2, d5);
        this.minZ = Math.min(d3, d6);
        this.maxX = Math.max(d, d4);
        this.maxY = Math.max(d2, d5);
        this.maxZ = Math.max(d3, d6);
    }

    public AxisAlignedBB(BlockPos blockPos, BlockPos blockPos2) {
        this.minX = blockPos.getX();
        this.minY = blockPos.getY();
        this.minZ = blockPos.getZ();
        this.maxX = blockPos2.getX();
        this.maxY = blockPos2.getY();
        this.maxZ = blockPos2.getZ();
    }

    public AxisAlignedBB addCoord(double d, double d2, double d3) {
        \u2603 = this.minX;
        \u2603 = this.minY;
        \u2603 = this.minZ;
        \u2603 = this.maxX;
        \u2603 = this.maxY;
        \u2603 = this.maxZ;
        if (d < 0.0) {
            \u2603 += d;
        } else if (d > 0.0) {
            \u2603 += d;
        }
        if (d2 < 0.0) {
            \u2603 += d2;
        } else if (d2 > 0.0) {
            \u2603 += d2;
        }
        if (d3 < 0.0) {
            \u2603 += d3;
        } else if (d3 > 0.0) {
            \u2603 += d3;
        }
        return new AxisAlignedBB(\u2603, \u2603, \u2603, \u2603, \u2603, \u2603);
    }

    public AxisAlignedBB expand(double d, double d2, double d3) {
        \u2603 = this.minX - d;
        \u2603 = this.minY - d2;
        \u2603 = this.minZ - d3;
        \u2603 = this.maxX + d;
        \u2603 = this.maxY + d2;
        \u2603 = this.maxZ + d3;
        return new AxisAlignedBB(\u2603, \u2603, \u2603, \u2603, \u2603, \u2603);
    }

    public AxisAlignedBB union(AxisAlignedBB axisAlignedBB) {
        double d = Math.min(this.minX, axisAlignedBB.minX);
        \u2603 = Math.min(this.minY, axisAlignedBB.minY);
        \u2603 = Math.min(this.minZ, axisAlignedBB.minZ);
        \u2603 = Math.max(this.maxX, axisAlignedBB.maxX);
        \u2603 = Math.max(this.maxY, axisAlignedBB.maxY);
        \u2603 = Math.max(this.maxZ, axisAlignedBB.maxZ);
        return new AxisAlignedBB(d, \u2603, \u2603, \u2603, \u2603, \u2603);
    }

    public static AxisAlignedBB fromBounds(double d, double d2, double d3, double d4, double d5, double d6) {
        \u2603 = Math.min(d, d4);
        \u2603 = Math.min(d2, d5);
        \u2603 = Math.min(d3, d6);
        \u2603 = Math.max(d, d4);
        \u2603 = Math.max(d2, d5);
        \u2603 = Math.max(d3, d6);
        return new AxisAlignedBB(\u2603, \u2603, \u2603, \u2603, \u2603, \u2603);
    }

    public AxisAlignedBB offset(double d, double d2, double d3) {
        return new AxisAlignedBB(this.minX + d, this.minY + d2, this.minZ + d3, this.maxX + d, this.maxY + d2, this.maxZ + d3);
    }

    public double calculateXOffset(AxisAlignedBB axisAlignedBB, double d) {
        if (axisAlignedBB.maxY <= this.minY || axisAlignedBB.minY >= this.maxY || axisAlignedBB.maxZ <= this.minZ || axisAlignedBB.minZ >= this.maxZ) {
            return d;
        }
        if (d > 0.0 && axisAlignedBB.maxX <= this.minX) {
            \u2603 = this.minX - axisAlignedBB.maxX;
            if (\u2603 < d) {
                d = \u2603;
            }
        } else if (d < 0.0 && axisAlignedBB.minX >= this.maxX && (\u2603 = this.maxX - axisAlignedBB.minX) > d) {
            d = \u2603;
        }
        return d;
    }

    public double calculateYOffset(AxisAlignedBB axisAlignedBB, double d) {
        if (axisAlignedBB.maxX <= this.minX || axisAlignedBB.minX >= this.maxX || axisAlignedBB.maxZ <= this.minZ || axisAlignedBB.minZ >= this.maxZ) {
            return d;
        }
        if (d > 0.0 && axisAlignedBB.maxY <= this.minY) {
            \u2603 = this.minY - axisAlignedBB.maxY;
            if (\u2603 < d) {
                d = \u2603;
            }
        } else if (d < 0.0 && axisAlignedBB.minY >= this.maxY && (\u2603 = this.maxY - axisAlignedBB.minY) > d) {
            d = \u2603;
        }
        return d;
    }

    public double calculateZOffset(AxisAlignedBB axisAlignedBB, double d) {
        if (axisAlignedBB.maxX <= this.minX || axisAlignedBB.minX >= this.maxX || axisAlignedBB.maxY <= this.minY || axisAlignedBB.minY >= this.maxY) {
            return d;
        }
        if (d > 0.0 && axisAlignedBB.maxZ <= this.minZ) {
            \u2603 = this.minZ - axisAlignedBB.maxZ;
            if (\u2603 < d) {
                d = \u2603;
            }
        } else if (d < 0.0 && axisAlignedBB.minZ >= this.maxZ && (\u2603 = this.maxZ - axisAlignedBB.minZ) > d) {
            d = \u2603;
        }
        return d;
    }

    public boolean intersectsWith(AxisAlignedBB axisAlignedBB) {
        if (axisAlignedBB.maxX <= this.minX || axisAlignedBB.minX >= this.maxX) {
            return false;
        }
        if (axisAlignedBB.maxY <= this.minY || axisAlignedBB.minY >= this.maxY) {
            return false;
        }
        return !(axisAlignedBB.maxZ <= this.minZ) && !(axisAlignedBB.minZ >= this.maxZ);
    }

    public boolean isVecInside(Vec3 vec3) {
        if (vec3.xCoord <= this.minX || vec3.xCoord >= this.maxX) {
            return false;
        }
        if (vec3.yCoord <= this.minY || vec3.yCoord >= this.maxY) {
            return false;
        }
        return !(vec3.zCoord <= this.minZ) && !(vec3.zCoord >= this.maxZ);
    }

    public double getAverageEdgeLength() {
        double d = this.maxX - this.minX;
        \u2603 = this.maxY - this.minY;
        \u2603 = this.maxZ - this.minZ;
        return (d + \u2603 + \u2603) / 3.0;
    }

    public AxisAlignedBB contract(double d, double d2, double d3) {
        \u2603 = this.minX + d;
        \u2603 = this.minY + d2;
        \u2603 = this.minZ + d3;
        \u2603 = this.maxX - d;
        \u2603 = this.maxY - d2;
        \u2603 = this.maxZ - d3;
        return new AxisAlignedBB(\u2603, \u2603, \u2603, \u2603, \u2603, \u2603);
    }

    public MovingObjectPosition calculateIntercept(Vec3 vec3, Vec3 vec32) {
        \u2603 = vec3.getIntermediateWithXValue(vec32, this.minX);
        \u2603 = vec3.getIntermediateWithXValue(vec32, this.maxX);
        \u2603 = vec3.getIntermediateWithYValue(vec32, this.minY);
        \u2603 = vec3.getIntermediateWithYValue(vec32, this.maxY);
        \u2603 = vec3.getIntermediateWithZValue(vec32, this.minZ);
        \u2603 = vec3.getIntermediateWithZValue(vec32, this.maxZ);
        if (!this.isVecInYZ(\u2603)) {
            \u2603 = null;
        }
        if (!this.isVecInYZ(\u2603)) {
            \u2603 = null;
        }
        if (!this.isVecInXZ(\u2603)) {
            \u2603 = null;
        }
        if (!this.isVecInXZ(\u2603)) {
            \u2603 = null;
        }
        if (!this.isVecInXY(\u2603)) {
            \u2603 = null;
        }
        if (!this.isVecInXY(\u2603)) {
            \u2603 = null;
        }
        \u2603 = null;
        if (\u2603 != null) {
            \u2603 = \u2603;
        }
        if (\u2603 != null && (\u2603 == null || vec3.squareDistanceTo(\u2603) < vec3.squareDistanceTo(\u2603))) {
            \u2603 = \u2603;
        }
        if (\u2603 != null && (\u2603 == null || vec3.squareDistanceTo(\u2603) < vec3.squareDistanceTo(\u2603))) {
            \u2603 = \u2603;
        }
        if (\u2603 != null && (\u2603 == null || vec3.squareDistanceTo(\u2603) < vec3.squareDistanceTo(\u2603))) {
            \u2603 = \u2603;
        }
        if (\u2603 != null && (\u2603 == null || vec3.squareDistanceTo(\u2603) < vec3.squareDistanceTo(\u2603))) {
            \u2603 = \u2603;
        }
        if (\u2603 != null && (\u2603 == null || vec3.squareDistanceTo(\u2603) < vec3.squareDistanceTo(\u2603))) {
            \u2603 = \u2603;
        }
        if (\u2603 == null) {
            return null;
        }
        EnumFacing enumFacing = null;
        enumFacing = \u2603 == \u2603 ? EnumFacing.WEST : (\u2603 == \u2603 ? EnumFacing.EAST : (\u2603 == \u2603 ? EnumFacing.DOWN : (\u2603 == \u2603 ? EnumFacing.UP : (\u2603 == \u2603 ? EnumFacing.NORTH : EnumFacing.SOUTH))));
        return new MovingObjectPosition(\u2603, enumFacing);
    }

    private boolean isVecInYZ(Vec3 vec3) {
        if (vec3 == null) {
            return false;
        }
        return vec3.yCoord >= this.minY && vec3.yCoord <= this.maxY && vec3.zCoord >= this.minZ && vec3.zCoord <= this.maxZ;
    }

    private boolean isVecInXZ(Vec3 vec3) {
        if (vec3 == null) {
            return false;
        }
        return vec3.xCoord >= this.minX && vec3.xCoord <= this.maxX && vec3.zCoord >= this.minZ && vec3.zCoord <= this.maxZ;
    }

    private boolean isVecInXY(Vec3 vec3) {
        if (vec3 == null) {
            return false;
        }
        return vec3.xCoord >= this.minX && vec3.xCoord <= this.maxX && vec3.yCoord >= this.minY && vec3.yCoord <= this.maxY;
    }

    public String toString() {
        return "box[" + this.minX + ", " + this.minY + ", " + this.minZ + " -> " + this.maxX + ", " + this.maxY + ", " + this.maxZ + "]";
    }

    public boolean hasNaN() {
        return Double.isNaN(this.minX) || Double.isNaN(this.minY) || Double.isNaN(this.minZ) || Double.isNaN(this.maxX) || Double.isNaN(this.maxY) || Double.isNaN(this.maxZ);
    }
}

