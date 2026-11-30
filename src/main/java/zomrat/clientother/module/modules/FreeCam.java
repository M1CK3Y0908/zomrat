package zomrat.clientother.module.modules;

import zomrat.Zomrat;
import zomrat.clientmisc.event.EventTarget;
import zomrat.clientmisc.event.impl.LeftClickMouseEvent;
import zomrat.clientmisc.event.impl.LoadWorldEvent;
import zomrat.clientmisc.event.impl.MoveInputEvent;
import zomrat.clientmisc.event.impl.Render3DEvent;
import zomrat.clientmisc.event.impl.RightClickMouseEvent;
import zomrat.clientmisc.event.impl.UpdateEvent;
import zomrat.clientmisc.event.types.EventType;
import zomrat.clientother.module.Module;
import zomrat.clientother.property.properties.BooleanProperty;
import zomrat.clientother.property.properties.FloatProperty;
import zomrat.clientvisual.render.RenderUtil;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.EntityOtherPlayerMP;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.Vec3;
import org.lwjgl.opengl.GL11;

public class FreeCam extends Module {
    private static final Minecraft mc = Minecraft.getMinecraft();

    public final FloatProperty speed = new FloatProperty("Speed", 1.5f, 0.1f, 10.0f);
    public final FloatProperty fastMultiplier = new FloatProperty("Fast Multiplier", 2.5f, 1.0f, 5.0f);
    public final BooleanProperty smoothInertia = new BooleanProperty("Smooth Inertia", true);
    public final BooleanProperty flight3D = new BooleanProperty("3D Flight", true);
    public final BooleanProperty showTracer = new BooleanProperty("Show Tracer", true);
    public final BooleanProperty showBodyOutline = new BooleanProperty("Body Outline", true);

    public static EntityOtherPlayerMP cameraEntity = null;

    private double motionX = 0.0;
    private double motionY = 0.0;
    private double motionZ = 0.0;
    private static long lastFrameNano = System.nanoTime();

    public FreeCam() {
        super("FreeCam", false);
    }

    @Override
    public void onEnabled() {
        if (mc.thePlayer == null || mc.theWorld == null) {
            this.setEnabled(false);
            return;
        }

        motionX = 0.0;
        motionY = 0.0;
        motionZ = 0.0;
        lastFrameNano = System.nanoTime();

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
        motionX = 0.0;
        motionY = 0.0;
        motionZ = 0.0;
    }

    @EventTarget
    public void onLoadWorld(LoadWorldEvent event) {
        if (this.isEnabled()) {
            this.setEnabled(false);
        }
    }

    @EventTarget
    public void onLeftClick(LeftClickMouseEvent event) {
        if (!this.isEnabled()) return;
        // 安全拦截：禁止在自由视角下攻击自身或相机，彻底避免自伤死锁
        if (mc.objectMouseOver != null && mc.objectMouseOver.entityHit != null) {
            if (mc.objectMouseOver.entityHit == mc.thePlayer || mc.objectMouseOver.entityHit == cameraEntity) {
                event.setCancelled(true);
            }
        }
    }

    @EventTarget
    public void onRightClick(RightClickMouseEvent event) {
        if (!this.isEnabled()) return;
        if (mc.objectMouseOver != null && mc.objectMouseOver.entityHit != null) {
            if (mc.objectMouseOver.entityHit == mc.thePlayer || mc.objectMouseOver.entityHit == cameraEntity) {
                event.setCancelled(true);
            }
        }
    }

    @EventTarget
    public void onMoveInput(MoveInputEvent event) {
        if (!this.isEnabled() || mc.thePlayer == null || cameraEntity == null) return;

        // 冻结真实玩家位移输入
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

        // 保持本体静止在原地
        mc.thePlayer.motionX = 0.0;
        mc.thePlayer.motionY = 0.0;
        mc.thePlayer.motionZ = 0.0;
    }

