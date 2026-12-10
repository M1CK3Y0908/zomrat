package zomrat.clientmain.mixin;

import zomrat.Zomrat;
import zomrat.clientmisc.event.EventManager;
import zomrat.clientmisc.event.types.EventType;
import zomrat.clientmisc.event.impl.LivingUpdateEvent;
import zomrat.clientmisc.event.impl.MoveInputEvent;
import zomrat.clientmisc.event.impl.PlayerUpdateEvent;
import zomrat.clientmisc.event.impl.UpdateEvent;
import zomrat.clientother.management.RotationState;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.potion.Potion;
import net.minecraft.util.BlockPos;
import net.minecraft.util.MathHelper;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@SideOnly(Side.CLIENT)
@Mixin(value = {EntityPlayerSP.class}, priority = 9999)
public abstract class MixinEntityPlayerSP extends MixinEntityLivingBase {
    @Unique
    private float overrideYaw = Float.NaN;
    @Unique
    private float overridePitch = Float.NaN;
    @Unique
    private float pendingYaw;
    @Unique
    private float pendingPitch;
    @Shadow
    private float lastReportedYaw;
    @Shadow
    private float lastReportedPitch;
    @Shadow
    public float renderArmYaw;
    @Shadow
    public float prevRenderArmYaw;

    @Inject(
            method = {"onUpdate"},
            at = {@At("HEAD")}
    )
    private void onUpdate(CallbackInfo callbackInfo) {
        if (this.worldObj.isBlockLoaded(new BlockPos(this.posX, 0.0, this.posZ))) {
            UpdateEvent event = new UpdateEvent(EventType.PRE, this.lastReportedYaw, this.lastReportedPitch, this.rotationYaw, this.rotationPitch);
            EventManager.call(event);
            RotationState.applyState(event.isRotated() && !this.isRiding(), event.getNewYaw(), event.getNewPitch(), event.getPreYaw(), event.isRotating());
            if (event.isRotated()) {
                this.pendingYaw = this.rotationYaw;
                this.pendingPitch = this.rotationPitch;
                this.overrideYaw = event.getNewYaw();
                this.overridePitch = event.getNewPitch();
            } else {
                this.pendingYaw = Float.NaN;
                this.pendingPitch = Float.NaN;
                this.overrideYaw = Float.NaN;
                this.overridePitch = Float.NaN;
            }
        }
    }

    @Inject(
            method = {"onUpdate"},
            at = {@At("RETURN")}
    )
    private void postUpdate(CallbackInfo callbackInfo) {
        if (this.worldObj.isBlockLoaded(new BlockPos(this.posX, 0.0, this.posZ))) {
            if (!Float.isNaN(this.pendingYaw) && !Float.isNaN(this.pendingPitch)) {
                this.lastReportedYaw = this.rotationYaw;
                this.lastReportedPitch = this.rotationPitch;
                this.rotationYaw = this.rotationYaw + MathHelper.wrapAngleTo180_float(this.pendingYaw - this.rotationYaw);
                this.rotationPitch = this.pendingPitch;
                this.prevRotationYaw = this.rotationYaw;
                this.prevRotationPitch = this.rotationPitch;
                this.prevRenderArmYaw = this.rotationYaw - (this.renderArmYaw - this.prevRenderArmYaw) * 2.0F;
                this.renderArmYaw = this.rotationYaw;
            }
            EventManager.call(new UpdateEvent(EventType.POST, this.lastReportedYaw, this.lastReportedPitch, this.rotationYaw, this.rotationPitch));
        }
    }

