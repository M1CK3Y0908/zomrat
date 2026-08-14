package arcadium.clientother.zombies.detector;

import net.minecraft.entity.Entity;

public class AngleUtil {
    /**
     * 计算目标相对于玩家视角的水平偏角 (-180 ~ 180 度)
     * 负数表示在玩家左侧，正数表示在玩家右侧，接近 0 表示在正前方
     */
    public static double getHorizontalAngle(Entity viewer, double targetX, double targetZ) {
        if (viewer == null) return 0.0;
        double dx = targetX - viewer.posX;
        double dz = targetZ - viewer.posZ;
        double targetYaw = Math.toDegrees(Math.atan2(dz, dx)) - 90.0;
        double yawDiff = targetYaw - viewer.rotationYaw;
        while (yawDiff < -180.0) yawDiff += 360.0;
        while (yawDiff > 180.0) yawDiff -= 360.0;
        return yawDiff;
    }

    /**
     * 计算目标相对于玩家视角的俯仰角差
     */
    public static double getVerticalAngle(Entity viewer, double targetX, double targetY, double targetZ) {
        if (viewer == null) return 0.0;
        double dx = targetX - viewer.posX;
        double dy = targetY - (viewer.posY + viewer.getEyeHeight());
        double dz = targetZ - viewer.posZ;
        double distXZ = Math.sqrt(dx * dx + dz * dz);
        double targetPitch = -Math.toDegrees(Math.atan2(dy, distXZ));
        return targetPitch - viewer.rotationPitch;
    }
}
