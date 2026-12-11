/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.pathfinding;

import net.minecraft.pathfinding.PathPoint;

public class Path {
    private PathPoint[] pathPoints = new PathPoint[1024];
    private int count;

    public PathPoint addPoint(PathPoint pathPoint2) {
        PathPoint pathPoint2;
        if (pathPoint2.index >= 0) {
            throw new IllegalStateException("OW KNOWS!");
        }
        if (this.count == this.pathPoints.length) {
            PathPoint[] pathPointArray = new PathPoint[this.count << 1];
            System.arraycopy(this.pathPoints, 0, pathPointArray, 0, this.count);
            this.pathPoints = pathPointArray;
        }
        this.pathPoints[this.count] = pathPoint2;
        pathPoint2.index = this.count;
        this.sortBack(this.count++);
        return pathPoint2;
    }

    public void clearPath() {
        this.count = 0;
    }

    public PathPoint dequeue() {
        PathPoint pathPoint = this.pathPoints[0];
        this.pathPoints[0] = this.pathPoints[--this.count];
        this.pathPoints[this.count] = null;
        if (this.count > 0) {
            this.sortForward(0);
        }
        pathPoint.index = -1;
        return pathPoint;
    }

    public void changeDistance(PathPoint pathPoint, float f) {
        \u2603 = pathPoint.distanceToTarget;
        pathPoint.distanceToTarget = f;
        if (f < \u2603) {
            this.sortBack(pathPoint.index);
        } else {
            this.sortForward(pathPoint.index);
        }
    }

    private void sortBack(int n) {
        PathPoint pathPoint = this.pathPoints[n];
        float \u26032 = pathPoint.distanceToTarget;
        while (n > 0) {
            int n2 = n - 1 >> 1;
            PathPoint \u26033 = this.pathPoints[n2];
            if (!(\u26032 < \u26033.distanceToTarget)) break;
            this.pathPoints[n] = \u26033;
            \u26033.index = n;
            n = n2;
        }
        this.pathPoints[n] = pathPoint;
        pathPoint.index = n;
    }

    private void sortForward(int \u260362) {
        int \u260362;
        PathPoint pathPoint = this.pathPoints[\u260362];
        float \u26032 = pathPoint.distanceToTarget;
        while (true) {
            float \u26035;
            PathPoint pathPoint2;
            int n = 1 + (\u260362 << 1);
            \u2603 = n + 1;
            if (n >= this.count) break;
            PathPoint \u26033 = this.pathPoints[n];
            float \u26034 = \u26033.distanceToTarget;
            if (\u2603 >= this.count) {
                pathPoint2 = null;
                \u26035 = Float.POSITIVE_INFINITY;
            } else {
                pathPoint2 = this.pathPoints[\u2603];
                \u26035 = pathPoint2.distanceToTarget;
            }
            if (\u26034 < \u26035) {
                if (!(\u26034 < \u26032)) break;
                this.pathPoints[\u260362] = \u26033;
                \u26033.index = \u260362;
                \u260362 = n;
                continue;
            }
            if (!(\u26035 < \u26032)) break;
            this.pathPoints[\u260362] = pathPoint2;
            pathPoint2.index = \u260362;
            \u260362 = \u2603;
        }
        this.pathPoints[\u260362] = pathPoint;
        pathPoint.index = \u260362;
    }

    public boolean isPathEmpty() {
        return this.count == 0;
    }
}

