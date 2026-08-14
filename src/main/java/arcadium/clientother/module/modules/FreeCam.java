package arcadium.clientother.module.modules;

import arcadium.clientmisc.event.EventTarget;
import arcadium.clientmisc.event.impl.LoadWorldEvent;
import arcadium.clientmisc.event.impl.MoveInputEvent;
import arcadium.clientmisc.event.impl.UpdateEvent;
import arcadium.clientmisc.event.types.EventType;
import arcadium.clientother.module.Module;
import arcadium.clientother.property.properties.FloatProperty;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.EntityOtherPlayerMP;

public class FreeCam extends Module {
    private static final Minecraft mc = Minecraft.getMinecraft();

    public final FloatProperty speed = new FloatProperty("speed", 1.0f, 0.1f, 5.0f);
    public static EntityOtherPlayerMP cameraEntity = null;

    public FreeCam() {
        super("FreeCam", false);
    }

    @Override
    public void onEnabled() {
        if (mc.thePlayer == null || mc.theWorld == null) return;

        cameraEntity = new EntityOtherPlayerMP(mc.theWorld, mc.thePlayer.getGameProfile());
        cameraEntity.clonePlayer(mc.thePlayer, true);
        cameraEntity.copyLocationAndAnglesFrom(mc.thePlayer);
        cameraEntity.rotationYawHead = mc.thePlayer.rotationYawHead;
        cameraEntity.renderYawOffset = mc.thePlayer.renderYawOffset;
        cameraEntity.noClip = true;
        cameraEntity.inventory = mc.thePlayer.inventory;

        mc.theWorld.addEntityToWorld(-6969, cameraEntity);
        mc.setRenderViewEntity(cameraEntity);
    }

    @Override
    public void onDisabled() {
        if (mc.thePlayer != null) {
            mc.setRenderViewEntity(mc.thePlayer);
        }
        if (cameraEntity != null && mc.theWorld != null) {
            mc.theWorld.removeEntityFromWorld(-6969);
            cameraEntity = null;
        }
    }

    @EventTarget
    public void onLoadWorld(LoadWorldEvent event) {
        if (this.isEnabled()) {
            this.setEnabled(false);
        }
    }

    @EventTarget
    public void onMoveInput(MoveInputEvent event) {
        if (!this.isEnabled() || mc.thePlayer == null || cameraEntity == null) return;

        // Freeze actual player movement
        if (mc.thePlayer.movementInput != null) {
            mc.thePlayer.movementInput.moveForward = 0.0f;
            mc.thePlayer.movementInput.moveStrafe = 0.0f;
            mc.thePlayer.movementInput.jump = false;
            mc.thePlayer.movementInput.sneak = false;
        }
        mc.thePlayer.motionX = 0.0;
        mc.thePlayer.motionY = 0.0;
        mc.thePlayer.motionZ = 0.0;
    }

    @EventTarget
    public void onUpdate(UpdateEvent event) {
        if (!this.isEnabled() || mc.thePlayer == null || cameraEntity == null) return;
        if (event.getType() != EventType.PRE) return;

        float moveSpeed = speed.getValue();

        // Update previous positions for rendering interpolation
        cameraEntity.prevPosX = cameraEntity.posX;
        cameraEntity.prevPosY = cameraEntity.posY;
        cameraEntity.prevPosZ = cameraEntity.posZ;
        cameraEntity.prevRotationYaw = cameraEntity.rotationYaw;
        cameraEntity.prevRotationPitch = cameraEntity.rotationPitch;
        cameraEntity.noClip = true;

        if (mc.gameSettings.keyBindJump.isKeyDown()) {
            cameraEntity.posY += moveSpeed;
        }
        if (mc.gameSettings.keyBindSneak.isKeyDown()) {
            cameraEntity.posY -= moveSpeed;
        }

        float forward = 0.0f;
        float strafe = 0.0f;
        if (mc.gameSettings.keyBindForward.isKeyDown()) forward += 1.0f;
        if (mc.gameSettings.keyBindBack.isKeyDown()) forward -= 1.0f;
        if (mc.gameSettings.keyBindLeft.isKeyDown()) strafe += 1.0f;
        if (mc.gameSettings.keyBindRight.isKeyDown()) strafe -= 1.0f;

        if (forward != 0.0f || strafe != 0.0f) {
            float yaw = cameraEntity.rotationYaw;
            if (forward < 0.0f) yaw += 180.0f;
            if (strafe != 0.0f) {
                float multiplier = forward == 0.0f ? 1.0f : (forward > 0.0f ? 0.5f : -0.5f);
                yaw -= 90.0f * multiplier * Math.signum(strafe);
            }
            double rad = Math.toRadians(yaw);
            cameraEntity.posX -= Math.sin(rad) * moveSpeed;
            cameraEntity.posZ += Math.cos(rad) * moveSpeed;
        }
    }

    @EventTarget
    public void onRender3D(arcadium.clientmisc.event.impl.Render3DEvent event) {
        if (!this.isEnabled() || mc.thePlayer == null || cameraEntity == null) return;

        net.minecraft.util.Vec3 position;
        if (mc.gameSettings.thirdPersonView == 0) {
            position = new net.minecraft.util.Vec3(0.0, 0.0, 1.0)
                    .rotatePitch(
                            (float) (
                                    -Math.toRadians(
                                            arcadium.clientother.util.render.RenderUtil.lerpFloat(
                                                    cameraEntity.rotationPitch,
                                                    cameraEntity.prevRotationPitch,
                                                    ((arcadium.clientmain.mixin.IAccessorMinecraft) mc).getTimer().renderPartialTicks
                                            )
                                    )
                            )
                    )
                    .rotateYaw(
                            (float) (
                                    -Math.toRadians(
                                            arcadium.clientother.util.render.RenderUtil.lerpFloat(
                                                    cameraEntity.rotationYaw,
                                                    cameraEntity.prevRotationYaw,
                                                    ((arcadium.clientmain.mixin.IAccessorMinecraft) mc).getTimer().renderPartialTicks
                                            )
                                    )
                            )
                    );
        } else {
            position = new net.minecraft.util.Vec3(0.0, 0.0, 0.0);
        }
        position = new net.minecraft.util.Vec3(position.xCoord, position.yCoord + (double) cameraEntity.getEyeHeight(), position.zCoord);

        double endX = arcadium.clientother.util.render.RenderUtil.lerpDouble(mc.thePlayer.posX, mc.thePlayer.lastTickPosX, event.getPartialTicks());
        double endY = arcadium.clientother.util.render.RenderUtil.lerpDouble(mc.thePlayer.posY, mc.thePlayer.lastTickPosY, event.getPartialTicks()) + (mc.thePlayer.getEyeHeight() / 2.0);
        double endZ = arcadium.clientother.util.render.RenderUtil.lerpDouble(mc.thePlayer.posZ, mc.thePlayer.lastTickPosZ, event.getPartialTicks());

        int themeColor = ClientTheme.getInstance().getColor(System.currentTimeMillis(), 0);
        float red = ((themeColor >> 16) & 0xFF) / 255.0F;
        float green = ((themeColor >> 8) & 0xFF) / 255.0F;
        float blue = (themeColor & 0xFF) / 255.0F;
        float alpha = 0.85F;

        arcadium.clientother.util.render.RenderUtil.enableRenderState();
        arcadium.clientother.util.render.RenderUtil.drawLine3D(
                position,
                endX,
                endY,
                endZ,
                red,
                green,
                blue,
                alpha,
                2.0F
        );
        arcadium.clientother.util.render.RenderUtil.disableRenderState();
    }
}
