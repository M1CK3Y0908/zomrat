package arcadium.clientother.module.modules;

import arcadium.clientmisc.event.EventTarget;
import arcadium.clientmisc.event.impl.RenderLivingEvent;
import arcadium.clientmisc.event.impl.UpdateEvent;
import arcadium.clientmisc.event.types.EventType;
import arcadium.clientother.module.Module;
import arcadium.clientother.property.properties.BooleanProperty;
import arcadium.clientother.property.properties.FloatProperty;
import arcadium.clientother.property.properties.ModeProperty;
import net.minecraft.client.Minecraft;

public class VisualAntiAim extends Module {
    private static final Minecraft mc = Minecraft.getMinecraft();
    private static VisualAntiAim instance;

    public final ModeProperty yawMode = new ModeProperty("Yaw Mode", 0, new String[]{"Spin", "Jitter", "Reverse", "Derp", "Sideways"});
    public final ModeProperty pitchMode = new ModeProperty("Pitch Mode", 0, new String[]{"Normal", "Down", "Up", "Jitter", "Wave"});
    public final FloatProperty spinSpeed = new FloatProperty("Spin Speed", 15.0f, 1.0f, 60.0f);
    public final FloatProperty jitterRange = new FloatProperty("Jitter Range", 90.0f, 10.0f, 180.0f);
    public final BooleanProperty bodySync = new BooleanProperty("Body Sync", true);
    public final BooleanProperty onlyThirdPerson = new BooleanProperty("Only Third Person", false);
    public final BooleanProperty resetOnAttack = new BooleanProperty("Reset On Attack", true);

    private float spinAngle = 0.0f;
    private boolean jitterYawState = false;
    private boolean jitterPitchState = false;
    private float waveTimer = 0.0f;
    private int tickCounter = 0;
    private float derpAngle = 0.0f;

    // 渲染临时现场保存
    private float savedHeadYaw;
    private float savedPrevHeadYaw;
    private float savedRenderYawOffset;
    private float savedPrevRenderYawOffset;
    private float savedPitch;
    private float savedPrevPitch;
    private boolean isRendering = false;

    public VisualAntiAim() {
        super("VisualAntiAim", false);
        instance = this;
    }

    public static VisualAntiAim getInstance() {
        return instance;
    }

    @Override
    public void onEnabled() {
        if (mc.thePlayer != null) {
            this.spinAngle = mc.thePlayer.rotationYaw;
        }
        this.jitterYawState = false;
        this.jitterPitchState = false;
        this.waveTimer = 0.0f;
        this.tickCounter = 0;
    }

    @EventTarget
    public void onUpdate(UpdateEvent event) {
        if (!this.isEnabled() || mc.thePlayer == null) return;
        if (event.getType() != EventType.PRE) return;

        this.tickCounter++;

        // 1. 自旋角度步进
        this.spinAngle = (this.spinAngle + this.spinSpeed.getValue()) % 360.0F;

        // 2. 独立抖动状态翻转 (每 tick 稳定交替)
        this.jitterYawState = !this.jitterYawState;
        this.jitterPitchState = !this.jitterPitchState;

        // 3. 波浪计时器步进
        this.waveTimer += 0.25f;

        // 4. Derp 随机角
        if (this.tickCounter % 2 == 0) {
            this.derpAngle = (float) (Math.random() * 360.0F);
        }
    }

    @EventTarget
    public void onRenderLiving(RenderLivingEvent event) {
        if (!this.isEnabled() || mc.thePlayer == null) return;
        if (event.getEntity() != mc.thePlayer) return;

        // 过滤：仅第三人称生效检查
        if (this.onlyThirdPerson.getValue() && mc.gameSettings.thirdPersonView == 0) {
            return;
        }

        // 攻击回正时跳过视觉覆写
        if (this.resetOnAttack.getValue() && mc.gameSettings.keyBindAttack.isKeyDown()) {
            return;
        }

        if (event.getType() == EventType.PRE) {
            // 备份原版数据现场
            this.savedHeadYaw = mc.thePlayer.rotationYawHead;
            this.savedPrevHeadYaw = mc.thePlayer.prevRotationYawHead;
            this.savedRenderYawOffset = mc.thePlayer.renderYawOffset;
            this.savedPrevRenderYawOffset = mc.thePlayer.prevRenderYawOffset;
            this.savedPitch = mc.thePlayer.rotationPitch;
            this.savedPrevPitch = mc.thePlayer.prevRotationPitch;

            // 实时根据当前帧计算视觉偏航角 (Yaw)
            float targetYaw;
            String currentYawMode = this.yawMode.getModeString();
            if ("Spin".equalsIgnoreCase(currentYawMode)) {
                targetYaw = this.spinAngle;
            } else if ("Jitter".equalsIgnoreCase(currentYawMode)) {
                targetYaw = mc.thePlayer.rotationYaw + (this.jitterYawState ? this.jitterRange.getValue() : -this.jitterRange.getValue());
            } else if ("Reverse".equalsIgnoreCase(currentYawMode)) {
                targetYaw = mc.thePlayer.rotationYaw + 180.0F;
            } else if ("Derp".equalsIgnoreCase(currentYawMode)) {
                targetYaw = this.derpAngle;
            } else if ("Sideways".equalsIgnoreCase(currentYawMode)) {
                targetYaw = mc.thePlayer.rotationYaw + 90.0F;
            } else {
                targetYaw = mc.thePlayer.rotationYaw;
            }

            // 实时计算视觉俯仰角 (Pitch)
            float targetPitch;
            String currentPitchMode = this.pitchMode.getModeString();
            if ("Down".equalsIgnoreCase(currentPitchMode)) {
                targetPitch = 90.0F;
            } else if ("Up".equalsIgnoreCase(currentPitchMode)) {
                targetPitch = -90.0F;
            } else if ("Jitter".equalsIgnoreCase(currentPitchMode)) {
                targetPitch = this.jitterPitchState ? 90.0F : -90.0F;
            } else if ("Wave".equalsIgnoreCase(currentPitchMode)) {
                targetPitch = (float) Math.sin(this.waveTimer) * 45.0F;
            } else {
                targetPitch = mc.thePlayer.rotationPitch;
            }

            // 覆写为纯视觉 AntiAim 角度
            mc.thePlayer.rotationYawHead = targetYaw;
            mc.thePlayer.prevRotationYawHead = targetYaw;
            if (this.bodySync.getValue()) {
                mc.thePlayer.renderYawOffset = targetYaw;
                mc.thePlayer.prevRenderYawOffset = targetYaw;
            }
            mc.thePlayer.rotationPitch = targetPitch;
            mc.thePlayer.prevRotationPitch = targetPitch;

            this.isRendering = true;
        } else if (event.getType() == EventType.POST) {
            if (this.isRendering) {
                // 渲染完毕后立即恢复真实物理与网络数据，确保发包零污染
                mc.thePlayer.rotationYawHead = this.savedHeadYaw;
                mc.thePlayer.prevRotationYawHead = this.savedPrevHeadYaw;
                mc.thePlayer.renderYawOffset = this.savedRenderYawOffset;
                mc.thePlayer.prevRenderYawOffset = this.savedPrevRenderYawOffset;
                mc.thePlayer.rotationPitch = this.savedPitch;
                mc.thePlayer.prevRotationPitch = this.savedPrevPitch;

                this.isRendering = false;
            }
        }
    }
}
