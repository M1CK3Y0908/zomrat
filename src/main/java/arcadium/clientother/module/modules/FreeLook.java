package arcadium.clientother.module.modules;

import arcadium.clientother.module.Module;
import arcadium.clientother.property.properties.BooleanProperty;
import net.minecraft.client.Minecraft;
import net.minecraft.util.MathHelper;

public class FreeLook extends Module {
    private static final Minecraft mc = Minecraft.getMinecraft();

    public static boolean active = false;
    public static float cameraYaw;
    public static float cameraPitch;
    public static float prevCameraYaw;
    public static float prevCameraPitch;
    private static int previousPerspective = 0;

    public final BooleanProperty autoF5 = new BooleanProperty("AutoF5", true);
    public final BooleanProperty invert = new BooleanProperty("Invert", false);

    public FreeLook() {
        super("FreeLook", false);
    }

    @Override
    public void onEnabled() {
        active = true;
        if (mc.thePlayer != null) {
            cameraYaw = mc.thePlayer.rotationYaw;
            cameraPitch = mc.thePlayer.rotationPitch;
            prevCameraYaw = cameraYaw;
            prevCameraPitch = cameraPitch;
        }
        if (mc.gameSettings != null) {
            previousPerspective = mc.gameSettings.thirdPersonView;
            if (autoF5.getValue() && mc.gameSettings.thirdPersonView == 0) {
                mc.gameSettings.thirdPersonView = 1;
            }
        }
    }

    @Override
    public void onDisabled() {
        active = false;
        if (mc.gameSettings != null && autoF5.getValue()) {
            mc.gameSettings.thirdPersonView = previousPerspective;
        }
    }

    public static void handleMouseDelta(float dx, float dy, boolean isInvert) {
        prevCameraYaw = cameraYaw;
        prevCameraPitch = cameraPitch;
        // 修正灵敏度：dx与dy已经是原版灵敏度计算后的delta，直接累加实现1:1精准平滑操作
        cameraYaw += dx;
        float pitchDelta = dy * (isInvert ? -1.0F : 1.0F);
        cameraPitch = MathHelper.clamp_float(cameraPitch - pitchDelta, -90.0F, 90.0F);
    }
}