    /**
     * 在每一帧渲染时执行高频平滑位移计算（突破 20Hz Tick 限制，实现 144Hz/240Hz 丝滑飞行）
     */
    public static void onRenderFrame() {
        if (mc.thePlayer == null || cameraEntity == null) return;
        if (Zomrat.moduleManager == null) return;
        FreeCam freeCam = (FreeCam) Zomrat.moduleManager.modules.get(FreeCam.class);
        if (freeCam == null || !freeCam.isEnabled()) return;

        long now = System.nanoTime();
        float dt = (now - lastFrameNano) / 1_000_000_000.0f;
        lastFrameNano = now;
        if (dt <= 0.0f || dt > 0.1f) dt = 0.016f;

        // 消除相机晃动与抖动
        cameraEntity.distanceWalkedModified = 0.0f;
        cameraEntity.prevDistanceWalkedModified = 0.0f;
        cameraEntity.cameraYaw = 0.0f;
        cameraEntity.prevCameraYaw = 0.0f;
        cameraEntity.cameraPitch = 0.0f;
        cameraEntity.prevCameraPitch = 0.0f;

        float currentSpeed = freeCam.speed.getValue() * 12.0f;
        if (mc.gameSettings.keyBindSprint.isKeyDown()) {
            currentSpeed *= freeCam.fastMultiplier.getValue();
        }

        float forward = 0.0f;
        float strafe = 0.0f;
        float vertical = 0.0f;

        if (mc.currentScreen == null) {
            if (mc.gameSettings.keyBindForward.isKeyDown()) forward += 1.0f;
            if (mc.gameSettings.keyBindBack.isKeyDown()) forward -= 1.0f;
            if (mc.gameSettings.keyBindLeft.isKeyDown()) strafe += 1.0f;
            if (mc.gameSettings.keyBindRight.isKeyDown()) strafe -= 1.0f;
            if (mc.gameSettings.keyBindJump.isKeyDown()) vertical += 1.0f;
            if (mc.gameSettings.keyBindSneak.isKeyDown()) vertical -= 1.0f;
        }

        double targetVelX = 0.0;
        double targetVelY = vertical * currentSpeed;
        double targetVelZ = 0.0;

        if (forward != 0.0f || strafe != 0.0f) {
            float yaw = cameraEntity.rotationYaw;
            if (forward < 0.0f) yaw += 180.0f;
            if (strafe != 0.0f) {
                float multiplier = forward == 0.0f ? 1.0f : (forward > 0.0f ? 0.5f : -0.5f);
                yaw -= 90.0f * multiplier * Math.signum(strafe);
            }

            double rad = Math.toRadians(yaw);
            double moveMag = currentSpeed;

            if (freeCam.flight3D.getValue() && forward > 0.0f) {
                double pitchRad = Math.toRadians(-cameraEntity.rotationPitch);
                targetVelY += Math.sin(pitchRad) * moveMag;
                moveMag *= Math.cos(pitchRad);
            }

            targetVelX = -Math.sin(rad) * moveMag;
            targetVelZ = Math.cos(rad) * moveMag;
        }

        if (freeCam.smoothInertia.getValue()) {
            float accel = Math.min(1.0f, 18.0f * dt);
            freeCam.motionX += (targetVelX - freeCam.motionX) * accel;
            freeCam.motionY += (targetVelY - freeCam.motionY) * accel;
            freeCam.motionZ += (targetVelZ - freeCam.motionZ) * accel;
        } else {
            freeCam.motionX = targetVelX;
            freeCam.motionY = targetVelY;
            freeCam.motionZ = targetVelZ;
        }

        cameraEntity.posX += freeCam.motionX * dt;
        cameraEntity.posY += freeCam.motionY * dt;
        cameraEntity.posZ += freeCam.motionZ * dt;

        // 强行对齐帧插值坐标，彻底消除 20Hz Tick 阶跃与微卡顿
        cameraEntity.prevPosX = cameraEntity.lastTickPosX = cameraEntity.posX;
        cameraEntity.prevPosY = cameraEntity.lastTickPosY = cameraEntity.posY;
        cameraEntity.prevPosZ = cameraEntity.lastTickPosZ = cameraEntity.posZ;
        cameraEntity.prevRotationYaw = cameraEntity.rotationYaw;
        cameraEntity.prevRotationPitch = cameraEntity.rotationPitch;
        cameraEntity.prevRotationYawHead = cameraEntity.rotationYawHead;
    }

