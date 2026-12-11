/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.entity.ai;

import java.util.Random;
import net.minecraft.entity.EntityCreature;
import net.minecraft.util.BlockPos;
import net.minecraft.util.MathHelper;
import net.minecraft.util.Vec3;

public class RandomPositionGenerator {
    private static Vec3 staticVector = new Vec3(0.0, 0.0, 0.0);

    public static Vec3 findRandomTarget(EntityCreature entityCreature, int n, int n2) {
        return RandomPositionGenerator.findRandomTargetBlock(entityCreature, n, n2, null);
    }

    public static Vec3 findRandomTargetBlockTowards(EntityCreature entityCreature, int n, int n2, Vec3 vec3) {
        staticVector = vec3.subtract(entityCreature.posX, entityCreature.posY, entityCreature.posZ);
        return RandomPositionGenerator.findRandomTargetBlock(entityCreature, n, n2, staticVector);
    }

    public static Vec3 findRandomTargetBlockAwayFrom(EntityCreature entityCreature, int n, int n2, Vec3 vec3) {
        staticVector = new Vec3(entityCreature.posX, entityCreature.posY, entityCreature.posZ).subtract(vec3);
        return RandomPositionGenerator.findRandomTargetBlock(entityCreature, n, n2, staticVector);
    }

    private static Vec3 findRandomTargetBlock(EntityCreature entityCreature, int n, int n2, Vec3 vec3) {
        Random random = entityCreature.getRNG();
        boolean \u26032 = false;
        int \u26033 = 0;
        int \u26034 = 0;
        int \u26035 = 0;
        float \u26036 = -99999.0f;
        boolean \u26037 = entityCreature.hasHome() ? (\u2603 = entityCreature.getHomePosition().distanceSq(MathHelper.floor_double(entityCreature.posX), MathHelper.floor_double(entityCreature.posY), MathHelper.floor_double(entityCreature.posZ)) + 4.0) < (\u2603 = (double)(entityCreature.getMaximumHomeDistance() + (float)n)) * \u2603 : false;
        for (int i = 0; i < 10; ++i) {
            int \u26039;
            int \u26038;
            \u26038 = random.nextInt(2 * n + 1) - n;
            \u2603 = random.nextInt(2 * n2 + 1) - n2;
            \u26039 = random.nextInt(2 * n + 1) - n;
            if (vec3 != null && (double)\u26038 * vec3.xCoord + (double)\u26039 * vec3.zCoord < 0.0) continue;
            if (entityCreature.hasHome() && n > 1) {
                BlockPos blockPos = entityCreature.getHomePosition();
                \u26038 = entityCreature.posX > (double)blockPos.getX() ? (\u26038 -= random.nextInt(n / 2)) : (\u26038 += random.nextInt(n / 2));
                \u26039 = entityCreature.posZ > (double)blockPos.getZ() ? (\u26039 -= random.nextInt(n / 2)) : (\u26039 += random.nextInt(n / 2));
            }
            blockPos = new BlockPos(\u26038 += MathHelper.floor_double(entityCreature.posX), \u2603 += MathHelper.floor_double(entityCreature.posY), \u26039 += MathHelper.floor_double(entityCreature.posZ));
            if (\u26037 && !entityCreature.isWithinHomeDistanceFromPosition(blockPos) || !((\u2603 = entityCreature.getBlockPathWeight(blockPos)) > \u26036)) continue;
            \u26036 = \u2603;
            \u26033 = \u26038;
            \u26034 = \u2603;
            \u26035 = \u26039;
            \u26032 = true;
        }
        if (\u26032) {
            return new Vec3(\u26033, \u26034, \u26035);
        }
        return null;
    }
}