    @Redirect(
            method = {"onUpdate"},
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/entity/EntityPlayerSP;isRiding()Z"
            )
    )
    private boolean onRidding(EntityPlayerSP entityPlayerSP) {
        if (!Float.isNaN(this.overrideYaw) && !Float.isNaN(this.overridePitch)) {
            this.rotationYaw = this.overrideYaw;
            this.rotationPitch = this.overridePitch;
        }
        return entityPlayerSP.isRiding();
    }

    @Inject(
            method = {"onUpdate"},
            at = {@At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/entity/EntityPlayerSP;onUpdateWalkingPlayer()V"
            )}
    )
    private void onMotionUpdate(CallbackInfo callbackInfo) {
        EventManager.call(new PlayerUpdateEvent());
    }

    @Inject(
            method = {"onLivingUpdate"},
            at = {@At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/entity/AbstractClientPlayer;onLivingUpdate()V"
            )}
    )
    private void onLivingUpdate(CallbackInfo callbackInfo) {
        EventManager.call(new LivingUpdateEvent());
    }

    @Inject(
            method = {"onLivingUpdate"},
            at = {@At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/util/MovementInput;updatePlayerMoveState()V",
                    shift = At.Shift.AFTER
            )}
    )
    private void updateMove(CallbackInfo callbackInfo) {
        EventManager.call(new MoveInputEvent());
    }



    @Redirect(
            method = {"onLivingUpdate"},
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/entity/EntityPlayerSP;isPotionActive(Lnet/minecraft/potion/Potion;)Z"
            )
    )
    private boolean checkPotion(EntityPlayerSP entityPlayerSP, Potion potion) {
        return ((IAccessorEntityLivingBase) entityPlayerSP).getActivePotionsMap().containsKey(potion.id);
    }

    @Inject(
            method = "sendChatMessage",
            at = @At("HEAD"),
            cancellable = true
    )
    private void onSendChatMessage(String message, CallbackInfo ci) {
        if (message != null && (message.toLowerCase().startsWith(".irc ") || message.equalsIgnoreCase(".irc"))) {
            ci.cancel();
            String content = message.length() > 4 ? message.substring(4).trim() : "";
            if (content.isEmpty()) {
                zomrat.clientother.util.text.ChatUtil.sendFormatted("&7[IRC] &c用法: &f.irc <想说的话>");
                return;
            }
            zomrat.clientmisc.backend.WsClient ws = zomrat.clientmisc.backend.WsClient.getInstance();
            if (ws != null && ws.isOpen() && ws.isAuthenticated()) {
                ws.sendIrcMessage(content);
            } else {
                zomrat.clientother.util.text.ChatUtil.sendFormatted("&7[IRC] &c未连接到 IRC 服务器或未完成身份验证！");
            }
            return;
        }

        if (message != null && (message.toLowerCase().startsWith(".ze") || message.toLowerCase().startsWith(".powerup"))) {
            ci.cancel();
            String[] parts = message.trim().split("\\s+");
            String[] args = new String[Math.max(0, parts.length - 1)];
            System.arraycopy(parts, 1, args, 0, args.length);
            zomrat.clientother.zombies.powerups.PowerupPatternEngine.getInstance().handleCommand(args);
            return;
        }

        if (message != null && (message.toLowerCase().startsWith(".ai ") || message.equalsIgnoreCase(".ai") || message.toLowerCase().startsWith(".ask ") || message.equalsIgnoreCase(".ask"))) {
            ci.cancel();

            if (Zomrat.moduleManager != null) {
                zomrat.clientother.module.modules.AiAssistant aiMod = (zomrat.clientother.module.modules.AiAssistant) Zomrat.moduleManager.getModule(zomrat.clientother.module.modules.AiAssistant.class);
                if (aiMod == null || !aiMod.isEnabled()) {
                    zomrat.clientother.util.text.ChatUtil.sendFormatted("&7[&bAI Assistant&7] &cAI助手模块未开启！请先在 Player 分类中开启 AiAssistant 模块。");
                    return;
                }

                String prefix = message.toLowerCase().startsWith(".ai") ? ".ai" : ".ask";
                String content = message.length() > prefix.length() ? message.substring(prefix.length()).trim() : "";

                if (content.isEmpty() || content.equalsIgnoreCase("help")) {
                    zomrat.clientother.util.text.ChatUtil.sendFormatted("&7[&bAI Assistant&7] &eAI 助手指令说明:");
                    zomrat.clientother.util.text.ChatUtil.sendFormatted("&f.ai <提问内容> &7- 向 AI 助手提问并获得解答");
                    zomrat.clientother.util.text.ChatUtil.sendFormatted("&f.ai clear &7- 清空多轮对话历史上下文");
                    return;
                }

                if (content.equalsIgnoreCase("clear")) {
                    zomrat.clientmisc.aiassistant.AiClient.clearHistory();
                    return;
                }

                zomrat.clientmisc.aiassistant.AiClient.ask(content, aiMod.gameContext.getValue());
            }
            return;
        }

        if (message != null && Zomrat.moduleManager != null) {
            zomrat.clientother.module.modules.ChatBypass chatBypass = (zomrat.clientother.module.modules.ChatBypass) Zomrat.moduleManager.getModule(zomrat.clientother.module.modules.ChatBypass.class);
            if (chatBypass != null && chatBypass.isEnabled()) {
                String bypassed = chatBypass.processMessage(message);
                if (!bypassed.equals(message)) {
                    ci.cancel();
                    net.minecraft.client.Minecraft.getMinecraft().getNetHandler().addToSendQueue(new net.minecraft.network.play.client.C01PacketChatMessage(bypassed));
                }
            }
        }
    }
}
