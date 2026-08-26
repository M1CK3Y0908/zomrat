package arcadium.clientother.module.modules;

import arcadium.clientmisc.event.EventTarget;
import arcadium.clientmisc.event.impl.UpdateEvent;
import arcadium.clientmisc.event.types.EventType;
import arcadium.clientother.module.Module;
import arcadium.clientother.property.properties.FloatProperty;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GlStateManager;

public class MotionCamera extends Module {
    private static final Minecraft mc = Minecraft.getMinecraft();

    public final FloatProperty inertiaSpeed = new FloatProperty("InertiaSpeed", 0.5F, 0.1F, 1.0F);
    public final FloatProperty tiltFactor = new FloatProperty("TiltFactor", 0.5F, 0.1F, 2.0F);

    private float currentRoll = 0.0F;
    private float prevRoll = 0.0F;
    private float targetRoll = 0.0F;

    private float currentPitchSway = 0.0F;
    private float prevPitchSway = 0.0F;

    public MotionCamera() {
        super("MotionCamera", false);
    }

    @Override
    public void onEnabled() {
        currentRoll = prevRoll = targetRoll = 0.0F;
        currentPitchSway = prevPitchSway = 0.0F;
    }

    @Override
    public void onDisabled() {
        currentRoll = prevRoll = targetRoll = 0.0F;
        currentPitchSway = prevPitchSway = 0.0F;
    }

    @EventTarget
    public void onUpdate(UpdateEvent event) {
        if (!isEnabled() || mc.thePlayer == null) return;
        if (event.getType() != EventType.PRE) return;

        prevRoll = currentRoll;
        prevPitchSway = currentPitchSway;

        // 1. Strafe and Mouse turning tilt
        float strafe = mc.thePlayer.moveStrafing;
        float forward = mc.thePlayer.moveForward;
        float deltaYaw = mc.thePlayer.rotationYaw - mc.thePlayer.prevRotationYaw;

        float roll = 0.0F;
        if (strafe > 0.0F) {
            roll += 2.0F * tiltFactor.getValue();
        } else if (strafe < 0.0F) {
            roll -= 2.0F * tiltFactor.getValue();
        }

        roll -= deltaYaw * 0.25F * tiltFactor.getValue();
        targetRoll = Math.max(-10.0F, Math.min(10.0F, roll));

        float speed = inertiaSpeed.getValue() * 0.4F;
        currentRoll += (targetRoll - currentRoll) * speed;

        // 2. Vertical jump / fall inertia sway
        float targetPitch = (float) (-mc.thePlayer.motionY * 3.0F * tiltFactor.getValue());
        targetPitch = Math.max(-5.0F, Math.min(5.0F, targetPitch));
        currentPitchSway += (targetPitch - currentPitchSway) * speed;
    }

    public void applyCameraTransforms(float partialTicks) {
        if (!isEnabled() || mc.thePlayer == null) return;

        float interpRoll = prevRoll + (currentRoll - prevRoll) * partialTicks;
        float interpPitch = prevPitchSway + (currentPitchSway - prevPitchSway) * partialTicks;

        if (Math.abs(interpRoll) > 0.01F) {
            GlStateManager.rotate(interpRoll, 0.0F, 0.0F, 1.0F);
        }
        if (Math.abs(interpPitch) > 0.01F) {
            GlStateManager.rotate(interpPitch, 1.0F, 0.0F, 0.0F);
        }
    }
}
