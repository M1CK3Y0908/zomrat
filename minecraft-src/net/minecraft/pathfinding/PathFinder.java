/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.pathfinding;

import net.minecraft.entity.Entity;
import net.minecraft.pathfinding.Path;
import net.minecraft.pathfinding.PathEntity;
import net.minecraft.pathfinding.PathPoint;
import net.minecraft.util.BlockPos;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.pathfinder.NodeProcessor;

public class PathFinder {
    private Path path = new Path();
    private PathPoint[] pathOptions = new PathPoint[32];
    private NodeProcessor nodeProcessor;

    public PathFinder(NodeProcessor nodeProcessor) {
        this.nodeProcessor = nodeProcessor;
    }

    public PathEntity createEntityPathTo(IBlockAccess iBlockAccess, Entity entity, Entity entity2, float f) {
        return this.createEntityPathTo(iBlockAccess, entity, entity2.posX, entity2.getEntityBoundingBox().minY, entity2.posZ, f);
    }

    public PathEntity createEntityPathTo(IBlockAccess iBlockAccess, Entity entity, BlockPos blockPos, float f) {
        return this.createEntityPathTo(iBlockAccess, entity, (float)blockPos.getX() + 0.5f, (float)blockPos.getY() + 0.5f, (float)blockPos.getZ() + 0.5f, f);
    }

    private PathEntity createEntityPathTo(IBlockAccess iBlockAccess, Entity entity, double d, double d2, double d3, float f) {
        this.path.clearPath();
        this.nodeProcessor.initProcessor(iBlockAccess, entity);
        PathPoint pathPoint = this.nodeProcessor.getPathPointTo(entity);
        \u2603 = this.nodeProcessor.getPathPointToCoords(entity, d, d2, d3);
        PathEntity \u26032 = this.addToPath(entity, pathPoint, \u2603, f);
        this.nodeProcessor.postProcess();
        return \u26032;
    }

    private PathEntity addToPath(Entity entity, PathPoint pathPoint, PathPoint pathPoint2, float f) {
        pathPoint.totalPathDistance = 0.0f;
        pathPoint.distanceToTarget = pathPoint.distanceToNext = pathPoint.distanceToSquared(pathPoint2);
        this.path.clearPath();
        this.path.addPoint(pathPoint);
        PathPoint pathPoint3 = pathPoint;
        while (!this.path.isPathEmpty()) {
            \u2603 = this.path.dequeue();
            if (\u2603.equals(pathPoint2)) {
                return this.createEntityPath(pathPoint, pathPoint2);
            }
            if (\u2603.distanceToSquared(pathPoint2) < pathPoint3.distanceToSquared(pathPoint2)) {
                pathPoint3 = \u2603;
            }
            \u2603.visited = true;
            int n = this.nodeProcessor.findPathOptions(this.pathOptions, entity, \u2603, pathPoint2, f);
            for (\u2603 = 0; \u2603 < n; ++\u2603) {
                PathPoint pathPoint4 = this.pathOptions[\u2603];
                float \u26032 = \u2603.totalPathDistance + \u2603.distanceToSquared(pathPoint4);
                if (!(\u26032 < f * 2.0f) || pathPoint4.isAssigned() && !(\u26032 < pathPoint4.totalPathDistance)) continue;
                pathPoint4.previous = \u2603;
                pathPoint4.totalPathDistance = \u26032;
                pathPoint4.distanceToNext = pathPoint4.distanceToSquared(pathPoint2);
                if (pathPoint4.isAssigned()) {
                    this.path.changeDistance(pathPoint4, pathPoint4.totalPathDistance + pathPoint4.distanceToNext);
                    continue;
                }
                pathPoint4.distanceToTarget = pathPoint4.totalPathDistance + pathPoint4.distanceToNext;
                this.path.addPoint(pathPoint4);
            }
        }
        if (pathPoint3 == pathPoint) {
            return null;
        }
        return this.createEntityPath(pathPoint, pathPoint3);
    }

    private PathEntity createEntityPath(PathPoint pathPoint, PathPoint pathPoint2) {
        int n = 1;
        PathPoint \u26032 = pathPoint2;
        while (\u26032.previous != null) {
            ++n;
            \u26032 = \u26032.previous;
        }
        PathPoint[] \u26033 = new PathPoint[n];
        \u26032 = pathPoint2;
        \u26033[--n] = \u26032;
        while (\u26032.previous != null) {
            \u26032 = \u26032.previous;
            \u26033[--n] = \u26032;
        }
        return new PathEntity(\u26033);
    }
}

