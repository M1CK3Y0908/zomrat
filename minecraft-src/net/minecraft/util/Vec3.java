/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.util;

import net.minecraft.util.MathHelper;
import net.minecraft.util.Vec3i;

public class Vec3 {
    public final double xCoord;
    public final double yCoord;
    public final double zCoord;

    public Vec3(double d, double d2, double d3) {
        if (d == -0.0) {
            d = 0.0;
        }
        if (d2 == -0.0) {
            d2 = 0.0;
        }
        if (d3 == -0.0) {
            d3 = 0.0;
        }
        this.xCoord = d;
        this.yCoord = d2;
        this.zCoord = d3;
    }

    public Vec3(Vec3i vec3i) {
        this(vec3i.getX(), vec3i.getY(), vec3i.getZ());
    }

    public Vec3 subtractReverse(Vec3 vec3) {
        return new Vec3(vec3.xCoord - this.xCoord, vec3.yCoord - this.yCoord, vec3.zCoord - this.zCoord);
    }

    public Vec3 normalize() {
        double d = MathHelper.sqrt_double(this.xCoord * this.xCoord + this.yCoord * this.yCoord + this.zCoord * this.zCoord);
        if (d < 1.0E-4) {
            return new Vec3(0.0, 0.0, 0.0);
        }
        return new Vec3(this.xCoord / d, this.yCoord / d, this.zCoord / d);
    }

    public double dotProduct(Vec3 vec3) {
        return this.xCoord * vec3.xCoord + this.yCoord * vec3.yCoord + this.zCoord * vec3.zCoord;
    }

    public Vec3 crossProduct(Vec3 vec3) {
        return new Vec3(this.yCoord * vec3.zCoord - this.zCoord * vec3.yCoord, this.zCoord * vec3.xCoord - this.xCoord * vec3.zCoord, this.xCoord * vec3.yCoord - this.yCoord * vec3.xCoord);
    }

    public Vec3 subtract(Vec3 vec3) {
        return this.subtract(vec3.xCoord, vec3.yCoord, vec3.zCoord);
    }

    public Vec3 subtract(double d, double d2, double d3) {
        return this.addVector(-d, -d2, -d3);
    }

    public Vec3 add(Vec3 vec3) {
        return this.addVector(vec3.xCoord, vec3.yCoord, vec3.zCoord);
    }

    public Vec3 addVector(double d, double d2, double d3) {
        return new Vec3(this.xCoord + d, this.yCoord + d2, this.zCoord + d3);
    }

    public double distanceTo(Vec3 vec3) {
        double d = vec3.xCoord - this.xCoord;
        \u2603 = vec3.yCoord - this.yCoord;
        \u2603 = vec3.zCoord - this.zCoord;
        return MathHelper.sqrt_double(d * d + \u2603 * \u2603 + \u2603 * \u2603);
    }

    public double squareDistanceTo(Vec3 vec3) {
        double d = vec3.xCoord - this.xCoord;
        \u2603 = vec3.yCoord - this.yCoord;
        \u2603 = vec3.zCoord - this.zCoord;
        return d * d + \u2603 * \u2603 + \u2603 * \u2603;
    }

    public double lengthVector() {
        return MathHelper.sqrt_double(this.xCoord * this.xCoord + this.yCoord * this.yCoord + this.zCoord * this.zCoord);
    }

    public Vec3 getIntermediateWithXValue(Vec3 vec3, double d) {
        \u2603 = vec3.xCoord - this.xCoord;
        \u2603 = vec3.yCoord - this.yCoord;
        \u2603 = vec3.zCoord - this.zCoord;
        if (\u2603 * \u2603 < (double)1.0E-7f) {
            return null;
        }
        \u2603 = (d - this.xCoord) / \u2603;
        if (\u2603 < 0.0 || \u2603 > 1.0) {
            return null;
        }
        return new Vec3(this.xCoord + \u2603 * \u2603, this.yCoord + \u2603 * \u2603, this.zCoord + \u2603 * \u2603);
    }

    public Vec3 getIntermediateWithYValue(Vec3 vec3, double d) {
        \u2603 = vec3.xCoord - this.xCoord;
        \u2603 = vec3.yCoord - this.yCoord;
        \u2603 = vec3.zCoord - this.zCoord;
        if (\u2603 * \u2603 < (double)1.0E-7f) {
            return null;
        }
        \u2603 = (d - this.yCoord) / \u2603;
        if (\u2603 < 0.0 || \u2603 > 1.0) {
            return null;
        }
        return new Vec3(this.xCoord + \u2603 * \u2603, this.yCoord + \u2603 * \u2603, this.zCoord + \u2603 * \u2603);
    }

    public Vec3 getIntermediateWithZValue(Vec3 vec3, double d) {
        \u2603 = vec3.xCoord - this.xCoord;
        \u2603 = vec3.yCoord - this.yCoord;
        \u2603 = vec3.zCoord - this.zCoord;
        if (\u2603 * \u2603 < (double)1.0E-7f) {
            return null;
        }
        \u2603 = (d - this.zCoord) / \u2603;
        if (\u2603 < 0.0 || \u2603 > 1.0) {
            return null;
        }
        return new Vec3(this.xCoord + \u2603 * \u2603, this.yCoord + \u2603 * \u2603, this.zCoord + \u2603 * \u2603);
    }

    public String toString() {
        return "(" + this.xCoord + ", " + this.yCoord + ", " + this.zCoord + ")";
    }

    public Vec3 rotatePitch(float f) {
        \u2603 = MathHelper.cos(f);
        \u2603 = MathHelper.sin(f);
        double d = this.xCoord;
        \u2603 = this.yCoord * (double)\u2603 + this.zCoord * (double)\u2603;
        \u2603 = this.zCoord * (double)\u2603 - this.yCoord * (double)\u2603;
        return new Vec3(d, \u2603, \u2603);
    }

    public Vec3 rotateYaw(float f) {
        \u2603 = MathHelper.cos(f);
        \u2603 = MathHelper.sin(f);
        double d = this.xCoord * (double)\u2603 + this.zCoord * (double)\u2603;
        \u2603 = this.yCoord;
        \u2603 = this.zCoord * (double)\u2603 - this.xCoord * (double)\u2603;
        return new Vec3(d, \u2603, \u2603);
    }
}