    @EventTarget
    public void onRender3D(Render3DEvent event) {
        if (!this.isEnabled() || mc.thePlayer == null || cameraEntity == null) return;

        double renderPosX = RenderUtil.lerpDouble(mc.thePlayer.posX, mc.thePlayer.lastTickPosX, event.getPartialTicks());
        double renderPosY = RenderUtil.lerpDouble(mc.thePlayer.posY, mc.thePlayer.lastTickPosY, event.getPartialTicks());
        double renderPosZ = RenderUtil.lerpDouble(mc.thePlayer.posZ, mc.thePlayer.lastTickPosZ, event.getPartialTicks());

        int themeColor = zomrat.clientother.module.modules.ClientTheme.getInstance().getColor(System.currentTimeMillis(), 0);
        int r = (themeColor >> 16) & 0xFF;
        int g = (themeColor >> 8) & 0xFF;
        int b = themeColor & 0xFF;
        float red = r / 255.0F;
        float green = g / 255.0F;
        float blue = b / 255.0F;

        // 1. 绘制本体高亮包围盒与底座
        if (showBodyOutline.getValue()) {
            double x = renderPosX - mc.getRenderManager().viewerPosX;
            double y = renderPosY - mc.getRenderManager().viewerPosY;
            double z = renderPosZ - mc.getRenderManager().viewerPosZ;
            float w = mc.thePlayer.width / 2.0f;
            float h = mc.thePlayer.height;

            AxisAlignedBB bb = new AxisAlignedBB(x - w, y, z - w, x + w, y + h, z + w);

            RenderUtil.enableRenderState();
            GL11.glDisable(GL11.GL_DEPTH_TEST);
            GL11.glDepthMask(false);

            // 半透明呼吸填充盒与发光边框线
            RenderUtil.drawFilledBox(bb, r, g, b);
            RenderUtil.drawBoundingBox(bb, r, g, b, 230, 2.0F);

            GL11.glEnable(GL11.GL_DEPTH_TEST);
            GL11.glDepthMask(true);
            RenderUtil.disableRenderState();
        }

        // 2. 绘制从虚拟相机连接到本体的激光示踪线
        if (showTracer.getValue()) {
            Vec3 camPos;
            if (mc.gameSettings.thirdPersonView == 0) {
                camPos = new Vec3(0.0, 0.0, 0.5)
                        .rotatePitch((float) -Math.toRadians(RenderUtil.lerpFloat(cameraEntity.rotationPitch, cameraEntity.prevRotationPitch, event.getPartialTicks())))
                        .rotateYaw((float) -Math.toRadians(RenderUtil.lerpFloat(cameraEntity.rotationYaw, cameraEntity.prevRotationYaw, event.getPartialTicks())));
            } else {
                camPos = new Vec3(0.0, 0.0, 0.0);
            }
            camPos = new Vec3(camPos.xCoord, camPos.yCoord + cameraEntity.getEyeHeight(), camPos.zCoord);

            double targetEyeY = renderPosY + (mc.thePlayer.getEyeHeight() / 2.0);

            RenderUtil.enableRenderState();
            GL11.glDisable(GL11.GL_DEPTH_TEST);
            RenderUtil.drawLine3D(camPos, renderPosX, targetEyeY, renderPosZ, red, green, blue, 0.85F, 2.0F);
            GL11.glEnable(GL11.GL_DEPTH_TEST);
            RenderUtil.disableRenderState();
        }
    }
}
